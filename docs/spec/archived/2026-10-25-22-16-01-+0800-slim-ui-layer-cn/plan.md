# plan: UI layer 减重

> **状态**: living. 任务级计划; 确认流程见 [13-任务工作流](../../../agents-cn/13-工作流.md).

## 负责人预写

问题: UI layer 过重, ViewModel 里有业务逻辑. ViewModel 应该只有 UI 的状态和事件,  
业务逻辑应该属于 Repository 或 UseCase.  
做法: 按修复路线排队走完整条主线 (先行批, 1b, 1a, 2a, 2b, 2c), 整条线一个 spec 目录,  
不插队单独搬 Lld 回退链.  
最大风险: 改动量大, review 不过来.

(预写整理自负责人在会话里的原话, 任务结束前不改, 任务结束时拿它对照结果.)

## 任务目标

HomeViewModel 不再持有业务逻辑: 检测判断以领域对象返回 ([#01](../../../dev/issues-cn/01-架构与分层/01-无领域模型.md)),  
检测清单成为注册表数据 ([#03](../../../dev/issues-cn/01-架构与分层/03-无三态模型与注册表.md)),  
编排从 ViewModel 收回 ([#11](../../../dev/issues-cn/archived/03-UDF-单向数据流/11-HomeViewModel手工编排.md)),  
ViewModel 侧只剩状态推导. 防回归的检查先立起来再动核心 ([#50](../../../dev/issues-cn/archived/09-构建与CI/50-CI只编译不测试.md), 1b).

对应 [修复路线](../../../dev/issues-cn/README.md#修复路线) 的主线: 先行批 → 1b → 1a → 2a → 2b → 2c.  
决定批 (步骤 0) 已全部定完, 结论在那份 README 里; 本计划不重开任何已定项.

## 子任务拆解

### subtask-01 先行批剩余三件 (#11 前半, #44 第 1 处, #63 剩余小件)

- 范围: 三件独立小改, 各自一次提交.
  1. #11 前半: `BaseListViewModel.updateModelDetail()` 的公开参数从下标改为 `MyModelType`,  
     条目定位收进 `modelsStateFlow.update` 这一个原子块;  
     `HomeViewModel.payloadOutdatedTargetSdkVersionApk()` 删掉自己翻状态找下标的代码.  
     不碰 "调用顺序就是列表顺序" 约定. 这一项在 subtask-06 会被"按显示参数重排一行"取代, 届时删除.
  2. #44 第 1 处: 引入 `LldSource` 枚举, `HomeRepository.detectMode()` 的颜色判别改用它,  
     `HomeViewModel.detect()` / `tryDetectOnline()` / `tryDetectOffline()` 的 `modeResId` 参数跟着换,  
     资源 ID 只在拼文案时用.
  3. #63 剩余小件: `MountDataSource.getMounts()` 查 `isSuccess`, 失败时两个条目 (SAR 与 APEX)  
     各自渲染自己那一行的未知, 行内带 `exitCode` (按 FR-3 AC2 "错误文字装在该条目自己的行里";  
     2026-10-28 定为 B, 不是合成一行源级错误行). `getBuildProp` 与 `exitCode` 已完成;  
     `ShellLibSu` 合并 stderr 不在本件, 随 2b 的 #03 主体一并定.
- 独立性: 三件都不改函数间的语义约定, 每件 1~3 个文件, 独立编译, 独立提交.
- 风险级别: 低 (机械改写与既有模式复制).
- 生疏领域: 否.

### subtask-02 1b 基线快照与测试栈

- 范围: 引入 JUnit Jupiter (含 useJUnitPlatform 接线) 与 MockK; 把 Home, Others, Prop 三页每行的  
  (key, detail, color, type) 现状导成黄金数据, 作为行为等价重构的回归网;  
  Turbine 随首个 Flow 测试进; 规则文件的测试段随本步校准 (0e).
- 独立性: 不动产品代码. 2a 的一次性迁移没有它就只能靠人工核对行为等价, 所以它是 2a 的硬前置.
- 风险级别: 低 (测试基础设施; 黄金数据怎么导出在子任务报告里定).
- 生疏领域: 部分 (测试栈接线对本仓库是新引入).

### subtask-03 1a CI 扩跑

- 范围: `android-ci.yml` 拆四步扩跑 `testFossDebugUnitTest`, `:base:testDebugUnitTest` 与 `lintFossDebug`;  
  首跑先在本地清红; [09-构建约定](../../../agents-cn/09-构建约定.md) 的 CI 一节随本步改写.
- 独立性: 改 CI 配置与随之要改的文字, 不依赖其他步. 排在 1b 之后, 让这条检查从第一天起就有黄金数据可守.
- 风险级别: 低 (清红的工作量首跑才知道).
- 生疏领域: 否.

### subtask-04 2a 领域化 (一次性)

- 范围: Home, Others, Prop 三页的全部检测条目方法迁移 (#01, 兼落 #03 的三态类型): 仓库只返回领域对象,  
  翻译成 MyModel 的 mapper 放 UI 包且只放在那里;  
  [#42](../../../dev/issues-cn/08-反模式与卫生/42-字符串当哨兵值.md) 的 "拿翻译文案当判断值" 坏模式随新结构消除;  
  逐条配真单测 (`Build.*` 读数按 0f 逐项裁量);  
  `toTranslatedDetailMyModel` 里 MyApplication 取不到值时的默认处理移入 mapper;  
  [06-检测条目](../../../agents-cn/08-检测条目.md) 与 0d 条款随本步改写.  
  不走渐进, 全部迁完, 不留过渡形态.
- 独立性: 依赖 subtask-02 的黄金数据. 验收标准: 三页每行 (key, detail, color, type) 与快照逐行一致.
- 风险级别: 高 (核心逻辑; 领域化之前 `getMyString` 全项目 99 处调用点, 其中 69 处在 HomeRepository; 现在 38 处, HomeRepository 1 处).  
  Settings 页的 Version 行不在本步, 它是 #44 第 2 处, 在独立小件清单里.
- 生疏领域: 部分 (测试手段按 0f 可能新引入 Robolectric 或仪器测试).

### subtask-05 2b 注册表引擎

- 范围: 每个检测项变成清单里的一条数据 (含执行函数), 引擎统一执行 (#03);  
  第一版全部串行, 有界并发另立条目 ([#15](../../../dev/issues-cn/04-并发与调度/15-检测串行不感知取消.md)), 可取消, 展示顺序固定;  
  Others / Prop 仿 Home 一并入表 (0g);  
  [#43](../../../dev/issues-cn/08-反模式与卫生/43-比对语义逐行adhoc.md) 的比对语义随条目入表并用特征测试锁定,  
  限已定语义 (#67 与 #66 的 binder 行不锁); `ShellLibSu` 合并 stderr 随本步定.
- 独立性: 依赖 subtask-04 的领域对象. 引擎按 0h 已定的方向造, 以质量与可维护性为准.
- 风险级别: 高 (新抽象).
- 生疏领域: 是 (注册表引擎是本仓库没有过的新设计).

### subtask-06 2c 编排收回

- 范围: #11 后半加它的迁移清单: 23 条条目清单从 ViewModel 搬出 (逐行调用在 2b 已经变成清单);  
  检测仍是一次 `suspend collectModels()` 调用, 与 develop 同形, 不改成为流;  
  lld 联网到离线的回退链 (四个函数) 下沉到 `LldLoader`, 返回结果类型, 行文案由 mapper 呈现 (UI 不 try 约定);  
  排序开关按需求第 17 条与第三份需求文档"还没定的问题"表第十行做成"只重排那一行": 用本轮已取到的数据重渲染, 不重读离线文件,  
  不发起检测, 不发网络; 联网开关不实时, 下次检测开始时读一次.  
  不建 `collectHomeModels()` 过渡形态.  
  编排与 "用例" 逻辑默认放仓库与注册表引擎, UseCase 层按需增设.  
  根 AGENTS.md 索引与 docs/agents-cn 对应文件随本步改写.
- 独立性: 依赖 subtask-05. 本任务的目标 (UI layer 减重) 在 06 与 07 两步完成.
- 风险级别: 高 (UDF 主路径重排).
- 生疏领域: 否.

### subtask-07 Others 与 Prop 的注册表化 (#03 剩余)

- 范围: Others 的 37 条与 Prop 的 5 条从各自 ViewModel 的 `collectModels()` 搬到各自的清单类,  
  与 Home 的 `HomeDetectorCatalog` 同形, 复用 subtask-05 的引擎; 条目内容, 顺序与行文案都不变.  
  `04-架构`, `06-检测条目` 与 `issues-cn` 的三份文件随本步改写.
- 独立性: 依赖 subtask-06 定下的清单类形状 (请求类型那一半只服务 Home); 不依赖 06 的排序开关改动.  
  65 条里没有带展示参数的条目, 所以不需要 06 那条特例通路.
- 风险级别: 中 (机械搬迁, 42 条, 无行为变化).
- 生疏领域: 否.

## 覆盖对照

修复路线各项到子任务的归属: 先行批剩余 → subtask-01; 1b → subtask-02; 1a → subtask-03;  
2a → subtask-04; 2b → subtask-05; 2c → subtask-06; #03 在 Others 与 Prop 两页的余项 → subtask-07.

不在本任务范围的路线项: 独立小件清单 (#19 字典序, #30, #34, #38, #39, #44 第 2 处,  
#22 ~ #29, #65, #52, #51, #55), 目录核对 (步骤 3), #04 包结构搬移. 它们有自己的排期,  
不因本任务顺带改动.

下面这张图把主线七个子任务排成依赖图: 实线是独立性字段写明的硬前置, 虚线是只有排队理由的主线顺序, 边标签写理由; 不在本任务范围的路线项不进图:

```mermaid
flowchart TD
    st01["subtask-01<br>先行批剩余三件"]
    st02["subtask-02<br>1b 基线快照与测试栈"]
    st03["subtask-03<br>1a CI 扩跑"]
    st04["subtask-04<br>2a 领域化"]
    st05["subtask-05<br>2b 注册表引擎"]
    st06["subtask-06<br>2c 编排收回"]
    st07["subtask-07<br>#03 在 Others 与 Prop 两页"]

    st01 -.->|"主线排队"| st02
    st02 -.->|"黄金数据可守"| st03
    st03 -.->|"主线排队"| st04
    st02 ==>|"黄金数据"| st04
    st04 ==>|"领域对象"| st05
    st05 ==>|"引擎与清单"| st06
    st06 ==>|"清单类与请求类型的形状"| st07
```

## 待学习清单

- 已清空 (2026-11-22, 任务结束). 去处: JUnit Jupiter 加 MockK 加 Robolectric 接线与  
  mapper 模式已随 subtask-02 与 subtask-04 进仓库; 注册表引擎的并发模型建了第一版 (串行),  
  有界并发归 [#15](../../../dev/issues-cn/04-并发与调度/15-检测串行不感知取消.md);  
  Turbine 未引入, 首个 Flow 测试出现时再评估.
