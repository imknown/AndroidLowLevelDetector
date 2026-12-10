# Android 5 到 Android 18 Preview: Platform 与 x86_64 Google APIs 镜像对照

生成于 2026-12-10. 共 96 个 Platform 包, 119 个 x86_64 Google APIs 系统镜像, 先按 Android 版本顺序, 同代内从 Preview 到稳定版.

数据来源: dl.google.com 当前清单 `repository2-3.xml` 与 `sys-img/google_apis/sys-img2-3.xml`, 叠加 GitHub 仓库 eagletmt/android-repository-history 的历史快照 (2023-09 起), 再加按命名规律探测出的早期预览包. 阶段标注已对过官方发布记录与 BetaWiki 的 build 表.

文件名相对仓库根 `https://dl.google.com/android/repository/`; 系统镜像再加前缀 `sys-img/google_apis/`.

## 读表须知

- 排序先按 Android 版本号, 同代里按 Preview 1, 2, 3, Beta 1, 2, 3, 稳定版, QPR, Ext, Canary 的次序.
- 表里 `build.id` 到 `tags` 是 build.prop 的原值, `ApiLevel` 到 `BaseSdk` 是 source.properties 的原值, `-` 表示该包里没这个键.
- 稳定版的阶段省略不写, `Android 7.0` 就是正式版. 带 Preview, Beta, QPR, Ext, Canary 的才写全.
- 阶段按包内 `ro.build.id` 判定, 不看 r 编号. 同一个 r 编号在 platform 和镜像里可能是两个阶段, `platform-R_r03` 是 DP3, `x86_64-R_r03` 却是 `RSR1` 预发布.
- 各世代 build 前缀含义不一致. Android 9, 11, 12, 13 的 `XPPn` 是 Developer Preview n, Android 10 的 `QPPn` 直接是 Beta n, 那一代没有 DP.
- Ext 是 SDK Extension 级别. Android 9 之前没有这个概念, 标 `-`.
- Android 5 和 6 的预览走独立的 Android L / M Preview SDK, 没进过这套仓库, 这两代只有稳定版.
- SHA-1 只在 CSV 里, 且仅对清单收录的条目有效, 探测出来的早期包标 `-`.

## 字段可得性

对全部 193 个包解包统计, 下面这些字段的覆盖率是实测值. 表里的 `build.id` 到 `tags` 列取自 build.prop, `ApiLevel` 到 `BaseSdk` 列取自 source.properties.

### build.prop

| 字段 | 覆盖率 | 用途 | 备注 |
|---|---|---|---|
| `ro.build.id` | 193/193 | 唯一识别构建 | 拿去对官方 release notes 最准 |
| `ro.build.version.sdk` | 193/193 | API 级别 | 整数,预览包标上一代 |
| `ro.build.version.sdk_full` | 78/193 | 带小数的 API | 只有 Android 16 及以后才有 |
| `ro.build.version.codename` | 193/193 | 代码名 | REL 是正式版,DEV 是未定名,CANARY 是 Canary 渠道 |
| `ro.build.version.preview_sdk` | 188/193 | 预览标记 | 0 正式版,四位数字是 beta 编号,八位日期是 Canary |
| `ro.build.version.security_patch` | 188/193 | 安全补丁 | Android 5 那批没有 |
| `ro.build.version.incremental` | 193/193 | 内部版本号 | 没有 ro.build.incremental 这个键 |
| `ro.build.version.release` | 193/193 | 版本号 | 如 17 |
| `ro.build.version.release_or_codename` | 156/193 | 版本或代号 | Android 9 以后才有 |
| `ro.build.date` | 193/193 | 构建时间 |  |
| `ro.build.type` | 193/193 | 构建类型 | user,userdebug |
| `ro.build.tags` | 193/193 | 签名标记 | release-keys,test-keys,dev-keys |

### source.properties

| 字段 | 覆盖率 | 用途 | 备注 |
|---|---|---|---|
| `AndroidVersion.ApiLevel` | 193/193 | API 级别 | 预览包同样标上一代 |
| `AndroidVersion.CodeName` | 106/193 | 代号 | 很多包是空值 |
| `AndroidVersion.ExtensionLevel` | 123/193 | SDK Extension | Android 9 之前没有 |
| `AndroidVersion.PreviewSdkInt` | 29/193 | 预览号 | 只有 Android 17 及以后有,正式版写 0 |
| `AndroidVersion.BetaVersion` | 10/193 | Beta 序号 | 28 个包有这个键,只有 10 个填了值,其余是空字符串 |
| `AndroidVersion.IsBaseSdk` | 123/193 | 是否基础 SDK |  |

### 判断版本该看哪个

| 想判断的事 | 看这个 | 判定方式 |
|---|---|---|
| 正式版 | `preview_sdk` + `codename` | 前者为 0 且后者为 `REL` |
| 第几个 Beta | `AndroidVersion.BetaVersion` | 值非空,1,2,3 这种 |
| 早期预览(Android 13 及以前) | `preview_sdk` + `codename` | 前者为 1,后者是代号 |
| Canary | `codename` | 值为 `CANARY`,且 `preview_sdk` 是八位日期形如 `20260909` |
| 带小数的 API | `sdk_full` | 如 37.1,`sdk` 只给整数 37 |
| 具体是哪一版 | `build.id` | 对官方发布记录的 build 号 |

### 三个坑

1. `AndroidVersion.BetaVersion` 不是有键就是 beta. `platform-37.0_r01` 有这个键, 值是空的, 它其实是正式版. 必须判值.
2. `ro.build.version.preview_sdk` 的值有四种形态: `0` 正式版, `3711` 这种 beta 编号, `20260909` 这种 Canary 日期, `3801` 这种下一代预览号. 只看非零会误判成 beta.
3. `ro.build.version.sdk` 永远给整数, Android 16 之后的小版本(36.1,37.1,37.2)只能从 `sdk_full` 看.

## SDK Platform

