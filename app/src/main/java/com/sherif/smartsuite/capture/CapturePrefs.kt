package com.sherif.smartsuite.capture

import android.content.Context
import android.net.Uri
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

object CapturePrefs {
    private const val PREFS = "capture_prefs"
    private const val KEY_FOLDER_URI = "folder_uri"
    private const val KEY_FOLDER_LABEL = "folder_label"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun setFolder(context: Context, uri: String) {
        val label = uri.substringAfterLast('/').takeIf { it.isNotBlank() } ?: "Documents"
        prefs(context).edit().putString(KEY_FOLDER_URI, uri).putString(KEY_FOLDER_LABEL, label).apply()
    }

    fun folderUri(context: Context): Uri? =
        prefs(context).getString(KEY_FOLDER_URI, null)?.let { Uri.parse(it) }

    fun folderLabel(context: Context): String? =
        prefs(context).getString(KEY_FOLDER_LABEL, null)

    fun notificationsAllowed(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    fun overlayAllowed(context: Context): Boolean = Settings.canDrawOverlays(context)
}
