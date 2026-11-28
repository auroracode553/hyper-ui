# 组件索引

UpdateDialog 在模态与内嵌场景中均限制窗口安全高度；超长正文在面板中间滚动，页头与操作区固定，状态图标位于标题右侧，预览可切换长更新日志。

菜单、Tooltip 和居中弹窗独立避让窗口安全区；文档预览传递模拟 Insets。Dropdown、Tabs、Toast、LevelCapsule 在无采样场景保留主题底色，详见对应组件页。

Dropdown 的浮层外框与行内留白独立保留；Button、Drawer 与悬浮 TabBar 无有效背景采样时保留主题底色。需要正文模糊时通过 HyperBackdrop 分离正文采样与玻璃前景，详见对应组件页。

Android 窗口统一使用 [全面屏入口](components/tools/hyper-edge-to-edge.md)。HyperThemeConfig.useSystemSafeArea 默认 false，所有组件共用全局策略，IME 输入避让独立保留。

修改组件前必须阅读 [UI 样式与功能实现基线](style-reference.md)，核对已有专用样式、状态归属和平台差异。不得仅因“统一”替换当前布局或操作样式；拿不准时先向使用者确认。

所有组件从 `hyper_ui` 包导入。组件页按用途、交互示例、最小调用、使用约定和公开 API 组织。长签名与辅助配置可以展开查看，五列 Props 表完整保留；手机预览支持切换 320/350/390/430dp 宽度和重置。

