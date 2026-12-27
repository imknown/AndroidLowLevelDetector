# 任务清单: adaptive-layout

> 所有 task 预计总耗时: 860 分钟.  
> 实际总耗时: 已记录部分合计 1269 分钟, 另有 2 个已勾 task 未记录.  
> 剩余 task 预计还需: 545 分钟.  
> **状态**: living. 只有任务清单与验收节, 没有记录节; 勾选即状态, 每笔改了什么看 git 提交.  
> 每个 task 一笔检查点提交, 落在本地临时分支 `wip/2026-12-14-20-29-03-+0800-adaptive-layout-cn` 上,  
> 不 push; 顺序执行, 拆法照 [12-Git](../../agents-cn/12-Git.md) 的单元算法, 总 review 结束后重排成最终提交.  
> 设计见 [2-design.md](2-design.md), 验收标准见 [1-requirements.md](1-requirements.md);  
> 流程见 [18-review循环与执行](../../agents-cn/18-review循环与执行.md).  
> 下文的 `三档检查` 指 analyze-file, Kotlin LSP, Gradle 三档验证, 顺序与义务见 [03-工作原则](../../agents-cn/03-工作原则.md):147-150;  
> 下文按 `07-代码规则` 报告负责人, 指 [07-代码规则](../../agents-cn/07-代码规则.md):32-34 的实验 API 要求.

## 任务清单

- [x] **task 1 宽度档地基** (高风险).  
  凭什么是独立 task: 宽度档与派生布局值是共用骨架, 两套外壳原型与后续布局 task 都依赖它;  
  不碰界面也能用普通 JUnit 4 单测验证断点与表值, 不用 Robolectric.  
  目标: 引入 BOM 管理的 `material3-window-size-class` 条目, 新建 `AppWidthClass` 枚举与窗口宽度读取入口;  
  按 600dp, 840dp, 1200dp 给出 Compact, Medium, Expanded 三档与 D2 表的列数, 列表内容最大宽度, 设置页宽度上限.  
  动哪些文件: `gradle/toml/android.toml` (加 `material3-window-size-class` 库条目, 版本由 `compose-bom` 管),  
  `app/build.gradle.kts` (AndroidX 区用对应访问器引用), 新建 `ui/base/adaptive/AppWidthClass.kt`,  
  新建 `app/src/test/java/net/imknown/android/forefrontinfo/ui/base/adaptive/AppWidthClassTest.kt`.  
  怎么验证: 先按 [17-LSP 规划与编辑通道](../../agents-cn/17-LSP-规划与编辑通道.md) 用 `kotlin-lsp-plan.js` 的 `completion`  
  核对宽度入口 API 是否存在与是否带实验注解 (带了按 `07-代码规则` 先报告负责人);  
  核对传递依赖 `androidx.window` 的版本与稳定档, 按 [09-构建约定](../../agents-cn/09-构建约定.md):21-22 处理;  
  三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿;  
  单测覆盖 599/600, 839/840, 1199/1200 边界与 D2 表每一行; 全仓 grep `WindowSizeClass` 只出现在 `AppWidthClass.kt`.  
  预估时间: 25 分钟.  
  实际完成时长: 未记录  
  对应 design: D2; 落实 R-2, R-9.
- [x] **task 2 甲外壳对比原型** (高风险, 对比原型).  
  凭什么是独立 task: 只做甲的自建外壳形态与对比材料, 不混入网格, 栏滚动, 焦点等; 单独装包截图, 可与乙原型立刻比较.  
  目标: 按 D1 甲, 在 `AppRootShell()` 用 `AppWidthClass` 做紧凑底栏与中等/展开边栏  
  (Row 包 `NavigationRail` 与带 `TopAppBar` 的 `Scaffold`), 复用现有四页与每条 tab 返回栈.  
  动哪些文件: `ui/AppRoot.kt` (外壳分支与预览宽度档参数);  
  临时产物放 `.agents/temp/<yyyy-MM-dd-HH-mm-ss-Z>-adaptive-layout-shell-compare-cn/route-a/`, route-a 对应甲, route-b 对应乙.  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿;  
  安装包复制进临时目录; 在模拟器或真机截紧凑约 360dp, 中等 802dp, 展开 1024dp 或 1280dp 三档浅色与深色截图;  
  按 D1 对比清单走 600dp/840dp 边界切换, 顶栏高度与底色, 内容区避让, 窄拖宽与分屏, 从右到左, 矮窗口下边栏条目是否溢出;  
  记录四个 tab 的图标, 文字与选中态; 现象记在临时目录的 `notes.md`.  
  预估时间: 60 分钟.  
  实际完成时长: 未记录  
  对应 design: D1 甲, D2, 待学习清单第 2 条; 落实 R-1, R-2.
