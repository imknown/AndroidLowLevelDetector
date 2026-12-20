# UniFFI 的 Kotlin 绑定与 JNA 运行库

> **状态**: **frozen**. 写下的结论不改, 后来的更正留在原处.  
> 查证日期: 2026-12-20. 引文都是当天从上游页面取下来的原文.

## 结论

- UniFFI 默认的 Kotlin 绑定靠 JNA (Java Native Access) 这个库调原生方法.  
  **已验证**: UniFFI 官方文档的 Kotlin 集成页, 原话见下面.
- 不靠 JNA 的 JNI 绑定生成器 `uniffi-bindgen-kotlin-jni` 在 v0.33.0 才第一次发布, 上游自己标它 "experimental".  
  **已验证**: 上游变更日志 v0.33.0 一节.
- 走默认绑定要多带 JNA 运行库: 四个 ABI 的 `libjnidispatch.so` 合计 554308 字节, 另加一个 223133 字节的 `classes.jar`.  
  **已验证**: `jna-5.19.1.aar` 的 ZIP 文件目录.
- JNA 5.19.1 的四个 `libjnidispatch.so` 都对齐到 16 KB.  
  **已验证**: 每个文件 ELF 程序头里 LOAD 段的 `p_align` 都是 `0x4000`.
- JNA 的许可是 LGPL-2.1-or-later 与 Apache-2.0 二选一, 与本仓库的 Apache 2.0 兼容.  
  **已验证**: `jna-5.19.1.pom` 的 `<licenses>` 一节.
- JNA 在 R8 下要不要加 keep 规则, 没核清.  
  **不确定**: UniFFI 的 Gradle 文档页没提, JNA 的 AAR 里带不带 consumer 规则也没看.

## UniFFI 的版本

上游变更日志 `CHANGELOG.md` 最新一节是 `## v0.33.0 (backend crates: v0.33.0) - (_2026-11-20_)`.  
crates.io 上 `uniffi` 的 `max_version` 是 `0.33.0`, 记的更新时间是 2026-11-25.  
**已验证**: `curl https://crates.io/api/v1/crates/uniffi` 的输出.

UniFFI 还在 0.x. 变更日志里 v0.29.0, v0.30.0, v0.31.0, v0.32.0, v0.33.0 五个小版本各有一节 "Breaking Changes".  
**已验证**: 在变更日志里搜标题行里的 "Breaking", 这五个版本都命中.  
也就是说每升一个小版本都要准备改接口.

## 默认的 Kotlin 绑定靠 JNA

UniFFI 文档的 Kotlin 集成页 (mozilla.github.io/uniffi-rs, `kotlin/gradle.html`) 原话:

> UniFFI relies on JNA for the ability to call native methods.  
> JNA 5.12.0 or greater is required.

同一页给的依赖写法是 `implementation "net.java.dev.jna:jna:5.12.0@aar"`. **已验证**: 当天取的页面原文.

文档首页对支持程度也有原话: "UniFFI comes with full support for Kotlin, Swift and Python".  
Kotlin 属于完整支持的语言. **已验证**: 同上.

本仓库的 `minSdk` (真值在 `gradle/toml/build.toml`) 低于 28. v0.33.0 的变更日志写着:

> Kotlin: `disable_java_cleaner` was renamed to `java_8_compatible`.  
> It now controls multiple features that require Java 9 (minSdk 28 on Android)

所以这个项目要开 `java_8_compatible`. **已验证**: 变更日志 v0.33.0 一节.

## Android 上与 JNA 有关的修复

变更日志里与 Android 相关的 Kotlin 修复, 按版本排:

| 版本 | 原文 |
|---|---|
| v0.30.0 | "Kotlin: * Switch to JNA direct mapping (#2229)" |
| v0.31.2 | "Kotlin: Fixed JNA direct-mapped `u8`/`u16` return values ... on Android ARM32. (#2897)" |
| v0.32.1 | "Kotlin: Fixed checksum failure on aarch64 (#2935)" |
| v0.33.0 | "Kotlin: Calls into Rust no longer allocate a JNA `Structure` for the call status ... (#3011)" |

**已验证**: 变更日志对应各节.

