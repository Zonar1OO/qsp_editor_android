package com.qsp.editor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.qsp.editor.ui.screens.EditorScreen
import com.qsp.editor.ui.screens.ReferenceScreen
import com.qsp.editor.ui.screens.RunScreen
import com.qsp.editor.ui.screens.SettingsScreen
import com.qsp.editor.ui.theme.QspEditorTheme
import com.qsp.editor.ui.theme.rememberAppSettings
import com.qsp.editor.viewmodel.EditorViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: EditorViewModel = viewModel()
            AppRoot(vm)
        }
    }
}

private enum class Screen { Editor, Reference, Settings, Run }

@Composable
private fun AppRoot(vm: EditorViewModel) {
    var screen by remember { mutableStateOf(Screen.Editor) }
    var runText by remember { mutableStateOf("") }
    val settings = rememberAppSettings()
    val dark = settings.darkTheme ?: isSystemInDarkTheme()
    QspEditorTheme(darkTheme = dark) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            // Системная «назад» из режима игры — возврат к редактору
            BackHandler(enabled = screen == Screen.Run) {
                screen = Screen.Editor
            }
            when (screen) {
                Screen.Editor -> EditorScreen(
                    vm,
                    fontSize = settings.fontSize,
                    onOpenReference = { screen = Screen.Reference },
                    onOpenSettings = { screen = Screen.Settings },
                    onRun = {
                        runText = vm.state.text.text
                        screen = Screen.Run
                    }
                )
                Screen.Reference -> ReferenceScreen(onBack = { screen = Screen.Editor })
                Screen.Settings -> SettingsScreen(settings, onBack = { screen = Screen.Editor })
                Screen.Run -> RunScreen(
                    gameText = runText,
                    onBack = { screen = Screen.Editor }
                )
            }
        }
    }
}
