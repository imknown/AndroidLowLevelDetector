# 覆盖表

> 状态: **living**. 字段见 [21-升级调查与报告规范](../../../agents-cn/21-升级调查与报告规范.md) 的 `运行清单与对照表` 一节.

每个范围项写归哪份报告, 覆盖到什么程度. 程度分三档: 已覆盖, 部分覆盖, 缺口; 用不着查的写不适用.  
"负责分片" 一列的 A 是 [run-plan.md](run-plan.md) 的分片表里唯一的那一份.

## 调查范围

| 范围项 | 负责分片 | 报告 | 状态 |
|---|---|---|---|
| 版本线: 从首个公开预览版到 Stable | A | [01-版本线](01-版本线.md) | 部分覆盖: Beta 1 之后的版本还没发布 |
| 新增 | A | [02-逐版本变更](02-逐版本变更.md) | 已覆盖: 只到 Beta 1 |
| 行为变化与默认值 | A | [02-逐版本变更](02-逐版本变更.md) | 已覆盖: 只到 Beta 1 |
| 废弃与移除 | A | [02-逐版本变更](02-逐版本变更.md) | 已覆盖: 发布说明, 加 API diff 报告的字母总表 |
| 已知问题与生态阻塞 | A | [02-逐版本变更](02-逐版本变更.md) | 已覆盖 |
| 兼容矩阵 | A | [03-兼容矩阵](03-兼容矩阵.md) | 部分覆盖: 设备上的行为没测 |
| 依赖树对比 | A | [03-兼容矩阵](03-兼容矩阵.md) | 不适用: 没有改任何依赖坐标 |
| 安全与供应链 | A | [03-兼容矩阵](03-兼容矩阵.md) | 部分覆盖: SDK 平台包的校验和没核 |
| 下游兼容 | A | [03-兼容矩阵](03-兼容矩阵.md) | 不适用: 数据格式和序列化没动 |
| 工具链与验证通道 | A | [03-兼容矩阵](03-兼容矩阵.md) | 部分覆盖: Android Studio 里那条验证通道没跑 |
| 本仓库影响, 实施建议, 验收与回退 | A | [04-本仓库影响](04-本仓库影响.md) | 部分覆盖: 模拟器上的对照没做 |

## 读过的官方页面

地址都在 developer.android.google.cn 下, 读的英文版.

| 页面 | 程度 |
|---|---|
| Beta 1 发布说明 (`about/versions/18/release-notes`) | 已覆盖 |
| Beta 1 博客 (`blog/posts/the-first-beta-of-android-18`) | 已覆盖 |
| SDK 安装页 (`about/versions/18/setup-sdk`) | 已覆盖 |
| 总览 (`about/versions/18/overview`) | 已覆盖 |
| 迁移 (`about/versions/18/migration`) | 已覆盖 |
| 新特性与行为变化 (`about/versions/18/features-and-changes`) | 已覆盖 |
| 获取方式 (`about/versions/18/get`) | 已覆盖 |
| 设备 (`about/versions/18/devices`) | 已覆盖 |
| 反馈 (`about/versions/18/feedback`) | 已覆盖 |
| GSI 发布说明 (`about/versions/18/gsi-release-notes`) | 已覆盖 |
| API diff (Beta 1) (`sdk/api_diff/d-beta1`) | 已覆盖: 读了总览页和字母总表, 没逐个读成员的详情页 |
| 参考文档更新 (Reference updates) | 不适用: 它是左侧导航里的一组, 里面只有 API diff 一个子页 |
| Android Gradle Plugin 9.5 和 9.6 的发布说明 | 已覆盖 |
| SDK Build Tools 发布说明 | 已覆盖: 页面停在旧版本, 没列 37 和 38 |
| Android Studio 预览版下载页 | 已覆盖 |

## 其他来源

| 来源 | 程度 |
|---|---|
| Reddit 帖 (用浏览器读的) | 已覆盖: 只读了正文和首屏评论 |
| Robolectric 兼容表和 4.18.1 的源码 | 已覆盖 |
| NDK 的发布标签 | 已覆盖: 只核了标签名 |
| SDK 仓库清单 (`repository2-3.xml`) | 已覆盖: 只核了 build tools 和 platform 的包名 |
| Robolectric 的 issue 跟踪器 | 已覆盖: 只搜了标题, 看了三张支持单的状态 |
