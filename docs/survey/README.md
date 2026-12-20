# 长期调查目录

> 状态: **living**. 这里是长期调查的总索引; 归档调查按位置是 record.  
> 目录规则在 [01-聊天与文档内容规则](../agents-cn/01-聊天与文档内容规则.md) 的 `调查报告与分析报告` 节;  
> 升级调查的额外规范在 [21-升级调查与报告规范](../agents-cn/21-升级调查与报告规范.md).

## 这里放什么

- 长期保留的调查.
- 退役调查, 放 `archived/`; 挪进来就按位置成为 record.
- 被 spec 采纳为需求, 设计或任务参考的调查可以留在那个 spec 下; 归档时统一进 `archived/`, spec 里留指针.
- `docs/dev/` 只留 `issues-cn/`, `jottings-cn/` 和 `README.md`.

## 目录结构

- `<yyyy-MM-dd-HH-mm-ss-Z>-<english-title>[-cn]/`: 一个主题一个外层目录, 带一份 living 的 README.
- `<agent>-<model>-<effort>/`: 同一主题的多份独立调查, 彼此不参考.
- `archived/`: 退役调查; 索引见下面的 `已归档` 表.

## 主题

| 主题目录 | 创建日期 | 内容 |
|---|---|---|
| [2026-10-02-module-structure-cn](2026-10-02-module-structure-cn/README.md) | 2026-10-02 | 模块化结构改造的讨论纪要与建议 |
| [2026-11-29-adaptive-layout-cn](2026-11-29-adaptive-layout-cn/README.md) | 2026-11-29 | 屏幕多形态适配调查 |
| [2026-12-08-android-beta-detection-cn](2026-12-08-android-beta-detection-cn/README.md) | 2026-12-08 | Android Beta 判定调查 |
| [2026-12-10-android-sdk-repo-history-cn](2026-12-10-android-sdk-repo-history-cn/README.md) | 2026-12-10 | Android SDK 仓库历史版本, 命名规则与文件清理调查 |
| [2026-12-13-compose-performance-cn](2026-12-13-compose-performance-cn/README.md) | 2026-12-13 | Compose 迁移后列表页流畅度调查 |
| [2026-12-20-14-39-45-+0800-cxx-jni-to-rust-uniffi-cn](2026-12-20-14-39-45-+0800-cxx-jni-to-rust-uniffi-cn/README.md) | 2026-12-20 | C++/JNI 换成 Rust/UniFFI 的调查 |
| [2026-12-20-16-36-00-+0800-kmp-cmp-graalvm-desktop-cn](2026-12-20-16-36-00-+0800-kmp-cmp-graalvm-desktop-cn/README.md) | 2026-12-20 | Kotlin Multiplatform, Compose Multiplatform 与 GraalVM Native Image 的桌面迁移调查 |
| [2026-12-20-19-07-23-+0800-multi-agent-parallel-development-cn](2026-12-20-19-07-23-+0800-multi-agent-parallel-development-cn/README.md) | 2026-12-20 | 多 agent 并行接管项目开发的调查: 现有架构和设计能不能做到, 有什么问题, 怎么解决 |

## 已归档

| 目录 | 内容 |
|---|---|
| [2026-10-16-project-analysis-cn](archived/2026-10-16-project-analysis-cn/README.md) | 项目分析 |
| [2026-10-30-agp-survey-cn](archived/2026-10-30-agp-survey-cn/README.md) | AGP 调查 |
| [2026-11-20-compose-survey-cn](archived/2026-11-20-compose-survey-cn/README.md) | Compose 调查 |
| [2026-12-02-upgrade-survey-cn](archived/2026-12-02-upgrade-survey-cn/README.md) | 依赖与语言版本升级调查; 含导入的外部清单 |
| [2026-12-05-android-18-beta1-sdk-cn](archived/2026-12-05-android-18-beta1-sdk-cn/README.md) | Android 18 Beta 1 SDK 升级调查 |
| [2026-12-05-kotlin-2.5.0-upgrade-cn](archived/2026-12-05-kotlin-2.5.0-upgrade-cn/README.md) | Kotlin 2.5.0 升级调查 |
| [2026-11-29-material-3-expressive-cn](archived/2026-11-29-material-3-expressive-cn/README.md) | Material 3 Expressive 实装调查 |
| [2026-12-18-android-18-beta2-sdk-cn](archived/2026-12-18-android-18-beta2-sdk-cn/README.md) | Android 18 Beta 2 SDK 适配调查 |
| [2026-12-12-android-18-beta1-sdk-cn](archived/2026-12-12-android-18-beta1-sdk-cn/README.md) | Android 18 Beta 1 SDK 适配验证 |

## 新建调查

- 先按 01 的 `调查报告与分析报告` 节建外层目录和 README.
- 升级调查再按 21 的范围, 来源, 核实程度, 多 agent 和报告模板写; 根目录只放一份 `README.md`, 各家写自己的子目录.
- 一个 agent/model/effort 一个子目录; 换 agent, 模型或 effort 另起一个, 不覆盖.
