package net.imknown.android.forefrontinfo.ui.base.adaptive

import org.junit.Assert.assertEquals
import org.junit.Test

class TopBarSlideTest {
    @Test
    fun `dragDelta keeps consumed delta when the list consumed scroll`() {
        assertEquals(-40f, TopBarSlide.dragDelta(-40f, 12f))
        assertEquals(30f, TopBarSlide.dragDelta(30f, 99f))
    }

    @Test
    fun `dragDelta falls back to positive available only at the top edge`() {
        assertEquals(12f, TopBarSlide.dragDelta(0f, 12f))
        assertEquals(0f, TopBarSlide.dragDelta(0f, 0f))
        assertEquals(0f, TopBarSlide.dragDelta(0f, -12f))
    }

    @Test
    fun `clampOffset keeps the block inside the measured range`() {
        assertEquals(-50f, TopBarSlide.clampOffset(-20f, -30f, 200f))
        assertEquals(-10f, TopBarSlide.clampOffset(-20f, 10f, 200f))
        assertEquals(-200f, TopBarSlide.clampOffset(-180f, -50f, 200f))
        assertEquals(0f, TopBarSlide.clampOffset(0f, 25f, 200f))
    }

    @Test
    fun `clampOffset refuses to move before the block height is measured`() {
        assertEquals(0f, TopBarSlide.clampOffset(0f, 50f, 0f))
        assertEquals(0f, TopBarSlide.clampOffset(-99f, -50f, -1f))
    }

    @Test
    fun `snapTarget restores when less than half is pushed out`() {
        assertEquals(0f, TopBarSlide.snapTarget(-99.9f, 200f))
        assertEquals(0f, TopBarSlide.snapTarget(0f, 200f))
        assertEquals(0f, TopBarSlide.snapTarget(5f, 200f))
    }

    @Test
    fun `snapTarget hides completely at half or more pushed out`() {
        assertEquals(-200f, TopBarSlide.snapTarget(-100f, 200f))
        assertEquals(-200f, TopBarSlide.snapTarget(-100.1f, 200f))
        assertEquals(-200f, TopBarSlide.snapTarget(-199f, 200f))
    }

    @Test
    fun `snapTarget keeps an offset already at an edge`() {
        assertEquals(0f, TopBarSlide.snapTarget(0f, 200f))
        assertEquals(-200f, TopBarSlide.snapTarget(-200f, 200f))
        assertEquals(-200f, TopBarSlide.snapTarget(-260f, 200f))
    }

    @Test
    fun `snapTarget does nothing before the block height is measured`() {
        assertEquals(0f, TopBarSlide.snapTarget(-40f, 0f))
    }

    @Test
    fun `scaleOffsetForHeight keeps expanded collapsed and partial progress`() {
        assertEquals(0f, TopBarSlide.scaleOffsetForHeight(0f, 328f, 276f))
        assertEquals(-276f, TopBarSlide.scaleOffsetForHeight(-328f, 328f, 276f))
        assertEquals(-164f, TopBarSlide.scaleOffsetForHeight(-164f, 328f, 328f))
        assertEquals(-138f, TopBarSlide.scaleOffsetForHeight(-164f, 328f, 276f))
    }

    @Test
    fun `scaleOffsetForHeight clamps on first measure and opaque heights`() {
        assertEquals(-10f, TopBarSlide.scaleOffsetForHeight(-10f, 0f, 276f))
        assertEquals(0f, TopBarSlide.scaleOffsetForHeight(50f, 0f, 276f))
        assertEquals(0f, TopBarSlide.scaleOffsetForHeight(-328f, 328f, 0f))
    }
}