- [x] **task 3 乙外壳对比原型** (高风险, 对比原型).  
  凭什么是独立 task: 只换官方 `NavigationSuiteScaffold` 外壳并出一套对比材料; 甲原型的检查点与临时产物留在原地供比较.  
  目标: 按 D1 乙加 BOM 管理的 `material3-adaptive-navigation-suite` 条目, 把 `AppRootShell()` 换成 `NavigationSuiteScaffold`;  
  顶栏挪进内容区, 记录库默认布局类型在三档宽度的实际形态.  
  动哪些文件: `gradle/toml/android.toml`, `app/build.gradle.kts`, `ui/AppRoot.kt`;  
  临时产物放 `.agents/temp/<yyyy-MM-dd-HH-mm-ss-Z>-adaptive-layout-shell-compare-cn/route-b/`, 对应乙.  
  怎么验证: `completion` 核对 API 存在性与实验注解; 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿;  
  安装包与三档浅色与深色截图进临时目录; 在临时目录的 `notes.md` 记默认形态是否为边栏, 顶栏高度与底色, insets,  
  `MaterialExpressiveTheme` 下的顶栏颜色与焦点态, 600/840 切换与从右到左; 对照现象与 route-a 同页可看.  
  预估时间: 45 分钟.  
  实际完成时长: 70 分钟  
  对应 design: D1 乙, D2, 待学习清单第 2 条与第 13 条; 落实 R-1, R-2.
- [x] **task 4 负责人对比选型** (决定点, 无代码改动).  
  凭什么是独立 task: 只收负责人对外壳路线的选择, 不改代码; 选择结果是 task 5 清理与后续全部 task 的前提.  
  目标: 负责人看过 route-a 与 route-b 的安装包和三档宽度截图后选定甲 自建外壳 或乙 `NavigationSuiteScaffold`.  
  动哪些文件: 无代码改动; 本 task 的勾选; 选型结论与观察现象由 task 5 写进 `2-design.md`.  
  怎么验证: 负责人装上两份 Foss debug 安装包各看一遍, 对照三档宽度浅色与深色截图的顶栏, 内容区避让与换形态效果;  
  把选哪条与看到的现象告诉主 agent; 两条都不满意时停下来回 D1, 不开始 task 5.  
  预估时间: 5 分钟 (另需负责人操作: 看两份安装包与截图并选型).  
  实际完成时长: 12 分钟  
  对应 design: D1, `2-design.md` 的 `待负责人定` 一节; 落实 R-1.
- [x] **task 5 清理未选路线与回写设计** (中风险, 清理).  
  凭什么是独立 task: 只保留选中路线并删掉另一条; 清理后树能独立编译, 后续 task 都在这个单一路线上走.  
  目标: 按 task 4 的选择保留选中外壳与它的依赖, 把选型结果与观察现象写回 `2-design.md` 的 D1 与 `待负责人定` 一节;  
  选乙时按 D6a 与 D6b 补上在 `NavigationSuiteScaffold` 上的做法.  
  动哪些文件: `ui/AppRoot.kt`, `gradle/toml/android.toml`, `app/build.gradle.kts`,  
  `2-design.md` (D1, `待负责人定` 一节, 选乙时含 D6a 与 D6b).  
  选甲时: 从 task 2 的检查点提交取回甲的外壳实现到 `ui/AppRoot.kt`, 删掉 `material3-adaptive-navigation-suite` 条目与依赖,  
  保留宽度档地基与 `material3-window-size-class`; 选乙时: 当前树已是乙的外壳实现, 核对甲独有外壳代码与依赖没有残留,  
  宽度档地基与 `material3-window-size-class` 保留给 D2 与 D4 用.  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿;  
  全仓 grep 未选路线独有符号与依赖条目零命中; 清理后仍能切三档宽度并保住四页;  
  两种形态下四个 tab 顺序都是 Home, Others, Prop, Settings, 选中态与实际界面一致, 图标与文字齐全, 读屏读得出 tab 名;  
  `2-design.md` 的改动按 [18-review循环与执行](../../agents-cn/18-review循环与执行.md):35-37 走设计确认.  
  预估时间: 50 分钟 (另需负责人操作: 确认回写的 2-design.md).  
  实际完成时长: 1068 分钟  
  对应 design: D1, D3; 选乙时回写 D6a 与 D6b; 落实 R-1, R-2.
