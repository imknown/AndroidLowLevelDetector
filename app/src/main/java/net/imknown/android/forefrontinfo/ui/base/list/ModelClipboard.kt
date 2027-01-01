package net.imknown.android.forefrontinfo.ui.base.list

// Pure formatting for copying one card, kept out of Compose and the clipboard call so plain JUnit
// tests cover the format. The title always comes first, joined to the detail by a single newline (D12).
internal object ModelClipboard {

    // An empty detail leaves only the title, and a multiline detail keeps its own line breaks as they are.
    fun formatText(title: String, detail: String): String =
        if (detail.isEmpty()) title else "$title\n$detail"
}
