# 05 SELinux 拒绝记录的 Android 14 对照

> 状态: **frozen**. 写的是 2026-12-12 拿负责人的一台 Android 14 设备跟模拟器对照的结果.  
> 要回答的是: [03 篇](03-模拟器现状.md) 里那些 SELinux 拒绝记录, 是不是 Android 18 Beta 1 新带来的.

## 对照设备

| | 模拟器 | 手机 |
|---|---|---|
| 设备 | x86_64 镜像 `sdk_gphone16k_x86_64` | Nexus 5X |
| 系统 | Android 18 Beta 1 (`DP21.261120.006`) | LineageOS 21.0, Android 14 (`AP2A.240805.005`) |
| 内核 | `6.18.32-android17-5` | `3.10.108-hiru+` |
| SELinux | Enforcing | Permissive |
| root | 没给应用 | 没找到 su |
| 装的应用 | 这次构建的 debug 包和 release 包 | 正式版 1.18.7 (最后一次更新是 2026-06-05) |

以上都是 **已验证**, 两台设备上用 `adb shell getprop` 和 `dumpsys package` 读的.

## 标签一样

跟这次对照有关的几条属性, 两台设备上 `adb shell getprop -Z <属性名>` 读出的标签逐条相同 (**已验证**):

| 属性 | 两台设备上的标签 |
|---|---|
| `ro.vendor.build.security_patch` | `vendor_security_patch_level_prop` |
| `ro.virtual_ab.enabled` | `virtual_ab_prop` |
| `persist.sys.fflag.override.settings_dynamic_system` | `dynamic_system_prop` |
| `ro.bootimage.build.fingerprint` | `build_bootimage_prop` |
| `ro.odm.build.id` | `vendor_default_prop` |
| `ro.vendor.build.id` | `build_vendor_prop` |
| `ro.build.ab_update` | `exported_default_prop` |

## 放行规则一样

做法 (**已验证**): 把两台设备上全部 `.cil` 策略文本文件拉下来 (系统的, 映射的, `system_ext` 的,  
`product` 的, `vendor` 的, `odm` 的), 解析里面的属性集定义和 `allow` 规则, 算出应用身份 `untrusted_app`  
对每个类型有哪些 `file` 权限.

| 类型 | 模拟器 | 手机 | 两台共有的 `file` 读放行对象 |
|---|---|---|---|
| `vendor_security_patch_level_prop` | 读不到 | 读不到 | `keystore`, `hal_keymaster_default`, `hal_keymint_default`, `shell`, `vendor_init` |
| `virtual_ab_prop` | 读不到 | 读不到 | `gmscore_app`, `lpdumpd`, `snapuserd`, `update_engine_common`, `update_verifier`, `shell`, `vendor_init` |
| `dynamic_system_prop` | 读不到 | 读不到 | `priv_app`, `system_app`, `shell` |
| `build_bootimage_prop` | 读不到 | 读不到 | `shell`, `update_engine_common` |
| `vendor_default_prop` | 读不到 | 读不到 | `vendor_init`, 再加 "domain 里去掉 appdomain 和 coredomain" 的那一组 |
| `proc_version` (`/proc/version` 的类型) | 读不到 | 读不到 | 只有系统组件; 另有专门针对 `untrusted_app` 的 neverallow |
| `selinuxfs` (`getenforce` 读的 `enforce` 在这里) | 读不到 | 读不到 | 应用身份只有 getattr |
| `build_vendor_prop` | 读得到 | 读得到 | `domain` |
| `exported_default_prop` | 读得到 | 读得到 | `domain` |

- 这张算法拿已知结果验过 (**已验证**). 模拟器上 logcat 有应用拒绝记录的那四个标签, 算出来都是读不到.  
  应用读到了值的 `ro.vendor.build.id` 和 `ro.build.ab_update`, 算出来都是读得到.  
  `getenforce` 那条, logcat 里应用缺的是 open 和 read, 算出来应用身份正好只有 getattr.
- 放行名单两台略有出入, 都不涉及应用身份 (**已验证**): 手机多给了 `system_app` 和 `system_server`,  
  模拟器多给了 `gsid` 和 `system_server`.

## 手机上的日志为什么不能当证据

- 手机的内核审计有限速 (**已验证**): logcat 里写着 `audit_rate_limit=5`, 测试期间 `audit_lost` 从 888 涨到 1299,  
  说明有审计记录被丢. 应用启动那一秒, logcat 里只留下 `dynamic_system_prop` 三条和 `getenforce` 两条.
