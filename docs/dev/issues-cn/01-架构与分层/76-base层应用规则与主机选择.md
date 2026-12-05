<a id="i76"></a>

# 76 :base 里放着应用特有的规则, 主机选择在数据源里

> 返回 [README 索引](../README.md) · [1 · 架构与分层](../README.md#1--架构与分层).

**严重程度: P2 | 修复难度: 中 | 状态: 待负责人定**  
**出处**: 2026-10-16 项目分析 PA-26 与 PA-33  
([archived/2026-10-16-project-analysis-cn/problem-inventory.md](../../../survey/archived/2026-10-16-project-analysis-cn/problem-inventory.md)),  
已按当前代码重新核实 (2026-11-29, 逐条已验证).

## 问题核心代码

`base/.../extension/DateTimeExt.kt` 写死了 lld.json 的时间格式契约与应用镜像选择规则:

```kotlin
const val LLD_DATETIME_PATTERN = "yyyy-MM-dd HH:mm Z"   // :9, lld.json 的 version 契约
...
fun isChinaMainlandTimezone(): Boolean                   // :35-37, Gitee/GitHub 的选择依据
```

消费方是 `:app` 的 `LldDataSource.kt:10,35-39`: 数据源里按 `isChinaMainlandTimezone()` 选  
Gitee 或 GitHub. `:base` 自己声明的依赖只有一条 `api(fileTree("libs"))`  
(`base/build.gradle.kts:13-15`, 目录为空, 见 [#118](../09-构建与CI/118-fileTree指向不存在目录.md)),  
没有 project 依赖: 这些应用规则位于它们的使用者之下, 而不是被使用者拉下去.  
`DateTimeExt.kt:11-16` 的注释把格式契约声明为有意设计 ("machine-checked contract").

## 直接原因

这两个函数最早是 `:app` 的顶层工具, 抽 `:base` 模块时跟着接口一起搬了过去;  
主机选择写在数据源里, 是因为 URL 看起来像数据源自己的配置.

## 根本原因

`:base` 的边界没有成文规则: "平台无关的抽象与实现" (IShell/IProperty 的本意) 与  
"应用域的规则" 没有分开, 归属随搬移惯性走 (与 [#04](04-base一词三义.md) 的 core 目标同一条线).

## 修复方案 (待负责人定)

- **候选 A · 维持现状**: 注释称契约位置有意. 好处: 零改动, 格式契约测试  
  (`DateTimeExtTest`) 位置不动. 代价: `:base` 继续吸收应用域规则, 与 #04 的 core 目标相悖.
- **候选 B · 应用域内容回 `:app`**: `LLD_DATETIME_PATTERN` / `isChinaMainlandTimezone()` 迁到  
  `ui/home/datasource` (或 #04 目标结构里的共享层). 好处: `:base` 回归平台无关.  
  代价: `DateTimeExtTest` 跟迁, 格式契约的 "机器可查" 声明位置跟着变, 要同步改  
  [05-项目架构](../../../agents-cn/05-项目架构.md) 里对 `:base` 的描述.
- **候选 C · 主机选择上收仓库层**: 数据源只收 URL 参数, 选 Gitee/GitHub 的判断上移.  
  好处: 数据源回归纯传输. 代价: 多一层参数传递, 单独做意义有限, 与 B 合并最省.
