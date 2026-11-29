# 07-Home-条目定义-上

> **状态**: **living**, [需求文档](README.md) 的一篇. 这一份收 HOME-01 到 HOME-11 的定义块;  
> HOME-12 到 HOME-23 在 [08-Home-条目定义-下](08-Home-条目定义-下.md), 三屏条目表与条目模板在 [04-检测条目目录](04-检测条目目录.md).

#### HOME-01 检测模式 (在线 / 离线)

- **问题**: 这次检测用的是哪份参考数据, 它是哪一天的?
- **手段**: 应用自己的参考数据, 来自服务器, 私有缓存或内置 assets (FR-16).
- **三态语义**: 绿: 服务器 json 已取到, 解析成功并用于本次检测;  
  红: 本次用的是私有缓存或内置 json, 包括在线尝试失败后继续离线的情况;  
  红: 一份可用的 json 都没有, 版本位置显示 `Unknown`. 这个条目没有琥珀色结果.

#### HOME-02 Android 版本

- **问题**: 这个 Android 版本是最新的吗, 上游还支持它吗?
- **手段**: 公开 SDK API (`Build.VERSION`), 与参考数据比对.
- **三态语义**: 绿: 设备运行的是最新稳定版或最新预览版;  
  琥珀: 不是最新, 但上游仍支持; 红: 上游已不支持, 以及没有参考数据可比对时.

#### HOME-03 SDK 扩展版本

- **问题**: 设备是否支持当前稳定版 Android 的 SDK 扩展级别?
- **手段**: 公开 SDK API (`Build.VERSION.SDK_INT` 和 SDK 扩展级别), 与参考数据比对.
- **三态语义**: 绿: 设备的扩展级别达到或超过稳定版的扩展级别;  
  红: 低于它, 或设备太旧没有 SDK 扩展特性 (Android 10 及以下), 或没有参考值.  
  这个条目没有琥珀色结果.

#### HOME-04 Build ID

- **问题**: 这个构建是否和参考数据里那个 Android 版本的构建一样新?
- **手段**: 公开 SDK API (`Build.ID`),  
  `ro.system.build.id` / `ro.vendor.build.id` / `ro.odm.build.id` 属性, 与参考数据比对.
- **三态语义**: 绿: 构建日期不早于那个版本参考数据里的第一条构建;  
  琥珀: 设备运行最新稳定版或预览版, 但构建日期更早; 红: 其余情况, 以及没有参考数据时.

HOME-04 的定档路径画在下面这张图里, 更早时才看设备在不在最新稳定版或预览版上:

```mermaid
flowchart TD
    A{有无参考数据} -->|没有参考数据| R[红]
    A -->|有参考数据| B{构建日期与第一条比}
    B -->|不早于第一条| G[绿]
    B -->|更早| C{"在最新稳定版或预览版"}
    C -->|在最新版| Y[琥珀]
    C -->|不在| R
```

#### HOME-05 安全补丁 (两行)

- **问题**: 平台安全补丁级别和厂商安全补丁级别是否达到参考级别?
- **手段**: 公开 SDK API (`Build.VERSION.SECURITY_PATCH`), `ro.vendor.build.security_patch` 属性,  
  与参考数据比对.
- **三态语义** (每一行): 绿: 设备的级别达到或超过参考级别;  
  琥珀: 低于参考级别, 但还在同一年月; 红: 更低且不是同一年月, 值为空, 或没有参考值.

HOME-05 的平台与厂商两行各走一遍下面这张定档图:

```mermaid
flowchart TD
    A{有无参考值} -->|没有参考值| R[红]
    A -->|有参考值| B{本行级别值}
    B -->|为空| R
    B -->|有值| C{与参考级别比}
    C -->|达到或超过| G[绿]
    C -->|低于| D{与参考同年月}
    D -->|同年月| Y[琥珀]
    D -->|不同年月| R
```

#### HOME-06 性能等级

