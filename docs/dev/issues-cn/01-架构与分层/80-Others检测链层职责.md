<a id="i80"></a>

# 80 Others 检测链的层职责: 仓库转发, 常量触达上移清单类

> 返回 [README 索引](../README.md) · [1 · 架构与分层](../README.md#1--架构与分层).

**严重程度: P2 | 修复难度: 中**  
**出处**: 2026-10-16 项目分析 PA-30 与 PA-31 的残余面  
([archived/2026-10-16-project-analysis-cn/problem-inventory.md](../../../survey/archived/2026-10-16-project-analysis-cn/problem-inventory.md)),  
已按当前代码重新核实 (2026-11-29, 逐条已验证).

## 问题核心代码

`ui/others/repository/OthersRepository.kt` 全文 277 行 37 个方法, 多数是一行守卫包装  
数据源调用:

```kotlin
fun getBrand(): MyModel = guardedDetectFailedMyModel {          // :38-40
    toTranslatedDetailMyModel(R.string.brand_title, Build.BRAND ?: "")
}
```

有真实逻辑的只有五处: `getBinderStatus` (`:82-110`), `getTime` (`:164-168`),  
`getCodename` (`:188-198`), `getPartitionFingerprints` (`:210-238`), `getKernelVersion`  
(`:252-266`). 消费者从 OthersViewModel 换成了 `OthersDetectorCatalog` (`:22` 注入),  
三层结构未变. 常量与类型的触达随重构上移了一层: `OthersDetectorCatalog.kt:10,97` 导入  
`ArchitectureDataSource` 只为把 `DRIVER_BINDER` 常量传给仓库; `PropDetectorCatalog.kt:3,30-36`  
导入 `android.provider.Settings` 并把三个 `KClass` 传给 `propRepository.getSettings(...)`,  
仓库签名仍收 `KClass` (`PropRepository.kt:36-37`).

## 直接原因

仓库沿袭 "每个 DataSource 方法配一个仓库方法" 的模板, 于是 37 个一比一转发;  
检测清单化时把旧 ViewModel 里的调用 (含常量与 KClass 实参) 原样搬进了清单类,  
没有顺手收拢仓库签名.

## 根本原因

仓库与数据源一比一的分层模板让仓库没有自己的职责 (它既不汇总也不决策);  
清单类搬移的目标是 "把编排搬出 ViewModel", 不是 "重新划分层职责", 后者留在了原地.

## 修复方案

两个候选:

- **候选 A · 收拢仓库签名**: 常量与 `KClass` 的选择收回仓库内部  
  (`getBinderStatus()` 无参, `getSettings(table: SettingsTable)` 收显式表枚举而非 KClass),  
  清单类只调方法. 好处: 改动小, 签名即文档. 代价: 仓库内部要 import 那些常量与枚举  
  (归属问题不消失, 只是移位), 与 [#111](../08-反模式与卫生/111-版本门槛散落调用方.md) 的  
  PropKey 方案同向.
- **候选 B · 合并仓库与一比一的数据源**: feature 内只剩一层 (检测器直接调 DataSource),  
  仓库只留有真实逻辑的五处. 好处: 层数减一, 转发层消失. 代价: 动的是整条 Others 链,  
  与 [#03](03-无三态模型与注册表.md) 的注册表合流做最省 (注册表条目直接持有取数函数).

与 #03 合流是共同前提: 单独动任何一半, 注册表改造时都要再动一次.
