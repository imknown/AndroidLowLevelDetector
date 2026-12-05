# Material 3 Expressive 规范符合度调查

> **状态**: **frozen**. 记写下时查到的现状与结论, 附出处; 更正就地补在原结论之后, 不回改旧结论.

- 调查者: WorkBuddy
- 模型: DeepSeek-V4.1-Flash
- effort: high
- 调查日期: 2026-11-29

## 一句话摘要

依赖侧不用动, 主题入口要换, 四屏没有一处真正跑在 M3E 上; 要严格贴规范, 改的是主题层一处, 壳两处,  
列表页四处, 设置页五处, 另外带出无障碍和 Toast 两处非主题问题.

## 分篇

| 编号 | 文件 | 内容 |
|---|---|---|
| 01 | [01-官方规范基线与 API 面](01-官方规范基线与API面.md) | 官方五个子系统的要求, 本仓库能用的 API, 实验注解状态 |
| 02 | [02-依赖与主题层现状](02-依赖与主题层现状.md) | 版本解析, `AppTheme()`, 排版, 配色, 形状, 动效, XML 主题 |
| 03 | [03-四屏逐条对照](03-四屏逐条对照.md) | 壳, Home / Others / Prop, Settings, 无障碍, 逐条差距表 |
| 04 | [04-改造清单与待决定项](04-改造清单与待决定项.md) | 分阶段改造清单, 验收草案, 要负责人定的六项 |

## 核心结论

1. 依赖不需要升级. `gradle/toml/android.toml` 的 `compose-bom` 条目解析出的 material3 已含  
   `MaterialExpressiveTheme`, `MotionScheme.expressive()`, `expressiveLightColorScheme()`, 三个都没有实验注解.  
   核实程度: 已验证 (BOM 的 pom 里 material3 依赖项, 与 sources jar 的 `MaterialTheme.kt:238`, `MotionScheme.kt:132`,  
   `ColorScheme.kt:1172`; 三个函数声明处无 `@Experimental*`).
1. 主题入口还是 `MaterialTheme`, 只传了 `colorScheme` 和 `typography`, 没传 `shapes` 和 `motionScheme`.  
   所以现在动效是 `standard()`, 形状是基线 8 档, 与 M3E 的动效取向不一致.  
   核实程度: 已验证 (`app/src/main/java/net/imknown/android/forefrontinfo/ui/theme/Theme.kt:331-334`;  
   sources jar `MaterialTheme.kt:178` 的 `standard()` 默认值).
1. 深色端没有官方 expressive 配色函数, 只有一个浅色的 `expressiveLightColorScheme()`.  
   深色要么沿用现有 `darkColorScheme()`, 要么自己按同样的思路改 `on*Container` 四个角色.  
   核实程度: 已验证 (sources jar `ColorScheme.kt:1166` 的 KDoc 写明深色用 `darkColorScheme`;  
   同文件 `1172` 起只有浅色版本).
1. 四屏没有一个地方用上 M3E 新增组件, 也没有一处动效接到 `MaterialTheme.motionScheme`.  
   核实程度: 已验证 (全仓 grep `ButtonGroup` / `SplitButton` / `LoadingIndicator` / `MaterialShapes` / `motionScheme`  
   在 `app/src/main` 零命中).
1. Home / Others / Prop 的卡片容器色是 `surfaceBright`, 与 filled card 的 token `surfaceContainerHighest` 不一致;  
   卡片标题 20sp Bold, 与 `titleLarge` 的 22sp Regular 和 `titleLargeEmphasized` 的 22sp Medium 都不一致.  
   核实程度: 已验证 (`ui/base/list/MyModelCard.kt:57-60,66-71`; `ui/theme/Type.kt:20-30`;  
   sources jar `FilledCardTokens.kt:24-25`, `TypeScaleTokens.kt:210-217,436-443`).
1. Settings 的手写开关行, 在现有 material3 里已有两个官方解: `ListItem` 的 `checked` 重载和  
   `verticalAlignment` 的断点式垂直排列; 只剩 "换行 summary 被当三行" 一条仍无参数可解.  
   核实程度: 已验证 (sources jar `ListItem.kt:267,507`; `ListItemDefaults.kt:545-553`;
   `app/src/main/java/net/imknown/android/forefrontinfo/ui/settings/SettingsScreen.kt:380-411` 的手写理由).
1. 底栏本身已经是 M3E 尺寸: 容器高 80dp, 选中指示器 56x32dp, 图标 24dp. 不合规的是图标只有一套 filled,  
   选中和未选中不换形.  
   核实程度: 已验证 (sources jar `NavigationBar.kt:731-732` 取 `TallContainerHeight`,
   `NavigationBarTokens.kt:61-62` 为 80dp, `NavigationBarVerticalItemTokens.kt:24-34`;
   四个 drawable 见 `app/src/main/java/net/imknown/android/forefrontinfo/ui/home/res/drawable/ic_home_24dp.xml` 等).
1. 严格贴规范会带出两处非主题问题: 状态圆点只靠颜色传达状态, 没有文字或语义;  
   反馈用平台 `Toast`, 而 M3 的轻量反馈组件是 `Snackbar`.  
   核实程度: 已验证 (`ui/base/list/MyModelCard.kt:74-84` 的 `Box` 无 `semantics`, 无 `contentDescription`;
   `ui/base/ext/ToastExt.kt:8-9`, 调用点 `ui/settings/SettingsScreen.kt:120,435`).

## 范围与方法

- 规范侧: `https://m3.material.io` 的 typography, shape, motion 页面, `https://material.io` 首页的 M3E 概览,  
  `https://developer.android.com` 的 `MaterialExpressiveTheme` 与 `MotionScheme` API 参考.
- 实现侧: `androidx.compose.material3:material3` 的源码包 (`material3-android-1.5.0-sources.jar`),  
  下文 "sources jar" 都指它, 行号在 `commonMain/androidx/compose/material3/` 下.
- 本仓库侧: `app/src/main` 的全部 Compose 代码, `ui/theme` 四份文件, 两份 XML 主题, 版本目录.
- 没有跑构建, 没有真机目检. 涉及运行时表现的判断都标了核实程度.