#2740 是 v0.31.2 那条修复对应的报告, 标题是  
"Kotlin: JNA direct mapping puts unsigned integer values to signed `Short` during checksum checks on Arm32 Android devices",  
2026-05-26 关闭. #2624 'Android Kotlin bindings throws "null RustBuffer had non-zero capacity"' 到查证当天仍然开着,  
它发生在异步函数上. **已验证**: GitHub 上两个 issue 的标题与状态.

加 `uniffi-bindgen-kotlin-jni` 的那个 PR (#2911, 2026-07-08 合并) 在说明里写了为什么要绕开 JNA:

> By avoiding JNA, we avoid the bugs that come from that library like #2624 and #2740. ...  
> There's a lot of magic happening behind the scenes to for JNA to present it's simplified interface  
> and it's very hard to debug bugs in that layer.

**已验证**: PR 说明原文 (引文保留原文的笔误).

## JNI 绑定生成器还是实验性

变更日志 v0.33.0 的 "What's New" 里原话:

> Added `uniffi-bindgen-kotlin-jni`, an experimental JNI-based Kotlin bindgen.  
> Benchmarks show large improvements in performance and we believe this will be more stable than the  
> current Kotlin bindings. However, the code is very fresh so use at your own risk.

同一个 PR 的说明里写了过渡期的打算:  
"continue to support `uniffi-bindgen -l kotlin` until we're ready to tell users to move to `uniffi-bindgen-kotlin-jni`".  
**已验证**: 变更日志与 PR 说明原文.

这个生成器的功能覆盖面 (哪些类型支持, 哪些不支持) 没核. **不确定**.

## JNA 运行库的体积

Maven Central 上 `net.java.dev.jna:jna` 的 `<latest>` 是 `5.19.1`, 目录里的日期是 2026-06-12.  
**已验证**: `.../jna/maven-metadata.xml` 与 `.../jna/5.19.1/` 的目录页.

`jna-5.19.1.aar` 自身 525093 字节. 用 HTTP 范围请求只读它的 ZIP 文件目录, 各项的未压缩大小是:

| 条目 | 未压缩字节数 |
|---|---|
| `classes.jar` | 223133 |
| `jni/arm64-v8a/libjnidispatch.so` | 176520 |
| `jni/armeabi-v7a/libjnidispatch.so` | 126496 |
| `jni/x86_64/libjnidispatch.so` | 126912 |
| `jni/x86/libjnidispatch.so` | 124380 |

四个 ABI 的 `.so` 合计 554308 字节. AAR 里另有 armeabi, mips, mips64 三个旧 ABI 的 `.so`, 本项目用不到.  
**已验证**: ZIP 中央目录里每一项的未压缩大小字段. 没有把 AAR 落盘.

JNA 的类经 R8 裁剪之后剩多少, 没测. **不确定**.

## JNA 的 16 KB 对齐

取证方法: 用范围请求把每个 `libjnidispatch.so` 解出来读 ELF 程序头 (只在内存里, 没有落盘), 取 LOAD 段的 `p_align`.

| ABI | LOAD 段 `p_align` | 16 KB 对齐 |
|---|---|---|
| arm64-v8a | `0x4000`, `0x4000` | 是 |
| x86_64 | `0x4000`, `0x4000` | 是 |
| armeabi-v7a | `0x4000`, `0x4000` | 是 |
| x86 | `0x4000`, `0x4000` | 是 |

**已验证**: 上表是当天读到的值.

JNA 的变更日志里跟 16 KB 有关的修复有两条, 都在 5.19.1 之前:

- Release 5.16.0: "#1618: Fix calls to jnidispatch on Android with 16KB page size".
- Release 5.17.0: "#1647: Fix calls to jnidispatch on Android with 16KB page size (part 2)".

**已验证**: JNA 仓库的 `CHANGES.md`.

## JNA 的许可

`jna-5.19.1.pom` 的 `<licenses>` 一节列了两项: `LGPL-2.1-or-later` 与 `Apache-2.0`.  
本仓库是 Apache 2.0 (`LICENSE`), 按 Apache-2.0 那一项走时两个许可相同. **已验证**: POM 原文.
