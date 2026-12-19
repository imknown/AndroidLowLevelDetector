# 设计文档: adaptive-layout

> **状态**: living. 流程见 [13-工作流](../../agents-cn/13-工作流.md); 需求见 [1-requirements.md](1-requirements.md).  
> 参考调查: [自适应布局调查](../../survey/2026-11-29-adaptive-layout-cn/README.md);  
> 基线设计: [material-3-expressive 的 2-design.md](../../spec/archived/2026-11-30-22-37-17-+0800-material-3-expressive-cn/2-design.md).

## 1. 风险分级

高: 新壳与窗口分档 (D1, D2, D3), 大屏列表网格 (D4), 栏的滚动联动 (D6), 键鼠焦点与快捷键 (D8, D9, D10), 右键菜单与触屏触发 (D11), 内容缩放 (D13).  
这些设计点碰到外壳, 滚动, 焦点, 输入与手势, 都属于核心交互或本仓库没用过的库能力, 每条都摆两种做法与退路.  
低: 设置页与对话框宽度上限 (D5), 滚动条接线 (D7), 复制文本格式与剪贴板调用 (D12), 验收与截图流程 (第 9 节), 字符串与预览的机械更新.  
这些只是取值与样板, 不引入新的行为分支, 写一句 "无方案取舍" 加理由.

## 2. 现状前提 (全部按当前分支核对, 行号对当前文件)

下文的 `ui/...` 路径相对 `app/src/main/java/net/imknown/android/forefrontinfo/`; 依赖版本的真值源在 `gradle/toml/` 下五份文件里, 正文不复述版本号.

- **入口与主题**: `ui/MainActivity.kt:21-84` 是单 Activity, `:36` 按应用主题设窗口主题, `:48-62` 调 `enableEdgeToEdge` 用透明系统栏并关闭导航栏对比度强制, `:75-79` 提供 Metro 工厂, `LocalThemeMode` 与 `LocalScrollBarMode`, `:80-81` 套 `AppTheme` 后调 `AppRoot()`.  
  `ui/theme/Theme.kt:295-296` 定义 `LocalThemeMode`, `:302-348` 的 `AppTheme` 在 `:323-337` 选动态取色或静态色板, 在 `:339-342` 调 `MaterialExpressiveTheme(colorScheme, typography = AppTypography)`.  
  `ui/theme/Type.kt:22-32` 的 `AppTypography` 只写 `titleLarge` (20sp 加粗) 与 `bodyLarge` (16sp) 两项, 都带 `includeFontPadding`; 这是上一期实机确认保留的值.
