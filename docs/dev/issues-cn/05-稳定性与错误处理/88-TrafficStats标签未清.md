<a id="i88"></a>

# 88 连接失败的线程带着未清的 TrafficStats 标签回池

> 返回 [README 索引](../README.md) · [5 · 稳定性与错误处理](../README.md#5--稳定性与错误处理).

**严重程度: P3 | 修复难度: 低**  
**出处**: issues-cn #28 第 2 项的后半 (TrafficStats), 已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

`di/AppGraph.kt:127-149` 的 `EventListener` 只重写了两个回调:

```kotlin
override fun connectStart(call, inetSocketAddress, proxy, protocol) {
    setThreadStatsTag(Thread.currentThread().id)     // 打标签
}
override fun connectEnd(call, inetSocketAddress, proxy, protocol) {
    clearThreadStatsTag()                            // 只有这条路径清
}
// connectFailed 没有重写; 重写它的是 :156-168 的 ProxySelector, 只 printStackTrace 后转 getDefault()
```

## 直接原因

`EventListener` 的成对回调 (connectStart/connectEnd) 之外还有一条失败路径  
(connectFailed), 它绕过了配对的清理.

## 根本原因

用线程级状态 (ThreadStatsTag) 承载请求级信息: 状态的生命周期挂在 "线程" 上,  
而事件的成对性挂在 "连接" 上, 失败路径一断开配对, 状态就泄漏到下一次复用.

## 修复方案

`EventListener` 补 `connectFailed` 重写并清标签 (一行改动);  
或改用请求级 tagging (OkHttp 的请求 tag 形态), 不依赖线程状态, 根治线程状态的配对问题.

其他做法为什么不行: 只在 `ProxySelector.connectFailed` 里补清,  
清理逻辑散在两个回调对象里, 下一个失败路径 (如 TLS 握手失败) 仍然会漏.
