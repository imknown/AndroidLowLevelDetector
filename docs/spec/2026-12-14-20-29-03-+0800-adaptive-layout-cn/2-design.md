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
- **外壳与导航**: `ui/AppRoot.kt:90-95` 列出四个顶层 tab 的顺序 Home, Others, Prop, Settings 及各自的图标与标签资源.  
  `:122` 用 `rememberSaveable` 存 `currentTabIndex`, `:127` 夹到合法下标; `:131` 为每个 tab 建一条 `rememberNavBackStack`, `:136-139` 用保存状态与 ViewModelStore 两个装饰器, `:142-155` 为每个 tab 生成 `NavDisplay` 条目; `:164-175` 渲染当前 tab 的条目, 返回直接 `finish()`, tab 转场在 `:172-174` 固定为 `EnterTransition.None togetherWith ExitTransition.None`.  
  `ui/AppRoot.kt:187-318` 的 `AppRootShell()` 当前是已选定的干净外壳: `:198` 用 `NavigationSuiteScaffoldDefaults.navigationSuiteType(currentWindowAdaptiveInfoV2())` 取库默认导航组件类型, `:271-286` 调带 `navigationSuiteType` 参数的 `NavigationSuiteScaffold`, 在 `navigationItems` 插槽里用 `NavigationSuiteItem` (`:277-283`) 渲染四个 tab (图标 `contentDescription = null`, 标签 `Text`).  
  `:287-316` 在固定内容槽里放带 `AppShellTopBar()` (`:320-332`, `TopAppBar` 容器色 `surfaceContainer`) 的内层 `Scaffold`, `:296-315` 把内层 `Scaffold` 的 `innerPadding` 经 `LocalShellContentPadding` 作为数据交给页面并进滚动容器的 `contentPadding`, 不再用 `Modifier.padding(innerPadding)` 截断内容槽 (D6a 与 D6b 已落地).  
  `AppWidthClass` 地基在 `ui/base/adaptive/AppWidthClass.kt` 与对应单测里, 外壳不再读取它 (留作 D4 列表列数与宽度上限及 D5 设置页上限取档); 两条栏的滚动收起与页面的 `contentPadding` 接线已按 D6a 与 D6b 落地 (原先 issue [#39](../../dev/issues-cn/07-UI与无障碍/39-无自适应布局.md):11-24 与 [#38](../../dev/issues-cn/07-UI与无障碍/38-工具栏不随滚动隐藏.md):9-20 记录的缺口).  
  仓库没有 `Screen` 枚举或 `NavHost`, 导航用的是 Navigation 3 的四个 `NavKey` (`ui/navigation/NavKeys.kt:10-20`) 与 `rememberNavBackStack`.
- **三张列表页**: `ui/base/list/MyModelListScreen.kt:44-45` 定义 `LocalScrollBarMode`, `:60-95` 的 `MyModelListScreen` 收集 `models` 与 `isLoading`, 在 `:73` 调幂等的 `viewModel.init()`, `:78` 收集滚动条偏好.  
  `:99-195` 的 `MyModelListContent` 在 `:110` 建下拉刷新状态, `:112` 建 `rememberLazyListState()`, `:119-140` 的 `PullToRefreshBox` 带自定义配色的 `PullToRefreshDefaults.Indicator` (`:128-139`), `:142` 取 `scrollIndicatorState`, `:143-194` 是单列 `LazyColumn`.  
  `:149` 页面底色取 `surfaceContainer`; `:151-155` 仅在 `scrollBarMode.drawsScrollBar` 时挂 `Modifier.nonInteractiveScrollbar`; `:161-166` 把外壳内边距与上下 12dp 并进 `contentPadding`, `:168-170` 条目间距 12dp; `:172-192` 用 `key = { it.key }`, `contentType = { it.type }` 与 `animateItem()`; `:188-190` 每张卡片左右内边距 12dp.  
  `base/MyApplication.kt:36-46` 的 `ScrollBarMode` 只有 `Normal` 让 `drawsScrollBar` 为真; 设置流在 `ui/settings/repository/SettingsStore.kt:72-76`, 初值在 `:117-136`, 写入口在 `:149-152`.
- **卡片**: `ui/base/list/MyModelCard.kt:45-52` 的 `Card(onClick = {})` 只有波纹, 没有任何点击动作或长按动作; `:54` `fillMaxWidth()`, `:58` `animateContentSize()`, `:60` 阴影 0dp, `:63-65` 容器色 `surfaceBright`.  
  `:67-69` 内边距取 `R.dimen.item_card_padding` (10dp, `ui/base/list/res/values/dimens.xml:3`); `:70-93` 标题在 `Box` 里 `fillMaxWidth()` (`:75`), 状态圆点 16sp 在 `:38` 定义, 在 `:83-92` 叠在 `TopEnd` 并带 `contentDescription`; `:96-100` 内容是 `bodyLarge` 配 `onSurfaceVariant`, 没有 `maxLines` 截断.  
  `ui/base/list/MyModel.kt:17-29` 的 `MyModel` 只有 `title`, `detail`, `color`, `type` 与派生 `key`; 标题文本由 `ui/base/list/MyModelCard.kt:108-111` 的 `asText()` 解析资源.
- **设置页**: `ui/settings/SettingsScreen.kt:80-132` 的 `SettingsScreen` 收集主题, 滚动条, 两个开关与版本信息; `:134-296` 的 `SettingsContent` 在 `:152-153` 用 `rememberSaveable` 存两个对话框开关, `:163` 建 `rememberLazyListState()`, `:167-188` 是单列 `LazyColumn`.  
  `:171` 页面底色 `surfaceContainer`, `:173-177` 滚动条接线同列表页, `:179-187` 把外壳内边距与左右, 底部内边距并进 `contentPadding`; `:189-262` 三组分类与分组, `:302-314` 的 `SettingsGroup` 用 `surfaceBright` 加 `shapes.medium` 并 `fillMaxWidth()`; 选择行与链接行是透明容器的 `ListItem` (`:323-332`, `:235-241`), 开关行是手写 `toggleable` 行 (`:404-429`), 最小高度 88dp (`:411`).  
  两个对话框在 `:265-295` 由 `:348-387` 的 `SettingsChoiceDialog` 呈现, 内部是 Material 3 的 `AlertDialog` (`:359`) 加单选项列 (`:363-382`), 取消按钮是 `TextButton` (`:384-386`); 当前没有宽度上限. 外链打开在 `:446-455`.
- **字符串与导航键**: 四个 tab 标签分别定义在 `ui/home/res/values/strings.xml:3`, `ui/others/res/values/strings.xml:3`, `ui/prop/res/values/strings.xml:3`, `ui/settings/res/values/strings.xml:3`; 设置页字符串在 `ui/settings/res/values/strings.xml:3-67`; 四个导航键在 `ui/navigation/NavKeys.kt:10-20`.
- **依赖与构建**: 仓库没有根 `gradle/libs.versions.toml`, 版本目录拆在 `gradle/toml/` 下五份文件 (见 [09-构建约定](../../agents-cn/09-构建约定.md):82-86); `gradle/toml/android.toml:22` 钉 compose-bom, `:73-94` 列出 Compose 与 AndroidX 依赖,  
  其中 `:79` 是 `material3-window-size-class`, `:80` 是 `material3-adaptive-navigation-suite` (均由 BOM 管, 无裸版本号; suite 传递解析出稳定版 `material3.adaptive` 与 `androidx.window`, 没有单独钉 `androidx.window` 条目), `:110` 是 compose bundle.  
  `app/build.gradle.kts:133-142` 引入 AndroidX 依赖 (`:136-137` 分别是宽度库与 suite 访问器), `:31-42` 手工登记十个资源目录, `:51` 过滤列出的三种 locale 并另含默认英语, `:114-119` 记着 lint 基线;  
  `gradle/toml/build.toml:8-18` 定 `minSdk`, `compileSdk`, `targetSdk`; `app/src/main/AndroidManifest.xml:23-31` 的 Activity 是 `singleTop`, 没写方向, 宽高比或可缩放限制.  
  `1-requirements.md:157-160` 的技术补充项已核对本机依赖版本清单 (BOM) 的缓存: 清单里有 `material3-window-size-class` 与 `material3-adaptive-navigation-suite`, 没有 `androidx.window`.  
  依赖写法受 [09-构建约定](../../agents-cn/09-构建约定.md):8-18 管: 只写进 `gradle/toml/` 对应文件, 模块脚本用访问器, 不写裸坐标, 正文不复述版本号.
- **测试与预览**: `app/src/test` 与 `app/src/androidTest` 没有 Compose UI 测试 (调查 [05-待办与建议](../../survey/2026-11-29-adaptive-layout-cn/minimax-code-minimax-m3.1-flash-high/05-待办与建议.md):39 也写明 UI 自动化测试另立 issue); 现有单测是检测逻辑, mapper 与视图模型层的 JUnit 4 或 Robolectric (测试栈见 [16-测试栈与检测执行](../../agents-cn/16-测试栈与检测执行.md):9-30).  
  预览共四个文件, 每个按紧凑 (360x640dp), 中等 (802x640dp), 展开 (1280x800dp) 三档宽度配浅色与深色成对预览: `ui/AppRoot.kt:369-396` 的外壳预览 (`AppRootShellPreview` 与两个栏收起态预览), `ui/base/list/MyModelListScreen.kt:197-216` 的 `MyModelListContentPreview`, `ui/base/list/MyModelCard.kt:134-147` 的 `MyModelCardPreview`, `ui/settings/SettingsScreen.kt:470-501` 的 `SettingsContentPreview`.  
  构建与检查命令在 [11-构建与验证](../../agents-cn/11-构建与验证.md):8-13.

## 3. 外壳与窗口分档

### D1 外壳路线 (高风险)

- **甲 自建外壳 (未采用, 仅留退路记录)**: 自己按宽度档在 `AppRootShell()` 里分支摆 `NavigationBar` 或 `Row` 加 `NavigationRail`.  
  优点是两栏偏移可完全自控; 代价是要自己维护宽高判断, insets 消费, 矮窗条目滚动和换形态状态保留, 而且不符合官方 "不从头开始" 的指引 (见下方官方依据), 放弃此路线.  
- **乙 官方 `NavigationSuiteScaffold` (已选定, 采用 `navigationSuiteType` 新默认组件入口)**:  
  加 BOM 覆盖的 `material3-adaptive-navigation-suite` 依赖, 用 `NavigationSuiteScaffold` 接管导航形态, `AppShellTopBar()` 放在内容槽的内层 `Scaffold` 里.  
  组件类型调用 `NavigationSuiteScaffoldDefaults.navigationSuiteType(currentWindowAdaptiveInfoV2())` 取得库默认结果, 同时传给 `NavigationSuiteScaffold(navigationSuiteType = ...)` 与四个 `NavigationSuiteItem(navigationSuiteType = ...)`, 保证外壳与每个子项按同一组件类型渲染.  
  总原则: 尽可能跟随 Google Play 与 Android 团队官方解决方案 (androidx, KMP, Material 3 Expressive 等), 形态与默认行为随库更新演进, 不写死阈值覆盖库默认, 也不自建 `Box` 外壳绕开库布局.  
  官方与上游依据 (均已核对原文):
  - [build-adaptive-navigation](https://developer.android.google.cn/develop/ui/compose/layouts/adaptive/build-adaptive-navigation): `NavigationSuiteScaffold` 默认在宽度或高度较小或设备处于桌面模式时给导航栏, 其余给侧边导航栏; 颜色默认由主题与 `NavigationSuiteDefaults.colors` 提供, 并提供 `navigationBarContainerColor` 覆盖入口.  
  - [adaptive-dos-and-donts](https://developer.android.google.cn/develop/ui/compose/layouts/adaptive/adaptive-dos-and-donts): 正确做法是用 `NavigationSuiteScaffold` 等 Material 3 自适应库组件与 `currentWindowAdaptiveInfoV2()`; 错误做法是 "从头开始" 与使用已弃用的 `currentWindowAdaptiveInfo()`.  
  - [use-window-size-classes](https://developer.android.google.cn/develop/ui/compose/layouts/adaptive/use-window-size-classes): 宽度与高度独立分类; 宽中等但高度紧凑时也要考虑高度类别 (高度紧凑断点小于 480dp).  
  - M3 设计站 [Navigation rail](https://m3.material.io/components/navigation-rail/overview) 与 [Navigation bar](https://m3.material.io/components/navigation-bar/overview) 的 Expressive 更新: 旧基础款组件标为不再推荐, 推荐 Collapsed/Expanded Rail 与 Flexible Bar 新变体.  
  - 上游需求 `FR-12` 主原文允许 "大屏上显示成导航边栏, 或者等效的自适应形态" (`docs/requirements-cn/05-功能需求-手段变体外壳.md:57-58`), `1-requirements.md` R-1 已按库默认的矮高与半折底栏例外对齐.
- **试装实测结论 (同一台 Android 14 Nexus 5X 真机, 已核验截图与界面树)**:
  - 甲原型与乙的经典 `layoutType` 原型常规三档都是紧凑底栏, 中等/展开 80dp 边栏; 甲在 800x192dp 矮窗边栏后两项溢出, 乙库默认自动切底栏不溢出; 连续跨 600/840dp 扫宽均保住 tab 与滚动, RTL 下边栏都在右侧.  
  - 选定的 `navigationSuiteType` 新默认试装同样通过: 紧凑 360dp 为底部四 tab (图标在上文字在下, 项高 65.3dp, 比经典款更矮省空间, 胶囊更圆润); 中等 802dp 与展开 1024dp 在左侧给 `WideNavigationRailCollapsed` 宽边栏 (项宽 96dp, 图标文字在边栏上部紧凑排列, 四个 tab 齐全在侧边); 矮窗 800x192dp 给图标在左文字在右的横排底栏. 试装 7 张截图均 0 崩溃, 选中态随点击精确跟随.  
  - 新默认试装阶段仍保留 `Modifier.padding(innerPadding)` 过渡写法, 改 `contentPadding` 与滚隐在 task 7/task 8 落地; 边栏宽度由库组件决定 (新默认实测项宽约 96dp), 页面内容通过库布局摆在边栏右侧, 后续页面宽度计算按实际边栏右缘避让, 不写死边栏宽度为固定数值.
  - 读屏核实程度: 本测试手机未安装 TalkBack, 已核 tab 容器 `focusable=true` 且子树含对应标签 `Text`; 真实读屏听播报留到 task 12/18 在有 TalkBack 的设备上实核, 不虚报已听过.
- **库默认 `navigationSuiteType` 的精确规则 (按当前 BOM 解析版本的库字节码核对, 正文不写版本号)**:
  - 窗口宽度紧凑时返回 `ShortNavigationBarCompact`; 否则桌面半折 (tabletop) 或高度紧凑时返回 `ShortNavigationBarMedium`; 都不命中时返回 `WideNavigationRailCollapsed`.  
  - 窗口信息用非实验非弃用的 `currentWindowAdaptiveInfoV2()` 读取; 不用已标 `Deprecated` 的旧入口, 也不直接调库内部已弃用的 `getWindowAdaptiveInfoDefault`.  
  - 内容 `content` 插槽固定且为 `@Composable () -> Unit`, `state` 参数非实验非弃用, 默认 `rememberNavigationSuiteScaffoldState(NavigationSuiteScaffoldValue.Visible)`.  
  - 常规手机竖屏给底栏, 常规平板与折叠展开态给边栏, 矮高窗口与桌面半折给底栏: 后两者属于 `FR-12` "等效的自适应形态" 与 `1-requirements.md` R-1 明写的例外, 验收按 R-1 新口径判, 不再写 "R-1 不受影响" 的旧话.
- **失败退路 (选定乙与新默认之后)**:
  - 若某真挖孔或折叠矩阵格的默认 `navigationSuiteType` 形态导致常规态 R-1 验收不过, 优先查是否窗口高度或姿态分类与预期不符; 必须调整时在调用处显式传目标 `NavigationSuiteType` 固定该形态并单独核对矮窗条目可达性, 不推倒重写外壳.  
  - 若未来升级库后 `navigationSuiteType` 默认输出变化 (这是预期内的随库更新), 先跑三档预览与真机形态核对, 确认常规态仍满足 R-1 后更新原型记录; 若变成不满足 R-1 且显式固定后仍异常, 停下来报负责人回 D1, 不自建布局替代库.

### D2 窗口宽度分档与形态映射 (高风险)

- **甲 `material3-window-size-class` 的三档宽度 (已在宽度地基采用, 给 D4/D5 页面宽度取档用)**: 内部枚举 `AppWidthClass` 暴露 Compact, Medium, Expanded, 以 600dp 与 840dp 为界, 在 Compose 读取处用 `calculateWindowSizeClass` 与 `LocalWindowInfo` 容器宽度取当前窗口宽度, 窗口变化时重组更新.  
  好处: 断点直观, 只加一个 BOM 覆盖的条目; 派生的列数与最大宽度只作用在页面布局, 不扩散到外壳.  
  代价与记录: 改动落在 `gradle/toml/android.toml`, `app/build.gradle.kts`, `ui/base/adaptive/AppWidthClass.kt` 与单测; `calculateWindowSizeClass` 带实验注解 `ExperimentalMaterial3WindowSizeClassApi`, 已按局部 `@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)` 写法事先报负责人并获同意, 不外泄到其他文件; 回退改回一个入口函数并清理依赖条目.
- **乙 `material3-adaptive` 的窗口自适应信息**: 用 BOM 覆盖的 adaptive 库入口读取窗口信息, 再把它的五档宽度映射进三档外壳 (大档与特大档并进 Expanded).  
  好处: 五档信息直接给到 1200dp 与 1600dp 的分界, 以后要做更多列或桌面形态时不用换源.  
  代价: 多引入 adaptive 一组依赖, 窗口入口用非弃用的 `currentWindowAdaptiveInfoV2()` (旧入口已被弃用, 见 `docs/survey/2026-11-29-adaptive-layout-cn/workbuddy-deepseek-v4.1-flash-high/06-差距与建议.md:54-55` 与官方 `adaptive-dos-and-donts` 页), 选乙后外壳已通过试装使用它; 五档在要求里没有对应形态, 仍需映射, 复杂度只增不漏; 用户可见变化与甲相同; R-1, R-2 与预览同样受影响; 回退改回甲并把映射删掉.
- **推荐甲**. 直接原因: R-1 只需要三档宽度, 额外引入五档信息还要再压成三档, 多一层没有对应的需求. 根本原因: 本期的形态决定都集中在三个宽度档和列表列数上, 用一个窄入口封装, 以后换库只改这一个文件.  
  失败退路: 若三档入口不可用或不满足窗口缩放时的更新, 换乙并把映射写在同一个宽度档文件里; 仍取不到宽度就退回读当前窗口可用宽度再套同样断点, 并把这个限制记进验收.

下面这张表固定宽度档与页面布局 (以及常规窗口下的导航参考形态), 数值单位是 dp.  
选乙之后外壳导航形态由库默认 `navigationSuiteType` 决定 (规则见 D1: 紧凑宽给 `ShortNavigationBarCompact` 底栏; 非紧凑宽时非紧凑高且非桌面半折给宽边栏, 紧凑高或桌面半折给底栏, 与 `1-requirements.md` R-1 验收口径一致), 外壳不按 `AppWidthClass` 分支摆栏;  
`AppWidthClass` 与 `material3-window-size-class` 保留给 D4 的列数与宽度上限以及 D5 的设置页宽度上限用 (两者都不是按设备型号硬编码).

| 当前窗口宽度 | 宽度档 | 导航形态 | Home, Others, Prop 列数 | 列表内容最大宽度 | 设置页宽度上限 |
|---|---|---|---|---|---|
| 小于 600 | Compact | 底栏 | 1 | 不设限 | 不设限 |
| 600 到 839 | Medium | 导航边栏 | 1 | 单列 640 | 840 |
| 840 到 1199 | Expanded | 导航边栏 | 2 | 内容区总宽 1280 | 840 |
| 1200 及以上 | Expanded | 导航边栏 | 3 | 内容区总宽 1280 | 840 |

窗口宽度是当前窗口的宽度, 不是设备宽度: 分屏取分屏那一半, 自由窗口缩放到 600dp 以下就回到底栏, 折叠展开按新的宽度重取一次档, 全程不重启应用 (R-2).  
横屏手机宽度可能落进 Medium 但高度紧凑, 此时按库默认与 R-1 口径导航给底栏, 列表列数仍按 `AppWidthClass` 取 1 列; 高度非紧凑的竖屏平板或中等宽窗口落进 Medium 时导航给边栏与单列; 1:1 折叠屏内屏 802dp 落在 Medium, 4:3 折叠屏内屏 1024dp 落在 Expanded.

### D3 换档时页面状态保留 (高风险)

当前 tab 下标靠 `rememberSaveable` (`ui/AppRoot.kt:122`), 每条返回栈与装饰器在 `ui/AppRoot.kt:131-155`, 页面滚动状态在 `ui/base/list/MyModelListScreen.kt:112` 与 `ui/settings/SettingsScreen.kt:163`, 检测状态在条目级 ViewModel 里; Activity 重建时这些机制已能保住状态 (FR-13 AC4).  
每一条 tab 的 `NavBackStack` 与两个装饰器原样保留, 每条浏览记录仍各自独立, 切 tab 仍显示缓存且不重跑检测 (R-5).  
外壳的难点是自由窗口拖动或折叠展开时宽度档在原进程内连续变化, 如果外壳分支包住 `NavDisplay` 的调用点, 换分支会销毁并重建页面, 滚动位置, 检测中的界面状态与焦点都会丢, R-3 就不过.

- **甲 `movableContentOf` 托管内容**: 在 `AppRoot` 用 `movableContentOf` 把 `NavDisplay` 与当前页面包成一份可移动内容, 紧凑与边栏两个外壳分支都调用同一份实例, 分支只换外围栏的摆放.  
  好处: 改动只在 `ui/AppRoot.kt`, 两个分支各自保留完整的 `Scaffold` 或 `Row` 写法, 内容实例在调用点之间移动时 Compose 保留其状态, 这是 Compose 给自适应布局准备的常规工具.  
  代价: 需要核对焦点, 弹窗与保存状态附加器在移动后仍有效; 用户可见的是宽度跨档时 tab, 滚动与检测不跳; R-3 与 R-5 的验收依赖这条; 四个预览与现有入口都受影响; 回退到乙要重写外壳布局函数.
- **乙 单一外壳布局里固定内容调用点**: 自己写一个布局组合, 始终在同一个子节点位置调用页面内容, 只按宽度档把栏放在上方, 下方或左侧, 自己算内容内边距.  
  好处: 内容调用点在源码里只有一处, 不存在移动或销毁, 状态保留最直接.  
  代价: 要自己重写 `Scaffold` 的测量, 放置与 insets 计算, 或把现有 `Scaffold` 包在一个固定布局里只换栏位; 代码量与后续维护面比甲大; 用户可见行为同甲; R-1, R-4, R-3 与预览都受影响; 回退到甲要删掉自写布局.
- **外壳选乙后的方案取舍与核对结论**: 上面 D3 的甲 (`movableContentOf`) 与乙 (自建单调用点布局) 都是自建外壳下的候选, 外壳选定乙后不再为了换档重写外壳布局.  
  乙的 `NavigationSuiteScaffold` 内容插槽位置固定, 原型实测连续跨 600/840dp 扫宽时当前 tab 与列表滚动位置均保住; 后续 task 6 按 task 6 范围在检测运行与旋转下复核 R-3.  
  task 8 接 D6a 库默认滚隐时仍保持同一个 `NavigationSuiteScaffold` 与其唯一 `content` 插槽, 不为底栏与边栏拆成多个不同位置的外壳分支.  
  失败退路: 若 task 6 实机在检测运行或旋转时发现滚动或焦点状态仍丢, 先复现并报告, 不在页面里塞额外状态; 不得把 `NavDisplay` 拆进多个不同 `Scaffold` 分支 (甲原型早期双 `Scaffold` 分支已实测触发 `SaveableStateProvider` 重复 key 崩溃).

## 4. 大屏页面布局

### D4 列表网格与宽度上限 (高风险)

`Home`, `Others`, `Prop` 三页共用 `ui/base/list/MyModelListScreen.kt:99-195`, 所以网格只改一处; 卡片文本保持 `titleLarge` 与 `bodyLarge` 的默认换行, 不加 `maxLines` 或省略号 (FR-14 AC2).

- **甲 固定列数**: 所有宽度都用 `LazyVerticalGrid`, 列数按 D2 表取 1, 1, 2, 3, 中等单列与展开内容区用外层居中容器加 `widthIn(max = ...)`; 卡片之间与四周统一 12dp 间距, 中等单列容器上限 640dp, 展开内容区上限 1280dp.  
  好处: 列数与验收表一一对应, 实机核对只要看 600, 840, 1200 三个宽度; 只用一个滚动容器类型, 宽度跨档时滚动状态仍是同一种 `LazyGridState`; 能保留 `key = { it.key }`, `contentType = { it.type }` 与逐项动画.  
  代价: 改动在 `ui/base/list/MyModelListScreen.kt` 的列表容器, `PullToRefreshBox` 内部, 滚动条接线与卡片左右内边距; 用户看到的是展开宽度两列或三列, 中等单列居中且不再铺满; R-9, R-3, R-4 与三个列表页的预览受影响; `LazyGridState` 的滚动条扩展与网格里的 `animateItem()` 要先核对存在性; 回退改回 `LazyColumn` 单列加宽度上限.
- **乙 自适应最小单元宽度**: 所有宽度也用 `LazyVerticalGrid`, 但用 `GridCells.Adaptive` 给一个最小卡片宽度, 让列数随内容区宽度自动涨落, 外层同样加内容区上限.  
  好处: 不用维护 840 与 1200 两个列数阈值, 更宽的窗口自动多一列, 卡片宽度始终接近最小单元.  
  代价: 中等宽度 720dp 左右的内容区可能已经排成两列, 与 D2 表不一致, R-9 验收描述的是展开宽度多列, 但用户会在 1:1 折叠屏看到两列; 列数随窗口宽度连续变化, 实机矩阵核对更难写清; 改的文件与受影响验收同甲; 回退改回甲.
- **推荐甲**. 直接原因: R-9 的验收与 R-6 的设备矩阵需要可预期的列数, 固定列数让每个设备上的结果可复述. 根本原因: 卡片内容有长标题与多行内容, 固定列的阅读顺序与宽度上限比自动列数更容易保证行长不过长与顺序稳定.  
  失败退路: 若网格与下拉刷新或滚动条冲突且短期内修不好, 先退回 `LazyColumn` 单列加居中宽度上限, 只满足卡片不整宽, R-9 的多列部分记为缺口并向负责人报告, 不把缺口藏进验收.
- **顺序与状态**: 网格按行从左到右填, 与原检测清单顺序一致; `key` 与 `contentType` 保持原样, 卡片状态圆点与颜色语义不变; tab 选中态仍由 `ui/AppRoot.kt:122,127` 的 `currentTabIndex` 驱动, 不随列数变化; 卡片焦点以模型 `key` 为身份, 换列数后若焦点丢失, 在列表页用 `FocusRequester` 尝试回到同一个 key 的卡片 (待学习第 5 条核对网格焦点 API), 回不到就接受获取焦点位置重置, 不把焦点当成持久选中态.
- **设置页与卡片的宽度**: 卡片在列内仍 `fillMaxWidth()` (`ui/base/list/MyModelCard.kt:54`), 但单元格宽受列数限制; 标题与内容自动换行不截断; 设置页走 D5.

### D5 设置页与对话框宽度上限 (低风险)

无方案取舍: 设置页本来就是单列列表, 只在外层加内容区宽度上限并居中 (按 D2 表, 例如 840dp), 分组 `SettingsGroup` 保持 `fillMaxWidth()` 跟随外层; 两个 `AlertDialog` (`ui/settings/SettingsScreen.kt:359`) 的 modifier 加 `widthIn(max = 560.dp)` 或等价上限.  
理由: 不改变行结构, FR-17 条目与行为, 也不新增设置项; 用户可见的只是展开宽度下设置行与对话框不再铺满整宽 (R-9).  
失败退路: 若实机发现 `AlertDialog` 忽略 modifier 仍占满, 改用 `DialogProperties(usePlatformDefaultWidth = false)` 加显式 `widthIn(min = 280.dp, max = 560.dp)`; 对话框内容在最大缩放下溢出时, 给选项列加垂直滚动并重新实机核对 (见第 10 节风险).

## 5. 栏的显示状态与滚动联动

### D6 栏状态与滚动联动 (高风险)

四个界面共用外层官方顶栏滚动连接与底栏方向观察: 三张列表页用 `LazyVerticalGrid`, 设置页用 `LazyColumn`, 从内容区向上冒泡滚动事件; 观察方只判断方向不拦截下拉刷新与普通滚动.  
顶栏位移由官方 `TopAppBarState` 连续管理; 底栏由库 `NavigationSuiteScaffoldState` 的显隐状态与默认过渡驱动 (R-7 已对齐官方默认).

说明: D6a 与 D6b 条目里的 "甲 / 乙" 是滚动行为候选方案的编号, 不是外壳甲 / 乙. 外壳已选乙 `NavigationSuiteScaffold`.

- **D6a 滚动驱动方式 (顶栏官方 `TopAppBarScrollBehavior`, 底栏库默认 `hide()`/`show()`)**:
  - 候选取舍简记: 纯自建倍率偏移与在库 `state` 外叠加 `snapTo` 反向方案都曾评估过, 前者维护自写曲线与倍率; 后者经负责人在真机试装实测发现**快速惯性滑动 (Fling) 下有概率底栏不隐藏** (本地布尔状态与库内部进度状态脱节). 因此两者都不选.  
    选定方案完全用官方公开 API: **顶栏用官方 `TopAppBarScrollBehavior`, 底栏用 `NavigationSuiteScaffold` 自带的 `state` 默认 `hide()`/`show()`**, 滚隐节奏与中断衔接随官方库默认.
  - **顶栏接法 (官方 `app-bars` 指南 `scroll` 节标准写法)**:
    - 创建 `val topScroll = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())` (`enterAlways` 的非实验非弃用重载已核; 官方定义 "手指向上拉内容时收起, 下拉内容时展开", 与 R-7 方向一致).  
    - 内层 `Scaffold` 的 `modifier` 挂 `Modifier.nestedScroll(topScroll.nestedScrollConnection)`, 顶栏 `AppShellTopBar` 把 `scrollBehavior = topScroll` 传给 `TopAppBar` (`TopAppBar` 自带 `scrollBehavior` 参数).  
    - **为什么它解决慢拖与阈值问题**: 官方 `EnterAlwaysScrollBehavior` 内部不用固定像素阈值开关, 而是把滚动偏移连续累加进 `TopAppBarState` 的 `contentOffset` 与 `heightOffset` 直接推动顶栏, 松手时由官方 `snapAnimationSpec` 和 `flingAnimationSpec` 决定吸附到收起或展开; 顶栏高度与 `innerPadding` 由官方 `TopAppBar` 自己管理, 我们不再手写 `graphicsLayer` 移顶栏.  
    - `canScroll` 参数是官方条件钩子 (默认 `{ true }`), 若实测下拉刷新时误收顶栏, 通过官方 `canScroll` 排除该场景, 不另写像素阈值.
  - **底栏接法 (库默认 `state`, 只读库 `targetValue` 不维护本地布尔副本)**:
    - 创建 `val navState = rememberNavigationSuiteScaffoldState(NavigationSuiteScaffoldValue.Visible)` 并传给 `NavigationSuiteScaffold(state = navState, ...)`; `val scope = rememberCoroutineScope()`.  
    - **协程前提 (已核字节码, 必写进实现提醒)**: `navState.hide()`, `show()`, `snapTo()` 全是 **`suspend` 挂起函数**, 在非挂起的滚动回调里**必须包在 `scope.launch { ... }` 中调用**, 直接同步调用编译不过; 在 `LaunchedEffect` 内则可直接挂起调用.  
    - 触发判断: 在同一嵌套滚动链上用轻量 `NestedScrollConnection` 只观察滚动方向 (不消费偏移, 返回 `Offset.Zero`): 底栏形态下, 向下滚信号到达时先判断 **`navState.targetValue != NavigationSuiteScaffoldValue.Hidden`** 再 `scope.launch { navState.hide() }`; 向上滚信号到达时先判断 **`navState.targetValue != NavigationSuiteScaffoldValue.Visible`** 再 `scope.launch { navState.show() }`.  
      读库的 `targetValue` 属性 (接口已核存在) 而不是自己维护本地布尔变量, 避免本地状态与库内部进度脱节再次出现"该藏没藏". 方向信号用小幅同向累计防抖, 不写精确像素倍率.  **偏移正负号约定 (写进实现注释防再写反)**: Compose `Offset.y` 向下为正, 手指自下往上滑往后看时 `consumed.y < 0` 对应收起, 手指自上而下回看时 `consumed.y > 0` 对应回来.
  - **形态与 tab 切换复位 (消除隐藏态串到边栏)**:
    - 用 `LaunchedEffect(是否底栏形态)` 监测到**进入非底栏形态 (宽边栏)** 时, 执行 `navState.snapTo(NavigationSuiteScaffoldValue.Visible)` 并把官方顶栏 `topScroll.state.heightOffset` 复位为展开 (`0f`, `contentOffset` 也一并归零), 防止底栏隐藏态被 `remember` 带进边栏导致边栏也滑出隐藏.  
    - 切换 tab 时在 `LaunchedEffect(currentTabIndex)` 里同时复位两条栏显示: `navState.show()` 复位底栏, 并把公开的 `topScroll.state.heightOffset` 设为 `0f` (与进入边栏复位一致, `contentOffset` 同步清零, 只保证切 tab 顶栏回来; 这里用官方 `TopAppBarState` 公开可变属性, 不碰私有手段). 顶栏 `rememberTopAppBarState()` 在外壳常驻, 切 tab 不会自动重建, 所以必须显式复位.
  - 行为细则与验收: 底栏形态手指上滑往后看时顶栏滑出且底栏收起, 反方向回来, **中断时的衔接与回放采用官方组件默认行为** (`FR-12` AC1 已同步此口径); 切 tab 后两条栏显示; 下拉刷新与滚动条手势不受影响; Home, Others, Prop, Settings 四页各实看一次并记录中断衔接观感 (R-7).
  - 失败退路: 若官方顶栏 `enterAlways` 与内层 `Scaffold` 组合在真机上不触发 (例如外层库消费了滚动事件), 先核对 `Modifier.nestedScroll` 挂载位置是否在列表外层且事件能冒泡到它; 若库 `state` 底栏触发与顶栏节奏观感差太多, 把实机现象报负责人回第 12 节定夺, **不擅自改回 `snapTo` 做滚动反向** (已实测有 Fling 概率不隐藏的缺陷).
- **D6b 边栏形态下的滚动行为**:
  - **甲 顶栏随滚动收起, 边栏固定 (已选)**: 紧凑与边栏两种形态的顶栏都遵守同一套滚动行为; 边栏始终贴起始侧并把四个 tab 固定在原地.  
    好处: 顶栏行为在两种宽度下一致, 用户滚到列表中间仍能直接切换 tab; 边栏宽度不变, 列表网格不会因为边栏移动而横向重排. 代价: 收起顶栏后边栏顶部到屏幕顶端之间会露出边栏自身背景, 属于可接受的外观变化; 用户可见的变化只限顶栏滑动; R-7 与 R-4 的验收按这一行为写; 预览要覆盖边栏加顶栏收起态; 回退到乙只需关掉边栏宽度的顶栏滚动接线.
  - **乙 顶栏与边栏都固定 (未采用)**: 只有紧凑宽度有滚动收起, 边栏形态两条栏都不动.  
    好处: 大屏最稳定, 没有边栏形态的动画要验证. 代价: FR-12 原文把滚动写成外壳的一般行为, 大屏不滚会让大屏用户少一屏列表空间; R-7 在边栏形态下的验收会少一条覆盖; 回退到甲要加回装配.
  - **丙 顶栏与边栏都随滚动收起 (未采用)**: 边栏向起始侧滑出屏幕, 给列表让出宽度.  
    好处: 内容区最大化. 代价: 边栏宽度从固定值变成 0 会让网格列宽每帧重排, 容易掉帧; 滚动时四个 tab 不可见, 焦点与读屏定位变复杂; R-1, R-3, R-7 与 R-10 都要额外验证; 回退到甲要撤掉横向动画与宽度变化.
- **采用 D6b 甲的理由**: 直接原因: 边栏是切换 tab 的常驻入口, 宽度变化重排的代价远大于多出的几十 dp 内容宽度. 根本原因: 底部导航会随滚动消失但侧边导航在桌面与平板上是固定的导航骨架, 不应和孩子一起滚走.
- **内边距, 系统栏透明与底部留白契约 (R-4, 含负责人的 Edge-to-Edge 与挖孔要求)**:
  - **已改掉的现状**: task 8 之前外壳在内容槽里用 `Modifier.padding(innerPadding)` 布局级 padding 把滚动视口裁进安全区, 列表画不到系统栏后面.  
  - **目标要求 (原地展开, 不使用代号)**: 列表内容要能在系统状态栏与系统导航栏 (`SystemBar`) 区域中显示; 顶栏或底栏随滚动收起后, 列表内容延伸进 `SystemBar` 区域显示并被 `SystemBar` 盖住一部分, 最大化利用窗口显示布局; 同时满足 `FR-12` "既不裁掉内容, 也不留下一段点不到的空白" (R-4).  
  - **库 inset 消费与内容扩展的真实机制 (已从库字节码确认, 不再写成未知)**:
    1. 所选 `navigationSuiteType` 重载内部同样调用 `NavigationSuiteScaffoldLayout` 测量摆放内容槽: 内容约束按 `窗口尺寸 - 导航组件尺寸 * 隐藏动画进度` 计算, 隐藏进度到 0 时内容槽扩满全窗口; 内容外层 Box 挂 `Modifier.navigationSuiteScaffoldConsumeWindowInsets` (该调用在新重载 lambda 的字节码偏移已核).  
    2. 内层 `Scaffold` 自身的规则是 `contentWindowInsets.exclude(consumedWindowInsets)` (减去外层已经消费的 inset 后算 `innerPadding`), 由此三种状态下内层 `Scaffold` 给内容的 `innerPadding.bottom` 精确为:
       - **(a) 底栏显示或过渡中**: 外层消费了底栏高度与系统底部 inset, 内容槽高度也已扣掉底栏实测高 -> 内层 `innerPadding.bottom` 为 **0** (内容槽本身就在底栏上方不重叠);  
       - **(b) 底栏完全收起且库判定动画结束** (`currentValue == Hidden` 且 `!isAnimating`): 外层改消费无 inset (`NoWindowInsets`), 内容槽扩满 -> 内层 `innerPadding.bottom` 变为**系统底部导航栏 inset**;  
       - **(c) 边栏形态**: 外层消费边栏起始侧 inset, 内容槽宽度扣掉边栏宽度 -> 内层左侧不重复出边栏 inset, `innerPadding.bottom` 为**系统底部导航栏 inset**.  
    3. 视觉与内边距同步的注意点: `isAnimating` 读的是库内部 `Animatable` 的 `isRunning`, 而布局进度还有一层动画追随; 因此底部 `innerPadding.bottom` 从 (a) 的 0 切到 (b) 的系统 inset 可能**不是逐像素连续曲线, 而是在隐藏收尾时切换** -> 对滚到底的末项可能有跳变, 这是 task 8 必测项 (见下条退路).  
  - **页面 `contentPadding` 接法与公式口径**:
    1. 外壳把内层 `Scaffold` 的 `innerPadding` (`PaddingValues`) 作为数据传给四个页面 (三张列表页 `LazyVerticalGrid`, 设置页 `LazyColumn`), 与页面原有边距合并后传给滚动容器的 `contentPadding`; **滚动容器外层不再套 `Modifier.padding(innerPadding)`**.  
    2. 顶部 `contentPadding.top` **固定取顶栏完全展开时的总高度 (顶部状态栏 inset + 顶栏展开高), 不取实时 `innerPadding.calculateTopPadding()`**: 已核官方 `TopAppBar` 带 `scrollBehavior` 时自身测量高度随 `heightOffset` 缩小 (收起后只剩顶部状态栏 inset), 实时 `innerPadding.top` 会逐帧变小. 外壳用一个 `remember` 变量记录展开态值 (仅当 `topScroll.state.heightOffset == 0f` 顶栏完全展开时更新为当时的 `innerPadding.calculateTopPadding()`), 顶栏收起过程中保持该记录值不变; 页面拿到后列表开头首行不被挡, 往下滚时这段固定开头内边距随内容滚走, 后续卡片自然滑进顶部 `SystemBar` 区域显示.  
    3. 底部 `contentPadding.bottom` 取上面 (a)(b)(c) 的内层 `innerPadding` 底部值加页面原有底部边距, 就能自动在底栏显示时不留多余空白, 底栏收起和边栏态保留系统底部 inset (满足 R-4).  
       若收尾切换时末项出现回弹或抖动, 退路是**保留底部系统 inset 来源不动**, 在底栏过渡期间固定页面底部 `contentPadding`, 等动画结束后再切换合并值; **严禁把内层 `Scaffold` 的 `contentWindowInsets` 整体收窄为空** (那会把 (b) 和 (c) 的底部系统导航栏 inset 抹成 0, 直接破坏 R-4 与 AC2).  
    4. 下拉刷新指示器显式下移: `ui/base/list/MyModelListScreen.kt:128-139` 的 `PullToRefreshDefaults.Indicator` 在 `Modifier.align(Alignment.TopCenter)` 之后用非实验的 `Modifier.offset` 加上同一个**固定的顶部展开内边距**记录值, 指示器不钻进顶栏或状态栏后面. 手势导航与三键导航各实核一次.
  - **系统栏与导航容器色 (按官方默认)**:
    - 系统状态栏与系统导航栏本身已经透明 (`ui/MainActivity.kt:48-62` 的 `enableEdgeToEdge` 传 `TRANSPARENT` 且 `isNavigationBarContrastEnforced = false`, 系统 `navigationBars` 带 `SUPPRESS_SCRIM`), 维持现状.  
    - 导航栏与边栏容器色跟随官方 `NavigationSuiteDefaults.colors` 与主题默认. 之前看着像 "栏不透明" 主要是列表视口被布局 `padding` 截断看不到内容滚到栏后. 若日后要把底栏本身调透明, 官方入口是 `navigationSuiteColors` 的底栏容器色参数, 本次不默改默认色.
  - **挖孔与测试设备环境**:
    - 挖孔避让按各测试手机系统实际上报的窗口 inset 处理: 测试机若保留系统模拟挖孔叠加层, 其 `statusBars` 与 `displayCutout` 顶部 inset 高度由该环境决定; 代码不硬编码任何挖孔像素值, 也不额外叠加 `displayCutout` padding 造成双补 (顶栏已含 `statusBars` inset).  
    - 列表滚动后内容照常进入 `SystemBar` 区域显示, 不留永久死空白; 换用新测试手机时按该机真实上报的窗口 inset 实测记录, task 18 覆盖真挖孔与不同密度设备.
  - **边栏间距与方向**:
    - 边栏形态下内容槽已按库测量摆在边栏右侧, 卡片左缘与边栏右缘保持页面原有约 12dp 间距, 不多加一段系统左 inset; 从右到左语言下边栏在起始侧 (库负责), task 8 复核.

### D7 滚动条设置的关系 (低风险)

无方案取舍: `LocalScrollBarMode` (`ui/base/list/MyModelListScreen.kt:44-45`), `SettingsStore` 的两个滚动条流 (`ui/settings/repository/SettingsStore.kt:72-76`) 与 `ScrollBarMode.drawsScrollBar` (`base/MyApplication.kt:36-46`) 原样保留, 不新增设置项; 仓库今天的滚动条是 Material 3 的 `Modifier.nonInteractiveScrollbar` (`ui/base/list/MyModelListScreen.kt:151-155`, `ui/settings/SettingsScreen.kt:173-177`), 没有单独的 `AppScrollBar` 类型.  
理由: 现有 None 与 Normal 两档已接线, 网格化以后只需把 `Modifier.nonInteractiveScrollbar(...)` 从 `LazyColumn` 移到 `LazyVerticalGrid` 的状态上 (待学习第 5 条核对网格状态扩展); 滚动条挂在列表自身, 栏收起不影响它, 缩放也不改变它的宽度与档位. 若网格状态没有现成的滚动条扩展, 保留 `LazyColumn` 的滚动条接线只做单列回退, 并把 R-9 多列记为缺口向负责人报告.

## 6. 键鼠, 焦点与快捷键

### D8 悬停态与焦点指示 (高风险)

- **甲 依赖组件默认状态**: 先不写统一装饰, 只在实机核对 `Card(onClick)` (`ui/base/list/MyModelCard.kt:45-52`), `ListItem(onClick)` (`ui/settings/SettingsScreen.kt:323-332`), 手写开关行 (`ui/settings/SettingsScreen.kt:404-429`) 与导航项的默认焦点/悬停态, 缺哪补哪.  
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
- **Esc 细则**: 在 `SettingsChoiceDialog` (`ui/settings/SettingsScreen.kt:348-387`) 的对话框根挂预览按键处理, 遇到 `Key.Escape` 调现有的 `onDismiss` 并消费; 取消按钮与点外部关闭保持不变. 对话框打开时焦点应留在对话框内, Esc 只关对话框, 不切 tab 不触发其他快捷键. 失败退路: 若外接键盘下 Esc 事件到不了 Compose 对话框, 改用外壳根按键处理查当前是否有打开中的对话框, 再调它的关闭回调; 仍不行就用 `DialogProperties` 的返回键路径, 并在待学习清单里记平台差异.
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

- **改动落在哪里**: `gradle/toml/android.toml` 与 `app/build.gradle.kts` 的宽度档与 suite 条目已就位 (外壳已选定 `NavigationSuiteScaffold` 新 `navigationSuiteType` 默认); `ui/AppRoot.kt` 外壳已换为新默认组件入口, 并按 D6a/D6b 接上 `state` 滚隐与 `contentPadding`; 后续加快捷键与缩放包装;  
  宽度档文件 `ui/base/adaptive/AppWidthClass.kt` 已建好 (含单测, 局部 `@OptIn` 已获同意); 放方向累积防抖与底栏触发信号逻辑的 `ui/base/adaptive/BarVisibilityState.kt` 也已建好 (含单测);  
  后续新建三个源文件: `ui/base/adaptive/InteractionStates.kt` 放共用悬停焦点装饰, `ui/base/adaptive/ContentZoom.kt` 放缩放倍率逻辑,  
  `ui/base/list/ModelClipboard.kt` 放复制文本帮助函数; `ui/base/list/MyModelListScreen.kt` 换网格 (`contentPadding` 与下拉刷新指示器偏移接线已落地);  
  `ui/base/list/MyModelCard.kt` 加长按, 右键, 焦点/悬停, 菜单; `ui/settings/SettingsScreen.kt` 加宽度上限, 对话框宽度, Esc/焦点/悬停 (`contentPadding` 接线已落地);  
  需要新增的文案加进对应资源目录的四份语言副本.  
  不动 `BaseListViewModel`, 检测链, Repository, `SettingsStore` 的设置项与存储键, 主题的颜色与排版取值, 四个 tab 的顺序, 设置页条目清单, `NavKeys`. 不新增持久化设置.
- **依赖结论 (技术补充项)**: `material3-window-size-class` 与 `material3-adaptive-navigation-suite` 都由 `gradle/toml/android.toml:22` 的 BOM 管理, 走稳定发布线, 符合 [09-构建约定](../../agents-cn/09-构建约定.md):21-22 的版本分级;  
  suite 传递带入的 `material3.adaptive` 与 `androidx.window` 已解析为稳定版, 不另加裸版本号条目. 不引入 Beta, Alpha 或 Canary.  
  外壳与 D6a 用到的 `NavigationSuiteScaffold` (`navigationSuiteType` 重载), `NavigationSuiteItem`, `rememberNavigationSuiteScaffoldState`, `NavigationSuiteScaffoldDefaults.navigationSuiteType`, `currentWindowAdaptiveInfoV2()` 以及顶栏 `TopAppBarDefaults.enterAlwaysScrollBehavior` 与 `rememberTopAppBarState` 均已核为非实验非弃用; 弃用的旧 `currentWindowAdaptiveInfo()` 不使用.  
  `Modifier.nestedScroll`, `TopAppBarScrollBehavior.nestedScrollConnection`, `TopAppBarState.heightOffset`/`contentOffset` 公开属性与 `Modifier.offset` 均为非实验 API (`heightOffset`/`contentOffset` 在接口中已核公开可写); 后续换其他 API 仍按 `07-代码规则` 先查实验注解.  
- **现有测试与预览**: 现有 JUnit 4 单测不碰界面, 期望值不改, 应保持全绿; 宽度档单测已存在并通过. 现有四个预览文件 (`ui/AppRoot.kt:369-396`, `ui/base/list/MyModelListScreen.kt:197-216`, `ui/base/list/MyModelCard.kt:134-147`, `ui/settings/SettingsScreen.kt:470-501`) 的三档浅色与深色必须继续不报错; `AppRootShell` 与列表内容加默认参数以免预览全改; 另补缩放前后预览, 同页可看 (四个预览文件的三档预览均已就位并通过 `assembleFossDebug` 编译).  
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
  - 自由窗口连续缩放会让导航形态与列数变化, 状态保留靠 D3 的乙固定内容插槽; 若实机发现列表跳动或焦点丢失, 记录宽度与步骤后回 D3 退路, 不在页面层堆额外状态.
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

1. 外壳路线已定乙 (`NavigationSuiteScaffold` 的 `navigationSuiteType` 新默认组件入口), 顶栏滚隐已定官方 `enterAlwaysScrollBehavior`, 底栏滚隐已定库默认 `hide()`/`show()`, R-1 与 R-7 均已按官方默认对齐. 若 task 8 实测官方 `enterAlways` 与库 `state` 触发不同步, 停下回这里请负责人定取舍 (不自加 `snapTo` 反向或自建外壳).

## 13. 待学习清单

1. 宽度档条目与 `AppWidthClass` 已落地 (局部 `@OptIn` 实验 API 已获负责人同意); 后续若 `AppWidthClass` 改读 adaptive 窗口入口, 先核对 `currentWindowAdaptiveInfoV2()` 的非弃用签名再替换.  
2. `NavigationSuiteItem` 在 `ShortNavigationBar` 与 `WideNavigationRail` 容器下的默认尺寸, 排列与 item 间距 (`NavigationSuiteItem` 自身没有 `windowInsets` 参数, 容器 inset 归容器与外层 helper 管), 从右到左起始侧摆放, 悬停与焦点状态以及矮窗横排底栏的可读性, 在 task 8 与 task 11/12 实机复核.  
3. 核对固定的顶部 `contentPadding.top` 记录值与顶栏完全展开时的 `innerPadding.calculateTopPadding()` 相等, 以及它与底栏 (a)(b)(c) 三态下 `innerPadding.bottom` 实测值和末项是否回弹的实机表现.  
4. `TopAppBarScrollBehavior.nestedScrollConnection` 与底栏方向观察 `NestedScrollConnection` 在同一列表滚动链上的执行顺序, 与下拉刷新共存时 `canScroll` 钩子的用法, 以及 `scope.launch` 调 `suspend` 的 `hide()/show()` 触发频率控制.  
5. `LazyVerticalGrid` 的 `scrollIndicatorState` 扩展是否存在, `animateItem()` 在网格作用域是否可用, `key` 与 `contentType` 是否照旧, 网格方向键焦点遍历与滚到可见是否自动生效.
6. `hoverable`, `collectIsHoveredAsState`, `onFocusChanged`, `focusable` 与 `focusGroup` 的可用性与实验注解; Material 3 的导航项, `ListItem` 与 `Selectable`/`Toggleable` 行是否已自带可见悬停与焦点态, 避免双层叠加.
7. 鼠标与触控板次键在 Compose 指针事件里的字段与事件类型, `combinedClickable` 或手势检测的实验注解, `DropdownMenu` 的偏移定位, 关闭, Esc 与焦点行为; 若要用实验 API 先报告负责人.
8. 当前 Compose 版本可用的剪贴板入口 (`LocalClipboardManager` 或新的 `LocalClipboard` 一类) 与弃用状态, `ClipData.newPlainText` 的 label 与 Android 13 以上系统预览的实际表现.
9. `PointerEventType.Scroll` 与 `PointerEvent.keyboardModifiers` 的字段, 滚轮每格 delta 的正负与量级, 触控板捏合在 Android 模拟器, Chromebook 与桌面窗口预览上以何种事件送达, 以及根级覆盖 `LocalDensity` 后对话框与预览是否继承.
10. `AlertDialog` 的 modifier 在展开宽度下是否真的限制宽度, `usePlatformDefaultWidth = false` 与 `widthIn` 组合在模拟器上的表现, 最大缩放加横屏时选项列是否溢出.
11. 官方测试矩阵所用的模拟器配置在当前 Android Studio 的可用名字 (1:1 内屏折叠屏, 4:3 内屏折叠屏, Pixel Fold, Medium Tablet, Desktop preview 是否需 Canary), 以及 Play Console 当前上传入口与提交页面.
12. 快捷键 `Ctrl+Tab`, `Ctrl+R`, `Ctrl+,`, `Ctrl+C`, `Ctrl+0` 与方向键在外部键盘, Chromebook, 桌面窗口与模拟器上是否被系统截走; 若冲突, 按 D10 的替换键位核对并写进验收.
13. task 8 真机核对顶栏官方 `enterAlways` 慢拖连续推动与松手吸附, 底栏纯库 `state.hide()/show()` 中断衔接观感与四页一致性, 以及 `targetValue` 判重后是否消除误触发或漏触发.
