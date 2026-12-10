# 07 对 Home 版本显示的适用性

> **状态**: **frozen**. 记下 2026-12-10 查明这次调查结论能怎么用在 Home 的 Android 版本行上.  
> 本次只做调查, 没有改动任何代码.

## 用途

这次调查的目的是给 Home 的 Android 版本行提供判据: 当前系统是不是预览版, 对应哪个版本号, 是第几个 Beta.

## 现在这条链怎么算的

`AndroidVersionDataSource.deriveAndroidInfo` 拿 `SDK_INT`, `SDK_INT_FULL`, `CODENAME`, `RELEASE` 四个值,  
再加反射读到的最高版本常量, 推出 `AndroidInfo`.

`HomeRepository.detectAndroid` 再用 `apiFull` 去 lld 表里配对:

```kotlin
val known = lldAndroid?.known?.find { it.apiFull == androidInfo.apiFull }
```

配上了显示 lld 表里的 `version` 和 `dessert`, 配不上就退回 `androidInfo.version`.

## 推演出的一个问题

设设备跑 Android 18 Beta 1. 这个包的实测属性是 `release=17`, `sdk_full=37.2`, `preview_sdk=3801`.

沿 `deriveAndroidInfo` 走:

1. `CODENAME` 是 `DEV`, 不是 `REL`, 进预览分支
2. `SDK_INT` 是 37, 大于等于 35, 走 `lastVersionCode` 那一支
3. 反射到最高的版本常量是 37.2, 于是 `apiFull` 算成 `"37.2"`

再拿 `"37.2"` 去配对, 38.0 Beta 1 那条的 `apiFull` 是 `"38.0"`, 配不上.  
这一行最后会显示 `release`, 也就是 `17`.

设备在跑 Android 18, Home 显示 17.

核实程度: 假设. 依据是代码路径与包内属性的推演, 没有真机或模拟器实测.

## PREVIEW_SDK_INT 的编码, 这次有实证

9 个包的 `build.prop` 实测值:

| `preview_sdk` | 版本 | Beta |
|---|---|---|
| 3711 | 37.1 | 1 |
| 3712 | 37.1 | 2 |
| 3713 | 37.1 | 3 |
| 3714 | 37.1 | 4 |
| 3715 | 37.1 | 5 |
| 3721 | 37.2 | 1 |
| 3722 | 37.2 | 2 |
| 3723 | 37.2 | 3 |
| 3801 | 38.0 | 1 |

编码是 `主版本 * 100 + 次版本 * 10 + Beta 序号`.  
四位数字拆成三段, 前两位是主版本, 第三位是次版本, 末位是 Beta 序号.

核实程度: 已验证. 9 个值都来自包内 `ro.build.version.preview_sdk`, 与 `source.properties` 里的 `AndroidVersion.PreviewSdkInt` 一致.

## 对上一次调查的补充

2026-12-08 那份调查把 3801 标成"假设", 并且写"QPR Beta 很可能无法用 `PREVIEW_SDK_INT` 判断, 不确定".

这次拿到 37.1 与 37.2 的 QPR Beta 实测值, 都带 `preview_sdk`.

- 3801 的解读可以升为已验证, 依据是 9 个样本的编码一致
- QPR Beta 能判断, 那条"不确定"可以撤掉

核实程度: 已验证. 证据是上表 9 行.

## 建议的判定顺序

```text
CODENAME == "REL"      -> 正式版, version 用 RELEASE, apiFull 用 sdk 加 minor
PREVIEW_SDK_INT == 0   -> 同上, 生产构建恒为 0
PREVIEW_SDK_INT >= 20000000 -> Canary, 值就是日期
PREVIEW_SDK_INT 四位   -> 预览版, 拆主版本, 次版本, Beta 序号
PREVIEW_SDK_INT == 1   -> Android 13 及以前的预览
```

`PREVIEW_SDK_INT` 挂在 `Build.VERSION` 上, 不用反射, 也不受编译 SDK 版本影响.  
项目里现在只有 `RomDataSource.getPreviewSdkInt()` 在检测条目里用了它, 版本推导这条链没用.

## 本次范围

只做调查, 没改 `AndroidVersionExt`, `AndroidVersionDataSource` 或 `HomeRepository`.  
要落到代码上, 需要另起一次改动, 并且先核 lld 表里 38.0 Beta 1 那条的 `apiFull` 与新算法的口径是否一致.
