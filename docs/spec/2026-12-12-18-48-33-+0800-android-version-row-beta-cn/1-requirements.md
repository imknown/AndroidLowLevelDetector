# 需求: Home 版本行对预览版的判定

> 状态: **living**. 这份只写做什么和怎么算做完, 怎么实现留给 `2-design.md`.  
> spec 目录的规矩见 [13-工作流](../../agents-cn/13-工作流.md).

## 原始需求

> 以下三句是负责人 2026-12-12 手写的原文, 逐字保留, 不改动.

- 问题: 预览版 (DeveloperPreview/Beta/Canary) 判断 不准了
- 打算怎么做: 重构逻辑
- 最大风险: 没有官方文档, 都是根据根据现有设备 试出来 并反推 官方的原始逻辑 应该是什么, 不确定性 和 出错率 很高.
且 设备太多, 逐个用设备跑起来验证 不太现实 (可能得用 Test 代替).
甚至很多 预览版 SystemImage/SdkPlarform zip 已经无法获取了.
同时还不能把跟 正式版/稳定版 共用的逻辑改坏.
且 对于 未来的版本, 也得尽可能 正常判断出来:
Android 18 Beta 2
Android 18 Beta N (平台 API 稳定了)
Android 18
Android 18 QPR1 Beta 1
Android 18 Canary 2612
Android 19 Beta 1

## 现状 (证据)

Home 的 Android 版本行由 `AndroidVersionDataSource.deriveAndroidInfo` 推出 `AndroidInfo`,  
再由 `HomeRepository.detectAndroid` 拿 `apiFull` 去 lld 的 `known` 里配对, 最后由 `HomeModelMapper` 拼成一行.

现在这条链的主判据是反射 `Build.VERSION_CODES_FULL` 的最高常量. 预览包的属性按代不一样:

| 代 | 例子 | `preview_sdk` | `codename` | `sdk_full` |
|---|---|---|---|---|
| 16 系预览 | `platform-36.0-Baklava-ext19_r01` | `1` | `Baklava` | `36.0` |
| 17 QPR1 及以前 | `platform-CinnamonBun_r01` | `3711` | `CinnamonBun` | `37.0` |
| 17 QPR2 Beta 2 起 | `platform-37.2-beta2_r02` | `3722` | `DEV` | `37.1` |
| 18 Beta 1 | `platform-38.0-beta1_r01` | `3801` | `DEV` | `37.2` |

证据是 `docs/survey/2026-12-10-android-sdk-repo-history-cn/workbuddy-cn-deepseek-v4.1-flash-high/data/android-platform-image-timeline.csv` 的第 114, 181, 200, 215 行.  
同一个键在不同代含义不同:

- `preview_sdk` 在 16 系只是 `1`, 17 系起才是带 Beta 序号的四位数.
- `codename` 在 17 QPR1 及以前是甜品代号, 17 QPR2 Beta 2 起变成 `DEV`.
- `sdk_full` 在 Beta 期落后一代, 18 Beta 1 是 `37.2` 而不是 `38.0`.

于是现在有三种毛病:

1. **版本号取错**: Android 18 Beta 1 上反射最高常量是 `CINNAMON_BUN_2`, `apiFull` 算成 `37.2`, 整行显示成 `17 Preview, Cinnamon Bun 2`.
2. **甜品代号来源在换代**: `codename` 从 17 QPR2 Beta 2 起变成 `DEV`, 这一个来源失效了.
3. **Beta 序号没有来源**: 16 系的 `preview_sdk` 是 `1`, 只表明"是预览", 第几个 Beta 拿不到.

反射这条路在 16 与 17 上给出的数字与 `sdk_full` 相同, 没有额外信息; 在 18 Beta 1 上给的是上一代. 两个方向都没有保留的理由.

还有一处先前没核清, 现在有解释: 数据表把第 169 行那个包标成 `Android 17 Beta 3`,  
但它的 `build.id` 是 `CP31.260508.005`, 而 17 本体的 Beta 3 是 `CP21.260306.017.A1` (官方版本说明页).  
`CP21` 与 `CP31` 分属两段, 所以那一行是 QPR1 的 Beta, 数据表的阶段标注有误.

## 官方 build 表

官方的版本说明页按阶段列出 build 号, 2026-12-12 读到的样子:

| 版本 | 阶段 | build |
|---|---|---|
| Android 16 | Beta 1 | `BP22.250103.008` |
| Android 16 | Beta 4.1 | `BP22.250325.012` |
| Android 17 | Beta 1 | `CP21.260116.011.B1` |
| Android 17 | Beta 4.1 | `CP21.260330.011` |
| Android 18 | Beta 1 | `DP21.261120.006` |

出处是 `developer.android.google.cn` 的 16 与 17 版本说明页. 三点要注意:

