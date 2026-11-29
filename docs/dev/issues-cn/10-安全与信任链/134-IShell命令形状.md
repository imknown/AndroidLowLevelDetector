<a id="i134"></a>

# 134 IShell.execute 收一整行命令 (形状记录)

> 返回 [README 索引](../README.md) · [10 · 安全与信任链](../README.md#10--安全与信任链).

**严重程度: P3 | 修复难度: 低**  
**出处**: 2026-10-16 项目分析 PA-72; 已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

```kotlin
// IShell.kt
fun execute(cmd: String): ShellResult          // 一整行命令
// base/.../shell/impl/ShellDefault.kt:9-11
Runtime.getRuntime().exec(arrayOf("sh", "-c", "$cmd\nexit"))   // 备用实现走 sh -c
// 7 个调用点全部传常量: MountDataSource.kt:33, HomeRepository.kt:413/607/633,
//   KernelDataSource.kt:13,15, PropertiesDataSource.kt:38
// (HomeRepository.kt:412-413 的模板也是常量填常量)
```

`ro.boot.product.vendor.sku` 的值只进 `File.exists()` (那个值未清洗的问题见  
[#135](135-sku属性未清洗拼进路径.md)), 没有进命令行: 今天的注入面不存在.

## 直接原因

`libsu` 的 `Shell.cmd(cmd)` 接口形态就是整行命令, 接口设计照搬了它.

## 根本原因

接口没有表达 "命令只能来自常量模板" 这条项目内约定: 约定靠评审维持,  
接口层面没有任何东西阻止外部值拼进命令字符串.

## 修复方案

两个候选:

- **候选 A · 接口收参数**: `execute(template: String, vararg args: String)`  
  之类的形态, 常量模板 + 参数分离. 好处: 形状风险在接口上消失.  
  代价: 7 个调用点全改, libsu 侧还要做拼接, 等于自己维护一层.
- **候选 B · 约定落条目**: 接口不动, 把 "命令只允许常量模板" 写进  
  [07-代码规则](../../../agents-cn/07-代码规则.md) 与 review 检查表  
  ( [15-review 检查表](../../../agents-cn/15-review检查表.md)), 新调用点评审时查.  
  好处: 零代码改动. 代价: 仍是人为约束.

今日调用点全常量, 两种都成立; 动手时机由负责人定.
