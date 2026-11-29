<a id="i122"></a>

# 122 sourceSets 用 toList()[0] 取 main 的 java 目录

> 返回 [README 索引](../README.md) · [9 · 构建与 CI](../README.md#9--构建与-ci).

**严重程度: P3 | 修复难度: 低**  
**出处**: issues-cn #55 第 5 项; 已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

```kotlin
// app/build.gradle.kts:26
val javaSrcDir = android.sourceSets.named("main").get().java.directories.toList()[0]
// 再按 namespace 拼出各 res 目录
```

## 直接原因

`java.directories` 是集合, 取 "main 的那个 java 目录" 用了下标;  
当前集合恰有一个元素, 代码成立.

## 根本原因

依赖了 "main 的 java 源集只有一个目录" 这个未声明的前提,  
前提一变 (加第二个 java 目录, 或 AGP 调整顺序), 拼出来的 res 路径跟着错,  
且错法是静默的 (指向不存在的目录).

## 修复方案

显式写 `src/main/java` 字面量, 或遍历 directories 并对多目录时报错  
(把隐含前提变成显式检查).

其他做法为什么不行: 只加注释声明前提, 前提被打破时仍是静默错;  
`singleDirectory` 之类的 API 若存在则用之, 但以当前 AGP 版本面没有该形态  
(以实现时核对为准).