- [x] **task 6 换档状态保留与三档预览** (高风险).  
  凭什么是独立 task: 只补换档状态保留与预览, 不混入布局与栏滚动; 能在检测运行时单独验旋转与拖拽跨档.  
  目标: 按 D3 让外壳换档时页面状态保留 (已选乙, 核对固定内容插槽不重建, 外壳不用 AppWidthClass 参数),  
  保住当前 tab, 列表滚动与检测状态; 四个预览文件补紧凑, 中等, 展开三档浅色与深色预览.  
  动哪些文件: `ui/AppRoot.kt` (固定内容插槽核对与三档预览, 不改外壳结构), `ui/base/list/MyModelListScreen.kt`,  
  `ui/base/list/MyModelCard.kt`, `ui/settings/SettingsScreen.kt` (三档宽度, 浅色与深色成对的预览).  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿; 预览编译过且同页可看三档;  
  真机或模拟器上先跑 Home 检测再反复旋转与拖拽跨 600/840/1200 边界 (连续自由窗口拖拽缩放归 task 18 矩阵), 回来仍是同一 tab, 列表位置还在, 检测不重跑不卡加载;  
  边栏与底栏两种形态各切一轮四个 tab, 显示缓存, 每个 tab 返回行为与今天一致; 记录设备与步骤.  
  预估时间: 45 分钟.  
  实际完成时长: 34 分钟  
  对应 design: D3, D2; 落实 R-2, R-3, R-5.
- [x] **task 7 BarVisibilityState 纯逻辑与单测** (中风险).  
  凭什么是独立 task: 纯新增的辅助逻辑, 底栏滚隐方向防抖与复位信号判断可脱离 Compose 用普通 JUnit 4 验;  
  排在栏滚动功能 task 前, 单独成笔.  
  目标: 新建 `ui/base/adaptive/BarVisibilityState.kt`, 按 D6a 实现方向累积防抖与底栏触发纯逻辑: 负偏移上滑发出底栏收起信号,  
  正偏移下滑发出底栏显示信号, 方向翻转清零重算, 切 tab 发出复位信号, 边栏形态不发底栏隐藏信号; 不管顶栏偏移 (顶栏归官方 TopAppBarScrollBehavior).  
  动哪些文件: 新建 `ui/base/adaptive/BarVisibilityState.kt`,  
  新建 `app/src/test/java/net/imknown/android/forefrontinfo/ui/base/adaptive/BarVisibilityStateTest.kt`.  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿;  
  普通 JUnit 4 单测覆盖正负方向样例 (上滑收起/下滑显示), 同向累计防抖, 方向翻转清零, 边栏形态不隐藏与切 tab 复位信号;  
  全仓 grep 该类只在 `BarVisibilityState.kt` 与测试里有定义与引用.  
  预估时间: 25 分钟.  
  实际完成时长: 15 分钟  
  对应 design: D6a; 支撑 R-4, 落实 R-7.
- [x] **task 8 栏滚动联动与内边距契约** (高风险).  
  凭什么是独立 task: 只做两条栏的滚动收起, 顶底栏内容避让与滚动条接线, 不碰列表网格与卡片; 四页共用同一状态可独立验证.  
  目标: 按 D6a 与 D6b 接官方滚隐 (只复用 task 7 的方向信号逻辑): 顶栏用官方 TopAppBarScrollBehavior (enterAlways), 底栏用库 state 默认,  
  反向回来, 中断后的衔接采用官方组件默认行为; 切换 tab 顶栏底栏都恢复显示; 边栏形态顶栏滚隐而边栏固定 (不调 state.hide);  
  普通下拉刷新与滚动条手势不受影响.  
  共用的内边距契约: 外壳把 `PaddingValues` 传给页面作滚动容器的 `contentPadding`, 底栏收起时底部只留系统导航栏 inset,  
  下拉刷新指示器按顶部内边距下移; 内层 `Scaffold` 与外层脚手架之间 inset 不重复补, 从右到左语言下边栏在起始侧;  
  D7 的 `LocalScrollBarMode` 与 None/Normal 语义原样保留.  
  动哪些文件: `ui/AppRoot.kt`, `ui/base/list/MyModelListScreen.kt`,  
  `ui/settings/SettingsScreen.kt` (内容内边距, 指示器位置, 预览补栏收起态).  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿; 预览编译;  
  四页滚动看收起与回来及中断官方默认衔接; 顶栏收起过程顶部 contentPadding 固定不跳且收起后内容进 SystemBar; 切 tab 顶栏底栏都显示;  
  底栏与边栏两种形态各看一次, 手势与三键导航各核对最后一行完整无多余空白, 并记录 (a)(b)(c) 三态 innerPadding.bottom 实测值;  
  边栏形态下内容区左右没有双份 inset 空白, 从右到左语言下边栏在起始侧;  
  下拉刷新可用, 滚动条设置 None 与 Normal 切换即时生效; 新用到的 API 核对实验注解, 带了按 `07-代码规则` 先报告负责人;  
  记录设备与现象.  
  预估时间: 60 分钟.  
  实际完成时长: 70 分钟  
  对应 design: D6a, D6b, D7; 落实 R-4, R-7.
