package com.sherif.smartsuite.qr

/** Keeps the short scan log shown under the scanner result: newest first, no duplicates. */
object ScanHistory {
    const val LIMIT = 5

    fun record(history: List<String>, entry: String, limit: Int = LIMIT): List<String> {
        if (entry.isBlank()) return history
        return (listOf(entry) + history.filterNot { it == entry }).take(limit)
    }
}
