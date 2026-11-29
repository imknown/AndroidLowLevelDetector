# Material 3 Expressive 实装调查 (MiniMax Code, MiniMax-M3.1-Flash, effort high)

> **状态**: **frozen**. 调查者: MiniMax Code. 模型: MiniMax-M3.1-Flash. effort: high. 调查日期: 2026-11-29.

同一目录下的 ZCode (GLM-5.3-Flash, max) 与 WorkBuddy (DeepSeek-V4.1-Flash, high) 两份调查的分篇内容都没有读, 这一份的结论独立得出.

## 摘要

要严格贴 Material 3 Expressive, 依赖层不用动: 项目已经通过 Compose BOM 2026.11.01 拿到 material3 1.5.0, 那是 M3E 主题 API 转正的版本.  
要改的是四层: 主题入口从 `MaterialTheme` 换成 `MaterialExpressiveTheme` 并补上动效与形状; 列表页的行从卡片换成 M3E 的 `ListItem`; 设置页的手写开关行与手画分隔线换成分段式列表; 排版放弃 legacy 观感还原.

## 分篇索引

| 分篇 | 讲什么 |
|---|---|
| [01-依赖与官方 API 面](01-依赖与官方 API 面.md) | material3 实际版本, M3E 稳定 API 与实验 API 的清单 |
| [02-主题层现状与改造点](02-主题层现状与改造点.md) | 主题入口, 配色, 排版, 形状, 动效, 扩展色板六处差距 |
| [03-四屏逐屏问题](03-四屏逐屏问题.md) | Home, Others, Prop, Setting 各自的问题与改法 |
| [04-改造顺序与待决定项](04-改造顺序与待决定项.md) | 五个实施单元, 六条要负责人定的事, 验收草案 |

## 核心结论

1. 依赖层不用改. 已验证 (证据: `gradle/toml/android.toml:22` 的 `compose-bom = "2026.11.01"`, 官方 BOM POM 里 material3 锁在 1.5.0, material3 发布说明把 1.5.0 的发布日期记作 2026-11-18).
2. 主题入口是第一个缺口. 已验证 (证据: `app/src/main/java/net/imknown/android/forefrontinfo/ui/theme/Theme.kt:331` 只传了 `colorScheme` 与 `typography`, 没有 `motionScheme` 与 `shapes`; M3E 的入口是 `MaterialExpressiveTheme`).
3. 三张列表页共用一套行组件, 所以 Home, Others, Prop 的问题完全一样. 已验证 (证据: `app/src/main/java/net/imknown/android/forefrontinfo/ui/AppRoot.kt` 里三个 tab 的 entry 都调 `MyModelListScreen`, 行组件是 `app/src/main/java/net/imknown/android/forefrontinfo/ui/base/list/MyModelCard.kt`).
4. 卡片行不是 M3E 的列表模式. 已验证 (证据: `app/src/main/java/net/imknown/android/forefrontinfo/ui/base/list/MyModelCard.kt:42` 用 `Card`, 容器色 `surfaceBright`, 零 elevation; M3E 的列表模式是 `ListItem` 的 expressive 与 segmented 变体, 1.5.0 已转正).
5. 状态圆点是自制控件, M3E 没有对应物. 已验证 (证据: `app/src/main/java/net/imknown/android/forefrontinfo/ui/base/list/MyModelCard.kt:81` 用 `CircleShape` 把半透明色块裁成圆点, 叠在标题右上角; M3E 表达状态用 leading 图标或 badge).
6. 设置页有三处手搓件要换掉. 已验证 (证据: `app/src/main/java/net/imknown/android/forefrontinfo/ui/settings/SettingsScreen.kt:373` 的 `SettingsSwitchRow` 手写开关行, 同文件 186 行的 `HorizontalDivider` 手画分隔线, 同文件 296 行的 `shapes.medium` 手搓分组容器).
7. 排版有一处明确冲突. 已验证 (证据: `app/src/main/java/net/imknown/android/forefrontinfo/ui/theme/Type.kt:18` 的注释写着 "Re-tune when Material 3 Expressive becomes available.", 同文件 21 行把 `titleLarge` 定成 20.sp 加粗, 理由是还原 legacy TextView).
8. 下拉刷新指示器可以换成 M3E 的 `LoadingIndicator`, 但那个 API 还是实验性的. 已验证 (证据: material3 发布说明 1.5.0 小节的 Remaining experimental APIs 列表含 `LoadingIndicator` 与 `PullToRefreshDefaults.LoadingIndicator`; 本项目现在用的是 `app/src/main/java/net/imknown/android/forefrontinfo/ui/base/list/MyModelListScreen.kt:104` 的 `PullToRefreshDefaults.Indicator` 加自定义配色).
9. 换配色不用动窗口主题 XML. 已验证 (证据: `app/src/main/java/net/imknown/android/forefrontinfo/base/resTheme/values/themes.xml` 与 `values-night/themes.xml` 里的 `AppTheme` 只带 `windowLightStatusBar` 与 `windowLightNavigationBar` 两个开关, 没有颜色项; 同目录 `themes.xml` 的注释也写着窗口层只管明暗标志).
10. 动态取色与 M3E 静态色板只能选一个. 假设 (依据: `app/src/main/java/net/imknown/android/forefrontinfo/ui/theme/Theme.kt:324` 在 Android 12+ 走 `dynamicDarkColorScheme` 与 `dynamicLightColorScheme`, 这两套配色不含 M3E 的色彩配置, 而官方 `MaterialExpressiveTheme` 参考页的示例是亮色 `expressiveLightColorScheme()` 配暗色 `darkColorScheme()`).

## 官方来源

- [Compose Material 3 发布说明](https://developer.android.com/jetpack/androidx/releases/compose-material3): 1.5.0 的新 API 与仍属实验的 API 清单.
- [MaterialExpressiveTheme 参考页](https://developer.android.com/reference/kotlin/androidx/compose/material3/MaterialExpressiveTheme.composable): 入口函数的四个参数.
- [MotionScheme 参考页](https://developer.android.com/reference/kotlin/androidx/compose/material3/MotionScheme): `expressive()` 与 `standard()`.
- [material3 包总览](https://developer.android.com/reference/kotlin/androidx/compose/material3/package-summary): `expressiveLightColorScheme()` 与 `MaterialShapes`.
- [Compose BOM 2026.11.01 的 POM](https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom/2026.11.01/compose-bom-2026.11.01.pom): material3 的解析版本.
