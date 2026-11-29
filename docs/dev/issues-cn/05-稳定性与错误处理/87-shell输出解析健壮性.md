<a id="i87"></a>

# 87 getprop 与挂载输出的解析健壮性

> 返回 [README 索引](../README.md) · [5 · 稳定性与错误处理](../README.md#5--稳定性与错误处理).

**严重程度: P3 | 修复难度: 低~中**  
**出处**: issues-cn #27 第 3-5 项, #45 第 5 项 与 PA-123 一半的合并; 已按当前代码重新核实  
(2026-11-29, 逐条已验证).

## 问题核心代码

```kotlin
// MyModelExt.kt:79-86, toPropMyModel
val result = rawProp.split(": ")            // 值里再出现 ": " 时, 后面的段整体丢弃
val key = result[0]
val value = result.getOrNull(1) ?: ""

// PropRepository.kt:79-93, getBuildProp 循环
if (line.startsWith("[") && line.endsWith("]")) { ... 落条目; accumulated 清零 }
else { accumulated += "$line\n" }           // 循环结束后 accumulated 无人再读: 最后一块静默丢
```

`MountDataSource.getMounts()` 只处理 `columns.size == 6` 的行, 其余不进列表,  
无 `else` 无日志 (`MountDataSource.kt:40-46`). 现实现比当年多了单行快路径与  
`isSuccess` 检查, 病根未动.

## 直接原因

解析器把 "终端展示格式" (`[k]: [v]`, 空格分隔六列) 当成了数据格式,  
按最常见的那一种形状写死了解析分支, 其余形状没有 else.

## 根本原因

shell 输出的解析没有 "不认识的形状要浮上来" 的约定: 静默丢与静默跳过  
都是同一缺欠的表现 (与 [#03](../01-架构与分层/03-无三态模型与注册表.md) 的  
"失败没有一等表示" 同根).

## 修复方案

- getprop: 按**第一个** `": "` 切分 (值里再出现 `": "` 不再丢段); 循环结束后  
  `accumulated` 非空则落一行或记日志; `+=` 换 `StringBuilder` 或按行收集后 `joinToString`.
- mounts: 非 6 列行记一条日志 (或按列数分支), 不再静默.

与 [#30](../06-性能/30-Prop页逐key查询.md) 的全表 query 改造同批做时,  
getprop 一半随之重写 (那是单解); mounts 那半是独立的单解.

其他做法为什么不行: 只给 `split` 加 `limit = 2` 之外的更多分段处理,  
是逐形状打补丁; "不认识的形状" 的出口 (日志/失败行) 才是根, 出口建好后  
单点解析怎么写都行.
