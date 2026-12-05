# 01 · 官方规范基线与 API 面

> **状态**: **frozen**. 记写下时查到的规范要求与 API 现状, 附出处; 更正就地补在原结论之后, 不回改旧结论.

本篇只写规范要求什么, 以及 Compose 里对应的东西在哪. 本仓库现状见 02 和 03.

来源分三类: `https://m3.material.io` 的规范页, `https://material.io` 首页的 M3E 概览,  
以及 `androidx.compose.material3` 的源码包 (`material3-android-1.5.0-sources.jar`, 下文 "sources jar"),  
行号在 `commonMain/androidx/compose/material3/` 下.

## 1. M3E 改了哪五个子系统

官方在 `https://material.io` 首页把这一次更新写成五件事: 更鲜明的颜色, 有物理感的动效,  
自适应组件, 灵活的排版, 形状对比. 同一页把新增和更新的组件合计为 14 项, 并点名其中四项:  
工具栏, 拆分按钮, 进度指示器, 按钮组.

本仓库是四屏的检测信息展示应用, 没有表单密集页, 也没有需要多操作并排的页.  
按这个用法, 真正用得上的只有形状, 动效, 排版三项, 加上底栏, 顶栏, 卡片, 列表, 下拉刷新这五个组件的规格.  
按钮组, 拆分按钮, 工具栏, FAB 菜单在本应用里没有对应场景, 为用而用会多出没必要的交互.

核实程度: 已验证 (`https://material.io` 首页原文列出五件事与 14 项组件, 四项点名; 本仓库页面清单见 03).

## 2. 颜色

规范侧的要求是颜色更鲜明, 用更强的对比把重点拉出来. Compose 侧对应的函数只有一个:

- `expressiveLightColorScheme()` (sources jar `ColorScheme.kt:1172`).
- 深色没有对应函数, 同一个文件的 KDoc (`ColorScheme.kt:1166`) 写明深色用 `darkColorScheme()`.
- 这个浅色方案的实际内容是把 `onPrimaryContainer`, `onSecondaryContainer`, `onTertiaryContainer`,  
  `onErrorContainer` 四个角色换成 tone 30 的调色盘值, 其余角色与 `lightColorScheme()` 完全一样  
  (`ColorScheme.kt:1172-1179`).

也就是说, Compose 里的 "expressive 配色" 目前只是容器上的文字对比更强, 不是整套新调色盘.

`dynamicLightColorScheme` / `dynamicDarkColorScheme` (`androidMain/.../DynamicTonalPalette.android.kt:192,214`)  
仍是 M3 那套系统取色, 没有 expressive 版本. 选动态取色就不带那四个 tone 30 的调整.

核实程度: 已验证 (上述函数体与 KDoc 逐行读过).

## 3. 排版

规范侧: 类型刻度从 15 档变成 30 档, 15 档基线加 15 档强调 (emphasized).  
强调档字重更高, 其余属性基本不变; 官方明确写 "Material 组件默认不使用强调档, 要用就把同名的基线 token  
换成强调 token". 官方建议的用处是选中项, 主要操作, 标题这类需要拉层次的位置.  
出处: `https://m3.material.io/styles/typography/type-scale-tokens`.

Compose 侧对应关系:

| 项 | 说明 | 出处 |
|---|---|---|
| `Typography` 构造 | 30 个槽位, 15 基线加 15 强调 | sources jar `Typography.kt:111` 起 |
| 强调槽位命名 | 基线名加 `Emphasized` 后缀, 例如 `titleLargeEmphasized` | sources jar `Typography.kt:94-141` |
| 基线 `titleLarge` | 22sp, 行高 28sp, Regular | sources jar `TypeScaleTokens.kt:207-217` |
| 强调 `titleLargeEmphasized` | 22sp, Medium | sources jar `TypeScaleTokens.kt:436-443` |
| 基线 `bodyLarge` | 16sp, Regular | sources jar `TypeScaleTokens.kt:30-37` |

`Typography` 的构造函数是整表替换: 只写两个槽位, 其余 28 个仍取库默认值, 强调档也在其中.

核实程度: 已验证 (源码行号如上; 官方原文见上面那个规范页的 "Emphasized type style tokens" 一节).

## 4. 形状

规范侧: 形状档位扩到 8 档, 另有 35 个装饰形状的库, 形状可以随状态变形.  
Compose 侧三件事:

- 8 档槽位进 `Shapes` 构造 (`Shapes.kt:82-110`): `extraSmall`, `small`, `medium`, `large`, `extraLarge`,  
  `largeIncreased`, `extraLargeIncreased`, `extraExtraLarge`.
- 圆角值 (`ShapeTokens.kt:28-72`): 4dp, 8dp, 12dp, 16dp, 20dp, 28dp, 32dp, 48dp, 依次对应上面八档.
- 35 个装饰形状在 `MaterialShapes` (`MaterialShapes.kt`), 全部带 `@ExperimentalMaterial3ExpressiveApi`  
  (`MaterialShapes.kt:55` 起共四处).

