# GraalVM Native Image: 官方立场, 第三方路线, 它对调试的影响

> **状态**: **frozen**. 写下的结论不改, 后来的更正留在原处.  
> 这一篇的依据是 2026-12-20 抓下来的页面, 页面内容以后可能变.

## 结论

- JetBrains 官方给桌面的提速路线是 AppCDS 和 AOT 缓存, 1.13.0 的发布页里没有 "GraalVM" 这个词.  
  **已验证**: 下面的官方立场一节.
- 原生镜像现在靠第三方的 Nucleus 框架, 它自述 "under active development and moves fast".  
  **已验证**: 下面的 Nucleus 一节.
- 有产品用这条路发了正式版, 记录写明一次完整构建约 10 分钟, 约 15 GB 内存, 开发循环留在 JVM.  
  **已验证**: 下面的实际产品记录一节.
- 原生镜像里用不了热重载和 JVM 调试器.  
  **假设**: 热重载靠 JetBrains Runtime 的类重定义 (03 篇的热重载一节);  
  GraalVM 官方的调试文档没抓到 (试过的地址返回 404), 所以只算假设.
- 负责人的答复是留作 RM-2 的打包候选; RM-2 是路线图上的 "跨平台查看器 (Compose Multiplatform)",  
  见 [07-负责人答复](07-负责人答复.md).

## 官方立场

[What's new in Compose Multiplatform 1.13.0](https://kotlinlang.org/docs/multiplatform/whats-new-compose-113.html) 的 `Desktop` 一节:

- "Compose Multiplatform now supports Application Class-Data Sharing (AppCDS) and Ahead-of-Time (AOT) caching for desktop applications."
- AotPrebuild 模式的数据: macOS (M1 Ultra) 冷启动 2017 ms 到 424 ms, 快 4.8 倍;  
  Windows (Dell Precision 5690) 冷启动 1356 ms 到 650 ms, 快 2.1 倍.
- "we recommend the latest JetBrains Runtime (JBR) 25 release".
- 整页文本里没有 GraalVM 或 native image.
- 兼容页 (03 篇的零件表里有链接) 另写: 桌面打包要 JDK 17 或更高 (jpackage 的限制).

## Nucleus

[NucleusFramework/Nucleus](https://github.com/NucleusFramework/Nucleus) 的 README:

- "Your app runs either as a GraalVM Native Image or on the JVM."
- 已发布版本是 2.5.x, 最新标签 `v2.5.0`; 许可 MIT.
- 要求: JDK 17 以上 (AOT 缓存要 25 以上); Kotlin 2.4.10 以上; Compose Multiplatform 1.12.0 ("will not run on 1.11.x");  
  Gradle 9.0 以上.
- 平台: macOS (x64, arm64), Windows (x64, arm64), Linux (x64, arm64, Wayland 和 X11).
- "a Hello-World Compose window cold-starts in about 0.2 s and around 30 MB of RAM (measured on Windows 11)".
- 模块 `nucleus.graalvm-runtime` 管原生镜像的启动, 字体修正和资源的自动收录.
- README 的 `Used by` 列表里, 标了用 `graalvm-runtime` 的有 WG Tunnel, Zayit, FuoEvolve 三个项目.

## 实际产品记录

Spotube 团队的 [Shipping a Kotlin Desktop App as a Native Binary with GraalVM](https://dev.to/team-spotube/shipping-a-kotlin-desktop-app-as-a-native-binary-with-graalvm-3g86)  
(2026-12-09 发布) 写的:

- 构建靠 Nucleus 的 Gradle 插件, 在 `graalvm { }` 块里打开; 插件第一次用时自己下载 GraalVM CE.
- 闭世界假设: 反射, JNI, JNA 和资源查找都要提前登记,  
  "If it isn't declared, it isn't in the binary, and you find out at runtime."
- `reachability-metadata.json` 现在约 107 条反射登记, 一部分手写, 一部分靠 tracing agent 录.
- agent 的用法是 `./gradlew :composeApp:runWithNativeAgent`, 把功能都点一遍, 再正常关窗口;  
  原话 "Kill the process from your IDE and nothing gets merged".
- "The agent misses lazy paths": 走不到的分支录不下来.
- Skiko 仍然作为独立的原生库放在可执行文件旁边, 没有编进镜像.
- "A full `createGraalvmNativeDistributable` takes around ten minutes, uses every core, and wants roughly 15 GB of RAM.  
  That is why plain `:composeApp:run` stays on the JVM. Your edit-run loop should never wait on a native compile."
- native-image 不能交叉编译, 每个平台要在自己的机器上编.

## 它能换来什么, 换不来什么

| 方面 | 原生镜像 | 官方的 JVM 路线 (jpackage 加 AppCDS/AOT) |
|---|---|---|
| 启动 | Nucleus 自述约 0.2 s (Hello World) | 官方数据冷启动快 2.1 到 4.8 倍 |
| 分发 | 一个可执行文件, 旁边仍要带 Skiko 等原生库 | 要带 JRE; 1.13.0 起会剔掉非目标平台的二进制 |
| 构建时间 | 约 10 分钟 (上面的记录) | 没查到数据 |
| 开发循环 | 用不上, 只在打包时编 | 平时就在 JVM 上跑, 热重载可用 |
| 反射和 JNI | 逐条登记或跑 agent | 不用登记 |
| 支持方 | 第三方框架 | JetBrains 官方 |

## 做它要动哪里

留给 RM-2 打包阶段用:

- 动的是桌面入口模块的构建脚本和一份 `reachability-metadata.json`, 不动 Android 侧.
- 装机要求: GraalVM (或让 Nucleus 插件下载), 外加各平台的原生构建工具链; 这次没装, 具体是哪几样没核.
- 失败时的退路: 退回 jpackage 加 AppCDS/AOT, 代码不用改, 只换打包配置.
