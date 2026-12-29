package net.imknown.android.forefrontinfo.ui.base.adaptive

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BarVisibilityStateTest {

    private val state = BarVisibilityState()

    private fun scrollInBottomBarForm(deltaY: Float) = state.onScrollDelta(deltaY, isBottomBarForm = true)

    @Test
    fun `any upward delta hides at once`() {
        assertEquals(BarVisibilitySignal.Hide, scrollInBottomBarForm(-1f))
    }

    @Test
    fun `any downward delta shows at once`() {
        assertEquals(BarVisibilitySignal.Show, scrollInBottomBarForm(1f))
    }

    @Test
    fun `direction changes signal immediately without accumulation`() {
        assertEquals(BarVisibilitySignal.Hide, scrollInBottomBarForm(-10f))
        assertEquals(BarVisibilitySignal.Hide, scrollInBottomBarForm(-15f))
        assertEquals(BarVisibilitySignal.Show, scrollInBottomBarForm(1f))
        assertEquals(BarVisibilitySignal.Hide, scrollInBottomBarForm(-1f))
    }

    @Test
    fun `zero delta stays silent`() {
        assertNull(scrollInBottomBarForm(0f))
        assertNull(scrollInBottomBarForm(-0f))
    }

    @Test
    fun `NaN delta stays silent`() {
        assertNull(scrollInBottomBarForm(Float.NaN))
    }

    @Test
    fun `rail form emits neither hide nor show`() {
        assertNull(state.onScrollDelta(-100f, isBottomBarForm = false))
        assertNull(state.onScrollDelta(100f, isBottomBarForm = false))
    }
}