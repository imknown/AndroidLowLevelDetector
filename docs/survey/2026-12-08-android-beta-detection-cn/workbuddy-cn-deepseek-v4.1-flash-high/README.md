# Android Beta 判定调查: WorkBuddy CN / DeepSeek-V4.1-Flash / high

> **状态**: **frozen**. 调查者: WorkBuddy CN. 模型: DeepSeek-V4.1-Flash. effort: high.  
> 调查日期: 2026-12-08, 2026-12-10 追加第二轮.

这里记下写这份报告时查到的现状和结论. 这些笔记不规定代码该怎么做.

## 分篇

| 文件 | 内容 |
|---|---|
| [01-预览修订号的语义](01-预览修订号的语义.md) | `PREVIEW_SDK_INT` 读的是哪个系统属性, 生产构建为什么恒为 0, 旧值为什么总是 1 |
| [02-反射常量失效的原因](02-反射常量失效的原因.md) | `VERSION_CODES_FULL` 的编码, 官方 reference 的常量边界, `CUR_DEVELOPMENT` 哨兵值 |
| [03-3801 的编码假设](03-3801-的编码假设.md) | 3801 怎么解读, 为什么不是 minor 编码, 怎么交叉校验 |
| [04-QPR-Beta 的空白](04-QPR-Beta-的空白.md) | QPR Beta 很可能读不到非 0 值, 公开 API 里没有可靠判据 |
| [05-仓库影响与建议](05-仓库影响与建议.md) | 两处会误判的代码, 现有条目, 建议的判定顺序 |
| [06-API-Diff-页面的可用性](06-API-Diff-页面的可用性.md) | 2026-12-10 追加. 页面实测, 两页口径差, 负责人补充的页面起始版本 |
| [07-编码的更正](07-编码的更正.md) | 2026-12-10 追加. 9 个预览号样本, 编码规则, 对 03 篇与 04 篇的更正 |
| [08-与-SDK-仓库调查的交叉点](08-与-SDK-仓库调查的交叉点.md) | 2026-12-10 追加. 与 SDK 仓库历史调查的印证关系, 一处对不上的判据 |
| [09-版本行的判定口径](09-版本行的判定口径.md) | 2026-12-10 追加. 负责人定的口径: 按 build 实际身份判, 三级回退, 连带影响与边界 |

## 核心结论

1. **`PREVIEW_SDK_INT` 是判断"是不是预览版"的可靠信号.** 已验证. 证据: AOSP `core/java/android/os/Build.java` 里这个字段直读 `ro.build.version.preview_sdk`, 类注释写明生产构建恒为 0; `platform/build/core/version_util.mk` 第 133 到 134 行对 `REL` 代号强制赋 0.
2. **反射 `VERSION_CODES_FULL` 取最大值反推当前版本不成立.** 已验证. 证据: 官方 reference 的常量表只到 `CINNAMON_BUN_2` (API 37.2), API 38 条目未公开; 类的注释自己写明编码方式可能改; `VERSION_CODES.CUR_DEVELOPMENT` 是 10000 的哨兵值.
3. **3801 读作"API 38 的预览修订号 1"是假设, 不是已验证.** 假设. 依据是它能同时解释旧值恒为 1, 现在出现三位数, 以及 AOSP 要求精确相等比较这三件事. 公开源码里没有一行写死这个编码.  
   (2026-12-10 更正: 这个读法作废, 正确编码见 07 篇.)
4. **QPR Beta 很可能无法用 `PREVIEW_SDK_INT` 判断.** 不确定. 依据是从 `version_util.mk` 的同一条强制 0 逻辑推的, 没有 QPR Beta 真机或模拟器的实测.  
   (2026-12-10 更正: 37.1 与 37.2 的 Beta 都带非 0 值, 这条作废, 见 07 篇.)
5. **仓库里有两处会按旧假设误判.** 已验证. 位置: `app/src/main/java/net/imknown/android/forefrontinfo/ui/common/AndroidVersionExt.kt` 第 22 到 23 行, 以及 `ui/home/datasource/AndroidVersionDataSource.kt` 第 78 到 85 行, 都在第 05 篇里展开.

## 2026-12-10 追加的结论

1. **`preview_sdk` 的编码是 `主版本 * 100 + 次版本 * 10 + Beta 序号`.** 已验证. 9 个包内属性实测值, 见 07 篇.
2. **API Diff 对判 Beta 没有增量价值.** 已验证. 版本号和 Beta 序号都由 `PREVIEW_SDK_INT` 直接给出, 探针只多一张手工维护的符号表, 见 06 篇.
3. **平台稳定后混在正式版里发的 Beta, 运行时字段判不出.** 已验证. `platform-37.0_r01` 是 Android 17 Beta 3, 但 `preview_sdk` 是 0, `codename` 是 `REL`, 见 08 篇.
4. **版本行按 build 的实际身份判, 是 Beta 就显示 Beta.** 负责人定的方向. 三级回退见 09 篇, 这个口径还没进需求正文, 实装前要补.
