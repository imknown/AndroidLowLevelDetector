package net.imknown.android.forefrontinfo.ui.base.adaptive

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class AppWidthClassTest {

    @Test
    fun `width size classes map to app width classes`() {
        assertEquals(AppWidthClass.Compact, appWidthClass(WindowWidthSizeClass.Compact))
        assertEquals(AppWidthClass.Medium, appWidthClass(WindowWidthSizeClass.Medium))
        assertEquals(AppWidthClass.Expanded, appWidthClass(WindowWidthSizeClass.Expanded))
    }

    @Test
    fun `compact just below 600dp stays one column and uncapped`() {
        val layout = appWindowLayout(AppWidthClass.Compact, 599)

        assertEquals(1, layout.listColumnCount)
        assertEquals(Dp.Infinity, layout.listMaxWidth)
        assertEquals(Dp.Infinity, layout.settingsMaxWidth)
    }

    @Test
    fun `medium at 600dp uses one column and medium caps`() {
        val layout = appWindowLayout(AppWidthClass.Medium, 600)

        assertEquals(1, layout.listColumnCount)
        assertEquals(640.dp, layout.listMaxWidth)
        assertEquals(840.dp, layout.settingsMaxWidth)
    }

    @Test
    fun `medium just below 840dp still uses one column`() {
        val layout = appWindowLayout(AppWidthClass.Medium, 839)

        assertEquals(1, layout.listColumnCount)
        assertEquals(640.dp, layout.listMaxWidth)
        assertEquals(840.dp, layout.settingsMaxWidth)
    }

    @Test
    fun `expanded at 840dp switches to two columns`() {
        val layout = appWindowLayout(AppWidthClass.Expanded, 840)

        assertEquals(2, layout.listColumnCount)
        assertEquals(1280.dp, layout.listMaxWidth)
        assertEquals(840.dp, layout.settingsMaxWidth)
    }

    @Test
    fun `expanded just below 1200dp still uses two columns`() {
        val layout = appWindowLayout(AppWidthClass.Expanded, 1199)

        assertEquals(2, layout.listColumnCount)
        assertEquals(1280.dp, layout.listMaxWidth)
        assertEquals(840.dp, layout.settingsMaxWidth)
    }

    @Test
    fun `expanded at 1200dp switches to three columns`() {
        val layout = appWindowLayout(AppWidthClass.Expanded, 1200)

        assertEquals(3, layout.listColumnCount)
        assertEquals(1280.dp, layout.listMaxWidth)
        assertEquals(840.dp, layout.settingsMaxWidth)
    }
}
