package com.qsp.editor.ui.theme

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/**
 * Простое хранилище настроек приложения поверх SharedPreferences.
 * `darkTheme == null` означает «следовать системной теме».
 */
class AppSettingsState(context: Context) {

    private val prefs = context.getSharedPreferences("qsp_editor", Context.MODE_PRIVATE)

    var darkTheme by mutableStateOf<Boolean?>(readDark())
        private set

    var fontSize by mutableStateOf(readSize())
        private set

    fun setDark(value: Boolean?) {
        darkTheme = value
        prefs.edit().putInt("dark_theme", when (value) {
            null -> -1
            true -> 1
            false -> 0
        }).apply()
    }

    fun updateFontSize(value: Int) {
        fontSize = value.coerceIn(10, 28)
        prefs.edit().putInt("font_size", fontSize).apply()
    }

    private fun readDark(): Boolean? = when (prefs.getInt("dark_theme", -1)) {
        -1 -> null
        1 -> true
        else -> false
    }

    private fun readSize(): Int = prefs.getInt("font_size", 14).coerceIn(10, 28)
}

@Composable
fun rememberAppSettings(): AppSettingsState {
    val context = LocalContext.current
    return androidx.compose.runtime.remember { AppSettingsState(context) }
}
