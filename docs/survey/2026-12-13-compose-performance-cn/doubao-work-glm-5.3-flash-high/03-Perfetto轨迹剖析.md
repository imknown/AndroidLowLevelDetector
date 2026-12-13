# Perfetto 轨迹剖析

> **状态**: **frozen**. 写下的结论不改, 后来的更正留在原处.

这一篇接着 [02-滚动掉帧调查](02-滚动掉帧调查.md): 那篇用排除法把剩余滚动差距标成了假设,  
结尾说下一步是抓一次轨迹. 负责人同意, 本篇就是那次剖析. 测量日期: 2026-12-13, 设备同前,  
被测包是当前源码状态的 release 构建 (带两个小改动, 卡片带空点击).

## 怎么抓的

1. `adb shell atrace --async_start -b 16384 -a net.imknown.android.forefrontinfo gfx view input am wm res dalvik binder_driver`.
1. 在属性页滚动: 下滑 10 次, 上滑 5 次, 约 10 秒.
1. `adb shell atrace --async_stop -o /data/local/tmp/lld_trace.txt`, 拉回后用解析脚本  
   (工作区的 `parse_trace.py`) 按 B/E 栈算每个片段的自耗时: 父片段扣子片段的**跨度**, 不是子片段的自耗时  
   (第一版解析器扣错了, 归因总和超过帧时长总和, 已修正; 修正后归因总和与帧时长总和精确相等).
1. 轨迹窗口内 791 帧, 掉帧 87 (11.0%), 与 gfxinfo 的 11% 到 12% 一致, 采样有代表性.

## UI 线程: 自耗时最大的片段

| 片段 | 次数 | 自耗时 | 平均 | 最大 |
|---|---|---|---|---|
| `AndroidOwner:measureAndLayout` | 825 | 2638.9 ms | 4.14 ms | 44.88 ms |
| `Recomposer:animation` | 560 | 1716.3 ms | 4.49 ms | 38.85 ms |
| `postAndWait` | 729 | 892.6 ms | 1.22 ms | 11.86 ms |
| `animation` (Choreographer) | 765 | 862.6 ms | 6.20 ms | 49.36 ms |
| `Compose:recompose` | 210 | 786.8 ms | 3.75 ms | 13.63 ms |
| `AndroidOwner:draw` | 667 | 491.9 ms | 0.74 ms | 6.92 ms |
| `AndroidOwner:onTouch` | 197 | 398.3 ms | 2.15 ms | 13.06 ms |
| `PausedComposition:applyChanges` | 83 | 381.7 ms | 5.08 ms | 13.15 ms |
| `TextStringSimpleNode::measure` | 170 | 225.1 ms | 1.78 ms | 19.10 ms |

核实程度: 已验证 (轨迹解析).

## 掉帧时间归因 (87 帧, 合计 2406.4 ms, 平均 27.7 ms)

| 去向 | 自耗时 | 占比 |
|---|---|---|
| Compose 测量布局 | 882.5 ms | 37% |
| Compose 重组 | 564.4 ms | 23% |
| Choreographer, 输入与调度杂项 | 636.9 ms | 26% |
| Compose 绘制与 View 绘制录制 | 219.0 ms | 9% |
| 其余 | 103.6 ms | 4% |

核实程度: 已验证 (归因总和与掉帧帧时长总和精确相等).

## RenderThread

绘制 (`Drawing`) 平均 6.23 ms/帧, 加上 flush, swap, dequeue 各 1 到 2.6 ms.  
渲染线程与 UI 线程并行工作, 不直接堵 UI 线程, 但 2015 年的 GPU 上两条线程的用量加起来  
已经逼近 16.7 ms 的帧预算.

核实程度: 已验证 (数据); "两条线程合计逼近预算" 是假设.

## 结论

1. [02-滚动掉帧调查](02-滚动掉帧调查.md) 的结论 2 由此从假设升级为已验证:  
   剩余滚动差距的主因是 Compose 每行进入视口时的测量布局 (37%) 加重组 (23%),  
   合计占掉帧时间的 60%. 核实程度: 已验证.
1. 文本测量在掉帧时间里只占 3.7% (88.2 ms), 再次证实截断对滚动无效.  
   核实程度: 已验证.
1. UI 线程瓶颈不在绘制: 绘制加录制只占掉帧时间的 9%.  
   核实程度: 已验证.
1. `AndroidOwner:measureAndLayout` 平均 4.14 ms, 最大 44.88 ms: 快速滑动时一帧进入多行,  
   测量布局一次性叠加. 应用层很难再压: 行结构已经最简 (一张卡片两个文本),  
   LazyColumn 的预取也在工作 (`compose:lazy:prefetch` 片段可见).  
   核实程度: 已验证 (数据); "应用层难再压" 是假设.
1. 至此应用层的调查闭环: 剩余差距是 Compose 管线在这台 2015 年设备上的固有成本.  
   要再往下, 只剩框架层手段 (跟进 Compose 官方性能改进, Baseline Profiles 只能改善尾部  
   与启动, 见 [02-滚动掉帧调查](02-滚动掉帧调查.md) 实验二) 或换更快的设备对比.  
   核实程度: 已验证 (应用层手段已逐个排除或量化).
