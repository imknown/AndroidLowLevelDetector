package net.imknown.android.forefrontinfo.ui

import android.content.res.Configuration
import androidx.activity.compose.LocalActivity
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.TopAppBarState
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldState
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldValue
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.adaptive.navigationsuite.rememberNavigationSuiteScaffoldState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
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
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch
import net.imknown.android.forefrontinfo.R
import net.imknown.android.forefrontinfo.base.ScrollBarMode
import net.imknown.android.forefrontinfo.ui.base.adaptive.BarVisibilitySignal
import net.imknown.android.forefrontinfo.ui.base.adaptive.BarVisibilityState
import net.imknown.android.forefrontinfo.ui.base.list.LocalShellContentPadding
import net.imknown.android.forefrontinfo.ui.base.list.MyModelListContent
import net.imknown.android.forefrontinfo.ui.base.list.MyModelListScreen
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

// Debounce for hiding the bottom bar: the same-direction scroll has to add up to this much before
// a signal fires (D6a, "small same-direction accumulation")
private val BottomBarScrollThreshold = 24.dp

// Remembers the inner Scaffold's top padding as measured while the top bar was fully expanded.
// A plain holder on purpose: the Scaffold content slot recomposes on every frame of a collapse
// animation, and writing an observable state there would schedule an extra recomposition pass.
private class ExpandedTopPadding {
    var value: Dp? = null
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

    // Turn the keys in each stack into decorated, renderable entries, one pass per tab
    val decoratedEntries = topLevelTabs.map { tab ->
        rememberDecoratedNavEntries(
            backStack = backStacks.getValue(tab.key), // this tab's own stack
            entryDecorators = entryDecorators, // decorator list
            // The four providers with identical content are deliberate: each back stack only
            // ever looks up its own key, so the other three registrations are never resolved
            entryProvider = entryProvider { // key -> UI mapping DSL
                entry<HomeKey> { MyModelListScreen(metroViewModel<HomeViewModel>()) } // explicit type (reified generic): MyModelListScreen takes the abstract BaseListViewModel
                entry<OthersKey> { MyModelListScreen(metroViewModel<OthersViewModel>()) } // explicit type (reified generic): the factory map only registers the concrete class (asking for the abstract BaseListViewModel crashes)
                entry<PropKey> { MyModelListScreen(metroViewModel<PropViewModel>()) } // explicit type (reified generic): the factory map only registers the concrete class (asking for the abstract BaseListViewModel crashes)
                entry<SettingsKey> { SettingsScreen(metroViewModel<SettingsViewModel>()) } // explicit type (reified generic): the factory map is looked up by KClass (SettingsScreen takes the concrete type)
            }, // the ViewModel composable is called inside the entry content -> automatically scoped to that entry (the ViewModelStore decorator)
        )
    }

