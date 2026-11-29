<a id="i114"></a>

# 114 CompositionLocal 的默认值是静默的常量流

> 返回 [README 索引](../README.md) · [8 · 反模式与卫生](../README.md#8--反模式与卫生).

**严重程度: P3 | 修复难度: 低**  
**出处**: issues-cn #45 第 11 项 与 PA-57 的合并; 已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

```kotlin
// MyModelListScreen.kt:40-41
val LocalScrollBarMode = compositionLocalOf { MutableStateFlow(ScrollBarMode.None) }
// Theme.kt:293-294
val LocalThemeMode = compositionLocalOf { MutableStateFlow(AppThemeMode.FollowSystem) }
// ExtendedColors.kt:39
val LocalExtendedColors = staticCompositionLocalOf { ExtendedLightColors }
```

provide 点两个: `MainActivity.kt:75-79` (前两个) 与 `Theme.kt:336`  
(`LocalExtendedColors`, 在 `AppTheme` 内). 任何忘了 provide 的宿主  
(新入口, 预览之外的测试宿主) 拿到的是静默默认值, 不报错,  
与 `LocalMetroViewModelFactory` 的 `error(...)` fail-fast 默认相反.

## 直接原因

`compositionLocalOf` 的默认值 lambda 写了 "合理的常量", 而不是  
"缺失即失败" 的哨兵.

## 根本原因

fail-fast 与静默兜底两种哲学在这套局部里并存, 没有按 "谁必经 MainActivity"  
做过裁定; 唯一 provide 点的存在让静默默认从未真正触发过.

## 修复方案

先记下这个分歧, 等出现第二个宿主 (测试宿主, 预览宿主) 时再定  
(与 [#72](../09-构建与CI/72-无UI自动化测试.md) 的测试宿主一起裁):  
fail-fast (`error(...)`) 适合 "必经 provide 的应用级契约";  
静默默认适合 "预览友好". 两个方向各有明确代价, 不预设结论.

其他做法为什么不行: 现在就改 fail-fast, `@Preview` 全体红 (预览不走 MainActivity),  
要为预览单独开一条 provide 路径, 没有第二个宿主前是纯负担.
