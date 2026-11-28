# UI 样式与功能实现基线

HyperDrawer 内部通过 HyperSafeArea(Top) 保护标题、关闭按钮与正文，不依赖根全面屏开关；背景保持全高。抽屉只标记共用表面，内部 HyperListTile 保留左右各 14dp 行内留白，选中底色继续保留；底部系统区与其他组件的布局规则不随之改变。

Dropdown 浮层的 5dp 外框与选项左右各 14dp 内容留白独立保留。无语义配色的 filled 与 icon 使用同一中性玻璃着色。Button、悬浮 TabBar 与 Drawer 在背景源缺失、脱离布局或着色器不可用时先绘制不透明主题底色，再保留原有着色和高光；有效源继续使用固定模糊。正文采样通过 HyperBackdrop.background 提供，玻璃前景放入 content，禁止录制自身。

两端组件示例统一以本仓库 Kotlin 文档及对应 Compose Preview 为视觉基准；文案、图标、分组、尺寸、间距和状态同步到 Flutter，不用 Flutter 预览反向覆盖本基准。

普通设置菜单统一使用 HyperMenuGroup(title = ...) + HyperListTile 的默认样式；独立文字标题由 HyperText 组合，菜单组标题保持 14sp Bold 排版。页面留白由调用方使用 HyperSpacing（水平 14dp、垂直 12dp、组间 16dp）提供一次。不要另以 HyperCard 包装菜单行、覆写标题字号或手画设置开关；必要业务预览与功能绘制独立保留。

三选项主题弹窗统一使用 HyperThemeDialog：跟随系统、浅色、深色；36dp 最小行高、4dp 垂直内边距、无额外行间距，沿用 21dp 单选圆环。普通 HyperRadio 标签行与设置菜单的默认高度保持独立。

## 全面屏与系统安全区

UpdateDialog 的高度同时服从父级约束和窗口安全高度（系统区、键盘及原有四边 20dp 外间距）。内嵌于无限高度滚动页面时仍限制面板高度，页头与关闭按钮、底部操作固定，仅中间正文滚动；状态图标移至标题右侧，不单独占行；次操作使用 HyperButton 默认形态与通栏布局，不单独覆写样式；面板单独录制背景供内部按钮采样，不跳过面板读取页面或录制按钮自身；短内容按需收缩，不额外占满屏幕。

菜单、Tooltip 和居中面板使用独立窗口安全区，不通过根 useSystemSafeArea 开关判断是否保护交互内容。Tooltip 的翻转、位置和尺寸同时受系统区与键盘约束；Dialog 和 UpdateDialog 只在面板内部避让，遮罩继续覆盖整屏。文档预览统一向独立 Dialog／Popup 注入顶部模拟 Insets，外层视觉 Padding 不能替代窗口数据。

Field／Panel 在缺少有效采样或着色器不可用时先绘制不透明主题底色，再叠加现有着色；Dropdown、Tabs、Toast、LevelCapsule 不直接透出底层文字。有效采样、尺寸、状态色和回调保持原规则。对应预览复用现有柔色／纹理背景切换，分别验证无采样回退和正常采样，不新增控制项。

模态宿主的窗口固定全面屏透明，与根主题的安全区开关独立；遮罩覆盖上下系统栏，禁止为弹窗根画布增加安全区 padding。居中面板在遮罩内部单独避让系统栏与 IME，系统栏图标跟随实际明暗主题。Activity 和 Dialog 共用窗口透明与系统对比度配置，保留 Compose 遮罩令牌和动画。

Android Activity 统一使用 enableHyperEdgeToEdge()，根主题 useSystemSafeArea 默认为 false。HyperTheme.systemSafeAreaInsets 表示根系统安全区策略，默认返回零；Scaffold 不增加根系统安全区，悬浮 TabBar 保留既有策略。传统 TabBar 以最小64dp整体高度安排真实可见底部导航栏／缺口区域，不使用 HyperSafeArea 的固定最小20dp回退；底色贯穿底边，交互行位于整体内部的系统区上方，根开关不改变该规则。Navbar 和自定义固定顶栏独立保护顶部交互区域一次；HyperNavBarPage 将测量净空放进滚动正文，页面背景和滚动视口保持全屏。首末净空必须位于滚动内容内部；禁止固定系统栏/悬浮栏占位、滚动视口外栏高 padding、扣减窗口高度或裁切。底部遮挡量按宿主实测整个栏及边距的高度提供，不以默认栏高或固定 dp 估算。键盘 Insets、业务组件高度和控件本身的间距继续保留。

本文依据当前 library/src/main/java/hyper_ui/ 实现整理，基线日期为 2026-10-21，复用本页已有的样式对照作为持续维护入口。对应 Flutter 仓库为 D:/my_project/flutter_project/flutter-hyper-ui，维护时同时参考其 vitepress/guide/design-system.md；以各端实际源码核对功能，不能把另一端 API 直接当成本端已有实现。

Android 手机端目标为 320–430dp 竖屏；Desktop/Wasm 仅用于文档 Preview。本文记录默认视觉、功能行为和修改边界，完整公开签名与参数表仍见[组件索引](component-index.md)中的各组件页，不用本文替代。

## 修改边界

1. 修改前一起核对本文、目标源码、组件页和 Preview 的实际调用；不能只凭截图推断用途。
2. 已有样式默认保留。用户明确授权的改动按范围执行；用途不明、可能改变布局、点击区、状态或回调的地方，先说明位置、现状、影响与建议，得到用户确认后再改。
3. 不以“统一”为由把所有点击区域改成 HyperButton。输入框操作区、页签、日期格、颜色选项、侧滑操作和倍速刻度有自己的功能与空间约束。
4. controlTrack 是轨道／禁用背景，selection 是选中底板，secondaryText 是次级文字。不能看到灰色就当成按钮多余背景删除。
5. 普通动作复用 HyperButton 的默认样式，不重复手写前景和禁用色；但已有专用 colors、shape、border、padding 或 Modifier 覆盖不能批量删除，先核对保留清单与具体用途。
6. 参考仓库存在差异不等于允许重写 Android。明确要调整对应组件时，同步两端实现、文档与预览；找不到对应组件时说明情况，不为补齐文档自动新增实现。
7. 源码与本文冲突先查原因；不能擅自改源码迎合文档，也不能通过更新文档认可未经授权的变化。用户明确的新要求优先，完成后更新本页。

## 源码与职责

下表源码目录均相对于 library/src/main/java/hyper_ui/；Android 的公开 API 包为 hyper_ui，不按目录名改成多个对外包。

