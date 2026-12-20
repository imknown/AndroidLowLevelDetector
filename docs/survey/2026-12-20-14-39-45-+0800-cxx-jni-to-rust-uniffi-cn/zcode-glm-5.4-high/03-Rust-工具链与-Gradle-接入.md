# Rust 工具链, 16 KB 页对齐, Gradle 与 CI 怎么接

> **状态**: **frozen**. 写下的结论不改, 后来的更正留在原处.  
> 查证日期: 2026-12-20. 这份调查没有装 Rust, 所以跟编译结果有关的结论都标了假设或不确定.

## 结论

- Rust 的四个 Android 目标都是官方支持的目标, 带 `std`, 但没有宿主工具.  
  **已验证**: 官方平台支持页与 `aarch64-linux-android` 的目标定义源文件.
- 换成 Rust 之后 NDK 去不掉, 能去掉的只有 CMake.  
  **已验证**: `cargo-ndk` 自述它的作用是 "to ensure a successful build against the NDK", 并会自动找 NDK.
- Rust 1.81 起, `extern "C"` 函数里没接住的 panic 直接终止进程. **已验证**: 1.81.0 发布说明.
- 现有 C++ 产物的两个 64 位 ABI 已经对齐到 16 KB. **已验证**: [01-仓库现状](01-仓库现状.md) 的表.
- Rust 编出来的 `.so` 默认是不是 16 KB 对齐, 没查到定论.  
  **不确定**: rustc 的目标定义与链接代码里都没有 `max-page-size` 参数, 对齐取决于 NDK 链接器的默认值.
- Rust `.so` 的体积, Gradle 接入能不能在本仓库跑通, 都没测.  
  **不确定**: 本机没装 Rust, 装工具链要先经负责人同意.

## Rust 的 Android 目标

稳定版是 1.100.1 (2026-11-25), 出自 `https://static.rust-lang.org/dist/channel-rust-stable.toml` 的 `[pkg.rust]` 段.  
**已验证**: 当天取的清单.

官方平台支持页 (doc.rust-lang.org/rustc, `platform-support.html`) 列了这些 Android 目标:

- `aarch64-linux-android`: ARM64 Android.
- `armv7-linux-androideabi`: Armv7-A Android.
- `i686-linux-android`: 32-bit x86 Android.
- `x86_64-linux-android`: 64-bit x86 Android.

四个都在, 与本仓库编的四个 ABI 一一对应. **已验证**: 页面上的四行.

`aarch64-linux-android` 的目标定义 (`compiler/rustc_target/src/spec/targets/aarch64_linux_android.rs`) 里写着  
`tier: Some(2)`, `host_tools: Some(false)`, `std: Some(true)`. 平台支持页对第 2 级的说法是 "guaranteed to build".  
**已验证**: 源文件全文.

`host_tools: Some(false)` 的意思是这些目标只能交叉编译, 目标上没有 `cargo` 与 `rustc` 可用.

## panic 的行为

