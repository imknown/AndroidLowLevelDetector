<a id="i105"></a>

# 105 Long 版格式化每次调用都新建 DateTimeFormatter

> 返回 [README 索引](../README.md) · [6 · 性能](../README.md#6--性能).

**严重程度: P3 | 修复难度: 低**  
**出处**: 2026-10-16 项目分析 PA-97 的一半 (formatter); 已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

```kotlin
// base/.../extension/DateTimeExt.kt:28-33
fun Long.formatToLocalZonedDatetimeString(): String {
    val formatter = DateTimeFormatter.ofPattern(...)    // :29, 每次调用新建
    ...
}
// 同文件 :17 的 String 版已是顶层常量形态:
// val LLD_DATETIME_FORMATTER = DateTimeFormatter.ofPattern(..., Locale.US)
```

活跃调用方: `SettingsRepository.kt:82-83` (firstInstallTime / lastUpdateTime) 与  
`OthersRepository.kt:166` (`getTime`).

## 直接原因

Long 版重载是后加的, 写的时候没有沿用同文件已有的常量形态.

## 根本原因

同一文件里两种做法并存: 常量形态 (String 版) 与就地新建 (Long 版),  
说明 "formatter 要复用" 的惯例没有被执行到新增路径上.

## 修复方案

提为常量或 `by lazy`, 与 String 版共用形态. 一行改动.

(PA-97 的另一半: SettingsDataSource 键列表的反射枚举每次重跑,  
已并入 [#30](30-Prop页逐key查询.md) 的现状段.)

其他做法为什么不行: `DateTimeFormatter.ofPattern` 内部有缓存的可能  
(实现细节), 依赖它等于把正确性寄托在实现上, 与显式常量的成本相同收益更确定.
