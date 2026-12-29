package com.sherif.smartsuite

import com.sherif.smartsuite.qr.ScanHistory
import org.junit.Assert.assertEquals
import org.junit.Test

class ScanHistoryTest {

    @Test
    fun `newest entry goes first`() {
        val result = ScanHistory.record(listOf("a"), "b")
        assertEquals(listOf("b", "a"), result)
    }

    @Test
    fun `duplicate entry is moved to the top instead of repeated`() {
        val result = ScanHistory.record(listOf("a", "b", "c"), "b")
        assertEquals(listOf("b", "a", "c"), result)
    }

    @Test
    fun `history is capped at the limit`() {
        var history = emptyList<String>()
        (1..8).forEach { history = ScanHistory.record(history, "entry$it") }
        assertEquals(ScanHistory.LIMIT, history.size)
        assertEquals("entry8", history.first())
    }

    @Test
    fun `blank entries are ignored`() {
        assertEquals(listOf("a"), ScanHistory.record(listOf("a"), "   "))
    }
}
