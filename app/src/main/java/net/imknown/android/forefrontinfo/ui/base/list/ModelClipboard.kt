package net.imknown.android.forefrontinfo.ui.base.list

// Pure formatting for copying one card, kept out of Compose and the clipboard call so plain JUnit
// tests cover the format. The title always comes first, joined to the detail by a single newline.
internal object ModelClipboard {

    // Only a zero-length detail counts as empty and leaves just the title; any other detail,
    // whitespace included, is appended as it is with its own line breaks kept.
    fun formatText(title: String, detail: String): String =
        if (detail.isEmpty()) title else "$title\n$detail"
}
