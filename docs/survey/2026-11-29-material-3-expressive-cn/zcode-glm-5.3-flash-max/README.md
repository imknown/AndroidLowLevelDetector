# Material 3 Expressive 实装调查 (ZCode / GLM-5.3-Flash / max, 调查日期 2026-11-29)

> **状态**: **frozen**. 本目录记写下时查到的现状与结论, 附出处; 更正就地补在原结论之后, 不回改旧结论.

调查者: ZCode; 模型: GLM-5.3-Flash; effort: max; 调查日期: 2026-11-29.

调查范围: 在 "保证现有功能的前提下, 尽可能严格贴着官方 M3E 的风格和设计规范" (负责人原话) 的目标下,  
盘实装入口与前提, material3 1.5.0 的 Expressive API 面, 主题层与四个屏的现状, 待决定项.

## 分篇

1. [01-主题层现状与实装改造点.md](01-主题层现状与实装改造点.md): 主题入口, 排版, 配色, XML 层现状与 M3E 装配目标.
1. [02-material3-1.5.0-API面.md](02-material3-1.5.0-API面.md): 版本前提, 稳定与实验 API 清单, 新旧 ListItem 重载对照, 库的洞与边界.
1. [03-逐屏问题.md](03-逐屏问题.md): 共用壳, Home/Others/Prop, Settings, XML 层, 测试与回归面.
1. [04-待决定项与验收草案.md](04-待决定项与验收草案.md): 三个视觉口径决定项, 两个开放问题, 验收草案, 与 issues-cn 的关系.

## 核心结论

1. 实装前提已就绪: `gradle/toml/android.toml:22` 的 compose-bom 2026.11.01 把 material3 固定在 1.5.0,  
   实装入口 `MaterialExpressiveTheme` 与 `expressiveLightColorScheme()` / `MotionScheme.expressive()` 均为稳定 API.  
   核实程度: 已验证 (android.toml 原文, BOM POM 原文, sources jar 逐处行号, 见 02 第 1-2 节).
1. 库在 1.5.0 有三个默认值缺口: 深色端无 expressive 配色 (KDoc 指定 `darkColorScheme`), 排版默认仍是 M3 基线  
   (源码留 TODO), shapes 默认仍是基线 `Shapes()`. 严格贴规格时这三处必须自给值.  
   核实程度: 已验证 (ColorScheme.kt:1166, MaterialTheme.kt:258-259).
1. 四个屏都有规格外取值: 共用壳的 `TopAppBar` 覆盖色与 `None` 转场, Home/Others/Prop 的自写 `MyModelCard`  
   与状态点, Settings 的手写开关行与手挂 `clickable` 的行; XML 层无问题.  
   核实程度: 已验证 (逐条行号见 03).
1. `ListItem` 的样式参数面 (`verticalAlignment` / `shapes` / `colors` / `elevation` / `contentPadding`)  
   在 1.5.0 已进入 content lambda 式重载的默认值, 三个新交互重载额外收进点击与状态语义;  
   "换行 summary 被当三行" 仍无参数可解.  
   核实程度: 已验证 (ListItem.kt:139 / 260 / 341 / 421 / 507 参数表, 见 02 第 4 节).
1. `LoadingIndicator` / `MaterialShapes` / `Button` 部分 API 在 1.5.0 仍挂实验注解, 想用按版本分级政策收.  
   核实程度: 已验证 (grep 清单, 见 02 第 3 节).
1. Android 16 系统端 expressive 动态取色, 以及自写列表动效与 expressive motionScheme 的联动: 未核.  
   核实程度: 不确定 (核法见 04 第 2 节).
1. 待负责人决定三个视觉口径: 配色来源, 状态色取舍, Tab 转场.  
   核实程度: 已验证 (三处规格分叉的存在; 终选归负责人, 选项与代价见 04 第 1 节).
