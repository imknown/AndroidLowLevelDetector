# Android 18 Beta 1 适配调查

> 状态: **frozen**. 调查者: TRAE CN. 模型: DeepSeek-V4.1-Flash. effort: high. 调查日期: 2026-12-07.  
> 这份调查只记录 2026-12-07 查到的官方资料和当时的仓库状态; 后来的更正留在原处.  
> 本次调查只读仓库和官方网页, 没有安装 Android 18 SDK, 预览版 Android Studio 或新 NDK, 所以没有实测编译.  
> 本次调查独立写成, 没有读取同目录其他调查子目录的内容.

## 分篇索引

- [01-版本线](01-版本线.md): 版本节点, 日期, 官方入口, 与 Android 17 QPR2 的衔接.  
- [02-逐版本变更](02-逐版本变更.md): Beta 1 的新增, 行为变化, 废弃与已知问题, 逐条标项目是否使用.  
- [03-兼容矩阵](03-兼容矩阵.md): 项目值, 目标要求, 证据, 核实程度.  
- [04-本仓库影响](04-本仓库影响.md): 影响面, 适配顺序, 验收, 回退, 待负责人定的事.  

## 核心结论

1. Android 18 是 API 38 的年度大版本; Beta 1 在 2026-12-03 或 2026-12-04 发布, Platform Stability 目标 2027-02, 稳定版计划 2027 Q2.  
   核实程度: 已验证, 证据是官方博客, 版本说明和计划概览; 发布日期与 build 号两处官方页面不一致, 见 01.  
1. 仓库当前是 compileSdk 37.2, targetSdk 37, AGP 9.5.3, Build Tools 37.0.0, Gradle 9.9.3, JDK 25, Kotlin 2.5.0, NDK r30, Robolectric 4.18.1.  
   核实程度: 已验证, 证据是 gradle/toml 和 gradle/wrapper 的对应行, 见 03.  
1. compileSdk 38 的硬门槛是构建工具链: AGP 9.6.0 官方写明最高只到 API 37, 仓库当前 9.5.3 更早; 面向 Android 18 Beta 的 AGP 最低版本没有公开页面, 需要从预览版 Android Studio 里确认.  
   核实程度: 前半句已验证, 证据是 AGP 9.6.0 发布说明; 后半句不确定, 查不到官方最低版本.  
1. Android 18 Beta 1 有一个构建已知问题: 用 Build Tools 38.0.0 rc1 无法针对 38 SDK 构建, 官方给的绕法是改用 37.0.2 这类旧版.  
   核实程度: 已验证, 证据是 Android 18 Beta 1 版本说明的已知问题一节.  
1. 仓库的 build-logic 现在用一个 `isPreview` 同时决定 compileSdk 和 targetSdk; 想先编译 38 而 target 留在 37, 需要拆开这两个开关.  
   核实程度: 已验证, 证据是 build-logic/convention/src/main/kotlin/net/imknown/android/forefrontinfo/android/KotlinAndroid.kt 第 30 到 61 行.  
1. 代码层没有发现 Android 18 的直接阻塞: 应用自身的 manifest 没有 service, 不托管 WebView, 不用相机, NFC, 登录, FCM; 行为变更大多不适用.  
   核实程度: 已验证, 证据是 app/src/main/AndroidManifest.xml 和全仓 grep 结果, 见 04.  
1. 真正要盯着的是非 SDK 接口: 项目反射 `android.os.SystemProperties`, `android.webkit.WebViewUpdateService` 和 `WebViewProviderInfo`; 另外 `java.util.Properties.defaults` 是私有字段, targetSdk 38 后可能被 OpenJDK 25 的反射限制挡住.  
   核实程度: 已验证代码里确实这么写; 在 Android 18 上会不会被挡还不确定, 需要真机或模拟器实测.  
1. Robolectric 4.18.1 对 API 38 的支持没有公开证据; targetSdk 升到 38 时, 单测可能先卡在 Robolectric.  
   核实程度: 不确定, 官方兼容表没有列 4.18.1, 发布说明也没提 API 38.  
1. 原生库只有 BinderDetector 一个, 只链接 log; NDK r31 beta 1 是当前预发布版, 不是非升不可. 2027-02-01 的 16 KB 页面要求是既有的 Play 门槛, 与 Android 18 无关, 但要一起验.  
   核实程度: NDK 和 CMake 状态已验证; 16 KB 的具体 APK 对齐状态还没在本机验, 属于假设.
