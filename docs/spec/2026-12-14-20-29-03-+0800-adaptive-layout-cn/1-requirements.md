# 需求文档: adaptive-layout

> **状态**: living. 流程见 [13-工作流](../../agents-cn/13-工作流.md).  
> 参考材料: [自适应布局调查](../../survey/2026-11-29-adaptive-layout-cn/README.md) (2026-11-29, 三份独立调查);  
> 已完成的前置 spec: [material-3-expressive](../../spec/archived/2026-11-30-22-37-17-+0800-material-3-expressive-cn/1-requirements.md) (已归档).  
> 问题条目: [39 无 NavigationRail / 自适应布局](../../dev/issues-cn/07-UI与无障碍/39-无自适应布局.md),  
> [38 工具栏与底栏不随滚动移出屏幕](../../dev/issues-cn/archived/07-UI与无障碍/38-工具栏不随滚动隐藏.md).

## 原始需求 (负责人预写, 任务结束前不改)

问题: 解决 Google Play 2027-04 Tier 3 (T3) 上架要求  
打算: 按照 Google 的 T3 的 要求, 逐个检查, 不满足条件的, 通过 Material 3 Expressive 的 Adaptive 库等 改一下. 甚至 有余力的话, 可以把 T2 T1 也做一做.  
风险: 表面看起来 当前项目 已经满足了 大部分 T3, 但是 仍需打磨细节, 改善用户体验. 测试也是个大麻烦, Android Adaptive 形态太多了.

## 需求条目

