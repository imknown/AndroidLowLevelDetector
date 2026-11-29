<a id="i119"></a>

# 119 版本目录里的无消费者条目

> 返回 [README 索引](../README.md) · [9 · 构建与 CI](../README.md#9--构建与-ci).

**严重程度: P3 | 修复难度: 低**  
**出处**: issues-cn #55 第 2 项; 已按当前代码重新核实 (2026-11-29, 逐条已验证).

## 问题核心代码

```toml
# android.toml:8-9
androidGradlePlugin-beta = "9.5.3"      # 与在用的 androidGradlePlugin 同号, 零引用
androidGradlePlugin-canary = "9.6.0-alpha06"   # 零引用
# build.toml:16  compileSdkExtension: 唯一代码引用是 KotlinAndroid.kt:40 的注释行
# kotlin.toml:28  compose-gradlePlugin: 唯一引用是 convention/build.gradle.kts:18 的注释行
# google.toml:28  [bundles] firebase: 零 findBundle 消费 (Firebase 三件套逐个 findLibrary 挂)
```

(原 #55 提到的 preview 系列条目已更正: `compileSdkPreview` / `targetSdkPreview` /  
`buildToolsPreview` 被 `KotlinAndroid.kt:34,46,55` 的 `isPreview` 分支读取,  
当前 `isPreview = "false"` 走不到, 见 [#06](../01-架构与分层/06-技术栈缺口.md) 的更正.)

## 直接原因

这些条目是为 "升级演练" 或 "预留" 写的, 写下后没有消费者也没有删除机制.

## 根本原因

catalog 没有 "条目必须有消费者" 的卫生习惯; 约定只说 "依赖只放 catalog",  
没说 "catalog 不收没人用的".

## 修复方案

在 catalog 里删 (约定是 "catalog 内没消费者的条目在 catalog 里删,  
不把坐标搬回模块脚本"); `firebase` bundle 要么让插件改用 `findBundle`, 要么删 bundle.

其他做法为什么不行: 保留 beta/canary 条目当 "升级预告", 版本值会静默过期  
(它已经与在用版本同号), 预告意义已失.
