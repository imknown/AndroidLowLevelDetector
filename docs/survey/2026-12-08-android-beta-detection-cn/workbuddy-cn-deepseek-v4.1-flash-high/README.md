# Android Beta 判定调查: WorkBuddy / DeepSeek-V4.1-Flash / high

> **状态**: **frozen**. 调查者: WorkBuddy. 模型: DeepSeek-V4.1-Flash. effort: high.  
> 调查日期: 2026-12-08.

这里记下写这份报告时查到的现状和结论. 这些笔记不规定代码该怎么做.

## 分篇

| 文件 | 内容 |
|---|---|
| [01-预览修订号的语义](01-预览修订号的语义.md) | `PREVIEW_SDK_INT` 读的是哪个系统属性, 生产构建为什么恒为 0, 旧值为什么总是 1 |
| [02-反射常量失效的原因](02-反射常量失效的原因.md) | `VERSION_CODES_FULL` 的编码, 官方 reference 的常量边界, `CUR_DEVELOPMENT` 哨兵值 |
| [03-3801 的编码假设](03-3801-的编码假设.md) | 3801 怎么解读, 为什么不是 minor 编码, 怎么交叉校验 |
| [04-QPR-Beta-的空白](04-QPR-Beta-的空白.md) | QPR Beta 很可能读不到非 0 值, 公开 API 里没有可靠判据 |
| [05-仓库影响与建议](05-仓库影响与建议.md) | 两处会误判的代码, 现有条目, 建议的判定顺序 |

## 核心结论

1. **`PREVIEW_SDK_INT` 是判断"是不是预览版"的可靠信号.** 已验证. 证据: AOSP `core/java/android/os/Build.java` 里这个字段直读 `ro.build.version.preview_sdk`, 类注释写明生产构建恒为 0; `platform/build/core/version_util.mk` 第 133 到 134 行对 `REL` 代号强制赋 0.
2. **反射 `VERSION_CODES_FULL` 取最大值反推当前版本不成立.** 已验证. 证据: 官方 reference 的常量表只到 `CINNAMON_BUN_2` (API 37.2), API 38 条目未公开; 类的注释自己写明编码方式可能改; `VERSION_CODES.CUR_DEVELOPMENT` 是 10000 的哨兵值.
3. **3801 读作"API 38 的预览修订号 1"是假设, 不是已验证.** 假设. 依据是它能同时解释旧值恒为 1, 现在出现三位数, 以及 AOSP 要求精确相等比较这三件事. 公开源码里没有一行写死这个编码.
4. **QPR Beta 很可能无法用 `PREVIEW_SDK_INT` 判断.** 不确定. 依据是从 `version_util.mk` 的同一条强制 0 逻辑推的, 没有 QPR Beta 真机或模拟器的实测.
5. **仓库里有两处会按旧假设误判.** 已验证. 位置: `app/src/main/java/net/imknown/android/forefrontinfo/ui/common/AndroidVersionExt.kt` 第 22 到 23 行, 以及 `ui/home/datasource/AndroidVersionDataSource.kt` 第 78 到 85 行, 都在第 05 篇里展开.
