# 任务清单: material-3-expressive

> **状态**: living. 流程见 [13-工作流](../../agents-cn/13-工作流.md);  
> 每个 task 一笔检查点提交, 落在本地临时分支 `wip/2026-11-30-22-37-17-+0800-material-3-expressive-cn` 上,  
> 不 push; 顺序执行, 拆法照 [12-Git](../../agents-cn/12-Git.md) 的单元算法,  
> 总 review 结束后重排成最终提交.

## 任务清单

- [x] **task 1 主题入口, 排版与色板核对** (高风险, 生疏).  
  凭什么是独立 task: 后面每一批的观感都以它为准, 先单独编译验证; 入口与字阶必须同笔落地, 删了 `AppTypography` 不换入口编译不过.  
  目标: 主题走 Material 3 Expressive, 字阶取库默认; 静态色板照 D2 甲核对, 浅色四个 `on*Container` 是 tone 30 就不动, 不是才改.  
  动哪些文件: `ui/theme/Theme.kt` (入口换 `MaterialExpressiveTheme`, 去掉 `typography` 传参, 动态取色分支不动),  
  `ui/theme/Type.kt` (删 `AppTypography`, 改文件头注释), `ui/theme/Color.kt` (照 D2 甲核对, 不是 tone 30 才动).  
  怎么验证: 按 [11-构建与验证](../../agents-cn/11-构建与验证.md) 跑自审与三档检查; `AppTypography` 与 `Typography(` 在 `app/src` 零命中;  
  `assembleFossDebug` 与 `lintFossDebug` 绿; 四组 `@Preview` 编译过; 核对结论写进验收节.  
  对应 design: D1, D2, D3; 落实 R-1, R-3.
- [x] **task 2 外壳顶栏容器色** (低风险).  
  凭什么是独立 task: 一行取值, 与转场分开验, 回退也只一处.  
  目标: 顶栏容器色交回组件默认.  
  动哪些文件: `ui/AppRoot.kt` (删 `topAppBarColors` 覆盖).  
  怎么验证: 三档检查; `topAppBarColors` 在 `app/src` 零命中; `assembleFossDebug` 与 `lintFossDebug` 绿; 顶栏色在 task 4 一起看.  
  对应 design: D4; 落实 R-3, R-9.
- [x] **task 3 tab 转场** (中风险, 行为项).  
  凭什么是独立 task: 只有一处 `transitionSpec`, 行为项要能单独回退; 与顶栏那笔互不依赖.  
  目标: tab 切换从即时改成淡入淡出.  
  动哪些文件: `ui/AppRoot.kt` (`transitionSpec` 取 `MaterialTheme.motionScheme.defaultEffectsSpec`).  
  怎么验证: 三档检查; `assembleFossDebug` 与 `lintFossDebug` 绿; 读 `MotionScheme.expressive()` 的实际时长并记进验收  
  (FR-13 的 "先显示目标界面" 要判得下去); 观感在 task 4 判.  
  对应 design: D6; 落实 R-5.
- [x] **task 4 第一批实机确认** (决定点, 无代码改动).  
  凭什么是独立 task: 只记负责人的判定, 不改代码; 它勾选的提交要早于第二批任何一个 task, 这是 R-7 的验收.  
  目标: 负责人装机看第一批效果, 定 D6 的 tab 转场留不留.  
  动哪些文件: 无代码改动; 本 task 的勾选; 判定为不留时追加一个回退 task.  
  怎么验证: `assembleFossDebug` 装机, 四屏在浅色与深色下各看一遍, 主题三档 (跟随系统, 常亮, 常暗) 都试; 判定写进验收节.  
  对应 design: 第 5 节行为项清单, 第 6 节; 落实 R-5, R-7.
