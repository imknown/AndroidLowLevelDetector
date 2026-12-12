# Android 18 Beta 1 SDK 升级调查

> 状态: **frozen**. 结论按写下时查到的现状记; 后来的更正留在原处, 不回改.

| 项 | 值 |
|---|---|
| 调查者 | ZCode |
| 模型 | GLM-5.4 |
| effort | high |
| 调查日期 | 2026-12-05 |

## 调查范围

负责人给的任务原话, 管范围的是这三段:

- "compileSdkPreview 和 targetSdkPreview 等 能改的都改一下, 也可以用 38.0.0 rc1 测试一下, 看看官方说的对不对."
- "isPreview 不要提交, 那个是我本地测试用的. 还没设计好, 未来可能要变."
- "试编译, 不提交"

公共目标: 核对项目能不能把预览版用的 SDK 值对准 Android 18 Beta 1, 把代价, 退路和还没定的事写清.

- 对象: 把 [gradle/toml/build.toml](../../../../../gradle/toml/build.toml) 里预览版用的 key 对准 Android 18 Beta 1.  
  `isPreview` 保持 false 进仓库, 它是负责人本地测试时才翻的开关.
- 版本线: Android 18 Beta 1 是这条线上第一个公开的 Beta (博客第一段; SDK 仓库清单里也只有这一个  
  Android 18 的平台包); 后面的 Beta, Platform Stability 和正式版都还没发布.
- 基线: 调查开始时仓库在分支 `jetpack-compose-docs` 的提交 `c9049bed` 上, 工作树干净.  
  `last-good` 标记不打, 拿这个起点提交代替.
- 独立性: 只开了这一份. 自己的核对做完之后, 在另外三份调查里读过索引页或者 grep 过关键词对答案:  
  `docs/survey/archived/2026-10-30-agp-survey-cn/` (AGP 调查),  
  `docs/survey/archived/2026-12-02-upgrade-survey-cn/` 和 `docs/survey/archived/2026-12-05-kotlin-2.5.0-upgrade-cn/` (两份升级调查).  
  没有引用它们的结论, 也没有把它们的结论标成已验证.

## 任务与决定

驱动力四条, 优先级没排:

- 提前适配: 早点在 Android 18 上跑应用, 早发现问题.
- 检测要用新 SDK: 检测条目要读新的版本常量或者新 API.
- 预览版的值别落后: 本地随手能编最新的 Beta.
- 检验 [20-版本升级工作流](../../../../agents-cn/20-版本升级工作流.md) 能不能自动触发, 照预期工作.

中止条件三条:

1. Android Gradle Plugin (AGP) 对着 Beta 1 的 SDK 编不过, 换成 `androidGradlePlugin-canary` 指的版本  
   (`gradle/toml/android.toml` 里 canary 渠道的 AGP) 也编不过: 停下来, 等 Platform Stability.
1. 预览模式下装出来的 APK 在模拟器上起不来, 或者三页检测结果大面积不对: 停下来报告.
1. Robolectric 单测在预览模式下全红: 不算中止, 提交状态不受影响; 先接受, 记成遗留项.

负责人结论:

- GO: "能改的都改一下".
- 目标版本: Android 18 Beta 1.
- 用预览版: 是, 只在本地; `isPreview` 不提交.
- 采纳范围: 预览版用的 key.
- build tools: `buildToolsPreview` 改成 `"38.0.0-rc1"`.
- 调查报告先 review, 再定方案.
- `minSdk` 和 `targetSdk` (不带 Preview 后缀的两个 key) 都不动: 正式版还没发布, 预览版的值只能走带 Preview 后缀的 key.
- 删旧: 不删, 这次没有要删的东西.

## 版本线

一句话: Android 18 Beta 1 (2026-12-03) 之后大约每两周一版, Platform Stability 定在 2027 年 2 月,  
正式版在 2027 年第二季度. 细表在 [01-版本线](01-版本线.md).  
预览版 SDK 没有支持期; 现在对着的 Android 17 那个 Beta 版, 早被后续版本顶替.

## 核心结论

1. **已验证**: Android 18 Beta 1 就是 API level 38, 2026-12-03 发布, 构建号 `DP21.261120.006`.  
   证据: 发布说明首页的表格, GSI 发布说明的下载一节, 本机 SDK 平台包的 `build.prop`.
1. **已验证**: 仓库里对应的写法是 `compileSdkPreview = "38.0-beta1"`, `targetSdkPreview` 不用改.  
   证据: 平台包 `package.xml` 里的 `path="platforms;android-38.0-beta1"`; 试编译组装通过;  
   合并后的清单里是 `android:targetSdkVersion="DEV"`.
1. **已验证**: AGP 9.5 和 9.6 的发布说明都写最高支持到 API level 37, 用 Beta 1 的 SDK 属于超出官方表.  
   试编译时 AGP 也给了警告, 原文在 [04-本仓库影响](04-本仓库影响.md).