    // Pages fill the shell's content slot and fold LocalShellContentPadding into their own
    // contentPadding
    AppRootShell(
        currentTabIndex = selectedTabIndex, // state down: which tab is selected/rendered
        onTabSelect = { currentTabIndex = it }, // event up: click only changes state, rendering follows
        modifier = modifier,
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
 */
@Composable
private fun AppRootShell(
    currentTabIndex: Int,
    onTabSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    // Hoisted with defaults so previews can start from the collapsed bars; production never passes them
    topBarState: TopAppBarState = rememberTopAppBarState(),
    navState: NavigationSuiteScaffoldState = rememberNavigationSuiteScaffoldState(NavigationSuiteScaffoldValue.Visible),
    content: @Composable () -> Unit, // the current page; fills the slot and reads LocalShellContentPadding
) {
    // Selected shell: library default navigationSuiteType picks M3 Expressive navigation components
    // (ShortNavigationBarCompact/Medium or WideNavigationRailCollapsed) and follows library updates.
    val suiteType = NavigationSuiteScaffoldDefaults.navigationSuiteType(currentWindowAdaptiveInfoV2())
    // Both short navigation bar types are a bottom bar; the wide rail is not, and the rail never hides
    val isBottomBarForm = suiteType == NavigationSuiteType.ShortNavigationBarCompact ||
        suiteType == NavigationSuiteType.ShortNavigationBarMedium

    // Official enter-always: the bar collapses as the content is pulled up and expands as it is
    // pulled down; snap and fling settle with the library's own specs (D6a)
    val topScroll = TopAppBarDefaults.enterAlwaysScrollBehavior(topBarState)

    // Built once per density: the threshold is in pixels
    val density = LocalDensity.current
    val barVisibility = remember(density) {
        BarVisibilityState(with(density) { BottomBarScrollThreshold.toPx() })
    }
    val scope = rememberCoroutineScope()

    // hide()/show()/snapTo() are suspend functions and the scroll callback is not a suspend
    // context, so they go through scope.launch
    val bottomBarScrollConnection = remember(barVisibility, navState, isBottomBarForm) {
        object : NestedScrollConnection {
            // Watches the direction only and never consumes an offset (returns Offset.Zero): the
            // top bar, pull-to-refresh and the lists keep their own deltas
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                when (barVisibility.onScrollDelta(consumed.y, isBottomBarForm)) {
                    BarVisibilitySignal.Hide -> if (navState.targetValue != NavigationSuiteScaffoldValue.Hidden) {
                        // De-duplicates against the library's targetValue; a local boolean copy would drift from it
                        scope.launch { navState.hide() }
                    }
                    BarVisibilitySignal.Show -> if (navState.targetValue != NavigationSuiteScaffoldValue.Visible) {
                        scope.launch { navState.show() }
                    }
                    BarVisibilitySignal.Reset, null -> Unit
                }
                return Offset.Zero
            }
        }
    }

    // Both resets run only on a real change. A restore (rotation, process death) composes this
    // shell from scratch with the tab index and the form already restored by rememberSaveable;
    // an unguarded LaunchedEffect would reset there too and undo the bar state it just brought back.
    var resetTabIndex by rememberSaveable { mutableIntStateOf(currentTabIndex) }
    LaunchedEffect(currentTabIndex) {
        if (resetTabIndex == currentTabIndex) return@LaunchedEffect
        resetTabIndex = currentTabIndex
        barVisibility.onTabSwitch()
        // The top bar state lives in the shell and is not rebuilt on a tab switch, so reset it by
        // hand; both are public writable properties of the official state
        topBarState.heightOffset = 0f
        topBarState.contentOffset = 0f
        if (navState.targetValue != NavigationSuiteScaffoldValue.Visible) navState.show()
    }
    var resetBottomBarForm by rememberSaveable { mutableStateOf(isBottomBarForm) }
    LaunchedEffect(isBottomBarForm) {
        if (resetBottomBarForm == isBottomBarForm) return@LaunchedEffect
        resetBottomBarForm = isBottomBarForm
        // Drop a same-direction sum left over from the other form: it says nothing about this one
        // (onScrollDelta only clears while not in the bottom bar form)
        barVisibility.onScrollDelta(0f, isBottomBarForm = false)
        if (!isBottomBarForm) {
            // A hidden bottom bar must not carry over into the rail form, where it would slide the rail out too
            topBarState.heightOffset = 0f
            topBarState.contentOffset = 0f
            navState.snapTo(NavigationSuiteScaffoldValue.Visible)
        }
    }

    val expandedTop = remember { ExpandedTopPadding() }

    NavigationSuiteScaffold(
        navigationSuiteType = suiteType,
        modifier = modifier,
        state = navState,
        navigationItems = {
            topLevelTabs.forEachIndexed { index, tab ->
                NavigationSuiteItem(
                    selected = index == currentTabIndex,
                    onClick = { onTabSelect(index) },
                    icon = { Icon(painterResource(tab.iconRes), contentDescription = null) },
                    label = { Text(stringResource(tab.labelRes)) },
                    navigationSuiteType = suiteType,
                )
            }
        },
    ) {
        Scaffold(
            // The first connection is the official top bar's: it consumes the scroll first in
            // pre-scroll to collapse itself. The second only watches the consumed scroll to drive the bottom bar
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(topScroll.nestedScrollConnection)
                .nestedScroll(bottomBarScrollConnection),
            topBar = { AppShellTopBar(scrollBehavior = topScroll) },
        ) { innerPadding ->
            val layoutDirection = LocalLayoutDirection.current
            // With a scrollBehavior the top bar measures smaller as it collapses, so the live
            // innerPadding.top shrinks frame by frame. The pages get a fixed value instead: the
            // record while it exists, and the same value reconstructed from the height offset on a
            // restore that brings back a collapsed bar.
            val topBarHeightOffset = topBarState.heightOffset
            val liveTop = innerPadding.calculateTopPadding()
            if (topBarHeightOffset == 0f) expandedTop.value = liveTop
            val shellContentPadding = PaddingValues(
                start = innerPadding.calculateStartPadding(layoutDirection),
                top = expandedTop.value ?: (liveTop - topBarHeightOffset.dp),
                end = innerPadding.calculateEndPadding(layoutDirection),
                // Live on purpose: 0 above a shown or animating bottom bar, the system navigation
                // bar inset once it is fully hidden or in the rail form (D6b, states a/b/c)
                bottom = innerPadding.calculateBottomPadding(),
            )
            CompositionLocalProvider(
                LocalShellContentPadding provides shellContentPadding,
                content = content,
            )
        }
    }
}

@Composable
private fun AppShellTopBar(scrollBehavior: TopAppBarScrollBehavior? = null) {
    // the app name, as the legacy default title bar showed it; the debug variant renames the
    // app through its own source set, so no build-variant branching is needed here
    // legacy AppBarLayout: android:background="?attr/colorSurfaceContainer", same slot
    TopAppBar(
        title = { Text(stringResource(R.string.app_name)) },
        scrollBehavior = scrollBehavior,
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
    // Previews have no system bars, so the top bar's collapse amount is its own expanded height
    val collapsedHeightOffset = with(LocalDensity.current) { -TopAppBarDefaults.TopAppBarExpandedHeight.toPx() }
    AppTheme {
        AppRootShell(
            currentTabIndex = 0,
            onTabSelect = {},
            topBarState = rememberTopAppBarState(
                initialHeightOffsetLimit = collapsedHeightOffset,
                initialHeightOffset = if (collapseTopBar) collapsedHeightOffset else 0f,
            ),
            navState = rememberNavigationSuiteScaffoldState(
                if (hideNavigation) NavigationSuiteScaffoldValue.Hidden else NavigationSuiteScaffoldValue.Visible,
            ),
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

// Bars collapsed (D6b): on the compact width both bars are hidden and the list runs to the top
// and bottom edges; in the rail form the top bar is collapsed while the rail stays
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
