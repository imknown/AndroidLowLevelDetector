# 17-LSP 规划与编辑通道

> **状态**: **living**. 编号和阅读时机见根 [AGENTS.md](../../AGENTS.md) 的索引.  
> 使用 `kotlin-lsp-plan.js` / `kotlin-lsp-edit.js`, 或者动 LSP 脚本能力之前, 先读这份.  
> 两条验证通道 (`kotlin-lsp-diagnostics.js` 与 `kotlin-lsp-selfcheck.js`) 的契约在 [10-代码分析规则](10-代码分析规则.md).

## 临时规则: 改动末尾一发批量查询 (2026-11-14 起, `kotlin-lsp-daemon` 实施前删除)

负责人定 (2026-11-14): 一次性模式每条命令新起 JVM 加一次 Gradle 导入, 23 秒上下的起步开销  
(kotlin-lsp-daemon spec 针对这个起步开销), daemon 实施之前, LSP 验证降为**改动末尾一发**:  
用 `kotlin-lsp-plan.js` 的批量 `diagnostics` 查询, 一条命令把这次改动涉及的全部文件查完  
(契约见下面 `规划阶段的查询通道` 一节: 一次运行收一批查询, 同一次 server 会话里全查完),  
起步开销只付一次. 逐文件多次调用 `kotlin-lsp-diagnostics.js` 的做法停用;  
这次改动全部跳过 LSP, 用 Gradle 编译与全量单测代替. 哨兵自检的义务不豁免: 首次使用或怀疑同步状态时, 先跑 `kotlin-lsp-selfcheck.js`.

## 规划阶段的查询通道: kotlin-lsp-plan.js

前两条通道都是验证通道, 管写完之后的每个单元. `scripts/kotlin-lsp-plan.js` 是写给写代码之前的规划阶段的:  
查一个符号谁在用, 定义在哪, 谁调用它, 不用 grep 猜引用. 它和验证通道共用同一份 Kotlin LSP server  
与索引缓存, server 的查找顺序, 索引预热和 `JAVA_HOME` 工具链的前提全部照 [10-代码分析规则](10-代码分析规则.md) 的 `另一条通道` 一节, 不复述.

### 用法

一次运行收一批查询, 同一次 server 会话里全查完:

```bash
node scripts/kotlin-lsp-plan.js "<file>:<line>:<col>:<method>" "<file>:symbols" "<file>:diagnostics" "<file>:inlay-hints" "wsymbol:<text>"
```

- token 从右往左按冒号切, 所以 Windows 盘符 (`D:\...`) 不受影响.
- `<line>` 和 `<col>` 都从 1 起, 和编辑器状态栏一致; 输出每条一行 `path:line:col`, 行列号同样从 1 起  
  (workspace/symbol 命中的 jar 内符号, 以及当前平台转不成文件路径的 URI,  
  那一行打原始 URI 接行列号, 再接 `kind=` 和符号名).
- `wsymbol` 的查询文本带空格时, 用引号包住整个 token.
- 批量里只有 `wsymbol` 查询时, 脚本遍历仓库里路径形如 `src/main/java|kotlin` 的目录 (跳过 build 等目录),  
  找第一个含 `.kt` 的当就绪哨兵.

方法清单:

| 查询 | 问什么 |
|---|---|
| `references` | 谁在用这个符号, 声明不计 |
| `definition` | 这个引用的定义在哪, 跨文件跳 |
| `typedef` | 这个符号的类型 |
| `implementation` | 这个符号的实现 |
| `hover` | 这个位置的类型与文档 |
| `calls-in` | 谁调用它 (incoming call hierarchy) |
| `calls-out` | 它调用谁 (outgoing call hierarchy) |
| `type-super` / `type-sub` | 类型的父类 / 子类 |
| `symbols` | 文件的符号结构 |
| `diagnostics` | 这个文件的诊断, 全部级别 |
| `completion` | 这个位置上 server 真解析出的成员列表; 想象出来的 API 不在列表里, 用它核对 API 真实存在 (列表被标为截断时缺席不算定罪, 见 `isIncomplete`) |
| `signature-help` | 这个调用位上真实存在的重载签名, 并标出 active 的那个 |
| `inlay-hints` (文件级) | 整份文件的参数名与调用链提示, token 形状与位置查询不同: `<file>:inlay-hints` |

### 读结果与坑

- **severity 四级分开打印, 不折叠**: 两条通道都打 `ERROR` / `WARNING` / `INFORMATION` / `HINT`,  
  协议外的值逐条打 `UNKNOWN(n)`, 计数归进汇总行的 UNKNOWN 合计. LSP 与它背后的 IntelliJ 分级体系里  
  都没有 Fatal 和 Critical; 实测值域是 1 和 2 (2026-11-08 全仓探针), 3 与 4 按协议保留位次.
