<a id="i97"></a>

# 97 contentType 只有两类, 而 Prop 页行长度差别很大

> 返回 [README 索引](../README.md) · [6 · 性能](../README.md#6--性能).

**严重程度: P3 | 修复难度: 低**  
**出处**: 2026-10-16 项目分析 PA-80; 已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

```kotlin
// MyModelListScreen.kt:140
contentType = { it.type }
// MyModel.kt:7-10: enum class MyModelType { General, OutdatedTargetSdkApk }  只有两类
```

Prop 页的行从一行到几十行都有 (`PropRepository.kt` 三个源), 每行仍是一个 Card 加  
高度动画 (见 [#93](93-巨行detail与双动画.md)); 复用池按 `type` 分桶,  
短的 General 行与几十行的 getprop 行共用一个桶.

## 直接原因

`MyModelType` 本来是为 "过时 targetSdk 行" 的就地更新身份设计的,  
顺带被当成了 contentType 的分类, 而它不携带行高信息.

## 根本原因

行模型没有表达 "行形态" 的维度: contentType 需要的是渲染形态的分类,  
借用了一个业务身份枚举.

## 修复方案

按行形态给出可区分的 `contentType` (例如按 detail 是否可能超长分两类),  
让短行用更便宜的复用; 分类随 [#03](../01-架构与分层/03-无三态模型与注册表.md) 的  
行模型演进一起定 (与 [#93](93-巨行detail与双动画.md) 的候选 B 同一条线).

其他做法为什么不行: 给 `MyModelType` 直接加第三档 "长行", 会把渲染形态  
混进业务身份枚举, `updateModelDetail` 按类型寻址的语义会被稀释  
(它是身份, 不是形态).
