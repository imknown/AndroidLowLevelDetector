<a id="i131"></a>

# 131 debug 签名材料进了版本库, release 缺配置时静默产出未签名包

> 返回 [README 索引](../README.md) · [10 · 安全与信任链](../README.md#10--安全与信任链).

**严重程度: P2 | 修复难度: 低 | 状态: 待负责人定**  
**出处**: 2026-10-16 项目分析 PA-64 与 issues-cn #55 第 9 项 (release 取值方式) 的合并;  
已按当前代码重新核实 (2026-11-29, 逐条已验证).

## 问题核心代码

```kotlin
// app/build.gradle.kts:77-87 (debug)
storeFile = file("$rootDir/keys/debug.keystore")
storePassword = "android"          // 模板默认值
keyPassword = "android"
// :56-60 (release)
if (!keystorePropertiesFile.exists()) { return@register }   // 静默: 整段配置为空
// :97  signingConfig = signingConfigs.named(name).get()    // 拿到未配置的签名
// keys/debug.keystore 被 git 跟踪 (git ls-files keys/); keys/release.jks 未跟踪
```

app 自己公开列出 debug 签名的分发者 (`ui/settings/datasource/FingerprintDataSource.kt:23-24, 53-57`),  
即公开渠道确有 debug 构建; debug 构建类型带 `applicationIdSuffix`,  
这类 APK 不会盖装到 release 安装上. `storeFile` 的相对路径取值按  
**app 模块目录** 解析而不是仓库根. 签名材料放仓库外是  
[09-构建约定](../../../agents-cn/09-构建约定.md) 与 `.gitignore` 的约定;  
debug.keystore 被提交与 [12-Git](../../../agents-cn/12-git.md) 的 "绝不提交" 一节有张力 (原 Q-02).

## 直接原因

debug 签名按模板默认值配置并连 keystore 一起提交了 (为了 CI / 公开 debug 包可复现);  
release 侧的签名配置把 "配置文件缺失" 当成 "跳过配置" 处理.

## 根本原因

"签名材料不入库" 的约定有一个现实的例外 (debug 构建要公开分发),  
例外没有走显式决定, 而是默认发生了; release 的静默路径则是  
"取不到就跳过" 的模板写法, 把构建错误藏到了发布之后.

## 修复方案 (待负责人定, 原 Q-02)

- **debug.keystore**: 候选 A 保留 (显式认定 "公开 debug 包需要可复现签名",  
  在 09-构建约定 记下例外; 代价: 与 12-Git 的约定并存一个例外);  
  候选 B 移出仓库 (公开 debug 包改用每次构建生成的一次性签名; 代价:  
  公开渠道的 debug 包签名会变, 已列出的分发者指纹要更新口径).
- **release 静默未签名**: 改为缺配置即报错  
  (`if (!keystorePropertiesFile.exists()) throw GradleException(...)`,  
  或 `signingConfig` 缺失时 fail); 顺带修 `storeFile` 相对路径按 app 模块目录解析的问题  
  (改按仓库根解析). 这一半不依赖上面的选择, 建议无论哪个候选都做  
  (产出未签名包不报错对发布是实害).
