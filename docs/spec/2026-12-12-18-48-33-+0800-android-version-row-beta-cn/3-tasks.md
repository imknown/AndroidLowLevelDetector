# 任务清单

> 状态: **living**. 这份只有任务清单与验收节. 设计在 `2-design.md`, 需求在 `1-requirements.md`.

## 任务清单

### T1 版本推导换成纯函数, 第一级与四类都落地

- [ ] 目标: `deriveAndroidInfo` 的第一级是查表结果 (表为空时跳过), 其余按 `preview_sdk` 的四类出身份,  
  产出 `AndroidInfo` 的新结构; `preview_sdk` 从 `Build.VERSION.PREVIEW_SDK_INT` 读, 当参数传进来.
- 独立理由: 只动推导层与它的单测, 表结果传空也能编能验, 后面每个 task 都建立在它的签名上.
- 动: `app/src/main/java/net/imknown/android/forefrontinfo/ui/home/datasource/AndroidVersionDataSource.kt`,  
  新增 `app/src/test/java/net/imknown/android/forefrontinfo/ui/home/datasource/AndroidVersionDataSourceTest.kt`.
- 验证: `./gradlew testFossDebugUnitTest --tests "*AndroidVersionDataSourceTest"`.
- 设计: 第 3 节, 第 4 节, 10.1 节.
- 落实: R-1, R-2, R-3, R-4, R-6, R-7, R-9.

### T2 查表数据源, 读 assets 并按数组顺序试

- [ ] 目标: 新增读表的数据源, `Build.ID` 去变体后缀, 查 `prefixes`, 按数组逐份读版本文件,  
  命中返回 `android` / `api` / `apiFull` / 阶段, 空串阶段转 `null`, 未命中返回空.
- 独立理由: 只新增一个类与它的单测, 测试喂内存里的 JSON 字符串, 不需要真数据文件.
- 动: 新增 `app/src/main/java/net/imknown/android/forefrontinfo/ui/home/datasource/BuildIdTableDataSource.kt`,  
  新增 `app/src/test/java/net/imknown/android/forefrontinfo/ui/home/datasource/BuildIdTableDataSourceTest.kt`.
- 验证: `./gradlew testFossDebugUnitTest --tests "*BuildIdTableDataSourceTest"`.
- 设计: 第 5 节.
- 落实: R-9, R-10.

### T3 源数据与生成脚本, 产出 assets 里的版本文件

- [ ] 目标: 人工维护的源数据表加生成脚本, 按版本分组写出 `assets/buildid/` 下的 JSON 与 `prefixes.json`.
- 独立理由: 只加脚本和静态数据, 不碰 Kotlin, 验证方式是跑脚本再看产物.
- 动: 新增 `scripts/buildid-source.csv`, `scripts/gen-buildid.js`,  
  新增 `app/src/main/assets/buildid/prefixes.json` 与各版本 `<版本>.json`.
- 验证: `node scripts/gen-buildid.js` 跑通; 从 5 到 18 逐代抽查至少一条 build 能在对应文件里查到阶段  
  (18 抽 `DP21.261120.006`); `prefixes.json` 的 `DP21` 指向 `18`.
- 设计: 第 7 节, 第 5.1 与 5.2 节.
- 落实: R-10.

### T4 表的在线更新与回退

- [ ] 目标: 跟 lld 同一条路拉 `prefixes.json` 与本机那一份版本文件, 比 `version` 字段,  
  失败或读坏退回内置, 界面不报错.
- 独立理由: 只动数据源与它的单测, 网络层用假客户端, 不依赖真实站点.
- 动: `app/src/main/java/net/imknown/android/forefrontinfo/ui/home/datasource/BuildIdTableDataSource.kt`,  
  新增 `app/src/test/java/net/imknown/android/forefrontinfo/ui/home/datasource/BuildIdTableOnlineTest.kt`.
- 验证: `./gradlew testFossDebugUnitTest --tests "*BuildIdTableOnlineTest"`.
- 设计: 第 6 节.
- 落实: R-10.

### T5 状态与接线: phase 进 state, 表结果进推导

- [ ] 目标: `AndroidVersionDataSource.currentAndroidInfo` 里读出 `BuildIdTableDataSource` 的结果, 传进  
  `deriveAndroidInfo`; `AndroidInfoState` 加 `phase` (带默认值), `HomeRepository.detectAndroid` 的构造点接上.
- 独立理由: 接线落在唯一调用点 `currentAndroidInfo` 里, 消费方靠它自动跟随; 新字段带默认值, 单独编译得过.
- 动: `app/src/main/java/net/imknown/android/forefrontinfo/ui/home/datasource/AndroidVersionDataSource.kt`,  
  `app/src/main/java/net/imknown/android/forefrontinfo/ui/home/model/AndroidInfoState.kt`,  
  `app/src/main/java/net/imknown/android/forefrontinfo/ui/home/repository/HomeRepository.kt`,  
  `app/src/test/java/net/imknown/android/forefrontinfo/ui/home/repository/DetectAndroidTest.kt`.
- 验证: `./gradlew testFossDebugUnitTest --tests "*DetectAndroidTest"`.
- 设计: 第 4 节, 第 3 节的接线, 第 9 节的前提.
- 落实: R-1, R-9.

### T6 显示层拼版本与阶段

- [ ] 目标: 一行拼成 `版本 + 阶段`, 阶段为空只写版本; 甜品名按 `apiFull` 配 `known`,  
  配不到再看 `stablePreview`; 括号里是 `apiFull`.
- 独立理由: 只动映射层与它的单测, 输入是构造好的 `AndroidInfoState`.
- 动: `app/src/main/java/net/imknown/android/forefrontinfo/ui/home/mapper/HomeModelMapper.kt`,  
  `app/src/test/java/net/imknown/android/forefrontinfo/ui/home/mapper/HomeModelMapperTest.kt`.
- 验证: `./gradlew testFossDebugUnitTest --tests "*HomeModelMapperTest"`.
- 设计: 第 8 节.
- 落实: R-1, R-2, R-3, R-4.

### T7 消费方接回同一份事实

- [ ] 目标: 过时 targetSdk 门槛, 圆点颜色, VNDK, 两个三态与 Build ID 日期偏移都读同一份推导结果,  
  不各算一套.
- 独立理由: 只动比较层与仓库的判定处和它们的测试, 判据来源在 T1 与 T5 已经定了.
- 动: `app/src/main/java/net/imknown/android/forefrontinfo/ui/home/repository/HomeRepository.kt`,  
  `app/src/main/java/net/imknown/android/forefrontinfo/ui/home/repository/LldComparisons.kt`,  
  `app/src/test/java/net/imknown/android/forefrontinfo/ui/home/repository/DetectOutdatedTargetSdkTest.kt`,  
  `app/src/test/java/net/imknown/android/forefrontinfo/ui/home/repository/DetectVndkTest.kt`,  
  `app/src/test/java/net/imknown/android/forefrontinfo/ui/home/repository/DetectBuildIdTest.kt`.
- 验证: `./gradlew testFossDebugUnitTest --tests "*DetectOutdatedTargetSdkTest" --tests "*DetectVndkTest" --tests "*DetectBuildIdTest"`.
- 设计: 第 9 节.
- 落实: R-5, R-8, R-11.

## 验收

- 需求条目 R-1 到 R-11 逐条对上, 见 `1-requirements.md`.
- 技术补充项: 编译通过, lint 干净, 单测全过, 四条 CI 命令全过.
