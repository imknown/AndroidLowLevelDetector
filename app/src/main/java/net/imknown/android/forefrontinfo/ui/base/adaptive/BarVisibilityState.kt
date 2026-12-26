package net.imknown.android.forefrontinfo.ui.base.adaptive

// Signal that drives the bottom bar visibility. Hide and Show come from the scroll direction,
// Reset from a tab switch.
internal enum class BarVisibilitySignal {
    Hide,
    Show,
    Reset,
}

// Pure logic for hiding the bottom bar on scroll: it only reads the scroll direction and emits a signal.
// It does not depend on Compose and never touches the top bar offset (that belongs to TopAppBarScrollBehavior).
// The sign convention matches Compose nested scroll: y grows downward. When the finger swipes up to read on,
// consumed.y < 0 and the signal is Hide; when the finger swipes down to read back, consumed.y > 0 and it is Show.
internal class BarVisibilityState(
    // Amount of same-direction scroll to accumulate before a signal fires. Nested scroll reports pixels,
    // so this is pixels too; the caller converts from dp with the current density.
    private val thresholdPx: Float,
) {
    init {
        require(thresholdPx > 0f) { "thresholdPx must be positive, was $thresholdPx" }
    }

    private var accumulatedY = 0f

    // Feeds one scroll delta. Nothing fires until the same-direction sum reaches thresholdPx (debounce).
    // When the direction flips, the sum is cleared first and this delta starts a new one.
    // A fired signal also clears the sum, so firing again in the same direction takes another full threshold.
    // In the rail form there is no bottom bar (isBottomBarForm is false): neither direction signals,
    // and the sum is cleared.
    fun onScrollDelta(consumedY: Float, isBottomBarForm: Boolean): BarVisibilitySignal? {
        if (!isBottomBarForm) {
            accumulatedY = 0f
            return null
        }
        if (consumedY == 0f) return null
        if (accumulatedY != 0f && (accumulatedY > 0f) != (consumedY > 0f)) {
            accumulatedY = 0f
        }
        accumulatedY += consumedY
        val signal = when {
            accumulatedY <= -thresholdPx -> BarVisibilitySignal.Hide
            accumulatedY >= thresholdPx -> BarVisibilitySignal.Show
            else -> null
        }
        if (signal != null) {
            accumulatedY = 0f
        }
        return signal
    }

    // Tab switch: emits Reset so both bars come back, and clears the sum.
    fun onTabSwitch(): BarVisibilitySignal {
        accumulatedY = 0f
        return BarVisibilitySignal.Reset
    }
}
