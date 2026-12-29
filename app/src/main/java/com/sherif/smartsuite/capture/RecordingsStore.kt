package com.sherif.smartsuite.capture

import android.content.Context
import com.sherif.smartsuite.ui.RecordingItem
import org.json.JSONArray
import java.util.Locale
import org.json.JSONObject

object RecordingsStore {
    private const val PREFS = "recordings_index"
    private const val KEY_ITEMS = "items"

    fun list(context: Context): List<RecordingItem> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_ITEMS, null)
            ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                RecordingItem(
                    name = item.optString("name"),
                    uri = item.optString("uri"),
                    sizeLabel = item.optString("size")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun add(context: Context, name: String, uri: String, sizeBytes: Long) {
        val current = list(context)
        val updated = listOf(RecordingItem(name, uri, formatSize(sizeBytes))) + current.filter { it.uri != uri }
        val array = JSONArray()
        updated.take(50).forEach { item ->
            array.put(
                JSONObject()
                    .put("name", item.name)
                    .put("uri", item.uri)
                    .put("size", item.sizeLabel)
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ITEMS, array.toString())
            .apply()
    }

    fun formatSize(bytes: Long): String {
        // LTR isolation keeps "18.4 MB" in that order inside an Arabic paragraph.
        val lrm = "\u2066"
        return when {
            bytes >= 1024L * 1024L -> lrm + String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0)) + "\u2069"
            bytes >= 1024L -> lrm + String.format(Locale.US, "%.0f KB", bytes / 1024.0) + "\u2069"
            else -> lrm + "$bytes B" + "\u2069"
        }
    }
}
