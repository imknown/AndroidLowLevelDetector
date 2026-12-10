# 06-API-Diff-页面的可用性

> **状态**: **frozen**. 记下 2026-12-10 对这组 API Diff 页面的实测.

## 负责人补充的一条

`/all-diffs` 与 `/statistics` 是 Android 18 才开始有的页面, 早期只有 `/changes`.

这条修正了 2026-12-08 那轮的判断. 那轮看到 `36-incr/all-diffs` 和 `37.2-incr/all-diffs` 返回 404,  
就推断这套 URL "不是完整契约", 那个推断不成立: 早期版本的入口本来就只有 `/changes`.

## 实测结果

| 页面 | 结果 |
|---|---|
| `d-beta1/changes` | 存在, 标题 `API Differences Report: 37.2 to d-beta1` |
| `d-beta1/all-diffs` | 存在, 页头 `Total: 118 (30 added, 28 changed, 60 removed)` |
| `d-beta1/statistics` | 存在, 生成时间 2026-12-03 |
| `d-beta2/all-diffs` | 404, Beta 2 到 12-10 还没发布 |
| `36-incr/all-diffs` | 404 |
| `36/all-diffs` | 404 |
| `37.2-incr/all-diffs` | 404 |

最后三行不能当"页面不存在"的证据, 只能说明 `all-diffs` 这个新页面没有回溯生成.

`37.2/changes` 这个地址在本机反复抓取失败, 报的是网络层错误, 不是 404.  
所以在写这份报告时, 稳定版 `/changes` 页有没有内容, 标不确定.

## 两个页面口径不同

同一个 d-beta1:

- `all-diffs` 页头写 `60 removed`.
- `statistics` 页写 Removals 只有 **1**.

差别在计数方式. `all-diffs` 按成员逐条数, 一个包被移除会展开成几十个类和方法.  
`statistics` 只数最高层元素, 整个 `android.adservices.ondevicepersonalization` 包算 1 个.

两页都对, 混着用就会得出互相矛盾的清单.

## d-beta1 新增了什么

30 个新增里, 有几项适合当存在性探针:

- `android.system.OsConstants` 的 6 个 `POSIX_FADV_*` 字段.
- `android.system.Os.posix_fadvise(FileDescriptor, long, long, int)`.
- `android.app.appsearch.EmbeddingVector.QuantizedData` 这个新类.
- `android.widget.photopicker.NavigationTabConstants` 这个新类.

## 结论

API Diff 能当离线符号表, 但判 Beta 的活已经由 `PREVIEW_SDK_INT` 干完了, 它没有增量价值.

**核实程度**: 页面存在性与 30/28/60 这组数字已验证; 负责人补充的页面起始版本属于他的判断, 本报告按他的说法修正,  
没有独立核到官方说明; `37.2/changes` 的内容不确定.