- 所以手机上 "logcat 里没有某个标签的拒绝记录", 说明不了它放行了.
- 另有一类记录根本不会出现: 两台设备的策略文本里都有 `dontaudit appdomain vendor_default_prop` (**已验证**).  
  [03 篇](03-模拟器现状.md) 的属性表第一版据此把 `ro.odm.build.id` 判成 "读得到", 那个判断错了, 已按策略文本改正.

## 手机上应用的显示

- 手机的 SELinux 是 Permissive, 被拒的读只记日志, 不拦. 所以应用照样读出了值:  
  Home 页 "供应商安全补丁等级" 显示 `我的: 2018-12-05` (**已验证**, 读了界面上的文字).
- 手机上没有 root, 应用读属性走的就是应用身份.

## 结论

1. **已验证** (两台设备的策略文本): [03 篇](03-模拟器现状.md) 里那四条属性和 `/proc/version` 的拒绝,  
   不是 Android 18 Beta 1 新带来的. Android 14 的策略文本里同样没有给应用身份放行, `getenforce` 读的那个文件也一样.
1. **假设**: 这台手机要是切到 Enforcing, 应用也会同样被拒, HOME-05 厂商那一行也会显示 `**NOT FILLED**`.  
   依据是上面的策略文本; 没有在 Enforcing 模式下实跑.
1. **不确定**: 这几条是从哪个 Android 版本开始不放行的. 能看的只有 Android 14 和 Android 18 Beta 1 两台,  
   中间的版本没看; 手机跑的是 LineageOS, 不是 Google 原厂镜像.
## 追记 (2026-12-12 下午)

报告交出以后又做了两件事, 结果记在这里; 上面的正文没有改.

**在手机上切到 Enforcing 实跑, 没做成.**

- 做法: 用 `adb shell setenforce 1` 把手机临时切到 Enforcing, 跑完再切回去.
- 结果 (**已验证**): 命令回 `setenforce: Couldn't set enforcing status to '1': Permission denied`, 之后 `getenforce` 仍是 `Permissive`.  
  这台手机没有 root, `adb shell` 是普通的 shell 身份, 改不了强制模式. 模拟器上同一条命令也是 `Permission denied` (**已验证**).
- 手机上什么都没改. 切换之前在 Permissive 下又读了一遍界面 (**已验证**): "供应商安全补丁等级" 那一行是 `我的: 2018-12-05`.
- 所以上面结论 2 仍然是 **假设**. 要把它变成实测, 这台手机得先有 root.

**另查到一个公开方法, 但在模拟器上它读不出厂商安全补丁级别.**

- Android 15 (API level 35) 起, 公开 SDK 里有 `android.os.SecurityStateManager`. 它的 `getGlobalSecurityState()` 返回一个 `Bundle`,  
  里面有一项 `vendor_spl` (**已验证**: 平台包 `platforms/android-38.0-beta1` 里的 `android.jar` 和 `api-versions.xml`; 官方参考页的英文版, 2026-12-12 读的).
- 调用端和服务端都不查权限 (**已验证**: 用 `dexdump` 反汇编模拟器上的 `framework.jar` 和 `services.jar`).  
  策略文本里应用身份能找到这个服务 (**已验证**, `service_manager` 类的 `find`); 但没有用应用身份实调, 调不调得通是 **假设**.
- `vendor_spl` 是 system_server 自己去读 `ro.vendor.build.security_patch` 这条属性 (**已验证**, 反汇编 `SecurityStateManagerService.getGlobalSecurityStateInternal()`).
- 在模拟器上调这个方法 (**已验证**, 以 shell 身份调): `system_spl` 是 `2026-11-05`, `vendor_spl` 是空的.  
  同一时刻 logcat 里多了一条拒绝记录, 被读的是 `vendor_security_patch_level_prop`, 调用方是 `scontext=u:r:system_server:s0`.  
  也就是 system_server 自己也被拒了; 策略文本算下来一致 (**已验证**).
- 手机的策略文本里 system_server 也读不到这个类型 (**已验证**). 手机是 API level 34, 那一级的公开 SDK 里还没有这个方法 (**已验证**, 平台包的 `api-versions.xml`).
- 别的设备上 `vendor_spl` 有没有值, **不确定**: 手上只有这两台设备.
