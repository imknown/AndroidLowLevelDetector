# 任务清单: adaptive-layout

> 所有 task 预计总耗时: 1040 分钟.  
> 实际总耗时: 已记录部分合计 1986 分钟, 另有 2 个已勾 task 未记录.  
> 剩余 task 预计还需: 290 分钟.  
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
  凭什么是独立 task: 纯新增的辅助逻辑, 底栏滚隐方向判断可脱离 Compose 用普通 JUnit 4 验;  
  排在栏滚动功能 task 前, 单独成笔.  
  目标: 新建 `ui/base/adaptive/BarVisibilityState.kt`, 按 D6a 实现底栏方向触发纯逻辑: 负偏移上滑发出底栏收起信号,  
  正偏移下滑发出底栏显示信号, 0dp 阈值立即响应 (对齐 View 时代 `HideBottomViewOnScrollBehavior`), 边栏形态不发底栏隐藏信号; 不管顶栏偏移 (顶栏归官方 TopAppBarScrollBehavior).  
  动哪些文件: 新建 `ui/base/adaptive/BarVisibilityState.kt`,  
  新建 `app/src/test/java/net/imknown/android/forefrontinfo/ui/base/adaptive/BarVisibilityStateTest.kt`.  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿;  
  普通 JUnit 4 单测覆盖正负方向样例 (上滑立即收起/下滑立即显示), 方向翻转立即响应, 零偏移与 NaN 不触发, 边栏形态不隐藏;  
  全仓 grep 该类只在 `BarVisibilityState.kt` 与测试里有定义与引用.  
  预估时间: 25 分钟.  
  实际完成时长: 15 分钟  
  对应 design: D6a; 支撑 R-4, 落实 R-7.
- [x] **task 8 栏滚动联动与内边距契约** (高风险).  
  凭什么是独立 task: 只做两条栏的滚动收起, 顶底栏内容避让与滚动条接线, 不碰列表网格与卡片; 四页共用同一状态可独立验证.  
  目标: 按 D6a 与 D6b 接官方滚隐 (只复用 task 7 的方向信号逻辑): 顶栏用官方 TopAppBarScrollBehavior (enterAlways), 底栏用库 state 默认,  
  反向回来, 中断后的衔接采用官方组件默认行为; 切换 tab 顶栏底栏都恢复显示; 边栏形态顶栏滚隐而边栏固定 (不调 state.hide);  
  普通下拉刷新与滚动条手势不受影响.  
  共用的内边距契约: 按 2026-12-30 负责人指定 View 时代口径由 task 8.1 与跨端 review v1 修复取代: 外壳把 `PaddingValues` 传给页面作滚动容器的 `contentPadding`, 顶部 top 固定展开高; 底栏形态始终固定保留完整底栏高度 (导航项高加系统底部导航栏 inset), 底栏显隐不改页面 `paddingBottom`; 边栏形态只留系统底部导航栏 inset,  
  下拉刷新指示器按顶部内边距下移; 内层 `Scaffold` 与外层脚手架之间 inset 不重复补, 从右到左语言下边栏在起始侧;  
  D7 的 `LocalScrollBarMode` 与 None/Normal 语义原样保留.  
  动哪些文件: `ui/AppRoot.kt`, `ui/base/list/MyModelListScreen.kt`,  
  `ui/settings/SettingsScreen.kt` (内容内边距, 指示器位置, 预览补栏收起态).  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿; 预览编译; analyze-file 与 Kotlin LSP 按负责人长期许可跳过;  
  四页滚动看收起与回来及中断官方默认衔接; 顶栏收起过程顶部 contentPadding 固定不跳且收起后内容进 SystemBar; 切 tab 顶栏底栏都显示;  
  底栏与边栏两种形态各看一次, 手势与三键导航各滚到底核对最后一行完整无多余空白, 并记录末项文本底边与底栏显隐关系; 旧 (a)(b)(c) 三态 innerPadding.bottom 口径已被 View 时代固定留白取代, 不再作判据;  
  边栏形态下内容区左右没有双份 inset 空白, 从右到左语言下边栏在起始侧;  
  下拉刷新可用, 滚动条设置 None 与 Normal 切换即时生效; 新用到的 API 核对实验注解, 带了按 `07-代码规则` 先报告负责人;  
  记录设备与现象.  
  预估时间: 60 分钟.  
  实际完成时长: 70 分钟  
  对应 design: D6a, D6b, D7; 落实 R-4, R-7.