| 位置 | 当前职责与依赖边界 |
| --- | --- |
| theme/HyperStyle.kt | HyperThemeConfig、HyperTheme、HyperColors、HyperTypography、HyperShapes 与局部内容色／排版；统一主题入口 |
| theme/HyperSurfaceTokens.kt | 库内实色表面、边缘、阴影、轨道、选中与遮罩色 |
| core/interaction/ | hyperNoRippleClickable、HyperMotionSpec、hyperOverlayProgress；按压、长按和浮层过渡 |
| core/surface/ | HyperBackdrop、表面绘制、裁切、阴影、深度和共享表面作用域；不读取业务状态 |
| core/text/、core/icon/ | HyperText、HyperIcon、共享 Lucide 轮廓及图标桥接；保留插槽继承规则 |
| components/ | 受控组件及组合；通过参数与回调接入业务，不添加网络、数据库或权限申请 |
| tools/system/ | Android 电池状态读取及生命周期订阅；平台工具与展示组件分开 |
| tools/update/ | 独立 APK 静态索引检查、系统下载、安装与成功后定向清理工具；默认每小时窗口最多自动检查 2 次，失败计次，手动不占额度；不定义业务资源通道，不改变弹窗视觉 |
| preview/src/commonMain/kotlin/hyper_ui/docs/data/ | ComponentDemos 与分组元数据、文档路径、Preview ID |
| preview/src/commonMain/kotlin/hyper_ui/docs/ui/ | 交互示例、手机外框、有限视口及页面级滚动宿主；模拟业务留在示例 |
| vitepress/docs/ | 唯一 Markdown 正文；组件页保留真实签名和完整五列参数表 |

## 主题、材质与交互令牌

Button、悬浮 TabBar、Slider、Switch、Dialog、Checkbox、Radio、DatePicker、Tabs、Drawer、Dropdown、Toast、Progress、LevelCapsule、UpdateDialog 的固定玻璃集中在 core/surface/HyperControlSurface.kt；HyperGlassStyle.kt 管理导航与按钮的内部绘制参数，HyperGlassSource.kt 只录制独立背景，HyperGlassOptics.kt 提供圆角距离场、圆弧折射与七波段色散，Android RuntimeShader 和 Preview Skia 使用同一源码。无需外部玻璃依赖，不恢复主题材质枚举。

固定玻璃按组件用途复用内部 HyperControlSurface，不提供全局材质档位。小型选择标记使用 2dp 模糊、3/4dp 折射；字段与 Tabs 轨道使用 8dp 模糊、8/12dp 折射且无外阴影；进度轨道使用 2dp 模糊、2/3dp 折射且无外阴影；浮层与比例胶囊使用 8dp 模糊、12/18dp 折射、8dp 阴影。日期与更新面板复用 Dialog 的浅/深色 16/8dp 模糊、24/48dp 折射与 16dp 阴影。抽屉只模糊背景，浅/深色 16/8dp；白色底面 alpha 0.85/0.28，不增加圆角、透镜边缘、描边或阴影。默认白色底面、清晰前景与语义状态边界独立绘制；显式颜色和边框保持调用方值。

Dialog 默认底色由白色以浅色 88%、深色 14% 混合到不透明的主题画布色。面板以 88% 底色覆盖已模糊的取样，无法取样时直接绘制不透明底色，避免底层文字透出。日期与更新面板共用这套规则。

确定进度、LevelCapsule 和等宽 Tabs 的位置采用 stiffness=1000、dampingRatio=1、阈值 0.001 的临界阻尼弹簧，快速更新从当前值继续；显示值不反向写入业务状态。Toast 使用 125ms、0.97→1 缩放淡入，关闭时保留绘制直到退出完成，duration=0 不自动关闭。选择颜色与圆环粗细仍为 160ms；日期、抽屉与更新路由沿用既有时长及关闭语义。缺少独立背景源或平台着色器不支持时保留材质底面、轮廓与交互，不宣称已执行完整折射。

悬浮 TabBar 的连续拖动与点击／松手吸附、Slider 的点击／外部值定位使用 stiffness 1000、dampingRatio 1 的临界阻尼弹簧；按下立即显示高光，取消恢复受控值，TabBar 松手才提交。TabBar 点击及切换途中整栏保持原比例；选中镜片按压目标为横向 1.04、纵向 1.08，横纵弹簧 dampingRatio 0.85/0.9、stiffness 400，接近目标后短回弹。按总行程归一化的速度经 0.85/400 弹簧平滑，绝对值除以 10 并限制至 0–1；横向附加最多 3%、纵向压缩最多 1.5%，最终横纵缩放限制为 0.98–1.08/0.98–1.10，左右一致。拖动整栏最多偏移 ±4dp，释放用 1/300 弹簧回正。传统 TabBar 使用独立颜色反馈，不进入本段玻璃、镜片或弹簧链路。动画不改变测量、命中范围和回调时机；镜片默认可见高 48dp，Slider 保持 20dp 滑块且不放大。Dialog 保留现有尺寸、250ms 过渡、遮罩与 IME 链路。

HyperThemeConfig 默认跟随系统亮暗，只提供颜色、排版、形状与系统安全区策略。HyperColors 负责语义色；库内 HyperSurfaceTokens 提供固定实色表面、阴影、轨道、选中与遮罩色，不向调用方暴露材质配置。Color.Unspecified 表示采用默认值，与透明色不同。

| 项目 | 当前默认实现 |
| --- | --- |
| 实色表面 | surface / surfaceStrong / surfaceSubtle 均不透明，无背景模糊 |
| 主题色 | RGBA 8 位通道为 71 / 111 / 232 / 255 |
| success / info / warning / danger | RGB 分别为 34/197/94、59/130/246、245/158/11、239/68/68，均不透明 |
| pageBackground | 亮色 RGB 241/243/247；深色 17/19/24 |
| primaryText | 亮色 RGB 26/29/38；深色 243/244/246 |
| secondaryText | 亮色 RGB 107/114/128；深色 184/192/204 |
| 日期范围底色 | 亮色 RGB 239/246/255；深色 20/37/68，均不透明；普通日期格和只读月历共用 |
| HyperShapes | extraSmall / small / medium / large 圆角 7 / 16 / 24 / 28dp；专用组件可有不同圆角 |
| 按压 | 默认缩放 0.975、透明度 0.92；按下 85ms、恢复 180ms；无水波纹 |
| 状态／选择／菜单／提示／模态／抽屉 | 分别为 160 / 260 / 180 / 125 / 250 / 280ms |
| 曲线 | OverlayCurve 为 CubicBezier(0.23,1,0.32,1)；SelectionCurve 为 CubicBezier(0.77,0,0.175,1) |

