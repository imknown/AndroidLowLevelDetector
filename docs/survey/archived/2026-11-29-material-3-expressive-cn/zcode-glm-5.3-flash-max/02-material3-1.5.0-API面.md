# 02 · material3 1.5.0 的 Expressive API 面

> **状态**: **frozen**. 记写下时查到的现状与结论, 附出处; 更正就地补在原结论之后, 不回改旧结论.

本篇行号除注明外, 都在 `material3-android-1.5.0-sources.jar` 的  
`commonMain/androidx/compose/material3/` 路径下.

## 1. 版本前提

`gradle/toml/android.toml:22` pin `compose-bom = "2026.11.01"`; 该 BOM 的 POM (Google Maven 发布件  
`androidx.compose:compose-bom:2026.11.01`) 的 dependencyManagement 原文把 `material3` 固定在 `1.5.0`.

核实程度: 已验证 (android.toml 原文 + POM 原文).

## 2. 稳定 API

| API | 出处 (行号) | 说明 |
|---|---|---|
| `MaterialExpressiveTheme` | MaterialTheme.kt:238 | 实装入口, public, 无实验注解 |
| `expressiveLightColorScheme()` | ColorScheme.kt:1172 | Expressive 浅色默认配色 |
| `MotionScheme.expressive()` | MotionScheme.kt:132 | expressive 动效档 |
| `Shapes` 新槽位 | Shapes.kt:89-91 | `largeIncreased` / `extraLargeIncreased` / `extraExtraLarge` |
| `ListItem` 交互重载 | ListItem.kt:341 / 421 / 507 | `onClick` / `selected` / `checked` 三种, KDoc 带 `@material3expressive` 标记 |
| `ListItemDefaults.verticalAlignment()` | ListItemDefaults.kt:545 | 断点式: 矮行居中, 高行顶置 |
| `ListItemDefaults.segmentedColors` / `segmentedShapes` | ListItemDefaults.kt:251 / 449 | 分段式外观 |
| `ButtonGroup` / `SplitButton` / `ToggleButton` | 同名文件 | 无实验注解 |
| `FloatingToolbar` / `ShortNavigationBar` | 同名文件 | 无实验注解 |

核实程度: 已验证 (逐个开定义核对, 均为 public 且无 `@ExperimentalMaterial3ExpressiveApi`).

## 3. 仍挂实验注解的部分

`grep -l ExperimentalMaterial3ExpressiveApi` 在 jar `commonMain` 的输出 (每行一个文件):  
Button.kt, ColorScheme.kt, MaterialShapes.kt, LoadingIndicator.kt, Shapes.kt, Slider.kt, TextField.kt,  
ExperimentalMaterial3ExpressiveApi.kt (注解本体), DateRangePicker.kt, Menu.kt, IconButtonDefaults.kt.

读法: `LoadingIndicator` (expressive 加载指示器) 与 `MaterialShapes` (M3E 形状库) 整体实验;  
`Button` / `Shapes` / `ColorScheme` / `TextField` 只是部分成员实验 (如 `ButtonShapes`), 主体稳定.  
想用实验档按 docs/agents-cn/09-构建约定.md 的版本分级政策收.

核实程度: 已验证 (grep 输出如上).

## 4. 新旧 ListItem 重载对照

| 重载 | 起始行 | 参数面 |
|---|---|---|
| 槽位展开式 | ListItem.kt:139 | `headlineContent` 必填; `colors` 与 `tonalElevation` / `shadowElevation`; 无样式参数面与交互参数 |
| content lambda 式 | ListItem.kt:260 | `verticalAlignment` / `shapes` / `colors` / `elevation` / `contentPadding`; 无交互参数; Settings 现用式 |
| 交互式 (三种) | ListItem.kt:341 / 421 / 507 | 260 式参数加 `onClick` / `selected` / `checked`, 再加 `onLongClick` / `interactionSource` |

要点: content lambda 式重载在 1.5.0 的默认值已经吃 M3E 断点式对齐 (`verticalAlignment` 默认  
`ListItemDefaults.verticalAlignment()`, ListItem.kt:267), 1.5.0 前后行为有差;  
当年开关行手写的 "trailing 顶置" 一条, 在 1.5.0 已有官方解.  
"换行 summary 被当三行" 仍无参数可解 (槽位排布固定).

核实程度: 已验证 (逐重载读参数表; "Settings 现用 260 式" 由调用点推出:  
调用不带 `headlineContent` 参数, 只匹配该重载, 见 03 第 3 节).

## 5. 洞与边界

- 深色端无 expressive 配色: ColorScheme.kt:1166 KDoc "For dark mode, use darkColorScheme".
- 排版默认基线加 TODO: MaterialTheme.kt:259.
- shapes 默认基线: MaterialTheme.kt:258.
- 动态取色: 全 jar grep `dynamicExpressive` / `expressiveDynamic` 零命中; Android 16 系统端是否提供  
  expressive 动态色未核, 核法见 04 第 2 节.

核实程度: 前三条已验证 (行号如上); 最后一条不确定 (未核).
