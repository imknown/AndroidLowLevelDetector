<a id="i73"></a>

# 73 SettingsStore 的双流表示与三份映射抄写

> 返回 [README 索引](../README.md) · [1 · 架构与分层](../README.md#1--架构与分层).

**严重程度: P2 | 修复难度: 中**  
**出处**: 2026-10-16 项目分析 PA-03 与 PA-10  
([archived/2026-10-16-project-analysis-cn/problem-inventory.md](../../../survey/archived/2026-10-16-project-analysis-cn/problem-inventory.md)),  
已按当前代码重新核实 (2026-11-29, 逐条已验证).

## 问题核心代码

`ui/settings/repository/SettingsStore.kt:50-64` 同时暴露原始字符串流与枚举流:

```kotlin
val themeValue: StateFlow<String> = ...        // 原始串
val themeMode: StateFlow<AppThemeMode> = ...   // 枚举
val scrollBarValue: StateFlow<String> = ...
val scrollBarMode: StateFlow<ScrollBarMode> = ...
```

配对赋值写在两处: 构造播种 (`:129-134`) 与偏好监听回调 (`:98-108`);  
存值无法识别时两者分叉: `parseThemeMode` 回退 `FollowSystem` (`:79-83`),  
原始串流保留原值 (`:99-100`); 迁移路径是第三处必须同时维护的写点 (`:125-128`).

键与存储值取自 11 处 `MyApplication.getMyString(R.string.*)` (`:33-45`); 枚举映射在两个 `when` 里  
第二次书写 (`:79-91`); 标签与值的配对在 `ui/settings/res/values/arrays.xml` 用四个平行数组第三次表达,  
消费处靠 `labels.zip(values)` 下标配对 (`SettingsScreen.kt:348`).  
资源名与值不一致两处: `strings.xml:28` 的 `function_allow_network_data_key` 值是  
`about_allow_network_data_key`; `strings.xml:32` 的  
`function_outdated_target_order_by_package_name_first_key` 值少了 `_first`.  
`SettingsStore.kt:48-49` 的注释把 "两条流在同一回调里一起更新" 记为约定: 靠约定, 不靠类型.

## 直接原因

一个枚举型设置的 "持久化表示" (字符串) 与 "运行时表示" (枚举) 被当成两个事实各存一份流,  
同步靠回调手工成对; SharedPreferences 的键 "顺手" 用了字符串资源的值, 于是映射在  
store, `when`, `arrays.xml` 三处各写一遍.

## 根本原因

没有 "设置项" 的一等抽象: 键, 取值域, 解析, 显示标签本来是同一个定义的四面,  
现在每一面散在一个文件里, 各写一遍. 与 [#03](03-无三态模型与注册表.md) 的 "定义无单一归属" 同根.

## 修复方案

只持久化一种表示, 另一种由它派生 (`map { parse(it) }`), 写点收到一处;  
键与存储值改为代码内常量 (资源只留显示标签), 两个 `when` 与平行数组的重复映射随之消除.

其他做法为什么不行: 保留双流加测试锁同步, 是把约定从类型搬进测试, 每新增一个设置项  
(现在 4~6 处的清单见 README 总体诊断) 都要再复制一对流与两处配对, 成本随设置项数线性增长;  
只把键改成常量而不收表示, 解决不了 "不可识别值分叉" 的那一半.