hyperNoRippleClickable 在 Initial 指针阶段观察按下，即使位于滚动容器中也立即反馈；业务点击仍由 clickable / combinedClickable 处理。不能仅保留视觉动画而删掉点击、取消和长按生命周期。不要把 Flutter 特有的实现分支写成本端已经具备的机制。

HyperText 的 onTextLayout 默认 null，仅显式观察时创建完整文本布局结果，默认样式与回调时机仍由现有排版和 BasicText 管理。HyperText 独立使用为 14sp、行高 1.4；继承 LocalHyperTextStyle，因此按钮和其他插槽内会使用宿主字号。HyperIcon 继承 LocalHyperIconSize，独立基准为 24dp；显式 Modifier 尺寸也参与约束。不能为了“统一图标”删掉按钮内的局部尺寸。

## 内容卡片与导航维护规则

页面使用 pageBackground，实色卡片使用白色或深色 RGB 27/31/39；不要将画布覆盖成卡片色。HyperCard、HyperMenuGroup、独立卡片形态 HyperListTile、HyperSlideMenu 的内容表面统一复用内部 hyperCardSurface 和 HyperSurfaceDepthRole.ContentCard，普通状态无描边。双层阴影参数与 Flutter 一致：主题 shadow 的 75% alpha、radius 18dp、spread -4dp、向下 4dp；40% alpha、radius 4dp、spread -1dp、向下 1dp。选中态保留完整强调色边框，组内行共享容器和分隔线，不逐行叠加阴影。原有圆角、间距、回调和专用控件样式保留。

浮层仍使用原有 surfaceShadows，按钮、输入、选择控件、提示和导航不批量换成内容卡片。Android 当前没有 HyperCollapse 对应实现，不为本次同步新增组件。

HyperNavBar 与 HyperScrollGradient 只绘制主题画布色的滚动渐变，不调用 Haze / BackdropFilter，不录制或采样正文。160ms easeOutCubic 渐显，渐变在自身底部内结束；standard 保留 44dp 操作行及真实顶部 Insets，simple 仅真实顶部 Insets，不生成标题或操作行。HyperNavBarPage 测量实际导航高度，将净空交给滚动内容。


导航监听统一在 HyperNavBarScrollScope 内派生真实主滚动状态，作用域传递稳定 State，由 Navbar 读取值，不因阈值切换重组整页。active=false 用于隐藏页或主列表被空状态替代的场景；不改滚动位置，恢复后继续读取真实值。HyperScaffold 只补作用域与同一状态绑定，保留原布局；不以 nestedScroll 位移、业务页面布尔缓存或次级视口替代真实状态。默认样式、导航测量、卡片阴影及 TabBar 布局保持原样。

## HyperButton 默认样式与复用规则

源码为 components/button/HyperButton.kt、HyperButtonSurface.kt；仅保留布局、状态与颜色适配，玻璃样式参数和绘制统一复用 core/surface/HyperGlassStyle.kt、HyperControlSurface.kt。

| 项目 | 当前规则 |
| --- | --- |
| type | 省略为默认玻璃；显式值仅 filled、icon |
| colorStyle | primary / success / info / warning / danger；不承担按钮形态含义 |
| color | 优先于 colorStyle；指定色调也会影响描边，不能只看内容色是否相同 |
| 默认玻璃 | 中性半透明底面、primaryText 前景与共用 0.5dp 柔和高光；语义色仅补 0.5dp 色调线框 |
| 默认图标按钮 | 与默认玻璃共用绘制，primaryText 前景；宽高相等 |
| filled | 语义基色 alpha ×0.9 与共用折射、高光、阴影；前景按原亮度规则计算，显式 colors 覆盖原样保留 |
| 禁用 | enabled 为 false 或 onPressed 为空；默认 controlTrack 背景、secondaryText 的 alpha 150/255、divider 的 alpha 110/255 |
| loading | 停止重复点击；图标按钮替换内容，文字按钮保留内容并显示加载；不自动改成禁用颜色 |
| 内容与尺寸 | content 为 RowScope 插槽，继承局部文字／图标大小；默认按内容收缩，Modifier 控制宿主布局 |
| 自定义入口 | colors、border、shape、contentPadding 是当前公开能力；不因整理删除这些参数或替调用方决定布局 |

| 统一规格 | 高度 | 最小文字按钮宽度 | 默认水平内边距 | 字号 | 纯图标 | 标签图标 |
| --- | --- | --- | --- | --- | --- | --- |
| 按钮 | 38dp | 68dp | 14dp | 13sp | 20dp | 17dp |

默认按钮文字以 15.6sp 完整行框居中，LineHeightStyle 为 Alignment.Proportional / Trim.None；单行不裁去首尾行距，避免合并字体的度量造成可见文字偏下。只限定按钮默认文字样式，不改变全局正文排版或自定义插槽对齐。

表中水平内边距为 Defaults 的 contentPadding；非图标按钮当前还会追加 1dp 内容留白，图标按钮忽略文字按钮内边距。圆角为高度的一半。取消／关闭等普通操作沿用默认按钮，主操作按既有用途显式 filled 与 primary，危险操作按既有用途使用 danger；不得批量把业务配色清空。

## 同名组件参数

