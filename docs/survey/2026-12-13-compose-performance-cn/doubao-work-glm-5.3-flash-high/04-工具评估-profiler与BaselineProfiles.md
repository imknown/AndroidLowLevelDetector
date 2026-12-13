# 工具评估: android profiler 与 Baseline Profiles

> **状态**: **frozen**. 写下的结论不改, 后来的更正留在原处.

负责人问 [android profiler 命令](https://developer.android.google.cn/tools/agents/android-cli/commands/profiler)  
和 [基准配置文件](https://developer.android.google.cn/topic/performance/baselineprofiles/overview) 能不能用上.  
评估日期: 2026-12-13, 结合本目录前三篇的实测数据.

## android profiler (systemtrace)

本机已经安装: `android.exe` 在 SDK 的 `cmdline-tools/latest/bin` 下, 版本 1.1.16919734,  
`profiler systemtrace` 子命令可用.

核实程度: 已验证 (本机执行 `android --version` 和 `android profiler --help`).

它一条命令完成抓轨迹: 捕获 CPU 调度, 线程切片, 帧生命周期, GPU 计数器和 Jetpack Compose  
组合信息, 输出标准 Perfetto 文件. 对照这次调查用的 atrace 加自写解析器:

- 数据方向相同: 这次用 atrace 也抓到了 Compose 的重组与测量布局切片, 结论不因换工具而改变.
- 它多两个维度: 帧生命周期和 GPU 计数器, 是 atrace 文本里没有的.
- 局限: 输出是 protobuf, 深入分析要靠 trace_processor 或 Android Studio; atrace 文本方案  
  可以直接 grep 和解析, 归档友好.

结论: **值得纳入以后的复测流程**, 价值是工具链升级, 不是新结论.  
核实程度: 已验证 (能力面); "以后复测用它" 是建议.

## 基准配置文件 (Baseline Profiles)

机制: 在安装时对配置文件里的代码路径做 AOT 预编译, 跳过解译和 JIT.  
官方定位是优化启动, 减少互动卡顿, 提升首次运行体验.

对照本目录的实测, 它解决不了滚动掉帧比例:

- [02-滚动掉帧调查](02-滚动掉帧调查.md) 实验二证明, JIT 热身后掉帧比例不变  
  (10.5% 对 10.9%), 只有尾部改善 (99 百分位 85 对 61 ms).  
  基准配置文件的本质就是把热身提前到安装时, 所以它对稳态滚动的作用上限就是那个尾部改善.  
  核实程度: 已验证 (实测推演).
- 只对不可调试构建生效, 而 [01-View版对照与改动复测](01-View版对照与改动复测.md)  
  坐实的体感主因在 debug 构建. 核实程度: 已验证 (官方文档 + 实测).
- release 包冷启动已是 539 到 669 ms, 追平 View 版, 启动收益的绝对值很小.  
  核实程度: 已验证 (实测).
- Foss 渠道不是 Google Play 分发. 官方文档明确: 非 Play 渠道可能不支持安装时使用配置文件,  
  收益要等后台 dexopt (通常一夜之后). 核实程度: 已验证 (官方文档); 本仓渠道的实际行为没测.
- Compose 库自身随版本发布基准配置文件, 应用自己再生成主要覆盖业务代码;  
  业务检测代码都跑在 IO 线程 (见 GLM-5.4 那次的  
  [05-检查后未发现问题的部分](../doubao-work-glm-5.4-high/05-检查后未发现问题的部分.md)),  
  与掉帧无关. 核实程度: 已验证 (官方文档); 业务代码的配置文件收益没测.

结论: **能做, 但不要指望它改善滚动掉帧比例**. 如果做, 目标定位是首次运行体验与启动,  
入口是基准配置文件 Gradle 插件加 Macrobenchmark 模块 (本仓 AGP 9.5.3 满足门槛  
`com.android.tools.build:8.0.0`, Macrobenchmark 需要 `androidx.benchmark:benchmark-macro-junit4:1.5.0+`,  
profileinstaller 需要 `1.4.1+`), 并需要新增一个 benchmark 模块.  
`docs/dev/issues-cn/01-架构与分层/06-技术栈缺口.md` 把它列为缺口且排序靠后, 实测数据支持维持该排序.  
核实程度: 已验证 (门槛与官方文档); 收益幅度是假设.
