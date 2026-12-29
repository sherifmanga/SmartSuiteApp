package com.sherif.smartsuite

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sherif.smartsuite.capture.CapturePrefs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33])
class CapturePrefsTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `floating button is on by default and sits on the right`() {
        assertTrue(CapturePrefs.overlayEnabled(context))
        assertFalse(CapturePrefs.overlayOnLeft(context))
    }

    @Test
    fun `floating button switch and side survive a reload`() {
        CapturePrefs.setOverlayEnabled(context, false)
        CapturePrefs.setOverlayOnLeft(context, true)
        assertFalse(CapturePrefs.overlayEnabled(context))
        assertTrue(CapturePrefs.overlayOnLeft(context))

        CapturePrefs.setOverlayEnabled(context, true)
        CapturePrefs.setOverlayOnLeft(context, false)
        assertTrue(CapturePrefs.overlayEnabled(context))
        assertFalse(CapturePrefs.overlayOnLeft(context))
    }

    @Test
    fun `saving folder keeps the picked uri and a readable label`() {
        CapturePrefs.setFolder(context, "content://com.android.externalstorage.documents/tree/primary%3AMovies")
        val uri = CapturePrefs.folderUri(context)
        assertTrue(uri != null)
        assertEquals("primary%3AMovies", CapturePrefs.folderLabel(context))
    }

    @Test
    fun `no folder means app storage`() {
        assertNull(CapturePrefs.folderUri(context))
        assertNull(CapturePrefs.folderLabel(context))
    }
}
