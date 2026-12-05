# 06 Tier 2 逐条对照

> **状态**: **frozen**. 判据来自官方 Tier 2 准则页, 仓库事实来自 02 篇.

## Tier 2 的十二条准则

| 准则 ID | 判据要点 |
|---|---|
| Responsive_adaptive_layouts | 按窗口大小类别做响应式布局: 前缘导航边栏在大窗口展开成完整导航面板, 网格列数随窗口变化, 大屏文字分栏, 桌面尺寸下尾部面板默认打开; 适合时用多窗格布局. |
| UI_Secondary_Elements | 模态与次要元素在大屏上的排版: 底部动作条不全宽, 按钮不全宽, 文本框与方框不拉伸, 小菜单不遮满屏, 上下文菜单贴着选中项, 侧边导航栏取代底部导航栏, 抽屉改成展开式导航边栏, 图片分辨率正确不拉伸. |
| Touch_Targets | 触摸目标至少 48dp. |
| Drawable_Focus | 可交互的自绘图形要有焦点态与明显的焦点指示. |
| Keyboard_Navigation | 主任务流程支持 Tab 与方向键导航. |
| Keyboard_Shortcuts | 常用操作有快捷键: 选择, 剪切, 复制, 粘贴, 撤销, 重做. |
| Keyboard_Media_Playback | 键盘能控制媒体播放, 例如空格播放暂停. |
| Keyboard_Send | 通信类应用的 Enter 键执行发送. |
| Keyboard_Exit | Esc 执行退出动作: 关掉模态与对话框, 取消编辑, 退出全屏. |
| Context_Menus | 鼠标与触控板的次键能打开上下文菜单. |
| Content_Zoom | Ctrl 加滚轮, 或触控板捏合, 能缩放内容. |
| Hover_States | 可交互元素有悬停态. |

## Tier 2 的十一个测试项

T-Layout_Flow, T-Touch_Targets, T-Drawable_Focus, T-Keyboard_Navigation,  
T-Keyboard_Shortcuts, T-Keyboard_Media_Playback, T-Keyboard_Send, T-Keyboard_Exit,  
Context_Menus 的测试行, T-Content_Zoom, T-Hover_States.

## 逐条对照

| 准则 | 仓库事实 | 判定 |
|---|---|---|
| Responsive_adaptive_layouts | 外壳是固定底部导航栏的单一手机布局, 没有窗口大小类别, 没有导航边栏, 没有多窗格, 对应 issue #39 | 不满足, 已验证 |
| UI_Secondary_Elements | 对话框用 Material3 的默认宽度, 取消按钮是 TextButton, 都不全宽; 没有底部动作条与抽屉; 但列表卡片里的文字在大屏上整宽铺开, 没有分栏 | 部分满足, 已验证 |
| Touch_Targets | 卡片整块可点, 高度远大于 48dp; 设置页用 ListItem 与 toggleable 行, 都是 Material3 的默认尺寸 | 满足, 已验证 (静态), 建议再跑一遍无障碍扫描器 |
| Drawable_Focus | 自绘图形只有导航图标, contentDescription 为 null, 不可交互 | 本仓库没有对应物, 已验证 |
| Keyboard_Navigation | Compose 有默认的焦点遍历, 仓库里没有自定义焦点指示 | 大概率满足, 假设, 待外接键盘点一遍 |
| Keyboard_Shortcuts | 应用不导出也不整份复制 (NG1), 界面上没有可选择的文本 | 多数不适用, 已验证 |
| Keyboard_Media_Playback | 应用没有媒体播放 | 不适用, 已验证 |
| Keyboard_Send | 应用没有文本框 | 不适用, 已验证 |
| Keyboard_Exit | 对话框是 Material3 的 AlertDialog, 有取消按钮 | 大概率满足, 假设, 待外接键盘点一遍 |
| Context_Menus | 应用没有上下文菜单 | 不适用, 已验证 |
| Content_Zoom | 仓库里没有缩放实现 | 不满足, 已验证 |
| Hover_States | 仓库里没有 hoverable 与悬停指示代码; Material3 的默认涟漪不画悬停态 | 不满足, 已验证 (仓库侧), 假设 (平台侧) |

## 结论

Tier 2 不满足. 十二条准则里有四条落在这四件事上:  
1. 响应式布局: 就是 issue #39 与 NFR-8, 按窗口大小类别分档, 中等与展开宽度换成导航边栏.
1. 悬停态与焦点指示: 键鼠用户看不出自己在哪.
1. 内容缩放: 纯文本清单, 让 Ctrl 加滚轮与触控板捏合能放大文字.
1. 键盘快捷键: 常用操作给快捷键.

十二条准则都要满足才算 Tier 2, 不满足就不能算. 按对本仓库的价值排, 响应式布局与悬停焦点这两件最该做,  
缩放与快捷键对一个清单工具的收益小, 可以排在后面.
