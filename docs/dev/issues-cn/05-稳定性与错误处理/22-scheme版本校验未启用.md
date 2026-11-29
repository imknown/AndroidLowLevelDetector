<a id="i22"></a>

# 22 lld.json 的 scheme 版本校验未启用; api 字段 toInt 无防护

> 返回 [README 索引](../README.md) · [5 · 稳定性与错误处理](../README.md#5--稳定性与错误处理).

**严重程度: P2 | 修复难度: 低~中**

**结论**: `ui/home/model/Lld.kt` 的 `SCHEME_VERSION = 1` 定义后全仓零引用, 该文件之外再无任何一处出现这个标识符.  
数据类里的 `scheme: Int` 字段被反序列化进模型, 但没有任何地方拿它跟 `SCHEME_VERSION` 比: `scheme` 本该是  
"数据格式过新" 的校验; 上游只把 scheme 值改大 (1 → 2) 时反序列化照常成功, 坏 scheme 被静默接受,  
伴随的数据形状变化才会解析失败回退离线.

**证据**:

- `ui/common/JsonExt.kt` 的 `json = Json { ignoreUnknownKeys = true }`: 上游 **加字段** 不报错也不崩;  
  改字段类型或结构会在  
  `decodeFromString` 抛异常; 而 **只改值的写法** (`api` 从 `"37"` 写成 `"37.1"`) 反序列化照样成功,  
  坏值原样进模型, 出错点被推到后面的 `toInt()`.
- `Lld.Androids.Android.api` 是 `String` (`lld.android.stable.api` 等取值点都经它), 消费处一律裸 `toInt()`:  
  两个比较函数现已移为 `LldComparisons.kt` 的 internal 顶层函数  
  (`isLatestStableAndroid` `:31`, `isSupportedByUpstreamAndroid` `:228`, 裸 `toInt()` 两处属实);  
  第三处 `HomeRepository.detectAndroid()` 的 `myAndroid.api = api.toInt()`  
  已随 `myAndroid` 全局删除 (2026-10-25) 消失. 剩下两处都没有用 `toIntOrNull` 做防护, 上游把 `"37"` 写成 `"37.1"` 即抛 `NumberFormatException`.
- 降级形态: 联网解析失败时 `LldLoader.loadOnline()` 转入 `loadOffline(listOf(e.toFailure(Parse)))`  
  (`LldLoader.kt:58-66`), 失败经 `LldFailure` 由 `HomeModelMapper.messageText()`  
  (`HomeModelMapper.kt:193-200`) 取 `lld_json_parse_failed` 拼上详情, 附在那条 "lld json 来源" 行的末尾:  
  用户看到的是一条含糊的解析失败, 而不是 "数据版本过新".

**失配已经发生的一例**: `app/src/main/assets/lld.json` 的 `toybox` 现有 4 个键 (`stable` / `support` / `mainline` /  
`master`), 而 `Lld.Toyboxes` 只声明 3 个 (无  
`mainline`), 所以 `ignoreUnknownKeys` 把那一档参考数据静默丢掉, `detectToybox()` 永远读不到它. 数据与模型已经悄悄不一致, 没有任何校验或日志报告这件事.  
这也正是 `scheme` 校验该拦的那种情况: 模型与数据任何一侧演进, 现在都只能靠人眼发现.

**连带面**: 模型字段除 `extension` / `phase` / `codename` (带默认值, `Lld.kt:67`) 外全部必填,  
`Json { ignoreUnknownKeys = true }` 对 "加字段" 宽容,  
对 "删键 / 改键名 / 改类型" 就是整份 `decodeFromString` 抛异常 → `lld = null` → 各行按 `lld == null` 分支落到 CRITICAL  
(见 [#33](../archived/07-UI与无障碍/33-Unknown渲染红色.md)).

下面这张图画 `Json { ignoreUnknownKeys = true }` 面对三种上游演进各自通向的失效面:

```mermaid
flowchart TD
    S[上游演进] -->|加字段| A[不报错不崩]
    S -->|改类型或结构| B[解析抛异常]
    B -->|整份| C[lld 为 null]
    C -->|各行落| D[CRITICAL]
    S -->|只改值| E[解析成功]
    E -->|坏值进模型| F[出错点在 toInt]
```

**严重程度说明**: `api` 串坏了不再拖垮整页: 逐条错误隔离 (`f089854a`) 之后,  
`detectAndroid()` 在自己的 `catch` 里把异常转成 `DetectResult.Failed` (`HomeRepository.kt:127-131`),  
`HomeModelMapper` 的翻译再把它渲染成该探针的一行错误 (意外异常由 `ui/base/detect/Detector.kt` 的  
`detectAll()` 按条目 guard 转成失败行).  
失效面从 "整页" 缩到 "一行", P2 定级不变.

**修复方向**: 解析后校验 `scheme == SCHEME_VERSION`, 不符走明确提示与回退; `api` 字段换 `toIntOrNull` + 默认值.
