# Android SDK 仓库历史调查 (创建于 2026-12-10)

> **状态**: **living**. 这个目录收"Android SDK 仓库的历史版本, 命名规则, 版本判定与文件清理"的调查. 每多一次调查, 在下面那张表里加一行.

外层目录名上的日期只表示目录创建时间. 里面一次调查一个子目录, 子目录名按 `agent-模型-effort` 排.  
换个 agent, 换个模型, 或者换个 effort 再查一遍, 另起一个子目录, 别盖掉上一份.

| 调查者 | 模型 | effort | 调查日期 | 内容 |
|---|---|---|---|---|
| WorkBuddy CN | DeepSeek-V4.1-Flash | high | 2026-12-10 | [清单机制, 命名演变, 版本与阶段判定, 字段可得性, 文件存活, 215 条对照表](workbuddy-cn-deepseek-v4.1-flash-high/README.md) |
| imknown | 人工 | - | 2026-12-10 | [Beta 判定方式的转变, 各版本地址配对, 真机版本样本, API diff 思路](imknown-human/README.md) |

## 这轮调查查了什么

起点是负责人问某个 Android 版本的模拟器镜像与 SDK Platform 下载地址.  
顺着这条线查到了仓库的清单机制, 命名规则的四次演变, 怎么从包内属性判断版本和阶段,  
以及谷歌对旧文件的清理规律.

产出是一份覆盖 Android 4.4W 到 Android 18 Beta 1 的对照表, 96 个 Platform 包与 119 个系统镜像,  
每条都实测过存活状态, 并附上 `build.prop` 与 `source.properties` 的原值.

这些结论的落点是 Home 里那行 Android 版本: 判断是不是预览版, 对应哪个版本号, 是第几个 Beta.  
`07-对Home版本显示的适用性.md` 记了能直接用上的判据, 以及现有推导在 Android 18 Beta 上的推演问题.  
这一轮只做调查, 代码没有改动.
