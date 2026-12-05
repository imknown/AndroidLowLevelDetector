# Kotlin 2.5.0 升级调查 (创建于 2026-12-05)

> 调查者: TraeCode. 模型: DeepSeek-V4.1-Flash. effort: high. 调查日期: 2026-12-05.  
> 状态: **frozen**. 这份调查保留下笔时的公开资料与项目现状; 后来的升级另起目录.  
> 归档主题索引在 [Kotlin 2.5.0 升级调查](../README.md).

## 调查范围

这份调查回答 "Kotlin 2.5.0 从首发预览到 Stable 之间发生了什么", 不只回答 "2.5.0-RC2 到 2.5.0 的差分".

- 起点: 2.5.0 线上第一个公开预览版. 公开资料里最早是 2.5.0-Beta1; 没有找到公开的 2.5.0-Alpha1.
- 终点: 2.5.0 Stable.
- 项目现状只用于兼容矩阵和影响面, 不作为发布说明的起点. 负责人给的现状是 2.5.0-RC2; 实施提交 `302f4d28` 已到 2.5.0 (它是当前 HEAD 的祖先), 这份文档把后面的测试提交当实现对照, 不当调查基线.
- 中立: 先列全版本的新增, 行为变化, 废弃, 已知问题; 再标项目是否使用.

## 版本线

| 版本 | 日期 | 类型 | 关键点 |
|---|---|---|---|
| 2.5.0-Beta1 | 2026-09-23 | 公开 EAP | companion blocks/extensions, KMP separate compilation |
| 2.5.0-Beta2 | 2026-10-21 | 公开 EAP | name-based destructuring, unused return value checker, Java 28, Swift export Beta |
| 2.5.0-RC | 2026-11-11 | 候选 | 稳定化; Multi-Field Value Classes alpha; 修复 |
| 2.5.0-RC2 | 2026-11-25 | 候选 | strict equality, es2020, TAU, if helpers, Unicode, JDK 17 门槛 |
| 2.5.0 | 2026-12-02 | Stable | Wasm stable, 语言特性转正, 最终收尾 |

没有公开的 2.5.0-Alpha1. 官方 EAP 页的 Build details 从 Beta1 开始; 博客里的 "Alpha stage" 没有对应公开 tag. 这一条标不确定.

## 结论

- 2.5.0 以稳定化为主: name-based destructuring, unused return value checker, compile-time constants 转正;  
  companion extensions/blocks, full value classes, strict equality 仍是实验. (核实程度: 已验证)
- 项目已经在 `KotlinAndroid.kt:151-153` 打开 2.5.0 的三个实验开关; 升级后要重新跑编译, 看 strict equality 和 full value classes 有没有新诊断. (核实程度: 已验证)
- 项目用 `-Xreturn-value-checker=full` (`KotlinAndroid.kt:142`), 比 Stable 默认的 `check` 更严; 2.5.0 仍接受这个值. (核实程度: 已验证)
- 编译器要求运行它的 JDK 17+; 项目 `javaToolchain = "25"`, daemon 也是 25, 满足. (核实程度: 已验证)
- 项目是 Android-only; KMP/JS/Native/Wasm/Swift export 这些章节对本仓库不适用. (核实程度: 已验证)
- 从 RC2 到 Stable 的语言差异不大; 真正要核的是实验开关, Compose 编译器/lint, Metro, LSP 自检和测试警告. (核实程度: 假设)

## 分篇

- [01-版本线与发布时间](01-版本线与发布时间.md)
- [02-逐版本变更清单](02-逐版本变更清单.md)
- [03-兼容矩阵与生态](03-兼容矩阵与生态.md)
- [04-本仓库影响与实施](04-本仓库影响与实施.md)

## 来源

- [What's new in Kotlin 2.5.0](https://kotlinlang.org/docs/whatsnew25.html)
- [What's new in Kotlin 2.5.0-RC2](https://kotlinlang.org/docs/whatsnew-eap.html)
- [Kotlin EAP](https://kotlinlang.org/docs/eap.html)
- [Kotlin 2.5.0 Released](https://blog.jetbrains.com/kotlin/2026/12/kotlin-2-5-0-released/)
- [Kotlin releases](https://kotlinlang.org/docs/releases.html)
- [GitHub releases](https://github.com/JetBrains/kotlin/releases)
