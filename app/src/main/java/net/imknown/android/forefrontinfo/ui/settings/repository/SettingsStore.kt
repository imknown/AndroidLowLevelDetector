package net.imknown.android.forefrontinfo.ui.settings.repository

import android.content.SharedPreferences
import androidx.core.content.edit
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import net.imknown.android.forefrontinfo.R
import net.imknown.android.forefrontinfo.base.AppThemeMode
import net.imknown.android.forefrontinfo.base.MyApplication
import net.imknown.android.forefrontinfo.base.ScrollBarMode

// The single observable owner of the settings (issues-cn #08): keys defined in one place, one
// entry point each for reads and writes. SharedPreferences stays the persisted truth on disk;
// this class is the single in-memory read/write front: the five read points that each reached
// into SharedPreferences directly switched to observing these flows in ST-02..04.
// Update path: each setter touches SP exactly once and then publishes the new value into the
// flows synchronously, in the same call (publishXxx below, shared with construction-time
// seeding, so the paired raw/enum assignment lives in exactly one place per setting).
// Deliberately NO OnSharedPreferenceChangeListener: SP holds listeners through a weak
// reference, and a listener field only written/read inside <init> is legally eliminated by
// R8's release optimizations (verified in FossRelease usage.txt) — the first GC then collects
// it and every settings write lands in SP but never reaches the flows, which shipped as the
// "settings do nothing" release-only bug. @field:Keep on the listener fixed that, but direct
// publication removes the whole hazard class (weak reference + R8 + apply()'s main-thread
// notification dispatch) instead of pinning one instance of it. This is safe precisely
// because the store is the SSOT: every write to these keys goes through these setters (the
// construction-time migration write-back is the only other writer and seeds inline). If an
// external SP writer ever appears, route it through the store — or reintroduce a listener
// with @field:Keep as a fallback, never as the primary path.
// First resolution is construction, and seeding happens synchronously there; MyApplication
// (the graph's owner) pins that point eagerly in onCreate, where initTheme used to sit,
// so nothing before that point may read the flows.
@SingleIn(AppScope::class)
@Inject
class SettingsStore(private val prefs: SharedPreferences) {

    // region [Keys]
    // Keys and stored values resolved once, centrally (replacing each read point's in-place
    // getMyString): all translatable="false", the stored values are stable, so one
    // construction-time resolution is enough
    private val themeKey = MyApplication.getMyString(R.string.interface_themes_key)
    private val followSystemValue = MyApplication.getMyString(R.string.interface_themes_follow_system_value)
    private val alwaysLightValue = MyApplication.getMyString(R.string.interface_themes_always_light_value)
    private val alwaysDarkValue = MyApplication.getMyString(R.string.interface_themes_always_dark_value)
    private val powerSaverValue = MyApplication.getMyString(R.string.interface_themes_power_saver_value)

    private val scrollBarKey = MyApplication.getMyString(R.string.interface_scroll_bar_key)
    private val noScrollBarValue = MyApplication.getMyString(R.string.interface_no_scroll_bar_value)
    private val normalScrollBarValue = MyApplication.getMyString(R.string.interface_normal_scroll_bar_value)
    private val fastScrollBarValue = MyApplication.getMyString(R.string.interface_fast_scroll_bar_value)

    private val allowNetworkKey = MyApplication.getMyString(R.string.function_allow_network_data_key)
    private val outdatedOrderKey = MyApplication.getMyString(R.string.function_outdated_target_order_by_package_name_first_key)
    // endregion [Keys]

    // Raw stored-value flow: the settings dialog matches its selection against the raw string,
    // kept alongside the enum flow (the pair is updated together in publishTheme /
    // publishScrollBar, one place per setting, no drift)
    val themeValue: StateFlow<String>
        field = MutableStateFlow(followSystemValue)

    // Current-value flow: non-null enum, seeded synchronously at construction, and consumers
    // (AppTheme / MainActivity.isAppDark) read .value before composition and still get the
    // persisted value; no window where a subscriber sees the default (the timing constraint
    // issues-cn #08 hinges on)
    val themeMode: StateFlow<AppThemeMode>
        field = MutableStateFlow(AppThemeMode.FollowSystem)