| 组件 | 参考默认值 | Compose 对应 |
| --- | --- | --- |
| HyperText | 独立使用 14sp，行高 1.4 | 继承局部排版，不提供尺寸档位 |
| HyperIcon | 独立使用 24dp，插槽图标另定 | 继承局部图标尺寸，使用 Lucide 库图标 |
| HyperDivider | 1dp；虚线 4dp + 4dp | type、axis、indent/endIndent/length |
| HyperButton | 高 38dp，radius 19dp | 字号 13sp；标签图标 17dp、纯图标 20dp |
| HyperTextField | 单行与多行均为 radius 16dp 的圆角矩形；字号 16sp；padding 18×9dp | 圆角不随行数或状态变化；1dp 普通轮廓、1.5dp 聚焦；多行纵向 +3dp |
| HyperCheckbox | 44dp 触摸、21dp 方框、radius 7、轮廓 1.5 | nullable 三态、勾 15dp、160ms 状态动画 |
| HyperRadio | 独立交互 44dp 触摸、展示 21dp 圆环、轮廓 1.5 / 6 | 标签行最小 46dp，不叠加触摸留白；160ms 选中颜色和环宽动画 |
| HyperSwitch | 52×32、无边框、内侧偏移 2；静止滑块 28dp、行程 20dp | 主题色/中性玻璃轨道，复用 Button 表面；1.5 倍双轴弹性、速度形变与 Ambient；拖动松手提交 |
| HyperSlider | 44dp 触摸、6dp 轨道、20dp 玻璃滑块，默认无描边 | 默认范围 0..100，showValue=true；按压高光，点击弹簧定位 |
| HyperTabs | radius 18，padding 4、条目 32，总高 40 | 13sp，选中 600、未选中 500，图标 16dp；等宽玻璃底板按临界阻尼弹簧平移 |
| HyperFilterBar | 最小高 32dp，项内边距 12×6dp，项间距 6dp | 浅底与 1dp 弱边线；选中 8% 主题色底、18% 主题色细线与主题色文字；无阴影，横向滚动，13sp 文字随字体缩放自然撑高 |
| HyperTabBar | single 固定直径48；悬浮 multiple 内容高56，顶部间距8、底部间距20；传统 multiple 整体最小64，含真实底部系统区 | 悬浮 single / multiple 图标22 / 23，保留镜片弹簧；传统图标22、标签12sp/1.1/Medium，仅图文变色，交互行最小44并随字体扩展 |
| HyperNavBar | 高 44，水平 padding 16，标题 16/600 | 透明操作层，标题字距 -0.2sp、副标题 11sp、安全区另计 |
| HyperListTile | 最小 46，独立 plain/glass 水平留白 14、复用父表面时 0，垂直 8；外层 glass 仅垂直留白 3 | auto/plain/glass，标题 14/600、说明 12、meta 11，图标块 34 |
| HyperMenuGroup | radius 18，padding 4，分隔缩进 14 | items 入口自动分隔；自由内容入口显式组合分隔 |
| HyperCard | radius 24，padding 12，头/正文/页脚间距 12 | 标题 14/600，副标题 13，selected strong 与强调轮廓 |
| HyperDropdown | 字段 minHeight 48，radius 16，padding 14×11；自动宽度 clamp(最长文案 + 68,160,240) | width 可显式指定，菜单匹配字段实际宽度；radius 18、padding 5、默认最大高 320 |
| HyperPopover | 默认宽 180，width 可显式指定，maxWidth 280 仅作上限；高窗口 40%，padding 14 | 真实锚点、6dp 间距、12dp 安全边距、自动翻转 |
| HyperTooltip | radius 12，padding 10×7，12sp/1.3 | 500ms 悬停/长按；焦点即时；125ms 0.97→1 缩放淡入 |
| HyperDialog | min(maxWidth,实际窗口宽度-48)，maxWidth 420，窗口间距 24，radius 26，padding 18 | 标题 20/600、正文 10、操作区 18、操作间距 8 |
| HyperDrawer | 贴边全高，默认宽 320，窄屏最大窗口宽减 56，正文默认零间距 | 固定模糊玻璃背景，无外侧留白／圆角／描边／卡片阴影；280ms 从面板自身宽度之外平移，遮罩独立淡入 |
| HyperActionSheet | 贴底全宽，圆角 30、内边距 16、最大高为键盘避让后可用高度的 85% | strong 材质，32×4 顶部指示条；250ms 淡入与 24dp 纵向平移；整体滚动，内部避让底部安全区 |
| HyperSlideMenu | 每动作 64，边界阻力 0.32，释放阈值 35% | 0.09s 速度投影、stiffness 470/damping 42 |
| HyperProgress | linear 6dp；circle 64dp、stroke 6dp | showLabel=true；线性动画 1400ms、圆环 1100ms |
| HyperEmptyState | 图标块 56、radius 24、图标 24、padding 20 | 标题 16/600、说明 13/1.45、间距 12/8/12 |
| HyperToast | minWidth 180/maxWidth 420，radius 18，padding 12/10/8/10 | 30dp 图标块、17dp 图标、14sp/500/1.35、默认 2000ms |
| HyperUpdateDialog | maxWidth 420，模态安全区外间距 20，radius 28，padding 24，非错误状态标识块 40、图标 20、环形进度 30 | 标题 24/1.2、说明 14/1.55、进度 28/1.2；其余文字按主题 1.4 行高随字号换算。检查中隐藏版本；错误仅保留原因、重试与关闭 |

HyperGlass 的 DecoratedBox 边框只绘制，不增加布局尺寸。Container 控件按各自固定尺寸和隐式边框内边距处理。普通按压为 0.975 缩放、0.92 透明度，85ms 进入、180ms 恢复，曲线 Cubic(0.23,1,0.32,1)。模态弹窗为 250ms、0.96→1 缩放；锚定浮层为 180ms。基础外观详见 [接入说明](getting-started.md)。

Android 与 Preview 直接引用 com.composables:icons-lucide-cmp:2.2.1 的 Lucide 图标；Flutter 使用 lucide_icons_flutter。选择相同语义图标并保留宿主尺寸与颜色继承，不在项目中复制字体轮廓、SVG 路径或维护图标别名表。

## API 约定

| 组件 | 当前明确入口 |
| --- | --- |
| HyperThemeConfig | 颜色、深浅色、排版、形状与系统安全区；普通表面实色；Button 等指定控件内置固定玻璃 |
| HyperDropdown | options: List&lt;HyperOption&lt;T&gt;&gt;，value，onChanged；临时 expanded 在组件内部 |
| HyperPopover | visible、onClose、child、content；内容贴触发点定位 |
| HyperActionSheet / HyperAction | visible 与 onClose 受控；自定义 content 或 actions / onChanged 二选一；dismissible 只控制遮罩关闭，返回键仍可关闭；操作先关闭再回传，取消仅关闭 |
| HyperTabs | tabs、selectedIndex、onChanged、equalWidth；共享分段表面 |
| HyperTabBar | type=single/multiple、items、selectedIndex、onChanged；单动作角标 badgeCount |
| HyperCheckbox | value: Boolean?、onChanged: (Boolean?)-&gt;Unit、tristate |
| HyperText | 统一规格；局部插槽样式优先 |
| HyperIcon | 统一规格；继承插槽尺寸 |
| HyperSlider | value、onChanged、min=0、max=100、divisions=null、showValue=true；拖动起止回传数值 |
| HyperUpdateDialog | status、release、downloadProgress、progress、mandatory 与操作回调；业务执行由调用方承担 |
| HyperSpeedPanel | value、onChanged、onClose、options、onCustomPressed；leading 等插槽提供图标 |
| HyperSpeedScale | value、options、leading；只展示速度刻度 |

全部公开 API 在 hyper_ui 包；完整签名和参数默认值见 [组件索引](component-index.md)。电量、倍速、颜色选择与懒列表等 Compose 专用组件遵循同一主题与命名约定，具体尺寸见各组件页。

## 文件职责

