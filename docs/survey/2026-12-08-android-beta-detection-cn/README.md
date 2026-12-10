# Android Beta 判定调查 (创建于 2026-12-08)

> **状态**: **living**. 这个目录收"怎么判断当前系统是不是 Beta 版, 具体是哪个 Beta 版"的调查. 每多一次调查, 在下面那张表里加一行.

外层目录名上的日期只表示目录创建时间. 里面一次调查一个子目录, 子目录名按 `agent-模型-effort` 排.  
换个 agent, 换个模型, 或者换个 effort 再查一遍, 另起一个子目录, 别盖掉上一份.

| 调查者 | 模型 | effort | 调查日期 | 内容 |
|---|---|---|---|---|
| WorkBuddy CN | DeepSeek-V4.1-Flash | high | 2026-12-08 | [预览修订号的作用, 反射常量失效的原因, 3801 的编码假设, QPR 的空白, 仓库影响与建议](workbuddy-cn-deepseek-v4.1-flash-high/README.md) |
| WorkBuddy CN | Step-5 | high | 2026-12-08 | [本机平台包与模拟器镜像证据, 反射常量边界, 官方语义, QPR 区分, 仓库建议](workbuddy-cn-step-5-high/README.md) |
| WorkBuddy CN | DeepSeek-V4.1-Flash | high | 2026-12-10 | [第二轮: API Diff 页面实测, 3801 编码由 9 个样本定案, 与 SDK 仓库调查的交叉点, 版本行的判定口径](workbuddy-cn-deepseek-v4.1-flash-high/README.md) |

## 这轮调查查了什么

负责人问的三件事: 反射 `Build.VERSION_CODES_FULL` 拿当前版本是不是已经失效, 是否改用 `Build.VERSION.PREVIEW_SDK_INT`, 以及 3801 是不是"API 38 Beta 1".

一手数据只有一个: Android 18 Beta 1 模拟器上读到 `PREVIEW_SDK_INT` 等于 3801. 其余靠 AOSP 源码和官方 reference 核对.

## 2026-12-10 追加的第二轮

起因是负责人问能不能用 API Diff 判 Beta. 查下来三件事:

- `/all-diffs` 与 `/statistics` 是 Android 18 起才有的页面, 早期只有 `/changes`. 这一条由负责人补充.
- 9 个包内 `preview_sdk` 样本把编码定成 `主版本 * 100 + 次版本 * 10 + Beta 序号`, 03 篇的假设作废.
- 8 个 QPR Beta 样本都带非 0 值, 04 篇"QPR Beta 很可能读 0"作废.
- 负责人定了版本行的口径: 按 build 的实际身份判, 是 Beta 就显示 Beta, 见 09 篇.

新结论落在同一子目录的 06 到 09 四篇. 这一轮只做调查, 没有实装.
