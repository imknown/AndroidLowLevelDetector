package net.imknown.android.forefrontinfo.ui.base.adaptive

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertNull
import org.junit.Test

class BarVisibilityStateTest {

    private val state = BarVisibilityState(thresholdPx = 30f)

    private fun scrollInBottomBarForm(deltaY: Float) = state.onScrollDelta(deltaY, isBottomBarForm = true)

    @Test
    fun `negative deltas below threshold stay silent until the sum reaches it, then hide`() {
        assertNull(scrollInBottomBarForm(-10f))
        assertNull(scrollInBottomBarForm(-15f))

        assertEquals(BarVisibilitySignal.Hide, scrollInBottomBarForm(-15f))
    }

    @Test
    fun `positive deltas below threshold stay silent until the sum reaches it, then show`() {
        assertNull(scrollInBottomBarForm(10f))
        assertNull(scrollInBottomBarForm(15f))

        assertEquals(BarVisibilitySignal.Show, scrollInBottomBarForm(15f))
    }

    @Test
    fun `delta at the threshold signals at once`() {
        assertEquals(BarVisibilitySignal.Hide, scrollInBottomBarForm(-30f))

        assertEquals(BarVisibilitySignal.Show, scrollInBottomBarForm(30f))
    }

    @Test
    fun `a signal clears the sum so the same direction must fill the threshold again`() {
        assertEquals(BarVisibilitySignal.Hide, scrollInBottomBarForm(-30f))

        assertNull(scrollInBottomBarForm(-29f))

        assertEquals(BarVisibilitySignal.Hide, scrollInBottomBarForm(-1f))
    }

    @Test
    fun `flip from hide direction to show direction clears the sum and counts the flipping delta`() {
        assertNull(scrollInBottomBarForm(-25f))

        assertNull(scrollInBottomBarForm(25f))

        assertEquals(BarVisibilitySignal.Show, scrollInBottomBarForm(25f))
    }

    @Test
    fun `flip from show direction to hide direction clears the sum and counts the flipping delta`() {
        assertNull(scrollInBottomBarForm(25f))

        assertNull(scrollInBottomBarForm(-25f))

        assertEquals(BarVisibilitySignal.Hide, scrollInBottomBarForm(-25f))
    }

    @Test
    fun `rail form emits neither hide nor show and clears the sum`() {
        assertNull(scrollInBottomBarForm(-25f))

        assertNull(state.onScrollDelta(-100f, isBottomBarForm = false))
        assertNull(state.onScrollDelta(100f, isBottomBarForm = false))

        assertNull(scrollInBottomBarForm(-25f))

        assertEquals(BarVisibilitySignal.Hide, scrollInBottomBarForm(-25f))
    }

    @Test
    fun `tab switch emits reset and clears the sum`() {
        assertNull(scrollInBottomBarForm(-25f))

        assertEquals(BarVisibilitySignal.Reset, state.onTabSwitch())

        assertNull(scrollInBottomBarForm(-25f))

        assertEquals(BarVisibilitySignal.Hide, scrollInBottomBarForm(-25f))
    }

    @Test
    fun `zero delta stays silent and keeps the sum`() {
        assertNull(scrollInBottomBarForm(25f))

        assertNull(scrollInBottomBarForm(0f))

        assertEquals(BarVisibilitySignal.Show, scrollInBottomBarForm(5f))
    }

    @Test
    fun `zero threshold is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { BarVisibilityState(thresholdPx = 0f) }
    }

    @Test
    fun `negative threshold is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { BarVisibilityState(thresholdPx = -1f) }
    }

    @Test
    fun `NaN threshold is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { BarVisibilityState(thresholdPx = Float.NaN) }
    }
}