- theme/HyperSurfaceTokens.kt 统一实色表面，theme/HyperStyle.kt 提供模式、语义色与排版。
- core/interaction/HyperMotionSpec.kt 统一按压、选择和浮层的曲线与时长。
- core/icon/HyperIcon.kt 负责尺寸与颜色继承；组件直接引用 Lucide 库图标，不维护本地图形或转接表。
- core/surface/ 提供实色表面、静态背景与阴影；边框和内容间距分开管理。
- components/menu/HyperMenuSizing.kt 计算默认紧凑文字宽度；components/popup/HyperAnchoredSurface.kt 共用于 Dropdown、Popover，处理实际字段宽度、安全区、键盘和上下翻转。
- components/progress/HyperProgressGlass.kt 提供静态填充光泽与空心轨道形状，由 HyperProgress.kt 组合共用玻璃与数值动画；HyperLevelCapsule.kt 保留独立比例展示。
- components/update/HyperUpdatePresentation.kt 只映射显示数据，HyperUpdateContent.kt 组合正文与操作区，HyperUpdateLayout.kt 共用内嵌面板与模态宿主布局，HyperUpdateDialog.kt 承担受控入口。
- preview/ui/UpdateDialogShowcase.kt 对齐 Flutter 更新流程与状态预览；UpdateDemoController.kt 只持有页面的模拟任务，关闭弹层不会取消下载。
- preview 的 ComponentDemos 聚合各分组元数据，*ComponentShowcases 提供可操作的大小、禁用、选中与进度状态。
- ComponentPreviewViewport 统一有限视口与滚动归属；PageListShowcases 为页面级列表提供剩余高度，PreviewSectionLabel 统一示例分组与操作行。
- component-doc.css 负责文档层级、折叠源码与参数表排版；MarkdownDocument 让桌面 Preview 读取相同 Markdown 并呈现折叠内容。

## 组件功能与状态归属

HyperSwitch 的公开接口和尺寸保持独立：标签行与独立控件共用内部 HyperSwitchControl，点击释放时只提交一次 onChanged。玻璃滑块固定执行按压折射、高光与内阴影，禁用继续使用原有静态配色，自定义轨道与滑块颜色继续生效。两端保留原有约束盒与 28dp 可见圆形。

以下文件均相对于 library/src/main/java/hyper_ui/。尺寸使用前面的对照表；此处补充功能、状态与复用关系，不能据此扩展未公开 API。

### 基础、表单与日历

| 组件与文档 | 实现位置 | 当前功能与边界 |
| --- | --- | --- |
| [HyperText](components/basic/hyper-text.md) | core/text/HyperText.kt | BasicText 包装；默认继承内容色、字体和插槽排版，显式文本参数覆盖；不强制截断所有文字 |
| [HyperIcon](components/basic/hyper-icon.md) | core/icon/HyperIcon.kt | Painter / ImageVector 重载共用绘制入口；default 继承局部大小，不能强制所有图标 24dp |
| [HyperDivider](components/basic/hyper-divider.md) | core/surface/HyperDivider.kt | solid / dashed、水平／垂直、长度与两端缩进；分隔线不等价于按钮边框 |
| [HyperTextField](components/form/hyper-text-field.md) | components/input/ | value 受控，onChanged 为空或 readOnly 时只读；保留 BasicTextField、键盘类型、错误、聚焦、密码切换、清空、maxLength 和字数限制；操作区复用 HyperInputAffix |
| [HyperSwitch / HyperCheckbox / HyperRadio](components/form/hyper-checkbox.md) | components/selection/HyperSelectionControls.kt | value / groupValue 由调用方维护；Checkbox 支持 nullable 三态；plain 标签行承载点击，无卡片外观；Checkbox 尾随方框只占 21dp，无标签仍保留 44dp；基础示例不包 HyperCard |
| [HyperSlider](components/form/hyper-slider.md) | components/progress/HyperSlider.kt | value 受控，默认范围 0–100；divisions 管吸附，showSegmentMarkers / segmentValues 管刻度，二者独立；readOnly 保持正常外观并停止修改，保留起止回调和 RTL |
| [HyperTabs](components/navigation/hyper-tabs.md) | components/menu/HyperTabs.kt | selectedIndex 受控；整组与单项禁用分开；equalWidth 默认 true，共享选中块，非等宽按项目绘制状态；不替换为一排普通按钮 |
| [HyperDatePicker.date](components/form/hyper-date-picker.md) | components/date/HyperDatePicker.kt、HyperDatePickerSheet.kt | Android 日期为 LocalDate；默认 1900-01-01 至 2100-12-31；临时选中在面板内，确定先 onClose，退出完成再 onChanged；取消不提交；当前仅公开单日期入口 |
| [HyperCalendarDay / HyperCalendarItem](components/form/hyper-calendar-day.md) | components/date/HyperCalendarDay.kt | 选中圆、今日描边、范围、相邻及禁用态；辅助字、角标、最多三行条目，溢出数量独占最后一行；minimumHeight 按字体缩放和预留行数计算 |
| [HyperCalendarMonth](components/form/hyper-calendar-month.md) | components/date/HyperCalendar.kt、HyperCalendarMonthContent.kt | Android LocalDate 包装平台无关网格；固定六行七列、默认周一；选中和范围由调用方提供；readOnly 用 Canvas 合并绘制并保留视觉；月历面板另由 HyperCalendarMonth.kt 管理翻月／选月 |
| [HyperColorPicker](components/container/hyper-color-picker.md) | components/panel/HyperColorPicker.kt | value: Color 受控，回调返回 Color；160dp 饱和度／明度渐变区、32dp 色相条、定位环与颜色值；保留 alpha，不自动修改应用主题 |

### 容器、列表与导航

