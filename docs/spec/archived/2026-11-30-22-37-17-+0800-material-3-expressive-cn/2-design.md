# 设计文档: material-3-expressive

> **状态**: living. 流程见 [13-工作流](../../agents-cn/13-工作流.md); 需求见 [1-requirements.md](1-requirements.md).

## 1. 风险分级

高: Material 3 Expressive 的 API 本仓库一行没用过 (生疏领域); 仓库没有界面自动化测试, 动效手感只能实机判.  
低: 纯取值替换 (容器色, 分隔线, 字阶), 编译期就能核.

## 2. 现状前提 (全部已验证, 行号对当前代码)

- 主题入口是 `MaterialTheme(colorScheme, typography = AppTypography)` (`ui/theme/Theme.kt:331-334`); 动态取色分支在 `:321-325`;  
  静态色板来自 `ui/theme/Color.kt`, 经 `lightColorScheme` / `darkColorScheme` 拼成 (`Theme.kt:36-110`); 四套对比度 scheme 注释保留着 (`:112-282`).
- `AppTypography` 只写两个槽位: `titleLarge` 20sp 加粗加 `includeFontPadding`, `bodyLarge` 16sp 加 `includeFontPadding` (`ui/theme/Type.kt:20-30`);  
  文件头注释 (`:9-19`) 写明是为了还原 View 版.
- 外壳: `TopAppBar` 强制 `surfaceContainer` (`ui/AppRoot.kt:154-156`); `NavigationBar` 每项一个图标 (`:162-169`);  
  tab 转场是 `None` (`:129-131`), 理由写在 `:125-128` 的注释里.
- 列表页: `PullToRefreshDefaults.Indicator` 带 legacy 配色覆盖 (`ui/base/list/MyModelListScreen.kt:104-110`); 页面底色 `surfaceContainer` (`:119`);  
  `animateItem()` (`:149`).
- 卡片: `Card(onClick = {})`, 0dp 阴影, 容器色 `surfaceBright` (`ui/base/list/MyModelCard.kt:49-60`); 标题 `titleLarge`, 详情 `bodyLarge` 配 `onSurfaceVariant`;  
  圆点 16sp 圆形叠在右上角 (`:74-84`), 颜色来自 `ExtendedColors`, 六个值都是 `0xD0` 开头 (`ui/theme/ExtendedColors.kt:27-37`).
- 设置页: 页面底色 `surfaceContainer` (`ui/settings/SettingsScreen.kt:161`); `SettingsGroup` 用 `surfaceBright` 加 `shapes.medium` (`:296-297`);  
  选择行, 链接行, 版本行是 `ListItem` 加 `Modifier.clickable`, 容器透明 (`:310-316`, `:222-228`, `:231-247`); 开关行手写, 88dp (`:386-411`);  
  分隔线 1.5dp 配 `surfaceContainer` (`:151-152`); 分类标题 `titleSmall` 配 `primary` (`:441-447`).

## 3. 设计点与方案取舍

API 事实抄自两份调查 (`docs/survey/archived/2026-11-29-material-3-expressive-cn/zcode-glm-5.3-flash-max/02-material3-1.5.0-API面.md` 与  
`docs/survey/archived/2026-11-29-material-3-expressive-cn/workbuddy-deepseek-v4.1-flash-high/01-官方规范基线与API面.md`, 都对着 material3 1.5.0 的 sources jar 核过);  
核实程度: 不确定. 待学习清单第 1 条先把它们对本机依赖核一遍.

