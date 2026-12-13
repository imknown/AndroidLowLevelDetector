# 设计: Home 版本行对预览版的判定

> 状态: **living**. 这份写怎么实现; 做什么与怎么算做完在 `1-requirements.md`.
> 需求编号 `R-1` 到 `R-11` 指的是那份文件里的条目.

## 1 范围

Home 的 Android 版本行在预览版上显示错, 根因是判据取错了源. 这次换判据, 加一份独立存放的
BuildID 表, 并把推导结果的所有消费方拉回同一份事实.

不动的: lld 的结构与它那套在线更新, 其他检测条目, 正式版的显示结果.

## 2 现在的链路

1. `AndroidVersionDataSource` 反射 `Build.VERSION_CODES_FULL` 的最高常量, 拿它算 `apiFull`.
2. `HomeRepository.detectAndroid` 拿 `apiFull` 去 lld 的 `known` 里配, 配到就用那一行的 `version`
   与 `name`.
3. `HomeModelMapper` 拼成 `17 Preview, Cinnamon Bun 2 (API 37.2)`.

问题在第一步: 平台在 Beta 期没有新版本的常量, 最高常量停在上一代.

## 3 判定链

改后按三级走, 与 `09-版本行的判定口径` 的三级回退一致.

```mermaid
flowchart TD
    A["Build.ID 去掉变体后缀"] --> B{前四位在 prefixes 里}
    B -->|命中| C["读那一份版本文件"]
    C --> D{基准 build 号在表里}
    D -->|命中| E["文件头部给版本与 API, 表给阶段"]
    D -->|未命中| F["走 preview_sdk 的四类"]
    B -->|未命中| F
    F --> G["四类给出版本, 阶段与 API"]
    E --> H["拼 AndroidInfo"]
    G --> H
    H --> I["按 apiFull 配 lld 取甜品名"]
    I --> J["映射层拼成一行"]
```

四类的判据:

| `preview_sdk` | 判定 |
|---|---|
| `0` 且 `codename` 是 `REL` | 正式版 |
| 四位数 | 拆主版本, 次版本, Beta 序号 |
| 八位日期 | Canary, 日期取年月四位 |
| `1` | 早期预览, 拿 `codename` 当甜品名 |
| 其他 | 按正式版兜底 |

`preview_sdk` 是 `0` 一律按正式版处理. 万一出现 `0` 而 `codename` 不是 `REL`,
也不猜版本, 按正式版处理, 界面上只显示代号.

四类的输入 `preview_sdk` 从 `Build.VERSION.PREVIEW_SDK_INT` 读. 它跟 `SDK_INT` 这些系统值一样,  
在数据源读好当作参数传进纯函数; 不反射, 也不读属性文件.

四类拆出的次版本决定阶段怎么写: 次版本是 `0` 写 `Beta N`, 次版本大于 `0` 写 `QPRn Beta N`.
版本号只写主版本, 例如 `18` 与 `18 QPR1 Beta 1`; 文件名里的 `.1` 只是分片键, 不进显示.

Canary 那支的八位日期只给年月, 主版本取 `SDK_INT` 的主版本. 这条不能靠前缀:  
16 与 17 两代的 Canary 共用 `ZP11` 一个前缀, 它跨代, 不进映射表.

`1` 那支的版本与 API: 表命中就用表里的; 没命中时沿用现有推导, 也就是 `SDK_INT` 在 15 之前加一,  
15 及以后由主次版本算. 这一支面对的输入横跨很大 (16 Preview 的 `SDK_INT` 有 35 也有 36),  
所以表命中优先, 兜底只保证不出错值.

### 3.1 六种未来版本的路径

| 原始需求里的版本 | 走的路径 | 显示 |
|---|---|---|
| Android 18 Beta 2 | `DP21` 命中前缀, 表里有就命中; 没有时 `preview_sdk` 四位拆 | `18 Beta 2` |
| Android 18 Beta N (平台 API 稳定了) | `DP21` 命中前缀, 表命中, 这类构建的 `preview_sdk` 是 `0` | `18 Beta N` |
| Android 18 | 表未命中, `preview_sdk` 是 `0` | `18` |
| Android 18 QPR1 Beta 1 | QPR1 的段发布后补进前缀, 表命中; 没补时 `preview_sdk` 拆出次版本 1 | `18 QPR1 Beta 1` |
| Android 18 Canary 2612 | 表未命中, `preview_sdk` 八位日期, 主版本取 `SDK_INT` 的主版本 | `18 Canary 2612` |
| Android 19 Beta 1 | 前缀待补, 表未命中, `preview_sdk` 四位拆出主版本 39 | `19 Beta 1` |