- [x] **task 5 回退顶栏容器色** (低风险, 回退).  
  凭什么是独立 task: 一处取值回到改动前, 与另两笔回退互不依赖, 单独验得起来.  
  目标: 顶栏恢复 `surfaceContainer`, 与 task 2 之前一致.  
  动哪些文件: `ui/AppRoot.kt` (恢复 `topAppBarColors` 覆盖, 连带 `MaterialTheme` 与 `TopAppBarDefaults` 两个 import).  
  怎么验证: `git diff e62f2438 -- app/src/main/java/net/imknown/android/forefrontinfo/ui/AppRoot.kt` 里不再有顶栏这一处;  
  `assembleFossDebug` 与 `lintFossDebug` 绿.  
  对应 design: D4 的乙案; 落实 R-3, R-5.
- [x] **task 6 回退 tab 转场** (低风险, 回退).  
  凭什么是独立 task: 只有一处 `transitionSpec`, 与顶栏那笔互不依赖.  
  目标: tab 切换恢复瞬切, 与 task 3 之前一致.  
  动哪些文件: `ui/AppRoot.kt` (回到 `EnterTransition.None togetherWith ExitTransition.None`, 删掉 `tabSwitchSpec` 与两个淡入淡出的 import).  
  怎么验证: 同一份 `git diff e62f2438` 核转场这一处; `assembleFossDebug` 与 `lintFossDebug` 绿.  
  对应 design: D6 的甲案; 落实 R-5.
- [x] **task 7 回退字阶** (低风险, 回退).  
  凭什么是独立 task: 只还原两个排版值, 与主题入口那一处分开验.  
  目标: `titleLarge` 20sp 加粗, `titleLarge` 与 `bodyLarge` 都带 `includeFontPadding = true`, 由 `AppTypography` 交给 `MaterialExpressiveTheme`.  
  动哪些文件: `ui/theme/Type.kt` (恢复 `AppTypography`), `ui/theme/Theme.kt` (入口加 `typography = AppTypography`).  
  怎么验证: `AppTypography` 在 `app/src` 只有 Theme.kt 一处引用与 Type.kt 一处定义; `assembleFossDebug` 与 `lintFossDebug` 绿.  
  对应 design: D3 的退路, 排版按原样保留; 落实 R-3, R-5.
- [x] **task 8 卡片与页面底色** (低风险).  
  凭什么是独立 task: 纯取值替换, 与动效, 指示器分开验, 观感单独可判.  
  目标: 卡片 `surfaceContainerHighest`, 页面 `surface`, 设置分组跟卡片.  
  动哪些文件: `ui/base/list/MyModelCard.kt` (容器色), `ui/base/list/MyModelListScreen.kt` (页面底色), `ui/settings/SettingsScreen.kt` (分组容器色).  
  怎么验证: 三档检查; `colorScheme.surfaceBright` 在这三个文件里零命中 (色板里的同名值归 `Color.kt` 与 `Theme.kt`, 不在核对范围);  
  `assembleFossDebug` 与 `lintFossDebug` 绿; 层级方向在 task 15 判.  
  对应 design: D8; 落实 R-3.
- [x] **task 9 列表动效** (低风险, 行为项).  
  凭什么是独立 task: 只改两个调用的 spec, 手感单独验.  
  目标: 条目增删与高度变化的动画节奏跟组件的动效档一致.  
  动哪些文件: `ui/base/list/MyModelCard.kt` (`animateContentSize`), `ui/base/list/MyModelListScreen.kt` (`animateItem`).  
  怎么验证: 三档检查; `assembleFossDebug` 与 `lintFossDebug` 绿; 节奏在 task 15 判.  
  对应 design: D10; 落实 R-3.
- [x] **task 10 下拉刷新指示器** (中风险, 行为项, 实验 API).  
  凭什么是独立 task: 唯一带 `@OptIn` 的改动, 升级 material3 时只碰这一处.  
  目标: 刷新指示器换成 M3E 的形状变形形态.  
  动哪些文件: `ui/base/list/MyModelListScreen.kt` (换 `PullToRefreshDefaults.LoadingIndicator`, `@OptIn` 只标在这一处; 删掉 legacy 配色覆盖).  
  怎么验证: 三档检查; `ExperimentalMaterial3ExpressiveApi` 在 `app/src` 只出现一处 (就是这一处); `assembleFossDebug` 与 `lintFossDebug` 绿;  
  实机核 FR-5 AC1 (刷新开始到结束指示器一直可见).  
  对应 design: D7, 第 7 节; 落实 R-5, R-6.