**D1 主题入口**  
甲: `MaterialTheme` 换成 `MaterialExpressiveTheme(colorScheme, typography)`, `motionScheme` 与 `shapes` 不传, 取库默认 (动效 `expressive()`, 八档形状).  
好处: 稳定 API, 一处改动, 动效档与形状档跟着入口自动到位. 代价: 默认值从此绑在入口上, 要单独调某一档就得显式传参; 用户可见的变化是组件自带动画变弹.  
乙: 保留 `MaterialTheme`, 显式传 `motionScheme = MotionScheme.expressive()` (参数已验证存在, 默认是 `standard()`, 出处见上面 WorkBuddy 调查第 5 节).  
好处: 入口不动, 只想换动效时最省. 代价: 形状仍取旧默认的五档, 要八档得手拼 `Shapes`; 后来读代码的人得知道这份主题没走 Expressive 入口.  
推荐甲. 直接原因: 一处拿到动效与形状两个默认. 根本原因: Expressive 的默认值挂在它的入口上, 分散传参等于把默认值抄进本仓库养.  
失败退路: 甲编译不过 (入口签名与调查不符) 就退乙, 一处; 乙也不行就回退到现在的 `MaterialTheme`, 停下来问负责人.

**D2 静态配色**  
甲: 保留 `Color.kt` 色板. 核对浅色四个 `on*Container` 是不是 tone 30; 是就不动, 不是才照 `expressiveLightColorScheme()` 的做法改. 注释保留的四套 scheme 不动.  
乙: 浅色用 `expressiveLightColorScheme()`, 深色用 `darkColorScheme()`, 删 `Color.kt` 色板.  
推荐甲. 直接原因: 动态取色留下了, 静态色板只管 Android 12 以下和预览, 为这部分设备丢掉品牌绿不值.  
根本原因: Compose 里的 Expressive 配色只是四个容器文字角色换成 tone 30; `onPrimaryContainerLight` (0xFF354E16) 这类深色值看着本来就是 tone 30 (不确定, 待学习清单核).  
代价 (甲): 一次核对; 代价 (乙): Android 12 以下全应用变色, `Color.kt` 226 行连带删; 回退各一笔.

**D3 排版**  
甲: 删掉 `AppTypography`, 主题不传 `typography`, 取库默认的 30 档 (`titleLarge` 22sp Regular, 不带 `includeFontPadding`).  
`ui/theme/Type.kt` 文件留着, 文件头注释改成 "字阶取 Material 3 Expressive 的库默认, 不再还原 View 版"; 理由: R-3 的验收要核这份注释与改后的排版一致,  
文件留着才有落点, 只剩注释的 Kotlin 文件照样编译.  
乙: 只删两项 `includeFontPadding`, 留 20sp 加粗.  
推荐甲. 直接原因: R-3 规定还原 View 版的值不再留, 乙留了一项. 根本原因: 字阶是 Expressive 五个面之一, 半改半留等于两套并存.  
代价: 标题从 20sp 加粗变 22sp 常规字重, 条目高度跟着变 (FR-14 AC2 多行不截断不受影响, 实机看). 失败退路: 实机觉得标题太轻就回退乙, 两处, 并把 `titleLarge` 的取舍写进验收记录.  
实机看过之后, 负责人选保留原样: `titleLarge` 20sp 加粗与两项 `includeFontPadding` 都不动, `AppTypography` 留着,  
主题入口换成 `MaterialExpressiveTheme` 时照旧把 `typography` 传进去. 只换入口那一处.

**D4 顶栏容器色**  
甲: 删掉 `colors` 覆盖, 静止色取组件默认的 `surface`. 乙: 保留 `surfaceContainer`.  
推荐甲. 直接原因: 容器色由组件 token 定, 页面底色改成 `surface` 之后 (D8) 顶栏与页面同色. 根本原因: 那行覆盖是复刻 View 版 AppBarLayout 的. 回退: 一处.  
实机看过之后, 负责人选乙: `surfaceContainer` 那行覆盖回到 `TopAppBar`, 顶栏与页面留一层颜色差.

**D5 底栏图标**  
甲: 不动, 一项一个图标. 乙: 未选中线框, 选中实心, 新增四个 drawable.  
推荐甲. 直接原因: 图标形状是应用自己的资源, 库组件的选中指示器已经按 Expressive 规格走. 根本原因: 这条不是取值问题, 是画图标; 负责人要的话另开一个活. 回退: 不用.

