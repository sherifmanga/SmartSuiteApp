package com.sherif.smartsuite.capture

import android.content.Context
import android.net.Uri
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

object CapturePrefs {
    private const val PREFS = "capture_prefs"
    private const val KEY_FOLDER_URI = "folder_uri"
    private const val KEY_FOLDER_LABEL = "folder_label"
    private const val KEY_OVERLAY = "overlay_enabled"
    private const val KEY_SIDE = "overlay_side"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun setFolder(context: Context, uri: String) {
        val label = uri.substringAfterLast('/').takeIf { it.isNotBlank() } ?: "Documents"
        prefs(context).edit().putString(KEY_FOLDER_URI, uri).putString(KEY_FOLDER_LABEL, label).apply()
    }

    fun folderUri(context: Context): Uri? =
        prefs(context).getString(KEY_FOLDER_URI, null)?.let { Uri.parse(it) }

    fun folderLabel(context: Context): String? =
        prefs(context).getString(KEY_FOLDER_LABEL, null)

    fun overlayEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_OVERLAY, true)

    fun setOverlayEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_OVERLAY, enabled).apply()
    }

    /** true when the floating button sits on the left edge of the screen. */
    fun overlayOnLeft(context: Context): Boolean = prefs(context).getBoolean(KEY_SIDE, false)

    fun setOverlayOnLeft(context: Context, onLeft: Boolean) {
        prefs(context).edit().putBoolean(KEY_SIDE, onLeft).apply()
    }

    fun notificationsAllowed(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    fun overlayAllowed(context: Context): Boolean = Settings.canDrawOverlays(context)
}