- **`intellij/ready-for-test` 信号不可信**: didOpen 的文本带编译错误时, 这个通知可能永远不回  
  (2026-11-08 两例实测挂死). 所以规划脚本不等它, 改为轮询 `documentSymbol` 非空判定就绪. 场景组:

  场景: 哨兵判定就绪  
  Given kotlin-lsp-plan.js 打开查询涉及的每个文件, 轮询每个文件的 `documentSymbol`  
  When 全部返回非空  
  Then 判定就绪, 开始执行查询; 超时 (默认 300000ms) 则报 `no project model` 并失败

- **type hierarchy 实测为空**: 对 Kotlin 类, `prepareTypeHierarchy` 回空 (ILS-263.7084.0 实测),  
  脚本打印 `(none: ...)` 带原因, 不是脚本没查.
- **超时两个环境变量**: `KOTLIN_LSP_PLAN_READY_TIMEOUT_MS` (默认 300000) 和 `KOTLIN_LSP_CALL_TIMEOUT_MS` (默认 180000),  
  给慢的机器用. READY 预算是规划通道自己的变量, 与验证通道的 `KOTLIN_LSP_READY_TIMEOUT_MS` (默认 1800000) 分开:  
  验证通道的预算按冷索引给; 规划通道通常在热缓存下跑, 默认值按热缓存给, 缓存不在时它同样冷索引,  
  会超出这个默认预算.
- **退出码**: 0 仅当运行成功且没有 `diagnostics` 查询回 ERROR 级条目; 运行失败或有 ERROR 条目时 1;  
  被打断时 130 或 143. WARNING 及以下照打印, 不拦, 和验证顺序那条的口径一致.
- **与另两条通道互斥**: 和 kotlin-lsp-diagnostics.js 与 kotlin-lsp-edit.js 共用同一把锁  
  (`<repo>/.kotlin/lsp-cache/<平台>.lock`), 三个脚本不能同时跑.

## 编辑产出的通道: kotlin-lsp-edit.js

写操作从 server 拿算好的编辑, 自己决定落不落盘, 是 kotlin-lsp-plan.js (只读) 的对偶:

```bash
node scripts/kotlin-lsp-edit.js format <file> [--apply]
node scripts/kotlin-lsp-edit.js organize-imports <file> [--apply]
```

- 不带 `--apply` 一律只打印编辑 (每个文件的编辑数, 每条的行:列与新文本摘录, 每文件最多逐条印  
  12 条, 其余以计数带过), 不写盘;  
  `--apply` 才写. 打印与写盘两步之间没有别的确认, 所以 `--apply` 之后必须 `git diff` 核一眼再走.
- `organize-imports` 是 applyEdit 门控的: codeAction 只回一个命令动作  
  (`kotlin.organize.imports`), 真编辑经 `workspace/executeCommand` 之后的 server→client  
  `workspace/applyEdit` 请求送来; 脚本截获该请求自己作答, server 永远没有写盘的一手.
- 意外送来的文件级操作 (RenameFile 一类) 一律打印并拒接, 本脚本不动文件系统层面的改名.
- 退出码与另两个脚本一致: 0 成功 (含没有编辑的空跑), 1 失败, 130 或 143 被打断.
- 编辑按从磁盘读入的文本内容应用 (字符偏移), 越界位置钳到回车之前; 这条保证不覆盖 EOL:  
  format 的 apply 实测把整份 CRLF 文件翻成 LF (证据见能力盘点),  
  所以 `--apply` 之后看 `git diff` 不是可选项.
- 已定不接的: `rename` 与 `will-rename` (server 对这条的计算不稳定, 见能力盘点的证据),  
  `quickfix` (脚本会话里拿不到可靠诊断). inlay hints 属只读查询, 由 `kotlin-lsp-plan.js` 的  
  `<file>:inlay-hints` 提供, 不在本通道. server 升级后重探再议, 探针脚本的模式在能力盘点一节.
- `format` 与 `organize-imports` 两个动作**停用**: 机制出得来编辑, 但失效形状与用法风险见能力盘点.  
  脚本与干跑保留, 不许不做核对就整文件套用: 编辑会波及本次改动之外的代码. 用法要专题设计  
  (怎么把套用限定在本次改动的文件与区域), 专题定下来之前, 提交时刻的 format 加 organize-imports  
  这条步骤暂停; server 升级后是否重探也归专题定.

## 能力盘点 (2026-11-08 探针, 当时 build v263.7084.0)

