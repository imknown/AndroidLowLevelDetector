package net.imknown.android.forefrontinfo.ui.base.adaptive

// Signal that drives the bottom bar visibility. Hide and Show come from the scroll direction.
internal enum class BarVisibilitySignal {
    Hide,
    Show,
}

// Pure logic for hiding the bottom bar on scroll: it only reads the scroll direction and emits a signal.
// It does not depend on Compose and never touches the top bar offset (the shell's top bar slide owns it).
// The sign convention matches Compose nested scroll: y grows downward. When the finger swipes up to read on,
// consumed.y < 0 and the signal is Hide; when the finger swipes down to read back, consumed.y > 0 and it is Show.
// There is no distance threshold: any scroll in the new direction reacts at once, matching the View-era
// HideBottomViewOnScrollBehavior.
internal class BarVisibilityState {

    // Feeds one scroll delta. A nonzero delta signals at once according to its direction.
    // A call in the rail form (isBottomBarForm is false) signals nothing in either direction.
    fun onScrollDelta(consumedY: Float, isBottomBarForm: Boolean): BarVisibilitySignal? {
        if (!isBottomBarForm || consumedY == 0f || consumedY.isNaN()) return null
        return if (consumedY < 0f) BarVisibilitySignal.Hide else BarVisibilitySignal.Show
    }
}