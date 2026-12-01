# 任务清单: material-3-expressive

> **状态**: living. 流程见 [13-工作流](../../agents-cn/13-工作流.md);  
> 每个 task 一笔检查点提交, 落在本地临时分支 `wip/2026-11-30-22-37-17-+0800-material-3-expressive-cn` 上,  
> 不 push; 顺序执行, 拆法照 [12-Git](../../agents-cn/12-Git.md) 的单元算法,  
> 总 review 结束后重排成最终提交.

## 任务清单

- [ ] **task 1 主题入口, 排版与色板核对** (高风险, 生疏).  
  凭什么是独立 task: 后面每一批的观感都以它为准, 先单独编译验证; 入口与字阶必须同笔落地, 删了 `AppTypography` 不换入口编译不过.  
  目标: 主题走 Material 3 Expressive, 字阶取库默认; 静态色板照 D2 甲核对, 浅色四个 `on*Container` 是 tone 30 就不动, 不是才改.  
  动哪些文件: `ui/theme/Theme.kt` (入口换 `MaterialExpressiveTheme`, 去掉 `typography` 传参, 动态取色分支不动),  
  `ui/theme/Type.kt` (删 `AppTypography`, 改文件头注释), `ui/theme/Color.kt` (照 D2 甲核对, 不是 tone 30 才动).  
  怎么验证: 按 [11-构建与验证](../../agents-cn/11-构建与验证.md) 跑自审与三档检查; `AppTypography` 与 `Typography(` 在 `app/src` 零命中;  
  `assembleFossDebug` 与 `lintFossDebug` 绿; 四组 `@Preview` 编译过; 核对结论写进验收节.  
  对应 design: D1, D2, D3; 落实 R-1, R-3.
- [ ] **task 2 外壳顶栏容器色** (低风险).  
  凭什么是独立 task: 一行取值, 与转场分开验, 回退也只一处.  
  目标: 顶栏容器色交回组件默认.  
  动哪些文件: `ui/AppRoot.kt` (删 `topAppBarColors` 覆盖).  
  怎么验证: 三档检查; `topAppBarColors` 在 `app/src` 零命中; `assembleFossDebug` 与 `lintFossDebug` 绿; 顶栏色在 task 4 一起看.  
  对应 design: D4; 落实 R-3, R-9.
- [ ] **task 3 tab 转场** (中风险, 行为项).  
  凭什么是独立 task: 只有一处 `transitionSpec`, 行为项要能单独回退; 与顶栏那笔互不依赖.  
  目标: tab 切换从即时改成淡入淡出.  
  动哪些文件: `ui/AppRoot.kt` (`transitionSpec` 取 `MaterialTheme.motionScheme.defaultEffectsSpec`).  
  怎么验证: 三档检查; `assembleFossDebug` 与 `lintFossDebug` 绿; 读 `MotionScheme.expressive()` 的实际时长并记进验收  
  (FR-13 的 "先显示目标界面" 要判得下去); 观感在 task 4 判.  
  对应 design: D6; 落实 R-5.
- [ ] **task 4 第一批实机确认** (决定点, 无代码改动).  
  凭什么是独立 task: 只记负责人的判定, 不改代码; 它勾选的提交要早于第二批任何一个 task, 这是 R-7 的验收.  
  目标: 负责人装机看第一批效果, 定 D6 的 tab 转场留不留.  
  动哪些文件: 无代码改动; 本 task 的勾选; 判定为不留时追加一个回退 task.  
  怎么验证: `assembleFossDebug` 装机, 四屏在浅色与深色下各看一遍, 主题三档 (跟随系统, 常亮, 常暗) 都试; 判定写进验收节.  
  对应 design: 第 5 节行为项清单, 第 6 节; 落实 R-5, R-7.
- [ ] **task 5 卡片与页面底色** (低风险).  
  凭什么是独立 task: 纯取值替换, 与动效, 指示器分开验, 观感单独可判.  
  目标: 卡片 `surfaceContainerHighest`, 页面 `surface`, 设置分组跟卡片.  
  动哪些文件: `ui/base/list/MyModelCard.kt` (容器色), `ui/base/list/MyModelListScreen.kt` (页面底色), `ui/settings/SettingsScreen.kt` (分组容器色).  
  怎么验证: 三档检查; `colorScheme.surfaceBright` 在这三个文件里零命中 (色板里的同名值归 `Color.kt` 与 `Theme.kt`, 不在核对范围);  
  `assembleFossDebug` 与 `lintFossDebug` 绿; 层级方向在 task 10 判.  
  对应 design: D8; 落实 R-3.
- [ ] **task 6 列表动效** (低风险, 行为项).  
  凭什么是独立 task: 只改两个调用的 spec, 手感单独验.  
  目标: 条目增删与高度变化的动画节奏跟组件的动效档一致.  
  动哪些文件: `ui/base/list/MyModelCard.kt` (`animateContentSize`), `ui/base/list/MyModelListScreen.kt` (`animateItem`).  
  怎么验证: 三档检查; `assembleFossDebug` 与 `lintFossDebug` 绿; 节奏在 task 10 判.  
  对应 design: D10; 落实 R-3.
