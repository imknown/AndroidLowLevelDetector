package net.imknown.android.forefrontinfo.ui.base.list

import org.junit.Assert.assertEquals
import org.junit.Test

class ModelClipboardTest {

    @Test
    fun `title and detail join with a single newline`() {
        assertEquals("SELinux\nEnforcing", ModelClipboard.formatText("SELinux", "Enforcing"))
    }

    @Test
    fun `multiline detail keeps its own line breaks`() {
        assertEquals(
            "SELinux\nEnforcing\n\nPermissive",
            ModelClipboard.formatText("SELinux", "Enforcing\n\nPermissive"),
        )
    }

    @Test
    fun `empty detail leaves only the title`() {
        assertEquals("SELinux", ModelClipboard.formatText("SELinux", ""))
    }

    @Test
    fun `whitespace-only detail is kept as it is`() {
        assertEquals("SELinux\n ", ModelClipboard.formatText("SELinux", " "))
    }
}
