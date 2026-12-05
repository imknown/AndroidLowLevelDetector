<a id="i74"></a>

# 74 MyApplication 一个文件身兼五职, 两个设置枚举也放在其中

> 返回 [README 索引](../README.md) · [1 · 架构与分层](../README.md#1--架构与分层).

**严重程度: P2 | 修复难度: 中 | 状态: 待负责人定**  
**出处**: 2026-10-16 项目分析 PA-27  
([archived/2026-10-16-project-analysis-cn/problem-inventory.md](../../../survey/archived/2026-10-16-project-analysis-cn/problem-inventory.md)),  
已按当前代码重新核实 (2026-11-29, 逐条已验证).

## 问题核心代码

`base/MyApplication.kt` 一文件五职: 依赖图构造 (`:57` 的 `val appGraph: AppGraph = ...`),  
目录管理 (`:59-70` 的 `getDownloadDir` / `getFileDir`), 静态伴生 (`:72-84` 的 `instance` /  
`sharedPreferences` / `getMyString`), 启动编排 (`:86-103` 的 `onCreate`), libsu 配置  
(`:105-112` 的 `initShell`).

`AppThemeMode` (`:17-30`) 与 `ScrollBarMode` (`:36-46`) 也定义在这个文件里,  
消费方横跨 `ui.theme` (`Theme.kt:293-309`), `ui.settings` (`SettingsStore.kt:11-13`) 与  
`ui.base.list` (`AppRoot.kt:39`). `:13-14` 的注释把这一点声明为有意设计  
("Both enums below live in this file on purpose").

## 直接原因

Application 是进程入口, 启动期需要的每样设施 (图, 目录, 静态伴生, libsu builder) 都 "顺手"  
放进了它; 两个设置枚举是 View 时代就放在这里的, Compose 迁移没有动它们的归属.

## 根本原因

没有 "启动编排" 与 "领域定义" 的归属规则: 图有自己的文件 (`di/AppGraph.kt`),  
枚举却没有自己的归属 (共享模型层形成之前, 放 Application 最省).

## 修复方案 (待负责人定)

- **候选 A · 维持现状**: 注释已声明有意. 好处: 零改动, 与 [05-项目架构](../../../agents-cn/05-项目架构.md)  
  记录的现状一致. 代价: 职责聚合持续, 下一个设置枚举或启动设施大概率继续落进这个文件;  
  归属认知靠注释维持.
- **候选 B · 拆分**: 枚举移到设置域的真实归属 (随 [#73](73-SettingsStore双流与映射抄写.md) 的设置项抽象,  
  或暂放 `ui.settings`), 文件按职责拆 (图构造与目录/静态伴生归 [#04](04-base一词三义.md) 的 core 目标).  
  好处: 归属清晰, Application 只剩生命周期与图. 代价: 一次搬移 + 全局 import 改写,  
  [05-项目架构](../../../agents-cn/05-项目架构.md) 记录的路径要同批改, 与 #04 的搬移同批做才不污染 diff.

负责人确认 A 后本条按有意接受归档.
