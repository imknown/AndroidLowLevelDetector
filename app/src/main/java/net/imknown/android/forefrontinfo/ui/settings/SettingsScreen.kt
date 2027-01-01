package net.imknown.android.forefrontinfo.ui.settings

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.nonInteractiveScrollbar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isFinite
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import net.imknown.android.forefrontinfo.R
import net.imknown.android.forefrontinfo.base.ScrollBarMode
import net.imknown.android.forefrontinfo.ui.base.adaptive.currentAppWindowLayout
import net.imknown.android.forefrontinfo.ui.base.adaptive.interactionStates
import net.imknown.android.forefrontinfo.ui.base.ext.toast
import net.imknown.android.forefrontinfo.ui.base.list.LocalScrollBarMode
import net.imknown.android.forefrontinfo.ui.base.list.LocalShellContentPadding
import net.imknown.android.forefrontinfo.ui.base.list.ShellListScrollLink
import net.imknown.android.forefrontinfo.ui.settings.repository.SettingsRepository
import net.imknown.android.forefrontinfo.ui.theme.AppTheme

/**
 * Settings page: there is no official Compose Preference library yet (androidx.preference stopped at 1.2.1),
 * so the UI is hand-written from plain M3 components, mirroring how Now in Android builds its settings screen.
 * Storage untouched: the same SharedPreferences stays the persisted layer, so existing user
 * preferences carry over as-is.
 * State hoisting: all four preference rows read the store through the ViewModel's flows, and
 * this function only collects state and wires callbacks; all UI lives in [SettingsContent]
 * (pure data, previewable).
 */
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier,
    scrollLink: ShellListScrollLink? = null, // shell snap animation scrolls this list along with the top bar
) {
    val context = LocalContext.current

    // Current preference values: all four rows read the store (via the ViewModel's hot
    // flow, the persisted value on the first frame), and this function only collects state
    // and forwards events
    val themeValue by viewModel.themeValue.collectAsStateWithLifecycle()
    val scrollBarValue by viewModel.scrollBarValue.collectAsStateWithLifecycle()
    val allowNetwork by viewModel.allowNetwork.collectAsStateWithLifecycle()
    val outdatedOrderFirst by viewModel.outdatedOrderFirst.collectAsStateWithLifecycle()

    // Version info: mirrors the legacy Fragment ("subscribe + init once"; the ViewModel guards re-entry)
    val version by viewModel.version.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.setBuiltInDataVersion(context.packageManager, context.packageName)
    }

    // App-wide preference, not page data: owned by the store (provided via LocalScrollBarMode at
    // the root) and the content stays pure-data
    val scrollBarMode by LocalScrollBarMode.current.collectAsStateWithLifecycle()

    // The shell's content slot padding, forwarded to the pure-data content composable
    val shellContentPadding = LocalShellContentPadding.current

    SettingsContent(
        themeValue = themeValue,
        scrollBarValue = scrollBarValue,
        scrollBarMode = scrollBarMode,
        allowNetwork = allowNetwork,
        outdatedOrderFirst = outdatedOrderFirst,
        version = version,
        onThemeSelect = { value ->
            viewModel.setTheme(value) // event up to the store: SP written once, the setter publishes into the flow synchronously, so this row and AppTheme recompose, no Activity recreate
        },
        onScrollBarSelect = { value ->
            viewModel.setScrollBarMode(value) // event up to the store: SP written once, the setter publishes synchronously, so this row and every list page's indicator update at once
        },
        onAllowNetworkChange = { value ->
            viewModel.setAllowNetworkData(value) // event up: SP written once, the setter publishes synchronously
        },
        onOutdatedOrderChange = { value ->
            viewModel.setOutdatedOrderFirst(value) // event up: SP written once, the setter publishes synchronously, and Home observes the store's flow, no broadcast
        },
        onVersionClick = {
            viewModel.getVersionClickedMessage()?.let { // the 7-tap easter-egg logic lives in the ViewModel, reused as-is
                context.toast(it)
            }
        },
        shellContentPadding = shellContentPadding,
        modifier = modifier,
        scrollLink = scrollLink,
    )
}

