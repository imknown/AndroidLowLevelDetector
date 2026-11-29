<a id="i91"></a>

# 91 getBinderStatus 的 catch 分支让类型退化成 Any

> 返回 [README 索引](../README.md) · [5 · 稳定性与错误处理](../README.md#5--稳定性与错误处理).

**严重程度: P3 | 修复难度: 低**  
**出处**: issues-cn #28 第 8 项 (PA-122 同源), 已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

`OthersRepository.kt:84-106`:

```kotlin
val binderVersion = try {
    architectureDataSource.getBinderVersionOrThrow(driver)    // Int
} catch (e: UnsatisfiedLinkError) {
    e.printStackTrace()                                        // Unit
}
// binderVersion 被推断为 Any; 命中 catch 时值是 Unit, when 只能落 else (unknown)
```

64/32 位与 ENOENT/EACCES 的档位在加载失败那一瞬间全部失效.

## 直接原因

catch 分支的值是 `printStackTrace()` 的返回值 `Unit`, 与 try 分支的 `Int` 取共同父类型,  
编译器推断出 `Any`; `when (binderVersion)` 对 `Any` 失去类型约束,  
把返回值写成任何类型都不会报错.

## 根本原因

"失败" 在这个表达式里没有自己的值: 它被表达成了 "顺手打的日志的返回值",  
失败与成功没有同一个类型可言 (与 [#03](../01-架构与分层/03-无三态模型与注册表.md) 的  
三态缺口同根的一个点状表现).

## 修复方案

catch 分支返回明确的失败值 (例如 `null` 或哨兵整数), `when` 显式处理加载失败档:

```kotlin
val binderVersion: Int? = try { ... } catch (e: UnsatisfiedLinkError) { null }
```

其他做法为什么不行: 只把 `printStackTrace()` 换成 `Log.w(...)`,  
类型退化原样保留 (Any/Unit 问题不变); 只加类型注解 `val binderVersion: Any`,  
是承认退化而不是修它.
