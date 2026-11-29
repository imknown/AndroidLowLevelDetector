<a id="i89"></a>

# 89 运行中切主题后 window 底色停在旧值

> 返回 [README 索引](../README.md) · [5 · 稳定性与错误处理](../README.md#5--稳定性与错误处理).

**严重程度: P3 | 修复难度: 低**  
**出处**: issues-cn #28 第 3 项的前半 (主题), 已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

`MainActivity.kt:36` 的 `setTheme(...)` 只在 `onCreate()` 里跑一次;  
`Theme.kt:313-317` 的 `SideEffect` 只动系统栏图标明暗:

```kotlin
val windowInsetsController = WindowCompat.getInsetsController(window, decorView)
windowInsetsController.isAppearanceLightStatusBars = ...   // 只这两行
windowInsetsController.isAppearanceLightNavigationBars = ...
// 没有任何地方随主题更新 window 的 background drawable
```

## 直接原因

View 时代把主题应用放在 `setTheme` (只在 onCreate 一次), 迁移到 Compose 后  
组合侧接管了配色, 但 window 级的底色 (最近任务缩略图, 退出动画用的那张)  
没有跟着组合状态走.

## 根本原因

"主题" 有两个消费层: 组合层的 MaterialTheme (实时响应) 与 window 层的系统装饰  
(只在 onCreate 设置), 后者没有接到 `LocalThemeMode` 的流上.

## 修复方案

两个候选:

- **候选 A · 组合侧同步底色**: 在 `AppTheme` 的 `SideEffect` 里随明暗结果  
  `window.setBackgroundDrawable(...)`. 好处: 与系统栏明暗同处, 改动一处.  
  代价: 每次主题切换多一次窗口背景重设 (廉价).
- **候选 B · 切主题时重建 Activity**: 好处: 状态彻底重置.  
  代价: 界面闪断, 用户可感的重启, 与 "只改那一行" 的项目风格相悖, 不推荐.

A 为推荐项; B 只作候选列出.
