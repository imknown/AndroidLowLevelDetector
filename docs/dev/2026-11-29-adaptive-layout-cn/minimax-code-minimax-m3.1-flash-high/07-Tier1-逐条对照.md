# 07 Tier 1 逐条对照

> **状态**: **frozen**. 判据来自官方 Tier 1 的四页体验, 仓库事实来自 02 篇.

## Tier 1 的四页体验

| 体验页 | 准则 | 测试项 |
|---|---|---|
| 折叠屏 | Foldables_Postures, Foldables_Camera, Foldables_Multitasking_Scenarios, Foldables_PiP, Foldables_Multi-Instance | T-Foldables_Postures, T-Foldables_Camera, T-Foldables_PiP, T-Foldables_Attachments, T-Foldables_Multi-Instance |
| 桌面版 | Scrollbar_Display, Hover_Parity, Desktop_Menus, UI_Config, Request_Fullscreen_Mode, Keyboard_Navigation, Keyboard_Parity, Input_Combinations, Triple_Click, Multitasking_Scenarios | 同名的 T- 前缀测试项 |
| 相机与音频 | Camera_Switcher, Audio_Switcher, Audio_Background_Playback | T-Camera_Switcher, T-Audio_Switcher, T-Audio_Background_Playback |
| 触控笔 | Stylus_Draw_Write, Stylus_Drag_Drop, Stylus_Enhanced | T-Stylus_Draw_Write, T-Stylus_Drag_Drop, T-Stylus_Enhanced |

桌面版页的准则按 用户体验, 键盘鼠标触控板, 多任务与多实例 三组排列.  
上表抄的是前两组, 外加多任务组的开头一条. 多任务组后面的条目这次没有逐条抄完,  
要追 Tier 1 时按官方页面的原文补. 核实程度: **已验证**.

## 折叠屏体验页

| 准则 | 仓库事实 | 判定 |
|---|---|---|
| Foldables_Postures | 应用不知道设备的折叠姿态, 没有读 Jetpack WindowManager 的折叠信息 | 不满足, 已验证 |
| Foldables_Camera | 全仓没有相机 | 不适用, 已验证 |
| Foldables_Multitasking_Scenarios | 没有画中画, 不发附件 | 不适用, 已验证 |
| Foldables_PiP | 没有画中画 | 不适用, 已验证 |
| Foldables_Multi-Instance | manifest 用 singleTop, 不挡多实例; 但需求文档 FR-11 写的是单 Activity 单实例 | 与需求冲突, 要负责人定, 已验证 |

## 桌面版体验页

| 准则 | 仓库事实 | 判定 |
|---|---|---|
| Scrollbar_Display | 滚动条有 Normal 模式, 但用的是 nonInteractiveScrollbar, 一直画着, 不是鼠标滚动时才出现 | 部分满足, 已验证 |
| Hover_Parity | 没有悬停态; 应用也没有网页版可对照 | 不满足, 已验证 |
| Desktop_Menus | 应用没有菜单栏与上下文菜单 | 不适用, 已验证 |
| UI_Config | 界面形态不可配置, 列表只有一种呈现 | 不满足, 已验证 |
| Request_Fullscreen_Mode | 没有实现 requestFullScreenMode | 不满足, 已验证 |
| Keyboard_Navigation | 同 Tier 2 那一条 | 假设, 待核对 |
| Keyboard_Parity | 没有快捷键 | 不满足, 已验证 |
| Input_Combinations | 应用没有多选与范围选择 | 不适用, 已验证 |
| Triple_Click | 界面上没有可选中的文本 | 不适用, 已验证 |
| Multitasking_Scenarios | 没有画中画与附件 | 不适用, 已验证 |

## 相机与音频体验页

这一页的三条准则都要相机或麦克风: 相机切换器, 音频切换器, 音频后台播放.  
本仓库没有相机, 没有麦克风, 没有音频播放, 所以这一页整体不适用. 核实程度: **已验证**.

## 触控笔体验页

这一页的三条准则都要在应用里画, 拖, 并感知压力与倾斜.  
本仓库是清单, 没有画布也没有拖放, 所以这一页整体不适用.  
Tier 3 的 Stylus_Basic 只要触控笔当触摸用, 平台默认就有, 那一条已经满足. 核实程度: **已验证**.

## 结论

- Tier 1 里对本仓库有意义的是折叠屏页与桌面版页. 相机音频与触控笔两页整体不适用.
- 折叠屏页: 姿态感知要做 (桌面模式与图书模式), 多实例这一条与 FR-11 冲突, 要负责人定.
- 桌面版页: 滚动条跟随滚动出现, 悬停态, 界面形态可配置, 全屏切换这几条可以跟自适应布局放同一批做.