- 16 那页把 DP1, DP2, Beta 1 到 Beta 4.1 的 build 全列了, 小版本更新 (Beta 2.1, 3.1, 3.2) 也各有一个 build.
- 17 那页的 Beta 1 到 Beta 4.1 都在, `platform-37.0_r01` 的 build `CP21.260306.017.A1` 对得上官方 Beta 3.
- Android 15 那页已被 QPR2 覆盖, 本体的 Beta 记录不在了, 只剩 QPR2 的 Beta 1 到 Beta 3.

`docs/survey/2026-12-10-android-sdk-repo-history-cn/workbuddy-cn-deepseek-v4.1-flash-high/data/android-platform-image-timeline.md` 的表头写着阶段标注对过官方发布记录与 BetaWiki 的 build 表,  
所以这条路已经被那份数据表走过一遍.

各代还有专页:16 QPR1 (`BP31` 段) 与 QPR2 (`BP41` 段), 17 QPR1 (Beta 1 到 9), 17 QPR2 (Beta 1 到 7.1), 17 QPR3 (Beta 1 到 5.1), 都能逐个列出 build.

build id 的前四位自己就编了版本段, BetaWiki 的 Android 15 页给了那张表:

| 段 | 用在哪 |
|---|---|
| `11` | Android 15 QPR2 起, 16 及以后各代的 QPR3 与 Canary |
| `21` | Android 16 的 DP, 17 及以后的大版本 Beta |
| `22` | 只有 Android 16 的 Beta 用 |
| `31` | Android 15 的 Beta, 16 及以后的 QPR1 |
| `41` | Android 15 的 QPR1, 16 及以后的 QPR2 |

首领字母跟着平台年份换, `A` 是 15, `B` 是 16, `C` 是 17, `D` 是 18; `1A` 到 `4A` 这几个段留给正式发布.  
同一阶段的 build 还带设备变体, 例如 17 的 Beta 1 是 `CP21.260116.011.A1` 与 `CP21.260116.011.B1` 两个, 配对要按去掉后缀的基准号算.

BetaWiki 补上了官方页丢掉的部分: Android 15 本体的 DP1 到 Beta 4.2 (`AP31.240322.018` 是 Beta 1), QPR1 的 Beta 1 到 3.1, 都还在.

## 需求条目

### R-1 预览版的版本号按这一版的身份判

- 要什么: 设备跑预览版时, 版本号显示这一版的身份 (例如 `18 Beta 1`), 不显示上一代的值.
- 验收标准: Android 18 Beta 1 上那一行显示 `18 Beta 1`, 不出现 `17` 与 `Cinnamon Bun`, 拿快照或单测核;  
  加上 HOME-02 的 `手段` 原文 "公开 SDK API (`Build.VERSION`), 与参考数据比对",  
  出处 `docs/requirements-cn/07-Home-条目定义-上.md` 的 HOME-02; 以及原始需求里的 "预览版 (DeveloperPreview/Beta/Canary) 判断 不准了".
- 映射: HOME-02.

### R-2 每一代用各自的判据, 同一个键不假设同义

- 要什么: `0` 按正式版处理, 四位数按编码拆出版本身份, 八位日期按 Canary 处理, `1` 按早期预览处理, 四种之外按正式版兜底;  
  同一个键在不同代含义不同这件事写进判据, 不许拿 17 系的行为套到 16 系或 18 系.
- 判定顺序: 先拿 build id 对 build 表 (R-9), 命中就用表里的版本与阶段; 没命中再走上面四类;  
  都没有才用 `RELEASE` 兜底. 这跟 [09-版本行的判定口径](../../survey/2026-12-08-android-beta-detection-cn/workbuddy-cn-deepseek-v4.1-flash-high/09-版本行的判定口径.md) 的三级回退一致.
- 显示粒度: 16 系拿不到 Beta 序号时显示 `16 Preview` (负责人 2026-12-12 同意);  
  Canary 显示成 `18 Canary` 加日期的年月四位, 例如 `18 Canary 2612`, 依原始需求里的写法.
- 验收标准: 原始需求里列出的未来版本, 在 build 表未命中时都能落进这四类之一; 每条分支都有单测,  
  包括 build 表命中的那一支, 四类里非 `0` 的各一支, `0` 类与未知值各一支.
- 映射: HOME-02.

### R-3 甜品代号给不出时显示未知, 不显示上一代

- 要什么: 系统给不出这一版的甜品代号时 (例如 18 系预览包的 `codename` 是 `DEV`),  
  先查 lld 的 `known` 或 `stablePreview`; lld 也给不出就显示未知, 绝不显示上一代的代号.
- 验收标准: Android 18 Beta 1 那一行不出现 `Cinnamon Bun`; 技术补充项是这一条有单测.
- 映射: HOME-02.

### R-4 API 那一栏的取值口径

- 要什么: 正式版按 `SDK_INT_FULL` 显示; 预览版显示这一版身份对应的 API, 不用系统自报的上一代值.
- 验收标准: Android 18 Beta 1 那一行的 API 显示成 `38.0` (负责人 2026-12-12 定), 与 `18 Beta 1` 自洽;  
  技术补充项是这一条有单测.
- 映射: HOME-02.