- [ ] **task 9 大屏列表网格与卡片宽度** (高风险).  
  凭什么是独立 task: 三张列表页共用一套列表实现, 只改这一处并单独验列数, 顺序与宽度上限; 不与设置页和卡片交互混在一起.  
  目标: 按 D4 把 `MyModelListScreen` 的 `LazyColumn` 换成 `LazyVerticalGrid`, 列数按 `AppWidthClass` 取 1, 1, 2, 3;  
  中等单列上限 640dp, 展开内容区总宽上限 1280dp 并居中; 间距 12dp;  
  保持 `key`, `contentType`, `animateItem()` 与检测清单顺序, tab 选中态不变; 滚动条移到网格状态; 标题与内容仍不设 `maxLines`.  
  换列数后若卡片焦点丢失, 在列表页用 `FocusRequester` 尝试回到同一个 key 的卡片, 回不去就记录现象.  
  动哪些文件: `ui/base/list/MyModelListScreen.kt`, 预览.  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿; `LazyColumn` 在该文件零命中;  
  核对网格状态滚动条扩展与 `animateItem()` 存在性; 新用到的 API 核对实验注解, 带了按 `07-代码规则` 先报告负责人; 预览三档;  
  模拟器在 802dp, 1024dp, 1280dp 看 1 列, 2 列, 3 列, 顺序, 卡片宽度, 滚到底部与滚动条;  
  网格化后复核栏收起与底部留白; 实机截图不入库, 设备与看过什么记验收节.  
  预估时间: 50 分钟.  
  对应 design: D4; 落实 R-9, R-3, R-4, R-5.
- [ ] **task 10 设置页与对话框宽度上限** (低风险).  
  凭什么是独立 task: 只给设置页与两个对话框加宽度上限, 不碰行结构与行为, 单独可验.  
  目标: 按 D5 给设置页 `LazyColumn` 外层加居中 840dp 宽度上限, 分组跟随外层;  
  两个 `AlertDialog` 加最大 560dp 上限, modifier 无效时按 D5 退路用 `DialogProperties(usePlatformDefaultWidth = false)` 加 `widthIn`.  
  动哪些文件: `ui/settings/SettingsScreen.kt`, 预览.  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿; 预览编译;  
  模拟器展开宽度看设置行不铺满整宽, 主题与滚动条两个选择对话框都不整宽; 实机截图不入库, 设备与看过什么记验收节.  
  预估时间: 30 分钟.  
  对应 design: D5; 落实 R-9.
- [ ] **task 11 悬停态与焦点指示** (高风险).  
  凭什么是独立 task: 交互装饰是一套共用样式, 先落地在卡片与设置行上, 键盘遍历和菜单再复用; 不碰导航与外层布局.  
  目标: 按 D8 新增共用交互装饰: 悬停叠 `onSurface` 8% 状态层, 焦点按组件形状画 2dp `primary` 描边;  
  套到卡片, 设置选择行, 链接行, 开关行; 导航底栏与边栏项先核对库默认状态层, 已有则不重复叠; 触摸目标 48dp 不变.  
  动哪些文件: 新建 `ui/base/adaptive/InteractionStates.kt`, `ui/base/list/MyModelCard.kt`, `ui/settings/SettingsScreen.kt`, 预览.  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿; 预览;  
  新用到的 API 核对实验注解, 带了按 `07-代码规则` 先报告负责人;  
  外接鼠标悬停卡片与设置行可见反馈, 外接键盘 Tab 焦点始终可见, 浅色与深色各看一次, 不与库状态层叠成双层; 记录.  
  预估时间: 45 分钟.  
  对应 design: D8; 落实 R-10.
- [ ] **task 12 键盘遍历与 Esc 关对话框** (高风险).  
  凭什么是独立 task: 管焦点遍历与对话框关闭, 与快捷键键位分开验; 失败时可按设计退路单独回退.  
  目标: 按 D9 让 Tab 与 Shift+Tab, 方向键默认遍历走完四个 tab 与设置页每行; 卡片焦点上下键移到相邻卡片并滚到可见;  
  交互元素 (含导航项) 都可聚焦; 两个 `SettingsChoiceDialog` 加 Esc 关闭并消费, 对话框打开时焦点留在对话框内且 Esc 不触发其他快捷键.  
  动哪些文件: `ui/settings/SettingsScreen.kt`, `ui/base/list/MyModelListScreen.kt`, `ui/base/list/MyModelCard.kt`,  
  `ui/AppRoot.kt` (导航项可聚焦核对), 预览.  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿;  
  新用到的 API 核对实验注解, 带了按 `07-代码规则` 先报告负责人;  
  外接键盘模拟器 Tab/Shift+Tab/方向键走四个 tab, 列表卡片与设置页每一行;  
  打开主题与滚动条两个选择对话框按 Esc 各关一次, 对话框内方向键在单选项间移动;  
  焦点放在卡片上, 拖动窗口跨 840dp 与 1200dp 断点, 焦点回到同一个 key 的卡片, 回不去就记录现象.  
  预估时间: 50 分钟.  
  对应 design: D9; 落实 R-10, R-11.
