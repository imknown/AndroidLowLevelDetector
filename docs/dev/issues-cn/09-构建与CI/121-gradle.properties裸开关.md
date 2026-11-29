<a id="i121"></a>

# 121 gradle.properties 的两个裸开关

> 返回 [README 索引](../README.md) · [9 · 构建与 CI](../README.md#9--构建与-ci).

**严重程度: P3 | 修复难度: 低**  
**出处**: issues-cn #55 第 4 项; 已按当前代码重新核实 (2026-11-29, 已验证).

## 问题核心代码

```properties
org.gradle.configureondemand=true     # 前后只有 # 分隔符, 无说明
android.debug.obsoleteApi=true        # 同上
```

## 直接原因

两个开关是某一时期按报错提示加的, 加的时候没写缘由.

## 根本原因

构建属性文件没有 "每行开关说明为什么" 的习惯; 开关是否仍然必要也没人复查过  
(`configureondemand` 在 configuration cache 时代的收益存疑, 属复查项).

## 修复方案

各补一行注释: 谁开的, 为什么; 复查后确认已无用的顺手删  
(`android.debug.obsoleteApi` 是把 obsolete API 报错降级为警告的开关,  
删除会让 lint 重新变红, 那时应先清报错再删开关).

其他做法为什么不行: 只删不查, 下次构建红了一遍还不知道为什么;  
只补注释不复查, "是否仍必要" 的问题原样留着.
