package net.imknown.android.forefrontinfo.ui.base.list

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.Configuration
import android.graphics.Rect
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isFinite
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlin.math.roundToInt
import kotlinx.collections.immutable.persistentListOf
import net.imknown.android.forefrontinfo.R
import net.imknown.android.forefrontinfo.ui.base.adaptive.currentAppWindowLayout
import net.imknown.android.forefrontinfo.ui.base.adaptive.interactionStates
import net.imknown.android.forefrontinfo.ui.theme.AppTheme
import net.imknown.android.forefrontinfo.ui.theme.LocalExtendedColors
import net.imknown.android.forefrontinfo.ui.theme.StatusColor
import net.imknown.android.forefrontinfo.ui.theme.of

/** Size of the status color dot. Legacy XML used 16sp so it scales with font size; Compose sizes only accept dp, hence the runtime conversion. */
private val MyModelColorDotSize = 16.sp

// Mirrors material3's internal MenuVerticalMargin (48.dp): a DropdownMenu below-anchor candidate
// only fits when its top and bottom stay that far inside the window.
private val DropdownMenuVerticalMargin = 48.dp

// Plain holder written on every layout pass; only menu-open state copies it into snapshot state,
// so scrolling a closed card never triggers recomposition.
private class MenuAnchorBottom(var px: Int = 0)

