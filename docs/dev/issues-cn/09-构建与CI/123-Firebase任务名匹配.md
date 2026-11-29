<a id="i123"></a>

# 123 Firebase 插件按任务名匹配禁用 Foss 任务, 且每次配置都打印

> 返回 [README 索引](../README.md) · [9 · 构建与 CI](../README.md#9--构建与-ci).

**严重程度: P3 | 修复难度: 低**  
**出处**: issues-cn #55 第 6 项; 已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

```kotlin
// AndroidApplicationFirebaseConventionPlugin.kt
tasks.matching { it.name.startsWith("process$flavorFoss") && it.name.endsWith("GoogleServices") }   // :53-54
tasks.matching { it.name.contains("Crashlytics") && it.name.contains(flavorFoss) }                  // :60-61
    .configureEach { it.enabled = false }
println("Task $name disabled.")    // :44, 每禁一个打印, 每次配置都执行
```

禁用方案本身是有意选择 (见归档 [57-foss 纯度防护](../archived/10-权限与合规/57-foss纯度防护.md));  
本条只登记 "按名字匹配" 与 "每次配置 println" 两个实现细节.

## 直接原因

Google Services 与 Crashlytics 插件的 Foss 任务没有按变体 API 拿句柄,  
退而求其次按任务名前缀/包含匹配.

## 根本原因

按名字匹配把 AGP/插件的命名约定当成了契约: AGP 改任务名就静默失配  
(Foss 构建里混进 GoogleServices 任务时, 现在没有任何信号).

## 修复方案

匹配改按变体属性过滤 (`variant.flavorName == Foss` 的任务容器), 或按插件扩展的  
variant API 拿任务句柄; println 换 logger 或删.

其他做法为什么不行: 反过来 "只在 Firebase flavor 应用插件" 需要拆分 convention  
插件的注册方式 (现在两个 flavor 共用一个插件), 动的是选型, 不是本条量级.
