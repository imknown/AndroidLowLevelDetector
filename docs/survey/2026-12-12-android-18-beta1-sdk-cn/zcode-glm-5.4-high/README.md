# Android 18 Beta 1 SDK 适配验证

> 状态: **frozen**. 结论按写下时查到的现状记; 后来的更正留在原处, 不回改.

| 项 | 值 |
|---|---|
| 调查者 | ZCode |
| 模型 | GLM-5.4 |
| effort | high |
| 调查日期 | 2026-12-12 |

## 调查范围

负责人手动把预览用的键对准 Android 18 Beta 1, 在模拟器上看过四个 Tab 之后, 要求参考上一轮的调查  
[2026-12-05-android-18-beta1-sdk-cn](../../archived/2026-12-05-android-18-beta1-sdk-cn/README.md), 查项目还有没有要验证, 测试或改动的地方.

这次的目的按负责人的话记 (2026-12-12 review 时说明): 版本号改成 Android 18 Beta 1, 能编译通过, 能正常运行,  
最后 `isPreview` 保持 `false`. Robolectric 那类问题不是这次的重点.

- 对象: 提交状态下的基线, 预览模式的构建与实测, 模拟器上查到的现状, 外加一次 Android 14 设备的对照.
- 基线: 分支 `jetpack-compose-docs` 的提交 `8cf9e9f9`, 工作树带着 5 行没提交的改动, 写在 [01 篇](01-基线与提交状态.md).
- 独立性: 这一轮的任务就是核对上一轮的结论, 所以读了 12-05, 12-08, 12-10 三个调查目录.  
  引用它们的地方都写明了出处, 没有把它们的结论标成本轮的已验证.

分篇里有两个词各指一档: 提交状态是版本目录里 `isPreview = "false"` 的那一档;  
预览模式是 `isPreview = "true"` 的那一档.

## 分篇索引

| 分篇 | 内容 |
|---|---|
| [01-基线与提交状态](01-基线与提交状态.md) | 起点状态, 预览键跟 SDK 的对照, 提交状态下的 CI 四条命令和模拟器实测 |
| [02-预览模式实测](02-预览模式实测.md) | 预览模式的构建与检查, 模拟器实测, 两份三页快照逐行对照, 三处反射, 单测的两个试验 |
| [03-模拟器现状](03-模拟器现状.md) | 系统自报的版本, 版本行为什么显示错, 应用身份读不到的属性, 16 KB, 线上 lld.json |
| [04-未定项与负责人答复](04-未定项与负责人答复.md) | 负责人当天的答复, 还开着的事, 上一轮待核项的状态 |
| [05-SELinux-拒绝记录的-Android-14-对照](05-SELinux-拒绝记录的-Android-14-对照.md) | Android 14 设备跟模拟器的标签和策略文本对照, 手机日志为什么不能当证据 |

## 核心结论

1. **已验证**: 按这次的目的, 三件事都成了. 预览用的键对准了 Android 18 Beta 1; 预览模式能编译, 能在模拟器上跑;  
   `isPreview` 是 `false`, 提交状态不受影响. 证据是下面几条.
1. **已验证**: 预览用的几个键跟本机 SDK 对得上.  
   证据: 平台包的 `source.properties`; build-logic 的 `KotlinAndroid.kt` 第 30 到 63 行.
1. **已验证**: 提交状态下 CI 四条命令全过, 数字跟 12-05 那轮的基线一样. 证据: [01 篇](01-基线与提交状态.md) 的表.
1. **已验证**: 预览模式组装通过, 官方点名的 build-tools rc1 已知问题没复现. AGP 照旧警告预览版 SDK 没测过.
1. **已验证**: 两档的包在 Android 18 Beta 1 模拟器上仪器测试都是 9 个全过, 四个 Tab 排版正常.
1. **已验证**: 两份三页快照 (仪器测试 `ModelSnapshotTest` 写出的三页检测结果) 992 行里只有 7 行不同,  
   全在 Prop 页; Home 和 Others 两页逐行一样. 证据: [02 篇](02-预览模式实测.md) 的对照表.
