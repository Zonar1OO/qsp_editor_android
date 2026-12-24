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

    // --- Undo / Redo -------------------------------------------------------
    private val undoStack = ArrayDeque<TextFieldValue>()
    private val redoStack = ArrayDeque<TextFieldValue>()
    private var lastPushAt = 0L

    fun onTextChanged(value: TextFieldValue) {
        val changed = value.text != state.text.text
        if (changed) {
            val now = System.currentTimeMillis()
            // Склеиваем быструю печать в один шаг отмены
            if (now - lastPushAt > 700) {
                pushUndo(state.text)
                redoStack.clear()
                lastPushAt = now
            }
        }
        state = state.copy(
            text = value,
            dirty = if (changed) true else state.dirty,
            status = if (changed) "Изменено" else state.status,
        )
    }

    private fun pushUndo(snapshot: TextFieldValue) {
        undoStack.addLast(snapshot)
        while (undoStack.size > 200) undoStack.removeFirst()
    }

    fun undo() {
        if (undoStack.isEmpty()) {
            state = state.copy(status = "Нечего отменять")
            return
        }
        redoStack.addLast(state.text)
        val prev = undoStack.removeLast()
        lastPushAt = 0L
        state = state.copy(text = prev, dirty = true, status = "Отменено")
    }

    fun redo() {
        if (redoStack.isEmpty()) {
            state = state.copy(status = "Нечего повторять")
            return
        }
        undoStack.addLast(state.text)
        val next = redoStack.removeLast()
        lastPushAt = 0L
        state = state.copy(text = next, dirty = true, status = "Повторено")
    }

    private fun clearHistory() {
        undoStack.clear()
        redoStack.clear()
        lastPushAt = 0L
    }

    // --- Файлы -------------------------------------------------------------

    fun newFile() {
        clearHistory()
        state = EditorState(
            text = TextFieldValue(TEMPLATE),
            fileName = "untitled.qsp",
            status = "Новый файл",
        )
    }

    fun openFromContent(name: String, content: String, uri: Uri? = null) {
        clearHistory()
        state = state.copy(
            text = TextFieldValue(content),
            fileName = name,
            uri = uri,
            dirty = false,
            status = "Открыто: $name",
        )
    }

    fun markSaved(uri: Uri? = null) {
        state = state.copy(
            dirty = false,
            uri = uri ?: state.uri,
            status = "Сохранено: ${state.fileName ?: ""}",
        )
    }

    fun setStatus(status: String) {
        state = state.copy(status = status)
    }

    companion object {
        /**
         * Новый файл в текстовом формате QSP (qsps):
         * локации начинаются с '# имя' и заканчиваются строкой '---'.
         * Синтаксис — по официальной грамматике QSP.
         */
        const val TEMPLATE = """# start
*pl 'Привет! Это редактор QSP для Android.'
*pl 'Нажми «Начать игру», чтобы перейти в локацию.'
act 'Начать игру': gt 'main'
---

# main
*pl 'Ты в главной локации. Осмотрись и действуй.'
act 'Осмотреться': msg 'Вокруг тишина и запах старых игр.'
act 'В инвентарь': gt 'inv'
act 'В начало': gt 'start'
---

# inv
*pl 'Инвентарь пока пуст.'
*pl 'Но места для находок много.'
act 'Назад': gt 'main'
---
"""
    }
}