@Composable
private fun SettingsContent(
    themeValue: String, // current theme stored value
    scrollBarValue: String, // current scroll bar stored value
    scrollBarMode: ScrollBarMode, // the app-wide preference; decides whether this page draws the indicator
    allowNetwork: Boolean, // allow-network-data switch
    outdatedOrderFirst: Boolean, // outdated-order-by-package-name switch
    version: SettingsRepository.Version?, // version info, null until the ViewModel loads it once
    onThemeSelect: (String) -> Unit, // all events go up (dumb component, keeps no state)
    onScrollBarSelect: (String) -> Unit,
    onAllowNetworkChange: (Boolean) -> Unit,
    onOutdatedOrderChange: (Boolean) -> Unit,
    onVersionClick: () -> Unit,
    modifier: Modifier = Modifier,
    shellContentPadding: PaddingValues = PaddingValues(), // the shell's content slot padding (top bar, bottom bar, system bars); zero = edge to edge
    scrollLink: ShellListScrollLink? = null, // registers the list state for the shell's snap animation
) {
    val context = LocalContext.current

    var showThemeDialog by rememberSaveable { mutableStateOf(false) }
    var showScrollBarDialog by rememberSaveable { mutableStateOf(false) }

    val groupSpacing = dimensionResource(R.dimen.item_divider_space_vertical)
    val groupHorizontalPadding = dimensionResource(R.dimen.item_divider_space_horizontal)
    // Divider = surfaceContainer: one step off both the card (surfaceBright) and the page, so it
    // reads as a groove; the system Expressive settings draw the same thing (measured on the
    // reference screenshot: a 1-2dp line about 13 points of luminance below the card)
    val dividerColor = MaterialTheme.colorScheme.surfaceContainer
    val dividerThickness = 1.5.dp

    val listState = rememberLazyListState()
    val indicatorState = listState.scrollIndicatorState

    DisposableEffect(scrollLink, listState) {
        if (scrollLink != null) scrollLink.scrollState = listState
        onDispose {
            if (scrollLink?.scrollState === listState) scrollLink.scrollState = null
        }
    }
    val layoutDirection = LocalLayoutDirection.current

    val windowLayout = currentAppWindowLayout()
    // ListItem morphs to its focused shape (16dp default) on focus; the ring must follow that shape.
    val settingsRowFocusShape = ListItemDefaults.shapes().focusedShape

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer), // page background = same as the first three list pages
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                // D5: Medium and Expanded cap the settings column at 840dp and center it; Compact has no cap
                .then(
                    if (windowLayout.settingsMaxWidth.isFinite) {
                        Modifier.widthIn(max = windowLayout.settingsMaxWidth)
                    } else {
                        Modifier
                    }
                )
                .fillMaxSize()
                .then(
                    if (scrollBarMode.drawsScrollBar && indicatorState != null) {
                        Modifier.nonInteractiveScrollbar(indicatorState, Orientation.Vertical)
                    } else {
                        Modifier
                    }
                ),
            // horizontal 12dp is part of the content design (not insets compensation).
            // The bars and system bars are avoided through the shell padding (the shell Scaffold's
            // innerPadding), merged in here; the category headers carry their own top padding, so none is added on top
            contentPadding = PaddingValues(
                start = shellContentPadding.calculateStartPadding(layoutDirection) + groupHorizontalPadding,
                top = shellContentPadding.calculateTopPadding(),
                end = shellContentPadding.calculateEndPadding(layoutDirection) + groupHorizontalPadding,
                bottom = shellContentPadding.calculateBottomPadding() + groupSpacing,
            ),
        ) {
            item { SettingsCategoryHeader(R.string.interface_title) }
            item {
                SettingsGroup(
                    modifier = Modifier.padding(bottom = groupSpacing)
                ) {
                    SettingsChoiceRow(
                        title = R.string.interface_themes_title,
                        summary = R.string.interface_themes_summary,
                        onClick = { showThemeDialog = true },
                    )
                    HorizontalDivider(color = dividerColor, thickness = dividerThickness)
                    SettingsChoiceRow(
                        title = R.string.interface_scroll_bar_title,
                        summary = R.string.interface_scroll_bar_summary,
                        onClick = { showScrollBarDialog = true },
                    )
                }
            }
            item { SettingsCategoryHeader(R.string.function_title) }
            item {
                SettingsGroup(
                    modifier = Modifier.padding(bottom = groupSpacing)
                ) {
                    SettingsSwitchRow(
                        title = R.string.function_allow_network_data_title,
                        summary = R.string.function_allow_network_data_summary,
                        checked = allowNetwork,
                        onCheckedChange = onAllowNetworkChange,
                    )
                    HorizontalDivider(color = dividerColor, thickness = dividerThickness)
                    SettingsSwitchRow(
                        title = R.string.function_outdated_target_order_by_package_name_first_title,
                        summary = R.string.function_outdated_target_order_by_package_name_first_summary,
                        checked = outdatedOrderFirst,
                        onCheckedChange = onOutdatedOrderChange,
                    )
                }
            }
            item { SettingsCategoryHeader(R.string.about_title) }
            item {
                SettingsGroup {
                    settingsLinks.forEachIndexed { index, link ->
                        if (index > 0) {
                            HorizontalDivider(color = dividerColor, thickness = dividerThickness)
                        }
                        val uri = stringResource(link.uri) // resolved during composition: click callbacks are not a composable context
                        val interactionSource = remember { MutableInteractionSource() }
                        ListItem(
                            onClick = { openInExternal(context, uri) },
                            modifier = Modifier.interactionStates(
                                interactionSource,
                                settingsRowFocusShape,
                            ),
                            supportingContent = { Text(stringResource(link.summary)) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            interactionSource = interactionSource,
                        ) {
                            Text(stringResource(link.title))
                        }
                    }
                    HorizontalDivider(color = dividerColor, thickness = dividerThickness)
                    val versionInteractionSource = remember { MutableInteractionSource() }
                    ListItem(
                        onClick = onVersionClick,
                        modifier = Modifier.interactionStates(
                            versionInteractionSource,
                            settingsRowFocusShape,
                        ),
                        supportingContent = {
                            version?.let { v ->
                                Text(
                                    stringResource(
                                        v.id,
                                        v.versionName, v.versionCode, v.assetLldVersion,
                                        v.distributor, v.installer, v.firstInstallTime, v.lastUpdateTime,
                                    )
                                )
                            }
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        interactionSource = versionInteractionSource,
                    ) {
                        Text(stringResource(R.string.about_version_title))
                    }
                }
            }
        }
    }

    if (showThemeDialog) {
        // the arrays only matter while the dialog is open: declaring them inside the sole consumer skips the resource reads entirely when closed
        val themeLabels = rememberPersistentStringArray(R.array.themeKeys)
        val themeValues = rememberPersistentStringArray(R.array.themeValues)
        SettingsChoiceDialog(
            title = stringResource(R.string.interface_themes_title),
            labels = themeLabels,
            values = themeValues,
            selected = themeValue,
            onSelect = { value ->
                onThemeSelect(value)
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false },
        )
    }
    if (showScrollBarDialog) {
        val scrollBarLabels = rememberPersistentStringArray(R.array.scrollBarKeys)
        val scrollBarValues = rememberPersistentStringArray(R.array.scrollBarValues)
        SettingsChoiceDialog(
            title = stringResource(R.string.interface_scroll_bar_title),
            labels = scrollBarLabels,
            values = scrollBarValues,
            selected = scrollBarValue,
            onSelect = { value ->
                onScrollBarSelect(value)
                showScrollBarDialog = false
            },
            onDismiss = { showScrollBarDialog = false },
        )
    }
}

