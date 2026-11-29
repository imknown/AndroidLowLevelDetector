<a id="i125"></a>

# 125 Compose 编译器的报告与稳定性配置没有打开

> 返回 [README 索引](../README.md) · [9 · 构建与 CI](../README.md#9--构建与-ci).

**严重程度: P3 | 修复难度: 低**  
**出处**: 2026-10-16 项目分析 PA-83; 已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

```kotlin
// build-logic/.../android/Compose.kt:12-28  只设 buildFeatures.compose 与依赖
// KotlinAndroid.kt:132-155  只有 Kotlin 实验开关
// 全仓 grep composeCompiler|enableReports|stabilityConfigurationFiles 零命中
```

`Lld`, `ShellResult`, `SettingsRepository.Version` 与四个 ViewModel 是否真的可跳过  
只能靠猜.

## 直接原因

Compose 编译器的诊断配置从来没有配过: 项目没做过组合期性能的系统性测量.

## 根本原因

"可跳过与否靠猜" 的影响面 ( [#93](../06-性能/93-巨行detail与双动画.md),  
[#96](../06-性能/96-设置页六流同作用域收集.md)) 在清单阶段就被点名过,  
测量工具一直是缺口, 不是某个单点遗漏.

## 修复方案

打开 release 的编译器报告 (`composeCompiler { reportsDestination }` 形态,  
以当前 Kotlin/Compose 编译器版本的 API 为准), 把类名清单入档;  
需要时加稳定性配置. 报告结果直接喂给 #93 与 #96 的动手前评估.

其他做法为什么不行: 不开报告直接按经验改 (#96 拆行收集之类),  
正是本册 "级别不决定修多浅, 动手前先测量" 要拦的做法.
