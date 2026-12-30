package net.imknown.android.forefrontinfo.ui

import android.content.res.Configuration
import android.os.Build
import android.view.ViewConfiguration
import androidx.activity.compose.LocalActivity
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldState
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldValue
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.adaptive.navigationsuite.rememberNavigationSuiteScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.areAnyPressed
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlin.math.abs
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.imknown.android.forefrontinfo.R
import net.imknown.android.forefrontinfo.base.ScrollBarMode
import net.imknown.android.forefrontinfo.ui.base.adaptive.BarVisibilitySignal
import net.imknown.android.forefrontinfo.ui.base.adaptive.BarVisibilityState
import net.imknown.android.forefrontinfo.ui.base.adaptive.TopBarSlide
import net.imknown.android.forefrontinfo.ui.base.list.LocalShellContentPadding
import net.imknown.android.forefrontinfo.ui.base.list.MyModelListContent
import net.imknown.android.forefrontinfo.ui.base.list.MyModelListScreen
import net.imknown.android.forefrontinfo.ui.base.list.ShellListScrollLink
import net.imknown.android.forefrontinfo.ui.base.list.previewModels
import net.imknown.android.forefrontinfo.ui.home.HomeViewModel
import net.imknown.android.forefrontinfo.ui.navigation.HomeKey
import net.imknown.android.forefrontinfo.ui.navigation.OthersKey
import net.imknown.android.forefrontinfo.ui.navigation.PropKey
import net.imknown.android.forefrontinfo.ui.navigation.SettingsKey
import net.imknown.android.forefrontinfo.ui.others.OthersViewModel
import net.imknown.android.forefrontinfo.ui.prop.PropViewModel
import net.imknown.android.forefrontinfo.ui.settings.SettingsScreen
import net.imknown.android.forefrontinfo.ui.settings.SettingsViewModel
import net.imknown.android.forefrontinfo.ui.theme.AppTheme

private data class TopLevelTab(
    val key: NavKey, // navigation key (unique identity)
    @DrawableRes val iconRes: Int, // icon (reuses the legacy menu vector resources)
    @StringRes val labelRes: Int, // label (reuses the legacy menu strings)
)

// Bottom navigation data source: the legacy bottom_nav_menu.xml becomes a plain list
private val topLevelTabs = persistentListOf(
    TopLevelTab(HomeKey, R.drawable.ic_home_24dp, R.string.title_home),
    TopLevelTab(OthersKey, R.drawable.ic_others_24dp, R.string.title_others),
    TopLevelTab(PropKey, R.drawable.ic_prop_24dp, R.string.title_prop),
    TopLevelTab(SettingsKey, R.drawable.ic_settings_24dp, R.string.title_settings),
)


// Nearest-edge snap after the finger lifts, and the smooth return on a tab switch
private const val TopBarSnapDurationMillis = 200
private const val TopBarReturnDurationMillis = 260

// Mouse wheel stops do not dispatch onPostFling when the list fling behavior is not triggered by
// wheel, so wait for this quiet period after the last Scroll pointer event before snapping.
private const val TopBarWheelIdleMillis = 180L

// Plain holder for the shell's top bar block measurements and the running slide animation handle
private class TopBarSlideHolder {
    var heightPx: Float = 0f
    var animJob: Job? = null
    var wheelIdleJob: Job? = null
    // The tab-switch return animation is the only animation that must ignore leftover fling
    // events from the old page; UserInput still cancels it so the finger or wheel can take over.
    var tabReturnJob: Job? = null
    // After a tab switch, non-UserInput scroll events still arriving belong to the outgoing
    // page's fling while it detaches; ignore them for both bars until the next real user scroll.
    var ignoreStaleScroll: Boolean = false
    // True after a Scroll pointer event and cleared on Press, so wheel-generated post-scroll
    // deltas keep pushing the idle timeout out until the wheel really stops.
    var wheelGestureActive: Boolean = false
    val isTabReturnInProgress: Boolean get() = tabReturnJob?.isActive == true
    // Previews only: applies the collapsed start once the block height is known
    var previewCollapseApplied: Boolean = false
    // Mouse-drag inertia; cancelled by a new mouse press, wheel, finger scroll or tab/form reset
    var mouseFlingJob: Job? = null

    fun cancelMouseFling() {
        mouseFlingJob?.cancel()
        mouseFlingJob = null
    }

    fun cancelAnimation() {
        cancelMouseFling()
        animJob?.cancel()
        animJob = null
        tabReturnJob?.cancel()
        tabReturnJob = null
    }

    fun cancelWheelIdle() {
        wheelIdleJob?.cancel()
        wheelIdleJob = null
    }
}