**D6 tab 转场 (行为项)**  
甲: 保留 `None`. 好处: 切换零延迟, 快速连点也不会看到中间帧. 代价: 动效这一面贴不到 Expressive, 用户看不到任何过渡.  
乙: `NavDisplay` 的 `transitionSpec` 改成 `motionScheme.defaultEffectsSpec` 驱动的淡入淡出.  
好处: 切换有过渡, 动效这一面才算贴到 Expressive 的弹簧模型 (有物理感的动效是官方写的五件事之一, 出处见上面 WorkBuddy 调查第 1 节).  
代价: 切换多一段动画, 快速连点会看到中间帧; 目标界面立刻开始显示, FR-13 的 "先显示目标界面" 仍成立 (待学习清单第 4 条核时长).  
推荐乙. 直接原因: R-5 规定行为先改再看. 根本原因: `None` 是迁移期为了复刻 View 版的切换做的.  
决定点: 第一批实机确认. 失败退路: 实机看着别扭就回退甲, 一处; `defaultEffectsSpec` 在 `NavDisplay` 上编译不过也退甲, 并把这个限制写进验收记录.  
实机看过之后, 负责人选甲: 切换回到瞬切, 淡入淡出这一版撤掉.

**D7 下拉刷新指示器 (行为项)**  
甲: 保留 `Indicator`, 删掉 legacy 配色覆盖. 好处: 稳定 API, 升级零风险; 颜色跟着新配色走. 代价: 刷新时还是圆形转圈, 与 Expressive 差得最明显的一处没改.  
乙: 换 `PullToRefreshDefaults.LoadingIndicator` (实验注解, 结论见第 7 节). 好处: 形状变形的形态, 是四屏里最有辨识度的 Expressive 元素.  
代价: 实验 API, 升级 material3 可能改签名; FR-5 AC1 的可见性要在实机上核.  
推荐乙. 直接原因: 它是四屏里最显眼的 Expressive 元素. 根本原因: 圆形转圈是 View 时代的形态.  
决定点: 第二批实机确认. 失败退路: 改回甲, 一处.  
实机看过之后, 负责人选甲: 回到圆形转圈, 形状变形那一版撤掉.

**D8 卡片与页面的表面层级**  
甲: 卡片 `surfaceContainerHighest`, 页面 `surface`, 设置分组跟卡片. 乙: 现状 (`surfaceBright` 配 `surfaceContainer`).  
推荐甲. 直接原因: filled card 的 token 就是 `surfaceContainerHighest`. 根本原因: 现状是 View 时代 `MaterialCardView` 的延续, 没有语义.  
代价: 浅色下卡片从 "比页面亮" 变成 "比页面深", 这是 M3 的层级方向; 用户能看出来. 第二批实机看. 回退: 三处.  
实机看过之后, 负责人要"页面暗一档, 卡片亮一档"在两种模式都成立, 甲做不到: M3 的色调阶梯浅色越高越暗, 深色越高越亮.  
于是先按明暗分叉试过一版: 浅色页面 `surfaceContainerHigh` (92) 配卡片 `surfaceBright` (98), 深色页面 `surface` (6) 配卡片 `surfaceContainerHighest` (22).  
负责人拿官方图比对之后指出, 系统 Expressive 的做法是页面比控件暗一档、顶栏与页面同色, 也就是 develop 原本那一对: 页面 `surfaceContainer`, 卡片 `surfaceBright`.  
这一对在两种模式下都成立, 因为 `surfaceBright` 始终比 `surfaceContainer` 亮 (浅色 98 对 94, 深色 24 对 12), 不需要分叉, 分叉那一版撤掉.  
顶栏取 `surfaceContainer`, 与页面同色, 与官方截图里"顶栏不单独着色"的读法一致 (D4 的乙案正好是这个值).  
官方样本的颜色实测 (负责人下载到本机, 取各图的主色):
- Android System Intelligence 设置页: 页面 `#EEEFE3`, 分组卡 `#FBFAEF`, 顶栏区 `#EEEFE3` (与页面同一个色);
- At a Glance 设置页与 Apps in Search 设置页: 同样的 `#EEEFE3` 配 `#FBFAEF`;
- Phone by Google: 页面 `#F1F4F8`, 联系人卡 `#FFFFFF`;
- Compose M3 示例 app: 页面 `#F2EFE8`, 消息卡 `#FCFCFC`.
四处都是"页面暗一档, 控件亮一档, 顶栏跟页面同色", 与页面 `surfaceContainer` 配卡片 `surfaceBright` 同构.