负责人给的 Kotlin LSP 能力清单, 对照两条脚本通道逐样探针后的现状. 探针要领: 每个能力发一次真实  
请求, 只读不落盘; 会话里不要打开 Gradle 模型之外的新文件 (会触发重导入, 把后续动作请求全部  
拖到超时); rename 类请求首次计算很重, 180 秒预算是底线.

| 能力 | 探针结果 | 归到哪一条 |
|---|---|---|
| find references, definition 系, call hierarchy, workspace/document symbols, hover | 通 | kotlin-lsp-plan.js |
| type hierarchy | 不通: 对没有显式父类的类与真有层级的密封接口, `prepareTypeHierarchy` 都回空; 上游源码里有 Kotlin 实现 (`features-impl/kotlin/.../typeHierarchy`) 但这个 build 不出结果; 与客户端应答和索引状态无关 (修好应答后照旧) | 未接 |
| `completion` | 通: receiver 位回 200 个真成员, `isIncomplete=true` 表示 server 可能截断, 截断列表里缺席不能当定罪, 换更窄的 receiver 重问 | kotlin-lsp-plan.js |
| `signature help` | 通: 调用位回真实重载与 active 标记 | kotlin-lsp-plan.js |
| `inlay hints` | **通 (改判)**: 不通的环节在客户端; server 会发 `workspace/configuration` 问配置, 回 `result: null` 会让 `InlayOptions.create` 整表崩溃 (-32803); 按协议回数组 (jetbrains.kotlin 节启用 `hints.parameters` 与 `hints.call.chains`) 后出参数名与调用链提示. 三个脚本都补了这个应答, 只有规划通道消费它 | kotlin-lsp-plan.js |
| `rename` / `will-rename` | **不可信**: 类改名完美 (每个出现点一个零宽插入, 连 RenameFile op 都齐); 局部改名回碎成残行的编辑集 (一次还扫到 import 块) 或直接拒绝 (-32602 "This element cannot be renamed"). 源码证实编辑集是 `DiffGranularity.CHARACTER` 的文档 diff, 基线一偏就撕碎文本; 拒绝来自目标提取 (`extractTargets` 拿不到目标), 与索引状态无关. 同一能力时好时坏, 无法预判哪边对 | 未接 |
| organize imports | 通道在, **停用**: 动作是命令形状, 编辑经 executeCommand + applyEdit 送来, 机制本身能出编辑; 但实测把显式 import 合并成通配符 import (`ui.common.*` 一类), 编译过但与本仓库风格冲突, apply 过的两份主文件全部手工恢复成显式清单. 用法要专题设计: 就算好用也不能不做核对就整文件套用, 会波及改动之外的代码; 启用与否等专题定 | 停用, 脚本保留 |
| 格式化 | 通道在, **停用**: 干净文件回空编辑表 (回答正确); 但对 CRLF 文件回零宽空编辑并把整文件 EOL 翻成 LF (mapper 上出 205 行假 diff), 插的 11 条空行有 3 条在存量区域, 对 repository 报的 72 条全是给存量长行折行. 同 organize imports: 用法要专题设计, 不能不做核对就整文件套用 | 停用, 脚本保留 |
| `quickfix` | 通道在, 喂不饱: 诊断拉取在检查分析没跑完时回空表 (诊断通道拿到全量是时序运气), 推送对 IDE 检查来得晚或永远不来; 空诊断上下文只回 organize-imports 一个动作. 上游源码里 fixes provider 存在 (`LSCommonInspectionFixesCodeActionProvider`) | 未接 |
| 语义高亮, folding, code lens | 编辑器界面向, 脚本化无意义 | 不做 |

与 warm-up, Gradle Sync, re-index 的关系: 八轮探针全部是热缓存加全新 server 会话, 失败项全部稳定复现,  
源码里各有结构性原因 (type hierarchy 的 prepare 不出结果, rename 的目标提取与字符 diff, quickfix 的  
诊断时序), 三样都与缓存的冷热无关. 与客户端有关的只有 inlay hints 一项, 客户端按协议应答后即通.  
quickfix 与 rename 的重探时机: server build 升级时, 或真的撞上需要它们的场景时. 重探都按这里的  
探针要领来, 结果更新本表. 源码在 https://github.com/Kotlin/kotlin-lsp. 当前本机跑  
ILS-271.3588.0, 只复核过哨兵自检与 `diagnostics`: 自检通过, 四个改动文件 `CLEAN`. 上面的能力表  
仍记着 v263.7084.0 的探针结果, 新 build 还没重探; 表里 `未接` 与 `停用` 的结论暂时按旧 build 读,  
重探之前不当作新 build 的结论.
