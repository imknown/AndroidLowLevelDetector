package net.imknown.android.forefrontinfo.ui.base.list

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.nonInteractiveScrollbar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.isFinite
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import net.imknown.android.forefrontinfo.R
import net.imknown.android.forefrontinfo.base.ScrollBarMode
import net.imknown.android.forefrontinfo.ui.base.adaptive.currentAppWindowLayout
import net.imknown.android.forefrontinfo.ui.theme.AppTheme

// The scroll bar mode reaches this screen as a per-flow CompositionLocal (same form as
// Theme.kt's LocalThemeMode, and the reason for the subtype annotation lives there too): the
// default is a constant None flow, matching the constant the existing previews pass;
// MainActivity provides the store's flow once at the setContent root.
val LocalScrollBarMode: ProvidableCompositionLocal<StateFlow<ScrollBarMode>> =
    staticCompositionLocalOf { MutableStateFlow(ScrollBarMode.None) }

// The shell hands the padding of its content slot (top bar, bottom bar, system bars) to the pages
// as data, same form as LocalScrollBarMode above. A page folds it into its scroll container's
// contentPadding, so the content scrolls behind the bars and the system bars instead of being
// clipped to a padded viewport. The pages are built above the shell (the Navigation 3 entries are
// composed before AppRootShell), so a CompositionLocal is the only road down into them.
// The default is zero padding: previews and a host without the shell draw edge to edge.
val LocalShellContentPadding: ProvidableCompositionLocal<PaddingValues> =
    staticCompositionLocalOf { PaddingValues() }

// Lets the shell scroll the list of the page on screen in step with the top bar's own animation
// (the snap after the finger lifts). A page registers its scroll state (LazyStaggeredGridState or
// LazyListState) here while composed and clears it on dispose. Passing this down as a parameter
// instead of another CompositionLocal keeps one explicit owner and avoids adding a new lint
// baseline entry.
class ShellListScrollLink {
    var scrollState: ScrollableState? = null
    // Mouse wheel and primary-button drag both feed pull-to-refresh through these callbacks
    // because the list's own scroll and drag handlers can drop a pull-down at the top.
    var pullDelta: ((deltaPx: Float) -> Boolean)? = null
    var releasePull: (() -> Unit)? = null
    var cancelPull: (() -> Unit)? = null
}

// Mirrors PullToRefreshModifierNode's drag multiplier and tension curve so the pull indicator
// follows the same positions for mouse input as for a finger drag.
private const val PullToRefreshDragMultiplier = 0.5f

private fun pullRefreshProgress(distancePulled: Float, thresholdPx: Float): Float {
    val adjusted = distancePulled * PullToRefreshDragMultiplier
    if (adjusted <= thresholdPx) return adjusted / thresholdPx
    val progress = adjusted / thresholdPx
    val linearTension = (progress - 1f).coerceIn(0f, 2f)
    val tensionPercent = linearTension - linearTension * linearTension / 4f
    return (thresholdPx + thresholdPx * tensionPercent) / thresholdPx
}

/**
 * Shared screen for the three list pages (Home/Others/Prop).
 * Knows only [BaseListViewModel], never concrete pages.
 */
@Composable
fun MyModelListScreen(
    viewModel: BaseListViewModel, // screen-level composable taking a ViewModel is the officially endorsed layer
    modifier: Modifier = Modifier,
    scrollLink: ShellListScrollLink? = null, // shell snap animation scrolls this list along with the top bar
) {
    // 1) Subscribe: Flow -> Compose state; collection pauses automatically while STOPPED.
    //    Data and spinner are separate flows: a refresh keeps the previous list on screen.
    val models by viewModel.modelsStateFlow.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingStateFlow.collectAsStateWithLifecycle()

    // 2) Side effect: mirrors the listViewModel.init() call at the end of legacy BaseListFragment.
    //    Never call it directly in the composable body (recomposition would re-trigger it);
    //    init() is idempotent, so re-running it on view recreation is harmless.
    LaunchedEffect(viewModel) { viewModel.init() }

    // The scroll bar mode is an app-wide preference (owned by the store, provided via
    // LocalScrollBarMode at the root); the screen collects it here and the content composable
    // stays a pure-data component
    val scrollBarMode by LocalScrollBarMode.current.collectAsStateWithLifecycle()

    // The shell's content slot padding, forwarded to the pure-data content composable
    val shellContentPadding = LocalShellContentPadding.current

    MyModelListContent(
        // null only before the very first load lands (empty list while the spinner spins);
        // afterwards the ViewModel keeps the previous list during refreshes, so no flash of empty list,
        // and mid-refresh patches from the ViewModel reach the UI (legacy behavior needed a
        // produceState workaround for this; the ViewModel now guarantees it directly)
        models = models ?: persistentListOf(),
        isRefreshing = isLoading, // first load and pull-to-refresh both spin (same as legacy)
        onRefresh = viewModel::refresh, // event up: gesture -> ViewModel refresh (a method reference is just a lambda)
        scrollBarMode = scrollBarMode,
        shellContentPadding = shellContentPadding,
        modifier = modifier,
        scrollLink = scrollLink,
    )
}