| 版本与阶段 | 文件名 | 大小 | Rev | 状态 | build.id | sdk | sdk_full | codename | preview_sdk | security_patch | incremental | type | tags | ApiLevel | CodeName | Ext | PrevInt | Beta | BaseSdk |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Android 4.4W / L Preview | android-20_r02.zip | 63,567,784 | 02 | 可下 | OPENMASTER | 20 | - | REL | - | - | 1537038 | eng | test-keys | 20 | - | - | - | - | - |
| Android 5.0 | android-21_r02.zip | 65,897,960 | 02 | 可下 | LMP | 21 | - | REL | - | - | 1624448 | eng | test-keys | 21 | - | - | - | - | - |
| Android 5.1 | android-22_r02.zip | 66,852,371 | 02 | 可下 | LKY89 | 22 | - | REL | - | - | 1819727 | eng | test-keys | 22 | - | - | - | - | - |
| Android 6.0 | platform-23_r03.zip | 70,433,421 | 03 | 可下 | MSA44P | 23 | - | REL | 0 | - | 2704002 | eng | test-keys | 23 | - | - | - | - | - |
| Android 7.0 Preview 1 | platform-N_r01.zip | 80,768,366 | 01 | 可下 | NPC56R | 23 | - | N | 1 | 2016-03-01 | 2665432 | userdebug | test-keys | 23 | N | - | - | - | - |
| Android 7.0 Preview 2 | platform-N_r02.zip | 82,181,995 | 02 | 可下 | NPC91M | 23 | - | N | 2 | 2016-04-02 | 2760107 | userdebug | test-keys | 23 | N | - | - | - | - |
| Android 7.0 Preview 3 | platform-N_r03.zip | 82,253,144 | 03 | 可下 | NPD35L | 23 | - | N | 3 | 2016-05-01 | 2872024 | userdebug | test-keys | 23 | N | - | - | - | - |
| Android 7.0 | platform-24_r02.zip | 82,648,154 | 02 | 可下 | NYC | 24 | - | REL | 0 | 2016-10-05 | 3209611 | userdebug | test-keys | 24 | - | - | - | - | - |
| Android 7.1 | platform-25_r03.zip | 85,424,763 | 03 | 可下 | NYC | 25 | - | REL | 0 | 2017-01-05 | 3544217 | userdebug | test-keys | 25 | - | - | - | - | - |
| Android 8.0 Preview 1 | platform-O_r01.zip | 60,358,508 | 01 | 可下 | OPP1.170223.016 | 25 | - | O | 1 | 2017-03-05 | 3821160 | userdebug | test-keys | 25 | O | - | - | - | - |
| Android 8.0 Preview 2 | platform-O_r02.zip | 63,413,488 | 02 | 可下 | OPP2.170420.012 | 25 | - | O | 2 | 2017-05-05 | 3995442 | userdebug | test-keys | 25 | O | - | - | - | - |
| Android 8.0 | platform-26_r02.zip | 63,623,734 | 02 | 可下 | OPR1.170623.015 | 26 | - | REL | 0 | 2017-08-05 | 4187382 | userdebug | test-keys | 26 | - | - | - | - | - |
| Android 8.1 | platform-27_r03.zip | 65,635,348 | 03 | 可下 | OSM2.180429.003 | 27 | - | REL | 0 | 2018-05-05 | 4774931 | userdebug | test-keys | 27 | - | - | - | - | - |
| Android 9 Preview (pre-DP1) | platform-P_r01.zip | 67,130,599 | 01 | 可下 | PPR1.180221.002 | 27 | - | P | 1 | 2018-04-05 | 4614665 | userdebug | test-keys | 27 | P | - | - | - | - |
| Android 9 Preview 1 | platform-P_r02.zip | 67,072,037 | 02 | 可下 | PPP1.180208.015 | 27 | - | P | 1 | 2018-03-05 | 4651975 | userdebug | test-keys | 27 | P | - | - | - | - |
| Android 9 Preview 2 | platform-P_r03.zip | 67,452,310 | 03 | 可下 | PPP2.180412.012 | 27 | - | P | 2 | 2018-05-05 | 4758566 | userdebug | test-keys | 27 | P | - | - | - | - |
| Android 9 | platform-28_r06.zip | 75,565,084 | 06 | 可下 | PKR1.180725.002 | 28 | - | REL | 0 | 2018-09-05 | 4913185 | userdebug | test-keys | 28 | - | - | - | - | - |
| Android 10 Beta 1 | platform-Q_r01.zip | 78,552,721 | 01 | 可下 | QPP1.190205.018.B3 | 28 | - | Q | 1 | 2019-03-05 | 5345599 | userdebug | test-keys | 28 | Q | - | - | - | - |
| Android 10 Beta 2 | platform-Q_r02.zip | 78,865,506 | 02 | 可下 | QPP2.190228.021.A1 | 28 | - | Q | 1 | 2019-04-05 | 5415296 | userdebug | test-keys | 28 | Q | - | - | - | - |
| Android 10 Beta 3 | platform-Q_r03.zip | 77,940,380 | 03 | 可下 | QPP3.190404.015.A1 | 28 | - | Q | 1 | 2019-05-05 | 5506116 | userdebug | test-keys | 28 | Q | - | - | - | - |
| Android 10 | platform-29_r05.zip | 78,293,913 | 05 | 可下 | QPP6.190730.008 | 29 | - | REL | 0 | 2019-08-01 | 6717639 | userdebug | test-keys | 29 | - | - | - | - | - |
| Android 11 Preview 1 | platform-R_r01.zip | 56,808,612 | 01 | 可下 | RPP1.200123.016 | 29 | - | R | 1 | 2020-03-05 | 6203814 | userdebug | test-keys | 29 | R | - | - | - | - |
| Android 11 Preview 2 | platform-R_r02.zip | 57,078,507 | 02 | 可下 | RPP2.200227.006 | 29 | - | R | 1 | 2020-03-05 | 6272899 | userdebug | test-keys | 29 | R | - | - | - | - |
| Android 11 Preview 3 | platform-R_r03.zip | 56,985,898 | 03 | 可下 | RPP3.200320.011 | 29 | - | R | 1 | 2020-05-05 | 6372829 | userdebug | test-keys | 29 | R | - | - | - | - |
| Android 11 Preview 4 | platform-R_r04.zip | 51,135,059 | 04 | 可下 | RPP4.200409.011 | 29 | - | R | 1 | 2020-05-05 | 6439823 | userdebug | test-keys | 29 | R | - | - | - | - |
| Android 11 | platform-30_r03.zip | 52,328,361 | 03 | 可下 | RPB2.200611.009.A3 | 30 | - | REL | 0 | 2020-07-05 | 6739378 | userdebug | test-keys | 30 | - | - | - | - | - |
| Android 12 Preview 1 | platform-S_r01.zip | 55,633,731 | 01 | 可下 | SPP1.210122.020.A3 | 30 | - | S | 1 | 2021-02-05 | 7145137 | userdebug | test-keys | 30 | S | - | - | - | - |
| Android 12 Preview 2 | platform-S_r02.zip | 55,862,132 | 02 | 可下 | SPP2.210219.009 | 30 | - | S | 1 | 2021-03-05 | 7198443 | userdebug | test-keys | 30 | S | - | - | - | - |
| Android 12 Preview 3 | platform-S_r03.zip | 56,206,479 | 03 | 可下 | SPP3.210325.010 | 30 | - | S | 1 | 2021-04-05 | 7282474 | userdebug | test-keys | 30 | S | - | - | - | - |
| Android 12 Beta 1 | platform-S_r04.zip | 56,258,008 | 04 | 可下 | SPB1.210331.013 | 30 | - | S | 1 | 2021-05-05 | 7333779 | userdebug | test-keys | 30 | S | - | - | - | - |
| Android 12 Beta 2 | platform-S_r05.zip | 56,426,478 | 05 | 可下 | SPB2.210513.008 | 30 | - | S | 1 | 2021-06-05 | 7402661 | userdebug | test-keys | 30 | S | - | - | - | - |
| Android 12 | platform-31_r01.zip | 56,475,526 | 01 | 可下 | SPB3.210618.010 | 31 | - | REL | 0 | 2021-07-05 | 7519599 | userdebug | test-keys | 31 | - | - | - | - | - |
| Android 12L | platform-32_r01.zip | 66,108,299 | 01 | 可下 | S2B1.211112.005 | 32 | - | REL | 0 | 2021-12-05 | 7929954 | userdebug | test-keys | 32 | - | - | - | - | - |
| Android 13 Preview 1 | platform-Tiramisu_r01.zip | 66,827,176 | 01 | 可下 | TPP1.220114.015 | 32 | - | Tiramisu | 1 | 2022-02-05 | 8154282 | userdebug | test-keys | 32 | Tiramisu | 1 | - | - | true |
| Android 13 Preview 2 | platform-Tiramisu_r02.zip | 67,290,653 | 02 | 可下 | TPP2.220218.008 | 32 | - | Tiramisu | 1 | 2022-03-05 | 8250781 | userdebug | test-keys | 32 | Tiramisu | 1 | - | - | true |
| Android 13 Beta 1 | platform-Tiramisu_r03.zip | 67,380,454 | 03 | 可下 | TPB1.220310.028 | 32 | - | Tiramisu | 1 | 2022-04-05 | 8441002 | userdebug | test-keys | 32 | Tiramisu | 1 | - | - | true |
| Android 13 Beta 2 | platform-Tiramisu_r04.zip | 67,442,718 | 04 | 可下 | TPBB.220414.012 | 32 | - | Tiramisu | 1 | 2022-05-05 | 8522353 | userdebug | test-keys | 32 | Tiramisu | 2 | - | - | true |
| Android 13 | platform-33-ext3_r03.zip | 67,334,237 | 03 | 可下 | TPB4.220624.008.C1 | 33 | - | REL | 0 | 2022-07-05 | 10595410 | userdebug | test-keys | 33 | - | 3 | - | - | true |
| Android 13 Ext | platform-33-ext4_r01.zip | 67,564,453 | 01 | 可下 | TSE4.230104.001 | 33 | - | REL | 0 | 2022-07-05 | 9453911 | userdebug | test-keys | 33 | - | 4 | - | - | false |
| Android 13 Ext | platform-33-ext5_r01.zip | 67,581,187 | 01 | 可下 | TSE5.230214.001 | 33 | - | REL | 0 | 2022-07-05 | 9604814 | userdebug | test-keys | 33 | - | 5 | - | - | false |
| Android 13 Privacy Sandbox | platform-TiramisuPrivacySandbox_r09.zip | 67,663,071 | 09 | 可下 | TRA7.230112.001.C4 | 33 | - | TiramisuPrivacySandbox | 1 | 2022-11-05 | 9509214 | userdebug | test-keys | 33 | TiramisuPrivacySandbox | 3 | - | - | true |
| Android 14 | platform-34-ext7_r02.zip | 63,180,079 | 02 | 可下 | UPB3.230519.008.B1 | 34 | - | REL | 0 | 2023-05-05 | 10591329 | userdebug | test-keys | 34 | - | 7 | - | - | true |
| Android 14 | platform-34-ext7_r03.zip | 63,180,081 | 03 | 可下 | UPB3.230519.008.C2 | 34 | - | REL | 0 | 2023-05-05 | 11431615 | userdebug | test-keys | 34 | - | 7 | - | - | true |
| Android 14 Ext | platform-34-ext10_r01.zip | 63,393,972 | 01 | 可下 | USE0.231127.001 | 34 | - | REL | 0 | 2023-05-05 | 11143913 | userdebug | test-keys | 34 | - | 10 | - | - | false |
| Android 14 Ext | platform-34-ext11_r01.zip | 63,446,827 | 01 | 可下 | USE1.240227.001 | 34 | - | REL | 0 | 2023-05-05 | 11502186 | userdebug | test-keys | 34 | - | 11 | - | - | false |
| Android 14 Ext | platform-34-ext12_r01.zip | 63,559,957 | 01 | 可下 | USE2.240516.002 | 34 | - | REL | 0 | 2023-05-05 | 11865026 | userdebug | test-keys | 34 | - | 12 | - | - | false |
| Android 14 Ext | platform-34-ext8_r01.zip | 63,201,407 | 01 | 可下 | USE8.230925.002 | 34 | - | REL | 0 | 2023-05-05 | 10864030 | userdebug | test-keys | 34 | - | 8 | - | - | true |
| Android 14 Privacy Sandbox | platform-UpsideDownCakePrivacySandbox_r02.zip | 63,995,218 | 02 | 可下 | URD9.230712.002.A1 | 34 | - | UpsideDownCakePrivacySandbox | 1 | 2023-07-05 | 10628788 | userdebug | test-keys | 34 | UpsideDownCakePrivacySandbox | 7 | - | - | true |
| Android 14 Privacy Sandbox | platform-UpsideDownCakePrivacySandbox_r03.zip | 64,049,813 | 03 | 可下 | URD9.231106.004.A2 | 34 | - | UpsideDownCakePrivacySandbox | 1 | 2023-11-01 | 11164158 | userdebug | test-keys | 34 | UpsideDownCakePrivacySandbox | 7 | - | - | true |
| Android 15 Preview | platform-VanillaIceCream_r02.zip | 64,097,940 | 02 | 可下 | AP31.240223.016 | 34 | - | VanillaIceCream | 1 | 2024-03-05 | 11566045 | userdebug | test-keys | 34 | VanillaIceCream | 11 | - | - | true |
| Android 15 Preview | platform-VanillaIceCream_r04.zip | 64,462,100 | 04 | 可下 | AP31.240426.022 | 34 | - | VanillaIceCream | 1 | 2024-05-05 | 11822335 | userdebug | test-keys | 34 | VanillaIceCream | 12 | - | - | true |
| Android 15 | platform-35_r01.zip | 64,281,654 | 01 | 可下 | AP31.240517.022 | 35 | - | REL | 0 | 2024-06-05 | 11948202 | userdebug | test-keys | 35 | - | 13 | - | - | true |
| Android 15 | platform-35_r02.zip | 64,273,788 | 02 | 可下 | AP31.240517.022.B1 | 35 | - | REL | 0 | 2024-06-05 | 12933136 | userdebug | test-keys | 35 | - | 13 | - | - | true |
| Android 15 Ext | platform-35-ext14_r01.zip | 64,330,898 | 01 | 可下 | ASE4.241002.001.A1 | 35 | - | REL | 0 | 2024-08-05 | 12578270 | userdebug | test-keys | 35 | - | 14 | - | - | false |
| Android 15 Ext | platform-35-ext15_r01.zip | 64,492,044 | 01 | 可下 | ASE5.250228.001 | 35 | - | REL | 0 | 2024-08-05 | 13139239 | userdebug | dev-keys | 35 | - | 15 | - | - | false |
| Android 16 Preview | platform-36.0-Baklava-ext19_r01.zip | 66,332,697 | 01 | 可下 | BP41.250725.007 | 36 | 36.0 | Baklava | 1 | 2025-08-05 | 13949004 | userdebug | test-keys | 36.0 | Baklava | 19 | - | - | false |
| Android 16 Preview | platform-Baklava_r03.zip | 65,112,008 | 03 | 可下 | BP21.241121.010 | 35 | - | Baklava | 1 | 2024-12-05 | 12807210 | userdebug | test-keys | 35 | Baklava | 15 | - | - | true |
| Android 16 Preview | platform-Baklava_r05.zip | 65,604,289 | 05 | 可下 | BP22.250124.008 | 35 | 35.0 | Baklava | 1 | 2025-02-05 | 13028340 | userdebug | test-keys | 35 | Baklava | 16 | - | - | true |
| Android 16 | platform-36_r01.zip | 65,749,783 | 01 | 可下 | BP22.250221.010 | 36 | 36.0 | REL | 0 | 2025-03-05 | 13193326 | userdebug | test-keys | 36 | - | 17 | - | - | true |
| Android 16 | platform-36_r02.zip | 65,878,410 | 02 | 可下 | BP22.250325.007 | 36 | 36.0 | REL | 0 | 2025-04-05 | 13352765 | userdebug | test-keys | 36 | - | 17 | - | - | true |
| Android 16 Ext | platform-36-ext18_r01.zip | 66,044,874 | 01 | 可下 | ASE7.250626.001 | 36 | 36.0 | REL | 0 | 2025-05-05 | 13700317 | userdebug | dev-keys | 36 | - | 18 | - | - | false |
| Android 16 Ext | platform-36-ext19_r01.zip | 66,057,671 | 01 | 可下 | ASE8.250718.001 | 36 | 36.0 | REL | 0 | 2025-05-05 | 13801961 | userdebug | dev-keys | 36 | - | 19 | - | - | false |
| Android 16 Canary | platform-36.0-CANARY_r01.zip | 66,163,630 | 01 | 可下 | ZP11.250606.010 | 36 | 36.0 | CANARY | 1 | 2025-06-05 | 13709672 | userdebug | test-keys | 36.0 | CANARY | 18 | - | - | true |
| Android 16 Canary | platform-36.0-CANARY_r02.zip | 66,239,501 | 02 | 可下 | ZP11.250627.009 | 36 | 36.0 | CANARY | 1 | 2025-07-05 | 13818224 | userdebug | test-keys | 36.0 | CANARY | 19 | - | - | true |
| Android 16 Canary | platform-36.0-CANARY_r03.zip | 66,275,299 | 03 | 可下 | ZP11.250728.010 | 36 | 36.0 | CANARY | 1 | 2025-08-05 | 13949035 | userdebug | test-keys | 36.0 | CANARY | 19 | - | - | true |
| Android 16 QPR1 | platform-36.1_r01.zip | 66,270,841 | 01 | 可下 | BP41.250822.007 | 36 | 36.1 | REL | 0 | 2025-09-05 | 14042983 | userdebug | test-keys | 36.1 | - | 20 | - | - | true |
| Android 16 QPR1 Canary | platform-CANARY_r04.zip | 66,388,262 | 04 | 可下 | ZP11.250829.007 | 36 | 36.1 | CANARY | 1 | 2025-09-05 | 14104575 | userdebug | test-keys | 36.1 | CANARY | 20 | - | - | true |
| Android 16 QPR1 Canary | platform-CANARY_r05.zip | 66,523,114 | 05 | 可下 | ZP11.250926.009 | 36 | 36.1 | CANARY | 1 | 2025-10-05 | 14248377 | userdebug | test-keys | 36.1 | CANARY | 20 | - | - | true |
| Android 16 QPR1 Canary | platform-CANARY_r06.zip | 66,604,759 | 06 | 可下 | ZP11.251031.010 | 36 | 36.1 | CANARY | 20251027 | 2025-11-05 | 14413173 | userdebug | test-keys | 36.1 | CANARY | 20 | 20251027 |  | true |
| Android 16 QPR1 Canary | platform-CANARY_r07.zip | 66,550,615 | 07 | 可下 | ZP11.251121.011 | 36 | 36.1 | CANARY | 20251117 | 2025-12-05 | 14525967 | userdebug | test-keys | 36.1 | CANARY | 20 | 20251117 | - | true |
| Android 16 QPR1 Canary | platform-CANARY_r08.zip | 66,646,409 | 08 | 可下 | ZP11.251212.009 | 36 | 36.1 | CANARY | 20251208 | 2026-01-05 | 14664623 | userdebug | test-keys | 36.1 | CANARY | 21 | 20251208 |  | true |
| Android 16 QPR1 Canary | platform-CANARY_r09.zip | 66,842,057 | 09 | 可下 | ZP11.260123.012 | 36 | 36.1 | CANARY | 20260119 | 2026-02-05 | 14848136 | userdebug | test-keys | 36.1 | CANARY | 21 | 20260119 | - | true |
| Android 16 QPR1 Canary | platform-CANARY_r10.zip | 67,144,025 | 10 | 可下 | ZP11.260220.007 | 36 | 36.1 | CANARY | 20260216 | 2026-03-05 | 14993212 | userdebug | test-keys | 36.1 | CANARY | 21 | 20260216 |  | true |
| Android 17 Beta 3 | platform-CinnamonBun-ext23_r03.zip | 67,431,801 | 03 | 可下 | CP31.260508.005 | 37 | 37.0 | CinnamonBun | 3713 | 2026-05-05 | 15421345 | userdebug | test-keys | 37.0 | CinnamonBun | 23 | 3713 | 3 | false |
| Android 17 | platform-37.0_r01.zip | 67,204,348 | 01 | 可下 | CP21.260306.017.A1 | 37 | 37.0 | REL | 0 | 2026-03-05 | 15087165 | userdebug | test-keys | 37.0 | - | 22 | 0 | - | true |
| Android 17 | platform-37.0_r02.zip | 67,281,901 | 02 | 可下 | CP21.260330.011 | 37 | 37.0 | REL | 0 | 2026-05-05 | 15499021 | userdebug | test-keys | 37.0 | - | 22 | 0 | - | true |
| Android 17 Canary | platform-CANARY_r11.zip | 57,118,318 | 11 | 可下 | ZP11.260320.007 | 37 | 37.0 | CANARY | 20260316 | 2026-04-05 | 15154667 | userdebug | test-keys | 37.0 | CANARY | 22 | 20260316 |  | true |
| Android 17 Canary | platform-CANARY_r12.zip | 67,539,465 | 12 | 可下 | ZP11.260417.009 | 37 | 37.0 | CANARY | 20260413 | 2026-05-05 | 15372612 | userdebug | test-keys | 37.0 | CANARY | 22 | 20260413 | - | true |
| Android 17 QPR1 Beta 1 | platform-CinnamonBun_r01.zip | 66,723,294 | 01 | 可下 | CP31.260403.005.A1 | 37 | 37.0 | CinnamonBun | 3711 | 2026-04-05 | 15246833 | userdebug | test-keys | 37.0 | CinnamonBun | 22 | 3711 | 1 | true |
| Android 17 QPR1 Beta 2 | platform-CinnamonBun_r02.zip | 67,396,651 | 02 | 可下 | CP31.260423.012.A1 | 37 | 37.0 | CinnamonBun | 3712 | 2026-04-05 | 15327290 | userdebug | test-keys | 37.0 | CinnamonBun | 22 | 3712 | 2 | true |
| Android 17 QPR1 Beta 4 | platform-CinnamonBun_r04.zip | 67,477,798 | 04 | 可下 | CP31.260522.004 | 37 | 37.0 | CinnamonBun | 3714 | 2026-05-05 | 15524195 | userdebug | test-keys | 37.0 | CinnamonBun | 22 | 3714 | 4 | true |
| Android 17 QPR1 Beta 5 | platform-CinnamonBun_r05.zip | 67,558,105 | 05 | 可下 | CP31.260608.007 | 37 | 37.0 | CinnamonBun | 3715 | 2026-06-05 | 15653239 | userdebug | test-keys | 37.0 | CinnamonBun | 22 | 3715 | 5 | true |
| Android 17 QPR1 | platform-37.1_r01.zip | 67,500,655 | 01 | 可下 | CP31.260618.005 | 37 | 37.1 | REL | 0 | 2026-06-05 | 15731206 | userdebug | test-keys | 37.1 | - | 23 | 0 | - | true |
| Android 17 QPR1 Canary | platform-CANARY_r13.zip | 67,599,805 | 13 | 可下 | ZP11.260515.011 | 37 | 37.1 | CANARY | 20260511 | 2026-05-05 | 15566559 | userdebug | test-keys | 37.1 | CANARY | 23 | 20260511 |  | true |
| Android 17 QPR1 Canary | platform-CANARY_r14.zip | 67,761,167 | 14 | 可下 | ZP11.260618.006 | 37 | 37.1 | CANARY | 20260708 | 2026-07-05 | 15793979 | userdebug | test-keys | 37.1 | CANARY | 23 | 20260708 | - | true |
| Android 17 QPR1 Canary | platform-CANARY_r15.zip | 67,921,587 | 15 | 可下 | ZP11.260717.005 | 37 | 37.1 | CANARY | 20260805 | 2026-08-05 | 15938131 | userdebug | test-keys | 37.1 | CANARY | 23 | 20260805 | - | true |
| Android 17 QPR2 Beta 1 | platform-37.2-beta1_r01.zip | 67,734,125 | 01 | 可下 | CP41.260701.006 | 37 | 37.1 | CinnamonBun | 3721 | 2026-07-05 | 15857623 | userdebug | test-keys | 37.1 | CinnamonBun | 23 | 3721 | 1 | true |
| Android 17 QPR2 Beta 2 | platform-37.2-beta2_r02.zip | 67,757,684 | 02 | 可下 | CP41.260717.006.A1 | 37 | 37.1 | DEV | 3722 | 2026-07-05 | 15955850 | userdebug | test-keys | 37.1 | DEV | 23 | 3722 | 2 | true |
| Android 17 QPR2 Beta 3 | platform-37.2-beta3_r03.zip | 68,038,752 | 03 | 可下 | CP41.260731.005.B1 | 37 | 37.1 | DEV | 3723 | 2026-08-05 | 16056512 | userdebug | test-keys | 37.1 | DEV | 23 | 3723 | 3 | true |
| Android 17 QPR2 | platform-37.2_r01.zip | 68,056,472 | 01 | 可下 | CP41.260814.003.B1 | 37 | 37.2 | REL | 0 | 2026-08-05 | 16166531 | userdebug | test-keys | 37.2 | - | 24 | 0 | - | true |
| Android 17 QPR2 | platform-37.2_r02.zip | 68,094,624 | 02 | 可下 | CP41.260831.015 | 37 | 37.2 | REL | 0 | 2026-10-05 | 16516427 | userdebug | test-keys | 37.2 | - | 24 | 0 | - | true |
| Android 17 QPR2 Ext | platform-37.2-ext25_r01.zip | 68,341,428 | 01 | 可下 | CSE1.261105.001 | 37 | 37.2 | REL | 0 | 2026-11-05 | 16844135 | userdebug | dev-keys | 37.2 | - | 25 | 0 | - | false |
| Android 17 QPR2 Canary | platform-canary-20260909_r16.zip | 68,344,992 | 16 | 可下 | ZP11.260821.004 | 37 | 37.2 | CANARY | 20260909 | 2026-09-05 | 16187080 | userdebug | test-keys | 37.2 | CANARY | 24 | 20260909 | - | true |
| Android 17 QPR2 Canary | platform-canary-20261007_r17.zip | 68,483,627 | 17 | 可下 | ZP11.260918.008 | 37 | 37.2 | CANARY | 20261007 | 2026-10-05 | 16518831 | userdebug | test-keys | 37.2 | CANARY | 24 | 20261007 | - | true |
| Android 17 QPR2 Canary | platform-canary-20261104_r18.zip | 69,985,126 | 18 | 可下 | ZP11.261016.008 | 37 | 37.2 | CANARY | 20261104 | 2026-11-05 | 16754936 | userdebug | test-keys | 37.2 | CANARY | 24 | 20261104 | - | true |
| Android 18 Beta 1 | platform-38.0-beta1_r01.zip | 70,498,338 | 01 | 可下 | DP21.261120.006 | 37 | 37.2 | DEV | 3801 | 2026-11-05 | 17058340 | userdebug | test-keys | 37.2 | DEV | 25 | 3801 | 1 | true |

