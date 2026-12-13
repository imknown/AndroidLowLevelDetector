# View 版对照与改动复测

> **状态**: **frozen**. 写下的结论不改, 后来的更正留在原处.

这一篇接着 GLM-5.4 那次调查的 [07-实测帧数据](../doubao-work-glm-5.4-high/07-实测帧数据.md):  
负责人提供了 View 时代的 release 包 (桌面上的 `lld-1.18.7-72-20260425-1220-master-Foss-release.apk`,  
版本 1.18.7-Foss, 不可调试), 并同意做两个小改动. 测量日期: 2026-12-13, 设备和测量步骤同上一篇.

## View 版与 Compose 版 release 包的对照

View 版装上后确认过: 能正常启动, 底部四个标签的位置和 Compose 版相同, 测量脚本可以直接复用.

| 场景 | View release | Compose release (改动前) |
|---|---|---|
| 冷启动耗时 | 564 / 587 / 593 ms | 618 / 716 / 816 ms |
| 滚动属性页掉帧比例 | 4.2% / 4.3% / 4.2% | 12% / 11% / 11% |
| 滚动属性页 90 百分位帧耗时 | 31 / 31 / 32 ms | 40 / 40 / 42 ms |
| 滚动属性页 99 百分位帧耗时 | 40 / 42 / 44 ms | 73 / 69 / 73 ms |
| 切换标签掉帧比例 | 6.2% / 6.4% / 6.6% | 12% / 15% / 14% |
| 切换标签 99 百分位帧耗时 | 105 / 85 / 61 ms | 300 / 300 / 300 ms |

核实程度: 已验证.

结论: 负责人的体感在 release 包上也成立. Compose 版的滚动掉帧比例约是 View 版的 2.6 到 2.8 倍,  
切换标签最慢的帧约是 View 版的 3 到 5 倍, 冷启动慢 10% 到 40%.  
所以流畅度差距有两个来源: debug 构建 (上一篇坐实的大头) 和 Compose 本身在低端设备上的开销.

## 做了哪两个改动

1. 动画收窄:
   - `app/src/main/java/net/imknown/android/forefrontinfo/ui/base/list/MyModelListScreen.kt`  
     删掉每个列表项上的 `animateItem()`.
   - `app/src/main/java/net/imknown/android/forefrontinfo/ui/base/list/MyModelCard.kt`  
     `animateContentSize()` 只挂在会原地变高的那一行 (`model.type == MyModelType.OutdatedTargetSdkApk`),  
     不再挂到每张卡片.
1. 页面保持组合: `app/src/main/java/net/imknown/android/forefrontinfo/ui/AppRoot.kt`  
   访问过的标签页一直留在组合里, 只切可见性 (zIndex 让当前页在最上层接收点击, alpha 0 隐藏其余页);  
   没访问过的页不组合, 与旧版首次访问才创建 Fragment 一致. 访问记录用 `remember` 保存,  
   进程死亡后回到首次访问才组合. 顺带删掉了 `NavDisplay` 的 `transitionSpec` 和那段已经过时的注释  
   (每个栈只有根条目, 栈内永远不发生切换, 过渡不会运行).

改完跑过 `:app:assembleFossRelease`, 装上设备做了冒烟: 冷启动, 四个标签来回切换, 不崩, 焦点正常.

## 改动后的复测

| 场景 | Compose release (改动前) | Compose release (改动后) | View release |
|---|---|---|---|
| 冷启动耗时 | 618 / 716 / 816 ms | 539 / 567 / 669 ms | 564 / 587 / 593 ms |
| 滚动属性页掉帧比例 | 11% 到 12% | 10.5% 到 11% | 4.2% 到 4.3% |
| 滚动属性页 99 百分位帧耗时 | 69 到 73 ms | 65 到 69 ms | 40 到 44 ms |
| 切换标签 90 百分位帧耗时 | 73 到 81 ms | 53 到 65 ms | 32 ms |
| 切换标签 99 百分位帧耗时 | 300 ms | 150 到 200 ms | 61 到 105 ms |

核实程度: 已验证.

## 结论

1. 两个改动有效, 但幅度有限.  
   切换标签最慢的帧从 300 ms 缩到 150 到 200 ms, 90 百分位从 73 到 81 ms 缩到 53 到 65 ms;  
   冷启动追平 View 版 (539 到 669 ms 对 564 到 593 ms, 部分可能是批次间波动).  
   滚动属性页几乎没动: 掉帧比例从 11% 到 12% 缩到 10.5% 到 11%.  
   核实程度: 已验证.
1. 滚动属性页与 View 版的差距留给了下一次调查 (本目录的 [02-滚动掉帧调查](02-滚动掉帧调查.md)).  
   动画收窄后差距还在, 说明大头不在动画上.
1. 两个改动在设备上的内存代价没有单独测.  
   页面保持组合会多占一点内存, 但只有访问过的页才算, 和旧版行为一致.  
   核实程度: 不确定 (没测).
1. 这两个改动还没有提交, 也没有走 review.  
   按本仓库的流程, 提交前要过 review (规则见 `docs/agents-cn/11-构建与验证.md`).
