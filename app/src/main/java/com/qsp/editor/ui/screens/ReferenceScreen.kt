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
    // Структура файла (формат qsps)
    "# имя" to "Начало локации; закрывается строкой «---» (достаточно «--»).",
    "! ..." to "Комментарий до конца строки.",
    "&" to "Разделитель нескольких операторов в одной строке.",
    // Вывод
    "*pl / *p" to "Вывод строки/абзаца в главное окно: *pl 'Текст'.",
    "*nl / *clear" to "Пустая строка / очистка главного окна.",
    "pl / p / nl" to "Вывод без принудительной очистки: pl 'Текст'.",
    "clear / clr / cls" to "Очистка главного окна / статус-строки.",
    "msg" to "Модальное окно с сообщением: msg 'Привет'.",
    "wait" to "Пауза в миллисекундах: wait 500.",
    "menu" to "Меню выбора: menu 'Заголовок', 'п.1', 'п.2'.",
    // Локации и переходы
    "gt / goto" to "Переход в локацию: gt 'main' (goto — по выражению).",
    "xgoto / xgt" to "Переход в локацию, имя которой лежит в переменной.",
    "gs / gosub" to "Вызов подпрограммы-локации: gs 'имя'.",
    "jump" to "Переход на метку внутри локации: jump :метка.",
    ":метка" to "Метка в начале строки; цель для jump.",
    // Условия и циклы
    "if / elseif / else" to "Условие: if a > b: ... elseif ...: ... else: ... end.",
    "loop / while / step" to "Цикл: loop while x < 10: ... end (шаг — step).",
    "end" to "Закрывает блок if / act / loop.",
    // Присваивание
    "= / set / let" to "Присваивание: x = 1, x += 2 (set/let — необязательны).",
    "local / alias" to "Локальная переменная / псевдоним имени.",
    "? / <<...>>" to "Неопределённость; подстановка выражения в строке: 'x=<<n>>'.",
    // Действия и объекты
    "act" to "Действие: act 'Текст': код — или блок act ... end.",
    "cla / delact" to "Очистить все действия / удалить действие по номеру.",
    "addobj / delobj" to "Добавить/удалить объект: addobj 'яблоко', 'Взять'.",
    "modobj / killobj" to "Изменить/полностью удалить объект.",
    "unselect / unsel" to "Снять выделение с объекта или действия.",
    // Панели
    "showacts / showobjs" to "Показать/скрыть панель действий/объектов.",
    "showstat / showinput" to "Показать/скрыть панель переменных/ввода.",
    // Переменные и массивы
    "setvar / insvar" to "Работа с переменными-массивами.",
    "killvar / killall" to "Удалить переменную / все переменные.",
    "copyarr / movearr" to "Копирование/перемещение массивов.",
    "sortarr / scanstr / unpackarr" to "Сортировка, поиск, распаковка массивов.",
    // Файлы и медиа
    "opengame / savegame" to "Загрузка/сохранение состояния игры.",
    "openqst / inclib / freelib" to "Открытие игры и подключение библиотек.",
    "play / close / view" to "Звук: play 'файл.wav', view — картинка.",
    "settimer" to "Таймер: settimer 1000 (каждую секунду — counter).",
    "refint" to "Принудительное обновление интерфейса.",
    // Выполнение кода
    "dynamic / exec" to "Выполнить строку как код QSP: exec \"msg 'x'\".",
    // Выражения
    "and / or / mod" to "Логические операторы и остаток от деления.",
    "no / obj / loc" to "Унарные операторы: no x, obj(...), loc(...).",
    "@ / @@" to "Пользовательские функции (@) и statement'ы (@@).",
    "Функции" to "len, mid, str, val, iif, rand, rgb, arrsize, strfind, " +
        "ucase, lcase, trim, curloc, desc, getobj, qspver и др.",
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
