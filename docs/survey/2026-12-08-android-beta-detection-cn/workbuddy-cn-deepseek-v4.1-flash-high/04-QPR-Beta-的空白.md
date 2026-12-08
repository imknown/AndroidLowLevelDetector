# 04-QPR-Beta-的空白

> **状态**: **frozen**. 这一篇记 QPR Beta 这一块的未知与依据.

## 构建脚本的硬逻辑

`platform/build/core/version_util.mk` 第 133 到 134 行:

```make
ifeq (REL,$(PLATFORM_VERSION_CODENAME))
  PLATFORM_PREVIEW_SDK_VERSION := 0
```

代号是 `REL` 时直接赋 0, 后面的 else 分支根本不进. 也就是说, 只要代号是 `REL`, 不管构建是不是 Beta, 读出来都是 0.

## QPR 为什么不换代号

QPR 是已发布平台的季度更新, 版本号仍是同一个大版本, 代号沿用 `REL`. 若这条成立, QPR Beta 的 `PREVIEW_SDK_INT` 就是 0, 和 QPR 稳定版读出来一样.

## 剩下的判据

| 判据 | 能不能区分 QPR Beta 与稳定版 |
|---|---|
| `PREVIEW_SDK_INT` | 很可能不能, 见上 |
| `CODENAME` | 不能, 两者都是 `REL` |
| `SDK_INT_FULL` | 不能, 两者 minor 相同 |
| `Build.FINGERPRINT` | 没有稳定契约, 不该当判据 |
| `Build.ID` | 同上 |

## 建议的处置

- 先按 `PREVIEW_SDK_INT != 0` 试, 拿到 QPR Beta 设备或模拟器就实测一次.
- 实测为 0 时, UI 上不要声称能区分 QPR Beta, 只显示 minor 版本 (例如 "17 QPR2").
- 真要做到区分, 得另找判据, 那就是下一期调查的事.

**核实程度**: 不确定. 依据是构建脚本的强制分支加"QPR 不换代号"这个前提, 两者都没有实测过.
