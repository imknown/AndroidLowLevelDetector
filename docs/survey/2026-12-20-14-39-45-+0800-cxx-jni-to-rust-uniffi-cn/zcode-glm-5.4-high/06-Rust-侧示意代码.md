# Rust 侧示意代码

> **状态**: **frozen**. 写下的结论不改, 后来的更正留在原处.  
> 这一篇只有示意代码, 放在这里是为了看清做法 B (Rust 加 `jni` crate) 的 Rust 一侧有多长.

## 结论

- 做法 B 的 Rust 一侧大约三十行, 外加一个 `Cargo.toml`. **不确定**: 下面的代码没有编译过, 类型细节以实测为准.

## 代码

下面这份代码要做的事与现在的 `BinderDetector.cpp:57-78` 相同: 打开驱动设备, 发 `BINDER_VERSION` 请求, 返回协议版本.  
JNI 函数名沿用现在的, 所以 Kotlin 侧的 `BinderDetector.kt` 不用改.

```rust
// Cargo.toml: [lib] crate-type = ["cdylib"], 依赖 jni 与 libc
const BINDER_VERSION: i32 = 0xC004_6209; // _IOWR('b', 9, struct binder_version)

#[unsafe(no_mangle)]
pub extern "C" fn Java_net_imknown_android_forefrontinfo_binderdetector_BinderDetector_getBinderVersion(
    mut env: JNIEnv,
    _class: JClass,
    driver: JString,
) -> jint {
    let Ok(path) = env.get_string(&driver) else {
        return -1; // JVM 侧已挂异常, 回到 Kotlin 时抛出
    };
    let fd = unsafe { libc::open(path.as_ptr().cast(), libc::O_RDONLY | libc::O_CLOEXEC) };
    if fd < 0 {
        let errno = unsafe { libc::errno() };
        return -errno;
    }
    let mut version = -1;
    let ret = unsafe { libc::ioctl(fd, BINDER_VERSION, &mut version as *mut i32) };
    let errno = unsafe { libc::errno() }; // 先记下 errno, 再关 fd
    unsafe { libc::close(fd) };
    if ret < 0 {
        return -errno;
    }
    version
}
```

## 这份代码对应哪几条已登记的问题

- #23 (`GetStringUTFChars` 返回值没判空): `env.get_string` 返回 `Result`, 失败那一支必须写出来.
- #29 (对无效 fd 调 `close`): `fd < 0` 时直接返回, 走不到 `close`.
- #25 (`errno` 在打完日志之后才读): 这份代码没有日志调用, 但仍然把 `errno` 存在 `ioctl` 之后的第一行,  
  在 `close` 之前. Rust 不会替人做这一步.

## 没写进示意的部分

- 打日志: 现在的 C++ 失败时会打一条 `ANDROID_LOG_WARN`, 示意里省掉了.
- 真要写时, `fd` 应该包进一个带析构函数的类型, 让关闭交给析构, 而不是像示意里手调 `close`.
- 16 KB 对齐用的链接参数, `panic` 的设置, 符号裁剪的设置, 都在 `Cargo.toml` 或构建脚本里, 示意没涉及.