/**
 * Single-Activity + Navigation 3 multi-back-stack skeleton: each top-level tab owns an
 * independent back stack (= one browsing history per browser tab; switching tabs swaps the
 * rendered stack). Unrendered stacks keep their UI state and ViewModels alive, the same
 * behavior as the legacy Fragment show/hide.
 */
@Composable
fun AppRoot(modifier: Modifier = Modifier) {
    // Grab the Activity in composition: the onBack lambda is not a composable context and
    // cannot read it inside
    val activity = LocalActivity.current

    // Mirrors MainViewModel.lastId ("remember the last tab"): rememberSaveable survives
    // rotation and process death; storing the index is the simplest option (fixed key list)
    var currentTabIndex by rememberSaveable { mutableIntStateOf(0) }

    // The persisted index is restored without validation: if the top-level tabs ever shrink,
    // a stale index saved by an older build indexes decoratedEntries out of bounds and crashes
    // on the first cold-start frame; clamp once, shared by rendering and the selected state
    val selectedTabIndex = currentTabIndex.coerceIn(0, topLevelTabs.lastIndex)

    // One back stack per tab; map is inline, so @Composable rememberNavBackStack can be
    // called inside; the stack content is rememberSaveable-backed -> survives process death
    val backStacks = topLevelTabs.associate { tab -> tab.key to rememberNavBackStack(tab.key) }

    // Entry decorators are "plugins" that attach capabilities to each navigation entry:
    // 1) freeze/unfreeze the entry's rememberSaveable state (scroll positions etc.)
    // 2) give the entry its own ViewModelStore (the source of entry-scoped ViewModels)
    val entryDecorators: List<NavEntryDecorator<NavKey>> = listOf(
        rememberSaveableStateHolderNavEntryDecorator(),
        rememberViewModelStoreNavEntryDecorator(),
    )

    // The page on screen registers its LazyListState here so the shell's top bar snap animation
    // can scroll that list in step with the top bar block
    val scrollLink = remember { ShellListScrollLink() }

    // Turn the keys in each stack into decorated, renderable entries, one pass per tab
    val decoratedEntries = topLevelTabs.map { tab ->
        rememberDecoratedNavEntries(
            backStack = backStacks.getValue(tab.key), // this tab's own stack
            entryDecorators = entryDecorators, // decorator list
            // The four providers with identical content are deliberate: each back stack only
            // ever looks up its own key, so the other three registrations are never resolved
            entryProvider = entryProvider { // key -> UI mapping DSL
                entry<HomeKey> { MyModelListScreen(metroViewModel<HomeViewModel>(), scrollLink = scrollLink) } // explicit type (reified generic): MyModelListScreen takes the abstract BaseListViewModel
                entry<OthersKey> { MyModelListScreen(metroViewModel<OthersViewModel>(), scrollLink = scrollLink) } // explicit type (reified generic): the factory map only registers the concrete class (asking for the abstract BaseListViewModel crashes)
                entry<PropKey> { MyModelListScreen(metroViewModel<PropViewModel>(), scrollLink = scrollLink) } // explicit type (reified generic): the factory map only registers the concrete class (asking for the abstract BaseListViewModel crashes)
                entry<SettingsKey> { SettingsScreen(metroViewModel<SettingsViewModel>(), scrollLink = scrollLink) } // explicit type (reified generic): the factory map is looked up by KClass (SettingsScreen takes the concrete type)
            }, // the ViewModel composable is called inside the entry content -> automatically scoped to that entry (the ViewModelStore decorator)
        )
    }

    // Pages fill the shell's content slot and fold LocalShellContentPadding into their own
    // contentPadding
    AppRootShell(
        currentTabIndex = selectedTabIndex, // state down: which tab is selected/rendered
        onTabSelect = { currentTabIndex = it }, // event up: click only changes state, rendering follows
        modifier = modifier,
        scrollLink = scrollLink,
    ) {
        NavDisplay(
            entries = decoratedEntries[selectedTabIndex], // render only the entries of the currently selected tab stack
            onBack = { activity?.finish() }, // keep legacy behavior: back from any tab exits directly
            // Tab switch replaces the whole stack, so NavDisplay treats it as forward navigation and
            // uses its own default transition, i.e. fadeIn + fadeOut, 700ms each (that constant is
            // internal to the library). The switch is meant to be instant, which therefore has to be
            // spelled out: both halves None. The expressive fade was tried and dropped: the owner
            // wants the switch to stay instant (D6, first-batch device check).
            transitionSpec = {
                EnterTransition.None togetherWith ExitTransition.None
            },
        )
    }
}

