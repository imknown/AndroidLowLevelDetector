# 03 Tier 3 逐条对照

> **状态**: **frozen**. 判据来自官方原文, 仓库事实来自 02 篇.

## Tier 3 的十条准则

| 准则 ID | 判据要点 |
|---|---|
| Config_Changes | 铺满显示区, 内容不溢出, 不是信箱模式也不在兼容模式; 旋转, 折叠展开, 窗口缩放后保住滚动位置, 输入文字与键盘状态, 媒体播放位置. |
| Config_Combinations | 组合配置变更也要扛住, 例如先缩放窗口再旋转, 先旋转再折叠展开. |
| Multi-Window_Functionality | 多窗口下完全正常运行, 各种窗口大小, 各种方向, 各种折叠状态都能用. |
| Multi-Resume | 应用不是前台聚焦应用时, 界面与进程继续更新; 摄像头与麦克风这类独占资源要会交还会再拿. |
| Camera_Preview | 相机预览在横竖屏, 折叠展开, 多窗口下比例与朝向正确. |
| Media_Projection | 媒体投影在横竖屏, 折叠展开, 多窗口下比例与朝向正确. |
| Keyboard_Input | 外接键盘能输入文字, 键盘接上或拔下不用重启应用. |
| Mouse_Trackpad_Basic | 点击, 选择, 滚动三类基本交互. |
| Stylus_Basic | 触控笔能选择, 操控, 滚动. 平台默认支持, 不需要额外开发. |
| Stylus_Text_Input | 触控笔能在文本框里输入. 平台默认支持. |

## Tier 3 的十二个测试项

T-Config_Orientation, T-Config_State, T-Config_Combinations,  
T-Multi-Window_Functionality, T-Multi-Window_Focus, T-Multi-Window_Resources,  
T-Camera_Preview, T-Media_Projection, T-Keyboard_Input, T-Mouse_Trackpad_Basic,  
T-Stylus_Basic, T-Stylus_Text_Input.

读官方原文时有一处排版坑: 准则页里 多窗口模式和多项恢复 这一节下面排的表格其实是相机与媒体投影两条准则,  
多窗口功能与多项恢复这两条准则的正文在 tier-3-overview 页. 按标题找会找错地方.

## 四个禁止项

| 禁止项 | 仓库事实 | 判定 |
|---|---|---|
| 在全屏或多窗口时锁定屏幕方向 | manifest 没有 android:screenOrientation, 也没有 android:configChanges | 满足, 已验证 |
| 设置特定应用的宽高比 | manifest 没有 android:maxAspectRatio, 源码里也没有固定宽高 | 满足, 已验证 |
| 限制应用可调整大小性 | manifest 没有 android:resizeableActivity, targetSdk 37 平台默认按可调整大小处理 | 满足, 已验证 |
| 限制相机预览的尺寸或方向 | 全仓没有相机代码与相机权限 | 满足, 已验证 |

## 四个行为项

| 行为项 | 仓库事实 | 判定 |
|---|---|---|
| 铺满可用显示区, 不进信箱模式也不进兼容模式 | 主界面 enableEdgeToEdge 加 Scaffold 的 innerPadding, 内容 fillMaxSize; manifest 没有限制可调整大小与比例的声明 | 大概率满足, 假设, 待真机或模拟器核对 |
| 配置变更时保住状态 | 选中下标 rememberSaveable, 列表 rememberLazyListState, 导航条目 rememberSaveableStateHolder, 对话框开关 rememberSaveable, 检测数据在 ViewModel | 大概率满足, 假设, 待真机或模拟器核对 |
| 支持多窗口与多项恢复 | 单 Activity, 没有相机与麦克风这类独占资源, 没有常驻播放; 应用失去焦点时检测仍在 ViewModel 的协程里跑 | 大概率满足, 假设, 待真机或模拟器核对 |
| 支持外接键盘, 鼠标, 触控板与触控笔 | 没有文本输入框, 所以键盘输入这一半没有对应界面; 设置页有可点击行, 单选行与开关, 列表可滚动, 触控笔与触控走同一套手势 | 大概率满足, 假设, 待接外接键盘与鼠标点一遍 |

## 十二条测试项在本仓库的对应情况

有四条测试项在本仓库是空的, 因为应用里没有对应的功能:  
T-Camera_Preview 与 T-Media_Projection (没有相机与媒体投影),  
T-Multi-Window_Resources (没有摄像头与麦克风),  
T-Keyboard_Input 与 T-Stylus_Text_Input (没有文本输入框).

剩下的测试项要真的动手:  
- T-Config_Orientation: 竖屏, 横屏, 分屏, 桌面窗口缩放, 折叠展开, 确认没有信箱模式, 内容不溢出.
- T-Config_State: 滚动位置在旋转, 折叠展开与窗口缩放后保持不变.
- T-Config_Combinations: 先缩放窗口再旋转, 先旋转再折叠展开.
- T-Multi-Window_Functionality: 分屏与桌面窗口里功能都能用, 各种窗口大小都不坏.
- T-Multi-Window_Focus: 应用切到后台再切回来, 状态与界面正常.
- T-Mouse_Trackpad_Basic: 设置页的单选行与开关能被鼠标点选, 列表能被鼠标滚动.
- T-Stylus_Basic: 触控笔能选中并滚动.

## 结论

静态核对下, 四个禁止项全部满足, 四个行为项大概率满足.  
剩下的验证要在真机或模拟器上跑, 本次会话没有设备可用, 所以四个行为项记为假设.

官方给的测试设备矩阵与核对做法见 05 篇. Tier 2 与 Tier 1 的逐条对照分别见 06 篇与 07 篇.
