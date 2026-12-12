# Android 18 Beta 1 适配调查

> 状态: **frozen**. 这是 2026-12-07 查到的 Android 18 Beta 1 适配情况, 写下后不改.  
> 本次调查只读官方网页和仓库代码, 没有安装 Android 18 SDK, 没有改任何构建配置或代码, 没有跑构建.  
> 调查方法与报告格式按 [21-升级调查与报告规范](../../../../agents-cn/21-升级调查与报告规范.md).

调查者: TRAE CN; 模型: MiniMax-M3.1-Flash; effort: high; 调查日期: 2026-12-07.

## 分篇索引

- [01-版本线](01-版本线.md): Android 18 这条线上已经公开了什么, 时间表怎么排, 本仓库现在的基线在哪里.
- [02-逐版本变更](02-逐版本变更.md): Beta 1 的新增, 行为变化与默认值, 废弃与移除, 已知问题, 每条后面标本仓库用不用.
- [03-兼容矩阵](03-兼容矩阵.md): 每个组件的项目值, 目标要求, 证据和核实程度.
- [04-本仓库影响](04-本仓库影响.md): 撞得上的调用点, 分阶段的适配建议, 验收与回退, 还没定的事.

## 核心结论

1. Android 18 是 API 级别 38 的年度主要 SDK 版本, Beta 1 的官方发布日是 2026-12-03, 构建号 `DP21.261120.006`.  
   核实程度: **已验证**, 证据是官方 [版本说明](https://developer.android.com/about/versions/18/release-notes) 页首的表格.

2. 这次升级对本仓库的真正门槛在工具链, 不在应用代码.  
   官方 AGP 9.5 与 AGP 9.6 的兼容性表都写明最高支持 API 级别 37, 而 Android 18 的预览 SDK 是 38.  
   核实程度: **已验证**, 证据是 [AGP 9.5 发布说明](https://developer.android.com/build/releases/gradle-plugin) 和  
   [AGP 9.6 发布说明](https://developer.android.com/build/releases/agp-9-6-0-release-notes) 的兼容性一节.

3. Robolectric 还没有 API 38 的运行时包, `targetSdk` 一旦切到 38, 仓库里的 JVM 单测会先卡在 Robolectric 上.  
   核实程度: **已验证**, 证据是 [Robolectric 兼容表](https://robolectric.org/compatibility_table) 最后一行是 4.18 对应 API 24 到 37,  
   以及 Maven Central 上 `org.robolectric:android-all-instrumented` 没有任何 `18-*` 版本 (查 `v:18*` 返回 0 条).

4. 应用自身撞上的 Android 18 行为变化很少, 逐条比对下来没有直接阻塞项.  
   仓库的 manifest 里没有 service, 不托管 WebView, 不用相机, NFC, 登录和 FCM, 也不发 `ACTION_SEND` 一类需要隐式 URI 授权的 intent.  
   核实程度: **已验证**, 证据是 [app/src/main/AndroidManifest.xml](../../../../../app/src/main/AndroidManifest.xml) 与全仓 grep.

5. 有三处反射要盯: `base/src/main/java/net/imknown/android/forefrontinfo/base/property/impl/PropertyDefault.kt` 里的  
   `android.os.SystemProperties`, `app/src/main/java/net/imknown/android/forefrontinfo/ui/home/repository/HomeRepository.kt` 里的  
   `android.webkit.WebViewUpdateService` 与 `WebViewProviderInfo`, 以及  
   `app/src/main/java/net/imknown/android/forefrontinfo/ui/prop/datasource/PropertiesDataSource.kt` 里的  
   `java.util.Properties` 私有字段 `defaults`.  
   前两处是受限非 SDK 接口, 第三处正好落在 Android 18 "对 `java.lang.*` 与 `java.util.*` 私有字段的反射访问" 这一条里.  
   核实程度: 代码事实 **已验证**, 在 Android 18 上的实际表现 **不确定**, 要实测.

6. 官方把 "计划内的应用破坏性行为变更" 放在 Android 18 这一轮里, 但同时说这一系列季度版本中只有第 2 季度那个版本会引入计划内的破坏性变更.  
   这两句话的关系本报告没有定论, 它决定 `targetSdkPreview` 什么时候切才有意义.  
   核实程度: 两句原文 **已验证**, 相互关系 **假设**.

7. 用预览 SDK 编译这条路本身就有已知问题: 官方写明 build-tools 38.0.0 rc1 无法针对 Beta 版 38 SDK 构建, 绕法是改用旧版 build tools.  
   仓库的 build tools 键位在 `gradle/toml/build.toml` 的 `buildToolsPreview`, 现在的值比官方举的绕法示例还旧一档.  
   核实程度: 已知问题 **已验证**, 仓库的值 **已验证**, 旧一档的 build tools 能不能编过 **不确定**.