**D9 圆点**  
只有一种走得通: 保留 `ExtendedColors` 的自定义色和 `0xD0` 透明度. 映射到 M3 角色走不通: FR-15 规定黄是中间档,  
M3 的 `tertiary` 在默认色板里不是黄. 读屏 (R-4): 圆点加 `contentDescription`, 新增三条字符串 (四份语言副本), 文案照 FR-15 的三档说法.

**D10 列表动效**  
甲: `animateItem()` 与 `animateContentSize()` 的 spec 都取 `MaterialTheme.motionScheme` 的 spatial 档. 取 spatial 不取 effects 的理由:  
这两个动画都改变位置或尺寸, 属于 spatial; effects 留给颜色与透明度那类.  
好处: 条目增删与高度变化的节奏跟组件内部动画一致. 代价: 两个调用点都要显式传参, 手感只能实机判.  
乙: 两个调用都不传参数, 用库自己的默认 spec. 好处: 零改动. 代价: 节奏跟主题的动效档不联动, 组件内部弹, 列表还是老节奏.  
推荐甲. 直接原因: R-3 规定动效取主题值. 根本原因: 这两个动画是迁移期手写的, 当年没有 `motionScheme` 可跟.  
失败退路: 实机觉得过快或过慢就回退乙, 去掉两处参数; 这条列为第二批实机确认的判定项.  
落地时按同一套分法细分: `animateItem` 的 `placementSpec` 与 `animateContentSize` 取 spatial 档,  
`animateItem` 的 `fadeInSpec` 与 `fadeOutSpec` 只改透明度, 按上面那条"effects 留给颜色与透明度"取 effects 档.  
实机看过之后, 负责人选乙: 两处参数去掉, 回到库默认节奏.

**D11 设置页的行与分隔线**  
甲: 选择行, 链接行, 版本行迁到 `ListItem(onClick = ...)` 重载, 去掉 `Modifier.clickable`; 分隔线去掉颜色与厚度覆盖; 开关行保留手写.  
乙: 行不动, 只换分组容器色.  
推荐甲. 直接原因: R-2 规定有库组件就用库组件, 交互重载把点击, 涟漪, 形状收进了组件. 根本原因: 当年手写是因为库里没有交互重载, 1.5.0 补上了.  
开关行不迁的理由: 换行的 summary 被当成三行, 库参数解不了. 代价: 行高与内边距按库默认变, 和开关行的 88dp 不再齐平;  
分隔线从 1.5dp 配 `surfaceContainer` 变成库默认; 第二批实机看. 回退: 这一页一次回, 行与分隔线同一笔.  
实机比对之后, 分隔线这一步本小姐先判错过一次: 在小图上按列扫描得出"分组内没有线", 于是把线全删了.  
放大 3 倍重看, 线是有的, 只是很淡: 参考图 y=448 那一行是 `#EEEDE2`, 上下卡片是 `#FBFAEF`, 差约 13 个亮度, 线宽 1 到 2dp.  
库默认那条 `outlineVariant` (浅色 `#CAC4D0`) 比参考线重得多, 所以也不用; 最终保留 develop 的取值: `surfaceContainer` 配 1.5dp, 与参考线同一档对比度.  
落地补记: 去掉容器透明覆盖后, 行会画上 `ListItem` 默认 `surface`, 把分组色盖住, 同页两个分组底色不一致; 实机看过之后保留 `Color.Transparent` 覆盖, 组件只承担点击、涟漪、形状, 容器仍透出分组色.

