# 收齐对照

> 状态: **living**. 三张表的字段见 [21-升级调查与报告规范](../../../agents-cn/21-升级调查与报告规范.md) 的 `运行清单与对照表` 一节.

只收了一份报告, 没有多份可以互相对照. 这份报告自己内部对得上的结论进共识表;  
官方说法之间, 或者官方说法跟实跑结果对不上的, 进冲突表; 没查到或者没查完的, 进缺口表.

## 共识表

| 结论 | 支持报告 | 证据 | 核实程度 |
|---|---|---|---|
| Android 18 Beta 1 就是 API level 38, 2026-12-03 发布 | [调查 README](README.md), [01-版本线](01-版本线.md) | 发布说明, GSI 发布说明, Reddit 帖, 本机 SDK 平台包的 `build.prop` | 已验证 |
| Beta 1 是 Android 18 这条线的第一个公开版本 | [01-版本线](01-版本线.md) | Beta 1 博客第一段 "the first Beta of Android 18"; SDK 仓库清单里 Android 18 的平台包只有 `platforms;android-38.0-beta1` | 已验证 |
| 仓库里该写 `compileSdkPreview = "38.0-beta1"` | [03-兼容矩阵](03-兼容矩阵.md) | 平台包 `package.xml` 里的 `path="platforms;android-38.0-beta1"`; 试编译组装通过 | 已验证 |
| AGP 能对着 Beta 1 的 SDK 编译, 带一条没测过的警告 | [04-本仓库影响](04-本仓库影响.md) | 试编译日志里的警告原文 | 已验证 |
| 预览模式下 Robolectric 测试类全部报错 | [02-逐版本变更](02-逐版本变更.md), [04-本仓库影响](04-本仓库影响.md) | 源码 `DefaultSdkPicker.java` 第 93 行和第 118 到 121 行; 试编译日志 `Package targetSdkVersion=10000 > maxSdkVersion=37` | 已验证 |
| Beta 1 的 SDK 平台包里没有 API 38 的 `Build.VERSION_CODES` 常量 | [03-兼容矩阵](03-兼容矩阵.md) | 对 `android.jar` 跑 `javap -constants`; API diff 报告的名单里没有 `android.os.Build` | 已验证 |
| 从 SDK 37.2 到 Beta 1, API diff 一共 118 项: 新增 30, 改动 28, 移除 60; 移除的 60 项全是 `android.adservices.ondevicepersonalization` 这一个包 | [02-逐版本变更](02-逐版本变更.md) | API diff 报告的总数一行; 字母总表逐行数过 | 已验证 |
| 应用代码里撞上行为变化的调用点有三处; API diff 动到的包在三个模块的 main 源集里 0 处引用 | [04-本仓库影响](04-本仓库影响.md) | `PropertiesDataSource.kt` 第 16 到 21 行, `PropertyDefault.kt` 第 6 到 18 行, `HomeRepository.kt` 第 733 到 742 行; grep 结果 | 已验证 |

## 冲突表

| 议题 | 各方结论 | 证据 | 判定归属 |
|---|---|---|---|
| build tools 38.0.0 rc1 配 Beta SDK 会不会编不过 | 发布说明: "will fail"; Reddit 帖: "may fail"; 本仓库实跑: 四条命令的结果跟用旧版一样 | 发布说明的已知问题一节; Reddit 帖; [04-本仓库影响](04-本仓库影响.md) 的试编译结果 | 负责人定了: `buildToolsPreview` 改成 `38.0.0-rc1` |
| Beta 1 的构建号 | 博客写 `DP21.261120.004`; 发布说明, GSI 发布说明, 本机平台包都是 `DP21.261120.006` | 四个来源并排, 在 [01-版本线](01-版本线.md) | 不用判: 以发布说明和本机包为准 |
| `compileSdkPreview` 的写法 | 官方文档示例写 `"Dev"`; 本机平台包目录叫 `android-38.0-beta1` | SDK 安装页; 平台包的 `package.xml` | 不用判: 实跑通过的是 `"38.0-beta1"` |

## 缺口表

| 缺项 | 影响 | 归属 | 下一步 |
|---|---|---|---|
| 模拟器上的行为对照没做 | 验收标准里的设备一项是空的 | 负责人开模拟器, 主 agent 测 | 模拟器起来后量检测快照和启动时间 |
| 基线里的真机检测快照和启动时间没量 | 验收时没有对照的数字 | 主 agent | 同上, 先量基线再切版本 |
| release 包的 `dex2oat` 检查没做 | 第三方库有没有值类型加锁不知道 | 主 agent | 模拟器起来后对 release 包跑 |
| SDK 平台包的校验和没核 | 供应链一项没闭环 | 负责人 | 在 SDK Manager 里核, 或者说明不核 |
| AGP 哪个版本会官方支持 API 38 | 现在只能按超出官方表用 | 主 agent | Platform Stability 前后重查 AGP 发布说明 |
| CI 在预览模式下能不能自己下载预览平台包 | 预览模式进 CI 的话可能红 | 主 agent | 要验证得推一个临时分支, 先问负责人 |
| AGP 在试编译里实际调没调 rc1 里的工具 | "没复现"的结论不够硬 | 主 agent | 默认日志里看不到 build tools 的路径; 带上 `--info` 再跑一轮预览模式 |
| Robolectric 什么时候支持 API 38 | 以后 targetSdk 升到 38 时, 单测会卡在这里 | 主 agent | 上游按每个 SDK 级别开一张支持单, 34, 35, 36 三张都已关闭; 2026-12-05 搜标题带 38 的 issue 是 0 条 (同样搜 37 是 6 条), 以后重搜 |
| API diff 里每个成员的详情页没逐个读 | 改动的 28 项具体改了什么签名没看 | 主 agent | 本仓库 0 处引用, 暂不读; 以后用到再读 |