- [ ] **task 7 下拉刷新指示器** (中风险, 行为项, 实验 API).  
  凭什么是独立 task: 唯一带 `@OptIn` 的改动, 升级 material3 时只碰这一处.  
  目标: 刷新指示器换成 M3E 的形状变形形态.  
  动哪些文件: `ui/base/list/MyModelListScreen.kt` (换 `PullToRefreshDefaults.LoadingIndicator`, `@OptIn` 只标在这一处; 删掉 legacy 配色覆盖).  
  怎么验证: 三档检查; `ExperimentalMaterial3ExpressiveApi` 在 `app/src` 只出现一处 (就是这一处); `assembleFossDebug` 与 `lintFossDebug` 绿;  
  实机核 FR-5 AC1 (刷新开始到结束指示器一直可见).  
  对应 design: D7, 第 7 节; 落实 R-5, R-6.
- [ ] **task 8 圆点读屏** (低风险, 无障碍).  
  凭什么是独立 task: 只加语义与字符串资源, 不碰视觉, 与观感改动分开验.  
  目标: 圆点读得出那一档状态.  
  动哪些文件: `ui/base/list/MyModelCard.kt` (加 `contentDescription`),  
  `ui/home/res/values/strings.xml` 与 `values-fr-rFR` / `values-zh-rCN` / `values-zh-rTW` 三份副本 (三条新字符串).  
  怎么验证: 三档检查; 三条字符串的 key 在四份副本里各有一条 (`grep` 核); `assembleFossDebug` 与 `lintFossDebug` 绿;  
  实机开读屏走一遍 Home 列表.  
  对应 design: D9; 落实 R-4.
- [ ] **task 9 设置页的行与分隔线** (中风险).  
  凭什么是独立 task: 平台组件迁移, 行高与内边距会变; 分隔线与行同属这一页的取值, 一起改才看得出齐不齐, 回退也按这一页一次回.  
  目标: 选择行, 链接行, 版本行迁到 `ListItem` 的点击重载; 分隔线取库默认; 开关行不动.  
  动哪些文件: `ui/settings/SettingsScreen.kt` (三处行的 `Modifier.clickable` 换成重载; 删分隔线的颜色与厚度覆盖; 删容器透明覆盖).  
  怎么验证: 三档检查; `clickable` 在 `SettingsScreen.kt` 零命中 (对话框里的 `selectable` 不算); `assembleFossDebug` 与 `lintFossDebug` 绿;  
  实机核 FR-17 AC1 (条目一个不少, 整行可点).  
  对应 design: D11; 落实 R-3, R-9.
- [ ] **task 10 第二批实机确认** (决定点, 无代码改动).  
  凭什么是独立 task: 只记判定, 不改代码; 它的记录构成第二批的实机记录.  
  目标: 负责人装机看第二批, 定 D7 指示器, D8 层级, D10 动效, D11 设置页行留不留.  
  动哪些文件: 无代码改动; 本 task 的勾选; 判定为不留的项各追加一个回退 task.  
  怎么验证: 装机走四屏浅深两色; 下拉刷新, 条目增删, 设置页整行点击各走一遍; 判定写进验收节.  
  对应 design: 第 5 节, 第 6 节; 落实 R-5, R-7.
- [ ] **task 11 彩蛋呈现调查** (低风险, 调查).  
  凭什么是独立 task: 只有一份报告, 不碰代码, 结论交给负责人挑.  
  目标: 列出 material3 1.5.0 里能呈现 "连点版本行 7 次" 的候选方式.  
  动哪些文件: 报告 `彩蛋呈现调查.md` 落在本目录; 现有 `Toast` 与 FR-17 原文不动.  
  怎么验证: 报告里每个候选有出处 (库源码或官方文档); 一个候选都没有时写明查过哪里; FR-17 的 `toast` 原文没被改.  
  对应 design: 第 6 节的调查 task; 落实 R-8.
- [ ] **task 12 全量验证与验收记录** (中风险).  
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
| R-1 主题与动态取色 | 待填 | 待填 |
| R-2 逐控件对照清单 | 待填 | 待填 |
| R-3 自写控件只换取值 | 待填 | 待填 |
| R-4 圆点 | 待填 | 待填 |
| R-5 行为改动先改再定 | 待填 | 待填 |
| R-6 检测, 刷新与缓存不变 | 待填 | 待填 |
| R-7 实机分两批 | 待填 | 待填 |
| R-8 彩蛋呈现调查 | 待填 | 待填 |
| R-9 外壳与设置页不变 | 待填 | 待填 |
| R-10 非功能指标不退步 | 待填 | 待填 |

两批实机记录也写在这里 (第一批的判定要早于第二批任何 task 的提交):

- 第一批 (task 4): 待填.
- 第二批 (task 10): 待填.