- **问题**: 设备声明的是哪一档媒体性能等级?
- **手段**: 公开 SDK API (`Build.VERSION.MEDIA_PERFORMANCE_CLASS`).
- **三态语义**: 绿: 声明的等级等于设备的 SDK 级别; 琥珀: 比这个等级低一级;  
  红: 更低, 没有声明等级, 或设备太旧没有这个字段 (Android 11 及以下).

#### HOME-07 内核

- **问题**: Linux 内核是否达到或超过 Android 上游为同一主次版本号提供的版本?
- **手段**: `os.version` 系统属性, 与参考数据比对.
- **三态语义**: 绿: 内核达到或超过同一主次版本号的支持版本;  
  琥珀: 主次版本号相同但版本更低; 红: 参考数据里没有相同主次版本号, 以及没有参考数据时.

HOME-07 的定档路径画在下面这张图里:

```mermaid
flowchart TD
    A{有无参考数据} -->|没有参考数据| R[红]
    A -->|有参考数据| B{参考有相同主次版本号}
    B -->|没有相同主次| R
    B -->|有相同主次| C{与上游支持版本比}
    C -->|达到或超过| G[绿]
    C -->|更低| Y[琥珀]
```

#### HOME-08 A/B 更新

- **问题**: 设备是否使用无缝 A/B 更新?
- **手段**: `ro.build.ab_update`, `ro.boot.slot_suffix` 和相关的 virtual A/B 属性.
- **三态语义**: 绿: 所查属性里有任何一个表明 A/B 已开启, 这一行还会写出当前 slot,  
  以及 virtual A/B 是否为 retrofit. 红: 没有一个属性表明. 这个条目没有琥珀色结果.

#### HOME-09 system-as-root (SAR)

- **问题**: 系统是否挂载为根, 是哪种布局?
- **手段**: `ro.build.system_root_image` 属性和挂载表.
- **三态语义**: 绿: 布局是 2SI 或 `/` 挂载; 琥珀: legacy SAR 或 recovery SAR;  
  红: 设备不是 system-as-root, 以及 Android 8 及以下, 那里这项检测不适用.

#### HOME-10 动态分区

- **问题**: 设备是否使用动态分区?
- **手段**: `ro.boot.dynamic_partitions` 和 `ro.boot.dynamic_partitions_retrofit` 属性.
- **三态语义**: 绿: 动态分区已开启, 或者是 retrofit 来的; 红: 两者都不成立.  
  这个条目没有琥珀色结果.

#### HOME-11 Treble 与 GSI 兼容性

- **问题**: 设备是否支持 Project Treble, 是否兼容通用系统镜像 (GSI)?
- **手段**: Treble 行用 `ro.treble.enabled` 属性和磁盘上的 vendor VINTF 文件;  
  GSI 行用读取 vendor namespace 配置的 shell 命令.
- **三态语义** (两行):
  - **Treble 行**: 绿: Treble 已开启, 且存在 vendor manifest, manifest 片段或 SKU manifest;  
    琥珀: Treble 已开启, 但只有 legacy no-fragments 布局或其他布局; 红: Treble 未开启.
  - **GSI 行**: 绿: 命令报告 vendor namespace 兼容;  
    琥珀: 命令报告不兼容, 或 Treble 已开启但读不到结果;  
    红: Treble 未开启, 或设备太旧做不了这项检查 (Android 8 及以下).

HOME-11 的两行各有定档路径, 合在下面一张图里:

```mermaid
flowchart TD
    subgraph SG1["Treble 行"]
        T1{"Treble 已开启"} -->|未开启| TR[红]
        T1 -->|已开启| T2{"VINTF 文件形态"}
        T2 -->|"legacy 或其他"| TY[琥珀]
        T2 -->|"有 manifest 文件"| TG[绿]
    end
    subgraph SG2["GSI 行"]
        G1{设备太旧} -->|"是, 查不了"| GR[红]
        G1 -->|不旧| G2{"Treble 已开启"}
        G2 -->|未开启| GR
        G2 -->|已开启| G3{命令报告兼容性}
        G3 -->|兼容| GG[绿]
        G3 -->|不兼容| GY[琥珀]
        G3 -->|"读不到结果"| GY
    end
```
