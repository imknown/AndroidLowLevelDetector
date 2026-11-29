<a id="i127"></a>

# 127 lint 基线的 8 条已知项未清

> 返回 [README 索引](../README.md) · [9 · 构建与 CI](../README.md#9--构建与-ci).

**严重程度: P3 | 修复难度: 低**  
**出处**: 2026-10-16 项目分析 PA-84; 已按当前代码重新核实 (2026-11-29, 逐条已验证).

## 问题核心代码

`app/lint-baseline.xml` 实测 8 条:

```xml
<!-- UnusedResources x3 (:5, 16, 27; 其中两条是无人引用的 binder 字符串, 见 #115) -->
<!-- ComposeCompositionLocalUsage x3 (ExtendedColors.kt:40, MyModelListScreen.kt:36, Theme.kt:284) -->
<!-- ComposeModifierMissing x1 (AppRoot.kt:76; AppRoot() 仍无 modifier 参数) -->
<!-- ComposeReadOnlyComposable x1 (MyModelCard.kt:97; asText() 仍是普通 @Composable) -->
```

`app/build.gradle.kts:113-118` 的意图是 "让检查管住新代码, 基线随修复缩小".

## 直接原因

基线建好之后没有随修复清零的例行动作; 两条 "一行改动" 的项  
(AppRoot 缺 modifier 参数, asText 缺 `@ReadOnlyComposable`) 一直没人顺手做.

## 根本原因

基线是 "欠条", 欠条没有主人; 三条 CompositionLocal 类条目还与  
[#114](../08-反模式与卫生/114-CompositionLocal静默默认值.md) 的裁量相关  
(修法方向影响它们怎么清).

## 修复方案

逐条清掉让基线变短: 两条一行改动直接做; UnusedResources 三条随  
[#115](../08-反模式与卫生/115-死代码与死资源残余.md) 的删除决定;  
CompositionLocal 三条在 #114 裁量后清.

其他做法为什么不行: 把基线整个删掉逼出全部报错再逐条修,  
会把 "暂缓/待负责人定" 的条目提前逼成阻塞, 与本册的状态管理相抵.
