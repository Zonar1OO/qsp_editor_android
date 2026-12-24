package com.qsp.editor.file

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

/** Получить отображаемое имя файла по его Uri (через SAF). */
fun queryName(context: Context, uri: Uri): String? {
    var name: String? = null
    runCatching {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) {
                name = cursor.getString(idx)
            }
        }
    }
    return name
}

/** Прочитать весь текст файла по Uri. Возвращает null при ошибке. */
fun readText(context: Context, uri: Uri): String? = runCatching {
    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
}.getOrNull()

/** Записать текст в файл по Uri. Возвращает true при успехе. */
fun writeText(context: Context, uri: Uri, text: String): Boolean = runCatching {
    context.contentResolver.openOutputStream(uri)?.writer()?.use { it.write(text) }
    true
}.getOrDefault(false)
