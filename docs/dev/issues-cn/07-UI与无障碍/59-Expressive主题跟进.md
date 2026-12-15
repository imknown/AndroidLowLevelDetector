<a id="i59"></a>

# 59 · Expressive 主题跟进

> 返回 [README 索引](../README.md) · [7 · UI 与无障碍](../README.md#7--ui-与无障碍).

**严重程度: P3 | 修复难度: 中**

**结论**: 不是缺陷, 因为 `AppTheme()` 现为标准 M3 (light/dark scheme + Android 12+ 动态取色),  
是 Compose 迁移决策 8 的有意取舍 (Expressive 主题 API 当时已从 material3 1.4.0 stable 线移除, 仅在 1.5.0-alpha).  
本条登记一个**跟版本走的主题观感升级候选项**, 在 material3 1.5 时实施.  
触发条件已达成: 当前 `compose-bom = "2026.11.01"` 已解析 material3 1.5.0 stable  
(`gradle/toml/android.toml:22`), 实施窗口已开.

**落地状态**: 主题入口已在 M3E spec（`docs/spec/archived/2026-11-30-22-37-17-+0800-material-3-expressive-cn/`）切到
`MaterialExpressiveTheme`, 动效走 expressive scheme; 下列形态差距本次有意保留, 留待后续:
卡片/分组圆角仍为 12dp（参考约 28dp）、开关滑块内无对勾、顶栏未做可折叠大标题.
本条的主题接入部分已关闭, 形态差距另立跟进.

**证据**:

- `ui/theme/Type.kt` 文件头注释原文: "Re-tune when Material 3 Expressive becomes available.",  
  迁移完成时就挂了升级标记.
- `ui/theme/Theme.kt` 的 `AppTheme()` 分支只在 `dynamicDarkColorScheme` / `dynamicLightColorScheme` / `darkScheme` / `lightScheme`  
  之间选; 同文件原四套零引用的对比度 scheme 已随 [#31](../archived/06-性能/31-主题死配色.md) 注释保留.
- 等的是什么: material3 1.5 线的 `MaterialExpressiveTheme` / `expressiveLightColorScheme()` /  
  `MaterialTheme.motionScheme` (迁移期 2026-09-16 对官方文档与 androidx 仓库逐条核对的结论);  
  当前 pin `gradle/toml/android.toml` →  
  `compose-bom` 条目 (其 material3 版本由 BOM 决定, 见 [#37](37-滚动条可拖动是stub.md) 与 121dd849 的替身记录).
- 出处: Compose 迁移遗留优化, 2026-09-25 整理旧 tracker 并把可留内容移入 issues-cn 的那份记录把它记为 "活" 项 ([归档  
  spec](../../../spec/archived/2026-09-17-21-14-43-+0800-compose-migration-cn/plan.md) 决策  
  8). 它曾作为附录收入当时的 tracker; 现行 tracker 按问题性质重建后已无对应条目 (2026-10-04 全目录 grep 零命中),  
  本条补回并把出处锚定到归档 spec.

**处理**: 保持现状. material3 1.5.0 stable 转正后 (或按 [09-构建约定](../../../agents-cn/09-构建约定.md) 版本分级政策研究后收 alpha) 整体重调主题:  
配色 / 动效 / 形状一套走,  
`Type.kt` 排版随之重新调制. 动手时 Expressive 重写 `Theme.kt` 会覆盖 #31 注释保留的那四套对比度 scheme (已归档,  
见 [#31](../archived/06-性能/31-主题死配色.md)), 删除或恢复均以重调后的方案为准, 不受其约束.

**随本条一起调研的想法**: 负责人提过 `ListItem` 的自定义能力有限, 想按自定义方式参考 Material 3 Expressive 风格重做列表条目.  
2026-11-29 调查结论: Home/Others/Prop 的列表条目走的是自写的 `MyModelCard` (`ui/base/list/MyModelCard.kt`,  
迁移时对应 legacy 的 `MaterialCardView`), 从未走 `ListItem`; `ListItem` 只在 SettingsScreen 有三处  
(链接条目, 版本条目, 选择行), 开关行是故意手写的 (`SettingsSwitchRow`, 理由写在注释里).  
material3 1.5.0 已补齐当年缺的定制面: `ListItem` 新增 `onClick` / `selected` / `checked` 三个交互重载,  
参数面新增 `verticalAlignment` / `shapes` / `colors` / `elevation` / `contentPadding`, 五个重载均无实验注解  
(2026-11-29 对 sources jar 逐重载核过). 开关行的手写理由里, trailing 槽固定在顶上一条由 `verticalAlignment` 可解,  
换行的 summary 被当三行没有对应参数. 结论: 并进本条的重调, 不单独立项; 重调时 Home/Others/Prop  
侧重调 `MyModelCard` 的观感, Settings 侧可借新重载消掉手写行.