1. **已验证**: 三处反射在两档下都能用, 没有被拦的隐藏接口. 证据: 两份三页快照和 logcat.
1. **已验证**: 预览模式的 release 包 (经过 R8) 在模拟器上编译和运行都正常.
1. **已验证**: 16 KB 对齐没问题: 模拟器页大小 16384, APK 过 zipalign 检查, 两个 .so 的 64 位段对齐是 `0x4000`.
1. **已验证**: 应用在 Android 18 Beta 1 上把版本行显示成 `17 Preview, Cinnamon Bun 2 (API 37.2)`.  
   原因是推导取反射到的最高版本常量, 而平台里还没有 API 38 的常量. 证据: [03 篇](03-模拟器现状.md) 的推导链.  
   负责人打算以后用专项 spec 改这一行, 这次不改.
1. **已验证**: 预览模式下 20 个 Robolectric 类全红; 只动测试侧的两种改法都试败了.  
   这一项不是这次的重点, 负责人接受全红. 证据: [02 篇](02-预览模式实测.md).
1. **已验证**: SELinux 拒绝应用身份读 `ro.vendor.build.security_patch` 等四条属性,  
   HOME-05 厂商那一行显示成 `**NOT FILLED**`. 这不是 Android 18 Beta 1 新带来的:  
   Android 14 设备的策略文本算下来一样 (**已验证**). 从哪个 Android 版本开始不放行, **不确定**.  
   证据: [03 篇](03-模拟器现状.md) 和 [05 篇](05-SELinux-拒绝记录的-Android-14-对照.md).
1. **已验证**: 线上 `lld.json` 先读到的版本把 38.0 写成 `Daifuku 1`, 是笔误; 负责人当天在 master 上改成了 `Daifuku`,  
   又给 `known` 补了 `38.0` 那一行. 补的这一行不改变版本行的显示. 证据: [03 篇](03-模拟器现状.md).
1. **已验证**: AGP 和 Robolectric 今天都还只官方支持到 API level 37. 证据: 官方页面, 见下面的 `来源`.
1. **追记, 已验证**: 报告交出之后, 手机上切 Enforcing 实跑没做成 (手机没有 root), 05 篇结论 2 仍是 **假设**.  
   另查到一个带 `vendor_spl` 这一项的公开方法 `SecurityStateManager.getGlobalSecurityState()`, 但在模拟器上这一项是空的.  
   证据: [05 篇](05-SELinux-拒绝记录的-Android-14-对照.md) 的 `追记 (2026-12-12 下午)` 一节.

## 来源

- 本机 SDK: 平台包 `platforms/android-38.0-beta1` 和 build-tools 包 `38.0.0-rc1` 里的  
  `source.properties`, `build.prop`, `android.jar`.
- 模拟器: Android 18 Beta 1 的 x86_64 镜像, `adb shell getprop` 和 logcat.
- 负责人的 Android 14 设备 (Nexus 5X, LineageOS 21.0): `adb shell getprop`, 界面上的文字, logcat,  
  设备上的策略文本文件.
- 本机实跑: CI 四条命令, 预览模式下的各条 Gradle 任务, 仪器测试, 三页快照.
- 仓库: 上一轮的三个调查目录; `origin/master` 上的 `app/src/main/assets/lld.json` (2026-12-12 那一版).
- 官方页面, 2026-12-12 读的英文版:
  - Android 18 发布说明: https://developer.android.google.cn/about/versions/18/release-notes
  - AGP 发布说明: https://developer.android.google.cn/build/releases/gradle-plugin
  - Robolectric 兼容表: https://robolectric.org/compatibility_table/
- 追记另用的来源 (2026-12-12 下午): 模拟器上的 `framework.jar` 和 `services.jar` (`dexdump` 反汇编); 平台包的 `api-versions.xml`;  
  官方参考页的英文版 https://developer.android.google.cn/reference/android/os/SecurityStateManager
