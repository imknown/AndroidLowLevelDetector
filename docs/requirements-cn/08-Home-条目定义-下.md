# 08-Home-条目定义-下

> **状态**: **living**, [需求文档](README.md) 的一篇. 这一份收 HOME-12 到 HOME-23 的定义块;  
> HOME-01 到 HOME-11 在 [07-Home-条目定义-上](07-Home-条目定义-上.md), 三屏条目表与条目模板在 [04-检测条目目录](04-检测条目目录.md).

#### HOME-12 DSU (动态系统更新)

- **问题**: 设备是否支持动态系统更新?
- **手段**: `persist.sys.fflag.override.settings_dynamic_system`,  
  以及 `sys.fflag.override.settings_dynamic_system` 属性.
- **三态语义**: 绿: 任一属性表明 DSU 已开启; 红: 其余情况, 关闭时这一行显示 `Unknown`.  
  这个条目没有琥珀色结果.

#### HOME-13 Mainline (Google Play 系统更新)

- **问题**: 已安装的 Mainline 模块是否达到或超过 Google 为这个版本发布的版本?
- **手段**: 框架的 `config_defaultModuleMetadataProvider` 字符串资源 (经 `Resources.getSystem()` 读取),  
  再读那个提供者包的版本名, 与参考数据比对.
- **三态语义**: 绿: 已安装模块的版本达到发布的版本;  
  红: 更低, 提供者或其包读不到, 以及没有参考数据时. 这个条目没有琥珀色结果.

#### HOME-14 VNDK (vendor NDK)

- **问题**: 设备是否带有内置 VNDK, 它是不是当前的?
- **手段**: `ro.vndk.version` 和 `ro.vndk.lite` 属性, 与参考数据比对.
- **三态语义**: 绿: 有 VNDK 版本, 且达到或超过稳定版的 API 级别 (或者设备运行最新预览版),  
  并且不是 Lite 构建; 琥珀: 版本更低, 或者是 Lite 构建;  
  红: 没有 VNDK 版本, 以及没有参考数据时.

#### HOME-15 APEX (flattened)

- **问题**: 设备是否使用 APEX?
- **手段**: `ro.apex.updatable` 属性和挂载表.
- **三态语义**: 绿: APEX 可更新; 琥珀: 只有 flattened APEX 挂载, 且 APEX 不可更新;  
  红: 两者都不成立.

#### HOME-16 开发者选项

- **问题**: 开发者选项是否已打开?
- **手段**: 公开 SDK API (`Settings.Global.DEVELOPMENT_SETTINGS_ENABLED`).
- **三态语义**: 绿: 已关闭; 红: 已打开. 这个条目没有琥珀色结果.

#### HOME-17 ADB

- **问题**: ADB 调试是否已打开?
- **手段**: 公开 SDK API (`Settings.Global.ADB_ENABLED`).
- **三态语义**: 绿: 已关闭; 红: 已打开. 这个条目没有琥珀色结果.

#### HOME-18 ADB 认证

- **问题**: ADB 是否要求密钥认证?
- **手段**: `ro.adb.secure` 属性.
- **三态语义**: 绿: 认证已开启; 红: 未开启. 这个条目没有琥珀色结果.

#### HOME-19 加密

- **问题**: 设备存储是否已加密?
- **手段**: 公开 SDK API (`DevicePolicyManager.storageEncryptionStatus`).
- **三态语义**: 绿: 存储已加密 (用凭据密钥或每用户密钥);  
  琥珀: 已加密, 但用的是默认密钥且没有设置凭据;  
  红: 未加密, 不支持加密, 以及其他任何状态.

#### HOME-20 SELinux

- **问题**: SELinux 是否处于 enforcing?
- **手段**: shell 命令 (`getenforce`).
- **三态语义**: 绿: 模式是 enforcing; 命令被拒, 而这次被拒本身就说明策略在 enforcing, 也算绿;  
  琥珀: 模式是 permissive; 红: 已关闭, 以及读不到模式时.

HOME-20 的定档看 `getenforce` 的结果; 命令被拒时, 这次被拒本身就说明策略在 enforcing, 也算绿:

```mermaid
flowchart TD
    A{命令结果} -->|enforcing| G[绿]
    A -->|被拒| G
    A -->|permissive| Y[琥珀]
    A -->|已关闭| R[红]
    A -->|"读不到模式"| R
```

#### HOME-21 Toybox

- **问题**: 设备是否带有 Toybox, 它的版本与上游相比怎样?
- **手段**: shell 命令 (`toybox --version`), 与参考数据比对.
- **三态语义**: 绿: 已安装版本达到参考的稳定版; 琥珀: 达到参考的支持版;  
  红: 更低, 没有找到 Toybox, 或没有参考数据时.

#### HOME-22 WebView 实现

- **问题**: 当前用的是哪个 WebView 实现, 它是不是当前的?
- **手段**: 对 `WebViewUpdateService.getAllWebViewPackages` 的反射读取,  
  公开 SDK API (`WebViewCompat.getCurrentWebViewPackage`), 与参考数据比对.
- **三态语义**: 绿: 内置提供者的版本达到参考的稳定版;  
  琥珀: 只有当前实现的版本达到它; 红: 其余情况, 以及没有参考值时.

HOME-22 的定档把内置提供者与当前实现的版本分别和参考的稳定版比, 路径画在下面这张图里:

```mermaid
flowchart TD
    A{有无参考值} -->|没有参考值| R[红]
    A -->|有参考值| B{内置提供者达到稳定版}
    B -->|达到| G[绿]
    B -->|没达到| C{当前实现达到稳定版}
    C -->|达到| Y[琥珀]
    C -->|没达到| R
```

#### HOME-23 targetSdk 过旧的应用

- **问题**: 哪些预装系统应用的目标 SDK 低于设备的 SDK, 有几个?
- **手段**: 公开 SDK API (`PackageManager.getInstalledApplications`), 只筛预装系统应用,  
  以及 `ro.product.first_api_level` 属性.
- **三态语义**: 绿: 没有目标 SDK 更旧的预装系统应用, 且设备运行最新稳定版或预览版;  
  琥珀: 没有这类应用, 但设备不在最新版本上; 红: 至少有一个这类应用, 以及没有参考数据时.