### R-5 正式版与稳定版走的路径不变

- 要什么: 正式版 (`preview_sdk` 是 `0` 且 `codename` 是 `REL`) 的版本号, API 与圆点颜色都和改动前一样.
- 验收标准: HOME-02 的三态语义原文 "绿: 设备运行的是最新稳定版或最新预览版; 琥珀: 不是最新, 但上游仍支持; 红: 上游已不支持, 以及没有参考数据可比对时";  
  技术补充项是现有正式版相关单测全过.
- 映射: HOME-02.

### R-6 未来版本的判定预期

- 要什么: 原始需求里列的六种版本各有明确结果, 写进设计文档的判据表.
- 验收标准: 六种版本逐个给出判定路径, 拿不到实测包的要标明依据和核实程度 (原始需求: "没有官方文档, 都是根据现有设备试出来并反推").
- 映射: HOME-02.

### R-7 拿不到包的那几版用单测覆盖

- 要什么: 已无法获取系统镜像或平台包的版本, 用纯函数单测覆盖判定路径, 不靠实机.
- 验收标准: 原始需求里 "很多预览版 SystemImage/SdkPlatform zip 已经无法获取了" 与 "可能得用 Test 代替";  
  技术补充项是 `deriveAndroidInfo` 这类纯函数能被单测直接调用.
- 映射: HOME-02.

### R-8 圆点颜色与版本行用同一份判定

- 要什么: 版本行说设备是最新预览版时圆点也是绿, 两者用同一份身份判定, 不各算一套.
- 验收标准: HOME-02 的三态语义原文 "绿: 设备运行的是最新稳定版或最新预览版;  
  琥珀: 不是最新, 但上游仍支持; 红: 上游已不支持, 以及没有参考数据可比对时";  
  以及 [09-版本行的判定口径](../../survey/2026-12-08-android-beta-detection-cn/workbuddy-cn-deepseek-v4.1-flash-high/09-版本行的判定口径.md) 的 `连带影响` 一节.
- 映射: HOME-02.

### R-9 build 表是第一级判据, 表里没有就交给下一级

- 要什么: 每个 build id 都先拿它对表; 平台已经抹掉预览标记 (`preview_sdk` 是 `0` 且 `codename` 是 `REL`)  
  而内容是 Beta 的构建, 也要靠它判出来; 表里没有就交给 R-2 的四类, 不猜一个阶段.
- 验收标准: 原始需求里 "Android 18 Beta N (平台 API 稳定了)" 这一档能显示成 Beta;  
  同一阶段的小版本 (例如 `Beta 3.2`) 与设备变体 (`.A1` / `.B1`) 对到同一个阶段;  
  依据是 [03-版本归属与阶段判定](../../survey/2026-12-10-android-sdk-repo-history-cn/workbuddy-cn-deepseek-v4.1-flash-high/03-版本归属与阶段判定.md) 的 `平台稳定后的 beta 混在稳定版里` 一节,  
  以及 [09-版本行的判定口径](../../survey/2026-12-08-android-beta-detection-cn/workbuddy-cn-deepseek-v4.1-flash-high/09-版本行的判定口径.md) 的三级回退第一级与 `两个边界` 一节.
- 映射: HOME-02.

### R-10 BuildID 表单独存放, 覆盖 Android 5 到 18

- 要什么: 设备的 build id 能查到对应的版本与阶段, 覆盖 Android 5 到 18 的官方构建,  
  包括已经下架的预览包和只在 BetaWiki 有记录的包;  
  这批数据独立存放, 不并进 lld, 加载它不许拖慢 lld 那条路径, 也不许让 lld 的在线更新跟着变大.
- 验收标准: Android 5 到 18 每代抽查至少一条 build 能查出阶段;  
  lld 的加载路径与体积不因这张表变化;  
  技术补充项是有一条单测覆盖查表, 另有一条覆盖 "表未命中且 `preview_sdk` 是 `0` 时按正式版".
- 映射: HOME-02.
- 边界: Android 5 和 6 的预览走独立的 Preview SDK, 从没进过这套仓库, 这两代只收正式版.
- 来源优先级: 官方版本说明页为主, BetaWiki 为辅 (负责人 2026-12-12 定);  
  两边冲突以官方页为准, 只在 BetaWiki 有的包在数据里标明来源.

### R-11 版本推导的每个消费方用同一份事实

- 要什么: 预览版的 API 值一变, 拿它当门槛的地方跟着用同一个值, 不各算一套;  
  过时 targetSdk 检测 (`app/src/main/java/net/imknown/android/forefrontinfo/ui/home/repository/HomeRepository.kt` 第 816 行)  
  在预览机上列出的系统应用会变, 这是预期内的变化.
- 验收标准: 预览机上那处检测的门槛等于推导出的 `api` 整数 (18 Beta 1 上是 `38`), 版本行按 R-4 显示 `38.0`,  
  两者出自同一次推导; 技术补充项是单测同时断言这两个值.
- 映射: HOME-02.
