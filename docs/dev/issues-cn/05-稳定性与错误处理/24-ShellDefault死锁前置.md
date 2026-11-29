<a id="i24"></a>

# 24 ShellDefault 的读后死锁是启用前的必做前置

> 返回 [README 索引](../README.md) · [5 · 稳定性与错误处理](../README.md#5--稳定性与错误处理).

**严重程度: P3 | 修复难度: 低 | 状态: 有意保留 (零调用是有意状态, 启用前必先修)**  
**出处**: 原 issues-cn #24 第 1 项 (PA-124 同源); #28 与 #45 的同项已并入本条;  
已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

`base/src/main/java/.../shell/impl/ShellDefault.kt`: 先 `waitFor()` 再读输出流  
(`:15` 等待, `:20-21` 读流), 且 `waitFor()` 无超时:

```mermaid
sequenceDiagram
    participant F as 父进程
    participant S as 子进程
    F->>S: 启动
    F->>F: 先等后读
    Note over F: 等待无超时
    S->>S: 写输出
    Note over S: 输出超管道缓冲
    Note over S: 子阻塞在写
    Note over F: 父阻塞在等
    Note over F,S: 互相死锁
```

## 直接原因

进程的 stdout/stderr 是有缓冲区的管道: 输出超过缓冲区时子进程阻塞在写,  
而父进程还在 `waitFor()`, 永远轮不到读流.

## 根本原因

"命令输出量" 在调用方眼里通常很小, 写实现时按小输出假设排了 先等后读 的顺序;  
这个假设对 libsu 的实现不成立, 对裸 `Runtime.exec` 也不成立.

## 修复方案与处理

不删. 它是 [07-代码规则](../../../agents-cn/07-代码规则.md) 记为 **不依赖 libsu 的原生备选实现**  
的那一个, 零调用是有意状态 (实际使用的是 `ShellLibSu`; 代码调用 0 处,  
`ShellResult.kt:4,8` 的 KDoc 注释有 2 处提及它). 既然留在仓里, 这条就是  
**启用前必做的前置条件**: 任何时候要接线启用, 必须先改成  
"边消费 stdout/stderr 边等进程结束" (读流完成后再 `waitFor()`, 或用独立协程消费流),  
并给 `waitFor()` 加超时. 在满足之前, 它只能保持零调用.
