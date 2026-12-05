<a id="i83"></a>

# 83 组合根 AppGraph 引用 feature 包的类型

> 返回 [README 索引](../README.md) · [1 · 架构与分层](../README.md#1--架构与分层).

**严重程度: P3 | 修复难度: 低**  
**出处**: 2026-10-16 项目分析 PA-50 的残余面  
([archived/2026-10-16-project-analysis-cn/problem-inventory.md](../../../survey/archived/2026-10-16-project-analysis-cn/problem-inventory.md)),  
已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

被点名的 `ui.common.isAtLeastAndroid16` 已从全仓库删除: `AppGraph.kt:132` 改为内联的  
`Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA`. 残余:

```kotlin
// di/AppGraph.kt:22-23
import net.imknown.android.forefrontinfo.ui.home.repository.HomeRepository
import net.imknown.android.forefrontinfo.ui.settings.repository.SettingsStore
// :66-77 的注释把这两个访问器定为图的一等入口 (测试取实例用)
```

组合根依赖 feature 包的实质仍在, 只是写法从工具函数换成了仓储与 store 的具体类型.

## 直接原因

图的访问器要向测试与 `MainActivity` 交出具体类型的实例, 于是 import 了它们的类.

## 根本原因

图没有自己的访问接口层: 访问器直出具体类, "组合根不依赖 feature" 的规则因此没有落点  
(与 [#04](04-base一词三义.md) 的 core 目标同一条线).

## 修复方案

两个候选:

- **候选 A · 接口化访问器**: 访问器返回抽象 (或收窄为图自己声明的最小接口),  
  具体类型留在 feature 内解析. 好处: 组合根的 import 收敛.  
  代价: 为两个访问器建接口, 收益与成本比一般.
- **候选 B · 移到测试桥**: 图访问器删掉, 测试需要实例时经 `MyApplication.appGraph` 直取  
  (MainActivity 本来就这么取, `MainActivity.kt:26-27`). 好处: 零接口成本, 组合根不再引用 feature.  
  代价: 测试侧取用方式变直白但不经封装, 与 [#114](../08-反模式与卫生/114-CompositionLocal静默默认值.md)  
  提到的测试宿主立项时一起定.
