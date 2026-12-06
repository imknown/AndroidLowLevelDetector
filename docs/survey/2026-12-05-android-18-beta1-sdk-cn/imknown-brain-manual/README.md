# 负责人手动实测: 预览配置的编译与模拟器运行 (调查于 2026-12-06)

> 状态: **frozen**. 负责人亲手跑出的结果, 本报告据其口述和配置原文记录.

| 项 | 值 |
|---|---|
| 调查者 | imknown |
| 模型 | 本人 (口述, 没有模型代跑) |
| effort | manual |
| 调查日期 | 2026-12-06 |

## 调查方式

手动改版本目录和 AGP 版本, 在 Android Studio 里编译, 再装到 Android 18 Beta 1 的模拟器上跑.  
没有走独立调查那套流程, 也没有让模型代跑.

## 配置

```
AGP                 = "9.6.0-alpha08"
isPreview           = "true"
buildToolsPreview   = "38.0.0-rc1"
compileSdkPreview   = "38.0-beta1"
compileSdkExtension = "25"   # 38.0-ext25
targetSdkPreview    = "DEV"
```

- 仓库里的 AGP 正式值是 `9.5.3`, canary 值是 `9.6.0-alpha07`; 这次用的是 `9.6.0-alpha08`, 比仓库 canary 还新一版.
- `compileSdkExtension` 仓库里是 24 (`# 37.2-ext24`), 这次改成 25 (`# 38.0-ext25`).
- 其余 key 跟之前的决定一致.

## 为什么是这两个版本

- Android 18 的 SDK 安装页要求用**最新预览版** Android Studio, 最低 2026.2.3 RC 2 (**已验证**, 页面原文).
- 预览版页面上的最新 Canary 是 `Stingray 1 | 2026.3.1 Canary 5` (**已验证**).
- Stingray 1 的 closed issues 页写明 Canary 5 "Released together with: Android Gradle Plugin 9.6.0-alpha08" (**已验证**).  
  所以 `alpha08` 是官方配套路径上的版本, 不是随手挑的.
- `9.5.3` 是仓库的稳定值, 两版发布说明的兼容表都写最高 API level 37, 用它编 38 属于超出官方表 (**已验证**);  
  超出表也能编, 试编译里就是这么过的, 但要挂一条警告.

## 结果

- 编译: 通过.
- 模拟器: 在 Android 18 Beta 1 的镜像上装起来, 正常运行.
- 功能: 看了一圈, 没发现明显问题.
- 核实程度: **已验证** (负责人亲手跑, 配置原文和结果由本人给出; 本报告没有复现).

## 没做的

- 三页检测结果没有逐条跟提交状态对照, 只看了 "没发现明显问题".
- 启动时间, APK 体积, 构建时间没量.
- 四条 CI 命令没有按提交状态再跑一遍.
- release 包的 `dex2oat` 检查没做.
- AGP `9.5.3` 配同一套预览值能不能编, 这次没试; 仓库正式值仍是 `9.5.3`.

## 来源

- 配置原文由负责人给出.
- Android 18 SDK 安装页: https://developer.android.google.cn/about/versions/18/setup-sdk
- Android Studio 预览版页: https://developer.android.google.cn/studio/preview
- Stingray 1 (2026.3.1) 的 closed issues 页: https://developer.android.com/studio/releases/fixed-bugs/studio/2026.3.1
- AGP 9.5 与 9.6 的发布说明: 两版的兼容表都写最高支持 API level 37; 9.6 要 Gradle 9.8.2, KGP 最低 2.2.10, JDK 17.
