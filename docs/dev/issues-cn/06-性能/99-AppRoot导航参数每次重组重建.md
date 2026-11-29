<a id="i99"></a>

# 99 AppRoot 每次重组重建导航参数

> 返回 [README 索引](../README.md) · [6 · 性能](../README.md#6--性能).

**严重程度: P3 | 修复难度: 低**  
**出处**: 2026-10-16 项目分析 PA-82; 已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

```kotlin
// AppRoot.kt:96-99
val entryDecorators: List<NavEntryDecorator<NavKey>> = listOf(...)   // 每次重组新建
// :102-115  topLevelTabs.map { rememberDecoratedNavEntries(...) }   // 每次重组跑一遍 map
// :108-113  entryProvider { ... } DSL 在 map 体内重建
```

切标签页会触发 `AppRoot` 自身重组 (读点 `:88, 119, 123`): 这些参数每次重组都是新对象,  
相应产生分配. 它们是否让 `rememberDecoratedNavEntries` 的缓存失效取决于  
Navigation 3 库内部的 remember 键选取, 仓库内不可证 (标 不确定);  
"每次重组重建" 这半句已验证.

## 直接原因

只依赖常量与 ViewModel 工厂的参数被写成了函数体内的普通表达式, 没有记忆化.

## 根本原因

与 [#94](94-动态配色每次重组重建.md) 同型: 组合期的恒定构造没有按  
"重组是常态" 对待; AppRoot 恰好还是切页时会重组的那个函数.

## 修复方案

把这两个参数提进 `remember` (它们只依赖常量与 ViewModel 工厂),  
无论库内部怎么取键都不会被换掉. 几行改动.

其他做法为什么不行: 等 Navigation 3 的键选取文档来证明 "新对象也命中缓存",  
是在赌库实现; 提进 remember 对两侧 (命中或不命中) 都是改进.
