package net.imknown.android.forefrontinfo.ui

import android.content.res.Configuration
import androidx.activity.compose.LocalActivity
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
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
import net.imknown.android.forefrontinfo.R
import net.imknown.android.forefrontinfo.base.ScrollBarMode
import net.imknown.android.forefrontinfo.ui.base.adaptive.AppWidthClass
import net.imknown.android.forefrontinfo.ui.base.adaptive.currentAppWindowLayout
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

    AppRootShell(
        currentTabIndex = selectedTabIndex, // state down: which tab is selected/rendered
        widthClass = currentAppWindowLayout().widthClass,
        onTabSelect = { currentTabIndex = it }, // event up: click only changes state, rendering follows
        modifier = modifier,
    ) { contentModifier -> // the modifier carries the Scaffold insets so content consumes them in one line
        NavDisplay(
            entries = decoratedEntries[selectedTabIndex], // render only the entries of the currently selected tab stack
            onBack = { activity?.finish() }, // keep legacy behavior: back from any tab exits directly
            modifier = contentModifier,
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
 */
@Composable
private fun AppRootShell(
    currentTabIndex: Int,
    onTabSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    widthClass: AppWidthClass = AppWidthClass.Compact,
    content: @Composable (Modifier) -> Unit, // the current page; receives the modifier pre-loaded with innerPadding
) {
    // Keep a single Row and a single Scaffold at fixed positions across width classes so the page
    // content slot is never swapped between two Scaffolds (two Scaffold subcompositions used to
    // overlap during a branch change and collide on SaveableStateProvider keys).
    Row(modifier = modifier) {
        if (widthClass != AppWidthClass.Compact) {
            // Route A (self-built shell): fixed rail on the start side of the page.
            NavigationRail {
                topLevelTabs.forEachIndexed { index, tab ->
                    NavigationRailItem(
                        selected = index == currentTabIndex,
                        onClick = { onTabSelect(index) },
                        icon = { Icon(painterResource(tab.iconRes), contentDescription = null) },
                        label = { Text(stringResource(tab.labelRes)) },
                    )
                }
            }
        }
        Scaffold(
            modifier = Modifier.weight(1f),
            topBar = { AppShellTopBar() },
            bottomBar = {
                if (widthClass == AppWidthClass.Compact) {
                    NavigationBar { // = the M3 counterpart of the legacy BottomNavigationView
                        topLevelTabs.forEachIndexed { index, tab ->
                            NavigationBarItem(
                                selected = index == currentTabIndex, // selected state is driven by state
                                onClick = { onTabSelect(index) }, // click only reports up, rendering follows
                                // 图标 drawable 本体是纯黑 (fillColor 硬编码): 实际颜色完全依赖 Icon 默认 tint
                                // (LocalContentColor), 勿放到无 tint 的载体 (如裸 Image), 否则深浅色都不对
                                icon = { Icon(painterResource(tab.iconRes), contentDescription = null) },
                                label = { Text(stringResource(tab.labelRes)) },
                            )
                        }
                    }
                }
            },
        ) { innerPadding -> // avoidance amounts computed by Scaffold (top + bottom bars + system bars), end of the manual insets era
            content(Modifier.padding(innerPadding))
        }
    }
}

@Composable
private fun AppShellTopBar() {
    // the app name, as the legacy default title bar showed it; the debug variant renames the
    // app through its own source set, so no build-variant branching is needed here
    // legacy AppBarLayout: android:background="?attr/colorSurfaceContainer", same slot
    TopAppBar(
        title = { Text(stringResource(R.string.app_name)) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    )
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
    val containerWidthPx = LocalWindowInfo.current.containerSize.width
    val windowWidthDp = with(LocalDensity.current) { containerWidthPx.toDp().value }
    val widthClass = when {
        windowWidthDp < 600f -> AppWidthClass.Compact
        windowWidthDp < 840f -> AppWidthClass.Medium
        else -> AppWidthClass.Expanded
    }
    AppTheme {
        AppRootShell(
            currentTabIndex = 0,
            onTabSelect = {},
            widthClass = widthClass,
        ) { modifier ->
            MyModelListContent(
                models = previewModels,
                isRefreshing = false,
                onRefresh = {},
                scrollBarMode = ScrollBarMode.None,
                modifier = modifier,
            )
        }
    }
}