## x86_64 Google APIs 系统镜像

| 版本与阶段 | 文件名 | 大小 | Rev | 状态 | build.id | sdk | sdk_full | codename | preview_sdk | security_patch | incremental | type | tags | ApiLevel | CodeName | Ext | PrevInt | Beta | BaseSdk |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Android 5.0 | x86_64-21_r32.zip | 415,495,987 | 32 | 可下 | LSY66K | 21 | - | REL | - | - | 6695550 | eng | test-keys | 21 | - | - | - | - | - |
| Android 5.1 | x86_64-22_r26.zip | 579,197,399 | 26 | 可下 | LMY48X | 22 | - | REL | - | 2015-11-01 | 6695563 | userdebug | test-keys | 22 | - | - | - | - | - |
| Android 6.0 | x86_64-23_r33.zip | 667,471,680 | 33 | 可下 | MASTER | 23 | - | REL | 0 | 2016-09-06 | 6695544 | userdebug | test-keys | 23 | - | - | - | - | - |
| Android 7.0 | x86_64-24_r27.zip | 1,119,800,108 | 27 | 可下 | NYC | 24 | - | REL | 0 | 2017-10-05 | 6696031 | userdebug | dev-keys | 24 | - | - | - | - | - |
| Android 7.1 | x86_64-25_r18.zip | 1,298,264,628 | 18 | 可下 | NYC | 25 | - | REL | 0 | 2018-01-01 | 6695155 | userdebug | test-keys | 25 | - | - | - | - | - |
| Android 8.0 | x86_64-26_r16.zip | 980,740,438 | 16 | 可下 | OSR1.180418.026 | 26 | - | REL | 0 | 2018-04-05 | 6741039 | userdebug | dev-keys | 26 | - | - | - | - | - |
| Android 9 Preview 2 | x86_64-P_r02.zip | 979,302,172 | 02 | 可下 | PPP2.180412.012 | 27 | - | P | 2 | 2018-05-05 | 4758566 | userdebug | dev-keys | 27 | P | - | - | - | - |
| Android 9 | x86_64-28_r11.zip | 1,102,721,597 | 11 | 可下 | PSR1.180720.122 | 28 | - | REL | 0 | 2019-08-05 | 6736742 | userdebug | dev-keys | 28 | - | - | - | - | - |
| Android 10 Beta 1 | x86_64-Q_r01.zip | 1,224,182,193 | 01 | 可下 | QPP1.190205.018.B3 | 28 | - | Q | 1 | 2019-03-05 | 5345599 | userdebug | dev-keys | 28 | Q | - | - | - | - |
| Android 10 Beta 2 | x86_64-Q_r02.zip | 1,186,769,391 | 02 | 可下 | QPP2.190228.021.A1 | 28 | - | Q | 1 | 2019-04-05 | 5415296 | userdebug | dev-keys | 28 | Q | - | - | - | - |
| Android 10 Beta 2 | x86_64-Q_r03.zip | 1,188,914,666 | 03 | 可下 | QPP2.190228.023.A1 | 28 | - | Q | 1 | 2019-04-05 | 5437700 | userdebug | dev-keys | 28 | Q | - | - | - | - |
| Android 10 Beta 3 | x86_64-Q_r04.zip | 1,324,478,672 | 04 | 可下 | QPP3.190404.015.A1 | 28 | - | Q | 1 | 2019-05-05 | 5506116 | userdebug | dev-keys | 28 | Q | - | - | - | - |
| Android 10 | x86_64-29_r12.zip | 1,313,280,930 | 12 | 可下 | QSR1.210802.001 | 29 | - | REL | 0 | 2019-09-05 | 7603624 | userdebug | dev-keys | 29 | - | - | - | - | - |
| Android 10 | x86_64-29_r13.zip | 1,314,706,136 | 13 | 可下 | QSR1.211112.011 | 29 | - | REL | 0 | 2019-09-05 | 13135432 | userdebug | dev-keys | 29 | - | - | - | - | - |
| Android 11 Preview (预发布) | x86_64-R_r03.zip | 1,390,784,803 | 03 | 可下 | RSR1.200417.003 | 29 | - | R | 1 | 2020-04-05 | 6415074 | userdebug | dev-keys | 29 | R | - | - | - | - |
| Android 11 Preview 1 | x86_64-R_r01.zip | 1,358,122,936 | 01 | 可下 | RPP1.200123.019 | 29 | - | R | 1 | 2020-03-05 | 6239754 | userdebug | dev-keys | 29 | R | - | - | - | - |
| Android 11 Preview 2 | x86_64-R_r02.zip | 1,368,215,293 | 02 | 可下 | RPP2.200227.014.A1 | 29 | - | R | 1 | 2020-04-05 | 6348097 | userdebug | dev-keys | 29 | R | - | - | - | - |
| Android 11 Preview 4 | x86_64-R_r04.zip | 1,401,236,997 | 04 | 可下 | RPP4.200409.015 | 29 | - | R | 1 | 2020-05-05 | 6455311 | userdebug | dev-keys | 29 | R | - | - | - | - |
| Android 11 | x86_64-30_r12.zip | 1,438,275,289 | 12 | 可下 | RSR1.210722.013.A2 | 30 | - | REL | 0 | 2021-08-05 | 10067904 | userdebug | dev-keys | 30 | - | - | - | - | - |
| Android 11 | x86_64-30_r16.zip | 1,438,186,618 | 16 | 可下 | RSR1.240422.006 | 30 | - | REL | 0 | 2021-08-05 | 12134477 | userdebug | dev-keys | 30 | - | - | - | - | - |
| Android 12 Preview 1 | x86_64-S_r01.zip | 1,370,741,220 | 01 | 可下 | SPP1.210122.020.A3 | 30 | - | S | 1 | 2021-02-05 | 7145137 | userdebug | dev-keys | 30 | S | - | - | - | - |
| Android 12 Preview 2 | x86_64-S_r02.zip | 1,397,680,692 | 02 | 可下 | SPP2.210219.009 | 30 | - | S | 1 | 2021-03-05 | 7198443 | userdebug | dev-keys | 30 | S | - | - | - | - |
| Android 12 Preview 3 | x86_64-S_r03.zip | 1,394,984,518 | 03 | 可下 | SPP3.210325.010 | 30 | - | S | 1 | 2021-04-05 | 7282474 | userdebug | dev-keys | 30 | S | - | - | - | - |
| Android 12 Beta 1 | x86_64-S_r04.zip | 1,389,309,281 | 04 | 可下 | SPB1.210331.013.A1 | 30 | - | S | 1 | 2021-05-05 | 7355218 | userdebug | dev-keys | 30 | S | - | - | - | - |
| Android 12 Beta 2 | x86_64-S_r05.zip | 1,430,219,167 | 05 | 可下 | SPB2.210513.011 | 30 | - | S | 1 | 2021-06-05 | 7465093 | userdebug | dev-keys | 30 | S | - | - | - | - |
| Android 12 | x86_64-31_r14.zip | 1,470,822,277 | 14 | 可下 | SE1A.220826.008 | 31 | - | REL | 0 | 2022-10-01 | 10564458 | userdebug | dev-keys | 31 | - | - | - | - | - |
| Android 12L | x86_64-32_r07.zip | 1,511,072,885 | 07 | 可下 | SE1B.220616.007 | 32 | - | REL | 0 | 2022-07-05 | 10056955 | userdebug | dev-keys | 32 | - | - | - | - | - |
| Android 12L | x86_64-32_r08.zip | 1,538,792,859 | 08 | 可下 | SE1B.240122.005 | 32 | - | REL | 0 | 2024-01-01 | 11418786 | userdebug | dev-keys | 32 | - | - | - | - | - |
| Android 13 Preview 1 | x86_64-Tiramisu_r01.zip | 1,470,096,532 | 01 | 可下 | TPP1.220114.015 | 32 | - | Tiramisu | 1 | 2022-02-05 | 8154282 | userdebug | dev-keys | 32 | Tiramisu | - | - | - | - |
| Android 13 Preview 2 | x86_64-Tiramisu_r02.zip | 1,468,598,450 | 02 | 可下 | TPP2.220218.008 | 32 | - | Tiramisu | 1 | 2022-03-05 | 8250781 | userdebug | dev-keys | 32 | Tiramisu | - | - | - | - |
| Android 13 Beta 1 | x86_64-Tiramisu_r03.zip | 1,495,111,459 | 03 | 可下 | TPB1.220310.028 | 32 | - | Tiramisu | 1 | 2022-04-05 | 8441002 | userdebug | dev-keys | 32 | Tiramisu | - | - | - | - |
| Android 13 Beta 2 | x86_64-Tiramisu_r04.zip | 1,498,258,096 | 04 | 可下 | TPBB.220414.012 | 32 | - | Tiramisu | 1 | 2022-05-05 | 8522353 | userdebug | dev-keys | 32 | Tiramisu | - | - | - | - |
| Android 13 | x86_64-33_r13.zip | 1,545,119,665 | 13 | 可下 | TE1A.220922.033 | 33 | - | REL | 0 | 2022-11-05 | 10836537 | userdebug | dev-keys | 33 | - | - | - | - | - |
| Android 13 | x86_64-33_r15.zip | 1,545,118,291 | 15 | 可下 | TE1A.220922.034 | 33 | - | REL | 0 | 2022-11-05 | 10940250 | userdebug | dev-keys | 33 | - | - | - | - | - |
| Android 13 | x86_64-33_r16.zip | 1,697,603,005 | 16 | 可下 | TE1A.240213.005 | 33 | - | REL | 0 | 2024-03-01 | 11932262 | userdebug | dev-keys | 33 | - | - | - | - | - |
| Android 13 | x86_64-33_r17.zip | 1,707,857,511 | 17 | 可下 | TE1A.240213.009 | 33 | - | REL | 0 | 2024-03-01 | 12342917 | userdebug | dev-keys | 33 | - | - | - | - | - |
| Android 13 Privacy Sandbox | x86_64-TiramisuPrivacySandbox_r01.zip | 1,521,841,948 | 01 | 可下 | TRA7.230112.001.C6 | 33 | - | TiramisuPrivacySandbox | 1 | 2022-11-05 | 10836528 | userdebug | dev-keys | 33 | TiramisuPrivacySandbox | - | - | - | - |
| Android 14 Preview 1 | x86_64-UpsideDownCake_r01.zip | 1,455,750,548 | 01 | 可下 | UPP1.230113.010 | 33 | - | UpsideDownCake | 1 | 2023-02-05 | 9548348 | userdebug | dev-keys | 33 | UpsideDownCake | 5 | - | - | true |
| Android 14 Preview 2 | x86_64-UpsideDownCake_r02.zip | 1,478,371,877 | 02 | 可下 | UPP2.230217.004 | 33 | - | UpsideDownCake | 1 | 2023-03-05 | 9663077 | userdebug | dev-keys | 33 | UpsideDownCake | 5 | - | - | true |
| Android 14 Beta 1 | x86_64-UpsideDownCake_r03.zip | 1,504,588,176 | 03 | 可下 | UPB1.230309.013 | 33 | - | UpsideDownCake | 1 | 2023-04-05 | 9834182 | userdebug | dev-keys | 33 | UpsideDownCake | 6 | - | - | true |
| Android 14 Beta 2 | x86_64-UpsideDownCake_r04.zip | 1,491,492,723 | 04 | 可下 | UPB2.230407.013 | 33 | - | UpsideDownCake | 1 | 2023-05-05 | 10043902 | userdebug | dev-keys | 33 | UpsideDownCake | 6 | - | - | true |
| Android 14 Beta 2 | x86_64-UpsideDownCake_r05.zip | 1,491,516,672 | 05 | 可下 | UPB2.230407.019 | 33 | - | UpsideDownCake | 1 | 2023-05-05 | 10170211 | userdebug | dev-keys | 33 | UpsideDownCake | 6 | - | - | true |
| Android 14 | x86_64-34_r06.zip | 1,539,946,318 | 06 | 可下 | UPB5.230623.003 | 34 | - | REL | 0 | 2023-08-05 | 10615560 | userdebug | dev-keys | 34 | - | 7 | - | - | true |
| Android 14 | x86_64-34_r12.zip | 1,541,568,922 | 12 | 可下 | UE1A.230829.036.A1 | 34 | - | REL | 0 | 2023-09-05 | 11228894 | userdebug | dev-keys | 34 | - | 7 | - | - | true |
| Android 14 | x86_64-34_r13.zip | 1,541,568,622 | 13 | 可下 | UE1A.230829.036.A2 | 34 | - | REL | 0 | 2023-09-05 | 11596452 | userdebug | dev-keys | 34 | - | 7 | - | - | true |
| Android 14 | x86_64-34_r14.zip | 1,563,721,130 | 14 | 可下 | UE1A.230829.050 | 34 | - | REL | 0 | 2023-09-05 | 12077443 | userdebug | dev-keys | 34 | - | 7 | - | - | true |
| Android 15 Preview | x86_64-VanillaIceCream_r01.zip | 1,614,679,640 | 01 | 可下 | AP31.240119.018 | 34 | - | VanillaIceCream | 1 | 2024-02-05 | 11431403 | userdebug | dev-keys | 34 | VanillaIceCream | 11 | - | - | true |
| Android 15 Preview | x86_64-VanillaIceCream_r03.zip | 1,648,708,425 | 03 | 可下 | AP31.240223.016 | 34 | - | VanillaIceCream | 1 | 2024-03-05 | 11566045 | userdebug | dev-keys | 34 | VanillaIceCream | 11 | - | - | true |
| Android 15 Preview | x86_64-VanillaIceCream_r05.zip | 1,682,110,854 | 05 | 可下 | AP31.240426.022.B1 | 34 | - | VanillaIceCream | 1 | 2024-05-05 | 11834390 | userdebug | dev-keys | 34 | VanillaIceCream | 12 | - | - | true |
| Android 15 Preview | x86_64-ps16k-VanillaIceCream_r01.zip | 1,332,306,731 | 01 | 可下 | AP31.240426.022.B1 | 34 | - | VanillaIceCream | 1 | 2024-05-05 | 11834390 | userdebug | dev-keys | 34 | VanillaIceCream | 12 | - | - | true |
| Android 15 | x86_64-35_r06.zip | 1,686,074,956 | 06 | 可下 | AP31.240517.022 | 35 | - | REL | 0 | 2024-06-05 | 11948202 | userdebug | dev-keys | 35 | - | 13 | - | - | true |
| Android 15 | x86_64-35_r08.zip | 1,736,662,833 | 08 | 可下 | AE3A.240806.005 | 35 | - | REL | 0 | 2024-09-05 | 12228598 | userdebug | dev-keys | 35 | - | 13 | - | - | true |
| Android 15 | x86_64-35_r09.zip | 1,738,815,903 | 09 | 可下 | AE3A.240806.043 | 35 | - | REL | 0 | 2024-09-05 | 12960925 | userdebug | dev-keys | 35 | - | 13 | - | - | true |
| Android 15 | x86_64-ps16k-35_r03.zip | 1,444,723,260 | 03 | 可下 | AP31.240617.003 | 35 | - | REL | 0 | 2024-07-05 | 12088229 | userdebug | dev-keys | 35 | - | 13 | - | - | true |
| Android 15 | x86_64-ps16k-35_r04.zip | 1,447,463,840 | 04 | 可下 | AE3A.240806.019 | 35 | - | REL | 0 | 2024-09-05 | 12368160 | userdebug | dev-keys | 35 | - | 13 | - | - | true |
| Android 15 | x86_64-ps16k-35_r05.zip | 1,696,342,085 | 05 | 可下 | AE3A.240806.043 | 35 | - | REL | 0 | 2024-09-05 | 12960925 | userdebug | dev-keys | 35 | - | 13 | - | - | true |
| Android 15 Ext | x86_64-35-ext15_r01.zip | 1,742,908,646 | 01 | 可下 | AE3A.240806.046.B2 | 35 | - | REL | 0 | 2024-09-05 | 13139635 | userdebug | dev-keys | 35 | - | 15 | - | - | false |
| Android 16 Preview | x86_64-36.0-Baklava_r01.zip | 1,948,776,235 | 01 | 可下 | BP41.250725.007 | 36 | 36.0 | Baklava | 1 | 2025-08-05 | 13949004 | userdebug | dev-keys | 36.0 | Baklava | 19 | - | - | true |
| Android 16 Preview | x86_64-Baklava_r02.zip | 1,805,192,778 | 02 | 可下 | BP21.241121.010 | 35 | - | Baklava | 1 | 2024-12-05 | 12807210 | userdebug | dev-keys | 35 | Baklava | 15 | - | - | true |
| Android 16 Preview | x86_64-Baklava_r04.zip | 1,822,731,345 | 04 | 可下 | BP22.250124.008 | 35 | 35.0 | Baklava | 1 | 2025-02-05 | 13028340 | userdebug | dev-keys | 35 | Baklava | 16 | - | - | true |
| Android 16 Preview | x86_64-ps16k-36.0-Baklava_r01.zip | 1,903,620,266 | 01 | 可下 | BP41.250725.007 | 36 | 36.0 | Baklava | 1 | 2025-08-05 | 13949004 | userdebug | dev-keys | 36.0 | Baklava | 19 | - | - | true |
| Android 16 Preview | x86_64-ps16k-Baklava_r02.zip | 1,515,558,256 | 02 | 已删 | BP21.241121.010 | 35 | - | Baklava | 1 | 2024-12-05 | 12807210 | userdebug | dev-keys | 35 | Baklava | 15 | - | - | true |
| Android 16 Preview | x86_64-ps16k-Baklava_r04.zip | 1,781,146,930 | 04 | 可下 | BP22.250124.008 | 35 | 35.0 | Baklava | 1 | 2025-02-05 | 13028340 | userdebug | dev-keys | 35 | Baklava | 16 | - | - | true |
| Android 16 | x86_64-36_r05.zip | 1,706,610,245 | 05 | 可下 | BP22.250221.010 | 36 | 36.0 | REL | 0 | 2025-03-05 | 13193326 | userdebug | dev-keys | 36 | - | 17 | - | - | true |
| Android 16 | x86_64-36_r06.zip | 1,875,550,742 | 06 | 可下 | BP22.250325.006 | 36 | 36.0 | REL | 0 | 2025-04-05 | 13344233 | userdebug | dev-keys | 36 | - | 17 | - | - | true |
| Android 16 | x86_64-36_r07.zip | 1,895,447,397 | 07 | 可下 | BE2A.250530.026.F3 | 36 | 36.0 | REL | 0 | 2025-07-05 | 13894323 | userdebug | dev-keys | 36 | - | 17 | - | - | true |
| Android 16 | x86_64-ps16k-36_r05.zip | 1,661,887,646 | 05 | 可下 | BP22.250221.010 | 36 | 36.0 | REL | 0 | 2025-03-05 | 13193326 | userdebug | dev-keys | 36 | - | 17 | - | - | true |
| Android 16 | x86_64-ps16k-36_r06.zip | 1,829,496,136 | 06 | 可下 | BP22.250325.006 | 36 | 36.0 | REL | 0 | 2025-04-05 | 13344233 | userdebug | dev-keys | 36 | - | 17 | - | - | true |
| Android 16 | x86_64-ps16k-36_r07.zip | 1,849,428,145 | 07 | 可下 | BE2A.250530.026.F3 | 36 | 36.0 | REL | 0 | 2025-07-05 | 13894323 | userdebug | dev-keys | 36 | - | 17 | - | - | true |
| Android 16 Ext | x86_64-36-ext18_r01.zip | 1,888,216,599 | 01 | 可下 | BE2A.250530.021.A1 | 36 | 36.0 | REL | 0 | 2025-07-05 | 13700083 | userdebug | dev-keys | 36 | - | 18 | - | - | false |
| Android 16 Ext | x86_64-36-ext19_r01.zip | 1,891,037,723 | 01 | 可下 | BE2A.250530.026.E1 | 36 | 36.0 | REL | 0 | 2025-07-05 | 13823249 | userdebug | dev-keys | 36 | - | 19 | - | - | false |
| Android 16 Canary | x86_64-36.0-CANARY_r01.zip | 1,941,388,560 | 01 | 可下 | ZP11.250606.010 | 36 | 36.0 | CANARY | 1 | 2025-06-05 | 13709672 | userdebug | dev-keys | 36.0 | CANARY | 18 | - | - | true |
| Android 16 Canary | x86_64-36.0-CANARY_r02.zip | 1,942,528,271 | 02 | 可下 | ZP11.250627.009 | 36 | 36.0 | CANARY | 1 | 2025-07-05 | 13818224 | userdebug | dev-keys | 36.0 | CANARY | 19 | - | - | true |
| Android 16 Canary | x86_64-36.0-CANARY_r03.zip | 1,962,644,486 | 03 | 可下 | ZP11.250728.010 | 36 | 36.0 | CANARY | 1 | 2025-08-05 | 13949035 | userdebug | dev-keys | 36.0 | CANARY | 19 | - | - | true |
| Android 16 Canary | x86_64-ps16k-36.0-CANARY_r01.zip | 1,892,841,506 | 01 | 可下 | ZP11.250606.007 | 36 | 36.0 | CANARY | 1 | 2025-06-05 | 13697739 | userdebug | dev-keys | 36.0 | CANARY | 18 | - | - | true |
| Android 16 Canary | x86_64-ps16k-36.0-CANARY_r02.zip | 1,893,341,970 | 02 | 可下 | ZP11.250627.009 | 36 | 36.0 | CANARY | 1 | 2025-07-05 | 13818224 | userdebug | dev-keys | 36.0 | CANARY | 19 | - | - | true |
| Android 16 Canary | x86_64-ps16k-36.0-CANARY_r03.zip | 1,914,094,228 | 03 | 可下 | ZP11.250728.010 | 36 | 36.0 | CANARY | 1 | 2025-08-05 | 13949035 | userdebug | dev-keys | 36.0 | CANARY | 19 | - | - | true |
| Android 16 QPR1 | x86_64-36.1_r02.zip | 1,965,091,162 | 02 | 可下 | BP41.250822.007 | 36 | 36.1 | REL | 0 | 2025-09-05 | 14042983 | userdebug | dev-keys | 36.1 | - | 20 | - | - | true |
| Android 16 QPR1 | x86_64-36.1_r04.zip | 1,960,532,087 | 04 | 可下 | BE4B.251210.005 | 36 | 36.1 | REL | 0 | 2026-01-05 | 14574095 | userdebug | dev-keys | 36.1 | - | 20 | - | - | true |
| Android 16 QPR1 | x86_64-ps16k-36.1_r02.zip | 1,919,131,806 | 02 | 可下 | BP41.250822.007 | 36 | 36.1 | REL | 0 | 2025-09-05 | 14042983 | userdebug | dev-keys | 36.1 | - | 20 | - | - | true |
| Android 16 QPR1 | x86_64-ps16k-36.1_r04.zip | 1,913,923,004 | 04 | 可下 | BE4B.251210.005 | 36 | 36.1 | REL | 0 | 2026-01-05 | 14574095 | userdebug | dev-keys | 36.1 | - | 20 | - | - | true |
| Android 16 QPR1 Canary | x86_64-CANARY_r04.zip | 1,968,148,072 | 04 | 可下 | ZP11.250829.007 | 36 | 36.1 | CANARY | 1 | 2025-09-05 | 14104575 | userdebug | dev-keys | 36.1 | CANARY | 20 | - | - | true |
| Android 16 QPR1 Canary | x86_64-CANARY_r05.zip | 1,975,670,694 | 05 | 可下 | ZP11.250926.009 | 36 | 36.1 | CANARY | 1 | 2025-10-05 | 14248377 | userdebug | dev-keys | 36.1 | CANARY | 20 | - | - | true |
| Android 16 QPR1 Canary | x86_64-CANARY_r06.zip | 1,987,326,410 | 06 | 可下 | ZP11.251031.010 | 36 | 36.1 | CANARY | 20251027 | 2025-11-05 | 14413173 | userdebug | dev-keys | 36.1 | CANARY | 20 | - | - | true |
| Android 16 QPR1 Canary | x86_64-CANARY_r07.zip | 2,149,999,386 | 07 | 可下 | ZP11.251121.011 | 36 | 36.1 | CANARY | 20251117 | 2025-12-05 | 14525967 | userdebug | dev-keys | 36.1 | CANARY | 20 | - | - | true |
| Android 16 QPR1 Canary | x86_64-CANARY_r08.zip | 2,195,379,201 | 08 | 可下 | ZP11.251212.008 | 36 | 36.1 | CANARY | 20251208 | 2026-01-05 | 14662724 | userdebug | dev-keys | 36.1 | CANARY | 21 | - | - | false |
| Android 16 QPR1 Canary | x86_64-CANARY_r09.zip | 2,153,477,672 | 09 | 可下 | ZP11.260123.012 | 36 | 36.1 | CANARY | 20260119 | 2026-02-05 | 14848136 | userdebug | dev-keys | 36.1 | CANARY | 21 | - | - | false |
| Android 16 QPR1 Canary | x86_64-ps16k-CANARY_r04.zip | 1,918,472,969 | 04 | 可下 | ZP11.250829.007 | 36 | 36.1 | CANARY | 1 | 2025-09-05 | 14104575 | userdebug | dev-keys | 36.1 | CANARY | 20 | - | - | true |
| Android 16 QPR1 Canary | x86_64-ps16k-CANARY_r05.zip | 1,926,090,597 | 05 | 可下 | ZP11.250926.009 | 36 | 36.1 | CANARY | 1 | 2025-10-05 | 14248377 | userdebug | dev-keys | 36.1 | CANARY | 20 | - | - | true |
| Android 16 QPR1 Canary | x86_64-ps16k-CANARY_r06.zip | 1,937,836,219 | 06 | 可下 | ZP11.251031.010 | 36 | 36.1 | CANARY | 20251027 | 2025-11-05 | 14413173 | userdebug | dev-keys | 36.1 | CANARY | 20 | - | - | true |
| Android 16 QPR1 Canary | x86_64-ps16k-CANARY_r07.zip | 2,111,913,614 | 07 | 可下 | ZP11.251121.011 | 36 | 36.1 | CANARY | 20251117 | 2025-12-05 | 14525967 | userdebug | dev-keys | 36.1 | CANARY | 20 | - | - | true |
| Android 16 QPR1 Canary | x86_64-ps16k-CANARY_r08.zip | 2,140,349,287 | 08 | 可下 | ZP11.251212.008 | 36 | 36.1 | CANARY | 20251208 | 2026-01-05 | 14662724 | userdebug | dev-keys | 36.1 | CANARY | 21 | - | - | false |
| Android 16 QPR1 Canary | x86_64-ps16k-CANARY_r09.zip | 2,112,991,471 | 09 | 可下 | ZP11.260123.012 | 36 | 36.1 | CANARY | 20260119 | 2026-02-05 | 14848136 | userdebug | dev-keys | 36.1 | CANARY | 21 | - | - | false |
| Android 16 QPR1 Canary | x86_64-ps16k-CANARY_r10.zip | 2,115,703,150 | 10 | 可下 | ZP11.260220.007 | 36 | 36.1 | CANARY | 20260216 | 2026-03-05 | 14993212 | userdebug | dev-keys | 36.1 | CANARY | 21 | - | - | false |
| Android 17 | x86_64-37.0_r06.zip | 2,234,615,040 | 06 | 可下 | CE2A.260420.019 | 37 | 37.0 | REL | 0 | 2026-05-05 | 15611780 | userdebug | dev-keys | 37.0 | - | 22 | - | - | true |
| Android 17 | x86_64-37.0_r08.zip | 2,143,899,425 | 08 | 可下 | CE2A.260420.051.A3 | 37 | 37.0 | REL | 0 | 2026-08-05 | 16571990 | userdebug | dev-keys | 37.0 | - | 22 | - | - | true |
| Android 17 | x86_64-ps16k-37.0_r04.zip | 2,181,070,454 | 04 | 可下 | CP21.260330.005 | 37 | 37.0 | REL | 0 | 2026-04-05 | 15181570 | userdebug | dev-keys | 37.0 | - | 22 | - | - | true |
| Android 17 | x86_64-ps16k-37.0_r06.zip | 2,172,129,969 | 06 | 可下 | CE2A.260420.019 | 37 | 37.0 | REL | 0 | 2026-05-05 | 15611780 | userdebug | dev-keys | 37.0 | - | 22 | - | - | true |
| Android 17 | x86_64-ps16k-37.0_r08.zip | 2,081,411,720 | 08 | 可下 | CE2A.260420.051.A3 | 37 | 37.0 | REL | 0 | 2026-08-05 | 16571990 | userdebug | dev-keys | 37.0 | - | 22 | - | - | true |
| Android 17 Canary | x86_64-ps16k-CANARY_r11.zip | 2,156,984,105 | 11 | 可下 | ZP11.260320.007 | 37 | 37.0 | CANARY | 20260316 | 2026-04-05 | 15154667 | userdebug | dev-keys | 37.0 | CANARY | 22 | - | - | true |
| Android 17 Canary | x86_64-ps16k-CANARY_r12.zip | 2,181,053,100 | 12 | 可下 | ZP11.260417.009 | 37 | 37.0 | CANARY | 20260413 | 2026-05-05 | 15372612 | userdebug | dev-keys | 37.0 | CANARY | 22 | - | - | true |
| Android 17 QPR1 Beta 1 | x86_64-ps16k-CinnamonBun_r01.zip | 2,067,910,306 | 01 | 可下 | CP31.260403.005.A1 | 37 | 37.0 | CinnamonBun | 3711 | 2026-04-05 | 15246833 | userdebug | dev-keys | 37.0 | CinnamonBun | 22 | - | - | true |
| Android 17 QPR1 Beta 2 | x86_64-ps16k-CinnamonBun_r02.zip | 2,095,991,703 | 02 | 可下 | CP31.260423.012.A1 | 37 | 37.0 | CinnamonBun | 3712 | 2026-04-05 | 15327290 | userdebug | dev-keys | 37.0 | CinnamonBun | 22 | - | - | true |
| Android 17 QPR1 Beta 4 | x86_64-ps16k-CinnamonBun_r04.zip | 2,075,019,883 | 04 | 可下 | CP31.260522.004 | 37 | 37.0 | CinnamonBun | 3714 | 2026-05-05 | 15524195 | userdebug | dev-keys | 37.0 | CinnamonBun | 22 | - | - | true |
| Android 17 QPR1 Beta 5 | x86_64-ps16k-CinnamonBun_r05.zip | 2,169,610,681 | 05 | 可下 | CP31.260608.007 | 37 | 37.0 | CinnamonBun | 3715 | 2026-06-05 | 15653239 | userdebug | dev-keys | 37.0 | CinnamonBun | 22 | - | - | true |
| Android 17 QPR1 | x86_64-ps16k-37.1_r07.zip | 2,176,688,306 | 07 | 可下 | CP31.260623.005 | 37 | 37.1 | REL | 0 | 2026-07-05 | 15817740 | userdebug | dev-keys | 37.1 | - | 23 | - | - | true |
| Android 17 QPR1 | x86_64-ps16k-37.1_r09.zip | 2,178,012,675 | 09 | 可下 | CP31.260623.012 | 37 | 37.1 | REL | 0 | 2026-07-05 | 16064790 | userdebug | dev-keys | 37.1 | - | 23 | - | - | true |
| Android 17 QPR1 Canary | x86_64-ps16k-CANARY_r13.zip | 2,182,762,955 | 13 | 可下 | ZP11.260515.011 | 37 | 37.1 | CANARY | 20260511 | 2026-05-05 | 15566559 | userdebug | dev-keys | 37.1 | CANARY | 23 | - | - | true |
| Android 17 QPR1 Canary | x86_64-ps16k-CANARY_r14.zip | 2,267,928,836 | 14 | 可下 | ZP11.260618.004 | 37 | 37.1 | CANARY | 20260615 | 2026-07-05 | 15743032 | userdebug | dev-keys | 37.1 | CANARY | 23 | - | - | true |
| Android 17 QPR1 Canary | x86_64-ps16k-CANARY_r15.zip | 2,285,596,027 | 15 | 可下 | ZP11.260717.005 | 37 | 37.1 | CANARY | 20260805 | 2026-08-05 | 15938131 | userdebug | dev-keys | 37.1 | CANARY | 23 | - | - | true |
| Android 17 QPR2 Beta 1 | x86_64-ps16k-37.2-beta1_r01.zip | 2,404,586,110 | 01 | 可下 | CP41.260701.006 | 37 | 37.1 | CinnamonBun | 3721 | 2026-07-05 | 15857623 | userdebug | dev-keys | 37.1 | CinnamonBun | 23 | - | - | true |
| Android 17 QPR2 Beta 2 | x86_64-ps16k-37.2-beta2_r02.zip | 2,411,488,936 | 02 | 可下 | CP41.260717.006.A1 | 37 | 37.1 | DEV | 3722 | 2026-07-05 | 15955850 | userdebug | dev-keys | 37.1 | DEV | 23 | - | - | true |
| Android 17 QPR2 Beta 3 | x86_64-ps16k-37.2-beta3_r03.zip | 2,421,404,738 | 03 | 可下 | CP41.260731.005.B1 | 37 | 37.1 | DEV | 3723 | 2026-08-05 | 16056512 | userdebug | dev-keys | 37.1 | DEV | 23 | - | - | true |
| Android 17 QPR2 | x86_64-ps16k-37.2_r04.zip | 2,423,363,618 | 04 | 可下 | CP41.260814.003.B1 | 37 | 37.2 | REL | 0 | 2026-08-05 | 16166531 | userdebug | dev-keys | 37.2 | - | 24 | 0 | - | true |
| Android 17 QPR2 | x86_64-ps16k-37.2_r07.zip | 2,433,862,944 | 07 | 可下 | CP41.260831.015 | 37 | 37.2 | REL | 0 | 2026-10-05 | 16516427 | userdebug | dev-keys | 37.2 | - | 24 | 0 | - | true |
| Android 17 QPR2 Canary | x86_64-ps16k-canary-20260909_r16.zip | 2,312,531,033 | 16 | 可下 | ZP11.260821.004 | 37 | 37.2 | CANARY | 20260909 | 2026-09-05 | 16187080 | userdebug | dev-keys | 37.2 | CANARY | 24 | 20260909 | - | true |
| Android 17 QPR2 Canary | x86_64-ps16k-canary-20261007_r17.zip | 2,309,979,559 | 17 | 可下 | ZP11.260918.008 | 37 | 37.2 | CANARY | 20261007 | 2026-10-05 | 16518831 | userdebug | dev-keys | 37.2 | CANARY | 24 | 20261007 | - | true |
| Android 17 QPR2 Canary | x86_64-ps16k-canary-20261104_r18.zip | 2,403,542,166 | 18 | 可下 | ZP11.261016.008 | 37 | 37.2 | CANARY | 20261104 | 2026-11-05 | 16754936 | userdebug | dev-keys | 37.2 | CANARY | 24 | 20261104 | - | true |
| Android 18 Beta 1 | x86_64-ps16k-38.0-beta1_r01.zip | 2,576,387,826 | 01 | 可下 | DP21.261120.006 | 37 | 37.2 | DEV | 3801 | 2026-11-05 | 17058340 | userdebug | dev-keys | 37.2 | DEV | 25 | 3801 | 1 | true |
