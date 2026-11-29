<a id="i102"></a>

# 102 WebView 的两笔每次加载成本: 反射链重建与为一行初始化

> 返回 [README 索引](../README.md) · [6 · 性能](../README.md#6--性能).

**严重程度: P3 | 修复难度: 低~中**  
**出处**: 2026-10-16 项目分析 PA-94 与 PA-95 的合并; 已按当前代码重新核实 (2026-11-29, 逐条已验证).

## 问题核心代码

```kotlin
// HomeRepository.kt:730-795, getBuildInWebViewProvidersAndroid7
Class.forName("android.webkit.WebViewUpdateService")            // :733, 每次 run
... getDeclaredField(name) x5                                   // :741-742, 逐字段
// :668 逐提供商 getPackageInfoOrNull, :690 WebViewCompat.getCurrentWebViewPackage

// OthersRepository.kt:241-250 → RomDataSource.kt:26
WebSettings.getDefaultUserAgent(context)                        // 调用点 OthersDetectorCatalog.kt:136
```

反射结果只依赖 WebView 包状态, 无进程缓存; "getDefaultUserAgent 会拉起 WebView 进程"  
是平台行为, 仓库内不可证 (标 假设), 调用链本身已验证.

## 直接原因

两处都按 "每次现查" 写: 反射没有缓存, User-Agent 是一行信息却用了一次  
重量级系统调用.

## 根本原因

与 [#100](100-离线lld重复解析.md)/[#101](101-每次刷新全量枚举已安装应用.md) 同型:  
"结果只随罕见事件变化" (WebView 更新, WebView 包状态) 的数据没有缓存层,  
检测的纯函数式写法天然每次现查.

## 修复方案

反射链按进程缓存或按 WebView 包状态失效; User-Agent 那行改为用时才算  
(展开式) 或标注它的触发代价. 两处各自独立可提交.

其他做法为什么不行: 只缓存反射的 `Class`/`Method` 对象 (像 [#104](104-PropertyDefault反射未缓存.md)  
那样), 消除的是查找成本, 逐提供商的 `getPackageInfoOrNull` 与 `getCurrentWebViewPackage`  
仍每次跑; 要缓存就缓存最终结果.