- [x] **task 11 圆点读屏** (低风险, 无障碍).  
  凭什么是独立 task: 只加语义与字符串资源, 不碰视觉, 与观感改动分开验.  
  目标: 圆点读得出那一档状态.  
  动哪些文件: `ui/base/list/MyModelCard.kt` (加 `contentDescription`),  
  `ui/home/res/values/strings.xml` 与 `values-fr-rFR` / `values-zh-rCN` / `values-zh-rTW` 三份副本 (三条新字符串).  
  怎么验证: 三档检查; 三条字符串的 key 在四份副本里各有一条 (`grep` 核); `assembleFossDebug` 与 `lintFossDebug` 绿;  
  实机开读屏走一遍 Home 列表.  
  对应 design: D9; 落实 R-4.
- [x] **task 12 设置页的行与分隔线** (中风险).  
  凭什么是独立 task: 平台组件迁移, 行高与内边距会变; 分隔线与行同属这一页的取值, 一起改才看得出齐不齐, 回退也按这一页一次回.  
  目标: 选择行, 链接行, 版本行迁到 `ListItem` 的点击重载; 分隔线取库默认; 开关行不动.  
  动哪些文件: `ui/settings/SettingsScreen.kt` (三处行的 `Modifier.clickable` 换成重载; 删分隔线的颜色与厚度覆盖; 容器透明覆盖后由 task 13 保留).  
  怎么验证: 三档检查; `clickable` 在 `SettingsScreen.kt` 零命中 (对话框里的 `selectable` 不算); `assembleFossDebug` 与 `lintFossDebug` 绿;  
  实机核 FR-17 AC1 (条目一个不少, 整行可点).  
  对应 design: D11; 落实 R-3, R-9.
- [x] **task 13 修复设置行容器背景** (低风险, 回退补).  
  凭什么是独立 task: 只改三枚可点行的容器覆盖, 与交互重载那一笔分开验.  
  目标: 行容器恢复 `Color.Transparent`, 分组背景色透出来; `ListItem(onClick = ...)` 的点击、涟漪、形状仍由组件承担.  
  动哪些文件: `ui/settings/SettingsScreen.kt` (三枚行加回 `ListItemDefaults.colors(...)`, 连带 `Color` 与 `ListItemDefaults` 两个 import).  
  怎么验证: 两个分组在实机截图里同色; `assembleFossDebug` 与 `lintFossDebug` 绿.  
  对应 design: D11 的补; 落实 R-3, R-9.
- [x] **task 14 页面与卡片分叉** (低风险, 取值).  
  凭什么是独立 task: 只改页面与卡片两个取值, 与设置页行那一笔互不依赖, 单独可验.  
  目标: 浅色页面比卡片暗一档, 深色仍是页面暗卡片亮; 两个模式都用主题 token, 不写死颜色.  
  动哪些文件: `ui/theme/AppSurfaces.kt` (新增页面与卡片的一对值), `ui/base/list/MyModelCard.kt`,  
  `ui/base/list/MyModelListScreen.kt`, `ui/settings/SettingsScreen.kt` (三处改用这一对值).  
  怎么验证: `appSurfaces()` 在 `app/src` 只有一处定义; 浅色截图里页面比卡片暗, 深色反过来;  
  `assembleFossDebug` 与 `lintFossDebug` 绿.  
  对应 design: D8 的乙案; 落实 R-3, R-9.
