<a id="i124"></a>

# 124 NDK 版本插件重复 apply 宿主插件

> 返回 [README 索引](../README.md) · [9 · 构建与 CI](../README.md#9--构建与-ci).

**严重程度: P3 | 修复难度: 低**  
**出处**: issues-cn #55 第 7 项; 已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

```kotlin
// AndroidApplicationNdkVersionConventionPlugin.kt:13
apply(plugin = androidPlugin("android-application"))
// AndroidLibraryNdkVersionConventionPlugin.kt:13
apply(plugin = androidPlugin("android-library"))
// 宿主模块的 plugins 块里两条 alias 并存 (app/build.gradle.kts:5-7, binderDetector/build.gradle.kts:2-3):
// lowleveldetector.android.application + lowleveldetector.android.ndk-version
```

## 直接原因

NDK 版本插件为了拿到 `android` 扩展, 自己先 apply 了一遍宿主插件.

## 根本原因

convention 插件之间没有声明依赖关系 (NDK 插件假定宿主插件已就位, 又不信任  
这个假定), 于是防御性地重复 apply; Gradle 对重复 apply 幂等, 净效果是冗余调用.

## 修复方案

去掉两个 NDK 插件里的重复 apply (它们被宿主模块经 `plugins {}` 与宿主插件一起  
应用时, 宿主插件必然已就位).

其他做法为什么不行: 保留重复 apply 当 "防御", 语义是模糊的 (读者分不清  
哪个 alias 真正负责应用 android 插件); 把 NDK 版本逻辑并入宿主插件,  
动的是插件划分, 超出本条量级.