**D12 分类标题**  
不动. 已经取的是 token (`titleSmall` 配 `primary`). 无方案取舍.

## 4. 对照清单 (落实 R-2)

| 控件 | 归类 | 改后取值 | 设计点 |
|---|---|---|---|
| `Scaffold` (外壳) | 库组件 | 不动, 三段式与内边距避让照旧 (FR-12) | 无 |
| `TopAppBar` | 库组件 | 容器色 `surfaceContainer` (保留 View 版复刻的取值, 负责人实机定要这层色差); 标题字阶 `titleLarge` 20sp 加粗 | D4 |
| `NavigationBar` 与 `NavigationBarItem` | 库组件 | 不动 | D5 |
| `Icon` (底栏图标) | 库组件 | 颜色取 `LocalContentColor`, 不动 | D5 |
| `Text` (顶栏标题, 底栏标签) | 库组件 | 顶栏标题 `titleLarge` 20sp 加粗 (来自 `AppTypography`), 底栏标签取组件默认; 颜色取组件默认 | D3 |
| `NavDisplay` | 库组件 (navigation3) | 转场保持 `EnterTransition.None` 配 `ExitTransition.None` | D6 |
| `PullToRefreshBox` 与指示器 | 库组件 | `LoadingIndicator`, 颜色取库默认 | D7 |
| 列表页 `LazyColumn` | 库组件 | 底色 `surfaceContainer` | D8 |
| 设置页 `LazyColumn` | 库组件 | 底色 `surfaceContainer`; 内容内边距是内容设计, 不动 | D8 |
| `MyModelCard` | 自写保留: FR-14 规定一行是卡片, 不是列表项; 圆点要叠在标题上, `ListItem` 的槽位放不下 | 容器色 `surfaceBright`; 形状取 `Card` 默认; 0dp 阴影; 标题 `titleLarge`; 详情 `bodyLarge` 配 `onSurfaceVariant`; 内边距取 `R.dimen.item_card_padding` | D3, D8 |
| 圆点 | 自写保留: 叠在标题上 (FR-15) | 16sp, `CircleShape`, `ExtendedColors` 三色带 `0xD0` 透明度; 新增 `contentDescription` | D9 |
| `animateItem()` 与 `animateContentSize()` | 库 modifier | 不传 spec, 取库默认节奏 | D10 |
| `SettingsCategoryHeader` | 自写保留: 库里没有分类标题组件 | `titleSmall` 配 `primary`, 不动 | D12 |
| `SettingsGroup` | 自写保留: 库里没有分组容器 | 容器色跟卡片 `surfaceBright`; 形状 `shapes.medium` | D8 |
| 选择行, 链接行, 版本行 | 库组件 | 迁 `ListItem(onClick = ...)`, 容器保持透明覆盖以透出分组色 | D11 |
| `SettingsSwitchRow` | 自写保留: 换行 summary 被当三行 | 尺寸是行自己的值, 不动; 文字 `bodyLarge` 配 `onSurface`, `bodyMedium` 配 `onSurfaceVariant` | D11 |
| `HorizontalDivider` | 库组件 | 取库默认 | D11 |
| `AlertDialog`, `RadioButton`, `TextButton`, `Switch` | 库组件 | 不动 | 无 |
| `Toast` | 平台组件 | 不动 (R-8) | 无 |

## 5. 行为项清单 (落实 R-5)

每个行为项在 `3-tasks.md` 里对应一个负责人实机看效果的决定点; 定不留的回退成追加的 task.