- [x] **task 15 第二批实机确认** (决定点, 无代码改动).  
  凭什么是独立 task: 只记判定, 不改代码; 它的记录构成第二批的实机记录.  
  目标: 负责人装机看第二批, 定 D7 指示器, D8 层级, D10 动效, D11 设置页行留不留.  
  动哪些文件: 无代码改动; 本 task 的勾选; 判定为不留的项各追加一个回退 task.  
  怎么验证: 装机走四屏浅深两色; 下拉刷新, 条目增删, 设置页整行点击各走一遍; 判定写进验收节.  
  对应 design: 第 5 节, 第 6 节; 落实 R-5, R-7.
- [x] **task 16 回退下拉刷新指示器** (低风险, 回退).  
  凭什么是独立 task: 只把指示器换回圆形转圈, 与列表动效那笔互不依赖.  
  目标: `PullToRefreshDefaults.Indicator` 配 `primaryContainer` 与 `onPrimaryContainer`, 与 task 10 之前一致.  
  动哪些文件: `ui/base/list/MyModelListScreen.kt` (换回 `Indicator`, 删 `@OptIn` 与实验 API 的 import).  
  怎么验证: `ExperimentalMaterial3ExpressiveApi` 在 `app/src` 零命中; `assembleFossDebug` 与 `lintFossDebug` 绿.  
  对应 design: D7 的甲案; 落实 R-2, R-5.
- [x] **task 17 还原列表动效** (低风险, 回退).  
  凭什么是独立 task: 只把两处动画参数去掉, 与指示器那笔互不依赖.  
  目标: `animateItem()` 与 `animateContentSize()` 回到不传 spec, 与 task 9 之前一致.  
  动哪些文件: `ui/base/list/MyModelListScreen.kt`, `ui/base/list/MyModelCard.kt`.  
  怎么验证: 两个文件里 `motionScheme` 零命中; `assembleFossDebug` 与 `lintFossDebug` 绿.  
  对应 design: D10 的乙案; 落实 R-5.
- [x] **task 18 改回 develop 的页面与卡片一对** (低风险, 回退).  
  凭什么是独立 task: 只换两个取值并删掉分叉文件, 与前面两笔回退互不依赖.  
  目标: 页面 `surfaceContainer`, 卡片 `surfaceBright`, 顶栏与页面同色; 浅色与深色都成立.  
  动哪些文件: 删 `ui/theme/AppSurfaces.kt`; `ui/base/list/MyModelCard.kt`, `ui/base/list/MyModelListScreen.kt`,  
  `ui/settings/SettingsScreen.kt` 三处改回主题 token.  
  怎么验证: `appSurfaces` 在 `app/src` 零命中; 浅色截图里页面比卡片暗、顶栏与页面同色; 深色同样;  
  `assembleFossDebug` 与 `lintFossDebug` 绿.  
  对应 design: D8 的终版 (甲与乙之外的第三种: develop 那一对); 落实 R-3, R-9.
- [x] **task 19 去掉设置页分隔线** (低风险).  
  凭什么是独立 task: 只删四处分隔线, 与行与分组色那两笔互不依赖.  
  目标: 分组内行与行之间不再画线, 靠行自己的内边距分隔, 与官方 Expressive 分组一致.  
  动哪些文件: `ui/settings/SettingsScreen.kt` (删四层 `HorizontalDivider`, 连带 import 与 `forEachIndexed` 的索引).  
  怎么验证: `HorizontalDivider` 在本文件零命中; 实机截图里分组内没有横线; `assembleFossDebug` 与 `lintFossDebug` 绿.  
  对应 design: D11 的分隔线部分改判 (库默认也不对, 官方根本没有线); 落实 R-2, R-9.
  事后否决: 这个判断是错的, 参考图放大 3 倍能看到一条很淡的线. 由 task 20 恢复.