- [ ] **task 13 ModelClipboard 复制文本辅助与单测** (中风险).  
  凭什么是独立 task: 纯新增的辅助逻辑, 复制文本格式可用普通 JUnit 4 验; 排在菜单复制 task 前, 单独成笔.  
  目标: 新建 `ui/base/list/ModelClipboard.kt`, 按 D12 实现卡片复制文本的格式化: Title 加 Content 用单个换行连接,  
  内容为空只留标题, 多行内容原样保留; 只放纯格式逻辑, 不写剪贴板与 Compose.  
  动哪些文件: 新建 `ui/base/list/ModelClipboard.kt`,  
  新建 `app/src/test/java/net/imknown/android/forefrontinfo/ui/base/list/ModelClipboardTest.kt`.  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿;  
  普通 JUnit 4 单测覆盖正常标题加内容, 多行内容, 内容为空; 全仓 grep 该辅助只在 `ModelClipboard.kt` 与测试里有定义与引用.  
  预估时间: 20 分钟.  
  对应 design: D12; 落实 R-12, R-11.
- [ ] **task 14 右键与长按菜单及复制** (高风险).  
  凭什么是独立 task: 菜单与剪贴板是一条完整链路, 单独落地能验交互, 文本格式和读屏; 不混入全局快捷键键位.  
  目标: 按 D11 与 D12, 卡片长按约 500ms 与鼠标右键或触控板次键打开锚定卡片的 `DropdownMenu`, 偏移按指针位置换算;  
  菜单只有复制一项且宽度收缩贴近卡片; 复用 task 13 的 `ModelClipboard` 格式化文本, 用平台 `ClipboardManager` 写纯文本;  
  焦点卡片上 `Ctrl+C` 走同一复制规则; 菜单 Esc, 点外部与切 tab 都关闭; 不做分享与导出.  
  动哪些文件: `ui/base/list/MyModelCard.kt`, `ui/base/list/MyModelListScreen.kt` (焦点卡片与 `Ctrl+C` 接线),  
  新建 `ui/base/list/res/values/strings.xml` 与 `values-fr-rFR`, `values-zh-rCN`, `values-zh-rTW` 四份复制文案, 预览.  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿;  
  新用到的 API 核对实验注解, 带了按 `07-代码规则` 先报告负责人; 复制文案 key 在四份资源各核一次;  
  模拟器用鼠标右键, 触控板次键, 触屏长按各触发一次, 菜单不全宽且贴近卡片; 核对 TalkBack 对长按的播报;  
  剪贴板内容与卡片 Title + Content 一致; Android 13 及以上看系统剪贴板预览; 焦点卡片 `Ctrl+C` 结果一致; 记录.  
  预估时间: 60 分钟.  
  对应 design: D11, D12; 落实 R-12, R-11.
- [ ] **task 15 快捷键与分发** (高风险).  
  凭什么是独立 task: 只做全局与页面按键路由, 复制键与方向键已由 task 12 与 task 14 落地; 键位冲突要单独实测.  
  目标: 按 D10 根级处理 `Ctrl+Tab`, `Ctrl+Shift+Tab`, `Ctrl+,`; 当前列表页处理 `Ctrl+R` 刷新;  
  只消费已处理的键, 未处理的继续默认焦点遍历; 对话框打开时除 Esc 外快捷键不触发; 焦点不在卡片上时 `Ctrl+C` 不动作;  
  快捷键不与系统快捷键冲突, 冲突时按 D10 退路替换并记录.  
  动哪些文件: `ui/AppRoot.kt`, `ui/base/list/MyModelListScreen.kt`; 临时目录 `.agents/temp/<yyyy-MM-dd-HH-mm-ss-Z>-adaptive-layout-shortcuts-cn/` 只放原始记录.  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿;  
  外接键盘模拟器逐项触发切换 tab, 刷新, 打开设置, 列表移动, 复制与 Esc; 与系统快捷键不冲突;  
  最终键位与冲突替换写进验收节 R-11 行的证据列.  
  预估时间: 45 分钟.  
  对应 design: D10, D9; 落实 R-11, R-10.