**R-1 大屏换成导航边栏**  
外壳导航形态跟随官方 `NavigationSuiteScaffold` 库默认行为 (随库更新变化, 不自己写死宽度阈值覆盖库默认): 库默认在窗口宽度紧凑或高度紧凑, 或桌面半折 (tabletop) 姿态时给底部导航, 其余情况给侧边导航.  
这就是上游 FR-12 主原文说的 "或者等效的自适应形态".  
来源: FR-12 原文 "底部: **底栏**按这个顺序放四个 tab: **Home, Others, Prop, Settings**;  
大屏上显示成**导航边栏**, 或者等效的自适应形态." (`docs/requirements-cn/05-功能需求-手段变体外壳.md:57-58`);  
NFR-8 原文 "界面用自适应布局: 手机, 平板, 折叠屏, 窗口缩放与多窗口都要能用."  
(`docs/requirements-cn/03-非功能需求与路线图.md:16`); issue #39 已采纳方向原文 "用 `WindowSizeClass` 分档,  
中等与展开宽度把底栏换成 `NavigationRail`, 紧凑宽度维持现状." (`docs/dev/issues-cn/07-UI与无障碍/39-无自适应布局.md:29-30`, 该句按早期纯宽度描述记录, 以本条主标准与库默认为准);  
官方依据: [build-adaptive-navigation](https://developer.android.google.cn/develop/ui/compose/layouts/adaptive/build-adaptive-navigation)  
默认行为说明 ("宽度或高度较小, 或者设备处于桌面模式给导航栏, 其余给侧边导航栏") 与  
[use-window-size-classes](https://developer.android.google.cn/develop/ui/compose/layouts/adaptive/use-window-size-classes) 对高度紧凑场景的说明.  
验收: 常规手机竖屏 (紧凑宽度) 为底栏四个 tab; 常规平板与折叠屏展开态 (非紧凑宽度且非紧凑高度, 非桌面半折) 四个 tab 在侧边, 底栏不出现;  
窗口高度紧凑或处于桌面半折姿态时按库默认给底部等效自适应形态, 四个 tab 均完整可见可点, 不溢出屏幕;  
各形态下顺序都是 Home, Others, Prop, Settings, 选中态与实际界面一致; 图标与文字齐全, 读屏读得出 tab 名.

**R-2 按窗口宽度取档, 不按设备型号**  
分屏, 自由窗口缩放, 折叠展开都按当前窗口的宽度重新取档, 不写死设备类别.  
来源: NFR-8 原文 "窗口缩放与多窗口都要能用" (`:16`); issue #39 原文 "而 `AppRoot()` 的每条标签各自一条  
`NavBackStack` 的结构不用动." (`:31`).  
验收: 平板上把窗口拖窄到手机级别宽度, 外壳变成底栏; 拖宽回到边栏, 全程不重启应用; 分屏占一半时按那一半取档;  
折叠屏展开与合上各取一次档.

**R-3 换档时不丢状态**  
取档变化 (旋转, 缩放, 分屏, 折叠展开) 与检测同时发生时, 选中 tab, 列表滚动位置, 检测状态都不重置.  
来源: FR-13 AC4 场景原文 "Given 某个界面的检测正在跑 When 用户旋转屏幕或切换主题 Then 检测状态不会重置,  
也不会重复 And 加载状态不会卡住" (`docs/requirements-cn/05-功能需求-手段变体外壳.md:131-135`).  
验收: 检测跑着的时候连续做旋转与拖拽缩放, 界面回来仍是同一个 tab, 列表停在原位置, 检测不重跑, 不卡加载.

**R-4 留白在两种栏形态与栏收起状态下都对**  
底栏形态按 View 时代效果在列表底部固定保留一个完整底栏高度 (含系统底部 inset), 底栏收起与回来不改变这个留白;  
边栏形态不留底栏高度, 只保留系统底部导航栏 inset; 最后一行完整可见.  
来源: FR-12 原文 "全面屏: 列表底部留白要算上系统导航栏和底栏, 既不裁掉内容, 也不留下一段点不到的空白." (`:61`);  
FR-12 AC2 原文 "两种栏状态下底部留白都正确." (`:70`); 负责人 2026-12-30 指定 BottomNavigationBar 显隐与 paddingBottom 等全部照 View 时代效果做.  
验收: 底栏形态下滚到列表底部, 底栏显示与收起时最后一行停在同一位置, 下方留白等于底栏高度, 上方无额外空白;  
边栏形态下最后一行完整可见且下方只留系统导航栏 inset; 有手势导航栏的设备上两种形态各看一次.

**R-5 导航行为不变**  
切 tab 仍显示缓存, 不重跑已加载界面的检测; 每个 tab 的浏览记录各自独立.  
来源: FR-13 AC2 场景原文 "Given 某个界面已经加载过, 数据已缓存 When 用户切到别的 tab 再切回来 Then 应用显示缓存,  
从不重跑这个界面的检测" (`docs/requirements-cn/05-功能需求-手段变体外壳.md:119-122`).  
验收: 边栏与底栏两种形态下各切一轮四个 tab, 已加载的界面都直接显示缓存; 每个 tab 的返回行为与今天一致.

**R-6 Tier 3 逐条核对与形态实测**  
按 Google Play Tier 3 判据逐条在设备或模拟器上核对, 并把 NFR-8 列的每一种形态都实际跑过一次, 结论落盘.  
来源: 原始需求 "解决 Google Play 2027-04 Tier 3 (T3) 上架要求", "按照 Google 的 T3 的 要求, 逐个检查";  
调查的 Tier 3 逐条对照 ([04-场景范围与本仓库映射](../../survey/2026-11-29-adaptive-layout-cn/zcode-glm-5.3-flash-max/04-场景范围与本仓库映射.md));  
NFR-8 原文 "手机, 平板, 折叠屏, 窗口缩放与多窗口都要能用" (`:16`).  
验收: 设备与窗口按调查给的官方矩阵取 (Googlebook 160 ppi, 1:1 内屏折叠屏 802x802 dp, 4:3 内屏折叠屏 1024x768 dp,  
Pixel Fold, 8 寸平板 1024x640 dp, 10.5 寸平板 1280x800 dp, 13 寸 Chromebook 1600x900 dp, 可调整大小的模拟器, 桌面窗口预览);  
每条判据逐条判定并写明设备与形态; 每台上过一遍: 竖横屏, 分屏, 窗口缩放, 折叠展开, 外接键盘与鼠标,  
看有没有信箱模式, 内容溢出, 状态丢失; 结果记进验收节, 失败项要么修掉, 要么写成 issue 点名出自本 spec.

**R-7 两条栏随滚动收起**  
紧凑宽度下, 手指自下往上滑往后看新内容时, 顶栏整块随列表一起滑出屏幕并把底栏收起; 反方向滚动时顶栏整块随列表一起回来, 底栏回来.  
顶栏与列表按同量移动, 顶栏不压扁; 列表惯性结束后松手, 顶栏按最近的一边做动画吸附, 推出不足顶栏整块高度一半时回到展开, 达到一半时完全推出屏幕, 吸附动画期间列表同步移动同样的距离; 顶栏动画在手指拖动列表开始滚动时立即取消并接管滚动.  
底栏用 `NavigationSuiteScaffold` 自带导航状态 (`hide()`/`show()`) 驱动, 节奏与中断衔接采用官方组件默认行为, 随库更新演进.  
屏幕宽到用边栏时, 边栏固定不动, 顶栏仍按同一规则滑出与回来 (见 `2-design.md` D6b).  
来源: FR-12 滚动行为原文 "当手指上滑, 也就是列表向下滚时, 应用应把顶栏整块随列表一起滑出屏幕, 并把底栏收起.  
顶栏与列表按同量移动, 顶栏不压扁; 列表惯性结束后松手时顶栏按最近的一边做动画吸附, 推出不足一半回到展开, 达到一半完全推出屏幕, 吸附期间列表同步移动同样的距离. 当手指反方向滚动时, 应用应让顶栏整块随列表一起回来并让底栏显示出来; 顶栏动画在手指拖动列表开始滚动时立即取消并接管滚动, 底栏的节奏与中断衔接采用官方组件默认行为." (`docs/requirements-cn/05-功能需求-手段变体外壳.md:63-65`);  
FR-12 AC1 原文 "向下滚顶栏整块随列表一起滑出屏幕且底栏收起, 向上滚顶栏整块随列表一起回来且底栏显示, 顶栏不压扁且吸附时列表同步移动, 顶栏松手按最近一边吸附, 顶栏动画在手指拖动列表开始滚动时立即取消并接管滚动, 底栏衔接采用官方组件默认行为." (`:69`);  
issue #38 原文 "已定要做: 底栏恢复 View 时代的滚隐效果, 工具栏同样滚隐 (回到 2022-02 之前那三面旗的形态)."  
(`docs/dev/issues-cn/archived/07-UI与无障碍/38-工具栏不随滚动隐藏.md:34-35`).  
验收: 紧凑宽度下按 FR-12 AC1 实机看一遍: 推出不足整块高度一半松手弹回展开, 达到一半松手完全推出屏幕且状态栏区域露列表, 从收起态下拉不超过一半保持收起, 超过一半完全展开; 吸附期间列表同步移动同样的距离且标题与卡片间距不变, 惯性结束后再吸附, 手指拖动列表开始滚动时立即取消顶栏动画接管;  
按 FR-12 AC1 核对底栏按滚动方向立即收起与回来 (0dp 阈值, 对齐 View 时代 HideBottomViewOnScrollBehavior) 及官方衔接观感, 底栏隐藏后短页面下拉也能立刻拉回, 吸附动画不驱动底栏; Settings 不能滚时顶栏不动; 回到列表顶顶栏偏移归 0 且首卡位置复原; 列表顶或底到边界无法继续滚动时, 顶栏吸附动画仍走完目标; Home, Others, Prop, Settings 四个界面各看一次; 边栏形态下确认边栏固定不动且顶栏滑出与回来正常.  
选型实测记录: 试装在库默认外叠加 `snapTo(Visible)` 做反向回弹时, 快速惯性滑动下有概率因内部进度与状态值脱节导致底栏不隐藏,  
故底栏定为纯库默认 `hide()`/`show()`, 不叠加 `snapTo` 反向.

**R-8 折叠屏截图与 Play 申报**  
按 Google Play Tier 3 要求准备并提交折叠屏截图, 补齐 2027-04 前的上架材料.  
来源: 原始需求 "解决 Google Play 2027-04 Tier 3 (T3) 上架要求";  
调查 [05-待办与建议](../../survey/2026-11-29-adaptive-layout-cn/minimax-code-minimax-m3.1-flash-high/05-待办与建议.md) "2027-04 前交 3 张折叠屏截图";  
调查 [06-差距与建议](../../survey/2026-11-29-adaptive-layout-cn/workbuddy-deepseek-v4.1-flash-high/06-差距与建议.md) P0 "三张折叠屏截图: 1:1 内屏至少一张, 4:3 内屏至少一张,  
10:16 纵向折叠外屏至少一张. 模拟器截出来的图官方明确说合规."  
验收: `firebase` 变体在 Play Console 商品详情页补齐 3 张折叠屏截图: 至少一张 1:1 内屏, 至少一张 4:3 内屏,  
至少一张 10:16 折叠外屏竖屏; 截图可用真机或模拟器; 标准 2 张手机截图已有; `foss` 变体只走 GitHub Releases,  
不做这一步; 上传与申报结果记入验收节.  
注: 两份调查对截图规格写法不一致, 一份只写了 4:3 加 10:16, 没提 1:1; 开工前按官方公告页核一遍, 结果记进 `2-design.md`.

## Tier 2 需求 (本轮纳入)

**R-9 大屏列表布局**  
展开宽度下列表不再整宽单列: 列表采用多列或网格; 卡片与正文行长有上限, 不被拉伸铺满; 对话框在大屏上不整宽.  
来源: 负责人决定 "T2 也在本 Spec 做"; 调查 [05-Tier2-与-Tier1-逐条判定](../../survey/2026-11-29-adaptive-layout-cn/workbuddy-deepseek-v4.1-flash-high/05-Tier2-与-Tier1-逐条判定.md) 界面区 "自适应网格布局, 列布局";  
调查 [06-差距与建议](../../survey/2026-11-29-adaptive-layout-cn/workbuddy-deepseek-v4.1-flash-high/06-差距与建议.md) P3 "展开宽度下换成 `LazyVerticalGrid` 排两列或多列";  
调查 [06-Tier2-逐条对照](../../survey/2026-11-29-adaptive-layout-cn/minimax-code-minimax-m3.1-flash-high/06-Tier2-逐条对照.md) "UI_Secondary_Elements ... 列表卡片里的文字在大屏上整宽铺开".  
验收: 展开宽度下 Home, Others, Prop 列表为多列或网格; 卡片文字不整宽拉伸; 设置页 `AlertDialog` 不整宽; 实机截图记验收节.

**R-10 悬停态, 焦点指示与键盘导航**  
可交互元素有悬停态与清晰的焦点指示; 外接键盘用 Tab 与方向键能走完四个 tab 与设置页, Esc 能关掉对话框.  
来源: 负责人本轮决定; 调查 06-Tier2-逐条对照 "Drawable_Focus", "Keyboard_Navigation", "Keyboard_Exit", "Hover_States";  
调查 [05-Tier2-与-Tier1-逐条判定](../../survey/2026-11-29-adaptive-layout-cn/workbuddy-deepseek-v4.1-flash-high/05-Tier2-与-Tier1-逐条判定.md) "界面元素有悬停状态", "触摸目标够大且可触及, 可交互的可绘制对象可聚焦".  
验收: 外接键盘与鼠标在模拟器或真机上走一遍: 焦点始终可见; Tab 与方向键到达四个 tab 和设置页每行; Esc 关闭对话框; 鼠标移到可点元素有悬停反馈.  
触摸目标 48dp 已由 M3 组件提供, 纳入 R-6 实测核对, 不另立条目.

**R-11 常用操作键盘快捷键**  
常用操作提供键盘快捷键: 切换 tab, 列表上下移动, 刷新, 打开设置, 复制当前焦点卡片; 具体键位在 `2-design.md` 定.  
来源: 负责人决定 "把复制补进 R-11"; 调查 [05-Tier2-与-Tier1-逐条判定](../../survey/2026-11-29-adaptive-layout-cn/workbuddy-deepseek-v4.1-flash-high/05-Tier2-与-Tier1-逐条判定.md) "键盘高效导航 ... 快捷键"; 调查 [05-待办与建议](../../survey/2026-11-29-adaptive-layout-cn/minimax-code-minimax-m3.1-flash-high/05-待办与建议.md) "常用操作的键盘快捷键 (上下移动, 刷新, 打开设置)"; 调查 [06-Tier2-逐条对照](../../survey/2026-11-29-adaptive-layout-cn/minimax-code-minimax-m3.1-flash-high/06-Tier2-逐条对照.md) "Keyboard_Shortcuts" 的复制项.  
验收: 外接键盘可触发每一项, 含复制当前焦点卡片并得到它的 Title 与 Content; 与系统快捷键不冲突; 具体键位按 `2-design.md` 落地.

**R-12 右键上下文菜单与条目复制**  
每张检测卡片的 Title 与 Content 可以复制; 复制通过上下文菜单提供. 鼠标右键或触控板次键的菜单形态照常;  
触屏上长按 Card 打开同一个菜单, 菜单呈现用锚定卡片的 `DropdownMenu`, 结论写在 `2-design.md` 的 D11.  
来源: 负责人决定 "NG1 可以做", "复制的内容可以每个 Card 显示的 Title 和 Content", "怎么触发复制, 以什么形式展现还需要商讨";  
调查 06-Tier2-逐条对照 "Context_Menus"; 调查 [05-Tier2-与-Tier1-逐条判定](../../survey/2026-11-29-adaptive-layout-cn/workbuddy-deepseek-v4.1-flash-high/05-Tier2-与-Tier1-逐条判定.md) "右键 (辅助鼠标按钮) 出上下文菜单".  
验收: 每个检测卡片可触发复制, 剪贴板得到该卡片的 Title 与 Content; 鼠标右键或触控板次键能打开菜单, 菜单不全屏且贴近选中项;  
触屏长按卡片也能打开同一个菜单并复制 Title 与 Content.  
注: 只做复制, 不要求分享与导出; 全局需求 NG1 已改成允许复制单张检测卡片的标题与内容.

**R-13 内容缩放**  
支持 Ctrl 加滚轮或触控板捏合缩放界面内容, 缩放可恢复默认.  
来源: 负责人本轮决定; 调查 06-Tier2-逐条对照 "Content_Zoom"; 调查 [05-Tier2-与-Tier1-逐条判定](../../survey/2026-11-29-adaptive-layout-cn/workbuddy-deepseek-v4.1-flash-high/05-Tier2-与-Tier1-逐条判定.md) "滚轮与触控板双指张合缩放内容".  
验收: 外接鼠标或触控板能放大与缩小文字; 缩放后标题与内容仍不截断 (FR-14 AC2); 可恢复到默认字号.

## 挂起

- 挂起: Tier 2 的双窗格与后缘面板. NG3 先不做, 条目详情做成什么展现形式与里面放什么内容负责人还没想好; 依赖的 BL-1 仍在 Backlog, 本期留缺口.

## 与 material-3-expressive 的关系

那边已完成并归档, 不再是前置阻塞.

- 归档状态: spec 在 `docs/spec/archived/2026-11-30-22-37-17-+0800-material-3-expressive-cn/`,  
  22 个 task 全部勾选, 归档提交 `cd09ff52`; 调查在 `docs/survey/archived/2026-11-29-material-3-expressive-cn/`.
- 边界已划开: 那边把 "自适应布局, 含两条栏随滚动收起" 写进范围外  
  (归档的 `1-requirements.md:104`), 两边没有重复条目.
- 落地后的代码基线: 主题入口已是 `MaterialExpressiveTheme`, `AppTypography` 保留 (`titleLarge` 20sp 加粗);  
  顶栏保留 `surfaceContainer`; tab 转场保持 `None`; 外壳仍是单个 `Scaffold` (`ui/AppRoot.kt:150-180`).  
  这边换底栏那一段, 颜色, 字阶, 形状仍取 `MaterialTheme`.
- 对这边有用的归档结论: 那边实机验收留下了几笔取值决定 (D3 排版保留, D4 顶栏色保留, D6 转场回退,  
  D8 页面 `surfaceContainer` 配卡片 `surfaceBright`, D11 设置页行迁 `ListItem`). `2-design.md` 里查样式取值以这些为准.  
  那边的调查本身没有新增自适应布局的专门结论 (grep `adaptive` / `自适应` 只命中范围边界那一行).

## 范围外 (这次不做)

- Tier 1 全部: 负责人决定去掉. 滚动条按输入方式显示, 全屏入口, 折叠姿态感知, 界面形态可配置, 多实例,  
  打印与文件管理, 多显示器都不在本期.
- Tier 2 的双窗格与后缘面板: 依赖条目详情 BL-1; NG3 先不做, 本期挂起.
- Tier 2 与 Tier 1 里明确不适用的判据: 媒体播放控制, 文本发送, 自绘交互图形焦点, 相机与音频设备,  
  触控笔高级, 画中画与附件, 拖放, 跨设备接续, 应用到网站. 依据见调查 06-Tier2-逐条对照, 07-Tier1-逐条对照,  
  05-Tier2-与-Tier1-逐条判定.
- Wear OS, 车载, TV, XR: 不在这套分级里.

## 技术补充项 (不许替代主标准)

- [11-构建与验证](../../agents-cn/11-构建与验证.md) 的四条命令全绿: `assembleFossDebug`, `testFossDebugUnitTest`,  
  `:base:testDebugUnitTest`, `lintFossDebug`.
- 新增依赖先过 [09-构建约定](../../agents-cn/09-构建约定.md) 的版本分级政策, 结论写进 `2-design.md`.  
  本机 `compose-bom` 的版本看 `gradle/toml/android.toml:22`, 缓存里两份 pom 逐条比过:  
  `material3` 与 `material3.adaptive` 都没变, 变的是 compose 核心组.  
  BOM 里有 `material3-window-size-class` 与 `material3-adaptive-navigation-suite`, 没有 `androidx.window`.
- 现有 `@Preview` (浅色加深色) 不报错, 各档位预览同页可看.
- 现有单测不改期望值也全绿.

## 待负责人定

1. 外壳路线已选定官方 `NavigationSuiteScaffold`, 导航形态跟随官方库默认行为; 当前无其他外壳路线待定项.