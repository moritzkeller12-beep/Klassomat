package ch.klassomat.app

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

/** File name shown by the system for a picked document (with extension). Null if unknown. */
fun displayNameFromUri(context: Context, uri: Uri): String? = try {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
        if (c.moveToFirst() && !c.isNull(0)) c.getString(0) else null
    }
} catch (_: Exception) {
    null
}

/** Reads a text file chosen through the system file picker. Returns null on any error. */
fun readTextFromUri(context: Context, uri: Uri): String? = try {
    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
} catch (_: Exception) {
    null
}

/** Writes a text file chosen through the system file picker. Returns false on any error. */
fun writeTextToUri(context: Context, uri: Uri, text: String): Boolean = try {
    val stream = context.contentResolver.openOutputStream(uri) ?: return false
    stream.bufferedWriter(Charsets.UTF_8).use { it.write(text) }
    true
} catch (_: Exception) {
    false
}