- [ ] **task 16 ContentZoom 缩放逻辑与单测** (中风险).  
  凭什么是独立 task: 纯新增的辅助逻辑, 倍率范围夹取, 每档步进与复位能用普通 JUnit 4 验; 排在缩放功能 task 前单独成笔.  
  目标: 新建 `ui/base/adaptive/ContentZoom.kt`, 按 D13 实现缩放倍率逻辑: 默认 1.0, 范围 0.8 到 2.0, 每档 0.1,  
  上下档夹在边界, 复位到 1.0; 不接 `LocalDensity` 与指针事件.  
  动哪些文件: 新建 `ui/base/adaptive/ContentZoom.kt`,  
  新建 `app/src/test/java/net/imknown/android/forefrontinfo/ui/base/adaptive/ContentZoomTest.kt`.  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿;  
  普通 JUnit 4 单测覆盖 0.8 与 2.0 边界, 每档 0.1 步进与复位; 全仓 grep 该辅助只在 `ContentZoom.kt` 与测试里有定义与引用.  
  预估时间: 20 分钟.  
  对应 design: D13; 落实 R-13.
- [ ] **task 17 内容缩放** (高风险).  
  凭什么是独立 task: 根级字体缩放是一处包装, 和布局与栏滚动分开验; 缩放后不截断能单独在最大档核对.  
  目标: 复用 task 16 的 `ContentZoom`, 在根组合用 `rememberSaveable` 记缩放倍率;  
  用 `LocalDensity` 覆盖 `fontScale = 系统 fontScale * 倍率`; `Ctrl` 加滚轮在最初阶段拦截消费, 普通滚轮照常滚动;  
  触控板捏合按缩放手势或带 `Ctrl` 的滚动处理, 只对非触摸来源响应; `Ctrl+0` 复位 1.0; 切换 tab 不重置倍率;  
  不写设置存储; 最大缩放与系统大字号下卡片标题与内容不截断, 对话框与设置页能撑开或滚动.  
  动哪些文件: `ui/AppRoot.kt` (根包装, 指针与 `Ctrl+0` 入口), 预览.  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿; 用 `completion` 核对滚轮与捏合相关 API;  
  新用到的 API 核对实验注解, 带了按 `07-代码规则` 先报告负责人;  
  先在模拟器上量准每格滚轮量再写常量; 外接鼠标 `Ctrl` 加滚轮放大缩小, 触控板捏合, `Ctrl+0` 恢复默认, 切换 tab 与旋转后倍率保留;  
  最大缩放加最高系统字号看 FR-14 AC2 不截断, 设置行与两个对话框高度; 预览带缩放前后状态; 记录.  
  预估时间: 55 分钟.  
  对应 design: D13, D4, D5; 落实 R-13, R-3.
- [ ] **task 18 Tier 3 设备矩阵与形态实测** (决定点, 中风险, 实测).  
  凭什么是独立 task: 只做设备与窗口形态实测并记录, 不改代码; 失败项交负责人定修掉或写 issue.  
  目标: 按 `2-design.md` 的 `Tier 3 验收与截图` 一节官方矩阵, 在九类设备或窗口逐格跑 R-6:  
  四个必须项 (铺满且不进信箱模式, 配置变化保状态, 多窗口与多项恢复, 外接键盘鼠标触控板触控笔),  
  四个不允许项 (锁方向, 固定宽高比, 限制可缩放, 限制相机预览),  
  五个细则区 (配置和连续性, 多窗口与多项恢复, 相机预览与媒体投屏, 键盘与鼠标, 触控笔) 逐条判定;  
  不适用条目 (相机预览, 媒体投屏, 触控笔文本输入, 多窗口下的相机与麦克风这类独占资源) 记不适用与理由;  
  同时逐条核对 R-9 至 R-13 的 Tier 2 判据;  
  先核对官方矩阵的模拟器配置名与桌面窗口预览是否要 Canary; 记录每种设备或窗口的宽度档, 形态与结果.  
  动哪些文件: 无代码改动; 本文件验收节记录; 失败项需要修时回对应 task 或写 issue 并点名本 spec.  
  怎么验证: 按官方矩阵跑竖屏, 横屏, 分屏, 窗口缩放, 折叠展开, 外接键盘, 鼠标与触控板, 信箱模式, 内容溢出与状态丢失;  
  组合配置变更, 多项恢复, 键盘插拔, 触控笔逐条过; 碰到跑不了的矩阵格子 (如桌面窗口预览要 Canary 或装系统镜像),  
  停下来问负责人, 不擅自装软件或跳过; 失败项由负责人定修掉还是写 issue, 改清单要负责人同意; 结论逐条写进验收节.  
  预估时间: 120 分钟 (另需负责人操作: 裁决失败项与跑不了的矩阵格).  
  对应 design: `Tier 3 验收与截图`, `兼容性, 测试与风险`;  
  落实 R-6, R-9, R-10, R-11, R-12, R-13, R-7.
