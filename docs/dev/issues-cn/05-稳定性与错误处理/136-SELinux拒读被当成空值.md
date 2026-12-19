<a id="i136"></a>

# 136 SELinux 拒掉的读取被当成空值 (厂商安全补丁那一行涂红)

> 返回 [README 索引](../README.md) · [5 · 稳定性与错误处理](../README.md#5--稳定性与错误处理).

**严重程度: P1 | 修复难度: 中 | 状态: 待负责人定 (HOME-05 厂商那一行怎么处理)**  
**出处**: 2026-12-12 Android 18 Beta 1 SDK 适配验证. 证据在调查目录的 [03 篇](../../../survey/archived/2026-12-12-android-18-beta1-sdk-cn/zcode-glm-5.4-high/03-模拟器现状.md) 的 `应用身份读不到的属性` 一节,  
以及同一目录的 [05 篇](../../../survey/archived/2026-12-12-android-18-beta1-sdk-cn/zcode-glm-5.4-high/05-SELinux-拒绝记录的-Android-14-对照.md). 核实程度标在句尾.

## 问题核心代码

```kotlin
// base/.../property/impl/PropertyDefault.kt, PropertyDefault.getStringOrThrow()
systemPropertiesClass.getDeclaredMethod(
    "get", String::class.java, String::class.java
).invoke(null, key, default) as String
// app/.../ui/common/PropertyReader.kt, PropertyReader.getString()
val default = application.getString(R.string.build_not_filled)
property.getStringOrThrow(key, default)
// app/.../ui/home/repository/HomeRepository.kt, HomeRepository.detectSecurityPatches()
propertyReader.getString(AndroidDataSource.PROP_VENDOR_SECURITY_PATCH, Build.VERSION.SDK_INT >= Build.VERSION_CODES.P)
// app/.../ui/home/repository/LldComparisons.kt, securityPatchMatch()
!isPropertyValueNotEmpty(mySecurityPatch) -> SecurityPatchState.Match.None
// app/.../ui/home/mapper/HomeModelMapper.kt, toSecurityPatchModels()
SecurityPatchState.Match.Unknown, SecurityPatchState.Match.None -> StatusColor.CRITICAL
```

`HomeRepository.detectSecurityPatches()` 用应用自己的身份 `untrusted_app` 读 `ro.vendor.build.security_patch`.  
SELinux 的策略不给这个身份读这条属性 (**已验证**: Android 18 Beta 1 模拟器和一台 Android 14 手机, 两台的策略文本算出来一样).

读被拒的时候 `SystemProperties.get()` 不抛异常, 照常返回调用方传进去的默认值 (**已验证**: 模拟器上 HOME-05 (安全补丁, 两行) 厂商那一行  
显示的是默认值的占位文案 `**NOT FILLED**`; `PropertyReader.getString()` 进了 `catch` 才会返回的 `Not supported` 没有出现).  
所以应用分不出 "这条属性没有值" 和 "被策略拒了", 两样拿回来的都是占位文案.

下面这张图画 HOME-05 厂商那一行从读被拒到涂红的路径:

```mermaid
flowchart TD
    A["detectSecurityPatches() 以 untrusted_app 身份读属性"] --> B["SELinux 拒绝读取, 不抛异常"]
    B --> C["SystemProperties.get 返回默认值的占位文案 NOT FILLED"]
    C --> D["securityPatchMatch 认出占位文案, 判成 Match.None"]
    D --> E["toSecurityPatchModels 给这一行涂红"]
```

## 影响面

应用读的东西里, 策略不给应用身份读的有下面这些. HOME 编号的定义在 [07-Home-条目定义-上](../../../requirements-cn/07-Home-条目定义-上.md)  
和 [08-Home-条目定义-下](../../../requirements-cn/08-Home-条目定义-下.md); OTH 编号是 Others 页的条目, 在 [04-检测条目目录](../../../requirements-cn/04-检测条目目录.md) 的 `Others (37 条)` 表里.

| 读什么 | 用在哪 | 标签 | 被拒后应用拿到 | 用户看到 |
|---|---|---|---|---|
| `ro.vendor.build.security_patch` | `HomeRepository.detectSecurityPatches()`, HOME-05 安全补丁的厂商那一行 | `vendor_security_patch_level_prop` | 占位文案 | 红色的 `**NOT FILLED**` (**已验证**, 模拟器实测) |
| `ro.virtual_ab.enabled` | `HomeRepository.detectAb()`, HOME-08 A/B 更新 | `virtual_ab_prop` | `false` | 详情里少了 `(Virtual)` 那一段; 另两个属性也都不表明 A/B 时整行红 (**假设**) |
| `persist.sys.fflag.override.settings_dynamic_system` | `HomeRepository.detectDsu()`, HOME-12 DSU | `dynamic_system_prop` | `false` | 另一条属性也不表明 DSU 时显示 `Unknown`, 红色 (**假设**) |
| `ro.odm.build.id` | `HomeRepository.detectBuildId()`, HOME-04 Build ID | `vendor_default_prop` | 占位文案 | `My ODM` 那一行是 `**NOT FILLED**`; 这一行的颜色不受影响 (**已验证**, 读代码) |
| `ro.bootimage.build.fingerprint` | `OthersRepository.getPartitionFingerprints()`, OTH-26 分区指纹 | `build_bootimage_prop` | 占位文案 | bootimage 那一行不出 (**假设**) |
| `/proc/version` | `KernelDataSource.getKernelVersion()`, OTH-35 内核版本 | `proc_version` | 命令失败 | 走 `uname -a` 的回退, 看不出影响 (**已验证**, 模拟器实测) |
| `getenforce` 读的 `enforce` 文件 | `HomeRepository.detectSELinux()`, HOME-20 SELinux | `selinuxfs` | 命令失败 | 绿色, `Enforcing mode`; 需求 HOME-20 定的就是这样 (**已验证**, 模拟器实测) |

- 标签和读得到读不到, 都是拿策略文本算的 (**已验证**). 手机上对过的是前五条属性的标签, 还有 `/proc/version` 和 `getenforce` 那两处;  
  应用读的全部 32 条属性的标签只在模拟器上读过.
- 标 **假设** 的三行: 模拟器镜像上这几条属性本来就没有值, 被拒不受拒都一样, 实测看不出; "用户看到" 那一栏是按代码推的.  
  拿回 `false` 也是推的: `SystemProperties.getBoolean()` 和 `get()` 走同一条路, 读不回来就返回传进去的默认值.
- HOME-08 和 HOME-12 在真机上会不会真的显示错, **不确定**: 手上没有开着 Virtual A/B 或者 DSU 的 Enforcing 设备.

## 直接原因

`PropertyDefault.getStringOrThrow()` 调的 `SystemProperties.get(key, default)` 被策略拒了以后照常返回 `default`.  
`securityPatchMatch()` 里的 `isPropertyValueNotEmpty()` 认出占位文案, 判成 `SecurityPatchState.Match.None`.  
需求 HOME-05 把 "值为空" 归在红档, `HomeModelMapper.toSecurityPatchModels()` 就把这一行涂红了.

## 根本原因

1. 应用只有应用身份, 没有 root 层. 这是归档的 [#58](../archived/10-权限与合规/58-无root层.md) 定下接受的做法.  
   平台策略不给应用身份读这几条属性, 换写法绕不开.
1. 需求 HOME-05 的手段写的是读这条属性, 默认了它读得到. 在没 root 的 Enforcing 设备上这个手段达不到目的.
1. "读不到" 和 "没有值" 没有分开表示, 跟 [#03](../01-架构与分层/03-无三态模型与注册表.md) 和 [#42](../08-反模式与卫生/42-字符串当哨兵值.md) 同根.  
   跟 [#63](63-失败折成结论.md) 是同一族, 机制不同: #63 第 1 类是读失败抛了异常再被折成 `false`; 这里压根不抛异常.

## 修复方案 (待负责人定)

两条查过的限制, 哪个候选都绕不开:

- 另一个来源不好找. 在平台包的 `android.jar` 里按关键字搜过, 跟安全补丁级别有关的公开成员只落在三个类里 (**已验证**, 按关键字搜, 没有逐个成员读):  
  `Build.VERSION` 的 `SECURITY_PATCH` 是系统那一级; `SystemUpdateInfo` 里跟它有关的只有 `getSecurityPatchState()`, 返回的是状态不是日期;  
  第三个是下面第二条说的 `SecurityStateManager`. 直接读 `build.prop` 文件也不行: 模拟器上 `/system/build.prop` 和 `/vendor/odm/etc/build.prop`  
  的权限是 `-rw-------`, 属主是 root (**已验证**).
- 公开 SDK 里有一个 `SecurityStateManager.getGlobalSecurityState()`, API level 35 起, 返回的 `Bundle` 里有一项 `vendor_spl`.  
  它的调用端和服务端都不查权限 (**已验证**, 反汇编模拟器上的 `framework.jar` 和 `services.jar`); 但 `vendor_spl` 是 system_server 自己去读同一条属性,  
  在模拟器上 system_server 也被拒了, 返回的是空值 (**已验证**). 别的设备上有没有值, **不确定**.  
  证据在调查目录 05 篇的 `追记 (2026-12-12 下午)` 一节.

候选:

- **候选 A · 维持现状, 记成有意接受**: 好处: 代码和需求都不动, 现有测试不受影响.  
  代价: 在没 root 的 Enforcing 设备上, HOME-05 厂商那一行只要有参考值就一直红, 用户看到的是一行红色告警,  
  而设备上这条属性其实有值 (模拟器上是 `2026-11-05`, **已验证**);  
  需求 HOME-05 的手段那句要补上这条限制; 本条归档.
- **候选 B · 读不回来时不按 "值为空" 涂红**: `SecurityPatchState.Match` 加一个 "读不到" 的取值, 厂商那一行拿回占位文案时走它,  
  文字换成不下结论的说法. 好处: 不再报这个不成立的红色告警.  
  代价: 动三个文件 (`SecurityPatchState.kt`, `LldComparisons.kt` 的 `securityPatchMatch()`, `HomeModelMapper.kt` 的 `toSecurityPatchModels()`);  
  用户看到的这一行文字和颜色都变; 颜色要负责人定 (琥珀色, 还是不带结论圆点), 两种都跟 "Unknown 渲染红色" 那条已接受的做法  
  ([#33](../archived/07-UI与无障碍/33-Unknown渲染红色.md)) 不一致, 等于改 #33 的口径; 需求 HOME-05 的三态语义和定档图要改;  
  `DetectSecurityPatchesTest` 里钉现状的用例 `an unread vendor property carries its placeholder raw and is none` 要改, 再补新用例;  
  应用仍然分不出 "没有值" 和 "被拒", 两样都会显示成 "读不到"; 回退是把这三个文件改回去.
- **候选 C · Android 15 及以上改读公开方法**: 好处: 不走反射.  
  代价: 模拟器上实测返回空值, 等于换了一条同样读不到的路, 动手前得先在真机上核它有没有值, 现在没有设备可核;  
  API 35 以下还得留着读属性的老路, 两套路径都要测; 回退是删掉新分支.
- **候选 D · 砍掉厂商那一行**: 好处: 不再有报错的一行.  
  代价: Permissive 设备和有 root 的设备上本来读得到的值也显示不了了;  
  需求 HOME-05, 检测条目目录, 相关的单测, 还有仪器测试 `ModelSnapshotTest` 写出的三页检测结果都要跟着改; 回退是把那一行加回来.
- **候选 E · 给有 root 的设备加 root 读取**: 好处: 有 root 的设备上这一行读到真值.  
  代价: 跟 [#58](../archived/10-权限与合规/58-无root层.md) 的接受结论相反, 等于立一个新功能; 用户要先给应用授权;  
  没 root 的用户还是老样子, 所以它得跟 A 到 D 里的一个并用; 授权, 失败路径, 测试都要从头做, 难度是 "难".

候选 B 的目标代码, 颜色那一行等负责人定了再改:

```kotlin
// app/.../ui/home/model/SecurityPatchState.kt
enum class Match { Unknown, Met, Lagging, None, Unreadable }
// app/.../ui/home/repository/LldComparisons.kt, securityPatchMatch()
!isPropertyValueNotEmpty(mySecurityPatch) -> SecurityPatchState.Match.Unreadable
// app/.../ui/home/mapper/HomeModelMapper.kt, toSecurityPatchModels()
SecurityPatchState.Match.Unreadable -> StatusColor.WARNING
```

影响面里 HOME-08, HOME-12 和 OTH-26 那三处是同一类问题, 表达上跟 #63 一起随 #03 的三态类型走.  
本条等负责人定的只有 HOME-05 厂商那一行.