| 行为项 | 改法 | 决定点 | 回退 |
|---|---|---|---|
| tab 切换转场 | `None` 改淡入淡出 (D6) | 第一批实机确认 | 改回 `None`, 一处; 已按这条回退 (task 6) |
| 下拉刷新指示器形态 | 圆形转圈改形状变形 (D7) | 第二批实机确认 | 改回 `Indicator`, 一处 |
| 列表条目增删与高度变化的动效 | 取 `motionScheme` (D10) | 第二批实机确认 | 改回默认参数, 两处 |

## 6. 分批 (落实 R-7)

| 批 | 动哪些文件 | 设计点 | 收尾 |
|---|---|---|---|
| 第一批: 主题层与外壳 | `ui/theme/Theme.kt`, `ui/theme/Type.kt`, `ui/theme/Color.kt` (只核对, 可能不动), `ui/AppRoot.kt` | D1, D2, D3, D4, D6 | 一个只做实机确认的 task, 勾选提交早于第二批 |
| 第二批: 列表页与设置页 | `ui/base/list/MyModelListScreen.kt`, `ui/base/list/MyModelCard.kt`, `ui/settings/SettingsScreen.kt`, 四份 `strings.xml` | D7, D8, D9, D10, D11 | 一个只做实机确认的 task |
| 调查: 彩蛋呈现 (R-8) | 无代码改动, 报告落本目录 | 无 | 独立 task, 放第二批之后 |

## 7. 实验性 API 结论 (技术补充项)

用一处: `PullToRefreshDefaults.LoadingIndicator`, `@OptIn` 只标在 `MyModelListScreen.kt` 的调用处.  
不用: `MaterialShapes` (装饰形状与信息展示不搭), `LoadingIndicator` (本应用没有独立的加载场景).  
依据 [09-构建约定](../../agents-cn/09-构建约定.md) 的版本分级政策 (按同一精神): 研究过, 它在 1.5.0 的实验注解位置两份调查都核过;  
已知问题是升级 material3 可能改签名, 变更点只有一处, 编译期就暴露; 退路是改回 `Indicator`.

## 8. 覆盖映射

| `R-` | 设计节 | task |
|---|---|---|
| R-1 | D1, D2 | task 1 |
| R-2 | 第 4 节对照清单 | task 16, task 19, task 20, task 22 |
| R-3 | D3, D4, D8, D10, 第 4 节 | task 1, task 2, task 5, task 7, task 8, task 9, task 12, task 13, task 14, task 18 |
| R-4 | D9 | task 11 |
| R-5 | 第 5 节行为项清单 | task 3, task 4, task 6, task 10, task 15, task 17 |
| R-6 | 约束: 不动 ViewModel, 数据流, `SettingsStore`; 第 4 节里没有一处碰它们 | task 10 |
| R-7 | 第 6 节分批 | task 4, task 15 |
| R-8 | 第 6 节调查 task | task 21 |
| R-9 | D4, D5, D11, 第 4 节 (tab 顺序, 条目, 整行点击都不动) | task 2, task 5, task 12, task 13, task 14, task 18, task 19, task 20 |
| R-10 | 约束: 不动 `minSdk` 所在的 `gradle/toml/build.toml`; 动效只取库默认档 | task 22 |

## 9. 待学习清单

1. 用规划查询通道的 `completion` 对本机依赖核五个符号存在: `MaterialExpressiveTheme`, `MotionScheme.expressive`, `expressiveLightColorScheme`,  
   `PullToRefreshDefaults.LoadingIndicator`, `ListItem` 的 `onClick` 重载.
1. `Color.kt` 浅色四个 `on*Container` 是不是 tone 30 (对着 `expressiveLightColorScheme()` 的函数体比).
1. 1.5.0 有没有 `dynamicTonalPalette` (决定动态取色路径能不能补上四个容器文字角色).
1. `motionScheme` 各档的实际时长, 用来判 D6 对 FR-13 "先显示目标界面" 的影响.
1. 删掉 `includeFontPadding` 之后中文字体的行高观感 (实机).
