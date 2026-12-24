package com.qsp.editor.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qsp.editor.file.queryName
import com.qsp.editor.file.readText
import com.qsp.editor.file.writeText
import com.qsp.editor.ui.components.CodeEditor
import com.qsp.editor.viewmodel.EditorViewModel

private val SNIPPETS = listOf(
    "act" to "act \"Действие\"\n    \nend",
    "loc" to "loc name\n    \nend",
    "msg" to "msg \"Текст\"",
    "gt" to "gt locname",
    "gs" to "gs 'статус'",
    "if" to "if <условие>:\n    \nend",
    "while" to "while <условие>:\n    \nend",
    "func" to "func name(param):\n    \nendfunc",
    "inv" to "inv",
    "use" to "use obj",
    "kill" to "kill locname",
    "cls" to "cls",
    "' комм." to "' комментарий",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    fontSize: Int,
    onOpenReference: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val context = LocalContext.current
    // Читаем напрямую из ViewModel: state бэкнут mutableStateOf, поэтому
    // композиция перерисуется при любом изменении (new/open/save/typing).
    val state = viewModel.state
    var menuExpanded by remember { mutableStateOf(false) }

    val openLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri ?: return@rememberLauncherForActivityResult
        val name = queryName(context, uri) ?: "file.qsp"
        val content = readText(context, uri)
        if (content != null) {
            viewModel.openFromContent(name, content, uri)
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
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Filled.MoreVert, "Меню")
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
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
        },
        bottomBar = {
            Column {
                SnippetBar { snippet ->
                    viewModel.onTextChanged(insertSnippet(state.text, snippet))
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
        CodeEditor(
            value = state.text,
            onValueChange = viewModel::onTextChanged,
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(8.dp),
            textStyle = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = fontSize.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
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

private fun insertSnippet(value: androidx.compose.ui.text.input.TextFieldValue, snippet: String):
        androidx.compose.ui.text.input.TextFieldValue {
    val len = value.text.length
    val start = value.selection.start.coerceAtMost(len)
    val end = value.selection.end.coerceAtMost(len)
    val sb = StringBuilder(value.text)
    sb.replace(start, end, snippet)
    val newCursor = start + snippet.length
    return value.copy(text = sb.toString(), selection = TextRange(newCursor))
}