| 组件与文档 | 实现位置 | 当前功能与边界 |
| --- | --- | --- |
| [HyperBackdrop / HyperBackground](components/container/hyper-backdrop.md) | core/surface/HyperBackdrop.kt | 独立背景录制及固定组件玻璃取样，不提供全局材质档位；Preview 静态场景背景不进入正式组件 |
| [HyperCard](components/container/hyper-card.md) | components/panel/HyperCard.kt | title / subtitle / leading / actions / footer / child 插槽；selected 使用较实表面与原始强调色边框，不额外降低边框透明度；显式 border 可覆盖；点击可选 |
| [HyperListTile](components/list/hyper-list-tile.md) | components/list/HyperListTile.kt | auto / plain / glass；根据已有表面作用域决定是否绘制外壳；选中、禁用、尾箭头和分隔线各自处理；图标块为独立视觉，不当成按钮 |
| [HyperMenuGroup](components/list/hyper-menu-group.md) | components/list/HyperMenuGroup.kt | 外层单一表面，条目共享容器；items 入口负责分隔，自由内容入口由调用方组合；不嵌套逐行卡片 |
| [HyperList](components/list/hyper-list.md) | components/list/HyperList.kt | 页面级 LazyColumn；state 可传入，modifier 与 contentModifier 管不同节点，contentPadding 随内容滚动；无卡片表面，默认内边距 0dp，auto 行使用 plain |
| [HyperGroupedList](components/list/hyper-grouped-list.md) | components/list/HyperGroupedList.kt | 分组标题与数据行分别懒加载，调用方给稳定 key；跳过空分组，组间固定 8dp；无卡片平铺行，组件管理组内分割线 |
| [HyperNavBar / HyperNavBarPage](components/navigation/hyper-nav-bar.md) | components/navigation/HyperNavBar.kt、HyperScrollGradient.kt、HyperNavBarScrollScope.kt | standard 的固定 layout 与 custom 插槽校验互斥；安全区位于背景内部，背景从屏幕顶部覆盖状态栏，只有操作行避让；预览注入 52dp 模拟 Insets，导航与正文共用且只计一次；库内观察主滚动状态并驱动背景，页面宿主叠放导航并传递 padding，不自行接管业务路由 |
| [HyperFilterBar](components/navigation/hyper-filter-bar.md) | components/navigation/HyperFilterBar.kt | items / selectedIndex / onChanged 受控；横向滚动与选中项可见性由库管理，重复点击不回调，支持整栏和单项禁用 |
| [HyperTabBar](components/navigation/hyper-tab-bar.md) | components/navigation/HyperTabBar.kt、HyperTraditionalTabBar.kt | 公开入口按 floating 分派；悬浮保留 single / multiple、标签测宽、玻璃镜片与弹簧；传统 multiple 使用独立平直表面和纯图文变色，整体最小64dp容纳真实底部系统区，交互行最小44dp；safeArea 仅控制悬浮；selectedIndex=null 为可重复点击且滑动不提交的动作模式；itemEnabled 控制禁用 |
| [HyperScaffold](components/navigation/hyper-scaffold.md) | components/navigation/HyperScaffold.kt | 使用 Compose 基础布局承载页面、上下栏和悬浮操作；正文消费实际测量净空，不依赖 Material，也不接管业务滚动或导航监听 |
| [HyperSlideMenu](components/navigation/hyper-slide-menu.md) | components/menu/HyperSlideMenu.kt | reveal 为 Closed / Start / End，调用方响应 onRevealChange；内部持有拖动偏移，松手时速度投影与弹簧共用释放速度；操作区填满侧滑空间，危险和自定义色保留；先请求关闭再执行操作 |
| [HyperDrawer](components/navigation/hyper-drawer.md) | components/drawer/HyperDrawer.kt | 独立模态层，open 与 onClose 受控；默认 start，RTL 换边；正文 content、内边距 contentPadding 默认零；安全区／键盘避让在背景内；标题页脚固定；懒列表设 scrollable=false；滑动超过宽度 30% 或速度达 400dp/s 请求关闭，否则 180ms 复位；遮罩、返回键与滑动分别控制 |

### 浮层、反馈与系统工具

| 组件与文档 | 实现位置 | 当前功能与边界 |
| --- | --- | --- |
| [HyperDropdown / HyperOption](components/feedback/hyper-dropdown.md) | components/menu/HyperDropdown.kt | value 受控，expanded 在内部；启用取决于 enabled 与 onChanged；菜单匹配字段最终测量宽度，点选后回调并收起，选项复用 HyperListTile |
| [HyperPopover](components/feedback/hyper-popover.md) | components/popup/HyperPopover.kt、HyperAnchoredSurface.kt | visible 与 onClose 受控，child 提供触发内容；scrollable 默认 true，false 时交由有界子列表滚动；锚点上下翻转、键盘与窗口边界避让；不要改成内部持有业务显示状态 |
| [HyperTooltip](components/feedback/hyper-tooltip.md) | components/feedback/HyperTooltip.kt | 悬停／长按与焦点展示；锚点定位、延迟和退出过渡内部处理，不在调用方再写一份浮层 |
| [HyperDialog](components/feedback/hyper-dialog.md) | components/dialog/HyperDialog.kt、HyperDialogHost.kt | visible 与 onClose 受控；返回键和点击外部关闭分别配置；共享 HyperFloatingPanel，宽高根据实际窗口收敛，保留滚动指示和 actions 插槽 |
| [HyperAlertDialog](components/feedback/hyper-alert-dialog.md) | components/dialog/HyperAlertDialog.kt | 基于 HyperDialog 组合标题、正文与操作插槽；不自动附加业务按钮或提交表单 |
| [HyperToast / hyperToast](components/feedback/hyper-toast.md) | components/feedback/HyperToastSurface.kt、HyperToast.kt | Compose 提示 visible 受控，默认 2000ms 后请求 onClose，duration=0 不自动关闭；actionLabel 与 onAction 同时提供才显示主题色文字操作，先请求关闭再回调；action 插槽优先并自行关闭；Android hyperToast 为原生文本／资源提示 |
| [HyperLoading / HyperLoadingType](components/feedback/hyper-loading.md) | components/loading/HyperLoading.kt、core/loading/ | type 默认 null，实例随机选一款且重组保持稳定；显式 type 固定样式；十款原生平面动画各自固定规格与原始配色，固定 2× 节奏；系统 MotionDurationScale=0 静止 |
| [HyperProgress](components/feedback/hyper-progress.md) | components/progress/HyperProgress.kt、HyperProgressGlass.kt | linear / circular，自绘轨道／圆环；value=null 是不定进度，不伪造百分比；显示文字、尺寸与颜色由现有参数控制 |
| [HyperEmptyState](components/feedback/hyper-empty-state.md) | components/feedback/HyperEmptyState.kt | 图标、标题、说明和 action 插槽；只负责空态展示，不请求业务数据或自动生成重试行为 |
| [HyperLevelCapsule](components/feedback/hyper-level-capsule.md) | components/progress/HyperLevelCapsule.kt | 默认 52×156dp 的竖向比例反馈，progress 收敛至 0–1；保留图标与 label；自身不处理音量／亮度服务或手势 |
| [HyperSpeedPanel / HyperSpeedPanelOverlay](components/feedback/hyper-speed-panel.md) | components/feedback/HyperSpeedPanel.kt 与 Defaults 文件 | value / onChanged / onClose 受控，Overlay 管宿主显隐；默认 0.25–4 倍滑块、0.05 步进、重置 1 倍；预设点、关闭、重置、自定义和插槽是专用布局，不操作播放器 |
| [HyperSpeedScale](components/feedback/hyper-speed-scale.md) | components/feedback/HyperSpeedScale.kt | 只展示速度刻度，默认选项 0.25 / 0.5 / 1 / 1.5 / 2 / 2.5 / 3 / 4；不提供拖拽改速或自定义输入逻辑 |
| [HyperBattery](components/feedback/hyper-battery.md) | components/feedback/HyperBattery.kt | 受控 percentage 与 charging，默认显示百分比；电池主体 38×18dp、端子与充电图标独立绘制；不自动读取系统电量 |
| [HyperBatteryState](components/tools/hyper-battery-state.md) | tools/system/HyperBatteryState.kt | readHyperBatteryState 一次性读取；rememberHyperBatteryState 订阅公开系统广播并在离开 Composition 时注销；使用 applicationContext，未知数据为 Unavailable，不申请权限 |
| [HyperUpdateDialog](components/feedback/hyper-update-dialog.md) | components/update/ | status 与操作回调受控；idle 不显示，强制更新／安装中限制退出；仅展示版本、日志和进度，不执行检查、下载或安装服务 |

