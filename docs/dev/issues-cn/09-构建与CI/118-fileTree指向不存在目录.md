<a id="i118"></a>

# 118 两条 fileTree 指向不存在的目录, `:base` 一侧还用 api 暴露

> 返回 [README 索引](../README.md) · [9 · 构建与 CI](../README.md#9--构建与-ci).

**严重程度: P3 | 修复难度: 低**  
**出处**: 2026-10-16 项目分析 PA-38 (原 issues-cn #55 第 1 项); 已按当前代码重新核实  
(2026-11-29, 已验证).

## 问题核心代码

```kotlin
// app/build.gradle.kts:127
implementation(fileTree("libs") { include("*.jar", "*.aar") })
// base/build.gradle.kts:14
api(fileTree("libs") { include("*.jar", "*.aar") })
// 两个模块都没有 libs/ 目录: 两句今天恒为空; api(fileTree) 是全仓唯一的 api()
```

## 直接原因

IDE 新模块模板自带 fileTree 行, 建模块时留了下来; `:base` 用 `api` 是把模板行  
直接挂在了依赖配置上.

## 根本原因

"依赖只放五个 catalog" 是 [09-构建约定](../../../agents-cn/09-构建约定.md) 的约定,  
fileTree 是约定外的第二种依赖来源, 没有被清理也没有被约定豁免.

## 修复方案

删掉两行; 真要引入本地 jar 时改为显式逐文件依赖并过版本目录.

其他做法为什么不行: 保留并加注释 "勿放 jar", `api` 那条仍然把  
"将来往 `libs/` 丢 jar" 变成对下游模块的编译期暴露, 风险只被注释拦着.