1.81.0 发布说明 (RELEASES.md) 列了一条 "Abort on uncaught panics in `extern "C"` functions." (#116088).  
**已验证**: 当天在 RELEASES.md 里搜 1.81 一节.

对本项目来说: Rust 侧一个没接住的 panic 会让整个应用进程退出.  
C++ 侧现在开着异常 (`binderDetector/build.gradle.kts:18` 的 `-fexceptions`), 但 `BinderDetector.cpp` 里没有 `throw`.  
**已验证**: 读过全文.

## 16 KB 页对齐

Android 官方页 (developer.android.com, `guide/practices/page-sizes`) 的几句原文:

> all apps targeting Android 15 (API level 35) and higher must support 16 KB memory page sizes on 64-bit devices  
> NDK version r28 and higher compile 16 KB-aligned by default.  
> If your app uses any prebuilt shared libraries, you must also recompile them in the same way

**已验证**: 当天取的页面.

本仓库的 `targetSdk` 高于 35, 所以这条要求管得到 (真值在 `gradle/toml/build.toml`).  
NDK 钉的是 r28 之后的版本, 所以现在的 C++ 产物默认就对齐 (见 [01-仓库现状](01-仓库现状.md)).

Rust 这边: rustc 给 Android 目标下的链接参数里没有页大小这一项. 搜 `max-page-size` 零命中的范围是四个文件的全文:

- `compiler/rustc_target/src/spec/base/android.rs`
- `compiler/rustc_target/src/spec/base/linux.rs` (`android.rs` 继承的那一层)
- `compiler/rustc_target/src/spec/targets/aarch64_linux_android.rs`
- `compiler/rustc_codegen_ssa/src/back/link.rs`

**已验证**: 四次全文检索, 别的文件没搜. 所以对齐与否取决于 NDK 链接器的默认值; 这一点没查到定论. **不确定**.

务实的做法有两步. 第一步, 构建时显式传 `-C link-arg=-Wl,-z,max-page-size=16384`,  
这正是 Android 官方页给 NDK r27 及更早版本的那组参数. 第二步, 对产物跑官方的 `check_elf_alignment.sh`, 输出 `ALIGNED` 才算过.  
**假设**: 参数来自官方页, 在 Rust 上有没有效没试过.

## NDK 去不掉

`cargo-ndk` (crates.io 最新 4.1.2, 2025-08-09) 的自述:

> `cargo ndk` - a passthrough for `cargo` applying all the relevant environment variables to ensure a successful build against the NDK  
> If you have installed the NDK with Android Studio to its default location, `cargo ndk` will automatically detect  
> the most recent NDK version and use it.

**已验证**: `cargo-ndk` 仓库的 `README.md`.

也就是说 Rust 编 Android 目标时, 链接器还是 NDK 里的 clang.  
[09-构建约定](../../../agents-cn/09-构建约定.md) 里 "NDK 版本钉在 `build.toml`" 那条约束照样成立; CMake 才是可以拿掉的那个.

## Gradle 与 CI 怎么接

- `rust-android-gradle` 插件 (Mozilla 出的): 自述 "Requires Android Gradle Plugin 9.0 or newer and Gradle 9.1 or newer".  
  最新标签 v0.11.0, 仓库没归档, 2026-11-21 还有提交.  
  本仓库的 AGP 与 Gradle 版本满足这个要求 (真值在 `gradle/toml/android.toml` 的 `androidGradlePlugin` key 与  
  `gradle/wrapper/gradle-wrapper.properties`). **已验证**: 插件仓库的 `README.md` 与 GitHub 仓库信息.
- 另一条路是 `cargo-ndk` 加一个 Gradle 的 `Exec` 任务, 把产物拷进 `jniLibs`. **假设**: 没有在 AGP 9 系列上试过.
- CI runner: `actions/runner-images` 的 Ubuntu 24.04 清单里有 "Cargo 1.100.1", "Rust 1.100.1", "Rustup 1.29.3".  
  所以 CI 不用装 Rust, 只要加一步 `rustup target add` 四个 Android 目标. **已验证**: 清单原文.
- 开发机: 本机没装 Rust. **已验证**: `command -v rustup cargo rustc` 零命中, 用户目录下也没有 `.cargo` 与 `.rustup`.

Rust 工具链的版本要不要也钉进 `gradle/toml/` 的某一份目录, 归负责人定.

## 没测的几项

- Rust `.so` 每个 ABI 多大. 现在的 C++ 产物是 49 到 55 KB (未 strip 的中间产物); Rust 要带一部分标准库, 大概会更大.  
  **假设**.
- Gradle 接入在本仓库的 AGP 版本下, 在已启用的配置缓存里, 能不能跑通. **不确定**.
- `Firebase` flavor 用的 `firebase-crashlytics-ndk` 会不会替 Rust 的 `.so` 上传符号文件. **不确定**.
