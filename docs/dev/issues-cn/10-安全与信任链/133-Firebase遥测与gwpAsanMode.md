<a id="i133"></a>

# 133 Firebase flavor 带遥测, gwpAsanMode 对所有构建生效

> 返回 [README 索引](../README.md) · [10 · 安全与信任链](../README.md#10--安全与信任链).

**严重程度: P3 | 修复难度: 低 | 状态: 待负责人定**  
**出处**: 2026-10-16 项目分析 PA-70; 已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

```kotlin
// AndroidApplicationFirebaseConventionPlugin.kt:20-31
//   google-services + firebase-crashlytics-ndk 插件, bom/analytics 依赖
// :34-40  nativeSymbolUploadEnabled = true 遍历 buildTypes
// :42-67  Foss flavor 的对应任务 enabled = false (默认构建不受影响)
// AndroidManifest.xml:15
android:gwpAsanMode="always"     // 对所有构建类型和两种 flavor 生效
```

代码里唯一的网络开关 `allowNetworkData` 只决定是否取 lld.json, 不影响这两个库  
(全仓没有 `setAnalyticsCollectionEnabled`).  
在一个以暴露设备信息为主题的应用里, 这个变体值得一次明确的隐私决定;  
数据申报需与隐私政策文件的说法一致.

## 直接原因

Firebase flavor 是发布渠道需要 (崩溃上报), 遥测库随插件进来;  
`gwpAsanMode` 是 manifest 模板行, 应用时没有做构建类型维度的区分.

## 根本原因

"哪个渠道带什么" 与 "原生内存检测的代价谁付" 没有立项时的一次性决定,  
两者都停在默认形态 (原 Q-03).

## 修复方案 (待负责人定, 原 Q-03)

- **遥测**: 确认 "Firebase 渠道带 Analytics+Crashlytics, Foss 渠道不带" 即现状,  
  记录后按有意接受归档; 或收窄 (去掉 Analytics 只留 Crashlytics;  
  代价: 失去统计能力, 收益是少一类数据申报).
- **gwpAsanMode**: 候选 A 保留全局 (代价: 常驻 native 分配开销与更少的可复用槽位,  
  无测量支撑); 候选 B 只给需要的构建 (debug 或 Firebase) 开, 借 manifest  
  source set 区分; 候选 C 拿掉 (代价: 失去原生崩溃的可定位性).

`nativeSymbolUploadEnabled` 与 gwpAsan 的取舍同一批定.