// internal (visible module-wide): besides this screen, the AppRoot shell preview reuses it as its
// stand-in page content (AppRoot itself wires real ViewModels and cannot run in a preview)
@Composable
internal fun MyModelListContent(
    models: PersistentList<MyModel>, // data only (no ViewModel) -> previewable and reusable
    isRefreshing: Boolean, // whether the spinner spins (external state; this composable decides nothing)
    onRefresh: () -> Unit, // refresh callback (event goes up)
    scrollBarMode: ScrollBarMode, // the app-wide preference; decides whether the scroll indicator is drawn
    modifier: Modifier = Modifier,
    shellContentPadding: PaddingValues = PaddingValues(), // the shell's content slot padding (top bar, bottom bar, system bars); zero = edge to edge
    scrollLink: ShellListScrollLink? = null, // registers the list state for the shell's snap animation
) {
    // Dashboard of the pull gesture: pull distance progress etc. A custom indicator requires
    // owning the state and passing it to both PullToRefreshBox and Indicator
    val pullToRefreshState = rememberPullToRefreshState()

    val gridState = rememberLazyStaggeredGridState()

    DisposableEffect(scrollLink, gridState) {
        if (scrollLink != null) scrollLink.scrollState = gridState
        onDispose {
            if (scrollLink?.scrollState === gridState) scrollLink.scrollState = null
        }
    }

    // The list's own wheel and drag handlers can drop a pull-down at the top before
    // PullToRefreshBox sees it; the shell forwards pull pixels from pointer events. Keep the
    // same 0.5 drag multiplier, threshold and tension as PullToRefreshModifierNode so the
    // indicator and release behave like a touch pull.
    val pullScope = rememberCoroutineScope()
    val pullDistancePx = remember { mutableFloatStateOf(0f) }
    val isRefreshingState = rememberUpdatedState(isRefreshing)
    val onRefreshState = rememberUpdatedState(onRefresh)
    val pullThresholdPx = with(LocalDensity.current) {
        PullToRefreshDefaults.PositionalThreshold.toPx()
    }
    val pullTriggerDistancePx = pullThresholdPx * 2f
    DisposableEffect(scrollLink, pullThresholdPx) {
        val onPullDelta: (Float) -> Boolean = { deltaPx ->
            if (isRefreshingState.value || gridState.canScrollBackward) {
                if (pullDistancePx.floatValue != 0f) {
                    pullDistancePx.floatValue = 0f
                    pullScope.launch {
                        if (!isRefreshingState.value) pullToRefreshState.animateToHidden()
                    }
                }
                false
            } else if (deltaPx <= 0f && pullDistancePx.floatValue <= 0f) {
                false
            } else {
                val next = (pullDistancePx.floatValue + deltaPx).coerceAtLeast(0f)
                pullDistancePx.floatValue = next
                val fraction = pullRefreshProgress(next, pullThresholdPx)
                pullScope.launch {
                    if (!isRefreshingState.value) {
                        if (next == 0f) {
                            pullToRefreshState.animateToHidden()
                        } else {
                            pullToRefreshState.snapTo(fraction)
                        }
                    }
                }
                true
            }
        }
        val releasePull: () -> Unit = {
            val pulled = pullDistancePx.floatValue
            pullDistancePx.floatValue = 0f
            if (pulled > pullTriggerDistancePx && !isRefreshingState.value) {
                onRefreshState.value()
            } else if (pulled > 0f || pullToRefreshState.distanceFraction > 0f) {
                pullScope.launch {
                    if (!isRefreshingState.value) pullToRefreshState.animateToHidden()
                }
            }
        }
        val cancelPull: () -> Unit = {
            pullDistancePx.floatValue = 0f
            if (pullToRefreshState.distanceFraction > 0f) {
                pullScope.launch {
                    if (!isRefreshingState.value) pullToRefreshState.animateToHidden()
                }
            }
        }
        val link = scrollLink
        if (link != null) {
            link.pullDelta = onPullDelta
            link.releasePull = releasePull
            link.cancelPull = cancelPull
        }
        onDispose {
            if (link != null) {
                if (link.pullDelta === onPullDelta) link.pullDelta = null
                if (link.releasePull === releasePull) link.releasePull = null
                if (link.cancelPull === cancelPull) link.cancelPull = null
            }
        }
    }

    val layoutDirection = LocalLayoutDirection.current
    val windowLayout = currentAppWindowLayout()
    // Design padding (12dp on all four sides) added on top of the shell padding: the bars and the
    // system bars are avoided by the shell's values only, nothing is recomputed here. The same
    // 12dp also sets the gaps between rows and columns, so the cards keep a uniform spacing.
    val horizontalPadding = dimensionResource(R.dimen.item_divider_space_horizontal)
    val verticalPadding = dimensionResource(R.dimen.item_divider_space_vertical)

    // D4: a card keeps focus by model key when the column count changes. The waterfall may move
    // the focused card between columns and reset focus, so remember the focused key and the requester
    // of every composed card, then ask that card for focus again once the new layout has settled.
    // The key is saveable because a width change recreates the activity; activeCardKey tracks the
    // card that really holds focus in this composition. A new window may give its initial focus
    // to the first focusable item (a navigation item) a few frames later, so the restore retries
    // and waits until the card stays focused on consecutive frames.
    val activeCardKey = remember { mutableStateOf<String?>(null) }
    val focusedModelKey = rememberSaveable { mutableStateOf<String?>(null) }
    val cardFocusRequesters = remember { mutableMapOf<String, FocusRequester>() }
    val focusLossScope = rememberCoroutineScope()
    val columnCount = windowLayout.listColumnCount
    val previousColumnCount = rememberSaveable { mutableStateOf(columnCount) }
    LaunchedEffect(columnCount) {
        if (previousColumnCount.value != columnCount) {
            previousColumnCount.value = columnCount
            val focusedKey = focusedModelKey.value
            if (focusedKey != null) {
                var stableFrames = 0
                repeat(20) {
                    withFrameNanos { }
                    when {
                        activeCardKey.value == focusedKey -> {
                            if (++stableFrames >= 2) return@LaunchedEffect
                        }
                        activeCardKey.value == null -> {
                            stableFrames = 0
                            cardFocusRequesters[focusedKey]?.requestFocus()
                        }
                        else -> return@LaunchedEffect // user moved focus to another card
                    }
                }
            }
        }
    }

    // Copy text for every row is resolved here because asText() is composable-only: the focused
    // card's Ctrl+C shortcut shares it with the card copy menu (same formatted title and content).
    val context = LocalContext.current
    val clipboardLabel = stringResource(R.string.app_name)
    val cardCopyTexts: Map<String, String> = models.associate { model ->
        model.key to ModelClipboard.formatText(model.title.asText(), model.detail)
    }

    // D9: only in a single column, while a card has focus, Up and Down move to the previous or next
    // card in list order; scroll the target fully into view first when outside the content band
    // (between the top and bottom contentPadding), then take focus. 2 or 3 columns use default 2-D.
    val cardFocusMoveScope = rememberCoroutineScope()
    val cardFocusMoveJob = remember { mutableStateOf<Job?>(null) }
    suspend fun requestCardFocusAfterScroll(key: String) {
        repeat(3) {
            withFrameNanos { }
            val requester = cardFocusRequesters[key]
            if (requester != null && requester.requestFocus()) return
        }
    }
    val cardKeyHandler: (KeyEvent) -> Boolean = { keyEvent ->
        val currentKey = activeCardKey.value
        if (keyEvent.type == KeyEventType.KeyDown && keyEvent.isCtrlPressed && keyEvent.key == Key.C &&
            !keyEvent.isShiftPressed && !keyEvent.isAltPressed && !keyEvent.isMetaPressed
        ) {
            // Plain Ctrl+C copies the focused card with the same text as its menu; it stays
            // available in every column count and does nothing when no card holds focus.
            val text = currentKey?.let { cardCopyTexts[it] }
            if (text != null) {
                copyModelText(context, clipboardLabel, text)
                true
            } else {
                false
            }
        } else if (columnCount != 1 || keyEvent.type != KeyEventType.KeyDown || currentKey == null) {
            false
        } else {
            val currentIndex = models.indexOfFirst { it.key == currentKey }
            val targetIndex = when (keyEvent.key) {
                Key.DirectionUp -> currentIndex - 1
                Key.DirectionDown -> currentIndex + 1
                else -> -1
            }
            if (currentIndex < 0 || targetIndex !in models.indices) {
                false
            } else {
                val targetKey = models[targetIndex].key
                cardFocusMoveJob.value?.cancel()
                val info = gridState.layoutInfo
                val targetInfo = info.visibleItemsInfo.firstOrNull { it.index == targetIndex }
                val requester = cardFocusRequesters[targetKey]
                if (targetInfo == null || requester == null) {
                    cardFocusMoveJob.value = cardFocusMoveScope.launch {
                        gridState.animateScrollToItem(targetIndex)
                        requestCardFocusAfterScroll(targetKey)
                    }
                } else {
                    val top = targetInfo.offset.y
                    val bottom = top + targetInfo.size.height
                    // Lower edge of the content band in the card offset coordinate space
                    // (the bottom contentPadding is already removed here)
                    val contentBottom = info.viewportEndOffset - info.afterContentPadding
                    val scrollDelta = when {
                        top < 0 -> top.toFloat()
                        bottom > contentBottom -> (bottom - contentBottom).toFloat()
                        else -> 0f
                    }
                    if (scrollDelta == 0f) {
                        requester.requestFocus()
                    } else {
                        cardFocusMoveJob.value = cardFocusMoveScope.launch {
                            gridState.animateScrollBy(scrollDelta)
                            requestCardFocusAfterScroll(targetKey)
                        }
                    }
                }
                true
            }
        }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing, // state in: whether it spins is decided by the parameter, not by us
        onRefresh = onRefresh, // event out: user pulled past the threshold -> notify upstream
        state = pullToRefreshState, // gesture state (must be passed explicitly when the indicator is customized)
        modifier = modifier.fillMaxSize(),
        indicator = { // Indicator slot: defaults to the M3 spinner; customized here to match the legacy colors
            // (legacy: primaryContainer background + onPrimaryContainer spinner).
            // Removing the whole indicator parameter falls back to the M3 default colors.
            // The expressive LoadingIndicator was tried and dropped by the owner (D7, second batch).
            PullToRefreshDefaults.Indicator(
                // Top-center, then pushed down by the shell's top padding (the top bar's fully
                // expanded height, which the shell keeps constant while the bar collapses), so the
                // indicator never slips behind the top bar or the status bar
                modifier = Modifier
                    .align(Alignment.TopCenter) // top-center inside the PullToRefreshBox
                    .offset(y = shellContentPadding.calculateTopPadding()),
                isRefreshing = isRefreshing,
                state = pullToRefreshState,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        },
    ) {
        val indicatorState = gridState.scrollIndicatorState
        Box(
            modifier = Modifier
                .fillMaxSize()
                // Legacy base_list_fragment.xml used colorSurfaceContainer; the page keeps it so the cards
                // (surfaceBright) stay the lighter layer, as in the system Expressive apps. The background
                // sits on the outer box so the whole content slot keeps the page color around the capped waterfall.
                .background(MaterialTheme.colorScheme.surfaceContainer),
        ) {
            LazyVerticalStaggeredGrid(
                // D2/D4: 1 column on Compact and Medium, 2 on Expanded below 1200dp, 3 from 1200dp up
                columns = StaggeredGridCells.Fixed(windowLayout.listColumnCount),
                state = gridState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    // Medium single column caps at 640dp, Expanded content area caps at 1280dp, both
                    // centered; Compact has no cap and fills the slot width
                    .then(
                        if (windowLayout.listMaxWidth.isFinite) {
                            Modifier.widthIn(max = windowLayout.listMaxWidth)
                        } else {
                            Modifier
                        }
                    )
                    .fillMaxSize()
                    .onKeyEvent(cardKeyHandler)
                    .then(
                        if (scrollBarMode.drawsScrollBar && indicatorState != null) {
                            Modifier.nonInteractiveScrollbar(indicatorState, Orientation.Vertical)
                        } else {
                            Modifier
                        }
                    ),
                // The waterfall fills its capped content slot and avoids the bars and system bars purely
                // through contentPadding: cards scroll into the area behind the bars, the first row stops
                // below the top bar. The shell's start and end values are passed through as they are.
                contentPadding = PaddingValues(
                    start = shellContentPadding.calculateStartPadding(layoutDirection) + horizontalPadding,
                    top = shellContentPadding.calculateTopPadding() + verticalPadding,
                    end = shellContentPadding.calculateEndPadding(layoutDirection) + horizontalPadding,
                    bottom = shellContentPadding.calculateBottomPadding() + verticalPadding,
                ),
                // Fixed spacing between items (legacy ItemDecoration bottom = spaceV, and the
                // waterfall's horizontal gap matches the legacy left/right item decoration = spaceH)
                verticalItemSpacing = verticalPadding,
                horizontalArrangement = Arrangement.spacedBy(horizontalPadding),
            ) {
                items(
                    items = models,
                    // Same key as legacy DiffUtil.areItemsTheSame; without it animations and scroll state break
                    key = { it.key },
                    // Same hint as legacy RecyclerView viewType
                    contentType = { it.type },
                ) { model ->
                    val focusRequester = remember { FocusRequester() }
                    DisposableEffect(model.key, focusRequester) {
                        cardFocusRequesters[model.key] = focusRequester
                        onDispose {
                            if (cardFocusRequesters[model.key] === focusRequester) {
                                cardFocusRequesters.remove(model.key)
                            }
                        }
                    }
                    MyModelCard(
                        model,
                        modifier = Modifier
                            // LazyVerticalStaggeredGrid counterpart of the legacy RecyclerView item animations
                            // (DiffUtil + DefaultItemAnimator): items below glide when something
                            // above moves, appears or changes height. The item's own height
                            // change is animated separately by animateContentSize in MyModelCard.
                            .animateItem()
                            .focusRequester(focusRequester)
                            .onFocusChanged { focusState ->
                                if (focusState.isFocused) {
                                    activeCardKey.value = model.key
                                    focusedModelKey.value = model.key
                                } else if (activeCardKey.value == model.key) {
                                    activeCardKey.value = null
                                    // Wait one frame: a card-to-card move sets the new key first,
                                    // while focus leaving the list leaves it empty. Activity
                                    // teardown has no next frame, so the saved key survives for
                                    // recreation.
                                    focusLossScope.launch {
                                        withFrameNanos { }
                                        if (activeCardKey.value == null) {
                                            focusedModelKey.value = null
                                        }
                                    }
                                }
                            },
                    )
                }
            }
        }
    }
}

// The screen function takes a ViewModel and cannot be previewed directly;
// the preview targets the data-only MyModelListContent instead.
// No shell padding passed = both bars collapsed with no system bars, edge to edge
@Preview(name = "Compact", widthDp = 360, heightDp = 640, showBackground = true)
@Preview(name = "Compact Dark", widthDp = 360, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "Medium", widthDp = 802, heightDp = 640, showBackground = true)
@Preview(name = "Medium Dark", widthDp = 802, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "Expanded", widthDp = 1280, heightDp = 800, showBackground = true)
@Preview(name = "Expanded Dark", widthDp = 1280, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun MyModelListContentPreview() {
    AppTheme {
        MyModelListContent(
            models = previewModels,
            isRefreshing = false,
            onRefresh = {},
            scrollBarMode = ScrollBarMode.None,
        )
    }
}
