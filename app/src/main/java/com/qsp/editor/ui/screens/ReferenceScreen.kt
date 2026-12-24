package com.qsp.editor.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val REFERENCE = listOf(
    "loc" to "Описание локации. Имя сразу после loc, тело — до end.",
    "act" to "Действие игрока: act \"Текст\": <команды> end.",
    "end" to "Закрывает блок loc/act/if/while/func/dynamic.",
    "msg" to "Выводит сообщение: msg \"Привет\".",
    "gt" to "Переход в локацию по имени: gt main.",
    "gs" to "Текст статус-строки: gs 'жизнь: 100'.",
    "goto" to "Переход по вычисляемому имени локации.",
    "kill" to "Удаляет локацию из игры: kill locname.",
    "clr" to "Очищает главное окно.",
    "cls" to "Очищает статус-строку.",
    "p / pl" to "Вывод текста в главное окно (pl — с новой строки).",
    "inv" to "Выводит содержимое инвентаря.",
    "use / unuse" to "Надеть/снять объект.",
    "take / drop" to "Взять/выбросить объект из инвентаря.",
    "if / else / elseif" to "Условный блок: if a > b: ... end.",
    "while" to "Цикл: while x < 10: ... end.",
    "for" to "Цикл по массиву: for \$i from arr: ... end.",
    "func / endfunc" to "Функция: func add(a,b): ... endfunc.",
    "dynamic / enddynamic" to "Динамическая локация, пересчитывается при показе.",
    "exec" to "Выполняет строку как код QSP: exec \"msg 'x'\".",
    "wait" to "Пауза в миллисекундах: wait 500.",
    "'" to "Однострочный комментарий до конца строки.",
    "*" to "В старом синтаксисе — метка локации/действия в начале строки.",
    "xgoto" to "Переход в локацию, имя которой лежит в переменной.",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferenceScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Справочник QSP") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(padding)
        ) {
            items(REFERENCE) { (key, desc) ->
                ListItem(
                    headlineContent = {
                        Text(key, style = MaterialTheme.typography.titleSmall)
                    },
                    supportingContent = { Text(desc) }
                )
                HorizontalDivider()
            }
        }
    }
}