维护者编译组件源码或 Preview 时，资源配置与 JVM/Wasm 的并行范围见[预览编译资源](preview-update-workflow.md#编译资源与并行范围)。

HyperList 与 HyperGroupedList 使用整屏视口，顶部控件下方的列表独自滚动；HyperMenuGroup 和 HyperListTile 按内容测量，由预览宿主负责整页滚动。
HyperListTile 预览直接展示条目，不额外套 HyperCard；弹窗只读详情使用 HyperListTile(type = "plain") 的文字插槽，不逐项包装卡片。
手机预览的底部手势条悬浮覆盖在内容上，宿主不预留底部安全区，与 Flutter 参考预览一致。

HyperButton 的默认、filled、icon 统一使用内部共用玻璃样式与按压反馈，默认文字以 15.6sp 完整行框垂直居中，保留 38dp 规格、禁用和加载语义；详见 [HyperButton](components/basic/hyper-button.md)。

## 基础

| 组件 | 用途 |
| --- | --- |
| [HyperText](components/basic/hyper-text.md) | 继承宿主排版，按需观察布局结果 |
| [HyperIcon](components/basic/hyper-icon.md) | 18 / 24 / 32dp 图标与插槽继承 |
| [HyperDivider](components/basic/hyper-divider.md) | 实线、虚线和方向缩进 |
| [HyperButton](components/basic/hyper-button.md) | 默认中性玻璃；type 控制 filled/icon，color/colorStyle 控制配色；完整文字行框居中，禁用态保留单个示例 |

## 表单

[HyperCalendarDay](components/form/hyper-calendar-day.md) 提供通用日期格、角标和轻量条目；[HyperCalendarMonth](components/form/hyper-calendar-month.md) 提供内嵌、紧凑与只读月历，与日期选择器共用实现。

日期格最多保留三行条目，溢出数量单独占最后一行；紧凑留白保留完整文字行高，默认规格按实际文字行高预留条目容量。内嵌月历的 emphasizedDays 允许宿主指定主题色日期。

| 组件 | 用途 |
| --- | --- |
| [HyperTextField](components/form/hyper-text-field.md) | 16dp 圆角矩形的文本、密码和多行输入 |
| [HyperSwitch](components/form/hyper-switch.md) | 52×32dp 开关、28dp 静止玻璃滑块；与 Button 共用玻璃轨道，弹性扩张、速度形变、Ambient 和拖动吸附，plain 标签行不附带卡片 |
| [HyperCheckbox](components/form/hyper-checkbox.md) | 多选；plain 标签行不附带卡片 |
| [HyperRadio](components/form/hyper-radio.md) | 单选；标签行承载点击，展示圆环不叠加触摸留白 |
| [HyperThemeDialog](components/feedback/hyper-theme-dialog.md) | 跟随系统、浅色、深色；36dp 紧凑选项，选择后请求关闭 |
| [HyperSlider](components/form/hyper-slider.md) | 6dp 轨道、20dp 玻璃手柄，连续或分段值调节，按压高光反馈 |
| [HyperDatePicker](components/form/hyper-date-picker.md) | 底部单日期月历、月份选择与年份跳转；默认 1900–2100 年 |

共有组件的当前约定：HyperButton 主体插槽为 content；Checkbox 标签行只展示 21dp 方框；Card 选中边框使用完整强调色；日期格与只读月历共用范围底色；ListTile 尾部间距 8dp；Tabs 重复选中不回调；SlideMenu 携带释放速度吸附；Toast 默认文字操作先关闭再回调。

## 容器

| 组件 | 用途 |
| --- | --- |
| [HyperSafeArea](components/container/hyper-safe-area.md) | 按需顶部／底部保护，竖屏底部统一最小 20dp、嵌套不重复；预览直接作用于手机屏幕边缘 |
| [HyperBackdrop / HyperBackground](components/container/hyper-backdrop.md) | 静态背景与实色内容的覆盖组合 |
| [HyperCard](components/container/hyper-card.md) | 结构化内容容器 |
| [HyperColorPicker](components/container/hyper-color-picker.md) | 连续 HSV 调色板，渐变区与色相条点击／拖动取色 |

## 导航

| 组件 | 用途 |
| --- | --- |
| [HyperScrollGradient](components/navigation/hyper-scroll-gradient.md) | 独立滚动渐变，与 Navbar 共用实现；不采样背景，不增加安全区或栏高 |
| [HyperNavBar](components/navigation/hyper-nav-bar.md) | 库内观察同一主滚动状态，active 停用隐藏或空视口，仅导航读取派生值；背景在状态栏顶部至导航底部内渐隐，不改页面布局 |
| [HyperTabBar](components/navigation/hyper-tab-bar.md) | single 固定直径48dp；悬浮 multiple 默认内容高56dp，保留玻璃与弹簧吸附；传统 multiple 由独立实现按整体最小64dp容纳真实底部系统区，仅图标与文字变色，支持拖动预览、动作及禁用项 |
| [HyperScaffold](components/navigation/hyper-scaffold.md) | 基础页面宿主；实际栏高、正文净空与悬浮操作，不依赖 Material |
| [HyperDrawer](components/navigation/hyper-drawer.md) | 贴边全高模态抽屉；顶部 HyperSafeArea 保护标题和关闭按钮，列表行保留内容留白；支持遮罩、返回键与滑动关闭 |
| [HyperSlideMenu](components/navigation/hyper-slide-menu.md) | 列表项侧滑操作 |
| [HyperTabs](components/navigation/hyper-tabs.md) | 40dp 分段切换，选中底板平移 |
| [HyperFilterBar](components/navigation/hyper-filter-bar.md) | 最小 32dp 的浅底细线分类按钮，支持横向滑动 |

HyperFilterBar 使用独立的 filter-bar 交互预览。组件预览在编译期间显示实时任务、输出与耗时，发布后严格核对组件 ID；缺失或过期时提示更新，不使用其他组件补位。见[预览更新与验收](preview-update-workflow.md)。

## 列表

| 组件 | 用途 |
| --- | --- |
| [HyperList](components/list/hyper-list.md) | 连续数据列表 |
| [HyperGroupedList](components/list/hyper-grouped-list.md) | 分组数据列表，固定 8dp 紧凑分段间距 |
| [HyperMenuGroup](components/list/hyper-menu-group.md) | 菜单和设置入口 |
| [HyperListTile](components/list/hyper-list-tile.md) | 设置行和列表行 |

## 反馈

| 组件 | 用途 |
| --- | --- |
| [HyperEmptyState](components/feedback/hyper-empty-state.md) | 空数据或无结果 |
| [HyperDropdown](components/feedback/hyper-dropdown.md) | 48dp 选择字段，默认文案宽度 160–240dp，选项菜单跟随字段 |
| [HyperToast](components/feedback/hyper-toast.md) | 短暂反馈 |
| [HyperLoading / HyperLoadingType](components/feedback/hyper-loading.md) | 默认随机与十款原生动画，固定 2× 节奏 |
| [HyperProgress](components/feedback/hyper-progress.md) | 线性和圆形进度 |
| [HyperDialog](components/feedback/hyper-dialog.md) | 高遮蔽玻璃面板；全屏遮罩覆盖系统栏，面板独立避让键盘，两侧各 24dp、最大宽 420dp |
| [HyperActionSheet / HyperAction](components/feedback/hyper-action-sheet.md) | 底部自定义内容与操作列表，受控显隐、危险／禁用／选中项与取消操作 |
| [HyperAlertDialog](components/feedback/hyper-alert-dialog.md) | 确认和危险操作 |
| [HyperTooltip](components/feedback/hyper-tooltip.md) | 补充提示 |
| [HyperBattery](components/feedback/hyper-battery.md) | 电量显示 |
| [HyperLevelCapsule](components/feedback/hyper-level-capsule.md) | 等级或数值胶囊 |
| [HyperSpeedPanel](components/feedback/hyper-speed-panel.md) | 播放速度面板 |
| [HyperSpeedScale](components/feedback/hyper-speed-scale.md) | 播放速度刻度 |
| [HyperPopover](components/feedback/hyper-popover.md) | visible / onClose 受控，child 自行触发；默认宽 180dp，width 可显式指定、maxWidth 限制上限；scrollable 可交由有界子列表滚动 |
| [HyperUpdateDialog](components/feedback/hyper-update-dialog.md) | 共用 Dialog 高遮蔽玻璃；420dp 最大宽、20dp 弹层外间距、28dp 圆角、24dp 内容边距；统一更新流程与状态预览 |

统一材质、尺寸和 API 约定见 [样式对照](style-reference.md)。

对应组件的参数命名、回调和默认语义遵循 两端统一 API。点击使用 onPressed，值变更使用 onChanged，关闭使用 onClose；平台布局与宿主差异见组件签名。

维护 UI 库和开发业务页面前，优先阅读[使用规则、全局全面屏与 AGENTS.md 模板](mobile-guidelines.md)和[设计系统基线](style-reference.md)。正文卡片统一无普通描边和双层柔阴影，选中轮廓保留；导航材质仅在状态栏顶部至 Navbar 底部内渐隐。既有悬浮 TabBar 的高度、占位与滚动范围不能因配色或卡片优化改变。

导航滚动监听统一由 HyperNavBarPage.scrollState / HyperNavBarScrollScope 管理，Navbar 自动读取；消费页面不得重复声明导航专用 derivedStateOf、snapshotFlow 或 scrolledUnder 判断。库测量实际导航区高度，顶部净空放进滚动内容；主滚动状态保留在容器，嵌套列表不代替主状态。

## 工具

| 工具 | 用途 |
| --- | --- |
| [检查更新](components/tools/hyper-update.md) | APK 静态 latest.json、系统下载、进度恢复、安装后清理；自动检查默认每小时窗口最多 2 次 |
| [HyperBatteryState](components/tools/hyper-battery-state.md) | Android 电量状态读取 |

全面屏顶部布局：根系统安全区开关不影响顶部操作保护。标准 HyperNavBar 自动处理，自定义固定顶栏使用 Compose 窗口布局；正文首屏净空放在滚动内容内部，背景与滚动视口可覆盖状态栏。

悬浮 TabBar 点击时整栏保持原比例；镜片横向增幅最多 8%，轻微放大与拖动回正仅作用于绘制层，不改变布局。悬浮 TabBar 多项支持2–5项，默认左右外边距为12dp，选中镜片默认可见高 48dp、命中范围覆盖整项；独立入口与导航并排使用 8dp 间距；栏内最多 5 项，栏外最多另放 1 项，分别计数。TabBar 尺寸由库按形态管理：single 独立入口固定直径 48dp，悬浮 multiple 默认内容高56dp，传统 multiple 整体最小64dp并在内部安排真实底部系统区；两者随标签字体按所属规则扩展。并排时在共同 Row 中垂直居中，禁止为等高将 single 改为 56dp，也不在业务层覆写尺寸或缩放。悬浮多项默认顶部视觉间距 8dp、底部视觉间距 20dp；正文采用宿主实测底部净空。


页面数据列表：`HyperList` 与 `HyperGroupedList` 使用无卡片的简约平铺样式，不绘制卡片背景、阴影或分组圆角；保留分隔线与行选中反馈。设置菜单的 `HyperMenuGroup` 和独立 `HyperListTile` 表面规则保持独立。

页面水平外边距由调用方通过 HyperSpacing.PageHorizontal（14dp）统一提供。HyperList、HyperGroupedList 不额外增加页面缩进；独立 plain 与 glass 行保留左右各 14dp 行内留白，复用 MenuGroup 或已有父表面的 plain 行共享父级留白，不重复叠加。组件保留垂直触控留白、内容间距和选中反馈。

共用页面尺寸及交互预览见 [HyperSpacing](components/container/hyper-spacing.md)，包含水平 14dp、首尾 12dp、组间 16dp。

卡片边界：页面外边距与卡片内边距不能互相替代。HyperMenuGroup 为内容提供水平 14dp 内边距；独立 glass 列表行同样保留内部 14dp；plain 行不绘制卡片，使用父页面或父卡片已经提供的留白。

HyperScaffold / HyperNavBarPage 的净空仅用于滚动内容内部，禁止用固定栏高或视口外 padding 截短正文；悬浮 TabBar 覆盖全屏内容。用法见[页面宿主](components/navigation/hyper-scaffold.md)与[业务页面规范](mobile-guidelines.md)。

Checkbox、Radio、DatePicker、Tabs、Drawer、Dropdown、Toast、Progress、LevelCapsule 与 UpdateDialog 按角色复用内部固定玻璃，尺寸与状态归属保持稳定；Tabs 与确定进度采用临界阻尼弹簧，Toast 保留退出绘制。参数与平台回退见各组件页。
