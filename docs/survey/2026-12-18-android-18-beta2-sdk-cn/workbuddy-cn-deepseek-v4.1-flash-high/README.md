# Android 18 Beta 2 SDK 适配调查

> 状态: **frozen**. 结论按写下时查到的现状记; 后来的更正留在原处, 不回改.

| 项 | 值 |
|---|---|
| 调查者 | WorkBuddy CN |
| 模型 | DeepSeek-V4.1-Flash |
| effort | high |
| 调查日期 | 2026-12-18 |

## 调查范围

- 范围: 项目已把预览键对准 Android 18 Beta 1 (提交 `4dc0bd2e`), 这次查 Beta 1 到 Beta 2 的版本变化,  
  把 `gradle/toml/build.toml` 的预览键对准 Beta 2, 并在临时 worktree 做构建和 lint 验证.  
- 对象: 官方发布说明, 官方 API diff, 本机 SDK 的平台包和 build-tools 包, 仓库的平台 API 使用面.
- 基线: 分支 `develop` 的提交 `b77b17fd`.
- 两档说法沿用 Beta 1 调查: 提交状态是 `isPreview = "false"` 的那档, 预览模式是 `isPreview = "true"` 的那档.
- 来源和核实程度: 见各分篇, 核心结论逐条标了核实程度.

## 分篇索引

| 分篇 | 内容 |
|---|---|
| [01-版本线](01-版本线.md) | Beta 1 与 Beta 2 的日期和构建号, 本机 Beta 2 平台包的属性, 官方工具链要求 |
| [02-逐版本变更](02-逐版本变更.md) | Beta 2 的修复和已知问题, d-beta1 到 d-beta2 的 API 差异, 仓库使用面 |
| [03-兼容矩阵](03-兼容矩阵.md) | 各组件项目值, Beta 2 要求, 证据和核实程度 |
| [04-本仓库影响](04-本仓库影响.md) | 改了哪两行, 预览模式与提交状态的验证结果, 回退 |

## 核心结论

1. **已验证**: Android 18 Beta 2 在 2026-12-17 发布, 构建号 `DP21.261204.009`, 安全补丁 2026-12-05.  
   官方发布说明里 Beta 2 只列修复项和退出 Beta 计划的已知问题, 没有新特性段落.  
2. **已验证**: 本机平台包 `platforms/android-38.0-beta2` 的 `AndroidVersion.ApiLevel=37.2`, `CodeName=DEV`,  
   `ExtensionLevel=25`, `PreviewSdkInt=3802`, `BetaVersion=2`; `android.jar` 仍没有 API 38 常量.  
3. **已验证**: 官方仓库有 `platforms;android-38.0-beta2` 和 `build-tools;38.0.0-rc2`, 本机本轮装上 rc2.
4. **已验证**: d-beta1 到 d-beta2 的 API 差异统计是 198 新增, 115 变更, 26 移除 (顶层元素);  
   移除集中在 7 个 `android.adservices.*` 包. 仓库不用这些包, 现有平台 API 用法也不在差异成员里.  
5. **已验证**: `gradle/toml/build.toml` 只改两行: 第 6 行 `buildToolsPreview` 指向 `38.0.0-rc2`,  
   第 12 行 `compileSdkPreview` 改成 `38.0-beta2`. `isPreview`, `compileSdkExtension`, `targetSdkPreview` 都没动.  
6. **已验证**: 预览模式下 `assembleFossDebug` 和 `lintFossDebug` 通过; 提交状态四条 CI 全过,  
   单测 25 个类 112 个用例加 `base` 1 个类 4 个用例, 0 失败. AGP 的预览平台警告照旧出现, 属超出官方兼容表.  
7. **假设**: 预览模式下 Robolectric 单测仍会红, 这次没重跑, 沿用 Beta 1 的实测结论.
8. **已验证**: 本机没装 Beta 2 系统镜像, 仪器测试和界面走查没做; 负责人在其它电脑构建过, 结果没问题.

## 来源

- 官方发布说明: https://developer.android.google.cn/about/versions/18/release-notes
- API 差异与统计: https://developer.android.google.cn/sdk/api_diff/d-beta2-incr  
  和 https://developer.android.google.cn/sdk/api_diff/d-beta2  
- AGP 发布说明: https://developer.android.google.cn/build/releases/agp-9-6-0-release-notes
- 本机 SDK: `platforms/android-38.0-beta2` 与 `build-tools/38.0.0-rc2` 的 `source.properties`, `build.prop`,  
  `android.jar`  
- 仓库: `gradle/toml/build.toml`, `build-logic` 的 `KotlinAndroid.kt`, 全仓 `.kt`/`.xml`/`.kts`/`.toml` 检索
- 运行结果: 临时 worktree 里的 Gradle 日志, 测试结果 XML, lint 输出, `aapt2 dump badging`
