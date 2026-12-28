package net.imknown.android.forefrontinfo.ui.base.list

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import net.imknown.android.forefrontinfo.R
import net.imknown.android.forefrontinfo.base.ScrollBarMode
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
// (the snap after the finger lifts). A page registers its LazyListState here while composed and
// clears it on dispose. Passing this down as a parameter instead of another CompositionLocal keeps
// one explicit owner and avoids adding a new lint baseline entry.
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

    val listState = rememberLazyListState()

    DisposableEffect(scrollLink, listState) {
        if (scrollLink != null) scrollLink.scrollState = listState
        onDispose {
            if (scrollLink?.scrollState === listState) scrollLink.scrollState = null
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
            if (isRefreshingState.value || listState.canScrollBackward) {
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
    // Design padding (12dp top and bottom) added on top of the shell padding: the bars and the
    // system bars are avoided by the shell's values only, nothing is recomputed here
    val verticalPadding = dimensionResource(R.dimen.item_divider_space_vertical)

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
        val indicatorState = listState.scrollIndicatorState
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                // Legacy base_list_fragment.xml used colorSurfaceContainer; the page keeps it so the cards
                // (surfaceBright) stay the lighter layer, as in the system Expressive apps
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .then(
                    if (scrollBarMode.drawsScrollBar && indicatorState != null) {
                        Modifier.nonInteractiveScrollbar(indicatorState, Orientation.Vertical)
                    } else {
                        Modifier
                    }
                ),
            // The list fills the content slot and avoids the bars and system bars purely through
            // contentPadding: cards scroll into the area behind the bars, the first row stops below the top bar.
            // The 12dp top and bottom are design padding (not inset compensation) added to the shell
            // padding; the shell's start and end values are passed through as they are
            contentPadding = PaddingValues(
                start = shellContentPadding.calculateStartPadding(layoutDirection),
                top = shellContentPadding.calculateTopPadding() + verticalPadding,
                end = shellContentPadding.calculateEndPadding(layoutDirection),
                bottom = shellContentPadding.calculateBottomPadding() + verticalPadding,
            ),
            // Fixed spacing between items (legacy ItemDecoration bottom = spaceV)
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.item_divider_space_vertical)
            ),
        ) {
            items(
                items = models,
                // Same key as legacy DiffUtil.areItemsTheSame; without it animations and scroll state break
                key = { it.key },
                // Same hint as legacy RecyclerView viewType
                contentType = { it.type },
            ) { model ->
                MyModelCard(
                    model,
                    modifier = Modifier
                        // LazyColumn counterpart of the legacy RecyclerView item animations
                        // (DiffUtil + DefaultItemAnimator): items below glide when something
                        // above moves, appears or changes height. The item's own height
                        // change is animated separately by animateContentSize in MyModelCard.
                        .animateItem()
                        // Legacy MyItemDecoration left/right = spaceH
                        .padding(
                            horizontal = dimensionResource(R.dimen.item_divider_space_horizontal)
                        ),
                )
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
