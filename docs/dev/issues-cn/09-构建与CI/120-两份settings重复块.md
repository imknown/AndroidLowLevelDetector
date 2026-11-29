<a id="i120"></a>

# 120 根与 build-logic 的 settings 各写一份重复块

> 返回 [README 索引](../README.md) · [9 · 构建与 CI](../README.md#9--构建与-ci).

**严重程度: P3 | 修复难度: 低**  
**出处**: issues-cn #55 第 3 项; 已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

```kotlin
// settings.gradle.kts:36-48 与 build-logic/settings.gradle.kts:23-35
fun String.toToml() { ... }
"build".toToml(); "android".toToml(); "kotlin".toToml(); "google".toToml(); "thirdParty".toToml()
// 差别只有 toml 路径前缀: "gradle/toml/" vs "../gradle/toml/"
// google() 内容过滤还在根文件的 pluginManagement (:9-15) 与 dependencyResolutionManagement (:24-30) 各一份
```

加一个 catalog 或改过滤规则要记得改两到三处.

## 直接原因

build-logic 是独立构建 (`includeBuild`), 它的 settings 无法复用根 settings 的代码,  
于是整段复制.

## 根本原因

两处需要 "同一份事实" (catalog 清单与仓库过滤), 而 Gradle 的两个 settings 文件  
之间没有共享机制, 复制是默认解.

## 修复方案

把注册逻辑提到一个共享的 Kotlin 源文件 (build-logic 与根 settings 都能引用的  
形态, 如 precompiled script plugin 或公共源目录), 两处调用;  
最小做法是在两块加互指注释, 声明 "改这里必须同步改那边".

其他做法为什么不行: 只同步注释是弱约束; 删掉 build-logic 侧的 catalog  
(它只需要编译 convention 插件) 要先证明 convention 编译不需要那些 catalog,  
是行为改动不是清理.