HyperUpdateStatus 的值为 idle / checking / available / upToDate / downloadQueued / downloading / readyToInstall / installing / completed / error。HyperUpdateRelease 与 HyperUpdateDownloadProgress 是纯展示模型，总大小未知时保持不定进度；格式化共用 core/HyperTransferFormat.kt。hyperUpdatePresentation 只映射展示，HyperUpdateContent 只组合正文，HyperUpdateLayout 负责共用面板与模态宿主，不合并成业务管理器。

Defaults、Colors 和各 ItemScope 继续各司其职：Defaults 解析默认值，Colors 是显式样式入参，ItemScope 提供当前 selected / enabled 等插槽上下文。不能为减少类型数量把这些公开能力删掉，或把组件内部字段暴露为可变全局状态。

## 专用样式保留清单

下表是当前样式的维护边界，不是待替换清单。除非用户明确要求修改，否则保持现有外观；无法确认用途的覆盖先问，不用“默认样式更统一”代替确认。

| 位置 | 当前专用实现 | 保留原因与修改边界 |
| --- | --- | --- |
| HyperNavBarBackButton / HyperNavBarMoreButton | type=icon，colors 使用 surfaceStrong 背景 | 用于固定导航外观；用户已明确保留对应专用背景，不能批量清空 colors |
| HyperInputAffix | 30dp 点击区、18dp 次级色图标、Tooltip | 输入框内的清空／密码可见性操作；改为 38dp 默认图标按钮会改变尺寸、背景和输入布局 |
| HyperSpeedPanel 的 panelButtonColors | 关闭／重置按钮使用内容色 alpha 0.10 背景，禁用为 0.05；前景随面板配色 | 现有面板专用覆盖；不是已获授权清理的灰底，调整前确认 |
| HyperSpeedPanel 的标签与自定义入口 | 速度标签、预设刻度、提示和插槽单独组合 | 空间、点击及数值输入规则属于倍速面板，不改为一组默认按钮 |
| HyperListTile 的 leading 图标块 | 34dp、圆角 11、强调色浅底 | 列表视觉与按钮交互不同，不因圆角背景删除或替换为按钮 |
| HyperTabs | 共享表面、项目背景、选中状态与项目禁用 | 保留共享 selection 底板，不增加逐项按钮描边 |
| HyperFilterBar | 单项浅底、1dp 弱边线，选中淡主题色，整栏周围透明 | 普通项保持可点击轮廓，不增加阴影、厚重描边或整条底板 |
| HyperTabBar single 与 badgeCount | 固定直径 48dp 自绘入口、22dp 图标及独立计数角标 | 库内管理尺寸、margin 与安全区；与 56dp 按钮组并排时居中，禁止改成等高入口或替换为默认 HyperButton |
| HyperCalendarDay 的选中圆、角标和条目 | 日期专用圆形状态、紧凑文字和溢出行 | 需要保持日期网格与最小行高，不自动换成普通按钮或其他徽标 |
| HyperColorPicker 的连续调色板 | 饱和度／明度渐变、色相条、定位环与只读颜色值 | 颜色渐变属于取色内容；不套用按钮皮肤，不修改主题弹窗 |
| HyperSlideMenu 的操作区 | 全高操作背景、文字／图标和危险色 | 必须填满侧滑宽高；胶囊按钮会改变露出区域与手势目标 |
| Slider、Progress、Switch、Radio、Checkbox | 自绘轨道、滑块、圆环、方框及禁用态 | 灰色有轨道和状态用途，不能全局删除 controlTrack 或次级色 |
| HyperBattery / HyperLevelCapsule / HyperSpeedScale | 电量、比例填充、刻度与端点 | 是数值展示专用绘制，不迁移为按钮或统一胶囊皮肤 |
| HyperDialogHost | Android 弹窗宿主 | 正式库与 Preview 宿主不同，不删除原生窗口适配 |
| Preview 中的显式主题和自定义色 | 用于演示公开 API 与状态 | 核对用途后保留，不与库内部多余覆盖混为一类 |

## 生命周期、平台与两端边界

- 状态归属以源码为准：SlideMenu 的 reveal、Drawer 的 open、Popover 的 visible 由外部控制，Dropdown 的 expanded、日期面板临时选择、按压与拖动过渡由内部维护。不能把全部组件改成同一种状态模型。
- HyperButton 的 loading 与 enabled 不同；Slider 的 readOnly 保持正常配色；月历 readOnly 改为合并绘制；省略回调不一定意味着弱化整个展示。不能统一套透明度或补空回调改变状态。
- HyperButton 的主体插槽统一命名为 content；ListTile 的 leading 与正文间距为 12dp，trailing 与正文间距为 8dp；NavBar 固定类型不接受 subtitle，副标题使用 custom。
- TextField 的 maxLength 与字数统计当前按 UTF-16 单元处理，字素分段对齐为独立专项；Toast 的 duration=0 保留不自动关闭语义。两项为已确认的维护边界，不顺带重构。
- HyperText 未指定 overflow 时，有限 maxLines 默认省略号，否则裁切；显式 overflow 优先。Popover / SlideMenu / Tabs 保留 Compose 受控宿主，对齐共有交互与默认视觉；不为补齐 Flutter 目录自动新增组件或日期时间／区间入口。
- Dropdown 展开后 enabled=false 或 onChanged=null 时自动收起；保留这项 Android 行为，不为对齐 Flutter 当前的展开状态而删除收起逻辑。
- 日期确认先请求关闭，退出完成再提交一次选中值；取消清除待提交结果，不能在每次点击日期时直接提交业务值。
- 浮层关闭回调只是请求修改外部状态；保留退出动画与其所需内容，不在外部 visible=false 时提前移除整棵宿主而跳过当前退出路径。
- HyperDialogHost 禁用平台默认宽度、原生 dim 与窗口动画，由 Compose 内容绘制遮罩和过渡；Preview 使用同包宿主替代 Android 实现，不能把这份替代实现用于 Android 发布物。
- Preview 的 commonMain 复用 library 源码，但在 preview/build.gradle.kts 中排除 Android Toast、电池广播、Dialog 宿主、平台玻璃着色器、LocalDate 日期入口及内嵌月历入口，并用共用内容或模拟替代。不能把 Preview 能运行视为 Android 入口已验证。
- 只记录本端实际能力。Flutter 的 Stepper、Pagination、Uploader 等不能据其文档推断 Android 已经存在；本次基线不新增对应组件。也不能把 Flutter 的自动关闭或动作回调时机直接写进 Android Toast。
- 对应组件的业务参数与默认视觉继续对齐，但 Android 原生日期、Modifier、Composable、窗口与状态宿主差异按本端 API 保留；发现外观差异先列清单，未经授权不顺带修复。