`MaterialExpressiveTheme` 不传 `shapes` 时用 `Shapes()` (sources jar `MaterialTheme.kt:258`),  
也就是上面那八档的默认值. 组件自己的默认形状仍由各组件的 token 决定, 例如 filled card 用 `CornerMedium`  
(12dp, `FilledCardTokens.kt:32-33`), `ListItem` 用 `CornerExtraSmall` (4dp, `ListTokens.kt:54-55`).

核实程度: 已验证 (源码行号如上; 35 这个数字按 `MaterialShapes.kt` 里 `public val` 计数).

## 5. 动效

规范侧: 动效换成基于物理的弹簧模型, 分 spatial (会改变形状或位置的动效) 和 effects (颜色, 透明度这类不改变形状的动效),  
各分 fast, default, slow 三档. 出处: `https://material.io` 首页的 motion physics 与 `MotionScheme` API 参考.

Compose 侧: `MotionScheme` 接口 (`MotionScheme.kt`, 全文 287 行), 两个内置实现  
`standard()` (`MotionScheme.kt:123`) 和 `expressive()` (`MotionScheme.kt:132`), 都没有实验注解.  
六个取值点: `fastSpatialSpec`, `defaultSpatialSpec`, `slowSpatialSpec`, `fastEffectsSpec`,  
`defaultEffectsSpec`, `slowEffectsSpec`.

`MaterialTheme` 的 `motionScheme` 默认是 `standard()` (sources jar `MaterialTheme.kt:178`);  
`MaterialExpressiveTheme` 不传时默认 `expressive()` (`MaterialTheme.kt:257`).  
换主题入口这一步就把动效档换掉了, 组件内部走 `MaterialTheme.motionScheme` 的动画会跟着变.

自己写的动画 (页面转场, `animateItem`, `animateContentSize`) 不会自动接上, 要显式取 `MaterialTheme.motionScheme`.

核实程度: 已验证 (源码行号如上).

## 6. 组件规格

只列本应用用到的五个. 数值来自 sources jar 的 token 文件.

| 组件 | 规格 | 出处 |
|---|---|---|
| 底栏容器 | 高 80dp, 容器色 `surfaceContainer`, 高度 2 级阴影 | `NavigationBarTokens.kt:24-31,61-62` |
| 底栏选中指示器 | 56x32dp, 全圆角, 色 `secondaryContainer` | `NavigationBarVerticalItemTokens.kt:24-28`, `NavigationBarTokens.kt:36-43` |
| 小顶栏 | 高 64dp, 标题 `titleLarge`, 静止容器色 `surface`, 内容滚到其后时 `surfaceContainer` | `AppBarSmallTokens.kt:25-32`, `AppBarTokens.kt:28-30,49-50` |
| 填充卡片 | 容器色 `surfaceContainerHighest`, 0 级阴影, `medium` 形状 12dp | `FilledCardTokens.kt:24-31` |
| 列表项 | 容器色 `surface`, 标题 `bodyLarge`, 副标题 `bodyMedium`, 形状 `extraSmall` 4dp | `ListTokens.kt:48-49,54-55,126-127,320-321` |

底栏高度这一条值得单独说: 库里的 `NavigationBarHeight` 直接取 `TallContainerHeight`  
(`NavigationBar.kt:731-732`), 也就是 80dp. 只要用默认 `NavigationBar`, 尺寸已经是 M3E 的样子.

下拉刷新的 M3E 形态是形状变形的加载指示器, 不是圆形转圈:  
`PullToRefreshDefaults.LoadingIndicator` (`pulltorefresh/PullToRefresh.kt:635`), 带  
`@ExperimentalMaterial3ExpressiveApi`. 同文件的旧形态是 `PullToRefreshDefaults.Indicator` (`:582`).

核实程度: 已验证 (token 与函数行号如上).

## 7. 本仓库能用到的 API 与实验状态

| API | 用途 | 实验注解 | 出处 |
|---|---|---|---|
| `MaterialExpressiveTheme` | 主题入口 | 无 | `MaterialTheme.kt:238` |
| `MotionScheme.expressive()` | 动效档 | 无 | `MotionScheme.kt:132` |
| `expressiveLightColorScheme()` | 浅色配色 | 无 | `ColorScheme.kt:1172` |
| `ListItem(onClick / selected / checked, ...)` | 可交互列表行 | 无 | `ListItem.kt:341,421,507` |
| `PullToRefreshDefaults.LoadingIndicator` | M3E 下拉刷新形态 | 有 | `pulltorefresh/PullToRefresh.kt:635` |
| `LoadingIndicator` | 独立加载指示器 | 有 | `LoadingIndicator.kt:96` |
| `MaterialShapes` | 35 个装饰形状 | 有 | `MaterialShapes.kt:55` |
| `ButtonGroup` / `SplitButton` / `FloatingActionButtonMenu` / `FloatingToolbar` | M3E 新组件 | 无 | 各同名文件 |

带实验注解的三项, 按 [09-构建约定](../../../agents-cn/09-构建约定.md) 的版本分级政策,  
要先用再评估已知问题; 不带注解的可以按稳定 API 用.

核实程度: 已验证 (注解逐个 grep 过; `09-构建约定.md` 的 `版本分级` 一条在 `每次构建改动的禁令` 一节).
