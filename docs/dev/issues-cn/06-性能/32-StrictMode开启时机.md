<a id="i32"></a>

# 32 MyDebugApplication 的 StrictMode 开晚了

> 返回 [README 索引](../README.md) · [6 · 性能](../README.md#6--性能).

**严重程度: P3 | 修复难度: 低**  
**出处**: 原 issues-cn #32 第 3 项 (其余各项已拆走, 见文末去向); 已按当前代码重新核实  
(2026-11-29, 已验证).

## 问题核心代码

```kotlin
// app/src/debug/java/.../MyDebugApplication.kt:10-13
override fun onCreate() {
    super.onCreate()               // MyApplication.onCreate 先跑完: store 填初值 + initShell
    StrictMode.enableDefaults()    // 之后才开违规检测: 这段的违规全部漏检
}
```

背景 (有意接受的取舍, 不是本条的待办): 启动路径上仍有一次主线程 SP 读,  
store 首次解析 (= 构造) 时同步把两条模式流填上初值, 且 `onCreate()` 显式触发该解析  
(`base/MyApplication.kt:100` 的承重行, 见 [#75](../01-架构与分层/75-建图时序承重行.md));  
填初值必须先于任何组合前的读取 (`MainActivity.setTheme`), 换首帧正确性.

## 直接原因

`StrictMode.enableDefaults()` 写在了 `super.onCreate()` 之后,  
Application 自身的启动段 (建图, store 播种, libsu builder) 全部在检测开启前跑完.

## 根本原因

debug 入口的初始化模板把 StrictMode 当成 "onCreate 的最后一步" 而不是  
"第一件事": 它不依赖任何实例状态, 位置没有理由靠后.

## 修复方案

`StrictMode.enableDefaults()` 移到 `super.onCreate()` 之前. 一行改动,  
启动段的 SP 读与反射违规从此可见 (这正是它作为调试设施的价值).

其他做法为什么不行: 关掉 store 的主线程播种来消掉违规, 动的是  
[#75](../01-架构与分层/75-建图时序承重行.md) 登记的有意取舍 (首帧正确性),  
与本条 "让违规可见" 是两件事.

## 本文件原有各项的去向

- 第 1 项 (启动主线程 SP 读): 有意接受, 保留在上面的背景段;
- 第 2 项 (`initMyAndroid` 主线程反射): 已随归档 #09 落地解决, 删除;
- 第 4 项 (`PropertyDefault` 每次反射): 独立成 [#104](104-PropertyDefault反射未缓存.md);
- 第 5 项 (`SettingsDataSource` 每 key 反射): 并入 [#30](30-Prop页逐key查询.md) 的现状段.