1. **已验证**: 预览模式下 app 的 20 个 Robolectric 测试类全部报错, 报错是 `Package targetSdkVersion=10000 > maxSdkVersion=37`.  
   原因在 Robolectric 4.18.1 的源码: 代号字符串一律当成 10000. 开发分支还是这套逻辑.  
   同一个文件里, 配置了 sdk 就不做 targetSdk 的检查 (`DefaultSdkPicker.java` 第 113 到 134 行).
1. **已验证**: 官方那条 "build tools 38.0.0 rc1 配 Beta SDK 编不过" 在本仓库没复现, 四条命令的结果跟用旧版一样.  
   没核的地方: AGP 实际调没调 rc1 里的工具.
1. **已验证**: Beta 1 的 SDK 平台包里 `Build.VERSION_CODES` 最大还是 `CINNAMON_BUN`, 没有 API 38 的常量.  
   证据: 对 `android.jar` 跑 `javap -constants`.
1. **已验证**: 应用代码里撞上 Android 18 行为变化的调用点有三处, 都在用反射; 提交状态下的配置不变.  
   逐条在 [04-本仓库影响](04-本仓库影响.md) 的 `特性使用` 一节.
1. **假设**: CI 在预览模式下能自己下载预览平台包. 依据: 工作流里没有装平台包的步骤, 现在靠 Gradle 自动下载;  
   没在 CI 上跑过.
1. **已验证**: 从 SDK 37.2 到 Beta 1, API diff 一共 118 项: 新增 30, 改动 28, 移除 60.  
   移除的 60 项全是 `android.adservices.ondevicepersonalization` 这一个包. 证据: 报告页的总数一行, 字母总表逐行数过.  
   本仓库三个模块的 main 源集对动到的包 0 处引用 (grep).
1. **不确定**: AGP 在试编译里实际调没调 rc1 里的工具; Reddit 评论区里的用户反馈没核实.

## 分篇索引

| 分篇 | 内容 |
|---|---|
| [01-版本线](01-版本线.md) | 公开的版本, 日期, 类型, 官方入口 |
| [02-逐版本变更](02-逐版本变更.md) | Beta 1 的新增, 行为变化, 废弃, 已知问题; 先中立列全, 再标本仓库用不用 |
| [03-兼容矩阵](03-兼容矩阵.md) | 每个组件的项目值, 目标版本要求, 证据, 核实程度 |
| [04-本仓库影响](04-本仓库影响.md) | 开关, 特性使用, 试编译结果, 实施建议, 验收与回退, 还没定的事 |

## 来源

官方页面都读的 developer.android.google.cn 英文版.

- Android 18 发布说明: https://developer.android.google.cn/about/versions/18/release-notes
- Beta 1 博客: https://developer.android.google.cn/blog/posts/the-first-beta-of-android-18
- SDK 安装页: https://developer.android.google.cn/about/versions/18/setup-sdk
- 总览: https://developer.android.google.cn/about/versions/18/overview
- 迁移: https://developer.android.google.cn/about/versions/18/migration
- 新特性与行为变化: https://developer.android.google.cn/about/versions/18/features-and-changes
- 获取方式: https://developer.android.google.cn/about/versions/18/get
- 设备: https://developer.android.google.cn/about/versions/18/devices
- 反馈: https://developer.android.google.cn/about/versions/18/feedback
- GSI 发布说明: https://developer.android.google.cn/about/versions/18/gsi-release-notes
- AGP 9.5 发布说明: https://developer.android.google.cn/build/releases/gradle-plugin
- AGP 9.6 预览版发布说明: https://developer.android.google.cn/build/releases/agp-9-6-0-release-notes
- SDK Build Tools 发布说明: https://developer.android.google.cn/studio/releases/build-tools
- Android Studio 预览版下载页: https://developer.android.google.cn/studio/preview
- API diff 报告 (SDK 37.2 到 Beta 1): https://developer.android.google.cn/sdk/api_diff/d-beta1/all-diffs
- API diff 总览页: https://developer.android.google.cn/sdk/api_diff/d-beta1
- SDK 仓库清单: https://dl.google.com/android/repository/repository2-3.xml
- Android 17 QPR2 进 AOSP 的博客: https://developer.android.com/blog/posts/android-17-qpr-2-is-live-in-aosp
- Robolectric 兼容表: https://robolectric.org/compatibility_table/
- Robolectric 4.18.1 的源码 (`DefaultSdkPicker.java`, `VersionCalculator.java`, `AndroidManifest.java`):  
  https://github.com/robolectric/robolectric/tree/robolectric-4.18.1
- NDK 发布标签: https://github.com/android/ndk/releases
- Robolectric 的 issue 跟踪器 (搜标题, 看三张支持单的状态): https://github.com/robolectric/robolectric/issues
- Reddit 帖 (用浏览器读的): https://www.reddit.com/r/android_beta/comments/1yd0h9q/android_18_beta_1_now_available/

读到什么程度: Reddit 帖只读了正文和首屏评论, NDK 只核了标签名, SDK 仓库清单只核了包名;  
API diff 读了总览页和字母总表, 每个成员的详情页没逐个读.