- [x] **task 8.1 顶栏滚动与状态栏区域返工** (高风险).  
  凭什么是独立 task: 只返工 task 8 留下的顶栏滚动问题 (收起后状态栏条盖住列表, Settings 不能滚也收顶栏, 顶栏先收完列表才滚, 松手不吸附, R-4 证据写错),  
  不碰 task 9 的网格与卡片; 先用实机试装确认整块平移加最近边吸附并带动列表的手感, 再把需求, 设计与干净实现落定.  
  目标: 顶栏改为整块刚性平移加松手最近边吸附并带动列表: 顶栏保持固定满高不压扁, 连同状态栏 inset 底色用 `graphicsLayer.translationY` 1:1 平移, 增量规则按嵌套滚动累计已消费量取 `consumed.y` 非零时的 `consumed.y`, 否则取 `available.y > 0f` 时的 `available.y`, 夹进 `[-整块高度, 0f]`;  
  推出满整块高度后状态栏区域露列表, 回到列表顶精确归位零漂移; 列表惯性结束后松手时按最近一边吸附: 偏移满足 `-offset >= 整块高度 / 2f` (推出达到一半或更多) 完全推出, 否则回到展开; 从收起态下拉同理 (不超过一半保持收起, 超过一半完全展开); 吸附动画期间当前页列表用 `ScrollableState.dispatchRawDelta` 同步滚动同样的距离, 列表到边界时顶栏仍走完目标;  
  顶栏吸附或切 tab 返回动画期间, 手指拖动列表开始滚动时立即取消动画并接管滚动; 鼠标滚轮滚动期间顶栏随列表移动, 停 180ms 空闲后同样按最近边吸附并带动列表, 滚轮继续滚动或手指按下时取消空闲吸附 (跨端 review v1 第三档经负责人选方案 1); 鼠标左键按住列表拖动时同样 1:1 推动顶栏与底栏方向, 拖动期间用 `VelocityTracker` 采样速度; 松手先走 `releasePull`, 超阈值触发刷新, 不到阈值收起, 再用经 `scaledMaximumFlingVelocity` 夹取的释放速度判断, 达最小 fling 速度且对应方向有滚动余量时用 `Animatable.animateDecay` 配 `exponentialDecay` 继续惯性滚动, 每帧消费量同步推顶栏与底栏方向, 撞边界提前停, 惯性结束后走最近边吸附; 新的按下 (含手指与鼠标右键), 滚轮, 手指滚动, 切 tab 与形态切换取消鼠标惯性, 按下只取消鼠标惯性不取消切 tab 返回与顶栏吸附; 在列表顶部继续下拉时与滚轮共用同一套累计, 按与手指拖动相同的 0.5 倍率与张力曲线驱动指示器, 松手超阈值触发刷新, 不到阈值收起; 滚轮在列表顶部反向滚动时按同一像素阈值累计并驱动下拉刷新指示器, 停 180ms 空闲后超阈值触发刷新, 低于阈值收起指示器, 正向滚轮, 按下, 切 tab 与形态切换取消累计; 切 tab 保持 260ms 动画滑回展开 (只动顶栏), 列表仍在惯性时也不得被打断; 进出底栏形态与边栏形态复位偏移并取消动画; 旋转, 深浅模式, locale 等配置变化重建同一形态时保留顶栏偏移与底栏显隐, 新块高按旧块高比例换算偏移; Freeform 下 CaptionBar 与状态栏一样盖在窗口顶部, 应用不额外预留或裁剪, 顶栏推出与列表滚动可以进入其下方; 浅色与深色主题同步 CaptionBar 图标深浅; 底栏保持 `BarVisibilityState` 按滚动方向立即触发 (0dp 阈值, 对齐 View 时代 `HideBottomViewOnScrollBehavior`) 与库默认 `hide()`/`show()`, 短页面无滚动余量时下拉的 `available.y > 0` 与鼠标左键下拉剩余量算作显示信号, 吸附动画不驱动底栏;  
  `Settings` 不能滚时顶栏不动; 下拉刷新与滚动条 None/Normal 不受影响; 同步改上游 FR-12, `1-requirements.md` R-7, `2-design.md` 的 D6a, D6b, 内边距契约与第 10, 12, 13 节; 干净包通过 FR-12 与 R-7 验收后归档 issue #38 并更新索引与活动链接; 定稿后重写验收节 R-4 与 R-7 证据.  
  动哪些文件: `ui/AppRoot.kt`, `ui/base/list/MyModelListScreen.kt` (新增 `ShellListScrollLink` 与注册参数), `ui/settings/SettingsScreen.kt` (注册参数), `ui/theme/Theme.kt` (CaptionBar 可见时按主题同步图标深浅与 Android 14 及以下窗口状态栏色, 离开 Freeform 恢复透明), `ui/base/adaptive/BarVisibilityState.kt` (注释同步),  
  新建 `ui/base/adaptive/TopBarSlide.kt` 与 `app/src/test/java/net/imknown/android/forefrontinfo/ui/base/adaptive/TopBarSlideTest.kt` (偏移夹取, 拖动增量, 最近边吸附目标与配置变化块高换算纯逻辑);  
  `docs/requirements-cn/05-功能需求-手段变体外壳.md` (FR-12 滚动行为与 AC1), `1-requirements.md` (R-7, `:7` 与 `:77` 指向 #38 的链接改归档路径), `2-design.md` (含 `:25` 指向 #38 的链接改归档路径), `3-tasks.md` (本 task 勾选, 耗时与 R-4, R-7 证据), `docs/dev/issues-cn/07-UI与无障碍/38-工具栏不随滚动隐藏.md` (移到 `docs/dev/issues-cn/archived/07-UI与无障碍/` 并修复相对链接), `docs/dev/issues-cn/README.md` (四处索引收尾), `docs/dev/issues-cn/07-UI与无障碍/39-无自适应布局.md` (`:26` 的 #38 链接改指 `../archived/07-UI与无障碍/38-工具栏不随滚动隐藏.md`), `docs/spec/archived/2026-09-17-21-14-43-+0800-compose-migration-cn/subtask-09-review-docs-closeout.md` (`:38` 的 #38 归档链接); 试装阶段硬编码文案与临时开关提交前删净, `app/src` 内 grep `TRIAL` 与 `AdaptiveCombo` 零命中.  
  怎么验证: `analyze-file` 与 Kotlin LSP 按负责人长期许可跳过, 提交正文写明 `analyze-file and Kotlin LSP skipped per owner standing approval`, Gradle 四件套  
  (`assembleFossDebug`, `testFossDebugUnitTest`, `:base:testDebugUnitTest`, `lintFossDebug`) 全绿, 预览编译无报错;  
  新用到的 API 用 `javap` 核对无实验注解, `ScrollableState.dispatchRawDelta` 与 `onPostFling` 已核; 新增纯逻辑补 JUnit 4 单测;  
  测试机: Nexus 5X (Android 14 SDK 34, LineageOS userdebug, 物理 1080x1920, 物理 density 420); 接上后先只读记录基线, 宽边栏形态用 `wm size` 与 `wm density` 临时造窗口, 临时改的设置恢复并读回.  
  实机复测清单 (干净包): 四页慢拖与快速滑动, 外接 OTG 鼠标左键拖拽列表上下, 左键在列表顶部下拉触发刷新与不到阈值收起, 外接 OTG 鼠标滚轮上滚与下滚各一格停顿 180ms 空闲吸附, 列表顶部反向滚 3 格触发下拉刷新与 1 至 2 格不触发且指示器收起, 推出不足整块高度一半松手回展开, 达到一半松手完全推出, 从收起态下拉不超过一半保持收起与超过一半完全展开, 吸附过程标题与卡片同步位移且间距不变, 惯性滑完再吸附, 动画中途手指拖动列表开始滚动时立即取消顶栏动画并接管滚动,  
  Settings 不能滚时顶栏不动, 回到列表顶顶栏偏移归 0 且首卡位置复原, 列表顶或底到边界无法继续滚动时松手吸附顶栏仍走完目标 (推出与回展开两个方向), 吸附动画不驱动底栏, 切 tab 动画返回, 边栏形态下顶栏只占右侧内容槽宽并随滚动滑出且宽边栏通顶固定与四个 tab 位置不变, 下拉刷新, 滚动条 None/Normal, 收起后状态栏露列表, 底栏三态留白与末行完整, 手势与三键导航, 旋转恢复; 原始记录放本任务新建的 `.agents/temp` 子目录.  
  顺带在本轮核对两项 (测试机 Nexus 5X): RTL 下边栏在起始侧 (用 `cmd locale set-app-locales net.imknown.android.forefrontinfo.debug --user 0 --locales ar` 核 ldrtl 与边栏贴右侧, 测完用 `cmd locale set-app-locales net.imknown.android.forefrontinfo.debug --user 0` 清空 locale 读回); Freeform 窗口下 CaptionBar 与状态栏一样盖在窗口顶部, 顶栏推出与列表滚动可以进入其下方, 同时核对浅色与深色主题的 CaptionBar 图标深浅跟随主题 (先只读查设备是否支持 Freeform, 要开 `enable_freeform_support` 等全局设置先报负责人同意并记原值, 测完恢复读回; 设备不支持或出不来 CaptionBar 时如实记缺口并报负责人, 未实测前标 `不确定`).  
  预估时间: 150 分钟 (另需负责人操作: 实机确认手感与确认回写后的 `2-design.md`).  
  实际完成时长: 485 分钟  
  对应 design: D6a, D6b (内边距契约), 第 9 节桌面窗口行 (Freeform CaptionBar), D6 边栏方向段 (RTL), 第 12 节; 落实 R-4, R-7.
- [x] **task 9 大屏列表网格与卡片宽度** (高风险).  
  凭什么是独立 task: 三张列表页共用一套列表实现, 只改这一处并单独验列数, 顺序与宽度上限; 不与设置页和卡片交互混在一起.  
  目标: 按 D4 把 `MyModelListScreen` 的 `LazyColumn` 换成 `LazyVerticalStaggeredGrid` 瀑布流, 列数按 `AppWidthClass` 取 1, 1, 2, 3;  
  中等单列上限 640dp, 展开内容区总宽上限 1280dp 并居中; 间距 12dp;  
  保持 `key`, `contentType`, `animateItem()` 与检测清单提交顺序 (瀑布流按当前最短列填充, 视觉逐列自上而下), tab 选中态不变; 滚动条移到瀑布流状态; 标题与内容仍不设 `maxLines`.  
  换列数后若卡片焦点丢失, 在列表页用 `FocusRequester` 尝试回到同一个 key 的卡片, 回不去就记录现象.  
  动哪些文件: `ui/base/list/MyModelListScreen.kt`, 预览; `ui/base/list/MyModelCard.kt` (只改 `MyModelCardPreview` 的列宽约束, 负责人同意写入本 task).  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿; `LazyColumn` 在该文件零命中; analyze-file 与 Kotlin LSP 按负责人长期许可跳过;  
  核对瀑布流状态滚动条扩展与 `animateItem()` 存在性; 新用到的 API 核对实验注解, 带了按 `07-代码规则` 先报告负责人; 预览三档;  
  模拟器在 802dp, 1024dp, 1280dp 看 1 列, 2 列, 3 列瀑布流的列数, 最短列填充, 卡片宽度, 滚到底部与滚动条;  
  瀑布流化后复核栏收起与底部留白; 实机截图不入库, 设备与看过什么记验收节.  
  预估时间: 50 分钟.  
  实际完成时长: 33 分钟  
  对应 design: D4; 落实 R-9, R-3, R-4, R-5.
- [x] **task 10 设置页与对话框宽度上限** (低风险).  
  凭什么是独立 task: 只给设置页与两个对话框加宽度上限, 不碰行结构与行为, 单独可验.  
  目标: 按 D5 给设置页 `LazyColumn` 外层加居中 840dp 宽度上限, 分组跟随外层;  
  两个选择对话框加最大 560dp 上限, 应用侧 `widthIn` 与 M3 `BasicAlertDialog` 自带的 280..560dp 宽度约束同值镜像; 对话框壳已由 task 10.1 换成 `BasicAlertDialog` 加自建 `Surface`.  
  动哪些文件: `ui/settings/SettingsScreen.kt`, 预览.  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿; 预览编译; analyze-file 与 Kotlin LSP 按负责人长期许可跳过;  
  模拟器展开宽度看设置行不铺满整宽, 主题与滚动条两个选择对话框都不整宽; 实机截图不入库, 设备与看过什么记验收节.  
  预估时间: 30 分钟.  
  实际完成时长: 16 分钟  
  对应 design: D5; 落实 R-9.
- [x] **task 10.1 选择对话框全宽水波纹** (低风险).  
  凭什么是独立 task: 只换 `SettingsChoiceDialog` 的对话框壳与行内边距, 与 task 10 的宽度上限分开验, 可单独回退.  
  目标: 按 D5 补充把 `SettingsChoiceDialog` 从 `AlertDialog` 换成 `BasicAlertDialog` 加自建 `Surface` 壳, 标题与取消按钮保持 24dp 内边距, 选项行 `fillMaxWidth()` 并 `padding(horizontal = 24.dp, vertical = 12.dp)`, 让长按水波纹紧贴对话框左右边框并被圆角裁剪; 选项列带 `weight(1f, fill = false)` 保底; 560dp 上限提成命名常量 `CHOICE_DIALOG_MAX_WIDTH`.  
  动哪些文件: `ui/settings/SettingsScreen.kt`.  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿; 预览编译; analyze-file 与 Kotlin LSP 按负责人长期许可跳过;  
  实机紧凑与展开宽度各长按一个选项看水波纹贴左右边框且圆角裁剪, 标题, 选项与取消按钮的位置和配色与改前一致; 记录.  
  预估时间: 30 分钟.  
  实际完成时长: 10 分钟  
  对应 design: D5; 落实 R-9 (对话框样式技术补充).
- [x] **task 11 悬停态与焦点指示** (高风险).  
  凭什么是独立 task: 交互装饰是一套共用样式, 先落地在卡片与设置行上, 键盘遍历和菜单再复用; 不碰导航与外层布局.  
  目标: 按 D8 新增共用交互装饰: 悬停叠 `onSurface` 8% 状态层, 焦点按组件形状画 2dp `primary` 描边;  
  套到卡片, 设置选择行, 链接行, 开关行, 设置选择对话框的选项行; 导航底栏与边栏项先核对库默认状态层, 已有则不重复叠; 触摸目标 48dp 不变.  
  动哪些文件: 新建 `ui/base/adaptive/InteractionStates.kt`, `ui/base/list/MyModelCard.kt`, `ui/settings/SettingsScreen.kt`, 预览.  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿; 预览;  
  新用到的 API 核对实验注解, 带了按 `07-代码规则` 先报告负责人;  
  外接鼠标悬停卡片与设置行可见反馈, 外接键盘 Tab 焦点始终可见, 浅色与深色各看一次, 不与库状态层叠成双层; 记录.  
  预估时间: 45 分钟.  
  实际完成时长: 54 分钟  
  对应 design: D8; 落实 R-10.
- [x] **task 12 键盘遍历与 Esc 关对话框** (高风险).  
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
  实际完成时长: 47 分钟  
  对应 design: D9; 落实 R-10, R-11.
- [x] **task 13 ModelClipboard 复制文本辅助与单测** (中风险).  
  凭什么是独立 task: 纯新增的辅助逻辑, 复制文本格式可用普通 JUnit 4 验; 排在菜单复制 task 前, 单独成笔.  
  目标: 新建 `ui/base/list/ModelClipboard.kt`, 按 D12 实现卡片复制文本的格式化: Title 加 Content 用单个换行连接,  
  内容为空只留标题, 多行内容原样保留; 只放纯格式逻辑, 不写剪贴板与 Compose.  
  动哪些文件: 新建 `ui/base/list/ModelClipboard.kt`,  
  新建 `app/src/test/java/net/imknown/android/forefrontinfo/ui/base/list/ModelClipboardTest.kt`.  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿;  
  普通 JUnit 4 单测覆盖正常标题加内容, 多行内容, 内容为空; 全仓 grep 该辅助只在 `ModelClipboard.kt` 与测试里有定义与引用.  
  预估时间: 20 分钟.  
  实际完成时长: 6 分钟  
  对应 design: D12; 落实 R-12, R-11.
- [x] **task 14 右键与长按菜单及复制** (高风险).  
  凭什么是独立 task: 菜单与剪贴板是一条完整链路, 单独落地能验交互, 文本格式和读屏; 不混入全局快捷键键位.  
  目标: 按 D11 与 D12, 卡片触摸与触控笔长按达到系统长按超时与鼠标右键或触控板次键打开锚定卡片的 `DropdownMenu`, 偏移按指针位置换算;  
  菜单只有复制一项且宽度收缩贴近卡片; 复用 task 13 的 `ModelClipboard` 格式化文本, 用平台 `ClipboardManager` 写纯文本;  
  焦点卡片上 `Ctrl+C` 走同一复制规则; 菜单 Esc, 点外部与切 tab 都关闭; 不做分享与导出.  
  动哪些文件: `ui/base/list/MyModelCard.kt`, `ui/base/list/MyModelListScreen.kt` (焦点卡片与 `Ctrl+C` 接线),  
  新建 `ui/base/list/res/values/strings.xml` 与 `values-fr-rFR`, `values-zh-rCN`, `values-zh-rTW` 四份复制文案, 预览.  
  怎么验证: 三档检查; `assembleFossDebug`, `testFossDebugUnitTest`, `lintFossDebug` 绿;  
  新用到的 API 核对实验注解, 带了按 `07-代码规则` 先报告负责人; 复制文案 key 在四份资源各核一次;  
  模拟器用鼠标右键, 触控板次键, 触屏长按各触发一次, 菜单不全宽且贴近卡片; 核对 TalkBack 对长按的播报;  
  剪贴板内容与卡片 Title + Content 一致; Android 13 及以上看系统剪贴板预览; 焦点卡片 `Ctrl+C` 结果一致; 记录.  
  预估时间: 60 分钟.  
  实际完成时长: 66 分钟  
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
| R-3 换档时不丢状态 | 待验收 | task 6 实测 (同机 22021211RC, Android 14, 真机窗口覆盖, 设备时钟对齐, 单轮检测按 libsu SHELLOUT 批次与根挂载行计数; 下拉刷新在飞旋转与宽度分两路各跑一次): 旋转一路不加 sleep 发令在 +44.3ms, 横屏配置生效在 +218.6ms (mDisplayRotation 为 ROTATION_90, 1064x484dp, 早于 shell 段起点 +376.3ms), 全程仅 1 次检测 (180 行 1 批次), 结束后回 ROTATION_0 底栏, 可见卡片 6 张且选中 Home; 竖屏纯宽度一路全程保持 ROTATION_0 不改方向, 从 540dp 起 5 次宽度发令 (目标 600/840/1200/599/840dp) 在 +95.5 至 +438.8ms (发令时刻前 4 次早于 shell 起点 +459.3ms), 同样仅 1 次检测进程号不变, 结束卡片 6 张选中 Home, 两路崩溃均 0. 加载完成后跨 9 次宽度与横竖屏变化进程号不变且 SHELLOUT 为 0, 非零滚动位置首节点 top 前后均为 160px 保持. task 9 补充 (23013RK75C, Android 15 SDK 35, 全部窗口覆盖与基线见 R-9 行): 1024dp 2 列与 1280dp 3 列互切经配置变化重建 Activity 后焦点按模型 key 回到原卡片 (首卡 `探测模式` 与第三卡 `SDK 扩展` 均验证), 焦点在边栏时切宽度不被列表抢回; 页面仍停在首页, 选中 tab 与检测清单不变. task 12 把换档焦点恢复改为逐帧重试并用 `activeCardKey` 区分真实焦点, 证据见 R-10 行 task 12 段. |
| R-4 留白在两种栏形态与栏收起状态下都对 | 待验收 | (以下 task 8.1 旧 (a)(b)(c) 与 task 9 瀑布流段为 2026-12-30 View 时代固定留白重做前的历史记录, 当前判据见段末 2026-12-30 与 review v1 复测段) task 8.1 干净包实测 (Nexus 5X, Android 14 SDK 34, LineageOS userdebug, 物理 1080x1920, 物理 density 420, 基线 override density 480 与手势导航; 临时 `wm size 1604x2048` 加 `wm density 320` 与 `240` 造边栏窗口, 3 键导航用 `cmd overlay enable-exclusive --category com.android.internal.systemui.navbar.threebutton` 临时切换; 原始记录在本任务 `.agents/temp/2026-12-27-20-28-28-+0800-task8-1-clean-verify-cn/`; 收尾设置与 overlay 全部读回基线, 应用偏好滚条回 `1`, 崩溃缓冲 0 条): 外壳把内层 Scaffold 的 `innerPadding` 经 `LocalShellContentPadding` 交给页面的滚动容器 `contentPadding`, 页面外层不再套 `Modifier.padding`. 顶部取固定值: 手势导航紧凑窗口顶栏块高 328px (含顶部挖孔模拟的状态栏 inset 136px 与 64dp 顶栏 192px), 顶栏整块平移时首卡标题 `探测模式` 初始 y=394px, 完全推出后 y=66px, 位移 328px 等于块高, 标题与卡片同移且距离不变, 界面树首卡文字在完全推出后可到 y=0 (`end_bottom.png` 可见列表进状态栏区域); 四页共用同一内边距契约. 底部三态: (a) 底栏显示或过渡中 `innerPadding.bottom` 按库规则为 0, 内容槽在底栏上沿结束; (b) 底栏完全收起为系统底部导航栏 inset: 手势导航滚到 Home 列表末端, 最末 `我的出厂 Android API` 文本底边 y=1782px, 距 1920px 窗口底 138px = 24dp 系统导航栏 inset 72px + 12dp 设计边距 36px + 卡片内边距 10dp 30px, 末行完整 (`end_bottom.png`); 3 键导航下应用可用高度 1640px, 同页末端文本底边 y=1710px, 距窗口底 210px = 48dp 系统导航栏 inset 144px + 12dp 36px + 10dp 30px, 末行完整 (`end_bottom_3button.png`); (c) 边栏形态 (`wm size 1604x2048`, `wm density 240`, 展开边栏右缘 x=144px, 卡片外框左缘 x=162px, 左沿正好边栏右缘加 12dp 18px, 无双份 inset; 底部有系统任务栏) 滚到 Home 列表末端, 最末文本底边 y=1967px, 距 2048px 窗口底 81px (54dp, 含系统底部栏 inset 与设计留白), 末行完整 (`rail_tall_end.png`). 下拉刷新指示器在 `PullToRefreshDefaults.Indicator` 用固定顶部展开内边距下移, 实测出现在顶栏下方 (`pull_refresh.png`). 滚动条 None 与 Normal 经设置页对话框切换后 SharedPreferences 值 1 -> 0 -> 1, 恢复 Normal 且列表滚动正常. 定稿设计文档已按三轮跨端 review 结论通过负责人确认. task 9 瀑布流化后复核 (23013RK75C, Android 15 SDK 35, 基线见 R-9 行): 紧凑末卡外框底边距窗底 74px = 系统导航栏 inset 16dp 42px + 12dp 设计留白 31.5px; 802/1024/1280dp 宽窗末行外框底边距窗底 56px = 16dp 32px + 12dp 24px, 末项完整无裁切; 上滑顶栏底栏收起后滚动条仍贴瀑布流自身右缘 (802dp 上限 640dp 时在瀑布流右缘), 下滑后标题与底栏四 tab 恢复原位, 下拉刷新指示器仍在顶栏下方正常出现; 瀑布流四边与列间距统一 12dp. 2026-12-30 负责人指定按 View 时代效果重做底部留白与底栏显隐后复测 (23013RK75C, Android 15 SDK 35, 1440x3200, override density 440, 手势导航, 竖屏; 旧目录 `.agents/temp/2026-12-30-21-40-44-+0800-view-era-bottom-cn/` 只留 `portrait_hidden_bottom.png`, 该阶段其余坐标以段末 review v1 复测目录的落盘 UI 树为准): 底栏总高实测 220px (64dp 导航项加 16dp 系统底部 inset), 底栏显示时末项文本底边 y=2919px、末卡底 y=2947px, 距底栏上沿 y=2980px 为 33px = 12dp 设计边距; 上滑到底底栏收起后末项仍停在 y=2919px、末卡底 y=2947px, 下方保留 220px 底栏高度留白, 末项位置不随底栏显隐变化; 再向上拖 700px 位置不变, 底栏显示后快速 fling 到底再停住仍为 y=2919px, 无残余可拖高度; 竖屏底栏收起态转横屏 Rail, 滚到底末项文本底边 y=1335px (边栏形态只留系统底部 inset), 转回竖屏底栏显示, 再下滑上滑一轮底栏收起后末项仍 y=2919px 无越界; 测完恢复 `user_rotation=0`, `accelerometer_rotation=1`, `wm size` 1440x3200, override density 440. 2026-12-30 再修复两个 View 时代重做引入的回归 (同机同基线, 临时再加日志确认根因): `Modifier.requiredHeight` 在底栏显示时被库收缩后的内容槽居中, `GridLayout` 窗口位置变成 `y=-110px` (半条底栏高), 导致竖屏到底转横屏 Rail 再回竖屏后末项文本底边只到 `y=2809px`, 以及底栏从隐藏慢拖显示时列表整体上跳 110px; 内容根改为 `Modifier.wrapContentHeight(Alignment.Top, unbounded = true)` 包 `requiredHeight` 保持顶对齐后, 竖屏隐藏态、底栏显示态与竖屏 -> Rail -> 竖屏回到底均停在 `y=2919px`, 底部慢拖显示底栏时末项不再上跳 (末项随拖动正常下移), 回到隐藏态仍 `y=2919px`, Rail 末项底边仍 `y=1335px`; 测完恢复 `user_rotation=0`, `accelerometer_rotation=1`, size/density 读回基线. 跨端 review v1 修复后复测 (同机 23013RK75C, Android 15 SDK 35, 1440x3200, override density 440, 手势导航; 原始记录 `.agents/temp/2026-12-30-23-22-16-+0800-review-v1-fix-cn/`): 竖屏滚到底底栏隐藏态末项文本底边 y=2919px 且 tabs=0 (`gesture_hidden_bottom.xml`, `gesture_hidden_bottom.png`), 底部慢拖 60px 显示底栏后 tabs=4 且末项仍 y=2919px (`gesture_visible_bottom_slow_drag.xml`, `gesture_visible_bottom_slow_drag.png`), 横屏 Rail 滚到底末项文本底边 y=1335px (`gesture_rail_bottom.xml`, `gesture_rail_bottom.png`), 转回竖屏末项仍 y=2919px 无越界 (`gesture_portrait_after_rail.xml`, `gesture_portrait_after_rail.png`); 3 键导航临时切换 (`cmd overlay enable-exclusive --category com.android.internal.systemui.navbar.threebutton` 加 `settings put secure navigation_mode 0`, 测完恢复 `gestural` 加 `navigation_mode 2` 并读回 overlay `[x] transparent` 与 `navmode=2`): 底栏隐藏态末项文本底边 y=2833px 且 tabs=0 (`threebutton_hidden_bottom.xml`, `threebutton_hidden_bottom.png`), 慢拖显示底栏后 tabs=4 且末项仍 y=2833px (`threebutton_visible_bottom_slow_drag.xml`, `threebutton_visible_bottom_slow_drag.png`), 末行完整无多余空白; 测完 `user_rotation=0`, `accelerometer_rotation=1`, size/density 读回基线. |
| R-5 导航行为不变 | 待验收 | task 6 实测 (同机): 底栏与左侧宽边栏各切一轮四个 tab, 已加载页立即显示缓存卡片 (底栏轮卡片数序列 13/9/11/10/13/11, 边栏轮 13/9/10/11/9/11), Home 与 Others 的滚动锚点及各 tab 选中态保留, 缓存切换段 SHELLOUT 计数均为 0 (在返回退出之前测); 按返回键在底栏实测 Prop, Others 与在边栏实测 Home, Prop 均直接退出应用 (onBack 调 activity.finish, 与原有行为一致). task 9 三张列表页共用瀑布流实现: 1280dp 下 `其他` 与 `属性` 两页首行同样 3 列且列位相同 (x=236/1018/1799), 首页按当前最短列填充且 tab 选中态正常, 设置页切换滚动条模式并返回首页正常. |
| R-6 Tier 3 逐条核对与形态实测 | 待验收 | |
| R-7 两条栏随滚动收起 | 待验收 | task 8.1 干净包实测 (Nexus 5X, 同上基线与原始记录目录; 干净包由 `assembleFossDebug testFossDebugUnitTest :base:testDebugUnitTest lintFossDebug` 退出 0 构建, 日志 `gradle-four-tasks.log` (BUILD SUCCESSFUL in 4m 49s), `Lint found no new issues`; analyze-file 与 Kotlin LSP 按负责人长期许可跳过; 新用 `ScrollableState.dispatchRawDelta`, `NestedScrollConnection.onPostFling`, `animate`, `tween`, `graphicsLayer`, `onSizeChanged`, `nestedScroll`, `VelocityTracker.calculateVelocity(Velocity)`, `Animatable.animateDecay`, `exponentialDecay`, `ViewConfiguration.scaledMaximumFlingVelocity` 已用 `javap` 核对无实验注解): Home 紧凑手势导航初始标题 [48,191][339,272], 首卡 `探测模式` 顶部 y=394px; 上滑 100px 松手回原位, 标题与首卡位置逐项同初始; 上滑 330px 顶栏整块推出 328px 后标题移出界面树, 首卡 y=66px, 顶栏不压扁且标题与卡片同移, 底栏同步收起; 收起后下滑 100px 仍收起, 首卡仍 y=66px; 下滑 330px 标题回 [48,191][339,272], 首卡回 y=394px, 底栏回来; Others, Prop, Settings 各做一次上滑收起与下滑展开: Others 首项 `品牌` 初始 y=394px 上滑标题移出后复原, Prop 首项 `android.icu.cldr.version` y=394px 上滑后 y=66px 回来复原, Settings 首项 `界面` y=400px 上滑后随顶栏移到 y=72px 标题移出, 下滑 850px 回 y=400px 标题回 y=191px 底栏回来 (`verify-settings.json`); 边栏形态 (`wm size 1604x2048`, density 320) 顶栏从 [224,182][420,236] 滑出后标题移出, 四个 tab 位置 [70,315] 等全程不变, 收起态点 `其他` 后标题回到原位置 [224,182][420,236] 且边栏不变; 1604x2048 density 240 高窗底部 `Settings` 不能滚时上滑, 标题 [168,172][314,213], `界面` [186,277][230,307] 与边栏位置全部不变; 吸附动画每帧用 `scrollLink.scrollState?.dispatchRawDelta(-delta)` 同步滚当前列表, 半程阈值 164px (块高 328px 一半) 由 `TopBarSlideTest` 覆盖, 上滑 100px 与 330px 实机分别回展开与完全推出, 列表顶与底边界由 Settings 展开与 Home 末端场景覆盖; 切 tab 返回: 紧凑收起态部分下拉露出底栏后点 `其他` 标题回展开且底栏显示, 边栏形态同验, 返回动画常量 260ms 见 `AppRoot.kt:128`; 动画中断: 预加载 `其他` 后把 Home 收起并露出底栏, 并发 `input tap` 加延迟 0.10s 与 0.18s 的上滑, 切换完成时 `品牌` 已在界面而标题保持隐藏, 表明手指拖动取消返回动画并接管, 无拖动对照恢复展开 (`verify-interrupt.json`); 边栏切 tab 惯性回归: 当前连接 Redmi 22021211RC (Android 14) 临时 `wm size 1604x2048` 加 `wm density 320` 造边栏, 列表 90ms 快速上滑仍在惯性时紧跟 `input tap` 点 `其他`, 顶栏标题回到 [224,116][432,171] 且 `品牌` 出现, 对照列表停稳后点 `其他` 同样回展开, 返回动画期间立即向下拖动列表仍可接管 (`verify-rail-tab-fling.json`, `rail_rail_fling_tab.png`); 底栏形态同样快速上滑后立刻点 `其他`, 标题回 [31,115][229,167] 且 `销售型号` 出现; 修复前同边栏场景 `repro2.json` 首页与属性 `title` 为 null; 测完恢复 size reset 与原 density override 308, 无崩溃; 连续 4 轮交替上滑与下滑无崩溃; 下拉刷新可用且指示器在顶栏下方; 滚动条 None 与 Normal 切换与恢复见 R-4 行; 3 键导航切换并恢复后手势导航设置与 overlay 读回基线; 配置变化保状态: 收起态竖屏到横屏到竖屏时标题保持移出 (标题不在界面树), 底栏保持隐藏, 首卡回 [66,66][1014,154]; 系统深浅模式 `cmd uimode night yes` 与 `auto` 切换时标题保持移出, 底栏保持隐藏, 首卡保持 y=66px; locale 切 ar 再清空同样标题移出, 底栏隐藏, `ldrtl` 生效且清空后首卡回 y=66px; 展开对照进出横屏两栏显示, 收起后下滑 330px 两栏回来 (`verify-config-fix.json`); `TopBarSlideTest` 覆盖 `scaleOffsetForHeight` 展开, 完全推出, 半程比例与首次测量夹取; ` RTL: `cmd locale set-app-locales net.imknown.android.forefrontinfo.debug --user 0 --locales ar` 后 `CurrentConfiguration` 为 `ldrtl`, 边栏四项与标题 `LLD Debug` 在右侧 (标题 x 1184..1380 对 LTR 224..420, 标签 x 1447..1569 对 LTR 70..121), 清空 locale 后回左侧; Freeform: 经最近任务列表点应用图标选 `自由窗口` 进入 `mode=freeform`, `dumpsys window` 有 `captionBar` inset (`frame=[50,186][710,312]`, `visible=true`); 应用不额外预留或裁剪, `CaptionBar` 与状态栏一样盖在窗口顶部: 展开态标题 [98,367][389,448], 首卡 `探测模式` y=570px; 上滑 360px 后标题移出界面树, 底栏隐藏, 首卡 `探测模式` 移到 y=220px (进入 `CaptionBar` 下方, 与状态栏边到边行为一致); 再下拉 360px 标题回 [98,367][389,448], 首卡回 y=538px; 浅色主题 `taskDescription` `statusBarColor=ffeeeeee`, 截图 CaptionBar 浅色底配深色图标; 深色主题切 `cmd uimode night yes` 后 `statusBarColor=ff1f1f1f`, 截图深色底配浅色图标 (`caption_light_expanded.png`, `caption_light_collapsed.png`, `caption_dark.png`, `verify-caption-fix.json`); 离开 Freeform 全屏后 `taskDescription` `statusBarColor` 回 `0`, 窗口全屏 1080x1920 无 `captionBar` inset, 状态栏与导航栏边到边保持 (`caption_fullscreen_light.png`); 旋转与深浅与 locale 配置保留回归仍过 (`verify-config-fix.json`). 定稿设计文档已按三轮跨端 review 结论通过负责人确认, 负责人追加要求配置变化保留状态与 Freeform CaptionBar 核对后已按本条落定. 跨端 review v1 修复后复测 (Redmi 22021211RC, Android 14, 基线 size reset 与 density 308, 原始记录 `.agents/temp/2026-12-28-20-12-41-+0800-review-v1-fix-cn/`): 该轮原按 24dp 阈值记录: 底栏 30px 小滑 (< 24dp 约 46px) 标题 [31,115][229,167], 四 tab [110,2326] 等, 首卡 `探测模式` [42,245][1038,297] 全不变, 该 24dp 阈值已按负责人 2026-12-29 决定取消; 100px 上滑后底栏四 tab 不在界面树, 松手回展开后标题 [31,115][229,167] 且底栏仍隐藏 (吸附动画不驱动底栏); 向下 100px 后四 tab 恢复 [110,2326] 等; 连续 3 轮 hide/hide-again/show 均正常且无崩溃 (`verify-review-fix.json`, `bottom_after_snap_hidden_bar.png`); 快速惯性切 tab: 底栏形态 90ms 上滑 1600->1250 紧跟点 `其他` 后标题 [31,115][229,167], 四 tab 可见, `品牌` [42,245][1038,297] (`bottom_fling_tab_fixed.png`); 底栏反向上滑 500->1500 展开后紧跟点 `其他` 同样标题 [31,115][229,167], 四 tab 可见, `品牌` [42,245][1038,297] (`bottom_zero_tab_after`); 边栏形态 1604x2048 density 320 初始标题 [224,116][432,171], 四栏项 [70,252]/[70,388]/[70,524]/[70,660] 不变, 90ms 上滑紧跟点 `其他` 后标题 [224,116][432,171], `品牌` [236,252][1560,307]; 反向 fling 到顶展开后紧跟点 `其他` 标题同为 [224,116][432,171], `品牌` [236,252][1560,307], 四栏项不变 (`verify-more.json`, `rail_initial_fixed.png`, `rail_fling_tab_fixed.png`); 边界与刷新: 顶边界下拉松手标题 [31,115][229,167], 四 tab 与首卡位置不变, 下拉刷新期间 `refresh_during` 与 `refresh_after` 两栏保持展开显示且首卡 [42,245][1038,297] (`refresh_during.png`); 宽窗 1604x2048 density 300 的 Settings 首项 `界面` [233,245][287,283] 滚到底后 [233,90][287,128] 共移 155px, 松手后标题移出界面树且首项停在 y=90 不越界 (`verify-short-list-density.json`); 吸附同步采样: 临时 animator_duration_scale=10 (原值 1.0 已恢复) 下 100px 慢拖松手回展开, 0.81s 与 1.59s 截图模板匹配得标题与首卡同移 -89px 与 -18px, 标题底到首卡顶间距 78px 不变, 最终回 0, 底部四 tab 全程不在界面树 (`anim_expand_0.png`, `anim_expand_1.png`, `anim_expand_end.png`, `capture_snap_images.py`, `verify-snap-images.json`); 220px 拖拽后松手到完全推出, 标题移出, 首卡 `探测模式` [42,12][1038,64] (`anim_collapse_end.png`); 本轮未逐帧采样反向中断与极端快速惯性, 归 task 18 设备矩阵复测; 测完恢复 size reset, density 308 与 animator_duration_scale 1.0, crash_fatal false. 鼠标滚轮空闲吸附 (跨端 review v1 第三档方案 1) 复测 (Redmi, OTG 鼠标, 10 倍系统动画时长已恢复): 顶部下滚 1 格后采样帧 36/37/38 (t=38.30/39.20/40.07s) 首卡相对初始移 -117/-152/-200px, 标题同步从顶部露出到移出, 帧 39 起稳定在首卡 y=42px, 四 tab 全程不在界面树 (空闲 180ms 后吸附至完全收起, 吸附不驱动底栏; `monitor-wheel-manual.json`, `wheel_manual_frames/`); 收起态反向上滚 1 格后采样帧 18/19/20 标题移 -105/-52/-5px, 首卡同向移 -131/-75/-28px, 最终标题回 [31,115][229,167], 首卡 [42,223][1038,275] (触摸超滚余 22px) 且四 tab 恢复 [110,2326] 等 (`monitor-wheel-reverse.json`, `wheel_reverse_frames/`); 当前 APK 触屏回归: 初始标题 [31,115][229,167], 首卡 [42,245][1038,297], 100px 上滑松手回展开标题与首卡复原且底栏保持隐藏, 下拖 120px 四 tab 恢复, 220px 上滑松手完全收起标题移出且首卡 [42,42][1038,94], 下拉 400px 后标题与首卡复原, 90ms 上滑紧跟点 `其他` 后标题 [31,115][229,167], 四 tab 可见, `品牌` [42,245][1038,297] (`wheel-touch-regression.json`); 三次监测结束均恢复 size reset, density 308, animator_duration_scale 1.0, crash false. 鼠标修复复测 (Nexus 5X, Android 14 SDK 34, 1080x1920, 物理 density 420, override density 480, OTG 鼠标; 原始记录同目录 `mouse-drag-fix.json`, `wheel_refresh_synth2_before.png`, `wheel_refresh_synth2_0.png`, `wheel_refresh_synth2_end.png`): 初始标题 [48,191][339,272], 首卡 `探测模式` [66,394][1014,482], 四 tab 在 y=1778..1830; 鼠标左键上拖 100px 松手标题与首卡回原位且底栏保持隐藏, 上拖 400px 松手标题移出, 首卡 `探测模式` 到 [66,0][1014,84], 下拖 400px 标题回 [48,191][339,272] 与首卡 [66,324][1014,412], 四 tab 恢复; 鼠标点 `设置` 切 tab 成功, Settings 鼠标左键上拖后标题移出, `界面` 从 [84,400][170,461] 到 [84,72][170,133]; 触屏上拖/下拖回归通过, 崩溃 0. 滚轮下拉刷新在 Nexus 5X 用指针滚轮 `input mouse scroll --axis VSCROLL` 验证: 列表顶部反向滚 3 格累计 576px 超 480px 阈值, 停 180ms 后触发刷新, `isRefreshing` 由 false 变 true 约 0.38s 后回 false, 指示器出现后自动收起且无悬空圆圈; 反向滚 1 格累计 192px 低于阈值不触发且指示器收起; 列表已下滚后反向滚 3 格只滚回不触发刷新; 三条独立 1 格连续触发累积 576px 并刷新; 同一 `pointerInput` 路径已在物理 OTG 鼠标滚轮空闲吸附阶段确认收到 Scroll 事件. 鼠标左键拖拽下拉刷新复测 (Nexus 5X 同基线; 清包由 `assembleFossDebug testFossDebugUnitTest :base:testDebugUnitTest lintFossDebug` 构建, `BUILD SUCCESSFUL in 4m`, `Lint found no new issues`, 日志 `gradle-mouse-pull-full.log`): 列表顶部 `input mouse swipe` 下拉 600px 累计 596px 超 480px 阈值并触发刷新, 下拉 300px 累计 291.5px 不到阈值不触发且指示器收起, 收起态上拖 400px 后下拖 400px 只回顶累计 0 不误触发; 滚轮反向 3 格累计 576px 仍触发刷新; 进度按与 `PullToRefreshModifierNode` 相同的 0.5 倍率与张力曲线驱动指示器, 松手与手指拖动走同一阈值与隐藏动画. 负责人实机确认 OTG 鼠标反向滚轮 3 格出现 loading, 最终清包鼠标左键下拉刷新与手指拖动效果一致, 暂时未发现问题; 测完恢复屏幕超时原值 1800000. 底栏 0dp 立即响应复测 (23013RK75C, Android 15, 1440x3200, override density 440 即 2.75px/dp, 旧 24dp 阈值 66px; 更新后 debug 包由 `testFossDebugUnitTest assembleFossDebug` 退出 0 构建, 原始记录 `.agents/temp/2026-12-29-09-00-00-+0800-foss-release-install-cn/bottom-bar-0dp.json`): 40px (< 66px) 上滑底栏四 tab 立即不在界面树, 40px 下滑恢复; Home, Others, Prop, Settings 四页各按 40px 上滑/下滑一轮均 4 -> 0 -> 4, Settings 顶项 `界面` 保持 [77,380][155,435] 且松手后可下拉恢复底栏, 标题 `LLD Debug` 在松手吸附后保持 [44,189][329,263], 崩溃缓冲 0 条; `BarVisibilityStateTest` 6 例全绿. FossRelease 复测 (同机, 当前 override density 408, `.agents/temp/2026-12-29-09-00-00-+0800-foss-release-install-cn/bottom-bar-0dp-release-home.json` 与 `bottom-bar-0dp-release.json`): Home 40px 上滑底栏四 tab 立即不在界面树, 40px 下滑恢复; Settings 在该密度下上滑底栏仍显示且顶项 `界面` 位置保持 [72,362][144,413], 崩溃缓冲 0 条. 2026-12-30 鼠标左键拖拽补惯性 (23013RK75C, Android 15, 1440x3200, override density 440; 原始记录 `.agents/temp/2026-12-30-23-22-16-+0800-review-v1-fix-cn/`): 快速惯性代码路径经跨端 review v1 复核 (释放速度加 `scaledMaximumFlingVelocity` 夹取, `Press` 分支先 `cancelMouseFling()` 再处理手指与右键按下, 不取消切 tab 返回与顶栏吸附, `exponentialDecay` 衰减与边界停止) 通过; 已有落盘慢拖 `input mouse swipe 720 2400 720 1800 5000` (600px/5s=120px/s, 低于系统最小 fling 速度) 松手即时与 2s 后界面树完全相同 (`mouse_slow_after_release.xml` 与 `mouse_slow_settled.xml` 哈希一致), 不触发惯性; 无崩溃; `assembleFossDebug` 绿. 跨端 review v2 指出 2026-12-30 抓取缺少同轮松手瞬间对照, 旧快速位移与按下取消 XML 对比已撤回. 2026-12-31 设备无线重连后补同轮录屏证据 (同机 23013RK75C, Android 15 SDK 35, 1440x3200, override density 440, 竖屏, 手势导航, animator_duration_scale 1.0; 原始记录 `.agents/temp/2026-12-31-21-37-28-+0800-mouse-fling-same-round-cn/`): 设备上 `uiautomator dump` 单次耗时超过快速 fling 衰减窗口, 改用设备端 `screenrecord --time-limit 6 --bit-rate 8000000` 同轮录制后按 30fps 抽帧, 用灰度纵向对齐脚本量每帧位移; 无按下对照 `fling_no_press.mp4` 137 帧: `f_060` 到 `f_069` 拖动累计 -1728px, `f_070` 到 `f_086` 松手后继续滚 560px, 每帧位移从 64px 递减到 16px, `f_086` 停稳, `f_087` 到 `f_095` 纵向位移为 0 (`README.md`, `no_press_frames/`, `analysis_no_press.txt`); 按下取消对照 `fling_press_hold.mp4` 122 帧: 快速上滑 0.2s 后用 `input mouse swipe 720 1500 720 1500 1200` 主键原地按住 1.2s, 惯性推进到 `f_074` 累计 -1760px 后停住, `f_075` 到 `f_122` 纵向位移为 0 (`press_frames/`, `analysis_press.txt`, `check_static.py`), 与无按下继续到 -2288px 对照一致; 手指与右键按下走同一 `Press` 分支未单独录屏, 横屏与外接鼠标矩阵仍归 task 18 与 issue #39:49; 测完恢复 animator_duration_scale 1.0, user_rotation=0, accelerometer_rotation=1, size/density 读回基线. |
| R-8 折叠屏截图与 Play 申报 | 待验收 | |
| R-9 大屏列表布局 | 待验收 (原文 `AlertDialog` 指设置页两个选择对话框, 现为 `BasicAlertDialog` 加自建 `Surface` 壳) | task 9 实测 (23013RK75C, Android 15 SDK 35, 物理 1440x3200, 物理 density 560, 基线 override density 420 与 size reset; 原始记录 `.agents/temp/2026-12-29-22-08-26-+0800-task9-grid-cn/`, 测完 `wm size reset` 与 `wm density 420` 读回, 应用滚动条恢复无, 崩溃缓冲 0 条): `MyModelListScreen` 初版换 `LazyVerticalGrid` (后续改瀑布流见下), 列数由 `currentAppWindowLayout()` 取 `GridCells.Fixed` 1/1/2/3, 四周与行列间距统一 12dp (`item_divider_space_horizontal` 与 `vertical`), 保持 `key = it.key`, `contentType = it.type`, `animateItem()` 与清单顺序; 紧凑 548dp (基线 density 420) 1 列, 首卡文字 [58,364], 卡片左缘距窗边 12dp 设计边距 (31.5px), 右缘对称; 中等 802dp (`wm size 1604x2048`, `wm density 320`, 2px/dp) 1 列, 内容上限 640dp 居中于内容槽: 边栏右缘 192px, 网格左 258px, 卡片宽 1232px = 616dp, 文字左 302px 右 1494px; 展开 1024dp (`wm size 2048x2048`, density 320) 2 列, 卡片宽 892px = 446dp, 列间距 24px = 12dp, 首行左卡文字 [236,276] 与右卡 [1152,276], 逐行从左到右与清单顺序一致; 展开 1280dp (`wm size 2560x2048`, density 320) 3 列, 列文字 x = 236/1018/1799, 卡片宽 757px = 378.7dp, 行序为 探测模式/Android 版本/SDK 扩展 等与清单一致; 另测 1600dp (`wm size 3200x2048`, density 320) 验证展开内容区上限 1280dp 并居中: 网格 2560px 居中于内容槽, 内容槽左右各留 224px, 列文字 x = 460/1306/2151; 三张列表页共用实现, 1280dp 下 `其他` 与 `属性` 首行同样 3 列同列位; 滚到底部在紧凑/802/1024/1280dp 均末项完整, 802/1024/1280dp 末行外框距窗底 56px = shell 16dp 系统导航栏 inset + 12dp 设计边距; 滚动条 None 恢复后 Normal 测试期间紧凑/802/1024/1280dp 滚动中均可见, 802dp 上限 640dp 时条在网格右缘 (x 约 1538px), 之后恢复无; 网格化后顶栏底栏收起与恢复、下拉刷新指示器位置复核通过 (详见 R-4 行); 焦点: 1024dp 2 列 Tab 到第三卡 `SDK 扩展` [216,646][1108,860], 切 1280dp 3 列 (配置变化重建 Activity) 后焦点回到同一 key 卡片 [1779,290][2536,504], 首卡 `探测模式` [216,256][1108,394] 切 3 列后回 [216,290][974,428], 焦点在边栏 `首页` 时 1280->1024dp 保持边栏 [0,192][192,320] 不被抢回; 新用 API 经 foundation 1.13.1 与 ui 1.13.1 源码只读核对无实验注解 (`LazyVerticalGrid`, `GridCells`, `LazyGridScope.items`, `rememberLazyGridState`, `LazyGridItemScope.animateItem`, `LazyGridState.scrollIndicatorState`, `FocusRequester`, `Modifier.focusRequester`, `Modifier.onFocusChanged`, `Dp.isFinite`); `MyModelListContentPreview` 三档浅色与深色与 `MyModelCardPreview` 编译无报错, `MyModelCardPreview` 按同一 D2 内容上限与列数算出单格宽度封顶; analyze-file 与 Kotlin LSP 按负责人长期许可跳过; Gradle `assembleFossDebug`, `testFossDebugUnitTest`, `:base:testDebugUnitTest`, `lintFossDebug` 全绿 (`Lint found 1 hint`, 基线内 7 warning 过滤); `LazyColumn` 在 `MyModelListScreen.kt` 零命中. 后续负责人反馈行对齐网格在卡片高度不同时短卡下方空隙过大, 按 D4 改 `LazyVerticalStaggeredGrid` 瀑布流 (`StaggeredGridCells.Fixed` 1/1/2/3 列, `verticalItemSpacing` 与 `horizontalArrangement.spacedBy` 均 12dp, `key`/`contentType`/`animateItem()`/`FocusRequester` 保持): 在 23013RK75C (Android 15 SDK 35, 物理 1440x3200, 物理 density 560, 默认 density 560 无 override; 临时 `wm density 320` 配合 `wm size 1604x2048`, `2048x2048`, `2560x2048`, `3200x2048`; 测完 `wm size reset` 与 `wm density reset` 读回 `1440x3200`/`560`) 实测: 802dp 1 列文字 [302,276][1494,331]; 1024dp 2 列 `探测模式` [236,276] 与 `Android 版本` [1152,276] 同顶, `SDK 扩展` [236,438] 填入左列最短位; 1280dp 3 列顶行 x=236/1018/1799, `Android 构建 id` 填入左列 y=472, `Android 安全补丁等级` 填入右列 y=548, 截图短卡下方不再留行对齐大空隙; 1600dp 3 列仍按 1280dp 上限居中 (x=460/1306/2151); 1024dp 聚焦首卡 [216,256][1108,394] 切 1280dp 后仍在同 key 首卡 [216,290][974,428]; 1280dp 8 次上滑到底末卡 `WebView 版本` 文本至 y=1972 未裁切; 新 API 只读核对 foundation 1.13.1 无实验注解 (`LazyVerticalStaggeredGrid`, `StaggeredGridCells.Fixed`, `LazyStaggeredGridState`, `LazyStaggeredGridScope.items`, `LazyStaggeredGridItemScope.animateItem`, `scrollIndicatorState`); `MyModelListContentPreview` 与 `MyModelCardPreview` 三档浅色与深色编译无报错; Gradle `assembleFossDebug`, `testFossDebugUnitTest`, `:base:testDebugUnitTest`, `lintFossDebug` 全绿 (`Lint found 1 hint`, 基线内 7 warning 过滤); 原始记录 `.agents/temp/2026-12-29-22-08-26-+0800-task9-grid-cn/` 的 `waterfall_*.png` 与 `ui_waterfall_*.xml`. task 10 实测 (同机 23013RK75C, Android 15 SDK 35, 物理 1440x3200, 物理 density 560, 基线 override density 440; 展开宽度用临时 `wm size 2560x2048` 加 `wm density 320` 造 1280dp 窗口, 测完 `wm size reset` 与 `wm density 440` 读回 `1440x3200`/`440`, 崩溃缓冲 0 条; 原始记录 `.agents/temp/2026-12-31-22-13-55-+0800-adaptive-layout-settings-width-cn/`): 设置页外层 `Box` 铺满内容槽底色, `LazyColumn` 按 `AppWidthClass` 的 `settingsMaxWidth` 在 Medium 与 Expanded 加 `widthIn(max = 840dp)` 并在 `TopCenter` 居中, 分组跟随外层; 1280dp 内容槽 `[192,0][2560,2048]` (边栏右缘 x=192), 设置列宽 1680px = 840dp 居中于 x=536..2216, 分组与选择/开关/链接行 x=560..2192 宽 1632px = 816dp (两侧 12dp 内容边距), 距内容槽左右各 368px, 未铺满 1184dp 整宽; 紧凑 523.6dp 基线分组 `[33,457][1407,656]` 两侧距窗边 33px = 12dp, 不设限照旧铺满; 主题选择对话框窗口 `[720,765][1840,1389]` 宽 1120px = 560dp 居中于 2560px 窗, 滚动条选择对话框 `[720,813][1840,1341]` 同样 1120px = 560dp, 两个都未铺满; M3 1.5.0 的 `BasicAlertDialog` 自带 `sizeIn(minWidth = 280.dp, maxWidth = 560.dp)` 上限 (`DialogMaxWidth = 560.dp`), 应用侧 `modifier = Modifier.widthIn(max = 560.dp)` 与后来提成的 `CHOICE_DIALOG_MAX_WIDTH` 只是同值镜像, 未做去掉它的对照, 也未用 `usePlatformDefaultWidth = false` 退路; 两对话框均只打开后点取消, 设置偏好未改; `SettingsContentPreview` 三档浅色与深色编译无报错; Gradle 四件套全绿 (`Lint found 1 hint`, 0 errors, 0 warnings, 该 hint 为 `MyModelListScreen.kt:261` 既有); 原始记录 `ui_settings_1280.xml`, `ui_theme_dialog_1280.xml`, `ui_scrollbar_dialog_1280.xml`, `ui_settings_compact.xml` 与三张展开截图, 截图不入库. task 10.1 实测 (同机 23013RK75C, Android 15 SDK 35, 物理 1440x3200, 物理 density 560, 基线 override density 440; 展开宽度临时 `wm size 2560x2048` 加 `wm density 320`, 测完 `wm size reset` 与 `wm density 440` 读回 `1440x3200`/`440`, 崩溃缓冲 0 条; 原始记录 `.agents/temp/2026-12-31-22-44-47-+0800-choice-dialog-ripple-cn/`): `SettingsChoiceDialog` 改用 `BasicAlertDialog` 加自建 `Surface` 壳, 560dp 上限提成 `CHOICE_DIALOG_MAX_WIDTH` 常量 (与 M3 自带的 560dp 上限同值镜像); 改前紧凑基线为 task 10 目录下的 `ui_now.xml`; 紧凑 523.6dp 滚动条对话框窗口 `[115,1283][1325,2011]` 与改前同框同尺寸, 标题 `[181,1349][511,1437]`, 选项文字 `[281,1520][320,1575]` 与 `[281,1653][359,1708]`, 取消按钮 `[1099,1813][1259,1945]` 与改前一致, 选项行边界从旧 `[181..1259]` 扩到全对话框宽 `[115..1325]`; 在左边缘 x=130,y=1680 长按 0.8s 截图 `ripple_fullbleed_compact.png` 显示水波纹贴满对话框左右边框且内容位置不变, 松手后偏好仍为 1; 主题对话框紧凑窗口 `[115,1216][1325,2077]` 标题 `[181,1282][313,1370]`, 三个选项行 `[115,1414..1813]` 全宽, 取消按钮 `[1099,1879][1259,2011]`, 配色与改前一致 (`theme_dialog_compact.png`); 展开 1280dp 滚动条对话框窗口 `[720,813][1840,1341]` 宽 1120px = 560dp 与改前同框, 标题 `[768,861][1008,925]`, 选项文字 `[840,985][869,1025]` 与 `[840,1081][898,1121]`, 取消按钮 `[1676,1197][1792,1293]` 均一致, 选项行从旧 `[768..1792]` 扩到全宽 `[720..1840]`, 在左边缘 x=730,y=1101 长按截图 `ripple_fullbleed_1280.png` 水波纹同样贴边; `SettingsContentPreview` 三档浅色与深色编译无报错; Gradle 四件套全绿 (`BUILD SUCCESSFUL in 3m 1s`, `Lint found 1 hint`, 0 errors, 0 warnings, hint 为 `MyModelListScreen.kt:261` 既有); 截图不入库. review v1 修复 (task 10.1 选项列补 `weight(1f, fill = false)` 与旧 `AlertDialog` 文字槽同款保底, D5 退路句与 task 10 目标句同步修正库自带上限的归因, `2-design.md:160` 与覆盖映射已补): 补跑 Gradle 四件套全绿 (`BUILD SUCCESSFUL in 5m 18s`, `Lint found 1 hint`, 0 errors, 0 warnings); 修复时设备已断连, 常规字号坐标未重测; task 10 与 task 10.1 新用的 `BasicAlertDialog`, `AlertDialogDefaults`, `Surface` 与 `Modifier.widthIn` 已核 M3 1.5.0 与 Compose 源码无实验注解; task 9, 10, 10.1 的 analyze-file 与 Kotlin LSP 按负责人长期许可跳过. |
| R-10 悬停态, 焦点指示与键盘导航 | 待验收 | task 11 实测 (23013RK75C, Android 15 SDK 35, 1440x3200, override density 440, 竖屏紧凑底栏, adb 无线连接; 原始记录 `.agents/temp/2027-01-01-11-27-40-+0800-adaptive-layout-hover-focus-cn/`): 新建 `ui/base/adaptive/InteractionStates.kt` 提供共用 `Modifier.interactionStates(interactionSource, shape)`, 从组件自己的 `interactionSource` 收集焦点态, 焦点时用 `drawOutline` 在组件形状内画 2dp `primary` 描边, 只绘制不改布局, 48dp 触摸目标不变; 套到 `MyModelCard`, `SettingsChoiceRow`, 设置页链接行, 版本行与 `SettingsSwitchRow` (各组件共享同一 `MutableInteractionSource`). 核对 material3 1.5.0 源码: `MaterialTheme` 默认 `LocalIndication = ripple()`, ripple 已画 8% 悬停层与 10% 焦点层, 颜色取 `LocalContentColor` (`onSurface`), Card(onClick), ListItem(onClick), selectable, toggleable 均发 HoverInteraction 与 FocusInteraction; 共用 modifier 因此只补 2dp 焦点描边, 不另画悬停层, 避免叠成双层; 导航项 `ShortNavigationBarItem` 与 `WideNavigationRailItem` 经内部 `NavigationItem` 的 `IndicatorRipple` 自带状态层, 不加装饰. 深色 (`cmd uimode night yes` 读回 yes): Tab 焦点环在首卡与设置页主题, 滚动条, 允许网络数据开关, 第二开关, 各链接与版本行逐项可见 (`focus1.png`, `settings_focus1.png` 至 `settings_focus10.png`); 鼠标源指针事件 (`adb shell input mouse scroll` 发 `SOURCE_MOUSE` 事件) 悬停首卡与主题行, 开关行, 链接行, 像素由 52,58,60 变 65,71,73, 与单层 8% `onSurface` 理论值一致 (`home_after_mouse_scroll.png`, `settings_after_hover.png`, `light_switch_hover.png`). 浅色 (`cmd uimode night no`, 测完恢复 `cmd uimode night yes` 读回 yes): 首卡与主题行焦点环可见 (`light_home_focus1.png`, `light_settings_focus1.png`); 悬停首卡, 主题行, 开关行与链接行像素由 245,250,253 变 228,232,235, 同为单层 8% (`light_home_hover.png`, `light_settings_hover.png`, `light_link_hover.png`). 以上鼠标悬停由 adb 鼠标源事件触发, 未接实体 OTG 鼠标; 实体外接键鼠矩阵归 task 18. 现有四份三档浅深预览编译无报错; 新用 `collectIsFocusedAsState`, `Modifier.drawWithContent`, `Path.addRoundRect`/`addRect`/`addPath`, `clipPath`, `drawOutline`, `Outline` 已对 foundation 1.13.1 与 ui 1.13.1 源码核对无实验注解; analyze-file 与 Kotlin LSP 按负责人长期许可跳过; Gradle 四件套全绿 (`BUILD SUCCESSFUL in 3m 44s`, `Lint found 1 hint`, 为 `MyModelListScreen.kt:261` 既有 `AutoboxingStateCreation`, 0 errors, 0 warnings). review v1 修复后复测 (同机, 同基线; 原始记录在同目录 `fix_dark_*.png`, `fix_light_*.png`): 按跨端 review v1 发现修正: 设置 `ListItem` 行的焦点描边形状改用 `ListItemDefaults.shapes().focusedShape` (16dp), 开关行加 `.clip(MaterialTheme.shapes.medium)` 让状态层与水波纹跟描边同为 12dp 圆角; `2-design.md` D8 与待学习第 6 条同步库悬停/焦点状态层核对结果. Gradle 四件套重跑全绿 (`BUILD SUCCESSFUL in 2m 20s`, `Lint found 1 hint`, 既有 `MyModelListScreen.kt:261`); 安装后深色设置页 Tab 走主题, 滚动条, 两个开关 (`fix_dark_settings_focus1.png` 至 `fix_dark_settings_focus4.png`) 与浅色设置页 Tab 走主题, 滚动条, 两个开关, 翻译链接, 版本行 (`fix_light_settings_focus1.png` 至 `fix_light_settings_focus4.png`, `fix_light_settings_focus9.png`, `fix_light_settings_focus10.png`), 焦点环形状与组件一致; 浅色底栏 Tab 到 `其他` 导航项时指示器内可见库焦点状态层 (`fix_light_settings_focus12.png`), 底栏与边栏导航项聚焦矩阵归 task 12/18; 浅色开关行悬停像素 `(228,232,235)` 仍为单层 8% (`fix_light_switch_hover.png`). 测完恢复 `cmd uimode night yes` 读回 yes. 按跨端 review v1 第三档发现, 负责人定候选 1: 设置选择对话框选项行套 2dp `primary` 焦点描边 (`RectangleShape`), 取消按钮维持库默认焦点状态层; 深色与浅色各 Tab 选项行首尾与取消按钮核对 (`fix_dark_dialog_open.png`, `fix_dark_dialog_focus1.png` 至 `fix_dark_dialog_focus4.png`, `fix_light_dialog_open.png`, `fix_light_dialog_focus1.png` 至 `fix_light_dialog_focus4.png`), 描边贴合对话框左右裁边, 浅色与深色都可见; Gradle 四件套重跑全绿 (`BUILD SUCCESSFUL in 2m 6s`, `Lint found 1 hint`, 既有 `MyModelListScreen.kt:261`); 测完恢复 `cmd uimode night yes` 读回 yes. task 12 实测 (23013RK75C, Android 15 SDK 35, 1440x3200, override density 440 即 2.75px/dp, 竖屏, 手势导航, 深色模式, 原始记录 `.agents/temp/2027-01-01-14-58-00-+0800-adaptive-layout-keyboard-cn/`): `MyModelListScreen.kt` 在列表容器挂 `Modifier.onKeyEvent`, 卡片有焦点时上下键按清单顺序移到上一张或下一张卡片, 目标不在上下 contentPadding 之间的内容区时先滚到完全可见再接管焦点, 越界交给默认焦点搜索; 换列数恢复卡片的 `FocusRequester` 改为逐帧重试直到卡片连续两帧保持焦点, 并加非保存的 `activeCardKey` 区分真实焦点与保存的 key (修复前 1024dp 与 802dp 互切时新窗口初始焦点晚几帧落到导航项 首页导致卡片焦点丢失). `SettingsScreen.kt` 的 `SettingsChoiceDialog` 在 `BasicAlertDialog` 的 modifier 上挂 `onPreviewKeyEvent`, `Key.Escape` 的 KeyDown 调 `onDismiss` 并消费 KeyDown 与 KeyUp. 导航项与设置行库默认可聚焦, `AppRoot.kt` 与 `MyModelCard.kt` 未改. 实机: 启动初始焦点 首页, Tab 依次走 其他, 属性, 设置, 首卡 探测模式, Shift+Tab 逆序; 底栏右方向键三次 首页 -> 其他 -> 属性 -> 设置, 左方向键反向; 焦点在设置导航项按 DPAD_CENTER 选中设置; 设置页 Tab 十次走完 主题, 滚动条模式, 允许网络数据, 优先按包名排序, 应用商店页, 源码, 隐私政策, 协议, 翻译行, 版本十行, Shift+Tab 与上下键逐行移动; 首页卡片 Down 24 次按清单顺序从 探测模式 走到 过时 targetSdkVersion 系统程序, 滚动过的焦点卡片外框底边均为 y=2947px 在底栏上沿 2980px 上方 12dp 留白处无遮挡, 第 25 次 Down 离开列表到导航项 其他; Up 8 次逆序回 探测模式 且焦点框回 `[33,347][1407,537]`; 主题对话框打开焦点在首项 跟随系统, 上下键在三个单选项间移动, Tab 经 总是深色, 取消 回到 跟随系统 全程留在对话框内, Esc 后对话框节点消失焦点回 主题 行 `[33,457][1407,656]` 选中 tab 仍为 设置; 滚动条模式对话框打开焦点在 无, 上下键在 无 与 普通 间移动, Tab 经 取消 循环, Esc 后回 滚动条模式 行 `[33,660][1407,859]`, 前后偏好 `interface_scroll_bar_key=1` 与 `interface_themes_key=-1` 未改; 卡片焦点在 `wm size 2560x2048` / `2048x2048` / `1604x2048` 加 `wm density 320` 的 1280/1024/802dp 间跨 1200dp 与 840dp 断点往返 8 次 (含 802 -> 1024 -> 1280 -> 1024 -> 802 -> 1280 与 1280 -> 802 -> 1024 -> 802) 均回到同一 key 的 SDK 扩展 卡片, 框位依次 `[282,808][1514,1022]`, `[216,418][1108,632]`, `[1779,290][2536,504]`; 802dp 边栏形态 Tab 顺序为 首页, 其他, 属性, 设置 与卡片, 边栏上下键四项往返, DPAD_CENTER 选中设置后 Tab 到设置页 主题 与 滚动条模式; 测完 `wm size reset` 与 `wm density 440`, 偏好未改, crash buffer 0 条; 新用 API `Modifier.onKeyEvent`, `Modifier.onPreviewKeyEvent`, `Key.Escape`, `Key.DirectionUp`, `Key.DirectionDown`, `KeyEvent.key`, `KeyEvent.type`, `ScrollableState.animateScrollBy`, `LazyStaggeredGridState.animateScrollToItem`, `LazyStaggeredGridLayoutInfo.viewportEndOffset` 与 `afterContentPadding` 已对 Compose ui 1.13.1 与 foundation 1.13.1 源码核对无实验注解; 四份三档浅色与深色预览编译无报错; analyze-file 与 Kotlin LSP 按负责人长期许可跳过; Gradle 四件套全绿 (`BUILD SUCCESSFUL in 5m 19s`, `Lint found 1 hint`, 0 errors, 0 warnings, hint 为 `MyModelListScreen.kt:271` 既有 `AutoboxingStateCreation`). 新用 API 补充核对: `LazyStaggeredGridLayoutInfo.visibleItemsInfo`, `LazyStaggeredGridItemInfo.offset` 与 `size` 已对 foundation 1.13.1 源码核对无实验注解. review v1 修复后复测 (同机, Android 15 SDK 35; 原始记录 `.agents/temp/2027-01-01-14-58-00-+0800-adaptive-layout-keyboard-cn/`): 按负责人决定 `MyModelListScreen.kt` 的 `cardKeyHandler` 只在单列接管, `columnCount != 1` 时返回 false 交回 Compose 默认二维焦点搜索, `2-design.md` D9 方向键细则同步; 紧凑单列回归 (1440x3200, density 440) Tab 4 次到 探测模式 `[33,347][1407,537]`, Down 3 次到 Android 版本, SDK 扩展, Android 构建 id, Up 2 次返 SDK 扩展, Android 版本; 1024dp 2 列 (`wm size 2048x2048`, density 320; 按键为 adb `input keyevent` 注入) Tab 到卡片后由 探测模式 起 Down 17 次到 WebView 版本, 底部焦点卡外框底边贴窗口底边 y=2048 (边栏形态无底栏, 未留底部 28dp 内容边距, 即系统导航栏 inset 16dp 加 12dp 留白, 负责人接受此默认二维行为), 再 Down 保持, Left 到 内建供应商 NDK 状态 `[216,1865][1108,2003]`, Up 回 动态系统更新 (DSU) 状态 `[216,1703][1108,1841]`; 1280dp 3 列 (`wm size 2560x2048`, density 320; 按键为 adb `input keyevent` 注入) Tab 到 探测模式 `[216,290][974,428]` 与 Android 版本 `[998,290][1755,656]`, Down 6 次经 供应商安全补丁等级, Linux 内核版本, Project Mainline 模块版本, ADB 调试状态, SELinux 状态 到 过时 targetSdkVersion 系统程序 `[998,1834][1755,2048]`, 再 Down 保持, Up 6 次回 Android 版本 `[998,207][1755,573]`; 测完 `wm size reset` 与 `wm density 440` 读回. 按键来源说明: 本 task 初测 (Tab, Shift+Tab, 方向键, Enter, Esc) 全部由 adb `input keyevent` 注入, 未接实体外接键盘; review v1 补外接 HID 键盘路径复测 (同机 Android 15 SDK 35, 1440x3200, density 440, 竖屏紧凑底栏; 原始记录 `hkb_*.xml`; OTG 接 Dell KB216 Wired Keyboard, `dumpsys input` 显示 Device 13 IsExternal=true, KeyboardType=2; adb shell 写 `/dev/input/event10` 被拒绝, 自动按键由 `/dev/uhid` 创建的 HID 键盘 `LLD Review HID Keyboard` (Device 17, IsExternal=true, KeyboardType=2, Sources=KEYBOARD) 经内核 HID 与 InputReader 注入, 未用 adb `input keyevent`): Tab 4 次 首页 -> 其他 -> 属性 -> 设置 -> 首卡 探测模式 `[33,347][1407,537]`, Shift+Tab 4 次逆序回 设置, 属性, 其他, 首页; 底栏 首页 右方向键 3 次到 其他, 属性, 设置, 左方向键 3 次逆序回 首页, Enter 在 设置 导航项选中设置页; 设置页 Tab 10 次依次 主题, 滚动条模式, 允许网络数据, 优先按包名排序, 应用商店页, 源码, 隐私政策, 协议, 翻译行, 版本, Shift+Tab 3 次返 翻译行, 协议, 隐私政策, Up/Down 在 源码 与 隐私政策 间移动; 主题对话框 Enter 打开焦点在 跟随系统, Down/Up 在 跟随系统, 总是浅色, 总是深色 间移动, Tab 4 次经 总是深色, 取消, 跟随系统, 总是浅色 不离开对话框, Esc 后焦点回 主题 行 `[33,457][1407,656]`; 滚动条模式对话框 Enter 打开焦点在 无, Down 到 普通, Up 回 无, Tab 2 次经 普通 到 取消, Esc 后回 滚动条模式 行 `[33,660][1407,859]`, 前后偏好 `interface_scroll_bar_key=1`, `interface_themes_key=-1`, `about_allow_network_data_key=false` 未改; 首页卡片 Tab 进首卡后 Down 24 次按清单顺序到 过时 targetSdkVersion 系统程序 `[33,2653][1407,2947]`, 滚动过的焦点卡底边均 2947 无遮挡, 第 25 次 Down 离开列表到导航项 其他, 先 Down 8 次到 A/B 无缝升级状态再 Up 8 次原路回 探测模式 `[33,347][1407,537]`; HID 键盘在 1024dp 2 列 Tab 到 Android 版本 `[1132,256][2024,622]`, Down 5 次经 Android 构建 id, Linux 内核版本, 动态分区状态, GSI 兼容性 到 Project Mainline 模块版本 `[1132,1787][2024,2048]`, Up 1 次返 内建供应商 NDK 状态 `[216,1748][1108,1886]`; 1280dp 3 列 Tab 到 探测模式 `[216,290][974,428]`, Down 7 次经 Android 构建 id, System-as-root 状态, Project Treble 状态, 动态系统更新 (DSU) 状态, APEX 状态, ADB 验证状态 到 内建 Toybox 版本 `[216,1758][974,2048]`, Up 1 次返 ADB 验证状态 `[216,1596][974,1734]`; 测完 `wm size reset` 与 `wm density 440`, 偏好未改, crash buffer 0 条. |
| R-11 常用操作键盘快捷键 | 待验收 | task 12: 列表卡片上下键移动与两个选择对话框 Esc 已落地, 卡片上下键按清单顺序移动与滚到可见的证据见 R-10 行 task 12 段. task 13: 卡片 Title 与 Content 的纯格式辅助 `ModelClipboard.formatText` 已落地, 证据见 R-12 行 task 13 段. 其余快捷键接线归 task 14, task 15, task 17. task 14: 列表页 `cardKeyHandler` 在方向键分支前处理 `KeyDown` 且 `isCtrlPressed` 且 `Key.C` 且未带 Shift/Alt/Meta, 焦点卡片存在时按 `ModelClipboard.formatText(title, detail)` 写入剪贴板, 无焦点卡片时不动作不消费; 实机 (23013RK75C, Android 15 SDK 35, 物理 1440x3200, 基线 override density 440 即 2.75px/dp, 深色, 手势导航; 原始记录 `.agents/temp/2027-01-01-20-21-00-+0800-adaptive-layout-copy-menu-cn/`): 紧凑单列 Tab 聚焦首卡后 `input keycombination KEYCODE_CTRL_LEFT KEYCODE_C` 剪贴板得 `探测模式\n离线（2026-12-18 22:15 +0800）`, 焦点在卡2 得 `Android 版本\n我的：15, Vanilla Ice Cream（API 35）...`; 焦点在底栏 `首页` 时 Ctrl+C 剪贴板不变; 焦点卡1 时 Ctrl+Shift+C 与 Ctrl+Alt+C 剪贴板不变 (仍为 `file.encoding\nUTF-8`), 纯 Ctrl+C 得 `android.icu.cldr.version\n45.0`; 焦点卡4 右键开菜单按 Esc 关闭后焦点回卡4 `[33,1432][1407,2090]`, 紧接 Ctrl+C 得 `Android 构建 id\n我的：AQ3A.250226.002\n我的系统：AQ3A.250226.002\n我的供应商：SKQ1.230401.001\n我的 ODM：**未填写**\n\n最新稳定：2026-12-05\nCP4A.261205.008.B2（Canada）\nCP4A.261205.008.B3（Global）\nCP4A.261205.008.B4（Global）\nCP4A.261205.008.A2（Canada）`, 与卡片 Title + Content 一致; 1024dp 2 列 (`wm size 2048x2048` 加 `wm density 320`) 其他页焦点首卡 `品牌` 得 `品牌\nRedmi`, 1280dp 3 列 (`wm size 2560x2048` 加 `wm density 320`) 焦点第二卡 `制造商` 得 `制造商\nXiaomi`; 测完 `wm size reset` 与 `wm density 440` 读回 `1440x3200`/`440`; 其余快捷键接线归 task 15, task 17. |
| R-12 右键上下文菜单与条目复制 | 待验收 | task 13: `ui/base/list/ModelClipboard.kt` 的 `ModelClipboard.formatText(title, detail)` 纯格式辅助落地, 标题加内容用单个换行连接, 内容为空只留标题, 多行内容原样保留, 不含 Compose 与剪贴板调用; `ModelClipboardTest` 4 例全绿 (`title and detail join with a single newline`, `multiline detail keeps its own line breaks`, `empty detail leaves only the title`, `whitespace-only detail is kept as it is`); 全仓 `app` 代码 grep `ModelClipboard` 只在 `ModelClipboard.kt` 与测试里有定义与引用; Gradle 四件套全绿 (`BUILD SUCCESSFUL in 3m 43s`, `:base:testDebugUnitTest` 为 UP-TO-DATE, `Lint found 1 hint` 为 `MyModelListScreen.kt:271` 既有 `AutoboxingStateCreation`, 0 errors, 0 warnings), analyze-file 与 Kotlin LSP 按负责人长期许可跳过. review v1 修复: 注释去掉裸编号 D12 并写明只有零长度算空, 空白与多行原样保留, 单测补 `whitespace-only detail is kept as it is`, 重跑四件套全绿 (`BUILD SUCCESSFUL in 4m 2s`, `:base:testDebugUnitTest` 为 UP-TO-DATE, lint 报告 UP-TO-DATE 同前, `ModelClipboardTest` 4 例全绿); 菜单触发与剪贴板写入归 task 14. task 14: `MyModelCard.kt` 用外层 `Box` 包 `Card(onClick = {})` 作 `DropdownMenu` 锚点并保留原波纹与焦点语义, 调用方 modifier 仍挂 `Box`; 不消费主键与触摸移动的指针观察在 `PointerEventPass.Initial` 读事件: 次键按下在指针局部坐标开菜单, 触摸或触控笔按住至系统长按超时在按下点开菜单, 鼠标主键按下不参与长按计时, 早释放或移动超 touchSlop 或第二根手指按下取消; 语义补 `onLongClick(label = 复制)`; 菜单只有 `action_copy` 一项 (四份 `ui/base/list/res/values*/strings.xml`: en `Copy`, zh-rCN `复制`, zh-rTW `複製`, fr-rFR `Copier`), 复制走 `ClipboardManager.setPrimaryClip(ClipData.newPlainText(app_name, ModelClipboard.formatText(title, detail)))`; 指针触发的菜单偏移按 `DpOffset(pointerX, pointerY - 卡片高度)` 传给 `DropdownMenu`, 库按锚点左下再叠加偏移, 让菜单在按住点或鼠标指针处展开; RTL 下偏移 x 改传距卡片右缘的距离, 由库的 RTL 镜像让菜单右缘对齐指针; 竖向偏移用 `onGloballyPositioned` 记锚点底边与 `onSizeChanged` 量菜单高度, 按 `View.getWindowVisibleDisplayFrame` 高度与库的 48dp 竖向边距夹住, 指针靠近窗口顶边或底边时保留下方候选, 菜单留在指针附近能放下的位置, 左右贴边仍由库按窗口边界调整; 锚点底边平时写入普通持有对象, 只在菜单展开时同步到快照状态, 列表滚动与顶栏动画不触发卡片重组; 菜单高度未量到时不调用 `View.getWindowVisibleDisplayFrame`; 次键按下先 `consume()` 避免库把次键当普通点击, 长按只对 `PointerType.Mouse` 以外的触摸与触控笔生效, 长按计时在第二根手指按下时取消, `openMenuAt` 已展开时不重复覆盖偏移与焦点恢复标记; 打开菜单时记录卡片当时是否持有键盘焦点, 关闭后只在原来有焦点时通过 `LocalWindowInfo.isWindowFocused` 等主窗口取回焦点再 `FocusRequester.requestFocus()` 回该卡片, 触摸模式下普通请求被拒时先用 `LocalView.requestFocusFromTouch()` 取回 View 焦点再请求卡片焦点; 没有焦点的卡片被点外部关闭时不抢焦点, 不留焦点描边; 点菜单项复制关闭菜单, 焦点恢复与关闭菜单共用同一 `restoreFocusAfterMenu` 规则, 未聚焦卡片不抢焦点; 无障碍语义 `onLongClick(label=复制)` 提供长按动作入口, TalkBack 双击并按住落盘 XML 显示菜单落在触点, 与指针长按同路径; 新增 `MyModelCardMenuOpenPreview` (`previewMenuExpanded = true`, 紧凑浅色与深色) 展示菜单打开态, 编译无报错. 新用 API (`DropdownMenu`, `DropdownMenuItem`, `pointerInput`, `awaitPointerEventScope`, `PointerEventPass.Initial`, `PointerEventType.Press`, `PointerButtons.isSecondaryPressed`, `PointerType.Mouse`, `changedToDownIgnoreConsumed`, `withTimeoutOrNull`, `semantics.onLongClick`, `FocusRequester`, `Modifier.focusRequester`, `LocalView`, `LocalWindowInfo.isWindowFocused`, `View.requestFocusFromTouch`, `View.getWindowVisibleDisplayFrame`, `LocalLayoutDirection`, `LayoutDirection`, `PointerInputChange.consume`, `KeyEvent.isCtrlPressed`, `KeyEvent.isShiftPressed`, `KeyEvent.isAltPressed`, `KeyEvent.isMetaPressed`, `Key.C`, `ContextCompat.getSystemService`, `mutableIntStateOf`, `onGloballyPositioned`, `positionInWindow`, `onSizeChanged`) 已对 material3 1.5.0, foundation 1.13.1 与 ui 1.13.1 源码核对无实验注解; 四份三档浅色与深色预览与菜单打开态预览编译无报错; analyze-file 与 Kotlin LSP 按负责人长期许可跳过; Gradle 四件套 (`assembleFossDebug testFossDebugUnitTest :base:testDebugUnitTest lintFossDebug`) 全绿 (`BUILD SUCCESSFUL in 4m 57s`, `:base:testDebugUnitTest` 为 UP-TO-DATE, `ModelClipboardTest` 4 例全绿, lint `0 errors, 0 warnings, 1 hint` 为既有 `MyModelListScreen.kt:277` `AutoboxingStateCreation` 加 7 条 baseline 过滤). 实机 (23013RK75C, Android 15 SDK 35, 物理 1440x3200, 物理 density 560, 基线 override density 440 即 2.75px/dp, 竖屏, 深色, 手势导航, 无线 adb; 原始记录 `.agents/temp/2027-01-01-20-21-00-+0800-adaptive-layout-copy-menu-cn/`): 触屏按住 600ms (长于系统长按超时) 开菜单, 单击不弹; Home 卡1 `[33,347][1407,537]` 长按点 (720,440), 菜单项 clickable `[720,462][1028,594]` 宽 308px = 112dp 小于卡片宽 1374px = 500dp, 菜单左上 `(720,440)` 与按住点重合 (`shot_fixpos_touch_menu.png`); 卡片右边缘长按 (1350,440) 时菜单项夹到 `[1132,462][1440,594]` 仍在窗内; 贴底长按复测: 最后一张卡 `性能等级` `[33,2777][1407,2967]` 靠底边 `(720,2920)` 长按, 夹取前菜单根 `[720,2554][1028,2730]` 跳到卡片上方 (`ui_d1_current.xml`, `shot_d1_current.png`), 夹取后菜单根 `[720,2709][1028,2885]`, 复制项文字 `[753,2770][831,2825]`, 菜单底边距手指 35px 并留在卡片附近 (`ui_d1_fixed2.xml`, `shot_d1_fixed2.png`); 非贴底 `(720,440)` 复测菜单根仍 `[720,440][1028,616]`, 复制项文字 `[720,462][1028,594]` (`ui_d1_fixed_mid.xml`); N1 修复后复测贴底与中上位置及滚动后长按落点不变 (`ui_n1_bottom.xml`, `ui_n1_mid.xml`, `ui_n1_after_scroll_menu.xml`); 点 `复制` 后菜单关闭, 剪贴板 `探测模式\n离线（2026-12-18 22:15 +0800）`, label `LLD Debug`; 其他页首卡 `品牌`/`Redmi` 同法得 `品牌\nRedmi`; 鼠标: 自编 aarch64 `uhidmouse` 经 `/dev/uhid` 注入 HID 鼠标 (`dumpsys input` Device 44 `LLD Review HID Mouse`, IsExternal=true), 光标 `(722,1601)` 在 Home 卡4 `[33,1432][1407,2090]` 上按次键 (bit 0x2) 开菜单 (次键 `consume()` 后复测照常打开), 菜单项 `[722,1624][1030,1756]` 宽 112dp, 菜单左上 `(722,1602)` 与指针重合 (`shot_fixpos_rc_menu.png`); review v1 修复后 HID 鼠标复测右键仍开菜单, 复制项文字 `[757,1661][835,1716]` (`ui_d3_rc.xml`), 左键单击不弹菜单 (`ui_d3_lc.xml`), 鼠标左键长按由 `PointerType.Mouse` 过滤只做代码核对, 点复制得 `Android 构建 id\n我的：AQ3A.250226.002...`; 菜单打开时 `mCurrentFocus` 为 `弹出式窗口`, 卡4 聚焦时右键开菜单再按 `KEYCODE_ESCAPE` 后回 MainActivity, 菜单节点消失, uiautomator focused 回卡4 `[33,1432][1407,2090]`, 紧接 Ctrl+C 成功复制卡4 文本; 未聚焦时触屏长按卡1 后点卡2 `(720,800)` 或右键开菜单后点卡2, 菜单均关闭且 uiautomator focused 为空, 截图卡1 无焦点描边 (`shot_fixpos_after_item2b.png`, `shot_fixpos_rc_after_item2.png`); 菜单开时点底栏 `其他` (`540,3068`) 只关菜单不切 tab (选中仍 `首页` 且 `品牌` 未出现), 再点一次才切到其他页 (`品牌` 出现). 后续负责人反馈修两处并复测: 菜单改为落在按住点与鼠标指针处 (原实现落在卡片底部加局部偏移, 离手指约 190px 到卡片高度), 焦点改为仅在打开菜单时卡片已持有焦点才恢复 (原实现点外部也恢复, 未聚焦卡片关闭菜单后留下焦点描边, 现在点卡2 后 focused 为空且无描边). review v1 修复: 次键按下 `consume()` 不再触发库按压层, 长按计时遇第二指按下取消, `openMenuAt` 已展开时忽略二次入口, 指针 x 偏移按 `LocalLayoutDirection` 在 RTL 改量卡片右缘距离 (公式按库源码核对, 实机未复现 RTL 界面), 焦点卡片 Ctrl+C 仅认未带 Shift/Alt/Meta 的纯组合; 复测触屏长按, 右键复制, Esc 回焦与换列数焦点恢复通过: 紧凑聚焦卡1 `[33,347][1407,537]` 切 1024dp 2 列后 focused 回卡1 `[216,256][1108,394]` (`ui_rv1_col_compact.xml`, `ui_rv1_col_1024.xml`). 未验证缺口: 真实触控板次键无硬件, 仅 HID 鼠标次键与注入键盘实测, 归 task 18 设备矩阵; 双指按下取消长按由代码条件 `next.changes.count { it.pressed } == 1` 保证, 注入环境无双指触控事件未实机复测; RTL 菜单落点在设备上未验到, 临时用 `cmd locale set-app-localeconfig` 与 `set-app-locales` 覆盖为 `ar` 后 Activity `CurrentConfiguration` 为 `ldrtl` 但 Compose 界面仍为 LTR (底栏顺序与卡片文字未镜像, 长按 x=500 菜单左缘仍对齐指针), 未能复现 RTL 布局, 公式只按库源码核对, 归 task 18 或原生设备复测, 测完已清空应用 locale 与 localeConfig 覆盖; TalkBack 16.1.0 复测 (用触摸聚焦加回车走完 6 页欢迎教程并拒绝电话权限后停用): 节点语义带 `clickable=true long-clickable=true` 与 `onLongClick(label=复制)`; 触摸探索单击卡片出现绿色焦点框并播报 `探测模式. 状态较差. 离线（2026-12-18 22:15 +0800）. 在列表中` 与 `品牌. Redmi. 在列表中` (现场 logcat 观察, 未落盘原始日志), 切页也播报新页卡片; 双击并按住卡片打开同一菜单, 日志依次播报 `弹出式窗口`, `复制`, `点按两次即可激活`, 菜单项 clickable `[720,462][1028,594]` 落在按住点 `(720,440)`, 落盘 `ui_tb_menu.xml` 显示该次菜单落在触点, 与指针长按同路径, 未观察到语义 `onLongClick` 的卡片锚点分支被该手势触发; 双击激活后菜单关闭且剪贴板 `品牌\nRedmi`; 但本机 TalkBack 朗读不可用 (现场终端观察, 未落盘原始日志): 无默认 TTS 引擎 (`tts_default_synth` 为 null, 未装 `com.google.android.tts`), GMS 服务被禁用, TalkBack 日志报 `SpeechControllerImpl: TTS is not ready` 并反复发通知播报 `启用 Google Play 服务, ...`, MIUI 重复弹出 `要授予电话使用权限吗?` 弹窗遮挡界面, 属本机环境缺口, 语音体验需原生 Android 或带 TTS 的设备复核; 左右滑动手势未通过注入触发焦点移动; 测完恢复 `enabled_accessibility_services` 为空与 `accessibility_enabled` 0, 清除 `accessibility_button_targets` 并把 `accessibility_button_mode` 回 0, `dumpsys accessibility` 无绑定服务, crash buffer 0 条; Android 13 及以上系统剪贴板预览在本机 ROM (现场终端读得 `ro.miui.ui.version.name` 为 V816, 构建号 `AQ3A.250226.002`, 未单独落盘) 复制后立即与 0.5s 截屏未见 AOSP 剪贴板浮层 (截屏 `shot_clip_preview_fast.png`, `shot_clip_preview_others.png`), 现场观察 `dumpsys window` 无预览窗口, logcat 显示 `MiuiClipboardManager` 接管 (未落盘原始日志), 应用不自造 toast, 原生 Android 预览未复测; 测完恢复 `wm size reset` 与 `wm density 440`, 删除 `/data/local/tmp/uhidmouse` 与 `/data/local/tmp/uhid_mouse_cmd`, crash buffer 0 条. |
| R-13 内容缩放 | 待验收 | |

- 每条 `R-` 逐条判定, 写明在哪种设备或窗口形态上看过.
- R-6 的 Tier 3 判据与形态矩阵逐格勾选; R-9 至 R-13 的 Tier 2 判据同样逐条核对; 失败项要么修掉, 要么写成 issue 并点名出自本 spec.
- R-8 的三张折叠屏截图与 Play 申报结果记入验收节.
- [11-构建与验证](../../agents-cn/11-构建与验证.md) 的四条命令全绿.
- 现有单测不改期望值全绿; 现有 `@Preview` 不报错.
- 负责人实机看过效果的 task, 在验收节证据列记设备与形态.
