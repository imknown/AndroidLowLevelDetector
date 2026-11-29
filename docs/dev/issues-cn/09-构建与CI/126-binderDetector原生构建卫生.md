<a id="i126"></a>

# 126 `:binderDetector` 的原生构建卫生四处

> 返回 [README 索引](../README.md) · [9 · 构建与 CI](../README.md#9--构建与-ci).

**严重程度: P3 | 修复难度: 低**  
**出处**: issues-cn #29 第 2-5 项的合并 (同一模块的构建配置, 强相关故收一条);  
已按当前代码重新核实 (2026-11-29, 逐条已验证).  
`close(-1)` 一项独立成 [#29](../05-稳定性与错误处理/29-失败分支关闭无效fd.md).

## 问题核心代码

```cmake
# binderDetector/src/main/cpp/CMakeLists.txt
cmake_minimum_required(VERSION 3.10)
# 全文件无任何编译选项: 无 -Wall / -Wextra / -Werror, 无 LTO
# (gradle 层已有非加固 flag: -DANDROID_ARM_NEON, -fexceptions, -frtti, -std=c++17)
```

- **无 consumer-rules**: `:binderDetector` 没有 `consumer-rules.pro`  
  (全仓只有 `base/consumer-rules.pro`, 且只有 `base/build.gradle.kts:9` 注册了  
  `consumerProguardFiles`); JNI 符号目前靠 AGP 默认 keep 规则保住.
- **namespace 大小写不一致**: `binderDetector/build.gradle.kts` 的 namespace 是  
  `...binderDetector` (大写 D), Kotlin 侧包名是 `...binderdetector` (小写),  
  JNI 函数名 `Java_net_..._binderdetector_BinderDetector_getBinderVersion` 跟的是小写那个.
- **手写内核结构体**: `BinderDetector.h` 手写  
  `struct binder_version { __s32 protocol_version; };`, `__s32` 不在本文件 include 的  
  任何一个头里, 靠传递引入; 内核 uapi 的 `<linux/android/binder.h>` 有这个结构体的定义  
  (`.cpp:20-23` 的注释链就指着它).

## 直接原因

模块建立时按模板最小配置落成; JNI 符号依赖 AGP 默认 keep, 没有人显式钉过;  
结构体手写是当年 "少引一个内核头" 的取巧.

## 根本原因

`:binderDetector` 是唯一的原生模块, 构建卫生没有与 `:base` 对齐的参照清单;  
"加固够" 的前提是 AGP 默认值不动, 这个前提也没有声明过.

## 修复方案

四处各自一行到几行: CMake 补 flag 并抬 `cmake_minimum_required`;  
补 consumer-rules (参照 `:base`); namespace 与包名统一成小写  
(或按 Kotlin 侧改 build 文件, 与 JNI 函数名一致的那侧为准);  
头文件改 include uapi. `cmake_minimum_required` 抬高是 CMake 脚本自己的声明,  
与 [09-构建约定](../../../agents-cn/09-构建约定.md) 钉在 `build.toml` 的 NDK / CMake  
版本是两件事, 不要一起改, 也不要指望改这一行会换掉构建用的 CMake.

其他做法为什么不行: 只加 `-Werror` 而不先清警告, 构建立刻红  
(顺序必须是 先开警告修干净, 再抬成错误); namespace 统一选大写侧会让  
JNI 函数名与 Kotlin 包名双重改名, 选小写侧只改 build 文件一行.
