package com.qsp.editor.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Redo
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qsp.editor.file.queryName
import com.qsp.editor.file.readText
import com.qsp.editor.file.writeText
import com.qsp.editor.qsp.QspKeywords
import com.qsp.editor.ui.components.CodeEditor
import com.qsp.editor.viewmodel.EditorViewModel
import kotlin.math.roundToInt

/** Сниппеты в каноническом синтаксисе QSP (qsps). */
private val SNIPPETS = listOf(
    "act" to "act 'Действие': ",
    "loc" to "# locname\n*pl ''\n---",
    "if" to "if <условие>:\n  \nend",
    "loop" to "loop while <условие>:\n  \nend",
    "msg" to "msg 'Текст'",
    "*pl" to "*pl 'Строка'",
    "gt" to "gt 'locname'",
    "gs" to "gs 'locname'",
    "wait" to "wait 1000",
    "! комм." to "! комментарий",
)

private fun findMatches(text: String, query: String): List<IntRange> {
    if (query.isEmpty()) return emptyList()
    val result = ArrayList<IntRange>()
    var idx = text.indexOf(query, 0, true)
    while (idx >= 0) {
        result.add(idx until idx + query.length)
        idx = text.indexOf(query, idx + 1, true)
    }
    return result
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    fontSize: Int,
    onOpenReference: () -> Unit,
    onOpenSettings: () -> Unit,
    onRun: () -> Unit,
) {
    val context = LocalContext.current
    // Читаем напрямую из ViewModel: state бэкнут mutableStateOf, поэтому
    // композиция перерисуется при любом изменении (new/open/save/typing).
    val state = viewModel.state
    var menuExpanded by remember { mutableStateOf(false) }

    // --- Автодополнение ---
    var acSuggestions by remember { mutableStateOf(emptyList<String>()) }
    var acRange by remember { mutableStateOf<IntRange?>(null) }
    var acExpanded by remember { mutableStateOf(false) }
    var acCursorPx by remember { mutableStateOf(IntOffset.Zero) }
    var textLayout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val density = LocalDensity.current

    // --- Поиск ---
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val matches = remember(query, state.text.text) { findMatches(state.text.text, query) }
    var matchIdx by remember { mutableStateOf(0) }
    val currentMatch = matches.getOrNull(matchIdx)

    fun hideSuggestions() {
        acSuggestions = emptyList()
        acExpanded = false
        acRange = null
    }

    fun selectMatch(range: IntRange) {
        viewModel.onTextChanged(state.text.copy(selection = TextRange(range.first, range.last + 1)))
        hideSuggestions()
    }

    fun gotoMatch(delta: Int) {
        if (matches.isEmpty()) return
        matchIdx = (matchIdx + delta + matches.size) % matches.size
        selectMatch(matches[matchIdx])
    }

    val onEditorValueChange: (androidx.compose.ui.text.input.TextFieldValue) -> Unit = { v ->
        viewModel.onTextChanged(v)
        // Пересчёт подсказок по слову перед курсором
        val cursor = v.selection.start.coerceIn(0, v.text.length)
        if (cursor != v.selection.end) {
            hideSuggestions()
        } else {
            var start = cursor
            while (start > 0 && (v.text[start - 1].isLetterOrDigit() || v.text[start - 1] == '_')) start--
            val prefix = v.text.substring(start, cursor)
            val list = if (prefix.isNotEmpty() && prefix[0].isLetter()) {
                QspKeywords.suggestions(prefix)
            } else emptyList()
            acSuggestions = list
            acRange = if (list.isNotEmpty()) start until cursor else null
            acExpanded = list.isNotEmpty()
            val lr = textLayout
            if (lr != null && cursor <= v.text.length) {
                val rect = lr.getCursorRect(cursor)
                acCursorPx = IntOffset(rect.left.roundToInt(), rect.bottom.roundToInt())
            } else {
                acCursorPx = IntOffset.Zero
            }
        }
    }

    fun acceptSuggestion(word: String) {
        val range = acRange ?: return
        val v = state.text
        val newText = v.text.substring(0, range.first) + word + " " + v.text.substring(range.last + 1)
        val newCursor = range.first + word.length + 1
        viewModel.onTextChanged(v.copy(text = newText, selection = TextRange(newCursor, newCursor)))
        hideSuggestions()
    }

    val openLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri ?: return@rememberLauncherForActivityResult
        val name = queryName(context, uri) ?: "file.qsp"
        val content = readText(context, uri)
        if (content != null) {
            viewModel.openFromContent(name, content, uri)
            hideSuggestions()
        } else {
            viewModel.setStatus("Не удалось прочитать файл")
        }
    }

    val saveLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri: Uri? ->
        uri ?: return@rememberLauncherForActivityResult
        val ok = writeText(context, uri, viewModel.state.text.text)
        if (ok) viewModel.markSaved(uri) else viewModel.setStatus("Ошибка записи")
    }

    fun save() {
        val s = viewModel.state
        if (s.uri != null) {
            val ok = writeText(context, s.uri!!, s.text.text)
            if (ok) viewModel.markSaved() else viewModel.setStatus("Ошибка записи")
        } else {
            saveLauncher.launch(s.fileName ?: "game.qsp")
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(state.fileName ?: "Нет файла") },
                    actions = {
                        IconButton(onClick = { viewModel.newFile() }) {
                            Icon(Icons.Filled.Add, "Новый файл")
                        }
                        IconButton(onClick = { openLauncher.launch(arrayOf("*/*")) }) {
                            Icon(Icons.Filled.FolderOpen, "Открыть файл")
                        }
                        IconButton(onClick = { save() }) {
                            Icon(Icons.Filled.Save, "Сохранить")
                        }
                        IconButton(onClick = {
                            searchOpen = !searchOpen
                            if (!searchOpen) { query = ""; hideSuggestions() }
                        }) {
                            Icon(Icons.Filled.Search, "Поиск")
                        }
                        Box {
                            IconButton(onClick = { menuExpanded = true }) {
                                Icon(Icons.Filled.MoreVert, "Меню")
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Играть") },
                                    leadingIcon = { Icon(Icons.Filled.PlayArrow, null) },
                                    enabled = state.text.text.isNotBlank(),
                                    onClick = {
                                        menuExpanded = false
                                        hideSuggestions()
                                        onRun()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Отменить") },
                                    leadingIcon = { Icon(Icons.Filled.Undo, null) },
                                    onClick = {
                                        menuExpanded = false
                                        viewModel.undo()
                                        hideSuggestions()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Повторить") },
                                    leadingIcon = { Icon(Icons.Filled.Redo, null) },
                                    onClick = {
                                        menuExpanded = false
                                        viewModel.redo()
                                        hideSuggestions()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Справочник QSP") },
                                    leadingIcon = { Icon(Icons.Filled.Info, null) },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenReference()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Настройки") },
                                    leadingIcon = { Icon(Icons.Filled.Settings, null) },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenSettings()
                                    }
                                )
                            }
                        }
                    }
                )
                if (searchOpen) {
                    SearchRow(
                        query = query,
                        count = matches.size,
                        index = if (currentMatch != null) matchIdx + 1 else 0,
                        onQuery = { q ->
                            query = q
                            val ms = findMatches(state.text.text, q)
                            matchIdx = 0
                            if (ms.isNotEmpty()) selectMatch(ms[0]) else hideSuggestions()
                        },
                        onNext = { gotoMatch(1) },
                        onPrev = { gotoMatch(-1) },
                        onClose = {
                            searchOpen = false
                            query = ""
                        }
                    )
                }
            }
        },
        bottomBar = {
            Column {
                SnippetBar { snippet ->
                    viewModel.onTextChanged(insertSnippet(state.text, snippet))
                    hideSuggestions()
                }
                Surface(shadowElevation = 4.dp) {
                    Text(
                        text = state.status + if (state.dirty) " •" else "",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(8.dp)
        ) {
            CodeEditor(
                value = state.text,
                onValueChange = onEditorValueChange,
                modifier = Modifier.fillMaxSize(),
                textStyle = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = fontSize.sp,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                onTextLayout = { textLayout = it }
            )
            if (acExpanded && acSuggestions.isNotEmpty()) {
                DropdownMenu(
                    expanded = true,
                    onDismissRequest = { acExpanded = false },
                    offset = with(density) {
                        DpOffset(acCursorPx.x.toDp(), (acCursorPx.y + 6).toDp())
                    }
                ) {
                    acSuggestions.forEach { word ->
                        DropdownMenuItem(
                            text = { Text(word, style = MaterialTheme.typography.bodyMedium) },
                            onClick = { acceptSuggestion(word) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchRow(
    query: String,
    count: Int,
    index: Int,
    onQuery: (String) -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onClose: () -> Unit,
) {
    Surface(shadowElevation = 4.dp, color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = query,
                onValueChange = onQuery,
                singleLine = true,
                placeholder = { Text("Поиск…") },
                textStyle = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "$index/$count",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
            IconButton(onClick = onPrev, enabled = count > 0) {
                Icon(Icons.Filled.KeyboardArrowUp, "Предыдущее")
            }
            IconButton(onClick = onNext, enabled = count > 0) {
                Icon(Icons.Filled.KeyboardArrowDown, "Следующее")
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, "Закрыть поиск")
            }
        }
    }
}

@Composable
private fun SnippetBar(onInsert: (String) -> Unit) {
    Surface(shadowElevation = 4.dp, color = MaterialTheme.colorScheme.surfaceVariant) {
        LazyRow(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(SNIPPETS) { (label, snippet) ->
                AssistChip(
                    onClick = { onInsert(snippet) },
                    label = { Text(label) }
                )
            }
        }
    }
}

private fun insertSnippet(
    value: androidx.compose.ui.text.input.TextFieldValue,
    snippet: String
): androidx.compose.ui.text.input.TextFieldValue {
    val len = value.text.length
    val start = value.selection.start.coerceAtMost(len)
    val end = value.selection.end.coerceAtMost(len)
    val sb = StringBuilder(value.text)
    sb.replace(start, end, snippet)
    val newCursor = start + snippet.length
    return value.copy(text = sb.toString(), selection = TextRange(newCursor))
}