补齐之前的样子三种各不一样:

- 18 Beta N (平台 API 稳定了): `preview_sdk` 是 `0`, 四类按正式版处理, Beta 判不出来.  
  这正是 R-9 要靠表的原因.
- 18 QPR1 Beta 1 与 19 Beta 1: `preview_sdk` 是四位数, 四类拆得出主次版本与 Beta 序号,  
  版本与 Beta 判得到; 小版本 (像 `Beta 3.2`) 要等前缀补齐.

## 4 `AndroidInfo` 的结构

```kotlin
data class AndroidInfo(
    val api: Int,            // 38, 整数, 给 targetSdk 门槛用
    val apiFull: String,     // "38.0", 给显示用
    val version: String,     // "18"
    val phase: String?,      // "Beta 1", 正式版为 null
    val dessert: String?,    // "Daifuku", 取不到为 null
    val source: IdentitySource // BuildTable / PreviewSdk / Release
)
```

- `version` 与 `phase` 分开存, 显示层拼 `18 Beta 1`, 这样不必在推导里做字符串拼接.
- `source` 只给日志与测试用, 不进界面.
- `api` 与 `apiFull` 出自同一次推导, 这是 R-11 的落点.
- 这两个值的来源分两支: build 表命中时取那一份文件头部声明的 `api` 与 `apiFull`;  
  走四类时由拆出来的主次版本算. 两支都只产出一组值, 下游不分叉.

## 5 BuildID 数据

### 5.1 目录与文件

```
app/src/main/assets/buildid/
  prefixes.json
  5.json  5.1.json  6.json   7.json  7.1.json  8.json  8.1.json
  9.json  10.json   11.json  12.json 12L.json  13.json 14.json
  15.json 15.1.json 15.2.json
  16.json 16.1.json 16.2.json 16.3.json
  17.json 17.1.json 17.2.json 17.3.json
  18.json
```

按系统版本一份 (负责人 2026-12-12 定). 文件名是分片键, `16.1` 表示 16 QPR1;  
文件头部的 `android` 才是显示用的版本号, QPR 那一份也写 `16`.  
未来 QPR 的文件等它的数据到了再加, 不预先占位, 也不猜段位.

### 5.2 文件格式

`prefixes.json`: build id 前四位到版本文件的映射. 十几行, 单独成文件, 改规则时只动它.

```json
{
  "version": "2026-12-12",
  "prefixes": {
    "AP31": ["15"],   "AP41": ["15.1"], "BP11": ["15.2"],
    "BP21": ["16"],   "BP22": ["16"],   "BP31": ["16.1"], "BP41": ["16.2"],
    "CP11": ["16.3"],
    "CP21": ["17"],   "CP31": ["17.1"], "CP41": ["17.2"], "DP11": ["17.3"],
    "DP21": ["18"]
  }
}
```

15 起每一段按 BetaWiki 的段位表归位. 5 到 14 用老前缀 (`TP1A` 这类), 段号含义与大版本 Beta 不同,  
生成脚本按 `docs/survey/2026-12-10-android-sdk-repo-history-cn/workbuddy-cn-deepseek-v4.1-flash-high/02-命名规则演变.md`  
与同一目录 `03-版本归属与阶段判定.md` 的 `build 前缀能读出阶段` 一节分组.

同一个版本可能落在两个段里, 这一点有数据: 16 QPR1 的 Beta 在 `BP31` 段 (段位见 `1-requirements.md` 的  
`官方 build 表` 一节), 稳定版落在 `BP41` 段 (`BP41.250822.007`) 与 `BE4B` 段 (`BE4B.251210.005`).

