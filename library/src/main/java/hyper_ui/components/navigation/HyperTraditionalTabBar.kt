/** 传统导航的独立布局与纯颜色手势反馈，由 HyperTabBar 的非悬浮入口调用。 */
package hyper_ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun <T> HyperTraditionalTabBar(
    items: List<T>,
    onChanged: (Int) -> Unit,
    selectedIndex: Int?,
    modifier: Modifier,
    margin: PaddingValues,
    color: Color,
    itemEnabled: (T) -> Boolean,
    itemContent: @Composable HyperTabBarItemScope.(T) -> Unit,
) {
    val density = LocalDensity.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val bottom = with(density) { hyperWindowSafeAreaInsets().getBottom(this).toDp() }
    val topPadding = 6.dp
    val minimumContentHeight = maxOf(44.dp, with(density) { 12.sp.toDp() } * 1.1f + 24.dp + topPadding)
    val totalHeight = maxOf(HyperTabBarDefaults.TraditionalHeight, minimumContentHeight + bottom)
    val contentHeight = totalHeight - bottom
    var previewIndex by remember(items, selectedIndex == null) { mutableStateOf<Int?>(null) }
    val currentSelection by rememberUpdatedState(selectedIndex)
    val currentOnChanged by rememberUpdatedState(onChanged)
    val currentItemEnabled by rememberUpdatedState(itemEnabled)
    val visualSelection = previewIndex ?: selectedIndex
    val labelStyle = TextStyle(fontSize = 12.sp, lineHeight = 13.2.sp,
        fontWeight = FontWeight.Medium, fontFamily = HyperTheme.typography.bodyMedium.fontFamily)
    val divider = HyperColors.divider

    // 背景与操作行属于同一个整体；系统手势条由系统覆盖绘制，不另建安全区占位。
    Box(modifier.padding(margin).fillMaxWidth().height(totalHeight)
        .background(HyperColors.pageBackground)
        .drawBehind { drawLine(divider, Offset.Zero, Offset(size.width, 0f), 1.dp.toPx()) }) {
        Row(Modifier.fillMaxWidth().height(contentHeight)
            .pointerInput(items, rtl, selectedIndex == null) {
                fun itemAt(position: Offset): Int? {
                    if (position.x < 0f || position.x >= size.width ||
                        position.y < 0f || position.y >= size.height) return null
                    val visual = (position.x * items.size / size.width).toInt()
                    val logical = if (rtl) items.lastIndex - visual else visual
                    return logical.takeIf { currentItemEnabled(items[it]) }
                }
                try {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val startIndex = itemAt(down.position)
                        if (startIndex != null) {
                            previewIndex = startIndex
                            var moved = false
                            down.consume()
                            try {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val pointer = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (pointer.isConsumed || event.changes.any { it.id != down.id && it.pressed }) break
                                    moved = moved || (pointer.position - down.position).getDistance() > viewConfiguration.touchSlop
                                    val target = itemAt(pointer.position)
                                    previewIndex = target
                                    pointer.consume()
                                    if (!pointer.pressed) {
                                        // 选择模式只在松手提交；动作模式不将滑动转换成业务操作。
                                        if (target != null && (currentSelection != null || !moved && target == startIndex) &&
                                            target != currentSelection) currentOnChanged(target)
                                        break
                                    }
                                }
                            } finally {
                                previewIndex = null
                            }
                        }
                    }
                } finally {
                    previewIndex = null
                }
            }.padding(top = topPadding)) {
            items.forEachIndexed { index, item ->
                val active = index == visualSelection
                Box(Modifier.weight(1f).fillMaxHeight().alpha(if (itemEnabled(item)) 1f else 0.4f),
                    contentAlignment = Alignment.Center) {
                    CompositionLocalProvider(
                        LocalHyperContentColor provides if (active) color else HyperColors.secondaryText,
                        LocalHyperTextStyle provides labelStyle,
                        LocalHyperIconSize provides 22.dp,
                    ) { HyperTabBarItemScope(active).itemContent(item) }
                }
            }
        }
    }
}