- **外壳与导航**: `ui/AppRoot.kt:54-66` 列出四个顶层 tab 的顺序 Home, Others, Prop, Settings 及各自的图标与标签资源.  
  `:82` 用 `rememberSaveable` 存 `currentTabIndex`, `:87` 夹到合法下标; `:91` 为每个 tab 建一条 `rememberNavBackStack`, `:96-99` 用保存状态与 ViewModelStore 两个装饰器, `:102-115` 为每个 tab 生成 `NavDisplay` 条目; `:122-134` 渲染当前 tab 的条目, 返回直接 `finish()`, tab 转场在 `:131-133` 固定为 `EnterTransition.None togetherWith ExitTransition.None`.  
  `ui/AppRoot.kt:144-180` 的 `AppRootShell()` 是单个 `Scaffold`: `:156-161` 的 `TopAppBar` 强制容器色 `surfaceContainer`, `:164-175` 的 `NavigationBar` 固定四项, `:171` 的图标 `contentDescription = null`, `:177-179` 把 `innerPadding` 以 `Modifier.padding(innerPadding)` 交给内容.  
  当前没有 `NavigationRail`, `WindowSizeClass` 或滚动隐藏的接线 (issue [#39](../../dev/issues-cn/07-UI与无障碍/39-无自适应布局.md):11-24, [#38](../../dev/issues-cn/07-UI与无障碍/38-工具栏不随滚动隐藏.md):9-20); 仓库今天也没有 `Screen` 枚举或 `NavHost`, 导航用的是 Navigation 3 的四个 `NavKey` (`ui/navigation/NavKeys.kt:10-20`) 与 `rememberNavBackStack`.
- **三张列表页**: `ui/base/list/MyModelListScreen.kt:40-41` 定义 `LocalScrollBarMode`, `:48-78` 的 `MyModelListScreen` 收集 `models` 与 `isLoading`, 在 `:60` 调幂等的 `viewModel.init()`, `:65` 收集滚动条偏好.  
  `:83-160` 的 `MyModelListContent` 在 `:92` 建下拉刷新状态, `:94` 建 `rememberLazyListState()`, `:96-112` 的 `PullToRefreshBox` 带自定义配色的 `PullToRefreshDefaults.Indicator` (`:105-111`), `:114` 取 `scrollIndicatorState`, `:115-158` 是单列 `LazyColumn`.  
  `:121` 页面底色取 `surfaceContainer`; `:123-127` 仅在 `scrollBarMode.drawsScrollBar` 时挂 `Modifier.nonInteractiveScrollbar`; `:131` 上下内边距 12dp, `:133-135` 条目间距 12dp; `:137-157` 用 `key = { it.key }`, `contentType = { it.type }` 与 `animateItem()`; `:153-155` 每张卡片左右内边距 12dp.  
  `base/MyApplication.kt:36-46` 的 `ScrollBarMode` 只有 `Normal` 让 `drawsScrollBar` 为真; 设置流在 `ui/settings/repository/SettingsStore.kt:72-76`, 初值在 `:117-136`, 写入口在 `:149-152`.
- **卡片**: `ui/base/list/MyModelCard.kt:45-52` 的 `Card(onClick = {})` 只有波纹, 没有任何点击动作或长按动作; `:54` `fillMaxWidth()`, `:58` `animateContentSize()`, `:60` 阴影 0dp, `:63-65` 容器色 `surfaceBright`.  
  `:67-69` 内边距取 `R.dimen.item_card_padding` (10dp, `ui/base/list/res/values/dimens.xml:3`); `:70-93` 标题在 `Box` 里 `fillMaxWidth()` (`:75`), 状态圆点 16sp 在 `:38` 定义, 在 `:83-92` 叠在 `TopEnd` 并带 `contentDescription`; `:96-100` 内容是 `bodyLarge` 配 `onSurfaceVariant`, 没有 `maxLines` 截断.  
  `ui/base/list/MyModel.kt:17-29` 的 `MyModel` 只有 `title`, `detail`, `color`, `type` 与派生 `key`; 标题文本由 `ui/base/list/MyModelCard.kt:108-111` 的 `asText()` 解析资源.
- **设置页**: `ui/settings/SettingsScreen.kt:77-124` 的 `SettingsScreen` 收集主题, 滚动条, 两个开关与版本信息; `:127-283` 的 `SettingsContent` 在 `:143-144` 用 `rememberSaveable` 存两个对话框开关, `:154` 建 `rememberLazyListState()`, `:157-175` 是单列 `LazyColumn`.  
  `:161` 页面底色 `surfaceContainer`, `:163-167` 滚动条接线同列表页, `:170-174` 左右与底部内边距; `:176-249` 三组分类与分组, `:290-301` 的 `SettingsGroup` 用 `surfaceBright` 加 `shapes.medium` 并 `fillMaxWidth()`; 选择行与链接行是透明容器的 `ListItem` (`:310-319`, `:222-228`), 开关行是手写 `toggleable` 行 (`:391-416`), 最小高度 88dp (`:398`).  
  两个对话框在 `:252-282` 由 `:336-374` 的 `SettingsChoiceDialog` 呈现, 内部是 Material 3 的 `AlertDialog` (`:346`) 加单选项列 (`:350-369`), 取消按钮是 `TextButton` (`:371-373`); 当前没有宽度上限. 外链打开在 `:433-442`.
- **字符串与导航键**: 四个 tab 标签分别定义在 `ui/home/res/values/strings.xml:3`, `ui/others/res/values/strings.xml:3`, `ui/prop/res/values/strings.xml:3`, `ui/settings/res/values/strings.xml:3`; 设置页字符串在 `ui/settings/res/values/strings.xml:3-67`; 四个导航键在 `ui/navigation/NavKeys.kt:10-20`.
- **依赖与构建**: 仓库没有根 `gradle/libs.versions.toml`, 版本目录拆在 `gradle/toml/` 下五份文件 (见 [09-构建约定](../../agents-cn/09-构建约定.md):82-86); `gradle/toml/android.toml:22` 钉 compose-bom, `:73-94` 列出 Compose 与 AndroidX 依赖, 其中没有 adaptive, window 或 window-size-class 条目, `:108` 是 compose bundle.  
  `app/build.gradle.kts:133-139` 引入 AndroidX 依赖, `:31-42` 手工登记十个资源目录, `:51` 过滤列出的三种 locale 并另含默认英语, `:114-119` 记着 lint 基线;  
  `gradle/toml/build.toml:8-18` 定 `minSdk`, `compileSdk`, `targetSdk`; `app/src/main/AndroidManifest.xml:23-31` 的 Activity 是 `singleTop`, 没写方向, 宽高比或可缩放限制.  
  1-requirements 的技术补充项 (`1-requirements.md:152-156`) 已核对本机依赖版本清单 (BOM) 的缓存: 清单里有 `material3-window-size-class` 与 `material3-adaptive-navigation-suite`, 没有 `androidx.window`.  
  依赖写法受 [09-构建约定](../../agents-cn/09-构建约定.md):8-18 管: 只写进 `gradle/toml/` 对应文件, 模块脚本用访问器, 不写裸坐标, 正文不复述版本号.
- **测试与预览**: `app/src/test` 与 `app/src/androidTest` 没有 Compose UI 测试 (调查 [05-待办与建议](../../survey/2026-11-29-adaptive-layout-cn/minimax-code-minimax-m3.1-flash-high/05-待办与建议.md):39 也写明 UI 自动化测试另立 issue); 现有单测是检测逻辑, mapper 与视图模型层的 JUnit 4 或 Robolectric (测试栈见 [16-测试栈与检测执行](../../agents-cn/16-测试栈与检测执行.md):9-30).  
  预览共四个文件, 每个浅色与深色成对: `ui/AppRoot.kt:184-202` 的 `AppRootShellPreview`, `ui/base/list/MyModelListScreen.kt:164-176` 的 `MyModelListContentPreview`, `ui/base/list/MyModelCard.kt:134-143` 的 `MyModelCardPreview`, `ui/settings/SettingsScreen.kt:456-484` 的 `SettingsContentPreview`.  
  构建与检查命令在 [11-构建与验证](../../agents-cn/11-构建与验证.md):8-13.

## 3. 外壳与窗口分档

### D1 外壳路线 (高风险)

- **甲 自建外壳**: 改 `ui/AppRoot.kt` 的 `AppRootShell()`, 按宽度档分支: 紧凑宽度继续用现有 `Scaffold` 加 `TopAppBar` 加 `NavigationBar`; 中等与展开宽度改成 `Row` 包起始侧的 `NavigationRail` 与另一侧带 `TopAppBar` 的 `Scaffold` (常见界面中起始侧是左侧), 内容插槽只写一份.  
  宽度档来源只在 `gradle/toml/android.toml` 加 BOM 覆盖的 `material3-window-size-class` 条目, 并在 `app/build.gradle.kts` 的 AndroidX 区用访问器引用, 不写裸坐标.  
  好处: R-1 的中等与展开都固定用边栏, 紧凑仍是底栏; 现有顶栏, 底栏与 `Scaffold` 骨架能保留, 改动集中在外壳与页面内边距参数; D6 的栏滚动与 insets 可以完全按本设计控制; 预览只要传入宽度档参数就能看各档.  
  代价: 改动落在 `ui/AppRoot.kt`, 新建的宽度档与栏状态文件, 以及四个页面的内边距接线; 用户会看到导航位置, 顶栏与列表宽度随窗口宽度变化; 需要自己处理 `NavigationRail` 与右侧 `Scaffold` 并排时的 insets 消费与短窗口溢出; 宽度档入口若带实验注解, 按 [07-代码规则](../../agents-cn/07-代码规则.md):32-34 要先报告负责人; R-1, R-2, R-3, R-4, R-6, R-9 的验收和四个预览都受影响; 回退只需还原 `ui/AppRoot.kt` 与依赖条目.
- **乙 官方 `NavigationSuiteScaffold`**: 加 BOM 覆盖的 `material3-adaptive-navigation-suite` 条目, 把 `AppRootShell()` 换成 `NavigationSuiteScaffold`, 现有 `TopAppBar` 挪进内容区, 底栏或边栏交给脚手架自动切.  
  好处: 导航形态与它自身的 insets 由官方组件负责, 自己少写一层布局; 库还覆盖折叠姿态与桌面形态; 内容插槽是固定的单个, 换形态时页面调用点不移动, 状态保留压力比甲小.  
  代价: 它本身就是一个 `Scaffold`, 现有顶栏与三段式骨架要重排, 用户看到的顶栏高度, 底色与内容区避让都可能变化; 默认在展开宽度选什么形态要核对, 若不是边栏就得再用宽度档固定 `layoutType`, 等于仍拿回宽度分档; D6 的顶栏滚隐, 底栏更快收起与动态底部内边距还得在它的 `innerPadding` 上再包一层; 主题在 `MaterialExpressiveTheme` 下的顶栏颜色与焦点态要重看; 依赖多出整套 adaptive 导航组件; R-1, R-4, R-7, R-9, R-10 和四个预览都要重验; 回退要还原 `ui/AppRoot.kt` 与依赖.
- **对比原型计划**: 甲与乙各做一套可独立编译安装的对比原型, 只覆盖外壳与窗口宽度档换形态, 复用现有 Home, Others, Prop, Settings 四个页面; 网格, 栏滚动收起, 焦点装饰, 菜单与缩放都不进原型.  
  每套原型留一份 Foss debug 安装包, 以及紧凑, 中等, 展开三档宽度的浅色与深色截图, 放到 `.agents/temp/` 下; 对比时走一遍 600dp 与 840dp 边界两边的切换, 顶栏高度与底色, 内容区避让, 窄拖宽与分屏, 以及从右到左方向; 乙还要单独记录库默认在展开宽度给出的是边栏还是别的形态.  
  两套原型各是一个独立的 3-tasks task 和检查点提交; 负责人看完两组安装包与截图后选定一条路线,  
  由清理 task 删掉未选路线的实现与该路线独有的依赖; 未选路线的检查点不进入最终提交,  
  选定结果写回 D1 与第 12 节; 选乙时同时在 D6a 与 D6b 补上在 `NavigationSuiteScaffold` 上的做法, 再走设计确认.
- **当前倾向乙**. 直接原因: 负责人倾向尽可能使用 Material 3 Expressive 默认规范与官方组件, 乙的导航形态, insets 与形态切换由官方脚手架承担, 后续升级主要跟着库走.  
  根本原因: 自建外壳要长期维护 insets 与栏行为的细节, 官方默认组件把这些细节收在自己手里, 升级收益更大.  
  选型时要重点看乙的两处风险: 默认在展开宽度是否给出边栏, 不符合 R-1 时是否只需固定 `layoutType`; D6 的顶栏滚隐与底栏更快收起在乙的 `innerPadding` 上怎么接, 是否能用官方默认滚动行为. 甲的长处仍是 R-7 与 R-4 的栏偏移, 底部留白控制更直接, 作为对比原型与乙的退路.
- **失败退路**: 甲编译不过或宽度档入口不被接受时, 先换用 BOM 覆盖的 adaptive 库窗口入口; 仍不行就退乙, 只改 `ui/AppRoot.kt` 与依赖; 乙的默认形态或 insets 不满足 R-1 与 R-4 时, 先用宽度档固定 `layoutType` 并补内边距接线, 仍不满足就退甲; 两者都走不通就停下来问负责人.

### D2 窗口宽度分档与形态映射 (高风险)

- **甲 `material3-window-size-class` 的三档宽度**: 用一个内部枚举 `AppWidthClass` 暴露 Compact, Medium, Expanded, 以 600dp 与 840dp 为界, 在 Compose 根部读取并用 `LocalConfiguration.current` 作重算键, 窗口宽度变化时重新取档.  
  好处: 断点就是 R-1 与调查里写的三档 (`docs/survey/2026-11-29-adaptive-layout-cn/workbuddy-deepseek-v4.1-flash-high/06-差距与建议.md:52-54`), 只加一个 BOM 覆盖的条目; 页面布局的 1200dp 列数细分只作用在 `AppWidthClass` 派生值上, 不扩散到外壳.  
  代价: 改动在 `gradle/toml/android.toml`, `app/build.gradle.kts`, 新建的宽度档文件与 `ui/AppRoot.kt`; 用户看到的是外壳在 600dp 与 840dp 处换形态; R-1 与 R-2 的验收直接依赖它; 若入口是实验 API, 按 07 要先问负责人; 回退改回一个入口函数加删依赖条目.
- **乙 `material3-adaptive` 的窗口自适应信息**: 用 BOM 覆盖的 adaptive 库入口读取窗口信息, 再把它的五档宽度映射进三档外壳 (大档与特大档并进 Expanded).  
  好处: 五档信息直接给到 1200dp 与 1600dp 的分界, 以后要做更多列或桌面形态时不用换源.  
  代价: 多引入 adaptive 一组依赖, 函数名按调查记的发布说明是 `currentWindowAdaptiveInfoV2()` 且旧入口已被弃用 (`docs/survey/2026-11-29-adaptive-layout-cn/workbuddy-deepseek-v4.1-flash-high/06-差距与建议.md:54-55`), 本仓库还没用过这套 API; 五档在要求里没有对应形态, 仍需映射, 复杂度只增不漏; 用户可见变化与甲相同; R-1, R-2 与预览同样受影响; 回退改回甲并把映射删掉.
- **推荐甲**. 直接原因: R-1 只需要三档宽度, 额外引入五档信息还要再压成三档, 多一层没有对应的需求. 根本原因: 本期的形态决定都集中在三个宽度档和列表列数上, 用一个窄入口封装, 以后换库只改这一个文件.  
  失败退路: 若三档入口不可用或不满足窗口缩放时的更新, 换乙并把映射写在同一个宽度档文件里; 仍取不到宽度就退回读当前窗口可用宽度再套同样断点, 并把这个限制记进验收.

下面这张表把宽度档, 导航形态与页面布局固定下来, 数值单位是 dp, 落到代码里放在一个常量文件:

| 当前窗口宽度 | 宽度档 | 导航形态 | Home, Others, Prop 列数 | 列表内容最大宽度 | 设置页宽度上限 |
|---|---|---|---|---|---|
| 小于 600 | Compact | 底栏 | 1 | 不设限 | 不设限 |
| 600 到 839 | Medium | 导航边栏 | 1 | 单列 640 | 840 |
| 840 到 1199 | Expanded | 导航边栏 | 2 | 内容区总宽 1280 | 840 |
| 1200 及以上 | Expanded | 导航边栏 | 3 | 内容区总宽 1280 | 840 |

窗口宽度是当前窗口的宽度, 不是设备宽度: 分屏取分屏那一半, 自由窗口缩放到 600dp 以下就回到底栏, 折叠展开按新的宽度重取一次档, 全程不重启应用 (R-2).  
横屏手机宽度可能落进 Medium, 此时用边栏与单列; 竖屏平板宽度落进 Expanded, 用边栏与多列; 1:1 折叠屏内屏 802dp 落在 Medium, 4:3 折叠屏内屏 1024dp 落在 Expanded.

### D3 换档时页面状态保留 (高风险)

当前 tab 下标靠 `rememberSaveable` (`ui/AppRoot.kt:82`), 每条返回栈与装饰器在 `ui/AppRoot.kt:91-115`, 页面滚动状态在 `ui/base/list/MyModelListScreen.kt:94` 与 `ui/settings/SettingsScreen.kt:154`, 检测状态在条目级 ViewModel 里; Activity 重建时这些机制已能保住状态 (FR-13 AC4).  
每一条 tab 的 `NavBackStack` 与两个装饰器原样保留, 每条浏览记录仍各自独立, 切 tab 仍显示缓存且不重跑检测 (R-5).  
外壳的难点是自由窗口拖动或折叠展开时宽度档在原进程内连续变化, 如果外壳分支包住 `NavDisplay` 的调用点, 换分支会销毁并重建页面, 滚动位置, 检测中的界面状态与焦点都会丢, R-3 就不过.

- **甲 `movableContentOf` 托管内容**: 在 `AppRoot` 用 `movableContentOf` 把 `NavDisplay` 与当前页面包成一份可移动内容, 紧凑与边栏两个外壳分支都调用同一份实例, 分支只换外围栏的摆放.  
  好处: 改动只在 `ui/AppRoot.kt`, 两个分支各自保留完整的 `Scaffold` 或 `Row` 写法, 内容实例在调用点之间移动时 Compose 保留其状态, 这是 Compose 给自适应布局准备的常规工具.  
  代价: 需要核对焦点, 弹窗与保存状态附加器在移动后仍有效; 用户可见的是宽度跨档时 tab, 滚动与检测不跳; R-3 与 R-5 的验收依赖这条; 四个预览与现有入口都受影响; 回退到乙要重写外壳布局函数.
- **乙 单一外壳布局里固定内容调用点**: 自己写一个布局组合, 始终在同一个子节点位置调用页面内容, 只按宽度档把栏放在上方, 下方或左侧, 自己算内容内边距.  
  好处: 内容调用点在源码里只有一处, 不存在移动或销毁, 状态保留最直接.  
  代价: 要自己重写 `Scaffold` 的测量, 放置与 insets 计算, 或把现有 `Scaffold` 包在一个固定布局里只换栏位; 代码量与后续维护面比甲大; 用户可见行为同甲; R-1, R-4, R-3 与预览都受影响; 回退到甲要删掉自写布局.
- **推荐甲**. 直接原因: 现有 `Scaffold` 骨架已经稳定, `movableContentOf` 能在不重写布局测量的前提下保住 `NavDisplay` 实例. 根本原因: 状态丢失的风险来自内容组合树在分支之间被销毁, 把内容做成可移动实例直接消掉这个风险源, 而不必重新实现一套脚手架.  
  若外壳选乙, `NavigationSuiteScaffold` 的内容插槽位置固定, 页面内容不随导航形态移动, 本节的状态保留方案主要服务甲的自建外壳; 选乙时只需核对库切换形态时内容与返回栈不重建.  
  失败退路: 若实机在宽度切换或旋转时发现滚动或焦点状态仍丢, 退乙, 改走单调用点布局; 若连焦点都保不住, 在 `AppRoot` 记住当前 tab (`ui/AppRoot.kt:82`) 已足够, 列表位置由页面自己恢复, 但必须先复现并报告, 不在页面里塞额外状态.

## 4. 大屏页面布局

### D4 列表网格与宽度上限 (高风险)

`Home`, `Others`, `Prop` 三页共用 `ui/base/list/MyModelListScreen.kt:83-160`, 所以网格只改一处; 卡片文本保持 `titleLarge` 与 `bodyLarge` 的默认换行, 不加 `maxLines` 或省略号 (FR-14 AC2).

- **甲 固定列数**: 所有宽度都用 `LazyVerticalGrid`, 列数按 D2 表取 1, 1, 2, 3, 中等单列与展开内容区用外层居中容器加 `widthIn(max = ...)`; 卡片之间与四周统一 12dp 间距, 中等单列容器上限 640dp, 展开内容区上限 1280dp.  
  好处: 列数与验收表一一对应, 实机核对只要看 600, 840, 1200 三个宽度; 只用一个滚动容器类型, 宽度跨档时滚动状态仍是同一种 `LazyGridState`; 能保留 `key = { it.key }`, `contentType = { it.type }` 与逐项动画.  
  代价: 改动在 `ui/base/list/MyModelListScreen.kt` 的列表容器, `PullToRefreshBox` 内部, 滚动条接线与卡片左右内边距; 用户看到的是展开宽度两列或三列, 中等单列居中且不再铺满; R-9, R-3, R-4 与三个列表页的预览受影响; `LazyGridState` 的滚动条扩展与网格里的 `animateItem()` 要先核对存在性; 回退改回 `LazyColumn` 单列加宽度上限.
- **乙 自适应最小单元宽度**: 所有宽度也用 `LazyVerticalGrid`, 但用 `GridCells.Adaptive` 给一个最小卡片宽度, 让列数随内容区宽度自动涨落, 外层同样加内容区上限.  
  好处: 不用维护 840 与 1200 两个列数阈值, 更宽的窗口自动多一列, 卡片宽度始终接近最小单元.  
  代价: 中等宽度 720dp 左右的内容区可能已经排成两列, 与 D2 表不一致, R-9 验收描述的是展开宽度多列, 但用户会在 1:1 折叠屏看到两列; 列数随窗口宽度连续变化, 实机矩阵核对更难写清; 改的文件与受影响验收同甲; 回退改回甲.
- **推荐甲**. 直接原因: R-9 的验收与 R-6 的设备矩阵需要可预期的列数, 固定列数让每个设备上的结果可复述. 根本原因: 卡片内容有长标题与多行内容, 固定列的阅读顺序与宽度上限比自动列数更容易保证行长不过长与顺序稳定.  
  失败退路: 若网格与下拉刷新或滚动条冲突且短期内修不好, 先退回 `LazyColumn` 单列加居中宽度上限, 只满足卡片不整宽, R-9 的多列部分记为缺口并向负责人报告, 不把缺口藏进验收.
- **顺序与状态**: 网格按行从左到右填, 与原检测清单顺序一致; `key` 与 `contentType` 保持原样, 卡片状态圆点与颜色语义不变; tab 选中态仍由 `ui/AppRoot.kt:82-87` 的 `currentTabIndex` 驱动, 不随列数变化; 卡片焦点以模型 `key` 为身份, 换列数后若焦点丢失, 在列表页用 `FocusRequester` 尝试回到同一个 key 的卡片 (待学习第 5 条核对网格焦点 API), 回不到就接受获取焦点位置重置, 不把焦点当成持久选中态.
- **设置页与卡片的宽度**: 卡片在列内仍 `fillMaxWidth()` (`ui/base/list/MyModelCard.kt:54`), 但单元格宽受列数限制; 标题与内容自动换行不截断; 设置页走 D5.

### D5 设置页与对话框宽度上限 (低风险)

无方案取舍: 设置页本来就是单列列表, 只在外层加内容区宽度上限并居中 (按 D2 表, 例如 840dp), 分组 `SettingsGroup` 保持 `fillMaxWidth()` 跟随外层; 两个 `AlertDialog` (`ui/settings/SettingsScreen.kt:346`) 的 modifier 加 `widthIn(max = 560.dp)` 或等价上限.  
理由: 不改变行结构, FR-17 条目与行为, 也不新增设置项; 用户可见的只是展开宽度下设置行与对话框不再铺满整宽 (R-9).  
失败退路: 若实机发现 `AlertDialog` 忽略 modifier 仍占满, 改用 `DialogProperties(usePlatformDefaultWidth = false)` 加显式 `widthIn(min = 280.dp, max = 560.dp)`; 对话框内容在最大缩放下溢出时, 给选项列加垂直滚动并重新实机核对 (见第 10 节风险).

## 5. 栏的显示状态与滚动联动

### D6 栏状态与滚动联动 (高风险)

四个界面统一由外壳的同一个嵌套滚动连接驱动: 三张列表页用 `LazyVerticalGrid`, 设置页用 `LazyColumn`, 都从内容区向上冒泡滚动事件; 连接只观察已消费的滚动量, 不拦截下拉刷新与普通滚动.  
公开状态只有两个: 两条栏显示, 两条栏收起; 内部保留连续偏移量用于动画.

- **D6a 滚动驱动方式**:
  - **甲 自建 `BarVisibilityState` 加 `NestedScrollConnection`**: 在 `ui/AppRoot.kt` 与新建的栏状态文件里实现, 顶栏用 `graphicsLayer` 按偏移上移, 底栏按偏移下移并把可见高度交给外壳算内边距.  
    好处: 顶栏与底栏共用一份状态, 底栏比顶栏收得更快, 反向滚动与中断回放都在自己的状态里; 不依赖实验性的滚动行为 API; 能同时给设置页使用.  
    代价: 改动外壳与四个页面的内边距契约, 用户看到栏随滚动滑入滑出; R-4, R-7 与四个界面全部受影响, 四个预览要补栏收起与回来的状态, 自由窗口与手势导航栏的实机核对也要重做; 代码需要处理下拉刷新和滚动的嵌套事件; 回退到乙要换掉驱动状态.
  - **乙 Material 3 的 `TopAppBarScrollBehavior` 加底栏派生偏移**: 顶栏用库的滚动行为, 底栏偏移从顶栏状态按倍率派生.  
    好处: 顶栏的滚动手势交给库, 自己少写一部分.  
    代价: 底栏仍要自己算偏移与底部内边距, 两个机制容易出现节奏不同步; 库的滚动行为是否支持"底栏更快"与中断回放要核对; 改动与受影响验收同甲; 回退到甲要把顶栏状态改成自己的状态.
  - **推荐甲**. 直接原因: "底栏收得更快"与"中断从中断处回放"是 R-7 的核心验收, 用一份可算的状态最直接. 根本原因: 库的滚动行为只服务顶栏, 底栏与底部留白没有对应组件, 分开驱动迟早要同步两套状态.
  - 失败退路: 若自定义嵌套滚动连接与下拉刷新或网格滚动冲突, 退回乙, 顶栏改用库滚动行为, 底栏只从顶栏状态派生偏移; 若两种都做不到底栏比顶栏先收, 保留顶栏滚隐并把这个差距报告给负责人, 不把它写成已满足.
  - 行为细则: 列表向下滚时顶栏滑出屏幕, 底栏向下收起且先到达完全收起状态; 反方向滚动时两条栏都回来; 滚动方向中途反转时偏移从当前位置往回走, 不先跳到端点; 切换 tab 后两条栏恢复到显示状态; 普通下拉刷新与滚动条手势不受影响; Home, Others, Prop, Settings 四个界面各看一次收起与回来 (R-7).
- **D6b 边栏形态下的滚动行为**:
  - **甲 顶栏随滚动收起, 边栏固定 (已选)**: 紧凑与边栏两种形态的顶栏都遵守同一套滚动行为; 边栏始终贴起始侧并把四个 tab 固定在原地.  
    好处: 顶栏行为在两种宽度下一致, 用户滚到列表中间仍能直接切换 tab; 边栏宽度不变, 列表网格不会因为边栏移动而横向重排. 代价: 收起顶栏后边栏顶部到屏幕顶端之间会露出边栏自身背景, 属于可接受的外观变化; 用户可见的变化只限顶栏滑动; R-7 与 R-4 的验收按这一行为写; 预览要覆盖边栏加顶栏收起态; 回退到乙只需关掉边栏宽度的顶栏滚动接线.
  - **乙 顶栏与边栏都固定 (未采用)**: 只有紧凑宽度有滚动收起, 边栏形态两条栏都不动.  
    好处: 大屏最稳定, 没有边栏形态的动画要验证. 代价: FR-12 原文把滚动写成外壳的一般行为, 大屏不滚会让大屏用户少一屏列表空间; R-7 在边栏形态下的验收会少一条覆盖; 回退到甲要加回装配.
  - **丙 顶栏与边栏都随滚动收起 (未采用)**: 边栏向起始侧滑出屏幕, 给列表让出宽度.  
    好处: 内容区最大化. 代价: 边栏宽度从 80dp 左右变成 0 会让网格列宽每帧重排, 容易掉帧; 滚动时四个 tab 不可见, 焦点与读屏定位变复杂; R-1, R-3, R-7 与 R-10 都要额外验证; 回退到甲要撤掉横向动画与宽度变化.
- **采用 D6b 甲的理由**: 直接原因: 边栏是切换 tab 的常驻入口, 宽度变化重排的代价远大于多出的几十 dp 内容宽度. 根本原因: 底部导航会随滚动消失但侧边导航在桌面与平板上是固定的导航骨架, 不应和孩子一起滚走.
- **内边距与底部留白 (R-4)**: 现在 `ui/AppRoot.kt:178` 用 `Modifier.padding(innerPadding)` 把整个内容区缩进; 这套写法改掉, 外壳把 `PaddingValues` 作为数据传给四个页面, 页面把它并进自己的 `contentPadding`.  
  顶部内容内边距保持顶栏高度与状态栏 inset 之和, 滚下去后列表项可以从其下方滑过, 不在顶部留下固定空白; 底部内边距在底栏显示时是底栏高度加导航栏 inset, 底栏完全收起时只保留系统导航栏 inset, 最后一行能滚到导航栏上方且没有底栏留下的空白.  
  底栏收起过程中只改底部内边距, 不改列表条目本身高度; 下拉刷新指示器要按顶部内边距下移, 否则会钻到顶栏后面.  
  边栏形态里 `NavigationRail` 与右侧 `Scaffold` 并排: 边栏消费起始侧与垂直系统栏 inset, 内容侧只消费剩余 inset, 不能左右各补一次; 手势导航栏与三键导航栏各核对一次, 从右到左语言下边栏也在起始侧.

### D7 滚动条设置的关系 (低风险)

无方案取舍: `LocalScrollBarMode` (`ui/base/list/MyModelListScreen.kt:40-41`), `SettingsStore` 的两个滚动条流 (`ui/settings/repository/SettingsStore.kt:72-76`) 与 `ScrollBarMode.drawsScrollBar` (`base/MyApplication.kt:36-46`) 原样保留, 不新增设置项; 仓库今天的滚动条是 Material 3 的 `Modifier.nonInteractiveScrollbar` (`ui/base/list/MyModelListScreen.kt:123-127`, `ui/settings/SettingsScreen.kt:163-167`), 没有单独的 `AppScrollBar` 类型.  
理由: 现有 None 与 Normal 两档已接线, 网格化以后只需把 `Modifier.nonInteractiveScrollbar(...)` 从 `LazyColumn` 移到 `LazyVerticalGrid` 的状态上 (待学习第 5 条核对网格状态扩展); 滚动条挂在列表自身, 栏收起不影响它, 缩放也不改变它的宽度与档位. 若网格状态没有现成的滚动条扩展, 保留 `LazyColumn` 的滚动条接线只做单列回退, 并把 R-9 多列记为缺口向负责人报告.

## 6. 键鼠, 焦点与快捷键

### D8 悬停态与焦点指示 (高风险)

- **甲 依赖组件默认状态**: 先不写统一装饰, 只在实机核对 `Card(onClick)` (`ui/base/list/MyModelCard.kt:45-52`), `ListItem(onClick)` (`ui/settings/SettingsScreen.kt:310-319`), 手写开关行 (`ui/settings/SettingsScreen.kt:391-416`) 与导航项的默认焦点/悬停态, 缺哪补哪.  
  好处: 代码最少, 视觉与库一致. 代价: 调查说仓库里没有 `hoverable`, Material 3 的默认涟漪不画悬停态 (`docs/survey/2026-11-29-adaptive-layout-cn/minimax-code-minimax-m3.1-flash-high/06-Tier2-逐条对照.md:43` 属于假设档), 很可能 R-10 的悬停验收直接不满足; 补丁散在各页, 回头难统一; 回退不改任何现有样式.
- **乙 统一悬停与焦点装饰**: 新建一个共用的 modifier 与交互源, 给卡片, 设置页选择行, 链接行, 开关行套同一套状态层: 悬停时叠一层 `onSurface` 的 8% 状态层; 获得焦点时按组件形状画 2dp 的 `primary` 描边, 并保持原有点击波纹. 导航底栏与边栏项先核对 Material 3 自带的状态层, 若已有则不重复叠.  
  好处: 四个界面的悬停与焦点反馈一致, 浅色深色都能看见, 读屏与键盘用户能看出当前在哪; 悬停态是 Tier 2 明确判据 (R-10). 代价: 改动 `ui/base/list/MyModelCard.kt`, `ui/settings/SettingsScreen.kt` 的交互行与根级样式文件; 用户会看到鼠标划过卡片或设置行有浅色底, 焦点处有一圈描边; R-10 与四个预览受影响; 需要避免和库自带状态层叠成双层, 焦点描边在卡片圆角与设置分组圆角内要裁好; 回退删掉共用 modifier 即可.
- **推荐乙**. 直接原因: R-10 要求悬停态与清晰的焦点指示, 调查已经指出仓库侧没有实现且默认涟漪不画悬停, 写统一装饰能把需求拿到手. 根本原因: 卡片和设置行都是自己拼的交互面, 库只给点击语义, 悬停与键盘焦点的视觉反馈要在应用层补齐.
- 触摸目标 48dp 由 Material 3 组件提供, 不另立设计点, 进 R-6 实测核对 (`1-requirements.md:98`).
- 失败退路: 若实机发现某些 Material 3 组件已有明显状态层导致重叠, 把共用 modifier 收窄到只缺状态的组件, 其余交给库; 若焦点描边在圆角上观感差, 改成内缩一层或换 `onSurface` 色, 并记录最终取值到验收.

### D9 Tab 与方向键遍历及 Esc (高风险)

- **甲 默认遍历加最小补丁 (推荐)**: Tab 与 Shift+Tab, 方向键沿用 Compose 默认的焦点遍历; 只补三样: 对话框加 Esc 关闭处理器; 三张列表页在焦点进入卡片后由列表容器处理上下方向键与滚动到可见; 确保每个可交互元素本身可聚焦 (卡片, 设置行, 导航项, 开关行).  
  好处: 改动集中在 `ui/settings/SettingsScreen.kt` 的对话框与列表页少量代码; 默认遍历与系统读屏兼容, 不自己重排焦点图. 代价: 焦点顺序与网格方向键依赖库的行为, 在 2 列或 3 列网格与 `LazyVerticalGrid` 中是否能到达四边要实机核对; 用户看到的是键盘焦点在四个 tab, 列表卡片与设置页每行间移动; R-10 的全部验收受影响; 回退到乙代价大, 所以只在甲确认失败时才走乙.
- **乙 自建焦点图**: 用 `FocusRequester` 与 `focusProperties` 规定每个导航项, 列表, 设置行的上下左右去向, 自己记初始焦点与恢复焦点.  
  好处: 方向键路径完全可预期, 网格跨列移动可指定. 代价: 要在 `ui/AppRoot.kt`, 列表页与设置页都布焦点请求器, 容易和默认遍历与读屏焦点冲突; 代码量与维护面大; R-3 换档后焦点恢复更难; 回退到甲要删掉整张焦点图.
- **推荐甲**. 直接原因: Compose 已自带 Tab 与方向键遍历, 需要补的核心只有 Esc 与列表滚动到焦点两件. 根本原因: 应用没有文本输入框与复杂控件, 主要交互都是可点击行, 过度接管焦点反而会制造读屏回归.
- **Esc 细则**: 在 `SettingsChoiceDialog` (`ui/settings/SettingsScreen.kt:336-374`) 的对话框根挂预览按键处理, 遇到 `Key.Escape` 调现有的 `onDismiss` 并消费; 取消按钮与点外部关闭保持不变. 对话框打开时焦点应留在对话框内, Esc 只关对话框, 不切 tab 不触发其他快捷键. 失败退路: 若外接键盘下 Esc 事件到不了 Compose 对话框, 改用外壳根按键处理查当前是否有打开中的对话框, 再调它的关闭回调; 仍不行就用 `DialogProperties` 的返回键路径, 并在待学习清单里记平台差异.
- **方向键细则**: 焦点在卡片上时上下键移到上一张或下一张卡片, 移出视口时列表滚到可见; 焦点在底栏或边栏项上时方向键在四个 tab 间移动; 设置页每行之间默认方向键遍历; 对话框内方向键在单选项间移动.

### D10 快捷键键位与分发 (高风险)

- **甲 桌面常用键位 (已选)**:

| 动作 | 键位 |
|---|---|
| 切换到下一个 tab | `Ctrl+Tab` |
| 切换到上一个 tab | `Ctrl+Shift+Tab` |
| 打开设置 | `Ctrl+,` |
| 刷新当前列表 | `Ctrl+R` |
| 列表焦点上移或下移到相邻卡片 | `↑` / `↓` |
| 复制当前焦点卡片 | `Ctrl+C` |
| 恢复默认缩放 | `Ctrl+0` |
| 关闭对话框 | `Esc` |

  好处: 键位贴近桌面浏览器与编辑器习惯, 不与系统返回, 剪切板等全局键重复; 切换 tab 走顺序循环, 不占数字键; `Ctrl+,` 与桌面软件的偏好设置一致. 代价: 改动 `ui/AppRoot.kt` 的根按键入口, 三张列表页的按键入口, 设置对话框的按键入口; 用户看到的是外接键盘可完成这些常用动作; R-10, R-11 与 R-13 的验收受影响; 某些桌面环境的窗口管理器可能截走 `Ctrl+Tab` 或 `Ctrl+R`, 要在 Chromebook 与桌面窗口预览上核对; 回退只换对应键位.
- **乙 数字键直达与功能键 (未采用)**: 用 `Ctrl+1` 到 `Ctrl+4` 直达四个 tab, `F5` 刷新, 上下键移卡片, `Ctrl+C` 复制, `Ctrl+0` 恢复缩放, `Ctrl+Shift+,` 或 `Ctrl+3` 打开设置.  
  好处: 直达四个 tab 不用循环, 功能键在桌面键盘上直观. 代价: 需要记住四个 tab 的数字映射; 部分紧凑键盘没有独立功能键, 模拟器也可能截走 `F5`; R-11 验收同样受影响; 回退到甲要改键位表.
- **采用甲的理由**: 直接原因: 两个 tab 切换键加一个打开设置键覆盖四个顶层界面, 键位与常见桌面软件一致, 不要求用户记下标顺序. 根本原因: 本应用只有四个固定顶层界面, 循环切换比编号直达更不容易记错, 打开设置单独给键也符合"打开设置"这条验收.
- **分发与冲突**: 根按键处理只接 `Ctrl+Tab`, `Ctrl+Shift+Tab`, `Ctrl+,` 与 `Ctrl+0`; 当前列表页只接 `Ctrl+R`, `Ctrl+C` 与焦点在卡片上的上下键; 对话框只接 `Esc`; 已处理的键消费掉, 未处理的不消费, 让默认焦点遍历继续工作. 应用没有文本输入框, 所以 `Ctrl+C` 不与文本选择冲突; 焦点不在卡片上时 `Ctrl+C` 不动作. 失败退路: 若某组合在目标设备被系统截走, 只替换那一条键位, 例如 `Ctrl+R` 换 `F5`, `Ctrl+Tab` 换 `Ctrl+PageDown`, `Ctrl+,` 换 `Ctrl+4`, 改完在验收节写明最终键位.

## 7. 右键菜单与复制

### D11 右键与触屏触发及菜单形态 (高风险)

- **触屏触发方式**:
  - **甲 长按卡片 (已选)**: 在 `ui/base/list/MyModelCard.kt` 的卡片交互上补长按事件, 长按约 500ms 打开菜单; 单击保持现有波纹语义, 不改变 `Card(onClick = {})` (`ui/base/list/MyModelCard.kt:45-52`) 的已知读屏说明.  
    好处: 与鼠标右键的上下文菜单语义一致, 卡片上不用加额外控件; 所有输入方式落在同一个卡片组件里.  
    代价: 改动 `ui/base/list/MyModelCard.kt` 的点击与手势接线, 用户会看到长按弹出菜单;  
    长按没有可见提示, 新用户不一定发现; 滚动列表中的长按要在手指移动后取消; TalkBack 对长按的播报要核对;  
    R-12 验收已含长按触发一条, 三个列表页的预览也要看一遍; 回退到乙要撤掉长按并加按钮.  
  - **乙 卡片角上的溢出按钮 (未采用)**: 每张卡片右侧或上端加一个 48dp 的更多按钮, 点它打开菜单.  
    好处: 触屏用户看得见入口, 读屏也能直接聚焦按钮. 代价: 每张卡片多一个控件, 占用标题右侧空间, 和状态圆点在右上角的叠放位置 (FR-15) 要协调; 卡片视觉更拥挤; R-12 与 FR-15 的预览都要重看; 回退到甲要删掉按钮.
- **菜单形态**:
  - **甲 Material 3 `DropdownMenu` (已选)**: 鼠标右键或触控板次键在卡片按下时记录指针位置, 用锚定卡片的 `DropdownMenu` 显示复制项, 偏移量按指针位置换算到卡片坐标系; 长按在同一锚点打开同一个菜单.  
    好处: 库组件自带主题, 圆角, 阴影, 键盘焦点与点外部关闭; 宽度按内容收缩, 不会铺满屏; 锚定卡片后贴近选中项; 一个菜单两套触发共用. 代价: 改动 `ui/base/list/MyModelCard.kt` 与卡片外层锚点, 用户看到的是卡片旁弹出的小菜单; 指针在卡片右侧时菜单可能贴近屏幕边缘, 要核对库的弹出位置修正; 菜单项只有一个"复制", 文案要加四份语言资源字符串; R-12 的右键, 触屏与不全宽验收都受影响; 回退到乙要换成自绘弹层.
  - **乙 自绘桌面式 `Popup` (未采用)**: 用 Popup 在指针坐标直接画 Material 3 表面与菜单项.  
    好处: 位置完全按指针坐标, 可以做成桌面右键菜单的排版. 代价: 要自己做圆角, 阴影, 焦点, 关闭, 读屏语义与键盘导航, 代码多且容易与主题脱节; 用户可见效果与甲接近; R-10, R-12 受影响; 回退到甲删掉自绘层.
  - **丙 触屏出底部弹层 (未采用)**: 触屏长按或按钮出 `ModalBottomSheet`, 鼠标右键仍出小菜单.  
    好处: 触屏大按钮好点. 代价: 底部弹层按宽度铺满, 不满足 R-12 "菜单不全屏且贴近选中项" 的观感, 两套菜单形态也要维护; 不推荐.
- **采用方案**: 触屏长按卡片, 菜单用 `DropdownMenu`. 直接原因: R-12 要的是上下文菜单, 长按加锚定小菜单把鼠标右键与触屏统一在同一个卡片和同一个菜单上. 根本原因: 这是一条纯复制项, 不值得为它引入自绘弹层或底部弹层两套交互.
- **右键与触控板次键**: 在卡片的指针输入里检测按下时的次键, 记录按下的局部坐标并打开菜单; 不把次键当普通点击, 不改变单击波纹. 菜单打开后焦点在菜单内, `Esc` 关闭菜单回到卡片, 点外部或切 tab 也关闭. 失败退路: 若某触控板的次键在 Compose 里没有以次键形式到达, 改为在长按/菜单按钮外再补键盘上下文菜单键或记录成缺口报告; 库组件 `DropdownMenu` 定位异常就退乙自绘 Popup.
- **只做复制**: 菜单只有复制一项, 不做分享, 不做导出, 不整份复制 (NG1).

### D12 复制文本格式与剪贴板 (低风险)

无方案取舍: 复制内容是这张卡片显示的两个文本, 标题由 `asText()` 解析 (`ui/base/list/MyModelCard.kt:108-111`), 内容是 `model.detail`; 两者用单个换行连接, 标题总在前, 内容为空时只留标题, 不写 "Title:" 或 "Content:" 标签, 不做 JSON / TOML (NG1).  
理由: R-12 已经把内容定为每张卡片显示的 Title 与 Content; 不加标签能直接粘贴到对话或笔记里使用, 多行内容里的换行原样保留.  
剪贴板用平台 `ClipboardManager.setPrimaryClip(ClipData.newPlainText(label, text))`, label 取应用名; 若改用 Compose 剪贴板入口, 先按待学习第 8 条核对当前依赖的 API 与弃用状态; 复制后关闭菜单, Android 13 及以上由系统显示剪贴板预览, 不自造 toast; 不设置敏感内容标记, 不做分享 Intent.

## 8. 内容缩放

### D13 内容缩放机制与步进 (高风险)

- **甲 改根级字体缩放 (推荐)**: 在 `ui/AppRoot.kt` 或它上层的根组合里用 `rememberSaveable` 记缩放倍率  
  (默认 1.0, 范围 0.8 到 2.0, 每档 0.1), 倍率计算与夹取放新建的 `ui/base/adaptive/ContentZoom.kt`,  
  用 `CompositionLocalProvider(LocalDensity provides Density(density, baseFontScale * zoom))` 包住外壳与四个页面.  
  好处: 一处改动让所有 `sp` 文本, 组件默认文字与 16sp 状态圆点 (`ui/base/list/MyModelCard.kt:38`) 一起缩放, 不改各页面的 `Text` 与 `MaterialTheme` 取值; 不写 SharedPreferences, 不加 FR-17 设置项. 代价: 改动 `ui/AppRoot.kt` 的根包装, 指针事件与快捷键入口; 用户看到的是所有界面文字变大或变小, 圆点跟着变大; 系统 `fontScale` 会乘上这个倍率, 系统已调大字号时再放大可能让对话框或设置行很高; 弹窗是否正确继承 `LocalDensity` 要核对; R-13 与 FR-14 AC2 的验收受影响; 回退到乙要删掉包装并改主题字阶.
- **乙 缩放排版对象**: 按缩放倍率重建 `Typography` 各槽位再传给 `MaterialExpressiveTheme`, 圆点与 `sp` 转 `dp` 的尺寸不变.  
  好处: 只影响文字, 不会改变圆点大小, 缩放作用面显式. 代价: 要覆盖库默认的所有字阶槽位而不只是 `AppTypography` 的两个 (`ui/theme/Type.kt:22-32`), 每个 `Text` 与 `ListItem` 默认样式都要靠主题字阶, 漏一个槽位就会出现大小不一; 每次滚轮档位都要重建整套 `Typography`; 用户可见的是文字缩放而圆点不缩放; R-13 与预览同样受影响; 回退到甲要删掉字阶缩放.
- **推荐甲**. 直接原因: 应用没有文本输入与图片, 需要缩放的就是文字和随字号走的圆点, 改根级 `fontScale` 一次覆盖全部组件与弹窗. 根本原因: 排版槽位分散在主题默认值与 `AppTypography` 里, 逐个槽位复制放大等于把库的字阶表抄进本仓库, 还会漏槽位.
- **交互细则**: `Ctrl` 加滚轮在根指针输入的最初阶段拦截, 只消费带 `Ctrl` 的滚轮事件; 不带 `Ctrl` 的滚轮继续滚动列表; 每累计一个滚轮单位升或降一档, 到 0.8 或 2.0 停止; 方向与每格滚轮量先按待学习第 9 条在模拟器上量准再写常量.  
  触控板捏合优先按平台送来的缩放手势或带 `Ctrl` 的滚动处理, 只对触控板与鼠标等非触摸来源响应, 以免和触屏双指下拉刷新冲突; 若平台把捏合送成触摸事件, 仍在指针来源是触控板或鼠标时处理这个缩放手势, 只有确认平台完全不送缩放手势时才把缺口报告给负责人, 不把 R-13 写成通过.  
  恢复默认缩放用 `Ctrl+0`, 直接设回 1.0; 这个倍率跟随配置变化保留 (与 tab 下标一样用 `rememberSaveable`), 不写设置存储, 切换 tab 不重置, 恢复默认只认 `Ctrl+0`.  
  缩放后卡片标题与内容仍不设 `maxLines`, 多行照常换行 (FR-14 AC2); 网格列数与宽度上限按 D2 与 D4 的 dp 值不变, 行高随文字增长; 设置页开关行最小高度 88dp 只是下限, 内容会撑高; 对话框最大宽度 560dp 下文字换行, 最大缩放加横屏时若高度不够, 按 D5 的滚动退路处理. 失败退路: 若根级 `LocalDensity` 对弹窗或布局造成不可修的问题, 退乙改缩放 `Typography`, 并把缺口与最终覆盖范围写进验收.

## 9. Tier 3 验收与截图 (R-6, R-8)

第 9 节无代码改动与方案取舍, 只按官方测试矩阵与公告列验收与截图的流程.  
验收用的设备与窗口按官方自适应应用质量指南的测试矩阵取, 这是 R-6 验收 (`1-requirements.md:57-61`) 点名的官方矩阵, 不在代码里另写设备判断.

| 设备或窗口 | 分辨率或说明 | 本设计宽度档 | 要过一遍 |
|---|---|---|---|
| Googlebook (160 ppi) | 官方矩阵只给像素密度 | 随窗口 | 窗口缩放, 外接键盘与鼠标, 信箱模式 |
| 1:1 折叠屏内屏 (Foldable phone 1:1 inner 模拟器) | 802x802 dp | Medium | 折叠展开, 竖横, 分屏, 外接键盘与鼠标 |
| 4:3 折叠屏内屏 (Foldable phone 4:3 inner 模拟器) | 1024x768 dp | Expanded | 折叠展开, 竖横, 分屏, 外接键盘与鼠标 |
| Pixel Fold 模拟器 | 按折叠状态取宽 | 随折叠状态 | 折叠展开, 竖横, 分屏 |
| 8 寸平板 | 1024x640 dp | Expanded | 竖横, 分屏, 外接键盘与鼠标 |
| 10.5 寸平板 (Medium Tablet 模拟器) | 1280x800 dp | Expanded | 竖横, 分屏, 外接键盘与鼠标 |
| 13 寸 Chromebook | 1600x900 dp | Expanded | 窗口缩放, 外接键盘与鼠标, 触控板捏合 |
| 可调整大小的模拟器 | 任意 | 三档都过 | 拖过 600, 840, 1200 dp 断点 |
| 桌面窗口预览 (Desktop preview, Android Studio Canary) | 任意 | 三档都过 | 窗口缩放, 信箱模式, 外接键盘与鼠标 |

- **Tier 3 逐条核对**: 四个不允许项 (锁方向, 固定宽高比, 限制可缩放, 限制相机预览) 在调查里已按静态事实判为满足或本应用无相机 (`docs/survey/2026-11-29-adaptive-layout-cn/zcode-glm-5.3-flash-max/04-场景范围与本仓库映射.md:11-16`); `app/src/main/AndroidManifest.xml:23-31` 今天也没写这些限制, 本设计不改清单.  
  四个必须项 (铺满且不进信箱模式, 配置变化保状态, 多窗口与多项恢复, 外接键盘鼠标触控板触控笔) 与配置, 多窗口, 键盘鼠标等细则区, 按上表每台设备或窗口逐条跑, 看有没有信箱模式, 内容溢出, 状态丢失; 结论逐条记进 `3-tasks.md` 的验收节, 失败项要么在本 spec 修掉, 要么写成 issue 并点名出自本 spec.
- **R-6 的形态覆盖**: 每台设备或窗口都过一遍竖屏, 横屏, 分屏, 窗口缩放 (该设备支持时), 折叠展开 (折叠设备), 外接键盘与鼠标, 并检查信箱模式, 内容溢出与状态丢失, 记录看到的宽度档与导航形态; 本设计新增的栏收起, 焦点, 菜单, 缩放同时按对应 R 条验收.
- **R-8 截图规格核对结论**: 官方公告页与自适应应用质量指南页已打开核对 (核实程度: 已验证). 公告里的折叠屏截图共三类: 1:1 展开内屏至少一张; 4:3 展开内屏至少一张, 同一类还要折叠外屏 10:16 竖屏至少一张, 可选 16:10 横屏.  
  所以 R-8 (`1-requirements.md:73-82`) 的三张折叠屏截图规格成立: 一张 1:1 内屏, 一张 4:3 内屏, 一张 10:16 折叠外屏竖屏; 调查里一份摘要没写 1:1 是概括遗漏, 官方两页都把 1:1 与 4:3 列为并列的折叠屏类别, 公告页把 1:1 内屏单列一类并写明至少一张宽高比 1:1 的展开内屏截图, 质量指南页把方形 (1:1) 与宽屏 (4:3 横向或 3:4 纵向) 分开列. 模拟器截图官方明确说合规.  
  官方来源: [Google Play 自适应质量标准公告](https://developer.android.google.cn/blog/posts/google-play-adaptive-quality-standards) 与 [自适应应用质量指南](https://developer.android.google.cn/docs/quality-guidelines/adaptive-app-quality).
- **截图与变体**: 标准的两张手机截图已在 `metadata/en-US/images/phoneScreenshots/1.png` 与 `2.png`; 新增的三张折叠屏截图只在 `firebase` 变体走 Google Play 时用, `foss` 只走 GitHub Releases (`docs/requirements-cn/01-产品与用户.md:120`), 不做这一步.  
  上传位置是 Play Console 的 拓展 > 商店发布 > 商品详情; 上传与提交由负责人做, 因为 Play Console 账号, 签名与商品详情的发布决定归负责人; AI 负责按上表在模拟器上准备符合规格的截图文件, 核对宽高比, 并把上传与申报结果记进验收节. 这里不写代码实现细节.

## 10. 兼容性, 测试与风险

- **改动落在哪里**: `gradle/toml/android.toml` 与 `app/build.gradle.kts` 加 BOM 覆盖的宽度档条目; `ui/AppRoot.kt` 加外壳分支, 快捷键, 缩放包装;  
  新建五个源文件: `ui/base/adaptive/AppWidthClass.kt` 放宽度档, `ui/base/adaptive/BarVisibilityState.kt` 放栏偏移状态,  
  `ui/base/adaptive/InteractionStates.kt` 放共用悬停焦点装饰, `ui/base/adaptive/ContentZoom.kt` 放缩放倍率逻辑,  
  `ui/base/list/ModelClipboard.kt` 放复制文本帮助函数; `ui/base/list/MyModelListScreen.kt` 换网格与内边距接线;  
  `ui/base/list/MyModelCard.kt` 加长按, 右键, 焦点/悬停, 菜单; `ui/settings/SettingsScreen.kt` 加宽度上限, 对话框宽度, Esc 与焦点/悬停;  
  需要新增的文案加进对应资源目录的四份语言副本.  
  不动 `BaseListViewModel`, 检测链, Repository, `SettingsStore` 的设置项与存储键, 主题的颜色与排版取值, 四个 tab 的顺序, 设置页条目清单, `NavKeys`. 不新增持久化设置.
- **依赖结论 (技术补充项)**: `material3-window-size-class` 与 `material3-adaptive-navigation-suite` 都由 `gradle/toml/android.toml:22` 的 BOM 管理, 走稳定发布线, 符合 [09-构建约定](../../agents-cn/09-构建约定.md):21-22 的版本分级; 若选乙再评估 `material3-adaptive`, 同样只取 BOM 覆盖的发布线. 不引入 Beta, Alpha 或 Canary; 若传递依赖的 `androidx.window` 需要单独写条目, 只在它属于 RC 或 Stable 时按 09 写进 `gradle/toml/android.toml`, 否则停下来问负责人.
- **现有测试与预览**: 现有 JUnit 4 与 Robolectric 单测不碰界面, 期望值不改, 应保持全绿. 现有四个预览文件 (`ui/AppRoot.kt:184-202`, `ui/base/list/MyModelListScreen.kt:164-176`, `ui/base/list/MyModelCard.kt:134-143`, `ui/settings/SettingsScreen.kt:456-484`) 的浅色与深色必须继续不报错; `AppRootShell` 与列表内容加默认参数以免预览全改; 另补紧凑, 中等, 展开三档宽度与缩放前后的预览, 同页可看.
- **构建与静态检查命令**: 按 [11-构建与验证](../../agents-cn/11-构建与验证.md):8-13 跑四条, 改每个单元后按 analyze-file, Kotlin LSP, Gradle 的次序; 依赖加完先按 [17-LSP 规划与编辑通道](../../agents-cn/17-LSP-规划与编辑通道.md):26-54 用 `kotlin-lsp-plan.js` 的 `completion` 核对新用到的库符号.

```bash
./gradlew assembleFossDebug
./gradlew testFossDebugUnitTest
./gradlew :base:testDebugUnitTest
./gradlew lintFossDebug
```

- **风险与退路**:
  - 新用到的宽度档, 网格, 悬停焦点, 右键, 缩放事件 API 可能带实验注解, 按 [07-代码规则](../../agents-cn/07-代码规则.md):32-34 采用前要先报告负责人, 逐项核对在待学习清单.
  - 网格与下拉刷新, 滚动条, 焦点遍历叠加时的行为没有现成 UI 测试覆盖, 只能靠模拟器与真机矩阵核对; 网格先验证三件 (滚动条状态扩展, `animateItem`, 焦点滚到可见), 任意一件不通就按 D4 退路回单列并报告缺口.
  - 自由窗口连续缩放会让栏与列数每帧变化, 状态保留靠 D3 的 `movableContentOf`; 若实机发现列表跳动或焦点丢失, 记录宽度与步骤后回 D3 退路, 不在页面层堆额外状态.
  - 底栏收起与手势导航栏叠加时底部内边距容易少算或多算 (R-4); 必须用手势导航与三键导航各看一次, 最大缩放与最高系统字号下再看一次设置页与对话框高度.
  - 无 UI 自动化测试, 验收证据要写清设备或窗口, 分辨率, 宽度档与形态, 只写"模拟器看过"不算通过.

## 11. 覆盖映射

| `R-` | 设计节 | task |
|---|---|---|
| R-1 | D1, D2, D6b | task 2, task 3, task 4, task 5 |
| R-2 | D2, D3 | task 1, task 2, task 3, task 5, task 6 |
| R-3 | D3, D4, D13 | task 6, task 9, task 17 |
| R-4 | D4, D6 (内边距与底部留白) | task 7, task 8, task 9 |
| R-5 | D3, D4 (顺序与 tab 缓存不变) | task 6, task 9 |
| R-6 | 第 9 节设备矩阵与逐条核对, 第 10 节验证命令 | task 18, task 19 |
| R-7 | D6a, D6b | task 7, task 8, task 18 |
| R-8 | 第 9 节截图规格结论, 变体与 Play Console 分工 | task 19 |
| R-9 | D2, D4, D5 | task 1, task 9, task 10, task 18 |
| R-10 | D8, D9, D10 | task 11, task 12, task 15, task 18 |
| R-11 | D10, D9, D12 | task 12, task 13, task 14, task 15, task 18 |
| R-12 | D11, D12 | task 13, task 14, task 18 |
| R-13 | D13, D4, D5 | task 16, task 17, task 18 |

## 12. 待负责人定

1. 外壳路线: 按 D1 的对比原型计划, 甲 自建外壳与乙 官方 `NavigationSuiteScaffold` 各做一套对比原型后由负责人选定; 当前倾向乙; 选型前不开始 D4 及之后依赖外壳实现的 task; 甲若用到带实验注解的宽度档入口, 另按 07 报告后采用.

## 13. 待学习清单

1. 在 `gradle/toml/android.toml` 加 BOM 覆盖的宽度档条目后, 用 `kotlin-lsp-plan.js` 的 `completion` 核对三档宽度入口与 `WindowSizeClass.widthSizeClass` 是否存在, 是否带实验注解, 是否会随窗口缩放更新; 同时核对它传递依赖的 window 构件版本与稳定档, 按 09 的版本政策处理.
2. `NavigationRail` 与 `NavigationRailItem` 的图标加文字用法, `windowInsets` 默认值, 从右到左方向, 悬停与焦点状态, 以及矮窗口下四个条目是否溢出或需要纵向滚动.
3. `Scaffold` 的 `innerPadding` 在顶栏或底栏高度缩到零时是否仍保留系统导航栏 inset; `Row` 里 `NavigationRail` 与右侧 `Scaffold` 并排时 insets 消费是否重复; 手势导航与三键导航各核对一次.
4. `Modifier.nestedScroll` 与 Material 3 顶栏滚动行为的真实契约, 下拉刷新与列表滚动共存时自定义 `NestedScrollConnection` 的消费位置, 以及自定义偏移动画的中断回放手感.
5. `LazyVerticalGrid` 的 `scrollIndicatorState` 扩展是否存在, `animateItem()` 在网格作用域是否可用, `key` 与 `contentType` 是否照旧, 网格方向键焦点遍历与滚到可见是否自动生效.
6. `hoverable`, `collectIsHoveredAsState`, `onFocusChanged`, `focusable` 与 `focusGroup` 的可用性与实验注解; Material 3 的导航项, `ListItem` 与 `Selectable`/`Toggleable` 行是否已自带可见悬停与焦点态, 避免双层叠加.
7. 鼠标与触控板次键在 Compose 指针事件里的字段与事件类型, `combinedClickable` 或手势检测的实验注解, `DropdownMenu` 的偏移定位, 关闭, Esc 与焦点行为; 若要用实验 API 先报告负责人.
8. 当前 Compose 版本可用的剪贴板入口 (`LocalClipboardManager` 或新的 `LocalClipboard` 一类) 与弃用状态, `ClipData.newPlainText` 的 label 与 Android 13 以上系统预览的实际表现.
9. `PointerEventType.Scroll` 与 `PointerEvent.keyboardModifiers` 的字段, 滚轮每格 delta 的正负与量级, 触控板捏合在 Android 模拟器, Chromebook 与桌面窗口预览上以何种事件送达, 以及根级覆盖 `LocalDensity` 后对话框与预览是否继承.
10. `AlertDialog` 的 modifier 在展开宽度下是否真的限制宽度, `usePlatformDefaultWidth = false` 与 `widthIn` 组合在模拟器上的表现, 最大缩放加横屏时选项列是否溢出.
11. 官方测试矩阵所用的模拟器配置在当前 Android Studio 的可用名字 (1:1 内屏折叠屏, 4:3 内屏折叠屏, Pixel Fold, Medium Tablet, Desktop preview 是否需 Canary), 以及 Play Console 当前上传入口与提交页面.
12. 快捷键 `Ctrl+Tab`, `Ctrl+R`, `Ctrl+,`, `Ctrl+C`, `Ctrl+0` 与方向键在外部键盘, Chromebook, 桌面窗口与模拟器上是否被系统截走; 若冲突, 按 D10 的替换键位核对并写进验收.
13. `NavigationSuiteScaffold` 的默认布局类型在紧凑, 中等, 展开宽度的实际取值, 是否有固定 `layoutType` 的参数, 它的 `innerPadding` 与顶栏滚隐和底部留白如何配合; 在对比原型里先量一遍, 连同 `MaterialExpressiveTheme` 下的顶栏颜色与焦点态一起记进选型记录.
