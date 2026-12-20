# Compose 列表页流畅度调查 (创建于 2026-12-13)

> **状态**: **living**. 这个目录收录 Compose 迁移后 FossDebug 包流畅度问题的全部调查,  
> 放在 `docs/survey/`. 以后同类调查另起 `docs/survey/<yyyy-MM-dd-HH-mm-ss-Z>-<english-title>[-cn]/` 新目录, 不往这里追加.

下面那张表一行一次调查, 子目录名按 `调查者-模型-effort` 排.

| 调查者 | 模型 | effort | 调查日期 | 内容 |
|---|---|---|---|---|
| Doubao Work | GLM-5.4 | high | 2026-12-13 | [调查范围与方法, 主因判断, 代码开销, 与现有文档对照, 未发现问题的部分, 优化建议, 实测帧数据](doubao-work-glm-5.4-high/README.md) |
| Doubao Work | GLM-5.3-Flash | high | 2026-12-13 | [View 版对照与改动复测, 滚动掉帧调查, Perfetto 轨迹剖析, profiler 与基准配置文件评估](doubao-work-glm-5.3-flash-high/README.md) |
