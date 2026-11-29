<a id="i103"></a>

# 103 没有 HTTP 缓存, 每次成功获取都整文件重写

> 返回 [README 索引](../README.md) · [6 · 性能](../README.md#6--性能).

**严重程度: P3 | 修复难度: 低**  
**出处**: 2026-10-16 项目分析 PA-96; 已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

```kotlin
// di/AppGraph.kt:122-189  HttpClient(OkHttp) 无 Cache 配置
// LldDataSource.kt:42-47  GET 只带 Referer, 无 If-None-Match / If-Modified-Since
// LldFileStore.kt:101-109  saveLldJsonFileOrThrow 用 FileWriter 无条件整文件重写
```

资产比对每次离线加载都跑 (解析两遍, 见 [#100](100-离线lld重复解析.md)),  
而资产 version 进程内恒定.

## 直接原因

下载侧只配置了超时与代理 (按 [#02](../01-架构与分层/02-服务定位器上帝对象.md) 的  
DI 接线), 没配缓存; 写盘侧没有 "内容相同则跳过" 的比对.

## 根本原因

"lld.json 不常变" 的事实没有被表达: HTTP 层与文件层都按 "每次都可能是新的"  
处理, 代价是流量与一次无意义写盘.

## 修复方案

按优先级三步: 内容相同则跳过写 (读旧文件比对字节, 一行判断);  
`copyJsonIfNeededOrThrow` 的结果按进程记忆 (与 [#100](100-离线lld重复解析.md) 同批);  
视需要给 HttpClient 装 OkHttp `Cache` (或接受现状并记录, 因为数据源本身  
低频且带格式闸门).

其他做法为什么不行: 只装 HTTP 缓存而不做写盘比对, 服务端没配  
缓存头时收益为零; 只做写盘比对则在线流量每次照付. 两者解决不同的一半.
