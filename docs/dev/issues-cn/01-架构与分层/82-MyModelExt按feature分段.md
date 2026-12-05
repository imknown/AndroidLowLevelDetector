<a id="i82"></a>

# 82 共享文件 MyModelExt 仍按 feature 分段承载专属逻辑

> 返回 [README 索引](../README.md) · [1 · 架构与分层](../README.md#1--架构与分层).

**严重程度: P3 | 修复难度: 低**  
**出处**: 2026-10-16 项目分析 PA-49 的残余面  
([archived/2026-10-16-project-analysis-cn/problem-inventory.md](../../../survey/archived/2026-10-16-project-analysis-cn/problem-inventory.md)),  
已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

`ui/base/list/MyModelExt.kt` 的 Home 专属段已移入检测引擎 (文件头 `:21-23` 注明  
"Home's failure isolation now lives in the detection engine's per-entry guard"),  
文件仍按 region 分段承载另两页的专属逻辑:

```kotlin
// region [Others] (:28-63)
fun guardedDetectFailedMyModel(...)      // :35, 注明 Others-only
fun MyModel.Companion.toTranslatedDetailMyModel(...)   // :53, 资源重载, Others-only
// region [Prop] (:65-91)
fun toPropMyModel(rawProp: String, ...)  // Prop 专属的 getprop 解析
// region [Shared] (:93-121)
```

OthersRepository 与 PropRepository 都得引入整文件.

## 直接原因

三个页面的失败行与构造 helper 最早写在同一个文件里 (共享层先于 "每页一个 detect 模块"  
的形成存在), Home 段迁走时另两段留在了原地.

## 根本原因

共享层的边界按 "文件" 划, 不按 "消费者" 划: 一个共享文件里长出了 per-feature 的分区,  
就是消费者各自该拥有东西的信号.

## 修复方案

Others 段迁 `ui/others`(守卫与构造随仓库或清单类), Prop 段迁 `ui/prop`,  
共享层只留真正通用的骨架 (`guardedItemCore`, 逐条错误隔离的公共部分).  
改动约 4 个文件, 行为零变化.

其他做法为什么不行: 只把文件名改成 "MultiMyModelExt" 之类, 解决不了  
"改一页要动共享文件" 的耦合本身.