为什么会换段 **不确定**, 设计不赌这条: 41 段在 2025-07 先被一个 Android 16 Preview 的构建用过  
(数据表第 114 行), 17 QPR1 的 Beta 与稳定版又同用 `CP31` (第 181, 189 行),  
所以 "到稳定版就换段" 不是规律.

除 5 与 6 外, 表只收有阶段的构建, 稳定版不进. 当前 `prefixes.json` 里每个前缀只指一份文件,  
值仍写成数组: 以后出现一个前缀盖两个有阶段的版本时, 按顺序试, 第一个命中就用.

跨代的段不进映射: Canary 从 16 用到 17 QPR2, 一直是 `ZP11`, 它不指唯一版本.  
`BE4B` 这类只盖稳定版的形态也不进: 稳定版不进表, 表未命中时按 `REL` 走正式版, 显示不变.

`<版本>.json`: 一份版本的全部构建. key 是去掉变体后缀的基准号, value 是阶段.  
`android` 是显示用的版本号, `api` 与 `apiFull` 是这一版的 API.

```json
{
  "version": "2026-12-12",
  "android": "17",
  "api": 37,
  "apiFull": "37.0",
  "builds": {
    "CP21.260116.011": "Beta 1",
    "CP21.260306.017": "Beta 3"
  }
}
```

QPR1 那一份写 `"android": "17", "api": 37, "apiFull": "37.1"`, 只有 `apiFull` 跟着次版本变.  
QPR 文件的阶段值写全 (`QPR1 Beta 3`), 大版本文件写 `Beta 3`; 显示层不再补 QPR 前缀.  
两个文件都带 `version` 字段 (日期), 在线更新靠它比新旧.

表只收需要判阶段的构建: DP, Beta, Canary. 正式版一般不进表, 它靠 `preview_sdk` 是 `0` 判.  
例外是 Android 5 与 6, 那两代没有进过仓库的预览包, 它们的文件里只放正式版构建, 阶段值写空串.  
表值是空串时, 拼 `AndroidInfo` 之前转成 `null`, 也就是无阶段; 空串不进 `phase`, 也不进显示层.

### 5.3 查询

1. `Build.ID` 去掉末尾的 `.A1` / `.B1` / `.C2` 这类变体后缀.
2. 取前四位查 `prefixes`.
3. 按 prefixes 给的数组顺序逐份读文件, 拿基准号查阶段, 第一份命中就用.
4. 命中就得到 `android`, `api`, `apiFull` 与 `phase`; 未命中返回空, 交给四类.

任何一步失败 (文件缺失, 解析错, 前缀不在表里) 都按未命中处理, 不抛异常.

## 6 在线更新

跟 lld 同一条路.

- 地址: 与 `LldDataSource` 相同的前缀, 换成 `app/src/main/assets/buildid/` 下的文件名.
- 需要的只有两份: `prefixes.json`, 加上本机 `Build.ID` 对应的那一份版本文件.
- 比对: 远端的 `version` 比本地副本新就替换; 本地副本不存在就用内置的.
- 存放到下载目录下的 `buildid/`, 与 lld 的副本并列.
- 失败退回内置, 界面不报错, 只在日志里记一笔.
- 新数据读坏 (解析不出 `builds`) 时, 整份作废, 回退到内置.

## 7 生成脚本

`scripts/gen-buildid.js`, 只在 master 上跑.

- 源数据是一份人工维护的表 `scripts/buildid-source.csv`, 一行一个构建: `build,version,phase,source`.
  `source` 写 `official` 或 `betawiki`, 对应 R-10 的来源优先级.
- 脚本按 `version` 分组, 生成 `assets/buildid/<版本>.json`, 再按 build 前四位生成 `prefixes.json`.
- 同一个前四位落在两个版本时合并成数组, 不报错; 跨代的 (像 `ZP11`) 只进表外清单, 不进映射.
- 脚本不改 lld, 也不读 lld.
- 写盘的 `version` 用当天日期.

## 8 显示层

- 一行 = `版本 + 阶段`, 阶段为空时只有版本. 例如 `18 Beta 1`, `17 QPR1 Beta 3`, `16 Preview`.
- 逗号后接甜品名: `codename` 既不是 `REL` 也不是 `DEV` 时直接用;  
  否则拿 `apiFull` 去 lld 的 `known` 里配, 与现状同一个键, 匹配口径不变, 配到就用那一行的 `name`;  
  配不到而 `apiFull` 等于 `stablePreview.apiFull` 时取它的 `name`; 仍没有就用 `unknownName`.
