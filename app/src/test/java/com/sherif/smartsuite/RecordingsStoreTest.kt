package com.sherif.smartsuite

import com.sherif.smartsuite.capture.RecordingsStore
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordingsStoreTest {

    private val lri = '\u2066'
    private val pdi = '\u2069'

    @Test
    fun `megabytes are isolated left to right`() {
        val label = RecordingsStore.formatSize(19_293_798L)
        assertTrue("expected LRI at the start: $label", label.startsWith(lri))
        assertTrue("expected PDI at the end: $label", label.endsWith(pdi))
        assertTrue("expected MB value: $label", label.contains("18.4 MB"))
    }

    @Test
    fun `kilobytes keep their order`() {
        val label = RecordingsStore.formatSize(7_168L)
        assertTrue(label.contains("7 KB"))
        assertTrue(label.startsWith(lri))
        assertTrue(label.endsWith(pdi))
    }

    @Test
    fun `bytes keep their order`() {
        val label = RecordingsStore.formatSize(512L)
        assertTrue(label.contains("512 B"))
        assertTrue(label.startsWith(lri))
        assertTrue(label.endsWith(pdi))
    }
}