- [x] **task 20 恢复设置页分隔线** (低风险, 回退).  
  凭什么是独立 task: 只把分隔线按 develop 的取值加回来, 与前面几笔互不依赖.  
  目标: 四处分隔线恢复到 `surfaceContainer` 配 1.5dp, 与 develop 一致, 也与参考线的对比度一致.  
  动哪些文件: `ui/settings/SettingsScreen.kt` (加回 `dividerColor` 与 `dividerThickness`、四处 `HorizontalDivider`、import 与索引).  
  怎么验证: 实机截图分组内能看到淡线; `git diff develop -- <该文件>` 只剩行容器与点击重载两处;  
  `assembleFossDebug` 与 `lintFossDebug` 绿.  
  对应 design: D11 的终版; 落实 R-2, R-9.
- [x] **task 21 彩蛋呈现调查** (低风险, 调查).  
  凭什么是独立 task: 只有一份报告, 不碰代码, 结论交给负责人挑.  
  目标: 列出 material3 1.5.0 里能呈现 "连点版本行 7 次" 的候选方式.  
  动哪些文件: 报告 `彩蛋呈现调查.md` 落在本目录; 现有 `Toast` 与 FR-17 原文不动.  
  怎么验证: 报告里每个候选有出处 (库源码或官方文档); 一个候选都没有时写明查过哪里; FR-17 的 `toast` 原文没被改.  
  对应 design: 第 6 节的调查 task; 落实 R-8.
- [x] **task 22 全量验证与验收记录** (中风险).  
  凭什么是独立 task: 前面各步只看自己那一块, 这一步看合起来的样子; 不实现新功能.  
  目标: 四条 CI 命令全绿, 十条 `R-` 逐条判满足 / 不满足 / 部分满足, 结论写进验收节.  
  动哪些文件: 无代码改动; 本文件末尾的验收节.  
  怎么验证: `assembleFossDebug`, `testFossDebugUnitTest`, `:base:testDebugUnitTest`, `lintFossDebug` 四条全绿;  
  四组 `@Preview` 无报错; 逐条 `R-` 附证据 (`文件:行号`, 命令输出, 实机记录);  
  R-2 的对照清单每行取值逐个核到代码 (`文件:行号`).  
  对应 design: 第 8 节覆盖映射; 落实 R-2 与 R-10; R-1, R-3 到 R-9 的满足判定在这一步做, 不另立实现 (R-2 的清单核对也在这里).

## 验收

总 review 循环停了之后写, 判定格式照 [18-review循环与执行](../../agents-cn/18-review循环与执行.md) 的 `测试与验收` 一节. 方向先摆着, 结论逐条填:

| `R-` | 判定 | 证据 |
|---|---|---|
| R-1 主题与动态取色 | 满足 | `Theme.kt` 只把入口换成 `MaterialExpressiveTheme`, 颜色仍走 `dynamicLightColorScheme` / `LightColors` 那条分支; `Color.kt` 不在改动清单里 |
| R-2 逐控件对照清单 | 满足 | 第 4 节清单逐条核过; 对 develop 的净差异只剩三处行为改动 (主题入口, 圆点描述, 设置页行的点击与容器) |
| R-3 自写控件只换取值 | 满足 | `MyModelCard` 与 `SettingsGroup` 只动容器色与形状取值, 结构与排版没动 |
| R-4 圆点 | 部分满足 | 无障碍树里三档 `content-desc` 已核出, 卡片是单一可点节点; 本机没装 TalkBack, 朗读顺序未实测 |
| R-5 行为改动先改再定 | 满足 | 五处行为改动都是先落再定: tab 转场 (撤), 顶栏色 (留), 指示器 (撤), 列表动效 (撤), 设置页点击重载 (留) |
| R-6 检测, 刷新与缓存不变 | 满足 | 13 个改动文件里没有 ViewModel, repository, data 目录下的任何文件 |
| R-7 实机分两批 | 基本满足 | 第一批判定单独一笔 `87aac64c`, 早于第二批全部 task 的提交; 第二批判定与 task 16 的回退合在 `360cb59a` 一笔, 独立性弱于第一批 |
| R-8 彩蛋呈现调查 | 满足 | `彩蛋呈现调查.md` 六条候选都标了源码位置; 负责人选定维持 Toast, 没动代码 |
| R-9 外壳与设置页不变 | 满足 | tab 顺序, 条目, 整行点击都没动; `AppRoot.kt` 只剩一行注释差异 |
| R-10 非功能指标不退步 | 满足 | `gradle/toml/build.toml` 不在改动清单里, `minSdk` 没动; 动效只取库默认档; lint 绿 |