- 括号里是 `apiFull`.
- 原先的 ` Preview` 后缀与 `CANARY` 后缀拆开: 阶段已经在 `phase` 里时不再补后缀;
  四类里 `1` 与 Canary 这两支仍要补 (`16 Preview`, `18 Canary 2612`).

## 9 连带影响

| 消费方 | 位置 | 改后的行为 |
|---|---|---|
| 过时 targetSdk 检测 | `HomeRepository.kt` 第 816 行 | 门槛跟着 `api` 变, 预览机上列出的系统应用会变 (R-11) |
| 圆点颜色 | `LldComparisons.kt` 第 35 行 | 与版本行同一份判定 (R-8) |
| SDK 扩展检测 | `HomeRepository.detectSdkExtension` | 不动, 它读 `Build.VERSION.SDK_INT`, 不读推导结果 |
| VNDK 匹配 | `LldComparisons.kt` 第 170 行 | `isLatestPreviewAndroid` 的结论跟着变, 代码不用动 |
| 过时 targetSdk 条目的三态 | `LldComparisons.kt` 第 216 行 | 同上, 判定自动跟随 |
| Build ID 条目的三态 | `HomeRepository.kt` 第 167 行 | 同上 |
| Build ID 日期比对的偏移分支 | `LldComparisons.kt` 第 75 到 89 行 | 走预览版偏移还是稳定版, 跟着 `isLatestStableAndroid` 的结论变 |

## 10 风险与方案取舍

风险分级: 高. 判据规则来自 BetaWiki 的反推, 不是官方契约; 数据还要联网更新, 两处都容易出错.

### 10.1 判定链放哪一层

- A: 全塞进 `deriveAndroidInfo`, 纯函数, 连 build 表一起传进去.  
  好处是单测直接打这个函数, 覆盖 R-7 要的那几版; 代价是函数签名变长, 表要从外面读好再传.
- B: 判据分散在数据源与仓库两层, 数据源只出属性, 仓库负责查表.  
  好处是各层职责清楚; 代价是纯函数可测的范围缩小, 表相关分支要靠仓库的测试.

选 A. 直接原因是 R-7 要求拿不到包的版本也能覆盖, 纯函数是唯一能这么测的形态;  
根本原因是这次的核心是判据本身, 把它保持成一个可测的纯函数, 才不会又散回两层.

### 10.2 在线更新的粒度

- A: 只拉 `prefixes.json` 与本机对应的一份版本文件. 好处是流量最小 (1 到 5KB);  
  代价是要先定位文件, 定位错了就更新不到.
- B: 拉一份汇总包. 好处是一次拿全; 代价是每次几 MB, 与 R-10 的体积约束冲突.

选 A.

### 10.3 生成脚本的输入

- A: 人工维护的 CSV. 好处是来源可标, 出错好查; 代价是每次新 Beta 要手动加一行.
- B: 脚本直接抓官方页与 BetaWiki. 好处是省人工; 代价是页面结构一变就断, 且抓取失败时没人知道数据缺了.

选 A, B 留作以后的选项.

## 11 覆盖映射

| 需求 | 设计节 |
|---|---|
| R-1 | 3, 4, 8 |
| R-2 | 3, 8 |
| R-3 | 3, 8 |
| R-4 | 4, 8 |
| R-5 | 3, 9 |
| R-6 | 3, 3.1 |
| R-7 | 10.1 |
| R-8 | 9 |
| R-9 | 3, 5 |
| R-10 | 5, 6, 7 |
| R-11 | 4, 9 |

## 12 待学习清单

- `prefixes.json` 的前缀到版本的映射, Android 15 那页的表里还有 `1A` 到 `4A` 四个段, 哪些进映射要核.
- 18 的 `DP2A` 是什么段, 现有一手材料里没有解释.
- Android 5 与 6 的正式版 build 前缀形态, 数据表里能查到吗.
- 在线更新时, 下载目录里旧版本的版本文件要不要清掉.