- [ ] **task 19 R-8 折叠屏截图与 Play 申报** (低风险, 验收).  
  凭什么是独立 task: 只做截图与上架材料记录, 不改代码; 负责人上传后才算完成.  
  目标: 按 `2-design.md` 的 `Tier 3 验收与截图` 一节核对结论, 在模拟器上准备三张折叠屏截图:  
  1:1 内屏一张, 4:3 内屏一张, 10:16 竖屏外屏一张; 只用 `firebase` 变体走 Google Play, `foss` 不做这一步;  
  负责人上传 Play Console 的 拓展 > 商店发布 > 商品详情 并提交.  
  动哪些文件: 无代码改动; 截图与说明放 `.agents/temp/<yyyy-MM-dd-HH-mm-ss-Z>-adaptive-layout-r8-cn/`; 验收节记结果.  
  怎么验证: 三张截图宽高比与内容符合 `2-design.md` 的 `Tier 3 验收与截图` 一节规格;  
  负责人确认上传并记下申报结果; `foss` 未做这一步.  
  预估时间: 30 分钟 (另需负责人操作: 上传 Play Console 并确认结果).  
  对应 design: `Tier 3 验收与截图`; 落实 R-8, R-6.
- [ ] **task 20 全量验证与构建检查** (中风险, 汇总构建与检查).  
  凭什么是独立 task: 前面各步只看自己那一块, 这一步看合起来能不能编过与检查过; 不改功能, 不写 `R-` 判定.  
  目标: 四条 CI 命令全绿, 现有单测不改期望值全绿, 现有与新增预览都不报错;  
  本 task 只跑构建与检查, 验收节的 `R-` 表判定列留总 review 循环停了之后按 18 填.  
  动哪些文件: 无代码改动; 本 task 的勾选; 验收节的判定列留总 review 之后写.  
  怎么验证: `assembleFossDebug`, `testFossDebugUnitTest`, `:base:testDebugUnitTest`, `lintFossDebug` 四条全绿;  
  预览编译无报错.  
  预估时间: 20 分钟.  
  对应 design: `兼容性, 测试与风险`; 落实技术补充项 (四条 CI 命令, 现有单测不改期望值全绿, 预览不报错).

## 验收

验收节的判定列留到总 review 循环停了之后写, 证据列随各 task 落笔; 判定格式照 [18-review循环与执行](../../agents-cn/18-review循环与执行.md) 的 `测试与验收` 一节.  
实机截图不入库, 验收节记设备与看过什么.

