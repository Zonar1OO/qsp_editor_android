package com.qsp.editor.viewmodel

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel

data class EditorState(
    val text: TextFieldValue = TextFieldValue(""),
    val fileName: String? = null,
    val uri: Uri? = null,
    val dirty: Boolean = false,
    val status: String = "Готово",
)

class EditorViewModel : ViewModel() {

    var state by mutableStateOf(EditorState())
        private set

    fun onTextChanged(value: TextFieldValue) {
        val changed = value.text != state.text.text
        state = state.copy(
            text = value,
            dirty = if (changed) true else state.dirty,
            status = if (changed) "Изменено" else state.status
        )
    }

    fun newFile() {
        state = EditorState(
            text = TextFieldValue(TEMPLATE),
            fileName = "untitled.qsp",
            status = "Новый файл"
        )
    }

    fun openFromContent(name: String, content: String, uri: Uri? = null) {
        state = state.copy(
            text = TextFieldValue(content),
            fileName = name,
            uri = uri,
            dirty = false,
            status = "Открыто: $name"
        )
    }

    fun markSaved(uri: Uri? = null) {
        state = state.copy(
            dirty = false,
            uri = uri ?: state.uri,
            status = "Сохранено: ${state.fileName ?: ""}"
        )
    }

    fun setStatus(status: String) {
        state = state.copy(status = status)
    }

    companion object {
        const val TEMPLATE = """' QSP игра — пример, сгенерированный редактором
loc start
    msg "Привет! Это редактор QSP для Android."
    act "Начать игру": gt main
end

loc main
    msg "Ты в главной локации."
    act "В инвентарь": take apple
    act "Выход": exit
end

' Яблоко как объект инвентаря
obj apple
    act "Съесть": msg "Вкусно!"; drop apple
end
"""
    }
}