@Composable
fun MyModelCard(
    model: MyModel,
    modifier: Modifier = Modifier,
    previewMenuExpanded: Boolean = false,
) {
    val shape = CardDefaults.shape
    val interactionSource = remember { MutableInteractionSource() }
    val titleText = model.title.asText()
    val context = LocalContext.current
    val clipboardLabel = stringResource(R.string.app_name)
    val copyLabel = stringResource(R.string.action_copy)
    val copyText = ModelClipboard.formatText(titleText, model.detail)
    // Copy menu anchored to the card: a mouse right button or trackpad secondary button press opens
    // it at the pointer position in card coordinates, and a touch or stylus long press opens it at
    // the down position. The menu has the copy item only.
    var menuExpanded by remember { mutableStateOf(previewMenuExpanded) }
    var menuOffset by remember { mutableStateOf(DpOffset.Zero) }
    var restoreFocusAfterMenu by remember { mutableStateOf(false) }
    val cardFocusRequester = remember { FocusRequester() }
    val cardFocused = interactionSource.collectIsFocusedAsState()
    val anchorBottom = remember { MenuAnchorBottom() }
    var menuAnchorBottomPx by remember { mutableIntStateOf(0) }
    val openMenuAt: (DpOffset) -> Unit = { offset ->
        // A second entry while the menu is already open must not overwrite the pointer offset or
        // the focus restore state captured when it opened.
        if (!menuExpanded) {
            menuOffset = offset
            menuAnchorBottomPx = anchorBottom.px
            // Only a card that held keyboard focus when the menu opened gets focus back on close;
            // an outside tap on an unfocused card must not leave a focus outline on it.
            restoreFocusAfterMenu = cardFocused.value
            menuExpanded = true
        }
    }
    // The menu popup is a separate focusable window: while it is open the main window loses focus
    // and Compose clears the card's focus. Once the menu is dismissed and the window has focus
    // back, focus returns to the card that held it before the menu opened (Esc closes the menu
    // back onto that card).
    val view = LocalView.current
    val windowFocused = LocalWindowInfo.current.isWindowFocused
    val layoutDirection = LocalLayoutDirection.current
    var menuHeightPx by remember { mutableIntStateOf(0) }
    val containerHeightPx = LocalWindowInfo.current.containerSize.height
    val density = LocalDensity.current
    val menuVerticalMarginPx = with(density) { DropdownMenuVerticalMargin.roundToPx() }
    // Keep the below-anchor candidate usable when the pointer is near the window top or bottom
    // edge: without this clamp the library rejects it and moves the menu above the whole card.
    // DropdownMenu sizes its window from View.getWindowVisibleDisplayFrame, so measure the same
    // frame instead of the full container height to satisfy the library's fit check.
    val shownMenuOffset = remember(
        menuOffset,
        menuAnchorBottomPx,
        menuHeightPx,
        containerHeightPx,
        menuVerticalMarginPx,
    ) {
        if (menuHeightPx <= 0) {
            menuOffset
        } else {
            val visibleFrame = Rect()
            view.getWindowVisibleDisplayFrame(visibleFrame)
            val windowHeightPx = visibleFrame.height().takeIf { it > 0 } ?: containerHeightPx
            val availableHeightPx = windowHeightPx - 2 * menuVerticalMarginPx
            if (windowHeightPx <= 0 || menuHeightPx >= availableHeightPx) {
                menuOffset
            } else {
                val desiredTopPx = menuAnchorBottomPx + with(density) { menuOffset.y.roundToPx() }
                val maxTopPx = windowHeightPx - menuVerticalMarginPx - menuHeightPx - 1
                val clampedTopPx = desiredTopPx.coerceIn(menuVerticalMarginPx, maxTopPx)
                DpOffset(menuOffset.x, with(density) { (clampedTopPx - menuAnchorBottomPx).toDp() })
            }
        }
    }
    LaunchedEffect(menuExpanded, windowFocused) {
        if (!menuExpanded && restoreFocusAfterMenu && windowFocused) {
            restoreFocusAfterMenu = false
            if (!cardFocusRequester.requestFocus()) {
                // In touch mode the popup window took the View focus and a plain requestFocus is
                // rejected; requestFocusFromTouch hands the View focus back so the card can take it.
                view.requestFocusFromTouch()
                cardFocusRequester.requestFocus()
            }
        }
    }
    // Whole card is the popup anchor: the Box wraps the Card with the same bounds.
    Box(
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(cardFocusRequester)
            .onGloballyPositioned { coordinates ->
                val bottomPx = coordinates.positionInWindow().y.roundToInt() + coordinates.size.height
                anchorBottom.px = bottomPx
                if (menuExpanded) {
                    menuAnchorBottomPx = bottomPx
                }
            },
    ) {
        Card(
            // Legacy MaterialCardView was clickable + focusable with no click listener = ripple-only
            // feedback; the onClick overload is the Compose way to get that ripple back.
            // Known accepted caveat (owner call 2026-09-22): the empty onClick also makes
            // TalkBack announce "double-tap to activate" while nothing happens. Ripple is kept on
            // purpose; row expansion stays out of scope, and clickable=false / clearAndSetSemantics {}
            // is the way to drop the semantics later if the trade-off is revisited.
            onClick = {},
            interactionSource = interactionSource,
            shape = shape,
            modifier = Modifier
                .fillMaxWidth()
                // D8: 2dp primary outline on focus; hover state layer comes from the Card ripple.
                .interactionStates(interactionSource, shape)
                // Animates the card's own height when its content changes (e.g. detail text gains a
                // line). Legacy RecyclerView's DefaultItemAnimator animated these changes; LazyColumn
                // animates only item placement, so the size change must be animated here.
                .animateContentSize()
                // Accessibility long-click action: TalkBack has no pointer when invoking the action,
                // so it opens the same menu at the card anchor. TalkBack's double-tap-and-hold
                // gesture may instead arrive as a pointer long press at the touch point.
                .semantics {
                    onLongClick(label = copyLabel) {
                        openMenuAt(DpOffset.Zero)
                        true
                    }
                }
                // Watches pointer events without consuming primary or touch moves, so the Card
                // ripple and click stay untouched. A secondary button press consumes its press so
                // the library clickable does not treat it as a click, then opens the menu at the
                // pointer; a touch or stylus press held still for the long-press timeout opens it
                // at the down point too, and lifting early, moving past touch slop or a second
                // finger landing cancels that watch (so scrolling and multi-touch never open the
                // menu). Mouse main-button presses are ignored so they can start a list drag.
                // DropdownMenu anchors below the card and mirrors offset.x in RTL, so the pointer
                // y subtracts the card height and in RTL x is measured from the physical right
                // edge to land the menu start edge on the pointer; the vertical offset is clamped
                // against the measured menu height so the below-card candidate stays usable near
                // the window vertical margins, and the library still adjusts horizontal edges.
                .pointerInput(layoutDirection) {
                    awaitPointerEventScope {
                        fun menuOffsetFor(position: Offset): DpOffset {
                            val x = if (layoutDirection == LayoutDirection.Rtl) {
                                size.width - position.x
                            } else {
                                position.x
                            }
                            return DpOffset(x.toDp(), position.y.toDp() - size.height.toDp())
                        }

                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                                event.changes.firstOrNull()?.let { change ->
                                    change.consume()
                                    openMenuAt(menuOffsetFor(change.position))
                                }
                                continue
                            }
                            val down = event.changes.firstOrNull {
                                it.changedToDownIgnoreConsumed() && it.type != PointerType.Mouse
                            } ?: continue
                            val releasedOrMoved = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                                var holding = true
                                while (holding) {
                                    val next = awaitPointerEvent(PointerEventPass.Initial)
                                    val change = next.changes.firstOrNull { it.id == down.id }
                                    holding = change != null && change.pressed &&
                                        next.changes.count { it.pressed } == 1 &&
                                        (change.position - down.position).getDistance() <= viewConfiguration.touchSlop
                                }
                                false
                            }
                            if (releasedOrMoved == null) {
                                openMenuAt(menuOffsetFor(down.position))
                            }
                        }
                    }
                },
            // Legacy Widget.Material3.CardView.Filled has no shadow; Compose Card defaults to 1dp, so zero it out.
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            // surfaceBright sits one step above surfaceContainer in both schemes, so the card reads as the
            // lighter layer under either theme; that pair is what the system Expressive apps use
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceBright,
            ),
        ) {
            Column(
                modifier = Modifier.padding(dimensionResource(R.dimen.item_card_padding))
            ) {
                Box { // title fills the width, dot overlays the top-end corner
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    // Conditional composition: with no color the dot is simply not composed (vs. composing-then-hiding).
                    // The dot carries no text of its own, so the description is what TalkBack reads for
                    // the row's conclusion (FR-15's three bands).
                    val dotDescription = statusDotDescription(model.color)
                    if (dotDescription != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                // sp to dp so the dot still scales with the user's font size
                                .size(with(LocalDensity.current) { MyModelColorDotSize.toDp() })
                                // clip before background, or the color overflows the circle
                                .clip(CircleShape)
                                .background(LocalExtendedColors.current.of(model.color))
                                .semantics { contentDescription = dotDescription },
                        )
                    }
                }

                Text(
                    text = model.detail,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = {
                menuExpanded = false
            },
            modifier = Modifier.onSizeChanged { menuHeightPx = it.height },
            offset = shownMenuOffset,
        ) {
            DropdownMenuItem(
                text = { Text(text = copyLabel) },
                onClick = {
                    menuExpanded = false
                    copyModelText(context, clipboardLabel, copyText)
                },
            )
        }
    }
}

