# 导入的外部升级调查材料

> 状态: **living**.

这些文件是负责人从各家模型的网页版收集的升级调查清单.  
它们不是本仓库 agent 的独立调查子目录, 放在这里只当参考材料.  
这些是原始材料, 按原文件存放, 不按规则文件的行数上限拆分.

| 文件 | 来源 | 日期 | 主要内容 |
|---|---|---|---|
| [Claude Sonnet 5.5 high](version-upgrade-checklist-claude-sonnet-5.5-high.md) | Claude Sonnet 5.5 high | 2026-12-02 | 五段式: 值不值得升, 能不能升, 怎么升, 怎么验证, 出事怎么退. |
| [DeepSeek](version-upgrade-checklist-deepseek.md) | DeepSeek | 2026-12-02 | 传递依赖, 版本号可信度, 废弃与移除, 回滚可逆性, 安全净变化. |
| [GLM 5.3 high](version-upgrade-checklist-glm-5.3-high.md) | GLM 5.3 high | 2026-12-02 | 总览表, 高危维度, 可执行顺序. |
| [GPT](version-upgrade-checklist-gpt.md) | GPT | 2026-12-02 | 十六个调查方向, 四阶段执行流程, 六项成果. |
| [HY4 high](version-upgrade-checklist-hy4-high.md) | HY4 high | 2026-12-02 | 决策层, 生命周期, 双向兼容, 影响面, 数据可逆性, 评估卡. |
| [Qwen4 Max Thinking](version-upgrade-checklist-qwen4-max-thinking.md) | Qwen4 Max Thinking | 2026-12-02 | 收益侧, 风险侧, 执行侧, 三档新特性纪律. |

## 整理说明

- 只把 CJK 标点转成 ASCII, 把过长的行按分句断开, 内容不改.
- 原文里的版本号, 工具名, 命令和示例按原样保留.
- 不同来源的结论可能互相矛盾. 它们是参考, 不是本仓库的规则.
- 规则化的流程在 [20-版本升级工作流](../../../../agents-cn/20-版本升级工作流.md).