## 视觉核对

两端在相同设备、密度、字号缩放、安全区与字体配置下核对外观。检查浅色和深色、固定组件玻璃、320–430dp 宽度，以及禁用、聚焦、错误、选中、加载、键盘展开、RTL 和长文本。

组件预览使用当前源码生成的产物。修改文档正文只更新文档，组件画面由 Preview 产物提供；核对时确认产物版本与实际组件 ID。维护者手动运行监听构建时，编译期间在手机区域每秒展示真实任务、最新输出与耗时，阶段条不表示百分比；发布和身份核对成功后才显示组件。指定 ID 不存在或产物过期时提示更新，禁止回退到首项或其他组件；失败、停止与心跳中断分别显示。手机外框、尺寸与安全区保持不变。列表应能滚动到最后一项，输入框清空与前后缀可同时使用，完整参数表保持可见。

本文、AGENTS.md、README、文档首读入口和组件索引使用同一份基线链接。后续获授权修改时同步相关组件页和分组 Preview；不得通过仅修改示例掩盖正式组件的变化。只做文档维护时不顺带改组件源码或格式化整个项目；不安装依赖、不自动部署、不生成单元测试或一次性报告。验证结果直接说明，临时产物不进入项目和提交。

## 依赖

使用仓库声明的 Compose foundation/ui/runtime/animation 与 Haze；调用方可选的 Lucide Android 图标资源依赖由使用者准备，版本以构建配置为准。

导航滚动监听统一由 HyperNavBarPage.scrollState / HyperNavBarScrollScope 管理，Navbar 自动读取；消费页面不得重复声明导航专用 derivedStateOf、snapshotFlow 或 scrolledUnder 判断。库测量实际导航区高度，顶部净空放进滚动内容；主滚动状态保留在容器，嵌套列表不代替主状态。

悬浮 TabBar 多项支持 2–5 项，默认左右外边距为12dp，组合入口间距为8dp；镜片可见高度为按钮组内容高度减 8dp，默认 48dp、上下各 4dp，命中范围覆盖整项；栏外最多另放 1 个独立入口，与内部最多 5 项分别计数，不删除导航项。TabBar 尺寸由库按形态管理：`type = "single"` 是固定直径 48dp 的独立圆形动作入口；`type = "multiple"` 的悬浮按钮组默认内容高度56dp，按标签字体在库内扩展；传统 multiple 的独立规格见下段。单独入口必须比按钮组小，禁止为“统一高度”将 single 改成 56dp，也禁止业务页面通过 size、height 或缩放实现 48dp。并排时放在共同 Row 中垂直居中，保留各自默认尺寸；悬浮多项默认顶部视觉间距 8dp、底部视觉间距 20dp。正文采用宿主实测底部净空，不按上述默认尺寸估算占位。

传统 TabBar 由 `HyperTraditionalTabBar.kt` 独立维护选择与动作模式，不复用悬浮组件的玻璃、镜片、高光、选中背景、弹簧、缩放或字重变化。普通图文为 secondaryText，活动项使用 color；图标22dp，标签12sp、行高1.1、Medium。交互行最小高度为 max(44dp, 22dp + 12sp×1.1 + 2dp图文间距 + 6dp顶部内边距)，整体为 max(64dp, 交互行最小高度 + 当前可见底部导航栏／缺口高度)，交互行高度为整体减去真实底部系统区。系统小白条保持正常显示；没有固定20dp回退，不在64dp之外叠加安全高度。按下及按住左右滑动只预览经过项的图文颜色，选择模式松手提交一次 onChanged，取消恢复外部 selectedIndex；动作模式可重复点击，滑动不执行动作；禁用项保持0.4透明度且不提交。

普通控件的按需安全区统一使用 HyperSafeArea（Top / Bottom）：竖屏底部取导航区／缺口与库内最小20dp的最大值，横屏只保留实际系统区，同侧嵌套只消费一次。传统 TabBar 按其独立整体高度规则处理真实底部系统区，不使用该最小20dp回退。根画布保持全面屏，输入法只扩展自身面板底部，不处理宿主 IME Insets；页面不得自行复制安全区高度。

HyperSafeArea Preview 使用整屏手机视口，操作区直接贴屏幕顶部或底部，背景延伸至边缘；不以页面中部的小画框替代窗口。控制项位于中部，方向开关只模拟计算规则，保留手机外框和系统装饰。


页面数据列表：`HyperList` 与 `HyperGroupedList` 使用无卡片的简约平铺样式，不绘制卡片背景、阴影或分组圆角；保留分隔线与行选中反馈。设置菜单的 `HyperMenuGroup` 和独立 `HyperListTile` 表面规则保持独立。

页面水平外边距由调用方通过 HyperSpacing.PageHorizontal（14dp）统一提供。HyperList、HyperGroupedList 不额外增加页面缩进；独立 plain 与 glass 行保留左右各 14dp 行内留白，复用 MenuGroup 或已有父表面的 plain 行共享父级留白，不重复叠加。组件保留垂直触控留白、内容间距和选中反馈。

卡片边界：页面外边距与卡片内边距不能互相替代。HyperMenuGroup 为内容提供水平 14dp 内边距；独立 glass 列表行同样保留内部 14dp；plain 行不绘制卡片，使用父页面或父卡片已经提供的留白。

悬浮 TabBar 的容器模糊为8dp、边缘/位移 24/24dp；选中镜片在按压时由 0 过渡至边缘/位移 10/14dp，并合成主题色标签。Switch 为 8→0dp 模糊、边缘/位移 5/10dp，Slider 为 8→0dp 模糊、10/14dp。Dialog 浅/深色模糊 16/8dp、边缘/位移 24/48dp。所有参数为绘制参数，不改变原有尺寸、位置、点击区和回调。
