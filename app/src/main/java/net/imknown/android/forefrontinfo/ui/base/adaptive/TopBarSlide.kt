package net.imknown.android.forefrontinfo.ui.base.adaptive

// Pure math behind the shell's rigid top bar block slide, kept out of Compose so plain JUnit
// tests cover the clamping, drag accumulation and nearest-edge snap rules.
internal object TopBarSlide {
    // One scroll callback's contribution to the top bar offset: what the list (and inner
    // connections) consumed, or the positive downward leftover available at the top edge when
    // nothing was consumed. Scrolling up gives a negative delta, scrolling down a positive one.
    fun dragDelta(consumedY: Float, availableY: Float): Float =
        if (consumedY != 0f) consumedY else if (availableY > 0f) availableY else 0f

    // The block only moves between fully expanded (0) and fully pushed out (-maxSlide).
    fun clampOffset(current: Float, delta: Float, maxSlide: Float): Float {
        if (maxSlide <= 0f) return 0f
        return (current + delta).coerceIn(-maxSlide, 0f)
    }

    // Nearest-edge snap target once the scroll ends: at least half pushed out finishes hiding,
    // less than half restores to fully expanded. An offset already at an edge stays there.
    fun snapTarget(offset: Float, maxSlide: Float): Float {
        if (maxSlide <= 0f) return 0f
        if (offset >= 0f) return 0f
        if (offset <= -maxSlide) return -maxSlide
        return if (-offset >= maxSlide / 2f) -maxSlide else 0f
    }

    // Keeps the saved collapse progress when a configuration change remeasures the block height:
    // fully expanded stays 0, fully pushed out becomes the new -maxSlide, and a partial offset keeps
    // the same fraction. With no usable old height (first measure) the offset is only clamped.
    fun scaleOffsetForHeight(offset: Float, oldHeight: Float, newHeight: Float): Float {
        if (newHeight <= 0f) return 0f
        if (oldHeight <= 0f) return offset.coerceIn(-newHeight, 0f)
        val fraction = (offset / oldHeight).coerceIn(-1f, 0f)
        return fraction * newHeight
    }
}