    val scrollBarValue: StateFlow<String>
        field = MutableStateFlow(noScrollBarValue)

    val scrollBarMode: StateFlow<ScrollBarMode>
        field = MutableStateFlow(ScrollBarMode.None)

    // The boolean switches have no enum shape; the seeded defaults match every read point's
    // default today (false)
    val allowNetworkData: StateFlow<Boolean>
        field = MutableStateFlow(false)

    val outdatedOrderFirst: StateFlow<Boolean>
        field = MutableStateFlow(false)

    // Parsing is verbatim-identical to the replaced setMyTheme / setMyScrollBar when()s:
    // unrecognized values (including the retired "power saver" and null) fall back to follow
    // system / none, and a stored Draggable value still parses as itself (the UI does not draw
    // it yet). Transient params/locals are uniformly named xxxStored, distinct from the public
    // persisted flows xxxValue
    private fun parseThemeMode(themeStored: String?): AppThemeMode = when (themeStored) {
        alwaysLightValue -> AppThemeMode.AlwaysLight
        alwaysDarkValue -> AppThemeMode.AlwaysDark
        else -> AppThemeMode.FollowSystem
    }

    private fun parseScrollBarMode(
        scrollBarStored: String?
    ): ScrollBarMode = when (scrollBarStored) {
        normalScrollBarValue -> ScrollBarMode.Normal
        fastScrollBarValue -> ScrollBarMode.Draggable
        else -> ScrollBarMode.None
    }

    // The single paired-assignment site per enum setting (seeding and setters both funnel
    // here): raw string and parsed enum move together, in the same synchronous call
    private fun publishTheme(themeStored: String) {
        themeValue.value = themeStored
        themeMode.value = parseThemeMode(themeStored)
    }

    private fun publishScrollBar(scrollBarStored: String) {
        scrollBarValue.value = scrollBarStored
        scrollBarMode.value = parseScrollBarMode(scrollBarStored)
    }

    init {
        // Construction-time seeding: the SP reads complete synchronously, so the first frame and
        // every pre-composition read see the persisted value, not the default
        var themeStored = prefs.getString(themeKey, null) ?: followSystemValue

        // One-time migration of the retired "power saver" mode (moved in from initTheme): the
        // tombstone value stays in strings.xml, never recycled; the startup write-back to follow
        // system lets every later read (settings page included) see a clean value instead of
        // relying on the parse fallback
        if (themeStored == powerSaverValue) {
            prefs.edit { putString(themeKey, followSystemValue) }
            themeStored = followSystemValue
        }
        publishTheme(themeStored)

        publishScrollBar(prefs.getString(scrollBarKey, null) ?: noScrollBarValue)

        allowNetworkData.value = prefs.getBoolean(allowNetworkKey, false)
        outdatedOrderFirst.value = prefs.getBoolean(outdatedOrderKey, false)
    }

    // Write entry points: touch SP exactly once, then publish into the flows synchronously
    // (StateFlow.value assignment takes effect within this call; subscribers observe on their
    // own collectors). No listener round-trip: correctness cannot depend on a callback object
    // surviving GC/R8, and same-value writes are deduplicated by StateFlow itself. The stored
    // value published is the very value written, so SP and flows cannot drift as long as all
    // writers go through the store (see the class comment).
    fun setTheme(value: String) {
        prefs.edit { putString(themeKey, value) }
        publishTheme(value)
    }

    fun setScrollBarMode(value: String) {
        prefs.edit { putString(scrollBarKey, value) }
        publishScrollBar(value)
    }

    fun setAllowNetworkData(value: Boolean) {
        prefs.edit { putBoolean(allowNetworkKey, value) }
        allowNetworkData.value = value
    }

    fun setOutdatedOrderFirst(value: Boolean) {
        prefs.edit { putBoolean(outdatedOrderKey, value) }
        outdatedOrderFirst.value = value
    }
}