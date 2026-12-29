package com.sherif.smartsuite

import com.sherif.smartsuite.capture.RecordingsStore
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Locale

class RecordingsStoreTest {

    private val lri = '\u2066'
    private val pdi = '\u2069'
    private lateinit var previous: Locale

    @Before
    fun useArabicLocale() {
        previous = Locale.getDefault()
        Locale.setDefault(Locale("ar", "EG"))
    }

    @After
    fun restoreLocale() {
        Locale.setDefault(previous)
    }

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
    fun `arabic locale still renders latin digits in size labels`() {
        val label = RecordingsStore.formatSize(19_293_798L)
        assertTrue("expected latin digits: $label", label.contains("18.4 MB"))
        assertTrue("expected no arabic-indic digits: $label", label.none { it in '٠'..'٩' })
    }

    @Test
    fun `bytes keep their order`() {
        val label = RecordingsStore.formatSize(512L)
        assertTrue(label.contains("512 B"))
        assertTrue(label.startsWith(lri))
        assertTrue(label.endsWith(pdi))
    }
}