/**
 * Grouped rounded container: surfaceBright background (= the MyModelCard card color of the first
 * three pages) + medium corner shape (= the default Card shape), matching the list pages.
 */
@Composable
private fun SettingsGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceBright, MaterialTheme.shapes.medium)
            .clip(MaterialTheme.shapes.medium)
            .fillMaxWidth(),
        content = content,
    )
}

@Composable
private fun SettingsChoiceRow(
    @StringRes title: Int,
    @StringRes summary: Int, // static text (same as the legacy XML app:summary)
    onClick: () -> Unit,
    modifier: Modifier = Modifier, // conventional parameter: caller constraints
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focusShape = ListItemDefaults.shapes().focusedShape
    ListItem(
        onClick = onClick,
        modifier = modifier.interactionStates(interactionSource, focusShape),
        supportingContent = { Text(stringResource(summary)) },
        // transparent so the group background shows through; the ListItem carries the click, the
        // ripple and the shape, not its own container
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        interactionSource = interactionSource,
    ) {
        Text(stringResource(title))
    }
}

// stringArrayResource caches nothing: it re-reads the resource on every call and returns a fresh Array, so
// converting at the call site rebuilds the array and its copy each time the dialog branch recomposes.
// The key is the resource id plus LocalConfiguration.current, not the Resources object: a configuration change
// does not necessarily swap the Resources instance (LocalResources invalidates its readers by reading
// LocalConfiguration), while AndroidComposeView installs a deep copy of the Configuration on every real
// change, which is exactly what lets consumers use it as a key.
@Composable
private fun rememberPersistentStringArray(@ArrayRes id: Int): PersistentList<String> {
    val resources = LocalResources.current
    val configuration = LocalConfiguration.current
    return remember(id, configuration) { resources.getStringArray(id).toPersistentList() }
}