/**
 * Data-only page skeleton (Scaffold + top/bottom bars + tab state hoisted in): AppRoot itself
 * wires navigation3 and real ViewModels (shell commands, SP reads) so it cannot run in a
 * preview; this shell is the previewable part, same split as SettingsScreen/SettingsContent.
 * The content slot padding reaches the pages through LocalShellContentPadding (the entries are
 * built above the shell, so a CompositionLocal is the only road down into them).
 *
 * Top bar model (D6a): the whole top bar block stays at its fixed full height and translates by
 * a graphicsLayer offset driven by what the list consumed; a release snaps to the nearest edge
 * and the snap animation scrolls the list on screen by the same distance.
 */
@Composable
private fun AppRootShell(
    currentTabIndex: Int,
    onTabSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    // Hoisted with defaults so previews can start from the hidden bottom bar; production never passes it
    navState: NavigationSuiteScaffoldState = rememberNavigationSuiteScaffoldState(NavigationSuiteScaffoldValue.Visible),
    // Link to the list on screen so the snap animation scrolls it together with the top bar
    scrollLink: ShellListScrollLink? = null,
    // Previews only: pushes the top bar out once its height is measured
    initialTopBarCollapsed: Boolean = false,
    content: @Composable () -> Unit, // the current page; fills the slot and reads LocalShellContentPadding
) {
    // Rigid top bar block translation driven by list scroll; negative means pushed out.
    // Saveable so configuration changes (rotation, dark mode, locale etc.) restore the collapse
    // state instead of expanding the top bar while the bottom bar stays hidden.
    val headerSlideOffset = rememberSaveable { mutableFloatStateOf(0f) }
    // Last measured block height, also saveable so remeasure after a config change can keep the
    // collapse fraction (a fully hidden bar stays fully hidden when the height changes).
    var savedTopBarHeight by rememberSaveable { mutableFloatStateOf(0f) }

    // Selected shell: library default navigationSuiteType picks M3 Expressive navigation components
    // (ShortNavigationBarCompact/Medium or WideNavigationRailCollapsed) and follows library updates.
    val suiteType = NavigationSuiteScaffoldDefaults.navigationSuiteType(currentWindowAdaptiveInfoV2())
    // Both short navigation bar types are a bottom bar; the wide rail is not, and the rail never hides
    val isBottomBarForm = suiteType == NavigationSuiteType.ShortNavigationBarCompact ||
        suiteType == NavigationSuiteType.ShortNavigationBarMedium

    val slideHolder = remember { TopBarSlideHolder() }
    val scope = rememberCoroutineScope()

    // Nearest-edge snap shared by finger release and the mouse-wheel idle timeout. Starting a
    // new snap cancels any older snap; a tab return animation holds its own job and blocks
    // snapping while active.
    val snapTopBar: () -> Unit = remember(slideHolder, headerSlideOffset, scrollLink, scope) {
        {
            if (!slideHolder.ignoreStaleScroll && !slideHolder.isTabReturnInProgress) {
                val maxSlide = slideHolder.heightPx
                if (maxSlide > 0f) {
                    val start = headerSlideOffset.floatValue
                    if (start < 0f && start > -maxSlide) {
                        val target = TopBarSlide.snapTarget(start, maxSlide)
                        // Only one snap/return animation may write the offset at a time.
                        slideHolder.animJob?.cancel()
                        slideHolder.animJob = null
                        val job = scope.launch {
                            var lastApplied = start
                            animate(
                                initialValue = start,
                                targetValue = target,
                                animationSpec = tween(durationMillis = TopBarSnapDurationMillis),
                            ) { value, _ ->
                                val delta = value - lastApplied
                                lastApplied = value
                                headerSlideOffset.floatValue = value
                                scrollLink?.scrollState?.dispatchRawDelta(-delta)
                            }
                        }
                        slideHolder.animJob = job
                    }
                }
            }
        }
    }

    // Wheel scrolling arrives as UserInput but its stop callback skips onPostFling, so wait for a
    // short quiet period after the last Scroll pointer event and snap then. Touch drags never arm
    // this timer; a Press cancels a pending wheel snap before the finger takes over.
    val scheduleWheelSnap: () -> Unit = remember(slideHolder, scope, snapTopBar) {
        {
            slideHolder.cancelWheelIdle()
            slideHolder.wheelIdleJob = scope.launch {
                delay(TopBarWheelIdleMillis)
                slideHolder.wheelGestureActive = false
                scrollLink?.releasePull?.invoke()
                snapTopBar()
            }
        }
    }

    // List-header slide connection: the top bar block translates 1:1 by the scroll delta the
    // nested scroll chain delivered; on release it snaps to the nearest edge and the snap
    // animation scrolls the current list by the same amount so the two stay one piece; starting
    // a scroll cancels the running snap or return animation
    val headerSlideConnection = remember(slideHolder, headerSlideOffset, scrollLink, snapTopBar, scheduleWheelSnap) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                // Only a finger/wheel drag should cancel a running animation and clear the
                // old-page fling guard; fling events from an old page still settling after a tab
                // switch must not cancel the 260ms return.
                if (source == NestedScrollSource.UserInput) {
                    slideHolder.ignoreStaleScroll = false
                    slideHolder.cancelAnimation()
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (slideHolder.ignoreStaleScroll && source != NestedScrollSource.UserInput) {
                    return Offset.Zero
                }
                slideHolder.ignoreStaleScroll = false
                val maxSlide = slideHolder.heightPx
                if (maxSlide <= 0f) return Offset.Zero
                val delta = TopBarSlide.dragDelta(consumed.y, available.y)
                if (delta != 0f) {
                    headerSlideOffset.floatValue = TopBarSlide.clampOffset(headerSlideOffset.floatValue, delta, maxSlide)
                    if (slideHolder.wheelGestureActive && source == NestedScrollSource.UserInput) {
                        scheduleWheelSnap()
                    }
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (slideHolder.ignoreStaleScroll || slideHolder.isTabReturnInProgress) {
                    return Velocity.Zero
                }
                slideHolder.wheelGestureActive = false
                scrollLink?.cancelPull?.invoke()
                slideHolder.cancelWheelIdle()
                snapTopBar()
                return Velocity.Zero
            }
        }
    }

    val density = LocalDensity.current
    val navigationBarBottomPx = WindowInsets.navigationBars.getBottom(density).toFloat()
    // View-era list bottom padding: the full bottom bar height (items plus the system bottom inset)
    // stays in the list while the bar only translates in and out on scroll.
    var bottomBarItemHeightPx by remember { mutableIntStateOf(0) }
    var shellHeightPx by remember { mutableIntStateOf(0) }
    val bottomBarHeightDp = with(density) {
        (bottomBarItemHeightPx + navigationBarBottomPx).toDp()
    }
    val shellHeightDp = with(density) { shellHeightPx.toDp() }
    // Pixel distance one wheel unit scrolls; matches foundation's AndroidScrollConfig so the
    // pull-to-refresh threshold and progress use the same pixels as touch.
    val view = LocalView.current
    val wheelScrollFactorPx = remember(view, density) {
        val configuration = ViewConfiguration.get(view.context)
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.O) {
            configuration.scaledVerticalScrollFactor
        } else {
            with(density) { 64.dp.toPx() }
        }
    }
    val minimumFlingVelocityPx = remember(view) {
        ViewConfiguration.get(view.context).scaledMinimumFlingVelocity.toFloat()
    }
    val maximumFlingVelocityPx = remember(view) {
        ViewConfiguration.get(view.context).scaledMaximumFlingVelocity.toFloat()
    }
    val mouseFlingDecay = remember { exponentialDecay<Float>(frictionMultiplier = 1f, absVelocityThreshold = 1f) }
    // Pure direction logic with no threshold, matching the View-era HideBottomViewOnScrollBehavior
    val barVisibility = remember { BarVisibilityState() }

    // hide()/show()/snapTo() are suspend functions and the scroll callback is not a suspend
    // context, so they go through scope.launch
    val bottomBarScrollConnection = remember(barVisibility, navState, isBottomBarForm, slideHolder) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    slideHolder.ignoreStaleScroll = false
                }
                return Offset.Zero
            }

            // Watches the direction only and never consumes an offset (returns Offset.Zero): the
            // top bar, pull-to-refresh and the lists keep their own deltas. On a short page the
            // list may have no room left to scroll after the bar hides; an unconsumed downward
            // drag at the top still counts as a show gesture so the bar can always come back.
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (slideHolder.ignoreStaleScroll && source != NestedScrollSource.UserInput) {
                    return Offset.Zero
                }
                slideHolder.ignoreStaleScroll = false
                val deltaY = when {
                    consumed.y != 0f -> consumed.y
                    source == NestedScrollSource.UserInput && available.y > 0f -> available.y
                    else -> 0f
                }
                when (barVisibility.onScrollDelta(deltaY, isBottomBarForm)) {
                    BarVisibilitySignal.Hide -> if (navState.targetValue != NavigationSuiteScaffoldValue.Hidden) {
                        // De-duplicates against the library's targetValue; a local boolean copy would drift from it
                        scope.launch { navState.hide() }
                    }
                    BarVisibilitySignal.Show -> if (navState.targetValue != NavigationSuiteScaffoldValue.Visible) {
                        scope.launch { navState.show() }
                    }
                    null -> Unit
                }
                return Offset.Zero
            }
        }
    }

    // A consumed mouse scroll moves the top bar and drives the bottom bar direction just like
    // finger nested-scroll callbacks do. `consumed` is positive for scrolling forward (content up).
    val onMouseScrollConsumed: (Float) -> Unit = remember(
        slideHolder,
        headerSlideOffset,
        barVisibility,
        navState,
        scope,
        isBottomBarForm,
    ) {
        { consumed ->
            if (consumed != 0f) {
                val maxSlide = slideHolder.heightPx
                if (maxSlide > 0f) {
                    headerSlideOffset.floatValue = TopBarSlide.clampOffset(
                        headerSlideOffset.floatValue,
                        -consumed,
                        maxSlide,
                    )
                }
                when (barVisibility.onScrollDelta(-consumed, isBottomBarForm)) {
                    BarVisibilitySignal.Hide -> if (navState.targetValue != NavigationSuiteScaffoldValue.Hidden) {
                        scope.launch { navState.hide() }
                    }
                    BarVisibilitySignal.Show -> if (navState.targetValue != NavigationSuiteScaffoldValue.Visible) {
                        scope.launch { navState.show() }
                    }
                    null -> Unit
                }
            }
        }
    }

    // Compose foundation deliberately excludes PointerType.Mouse from Scrollable's own drag
    // detector (AbstractScrollableNode.CanDragCalculation), so a primary-button mouse drag is
    // translated here into raw list scrolling plus the same top bar and bottom bar rules.
    val onMouseDragDelta: (Float) -> Unit = remember(
        slideHolder,
        headerSlideOffset,
        scrollLink,
        barVisibility,
        navState,
        scope,
        isBottomBarForm,
        onMouseScrollConsumed,
    ) {
        { dy ->
            if (dy != 0f) {
                val pullHandled = dy < 0f && scrollLink?.pullDelta?.invoke(dy) == true
                if (!pullHandled) {
                    val consumed = scrollLink?.scrollState?.dispatchRawDelta(-dy) ?: 0f
                    if (consumed != 0f) {
                        onMouseScrollConsumed(consumed)
                    }
                    val remaining = if (dy > 0f) dy + consumed else 0f
                    val pulled = remaining > 0f && scrollLink?.pullDelta?.invoke(remaining) == true
                    if (consumed == 0f) {
                        if (!pulled && dy > 0f) {
                            val maxSlide = slideHolder.heightPx
                            if (maxSlide > 0f) {
                                headerSlideOffset.floatValue = TopBarSlide.clampOffset(
                                    headerSlideOffset.floatValue,
                                    dy,
                                    maxSlide,
                                )
                            }
                        }
                        val barDeltaY = if (dy > 0f) remaining else 0f
                        when (barVisibility.onScrollDelta(barDeltaY, isBottomBarForm)) {
                            BarVisibilitySignal.Hide -> if (navState.targetValue != NavigationSuiteScaffoldValue.Hidden) {
                                scope.launch { navState.hide() }
                            }
                            BarVisibilitySignal.Show -> if (navState.targetValue != NavigationSuiteScaffoldValue.Visible) {
                                scope.launch { navState.show() }
                            }
                            null -> Unit
                        }
                    }
                }
            }
        }
    }

    // Mouse releases have no Scrollable fling because the drag never entered foundation's
    // scrollable pipeline; run the same decayed scroll from the tracked release velocity.
    val startMouseFling: (ScrollableState, Float) -> Unit = remember(
        slideHolder,
        scrollLink,
        scope,
        onMouseScrollConsumed,
        mouseFlingDecay,
        snapTopBar,
    ) {
        { state, initialVelocity ->
            slideHolder.cancelMouseFling()
            val job = scope.launch {
                val currentJob = coroutineContext[Job]
                var hitBoundary = false
                var lastValue = 0f
                try {
                    Animatable(0f).animateDecay(
                        initialVelocity = initialVelocity,
                        animationSpec = mouseFlingDecay,
                    ) {
                        val delta = value - lastValue
                        lastValue = value
                        val consumed = state.dispatchRawDelta(delta)
                        if (consumed != 0f) onMouseScrollConsumed(consumed)
                        if (abs(consumed) < abs(delta) - 0.5f) {
                            hitBoundary = true
                            currentJob?.cancel()
                        }
                    }
                } catch (e: CancellationException) {
                    if (!hitBoundary) throw e
                }
                if (slideHolder.mouseFlingJob === currentJob) {
                    slideHolder.mouseFlingJob = null
                    snapTopBar()
                }
            }
            slideHolder.mouseFlingJob = job
        }
    }

    // Both resets run only on a real change. A restore (rotation, process death) composes this
    // shell from scratch with the tab index and the form already restored by rememberSaveable;
    // an unguarded LaunchedEffect would reset there too and undo the bar state it just brought back.
    var resetTabIndex by rememberSaveable { mutableIntStateOf(currentTabIndex) }
    LaunchedEffect(currentTabIndex) {
        if (resetTabIndex == currentTabIndex) return@LaunchedEffect
        resetTabIndex = currentTabIndex
        slideHolder.wheelGestureActive = false
        scrollLink?.cancelPull?.invoke()
        slideHolder.cancelWheelIdle()
        slideHolder.ignoreStaleScroll = true
        slideHolder.cancelAnimation()
        // Tab switch keeps the smooth animation back to fully expanded (top bar only)
        val startOffset = headerSlideOffset.floatValue
        if (startOffset != 0f) {
            val job = scope.launch {
                animate(
                    initialValue = startOffset,
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = TopBarReturnDurationMillis),
                ) { value, _ ->
                    headerSlideOffset.floatValue = value
                }
            }
            slideHolder.animJob = job
            slideHolder.tabReturnJob = job
            job.join()
            if (slideHolder.animJob === job) slideHolder.animJob = null
            if (slideHolder.tabReturnJob === job) slideHolder.tabReturnJob = null
        }
        if (navState.targetValue != NavigationSuiteScaffoldValue.Visible) navState.show()
    }
    var resetBottomBarForm by rememberSaveable { mutableStateOf(isBottomBarForm) }
    LaunchedEffect(isBottomBarForm) {
        if (resetBottomBarForm == isBottomBarForm) return@LaunchedEffect
        resetBottomBarForm = isBottomBarForm
        slideHolder.wheelGestureActive = false
        scrollLink?.cancelPull?.invoke()
        slideHolder.cancelWheelIdle()
        slideHolder.cancelAnimation()
        headerSlideOffset.floatValue = 0f
        if (!isBottomBarForm) {
            // A hidden bottom bar must not carry over into the rail form, where it would slide the rail out too
            navState.snapTo(NavigationSuiteScaffoldValue.Visible)
        }
    }

    NavigationSuiteScaffold(
        navigationSuiteType = suiteType,
        modifier = modifier.onSizeChanged { size ->
            if (size.height > 0) shellHeightPx = size.height
        },
        state = navState,
        navigationItems = {
            topLevelTabs.forEachIndexed { index, tab ->
                NavigationSuiteItem(
                    selected = index == currentTabIndex,
                    onClick = { onTabSelect(index) },
                    icon = { Icon(painterResource(tab.iconRes), contentDescription = null) },
                    label = { Text(stringResource(tab.labelRes)) },
                    modifier = Modifier.onSizeChanged { size ->
                        if (isBottomBarForm && size.height > 0) bottomBarItemHeightPx = size.height
                    },
                    navigationSuiteType = suiteType,
                )
            }
        },
    ) {
        Scaffold(
            modifier = Modifier
                .then(
                    if (isBottomBarForm && shellHeightPx > 0) {
                        // View-era behavior: the bottom bar only translates in and out; the content
                        // keeps the full window height and owns a fixed bottom padding for the bar.
                        // wrapContentHeight(unbounded = true) keeps the overflowing child top-aligned
                        // instead of letting requiredHeight center it inside the shrinking content slot.
                        Modifier
                            .wrapContentHeight(align = Alignment.Top, unbounded = true)
                            .requiredHeight(shellHeightDp)
                            .fillMaxWidth()
                    } else {
                        Modifier.fillMaxSize()
                    },
                )
                .pointerInput(
                    slideHolder,
                    scheduleWheelSnap,
                    onMouseScrollConsumed,
                    onMouseDragDelta,
                    startMouseFling,
                    snapTopBar,
                    scrollLink,
                    scope,
                    wheelScrollFactorPx,
                    minimumFlingVelocityPx,
                    maximumFlingVelocityPx,
                ) {
                    awaitPointerEventScope {
                        var mouseDown = false
                        var mouseDragging = false
                        var mouseDownY = 0f
                        var mouseLastY = 0f
                        var velocityTracker = VelocityTracker()
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val primaryMouseButton = event.buttons.isPrimaryPressed || !event.buttons.areAnyPressed
                            when (event.type) {
                                PointerEventType.Scroll -> {
                                    // A real wheel gesture is user input: it clears the old-page
                                    // guard, cancels any snap/return, and arms the idle snap.
                                    slideHolder.ignoreStaleScroll = false
                                    slideHolder.wheelGestureActive = true
                                    slideHolder.cancelAnimation()
                                    val scrollDeltaY = event.changes
                                        .firstOrNull { it.type == PointerType.Mouse }
                                        ?.scrollDelta?.y
                                        ?: event.changes.firstOrNull { it.scrollDelta.y != 0f }
                                            ?.scrollDelta?.y
                                        ?: 0f
                                    if (scrollDeltaY < 0f) {
                                        // Negative wheel delta is the pull-down direction; the
                                        // list's mouse-wheel logic drops it at the top in some
                                        // builds instead of forwarding to nested scroll, so feed
                                        // the pull directly from the pointer event.
                                        scrollLink?.pullDelta?.invoke(-scrollDeltaY * wheelScrollFactorPx)
                                    } else if (scrollDeltaY > 0f) {
                                        scrollLink?.cancelPull?.invoke()
                                    }
                                    scheduleWheelSnap()
                                }
                                PointerEventType.Press -> {
                                    slideHolder.cancelMouseFling()
                                    slideHolder.wheelGestureActive = false
                                    scrollLink?.cancelPull?.invoke()
                                    slideHolder.cancelWheelIdle()
                                    val mouseChange = event.changes.firstOrNull { it.type == PointerType.Mouse }
                                    val topBarBottom = headerSlideOffset.floatValue + slideHolder.heightPx
                                    if (
                                        mouseChange != null &&
                                        primaryMouseButton &&
                                        mouseChange.position.y >= topBarBottom &&
                                        scrollLink?.scrollState != null
                                    ) {
                                        mouseDown = true
                                        mouseDragging = false
                                        mouseDownY = mouseChange.position.y
                                        mouseLastY = mouseDownY
                                        velocityTracker.resetTracking()
                                        velocityTracker.addPosition(mouseChange.uptimeMillis, mouseChange.position)
                                        slideHolder.ignoreStaleScroll = false
                                        slideHolder.cancelAnimation()
                                        scope.launch {
                                            scrollLink?.scrollState?.scroll(MutatePriority.UserInput) {}
                                        }
                                    }
                                }
                                PointerEventType.Move -> {
                                    val mouseChange = event.changes.firstOrNull { it.type == PointerType.Mouse }
                                    if (mouseDown && mouseChange != null && primaryMouseButton && mouseChange.pressed) {
                                        velocityTracker.addPosition(mouseChange.uptimeMillis, mouseChange.position)
                                        val y = mouseChange.position.y
                                        if (!mouseDragging) {
                                            if (abs(y - mouseDownY) > 0.5f) {
                                                mouseDragging = true
                                                mouseLastY = mouseDownY
                                            }
                                        }
                                        if (mouseDragging) {
                                            val dy = y - mouseLastY
                                            mouseLastY = y
                                            if (dy != 0f) {
                                                onMouseDragDelta(dy)
                                                mouseChange.consume()
                                            }
                                        }
                                    }
                                }
                                PointerEventType.Release -> {
                                    if (mouseDown) {
                                        if (mouseDragging) {
                                            val mouseChange = event.changes.firstOrNull { it.type == PointerType.Mouse }
                                            mouseChange?.let {
                                                velocityTracker.addPosition(it.uptimeMillis, it.position)
                                            }
                                            val flingVelocity = -velocityTracker.calculateVelocity(
                                                Velocity(maximumFlingVelocityPx, maximumFlingVelocityPx),
                                            ).y
                                            scrollLink?.releasePull?.invoke()
                                            val state = scrollLink?.scrollState
                                            val canFling = state != null &&
                                                abs(flingVelocity) >= minimumFlingVelocityPx &&
                                                if (flingVelocity > 0f) {
                                                    state.canScrollForward
                                                } else {
                                                    state.canScrollBackward
                                                }
                                            if (canFling) {
                                                startMouseFling(state, flingVelocity)
                                            } else {
                                                snapTopBar()
                                            }
                                        }
                                        mouseDown = false
                                        mouseDragging = false
                                        velocityTracker.resetTracking()
                                    }
                                }
                                else -> Unit
                            }
                        }
                    }
                }
                .nestedScroll(headerSlideConnection)
                .nestedScroll(bottomBarScrollConnection),
            topBar = {
                AppShellTopBar(
                    slideOffsetPx = { headerSlideOffset.floatValue },
                    onMeasuredHeight = { height ->
                        val newHeight = height.toFloat()
                        slideHolder.heightPx = newHeight
                        if (savedTopBarHeight != newHeight) {
                            headerSlideOffset.floatValue = TopBarSlide.scaleOffsetForHeight(
                                headerSlideOffset.floatValue,
                                savedTopBarHeight,
                                newHeight,
                            )
                            savedTopBarHeight = newHeight
                        }
                        if (initialTopBarCollapsed && !slideHolder.previewCollapseApplied) {
                            slideHolder.previewCollapseApplied = true
                            headerSlideOffset.floatValue = -newHeight
                        }
                    },
                )
            },
        ) { innerPadding ->
            val layoutDirection = LocalLayoutDirection.current
            // The top bar translates instead of shrinking, so its expanded height stays fixed
            val liveTop = innerPadding.calculateTopPadding()
            val shellContentPadding = PaddingValues(
                start = innerPadding.calculateStartPadding(layoutDirection),
                top = liveTop,
                end = innerPadding.calculateEndPadding(layoutDirection),
                // View-era bottom padding: in the bottom bar form the full NavigationBar height
                // stays fixed regardless of show/hide; the rail form keeps the system bottom inset.
                bottom = if (isBottomBarForm) {
                    bottomBarHeightDp
                } else {
                    innerPadding.calculateBottomPadding()
                },
            )
            CompositionLocalProvider(
                LocalShellContentPadding provides shellContentPadding,
                content = content,
            )
        }
    }
}