// Copies one card's formatted title and content as plain text through the platform clipboard; the
// label is the app name. Android 13 and newer shows the system clipboard preview on its own.
internal fun copyModelText(context: Context, label: String, text: String) {
    val clipboardManager = ContextCompat.getSystemService(context, ClipboardManager::class.java) ?: return
    clipboardManager.setPrimaryClip(ClipData.newPlainText(label, text))
}

/** Resolves the sealed [MyModelTitle]: resource ids via stringResource (cached), raw text as-is. */
@Composable
@ReadOnlyComposable
fun MyModelTitle.asText(): String = when (this) {
    is MyModelTitle.Res -> stringResource(id)
    is MyModelTitle.Raw -> text
}

/**
 * TalkBack text for the status dot: FR-15's three bands, one word each. NONE returns null because
 * a row without a dot has nothing to announce.
 */
@Composable
@ReadOnlyComposable
private fun statusDotDescription(color: StatusColor): String? = when (color) {
    StatusColor.NO_PROBLEM -> stringResource(R.string.status_dot_good)
    StatusColor.WARNING -> stringResource(R.string.status_dot_fair)
    StatusColor.CRITICAL -> stringResource(R.string.status_dot_poor)
    StatusColor.NONE -> null
}

// Sample data shared by the @Previews in this package (internal: visible module-wide,
// also used by the MyModelListScreen preview)
internal val previewModels = persistentListOf(
    MyModel(MyModelTitle.Raw("SELinux"), "Enforcing", color = StatusColor.NO_PROBLEM),
    MyModel(MyModelTitle.Raw("A/B partitions"), "A only", color = StatusColor.CRITICAL),
    MyModel(MyModelTitle.Raw("General entry"), "No status color dot"),
)

@Preview(name = "Compact", widthDp = 360, heightDp = 640, showBackground = true)
@Preview(name = "Compact Dark", widthDp = 360, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "Medium", widthDp = 802, heightDp = 640, showBackground = true)
@Preview(name = "Medium Dark", widthDp = 802, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "Expanded", widthDp = 1280, heightDp = 800, showBackground = true)
@Preview(name = "Expanded Dark", widthDp = 1280, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun MyModelCardPreview() {
    AppTheme {
        // A card always sits in a waterfall cell, so the standalone preview caps the card at the
        // same cell width the list waterfall gives it at this preview width: the D2 content cap split
        // across the current column count, with 12dp design padding on both edges and between cells.
        val layout = currentAppWindowLayout()
        val spacing = dimensionResource(R.dimen.item_divider_space_horizontal)
        val containerWidth = with(LocalDensity.current) {
            LocalWindowInfo.current.containerSize.width.toDp()
        }
        val contentWidth = if (layout.listMaxWidth.isFinite) {
            minOf(containerWidth, layout.listMaxWidth)
        } else {
            containerWidth
        }
        val cardMaxWidth = ((contentWidth - spacing * (layout.listColumnCount + 1)) / layout.listColumnCount)
            .coerceAtLeast(0.dp)
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier.widthIn(max = cardMaxWidth),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                previewModels.forEach { MyModelCard(it) }
            }
        }
    }
}

@Preview(name = "Compact Menu Open", widthDp = 360, heightDp = 640, showBackground = true)
@Preview(name = "Compact Menu Open Dark", widthDp = 360, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun MyModelCardMenuOpenPreview() {
    AppTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            MyModelCard(model = previewModels.first(), previewMenuExpanded = true)
        }
    }
}
