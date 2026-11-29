<a id="i109"></a>

# 109 OrThrow 后缀不再表示 "会抛", 各数据源的后缀约定混用

> 返回 [README 索引](../README.md) · [8 · 反模式与卫生](../README.md#8--反模式与卫生).

**严重程度: P3 | 修复难度: 低**  
**出处**: 2026-10-16 项目分析 PA-44 与 issues-cn #45 第 7 项的合并; 已按当前代码重新核实  
(2026-11-29, 逐条已验证).

## 问题核心代码

[07-代码规则](../../../agents-cn/07-代码规则.md) 的契约是 "没有 `OrThrow` 后缀的函数承诺不抛";  
实际相反或含混的有:

```kotlin
fun fetchOfflineLldFileOrThrow() = lldFileStore.savedLldJsonFileOrThrow
// LldDataSource.kt:50, 只返回 File; 真正抛的是调用方 LldLoader.kt:106 的 toObjectOrThrow()

val savedLldJsonFileOrThrow: File by lazy { ... }   // LldFileStore.kt:32, 属性带方法后缀;
// getDownloadDir() 正常路径不抛 (外部目录为 null 时回退 filesDir)

// PropertyReader.kt:26-39  调 IProperty.getStringOrThrow 又在 :30-33 捕获:
// 依赖 OrThrow 却从不抛的中间层

// ArchitectureDataSource.kt:34  isProcess64BitOrThrow() (Process.is64Bit() 不抛)
//   挨着 :36 getArchitectureOrNullOrThrow()
// FingerprintDataSource.kt:26  getPublicKeySha256OrNullOrThrow 挨着 :52 无后缀的 getDistributor
```

## 直接原因

后缀被当成 "这个调用链上某处会抛" 的弱标记在用, 而契约要的是  
"本函数会抛"; 属性带方法后缀是改名搬迁时留下的.

## 根本原因

后缀约定只有一句正面定义, 没有反例约束 (属性不适用, 吞异常的中转层不适用),  
执行时各自理解.

## 修复方案

重命名让后缀只描述本函数的行为: `fetchOfflineLldFileOrThrow` 改  
`fetchOfflineLldFile` (抛点在调用方), 属性改 `savedLldJsonFile`  
(随 [#45 第 7 项的原意](../README.md#9--构建与-ci) 记的方向),  
`PropertyReader.getString` 的 "吞" 是设计 (失败折占位串, 见 [#42](42-字符串当哨兵值.md)),  
名字去掉误导即可; 07-代码规则 补一句 "属性不用方法后缀; 吞异常的中转层不带 OrThrow".

其他做法为什么不行: 全仓统一改抛语义 (让中间层真的抛), 动的是失败处理设计,  
与 [#42](42-字符串当哨兵值.md) 的修复方向冲突.