@Composable
private fun AppShellTopBar(
    slideOffsetPx: () -> Float, // draw-only rigid translation, read during the draw phase
    onMeasuredHeight: (Int) -> Unit, // measured block height including the status bar inset area
    modifier: Modifier = Modifier,
) {
    // the app name, as the legacy default title bar showed it; the debug variant renames the
    // app through its own source set, so no build-variant branching is needed here
    // legacy AppBarLayout: android:background="?attr/colorSurfaceContainer", same slot
    TopAppBar(
        title = { Text(stringResource(R.string.app_name)) },
        modifier = modifier
            .graphicsLayer { translationY = slideOffsetPx() }
            .onSizeChanged { size -> onMeasuredHeight(size.height) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    )
}

// The preview's stand-in page; the shell padding is read from the CompositionLocal, the same road
// the real pages take
@Composable
private fun AppRootShellPreviewPage() {
    MyModelListContent(
        models = previewModels,
        isRefreshing = false,
        onRefresh = {},
        scrollBarMode = ScrollBarMode.None,
        shellContentPadding = LocalShellContentPadding.current,
    )
}

// The preview hands the bars their starting state: the shell resets them only on a tab switch or
// a form change, so a collapsed state stays collapsed for the whole preview
@Composable
private fun AppRootShellPreviewContent(collapseTopBar: Boolean, hideNavigation: Boolean) {
    AppTheme {
        AppRootShell(
            currentTabIndex = 0,
            onTabSelect = {},
            navState = rememberNavigationSuiteScaffoldState(
                if (hideNavigation) NavigationSuiteScaffoldValue.Hidden else NavigationSuiteScaffoldValue.Visible,
            ),
            initialTopBarCollapsed = collapseTopBar,
            content = { AppRootShellPreviewPage() },
        )
    }
}

// The preview feeds the shell the sample list page (previewModels, the same data the other list
// previews use) instead of a NavDisplay: enough to see the bars + tab selection + insets wiring
@Preview(name = "Compact", widthDp = 360, heightDp = 640, showBackground = true)
@Preview(name = "Compact Dark", widthDp = 360, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "Medium", widthDp = 802, heightDp = 640, showBackground = true)
@Preview(name = "Medium Dark", widthDp = 802, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "Expanded", widthDp = 1280, heightDp = 800, showBackground = true)
@Preview(name = "Expanded Dark", widthDp = 1280, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun AppRootShellPreview() {
    AppRootShellPreviewContent(collapseTopBar = false, hideNavigation = false)
}

// Bars collapsed (D6b): on the compact width both bars are hidden while the list keeps the
// fixed View-era NavigationBar bottom padding; in the rail form the top bar is collapsed while the rail stays
@Preview(name = "Compact Bars Collapsed", widthDp = 360, heightDp = 640, showBackground = true)
@Preview(name = "Compact Bars Collapsed Dark", widthDp = 360, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun AppRootShellPreviewBarsCollapsed() {
    AppRootShellPreviewContent(collapseTopBar = true, hideNavigation = true)
}

@Preview(name = "Medium Top Bar Collapsed", widthDp = 802, heightDp = 640, showBackground = true)
@Preview(name = "Medium Top Bar Collapsed Dark", widthDp = 802, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun AppRootShellPreviewRailTopBarCollapsed() {
    AppRootShellPreviewContent(collapseTopBar = true, hideNavigation = false)
}
