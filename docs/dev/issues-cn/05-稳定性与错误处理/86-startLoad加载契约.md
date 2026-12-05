<a id="i86"></a>

# 86 startLoad 的加载契约: 没有失败出口, 没有超时, 去重丢刷新

> 返回 [README 索引](../README.md) · [5 · 稳定性与错误处理](../README.md#5--稳定性与错误处理).

**严重程度: P1 | 修复难度: 中 | 状态: 待负责人定**  
**出处**: 2026-10-16 项目分析 PA-14, PA-21 与 issues-cn #28 第 5 项的合并  
([archived/2026-10-16-project-analysis-cn/problem-inventory.md](../../../survey/archived/2026-10-16-project-analysis-cn/problem-inventory.md)),  
已按当前代码重新核实 (2026-11-29, 逐条已验证).

## 问题核心代码

`ui/base/list/BaseListViewModel.kt:52-62`:

```kotlin
loadJob = viewModelScope.launch {          // 无 try / finally
    if (loadJob?.isActive == true) { return@launch }   // :53-55, 去重直接丢
    setLoading(true)                        // :57-58, 与 loadJob 赋值两步, 无原子性
    val models = collectModels()            // 一抛出, 下面全不可达
    setModels(models)                       // :88-92, setLoading(false) 的唯一路径
}
```

`collectModels()` 一抛出: `isLoading` 停在 `true` (页面继续转圈), 异常冲出  
`viewModelScope` (全仓没有 `CoroutineExceptionHandler`, `BaseViewModel.kt` 是空壳).  
没有超时: 全仓 `withTimeout` 零命中, `IShell` 的接口没有声明 "不抛", `ShellLibSu` 直接转发 libsu.  
加载中用户下拉一次, `:53-55` 直接 `return`, 手势不补做也不提示.

背景变化: 检测层的守卫已加密 (每个检测器包 `DetectResult.Failed`, `getMounts` 返回密封的  
`MountQueryResult`, `getBuildProp` 查 `isSuccess`), 但这些是逐个调用点的守卫,  
契约本身仍然没有失败出口.

## 直接原因

`startLoad` 把 "成功路径" 写成了唯一路径: `setLoading(false)` 只挂在 `setModels()` 之后,  
失败与超时不在函数的表达范围内; 去重条件只看 Job 存活, 不看 "用户又请求了一次".

## 根本原因

与归档 [#62](../archived/05-稳定性与错误处理/62-加载失败无兜底.md) 的决定同源:  
UI 层不接异常, 于是契约的重量全压在 "下层绝不抛" 上, 而下层 (`IShell`, 加载链)  
从来没有立过这个契约, 也没有超时兜底. 去重丢刷新是同一件事的另一面:  
"加载中" 与 "有未处理的请求" 被当成了同一个状态.

## 修复方案 (待负责人定)

- **候选 A · 维持现状并归档**: 与 #62 的决定一致 (逐点守卫 + 有意接受).  
  好处: 零改动. 代价: 一次不返回的 shell 或文件调用仍然无限转圈, 无超时;  
  下拉丢失手势的行为保留.
- **候选 B · 给下层立 "不抛 + 超时" 契约**: `IShell.execute` 把异常转成  
  `ShellResult(isSuccess = false)` 并给 `waitFor` 加超时, 加载链 (`LldLoader`) 已是  
  不抛形态可作参照. 好处: 契约成立, 转圈有界. 代价: 动 `IShell`/`ShellLibSu`/`ShellDefault`  
  三个文件 + 调用点语义核对 (返回值里失败怎么呈现, 与 [#92](92-失败行四种降级写法.md) 的失败行统一).
- **候选 C · 只修去重丢刷新**: 记 "请求过就再加载一次", 尾部补一次.  
  好处: 用户可感的行为修掉, 改动小. 代价: 失败出口与超时两个缺口仍在.

B 是把问题彻底解决的那条; A/C 是便宜候选, 只作候选列出.