// D5: mirrors Material 3 BasicAlertDialog's DialogMaxWidth (the library already caps at 280dp..560dp); kept as the explicit shared cap.
private val CHOICE_DIALOG_MAX_WIDTH = 560.dp

@Composable
private fun SettingsChoiceDialog(
    title: String, // resolved to a string by the caller
    labels: PersistentList<String>, // display labels (translatable); PersistentList is stable, Array is not
    values: PersistentList<String>, // stored values (translatable=false, never change)
    selected: String, // currently selected value (drives the RadioButton states)
    onSelect: (String) -> Unit, // selection event goes up
    onDismiss: () -> Unit, // dismiss event goes up
) {
    // Pair each label with its value once per input change, not on every recomposition of the dialog
    val options = remember(labels, values) { labels.zip(values) }
    // D5: a custom BasicAlertDialog shell instead of AlertDialog. AlertDialog pads every slot by 24dp, so a row
    // inside its text slot draws its ripple 24dp away from the dialog edges. Here only the content is padded and
    // each option row spans the full dialog width, so its ripple reaches the left and right edges and is clipped
    // by the Surface shape. The colors, shape and type scale mirror AlertDialogDefaults and its text slot.
    BasicAlertDialog(
        onDismissRequest = onDismiss, // tap outside or system back = dismiss
        modifier = Modifier
            .widthIn(max = CHOICE_DIALOG_MAX_WIDTH)
            // D9: Esc closes the dialog and is consumed in the preview pass; the dialog is its
            // own window, so focus stays inside and Esc never reaches the page behind it.
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.key != Key.Escape) return@onPreviewKeyEvent false
                if (keyEvent.type == KeyEventType.KeyDown) onDismiss()
                true
            },
    ) {
        Surface(
            shape = AlertDialogDefaults.shape,
            color = AlertDialogDefaults.containerColor,
            tonalElevation = AlertDialogDefaults.TonalElevation,
        ) {
            Column {
                Text(
                    text = title,
                    modifier = Modifier.padding(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 16.dp),
                    style = MaterialTheme.typography.headlineSmall,
                    color = AlertDialogDefaults.titleContentColor,
                )
                Column(
                    modifier = Modifier.weight(1f, fill = false) // keeps AlertDialog's weighted text slot at tight heights
                        .selectableGroup() // makes TalkBack announce the rows as a radio group ("1 of 3" position info)
                        .padding(bottom = 24.dp), // gap between the option list and the cancel button
                ) {
                    options.forEach { [label, value] -> // (label, value) pairs; Kotlin 2.4 positional destructuring uses brackets
                        val interactionSource = remember { MutableInteractionSource() }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                // Option rows are full-width rectangles clipped by the dialog Surface shape.
                                .interactionStates(interactionSource, RectangleShape)
                                .semantics(mergeDescendants = true) {} // title and selected state announce as one focus, same as the switch rows
                                .selectable( // selectable, not clickable: it carries the selected state for TalkBack
                                    selected = value == selected,
                                    role = Role.RadioButton,
                                    interactionSource = interactionSource,
                                ) { onSelect(value) } // whole row selectable (not just the radio)
                                .padding(horizontal = 24.dp, vertical = 12.dp), // 24dp aligns the radio with the title; the ripple reaches the edges
                            verticalAlignment = Alignment.CenterVertically, // radio and text vertically centered
                        ) {
                            RadioButton(selected = value == selected, onClick = null) // display only, clicks handled by the row
                            Text(
                                text = label,
                                modifier = Modifier.padding(start = 12.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = AlertDialogDefaults.textContentColor,
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, bottom = 24.dp), // cancel button stays 24dp from the dialog edges
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) }
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    @StringRes title: Int,
    @StringRes summary: Int,
    checked: Boolean, // switch state passed in (dumb component, keeps none)
    onCheckedChange: (Boolean) -> Unit, // switch event goes up
    modifier: Modifier = Modifier, // conventional parameter: caller constraints
) {
    // Hand-rolled instead of a ListItem: ListItem reads a wrapping summary as a three-line item and
    // pins its trailing slot to the top, which left both switches off-center. The metrics below are
    // this row's own values (88dp min height, 16dp / 12dp padding, bodyLarge + bodyMedium, 16dp
    // gap).
    // The row is the single tap target, so the ripple starts under the finger even on the switch; a
    // switch handling its own taps would swallow them and ripple inside its own small bounds.
    val interactionSource = remember { MutableInteractionSource() }
    val rowShape = MaterialTheme.shapes.medium
    Row(
        modifier = modifier
            .fillMaxWidth()
            // Clip the toggleable state layer and ripple to the same shape the focus ring uses.
            .clip(rowShape)
            .interactionStates(interactionSource, rowShape)
            .semantics(mergeDescendants = true) {} // title, summary and switch state announce as one row, as ListItem does
            .toggleable(
                value = checked,
                role = Role.Switch,
                interactionSource = interactionSource,
            ) { // toggleable, not clickable: it carries the checked state for TalkBack
                onCheckedChange(it)
            }
            .defaultMinSize(minHeight = 88.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, // the reason this row is not a ListItem
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                stringResource(title), // = Preference title
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                stringResource(summary), // = Preference summary
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Switch(checked = checked, onCheckedChange = null) // display-only: the row's toggleable is the tap target
    }
}

private data class SettingsLink(
    @StringRes val title: Int,
    @StringRes val summary: Int,
    @StringRes val uri: Int,
)

private val settingsLinks = persistentListOf(
    SettingsLink(R.string.about_shop_title, R.string.about_shop_summary, R.string.about_shop_uri),
    SettingsLink(R.string.about_source_title, R.string.about_source_summary, R.string.about_source_uri),
    SettingsLink(R.string.about_privacy_policy_title, R.string.about_privacy_policy_summary, R.string.about_privacy_policy_uri),
    SettingsLink(R.string.about_licenses_title, R.string.about_licenses_summary, R.string.about_licenses_uri),
    SettingsLink(R.string.translation_language_and_translator, R.string.translator_more_info, R.string.translator_website),
)

private fun openInExternal(context: Context, uri: String) {
    val intent = Intent(Intent.ACTION_VIEW, uri.toUri()).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        context.toast(R.string.no_browser_found)
    }
}

/** Category header, mirroring PreferenceCategory. */
@Composable
private fun SettingsCategoryHeader(@StringRes titleRes: Int) {
    Text(
        text = stringResource(titleRes),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp),
    )
}

// The screen function takes a ViewModel and cannot be previewed directly; the preview targets the data-only SettingsContent instead.
// No shell padding passed = both bars collapsed with no system bars, edge to edge
@Preview(name = "Compact", widthDp = 360, heightDp = 640, showBackground = true)
@Preview(name = "Compact Dark", widthDp = 360, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "Medium", widthDp = 802, heightDp = 640, showBackground = true)
@Preview(name = "Medium Dark", widthDp = 802, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "Expanded", widthDp = 1280, heightDp = 800, showBackground = true)
@Preview(name = "Expanded Dark", widthDp = 1280, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun SettingsContentPreview() {
    AppTheme {
        SettingsContent(
            themeValue = "-1",
            scrollBarValue = "1",
            scrollBarMode = ScrollBarMode.Normal, // mirrors scrollBarValue "1"
            allowNetwork = false,
            outdatedOrderFirst = true,
            version = SettingsRepository.Version(
                id = R.string.about_version_summary,
                versionName = "1.18.8",
                versionCode = 73,
                assetLldVersion = "2026-11-28 09:30:15 +0800",
                distributor = "Google Play",
                installer = "com.android.vending",
                firstInstallTime = "2026-01-01 00:00",
                lastUpdateTime = "2026-09-19 00:00",
            ),
            onThemeSelect = {},
            onScrollBarSelect = {},
            onAllowNetworkChange = {},
            onOutdatedOrderChange = {},
            onVersionClick = {},
        )
    }
}
