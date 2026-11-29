<a id="i93"></a>

# 93 超长 detail 放在一个 Text 里, 还叠了两种动画

> 返回 [README 索引](../README.md) · [6 · 性能](../README.md#6--性能).

**严重程度: P2 | 修复难度: 中**  
**出处**: 2026-10-16 项目分析 PA-75; 已按当前代码重新核实 (2026-11-29, 逐条已验证).

## 问题核心代码

```kotlin
// HomeModelMapper.kt:745, "targetSdk 过低的应用" 行
result += apks.joinToString("\n") { ... }        // 整份列表拼进一个 detail
// HomeModelMapper.kt:630-690, WebView 行同理

// MyModelCard.kt:87-91
Text(text = model.detail, ...)                   // 无 maxLines, 无折叠
// MyModelCard.kt:55  Card.animateContentSize() + MyModelListScreen.kt:149  animateItem()
```

## 直接原因

行模型 (`MyModel.detail: String`) 装不下 "一列表", 于是整份列表被拼成一个字符串  
塞进单个 `Text`; 高度动画与位置动画是各自独立加上去的, 没人评估过它们叠在  
极长行上的复合成本.

## 根本原因

行模型的形状 (唯一扁平行模型) 与内容的形状 (可能是一份列表) 不匹配;  
这与 [#54 的行模型主题](../01-架构与分层/01-无领域模型.md) 和  
[#97](97-contentType只有两类.md) 是同一条线: 复用池与动画都按 "行差不多大" 假设.

## 修复方案

两个候选:

- **候选 A · 截断 + 展开**: detail 默认 `maxLines` 截断, 点行展开 (或跳详情页).  
  好处: 改动集中在 `MyModelCard`, 两种动画保留. 代价: 展开态仍是单个大 Text,  
  极端设备上仍有测量成本; "展开" 是新交互, 要过 [#34](../07-UI与无障碍/34-Card空点击.md) 的语义议题.
- **候选 B · 拆子列表**: 这类行改成可折叠的子列表, 让 LazyColumn 真正虚拟化.  
  好处: 长列表彻底解决. 代价: 行模型要能表达 "一行带子行" (随 #03 三态/行模型演进),  
  key 与复用池都要跟着动.

动手前两者都摆给负责人选; 单独只删一个动画不解决测量成本主体, 不单列.
