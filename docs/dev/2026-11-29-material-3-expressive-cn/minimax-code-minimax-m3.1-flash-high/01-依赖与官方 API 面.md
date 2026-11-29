# 依赖与官方 API 面

> **状态**: **frozen**. 属于 [Material 3 Expressive 实装调查](README.md) 的第 01 篇.

## 项目现在拿到的 material3 版本

已验证. `gradle/toml/android.toml:22` 写着 `compose-bom = "2026.11.01"`, 同文件 78 行的 `compose-material3` 条目不带版本号, 版本由 BOM 决定.  
官方 BOM POM (`https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom/2026.11.01/compose-bom-2026.11.01.pom`) 里 `androidx.compose.material3:material3` 锁在 1.5.0.  
material3 发布说明 (`https://developer.android.com/jetpack/androidx/releases/compose-material3`) 的版本表把 1.5.0 的发布日期记作 2026-11-18.

结论: M3E 的主题 API 在这个版本上已经转正, 实装不需要升依赖, 也不需要收 alpha.

## 1.5.0 里可以直接用的 M3E API

全部已验证, 出处是 material3 发布说明的 1.5.0 小节与官方 API 参考页.

| API | 作用 |
|---|---|
| `MaterialExpressiveTheme(colorScheme, motionScheme, shapes, typography, content)` | M3E 主题入口, 四个参数都可空 |
| `expressiveLightColorScheme()` | M3E 亮色色板, 1.5.0 新增 |
| `MotionScheme.expressive()` 与 `MotionScheme.standard()` | 两套动效方案 |
| `MaterialTheme.motionScheme` | 读当前动效方案; `LocalMotionScheme` 在 1.5.0 已移除 |
| `ListItem` 的 expressive 与 segmented 变体 | M3E 列表行, 含交互式与非交互式 |
| `ListItem` 的 `verticalAlignment` | 交互式 `ListItem` 支持自定义纵向对齐 |
| `SegmentedButton` | 分段按钮, 已转正 |
| `ToggleButton` 四件套, `SplitButton`, `ButtonGroup` | 按钮家族 |
| `SelectableDropdownMenuItem` 与 `CheckableDropdownMenuItem` | M3E 菜单项 |
| `WavyLinearProgressIndicator` 与 `WavyCircularProgressIndicator` | 波浪进度条 |
| `FloatingToolbar` 与 `HorizontalFloatingToolbar` | 浮动工具栏 |
| `Typography` 带 Emphasized 变体的构造 | 1.5.0 的新字阶 |

暗色没有配套函数. 已验证: 官方 `MaterialExpressiveTheme` 参考页的示例代码里, 亮色用 `expressiveLightColorScheme()`, 暗色用 `darkColorScheme()`, 没有 `expressiveDarkColorScheme()`.

## 1.5.0 里仍是实验性的 M3E API

已验证, 出处是 material3 发布说明 1.5.0 小节的 Remaining experimental APIs 列表:

- `LoadingIndicator`, `ContainedLoadingIndicator`, `LoadingIndicatorDefaults`, `PullToRefreshDefaults.LoadingIndicator`
- `MaterialShapes` 及其 `toShape` 与 `toPath` 扩展
- `AppBarWithSearch` 与 `AppBarWithSearchColors`

`MaterialShapes` 是 35 个预置 `RoundedPolygon` (官方类参考页列了 Arch, Burst, Cookie, Flower, Heart, Pill, Sunny 这些), 类上标着 `@ExperimentalMaterial3ExpressiveApi`.  
用这些 API 要在调用处加 `@OptIn(ExperimentalMaterial3ExpressiveApi::class)`.

## 本项目用得上与用不上的

| M3E 能力 | 本项目用得上吗 |
|---|---|
| `MaterialExpressiveTheme` 入口 | 用得上, 是主题层的主改动 |
| `MotionScheme.expressive()` | 用得上, 四个页面都有动画 |
| expressive 与 segmented `ListItem` | 用得上, 列表页与设置页都要换 |
| `expressiveLightColorScheme()` | 取决于动态取色那条怎么定 |
| `MaterialShapes` | 用不上也行, 用就要 opt-in |
| `LoadingIndicator` | 下拉刷新想贴合 M3E 就得用, 要 opt-in |
| 按钮家族 (`ButtonGroup`, `SplitButton`, `ToggleButton`) | 用不上, 本项目没有按钮场景 |
| 波浪进度条 | 用不上, 本项目没有进度条 |
| 浮动工具栏 | 用不上, 顶部是 `TopAppBar` |
