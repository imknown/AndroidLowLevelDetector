<a id="i104"></a>

# 104 PropertyDefault 每次读取都重新查找反射方法

> 返回 [README 索引](../README.md) · [6 · 性能](../README.md#6--性能).

**严重程度: P3 | 修复难度: 低**  
**出处**: 2026-10-16 项目分析 PA-90 (原 issues-cn #32 第 4 项); 已按当前代码重新核实  
(2026-11-29, 已验证).

## 问题核心代码

```kotlin
// base/.../property/impl/PropertyDefault.kt:10-18
private val systemPropertiesClass = Class.forName("android.os.SystemProperties")  // 类已缓存

fun getString(key: String): String =
    systemPropertiesClass.getDeclaredMethod("get", String::class.java)   // 每次调用重查
        .invoke(null, key) as? String ?: ""

fun getBoolean(key: String): Boolean =
    systemPropertiesClass.getDeclaredMethod("get", String::class.java)   // 同上
        .invoke(null, key)?.let { it == "1" } ?: false
```

`PropertyReader` 每读一个属性走一次: Home 检测链一次加载约 20 处调用,  
Others 另有分区指纹等约 13 次. 观察到的调用方都在 IO 线程,  
所以这是 CPU 浪费而不是卡顿.

## 直接原因

`Class` 被缓存了, `Method` 没有: 反射查找 (比 invoke 贵) 落在了每次调用上.

## 根本原因

反射的 "查找" 与 "调用" 两步被当成了一个动作; 查找结果对固定方法名是恒定的,  
却没有按常量对待.

## 修复方案

两个 `Method` 提升为对象成员或 companion 常量, 反射一次复用. 两行改动.

其他做法为什么不行: 换成 `SystemProperties.get` 的直接调用 (不经反射),  
在非 SDK 接口限制下是另一条被拦风险更高的路, 与  
[#116](../08-反模式与卫生/116-反射当API与失败静默.md) 的讨论重叠, 不是本条的量级.