| `R-` | 判定 | 证据 |
|---|---|---|
| R-1 大屏换成导航边栏 | 待验收 | |
| R-2 按窗口宽度取档, 不按设备型号 | 待验收 | task 6 实测 (22021211RC, Android 14 SDK 34, 真机 wm size/density 模拟窗口宽度; 连续自由窗口拖拽缩放与分屏归 task 18 设备矩阵): 宽度 540/599/600/839/840/1199/1200dp (density 320) 与横屏旋转全程进程号不变, 599dp 为底栏, 600/839/840/1199/1200dp 与横屏为左侧边栏, 每行均核对顺序为 Home, Others, Prop, Settings, 选中 tab 均为 0, 崩溃 0. |
| R-3 换档时不丢状态 | 待验收 | task 6 实测 (同机 22021211RC, Android 14, 真机窗口覆盖, 设备时钟对齐, 单轮检测按 libsu SHELLOUT 批次与根挂载行计数; 下拉刷新在飞旋转与宽度分两路各跑一次): 旋转一路不加 sleep 发令在 +44.3ms, 横屏配置生效在 +218.6ms (mDisplayRotation 为 ROTATION_90, 1064x484dp, 早于 shell 段起点 +376.3ms), 全程仅 1 次检测 (180 行 1 批次), 结束后回 ROTATION_0 底栏, 可见卡片 6 张且选中 Home; 竖屏纯宽度一路全程保持 ROTATION_0 不改方向, 从 540dp 起 5 次宽度发令 (目标 600/840/1200/599/840dp) 在 +95.5 至 +438.8ms (发令时刻前 4 次早于 shell 起点 +459.3ms), 同样仅 1 次检测进程号不变, 结束卡片 6 张选中 Home, 两路崩溃均 0. 加载完成后跨 9 次宽度与横竖屏变化进程号不变且 SHELLOUT 为 0, 非零滚动位置首节点 top 前后均为 160px 保持. |
| R-4 留白在两种栏形态与栏收起状态下都对 | 待验收 | task 8 实测 (22021211RC, Android 14 SDK 34, density 308 约 561dp 宽; 内层 Scaffold 的 innerPadding 与库 state 靠一行临时日志读出, 该日志行提交前已删; 原始记录在本 task 的 `.agents/temp` 目录): 外壳把内层 Scaffold 的 `innerPadding` 经 `LocalShellContentPadding` 交给页面并进滚动容器的 `contentPadding`, 列表节点贴满内容槽 (底栏显示时 y 从 0 到 2246px 即底栏上沿, 收起后从 0 到 2400px 全窗口), 不再套 `Modifier.padding`. 顶部取固定值: 顶栏展开时记录 105.45dp (状态栏 inset 41.56dp 加顶栏 64dp), 收起过程中首卡顶边一直是 226px (105.45dp 加 12dp) 不跳, 收起后内容滚进状态栏区域. 底部三态 `innerPadding.bottom`: (a) 底栏显示或过渡中为 0; (b) 底栏完全收起为 16.1dp (手势导航) 或 47.27dp (三键导航), 在隐藏动画结束后才从 0 切换; (c) 边栏形态为 16.1dp. 末行: 手势导航滚到底末卡底边 2346px, 距窗口底 54px 等于 16.1dp 加 12dp 设计边距; 三键导航末卡底边 2286px, 距窗口底 114px 等于 47.27dp 加 12dp; 边栏形态末卡底边 2346px; 三者都没有多余空白. 边栏形态 (wm size 1600x2400 约 831dp 宽) `innerPadding` 的 start 为 0, 列表左沿正好在边栏右沿 (185px), 卡片左沿再缩 12dp (208px), 没有双份 inset; 横屏时边栏自身避开左侧 80px 挖孔区. 下拉刷新指示器下移到顶栏下方, 不钻进顶栏或状态栏; 滚动条 None 与 Normal 经设置页切换即时生效 (Normal 时右缘有滚动条滑块, None 时没有), 测完读回恢复为 Normal. |
| R-5 导航行为不变 | 待验收 | task 6 实测 (同机): 底栏与左侧宽边栏各切一轮四个 tab, 已加载页立即显示缓存卡片 (底栏轮卡片数序列 13/9/11/10/13/11, 边栏轮 13/9/10/11/9/11), Home 与 Others 的滚动锚点及各 tab 选中态保留, 缓存切换段 SHELLOUT 计数均为 0 (在返回退出之前测); 按返回键在底栏实测 Prop, Others 与在边栏实测 Home, Prop 均直接退出应用 (onBack 调 activity.finish, 与原有行为一致). |
| R-6 Tier 3 逐条核对与形态实测 | 待验收 | |
| R-7 两条栏随滚动收起 | 待验收 | task 8 实测 (同机 22021211RC, 手势导航): 顶栏为官方 `enterAlwaysScrollBehavior`, 手指上拉时高度偏移从 0 走到 -64dp, `innerPadding.top` 从 105.45dp 缩到 41.56dp (只剩状态栏 inset); 底栏经 `BarVisibilityState` 同向累计满 24dp 才调 `hide()`. 反向回来时顶栏先展开, 底栏再 `show()`. Home, Others, Prop 三页各看一次收起与回来, 轨迹一致. Settings 页在这台手机上内容不满一屏不滚动: 顶栏仍随上拉收起, 下拉展开 (官方 enterAlways 的预滚动行为, 与滚动量无关), 底栏因没有滚动量保持显示. 中断: 快速上滑后 120ms 反向下滑, 底栏的收起动画被 `show()` 接上, 两栏都回到显示, 没有卡在隐藏态. 边栏形态 (wm size 1600x2400 约 831dp 宽): 顶栏照常收起 (105.45dp 到 41.56dp), 边栏四项位置全程不变, 库 state 全程 Visible; 顶栏收起后点另一个 tab, 顶栏高度偏移复位为 0, 顶栏回来. 收起状态下旋转到横屏 (2400x1080) 进入边栏形态: 两条栏复位显示. RTL 下边栏在起始侧这一格在这台手机上测不了: 按应用语言 ar 被 ROM 忽略 (窗口配置仍是 zh_CN ldltr), 强制 RTL 要重启系统服务, 没做; 外壳 RTL 的边栏起始侧沿用 task 3 在 Nexus 5X 上的试装记录, 归 task 18 设备矩阵补测. |
| R-8 折叠屏截图与 Play 申报 | 待验收 | |
| R-9 大屏列表布局 | 待验收 | |
| R-10 悬停态, 焦点指示与键盘导航 | 待验收 | |
| R-11 常用操作键盘快捷键 | 待验收 | |
| R-12 右键上下文菜单与条目复制 | 待验收 | |
| R-13 内容缩放 | 待验收 | |

- 每条 `R-` 逐条判定, 写明在哪种设备或窗口形态上看过.
- R-6 的 Tier 3 判据与形态矩阵逐格勾选; R-9 至 R-13 的 Tier 2 判据同样逐条核对; 失败项要么修掉, 要么写成 issue 并点名出自本 spec.
- R-8 的三张折叠屏截图与 Play 申报结果记入验收节.
- [11-构建与验证](../../agents-cn/11-构建与验证.md) 的四条命令全绿.
- 现有单测不改期望值全绿; 现有 `@Preview` 不报错.
- 负责人实机看过效果的 task, 在验收节证据列记设备与形态.
