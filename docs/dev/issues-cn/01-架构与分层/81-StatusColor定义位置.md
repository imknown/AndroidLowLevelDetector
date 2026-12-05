<a id="i81"></a>

# 81 领域语义色 StatusColor 定义在 Compose 主题包

> 返回 [README 索引](../README.md) · [1 · 架构与分层](../README.md#1--架构与分层).

**严重程度: P3 | 修复难度: 低**  
**出处**: 2026-10-16 项目分析 PA-48 的残余面  
([archived/2026-10-16-project-analysis-cn/problem-inventory.md](../../../survey/archived/2026-10-16-project-analysis-cn/problem-inventory.md)),  
已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

`StatusColor` 定义在 `ui/theme/ExtendedColors.kt:9-14`, 而它被共享行模型引用:

```kotlin
// ui/base/list/MyModel.kt:5,21
import net.imknown.android.forefrontinfo.ui.theme.StatusColor
data class MyModel(..., val color: StatusColor = StatusColor.NONE, ...)
```

清单点名的数据仓库耦合已解掉一半: `HomeRepository` 本体对 `StatusColor` 零引用  
(检测返回领域状态, 赋色移交 `HomeModelMapper.kt:37` 起的约 40 处);  
剩下的耦合面是共享模型 `MyModel` 与 home 的 mapper 仍指向只为 Compose 服务的 `ui.theme` 包.

## 直接原因

`StatusColor` 最初随 `MyModel` 一起定义, 放在它最早被消费的 `ui.theme` 包里;  
共享模型层 (`ui.base.list`) 形成时没有把它的归属一起搬走.

## 根本原因

共享层的边界按 "文件先在哪" 划, 不按 "谁消费" 划: 语义色是行模型的一部分  
(数据层的事实), 色值映射才是主题包的事, 两者被放在了同一个文件.

## 修复方案

`StatusColor` 枚举移到 `ui.base.list` (与 `MyModel` 同处), `ui.theme` 只留色值映射  
(`ExtendedColors.of`). 改动约 3 个文件 + 全局 import, 行为零变化.

其他做法为什么不行: 留在 `ui.theme` 等领域化完成, 会让另两页 (Others/Prop) 的迁移  
继续依赖这个包, 与 [#01](01-无领域模型.md) 剩余半步的 "数据层不触 Compose 主题" 相抵.