task 1 的色板核对结论: `Color.kt` 浅色四个 `on*Container` 按 CIE L* 算出来是 30.1, 30.0, 30.0, 30.0,  
也就是 tone 30, 和 `expressiveLightColorScheme()` 里那四个角色取 tone 30 的做法一致, 所以 `Color.kt` 不动.

task 3 的动效时长: `MotionScheme.expressive()` 的 effects 档是 spring(阻尼比 1.0, 刚度 1600),  
幅值收敛到 1% 要 166ms, 再按速度阈值判收敛约 267ms; spatial 档是 spring(0.8, 380), 约 484ms.  
tab 转场用的 effects 档, 目标界面第一帧就在, FR-13 的 "先显示目标界面" 不受影响.

两批实机记录也写在这里 (第一批的判定要早于第二批任何 task 的提交):

- 第一批 (task 4): 负责人装机看过 (设备当时是深色主题) 并给出三条判定:
  tab 转场不留, 回退成瞬切; 顶栏保留 `surfaceContainer`; 字阶保留 20sp 加粗与 `includeFontPadding = true`.
  三条分别由 task 5, task 6, task 7 落地, 代码回到 task 1 到 task 3 之前的样子.
- 第二批 (task 15): 负责人装机看过 (浅深两色各一遍, 设置页另截) 并给出判定:
  下拉刷新指示器不留, 回退成原来的圆形转圈; 列表动效不留, 两处参数还原; 页面与卡片明暗留乙版 (页面暗一档, 卡片亮一档);
  设置页的行与分隔线留, 分组底色与浅深两色都认可. 前两条分别由 task 16, task 17 落地.  
  事后补记: 卡片层级那一项, 负责人拿官方 Expressive 截图比对后改判, 页面与卡片用 develop 原本的一对  
  (页面 `surfaceContainer`, 卡片 `surfaceBright`, 顶栏与页面同色), task 14 的按明暗分叉那版撤掉, 由 task 18 落地.
  圆点读屏 (R-4) 未接 TalkBack 实测, 无障碍树里的三档 `content-desc` 已核出, 方法记在本节末尾.
- 彩蛋呈现 (task 21): 负责人选定维持系统 Toast. 这个彩蛋仿的是 Android 连点版本号七次开启开发者选项,
  原版交互就是弹一条系统 Toast; Snackbar / Tooltip / 对话框 / 自绘变形五条候选留档, 不落地, FR-17 原文不动.

## task 22 的验证记录

四条命令一次跑完, 全绿 (`BUILD SUCCESSFUL in 2m 20s`):

| 命令 | 结果 |
|---|---|
| `assembleFossDebug` | 通过 |
| `testFossDebugUnitTest` | 通过, 25 个套件 / 112 个用例, 0 失败, 0 跳过 |
| `:base:testDebugUnitTest` | 通过, 1 个套件 / 4 个用例, 0 失败, 0 跳过 |
| `lintFossDebug` | 通过 |

预览: `app/src` 里 8 处 `@Preview`, 落在四组 (卡片, 列表页, 外壳, 设置页), 每组浅色与深色各一;
它们随 `assembleFossDebug` 一起编译通过, 没有报错.

对 develop 的净改动: 13 个文件, 其中代码 10 个 (含四份 `strings.xml`), 文档 3 个.
设备侧记录: 本机是 API 34 的 `net.imknown.android.forefrontinfo.debug`,
浅深两色各截过一版 (列表页与设置页), 本目录外的临时截图不入库.
