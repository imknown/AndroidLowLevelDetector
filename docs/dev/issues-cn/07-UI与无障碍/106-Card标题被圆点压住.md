<a id="i106"></a>

# 106 长标题的首行右端被状态圆点压住

> 返回 [README 索引](../README.md) · [7 · UI 与无障碍](../README.md#7--ui-与无障碍).

**严重程度: P3 | 修复难度: 低**  
**出处**: issues-cn #28 第 4 项; 已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

```kotlin
// MyModelCard.kt:65-84
Box(...) {
    Text(text = model.title.asText(), modifier = Modifier.fillMaxWidth(), ...)  // 占满整行宽
    if (model.color != StatusColor.NONE) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)          // 圆点叠在同一 Box 右上角
                .size(with(LocalDensity.current) { MyModelColorDotSize.toDp() })
                ...
        )
    }
}
```

标题没有 end inset, 长译文标题的首行右端会被圆点压住.

## 直接原因

标题与圆点是同一个 `Box` 里两个绝对叠放的子项, 标题的宽度声明 (`fillMaxWidth`)  
没有给圆点留出角落空间.

## 根本原因

迁移时按 "圆点是叠加的视觉信号" 搬了旧布局的叠放形态,  
没有处理文字与叠放物的避让 (旧 `my_view_holder.xml` 里两者是不同层级, 同样没避让).

## 修复方案

标题侧加 end padding (或标题所在列用 `Modifier.padding(end = 圆点直径 + 间距)`);  
只影响带状态色的行 (圆点尺寸来自 `MyModelColorDotSize`, 一处定义).

其他做法为什么不行: 给圆点留白用 `Row` 改排 (标题 + 圆点并排) 会改变  
圆点在多行标题下的定位语义 (现在固定右上角), 不是同一视觉形态.
