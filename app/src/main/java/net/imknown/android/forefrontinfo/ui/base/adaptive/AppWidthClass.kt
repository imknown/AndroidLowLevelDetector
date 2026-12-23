package net.imknown.android.forefrontinfo.ui.base.adaptive

import androidx.activity.compose.LocalActivity
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

internal enum class AppWidthClass {
    Compact,
    Medium,
    Expanded,
}

// D2 layout table derived from the width class. Dp.Infinity means the width is uncapped.
internal data class AppWindowLayout(
    val widthClass: AppWidthClass,
    val listColumnCount: Int,
    val listMaxWidth: Dp,
    val settingsMaxWidth: Dp,
)

internal fun appWidthClass(widthSizeClass: WindowWidthSizeClass): AppWidthClass = when (widthSizeClass) {
    WindowWidthSizeClass.Compact -> AppWidthClass.Compact
    WindowWidthSizeClass.Medium -> AppWidthClass.Medium
    else -> AppWidthClass.Expanded
}

private fun fallbackAppWidthClass(widthDp: Int): AppWidthClass = when {
    widthDp < 600 -> AppWidthClass.Compact
    widthDp < 840 -> AppWidthClass.Medium
    else -> AppWidthClass.Expanded
}

internal fun appWindowLayout(widthClass: AppWidthClass, windowWidthDp: Int): AppWindowLayout = AppWindowLayout(
    widthClass = widthClass,
    listColumnCount = when (widthClass) {
        AppWidthClass.Compact, AppWidthClass.Medium -> 1
        AppWidthClass.Expanded -> if (windowWidthDp >= THREE_COLUMN_MIN_WIDTH_DP) 3 else 2
    },
    listMaxWidth = when (widthClass) {
        AppWidthClass.Compact -> Dp.Infinity
        AppWidthClass.Medium -> MEDIUM_LIST_MAX_WIDTH
        AppWidthClass.Expanded -> EXPANDED_LIST_MAX_WIDTH
    },
    settingsMaxWidth = when (widthClass) {
        AppWidthClass.Compact -> Dp.Infinity
        AppWidthClass.Medium, AppWidthClass.Expanded -> SETTINGS_MAX_WIDTH
    },
)

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
internal fun currentAppWindowLayout(): AppWindowLayout {
    val activity = LocalActivity.current
    val containerWidthPx = LocalWindowInfo.current.containerSize.width
    val windowWidthDp = with(LocalDensity.current) { containerWidthPx.toDp() }.value.roundToInt()
    val widthClass = if (activity != null) {
        appWidthClass(calculateWindowSizeClass(activity).widthSizeClass)
    } else {
        fallbackAppWidthClass(windowWidthDp)
    }
    return appWindowLayout(widthClass, windowWidthDp)
}

private const val THREE_COLUMN_MIN_WIDTH_DP = 1200
private val MEDIUM_LIST_MAX_WIDTH = 640.dp
private val EXPANDED_LIST_MAX_WIDTH = 1280.dp
private val SETTINGS_MAX_WIDTH = 840.dp
