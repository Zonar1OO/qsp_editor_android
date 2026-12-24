package com.qsp.editor.qsp

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

/**
 * Лёгкий лексер/подсветка синтаксиса QSP (формат qsps).
 *
 * Строит [AnnotatedString] той же длины, что и исходный текст
 * (цвета накладываются поверх символов, символы не меняются),
 * поэтому подходит как VisualTransformation для TextField
 * с тождественным отображением смещений курсора.
 *
 * Синтаксис по официальной грамматике QSP (QSPFoundation/qsp, help/qsp_grammar.peg):
 *  - комментарий: `!` до конца строки (в позиции statement'а);
 *  - строки: '...' и "...", удвоенная кавычка — экранирование, <<выражение>> — подстановка;
 *  - метка: строка, начинающаяся с `:`;
 *  - заголовок локации: строка, начинающаяся с `#`;
 *  - звёздные statement'ы: *p, *pl, *nl, *clear, *clr.
 */
object QspHighlight {

    private val commentStyle = SpanStyle(color = Color(0xFF6A9955), fontStyle = FontStyle.Italic)
    private val stringStyle = SpanStyle(color = Color(0xFFCE9178))
    private val numberStyle = SpanStyle(color = Color(0xFFB5CEA8))
    private val keywordStyle = SpanStyle(color = Color(0xFFC586C0), fontWeight = FontWeight.Bold)
    private val functionStyle = SpanStyle(color = Color(0xFF4EC9B0))
    private val constantStyle = SpanStyle(color = Color(0xFF569CD6))
    private val labelStyle = SpanStyle(color = Color(0xFFDCDCAA), fontWeight = FontWeight.Bold)
    private val locationStyle = SpanStyle(color = Color(0xFF4FC1FF), fontWeight = FontWeight.Bold)
    private val variableStyle = SpanStyle(color = Color(0xFF9CDCFE))
    private val operatorStyle = SpanStyle(color = Color(0xFFD4D4D4))

    private val OPERATOR_CHARS = "+-*/\\^&|<>=%#.,:()[]{};!?".toSet()

    private fun isNameChar(c: Char) = c.isLetterOrDigit() || c == '_'

    fun highlight(text: String): AnnotatedString {
        val builder = AnnotatedString.Builder()
        builder.append(text)
        val n = text.length
        var i = 0
        var lineStart = true          // с начала строки ещё не было токенов
        var prevNonWs: Char = '\n'    // последний не-пробельный символ (для `!` после `&`)

        while (i < n) {
            val c = text[i]
            when {
                c == '\n' -> { lineStart = true; prevNonWs = '\n'; i++ }
                c == ' ' || c == '\t' || c == '\r' -> i++

                // Комментарий: '!' в позиции statement'а (начало строки или после '&')
                c == '!' && (lineStart || prevNonWs == '&') -> {
                    val start = i
                    while (i < n && text[i] != '\n') i++
                    builder.addStyle(commentStyle, start, i)
                    lineStart = false
                    prevNonWs = '!'
                }

                // Заголовок локации: '# имя' в начале строки
                c == '#' && lineStart -> {
                    val start = i
                    while (i < n && text[i] != '\n') i++
                    builder.addStyle(locationStyle, start, i)
                    lineStart = false
                    prevNonWs = '#'
                }

                // Метка: ': имя' в начале строки
                c == ':' && lineStart -> {
                    val start = i
                    while (i < n && text[i] != '\n') i++
                    builder.addStyle(labelStyle, start, i)
                    lineStart = false
                    prevNonWs = ':'
                }

                // Звёздные statement'ы: *p, *pl, *nl, *clear, *clr
                c == '*' -> {
                    val kw = QspKeywords.STAR_STATEMENTS.firstOrNull { k ->
                        i + k.length <= n &&
                            text.regionMatches(i, k, 0, k.length, ignoreCase = true) &&
                            (i + k.length >= n || !isNameChar(text[i + k.length]))
                    }
                    if (kw != null) {
                        builder.addStyle(keywordStyle, i, i + kw.length)
                        i += kw.length
                        lineStart = false
                        prevNonWs = '*'
                    } else {
                        val start = i
                        while (i < n && text[i] in OPERATOR_CHARS && text[i] != '!') i++
                        if (i == start) i++
                        builder.addStyle(operatorStyle, start, i)
                        lineStart = false
                        prevNonWs = text[i - 1]
                    }
                }

                // Строки: '...' и "...", '' / "" — экранирование
                c == '"' || c == '\'' -> {
                    val start = i
                    val quote = c
                    i++
                    while (i < n) {
                        if (text[i] == quote) {
                            if (i + 1 < n && text[i + 1] == quote) { i += 2; continue }
                            i++; break
                        }
                        if (text[i] == '\n') lineStart = true
                        i++
                    }
                    builder.addStyle(stringStyle, start, i)
                    lineStart = false
                    prevNonWs = quote
                }

                // Числа: 123, 1.5, 2e-3
                c.isDigit() -> {
                    val start = i
                    while (i < n && text[i].isDigit()) i++
                    if (i + 1 < n && text[i] == '.' && text[i + 1].isDigit()) {
                        i++
                        while (i < n && text[i].isDigit()) i++
                    }
                    if (i < n && (text[i] == 'e' || text[i] == 'E')) {
                        var j = i + 1
                        if (j < n && (text[j] == '+' || text[j] == '-')) j++
                        if (j < n && text[j].isDigit()) {
                            i = j
                            while (i < n && text[i].isDigit()) i++
                        }
                    }
                    builder.addStyle(numberStyle, start, i)
                    lineStart = false
                    prevNonWs = text[i - 1]
                }

                // Неопределённость '?'
                c == '?' -> {
                    builder.addStyle(constantStyle, i, i + 1)
                    i++
                    lineStart = false
                    prevNonWs = '?'
                }

                // Пользовательские @функции / @@statement'ы
                c == '@' -> {
                    val start = i
                    while (i < n && text[i] == '@') i++
                    while (i < n && isNameChar(text[i])) i++
                    builder.addStyle(functionStyle, start, i)
                    lineStart = false
                    prevNonWs = '@'
                }

                // Строки с префиксом типа: $str, #num, %tuple
                c == '$' || c == '#' || c == '%' -> {
                    val start = i
                    i++
                    if (i < n && (text[i].isLetter() || text[i] == '_')) {
                        while (i < n && isNameChar(text[i])) i++
                        builder.addStyle(variableStyle, start, i)
                    } else {
                        builder.addStyle(operatorStyle, start, i)
                    }
                    lineStart = false
                    prevNonWs = text[i - 1]
                }

                // Идентификаторы, ключевые слова и функции
                c.isLetter() || c == '_' -> {
                    val start = i
                    while (i < n && isNameChar(text[i])) i++
                    val word = text.substring(start, i)
                    val lw = word.lowercase()
                    val style = when {
                        lw in QspKeywords.STATEMENTS -> keywordStyle
                        lw in QspKeywords.FUNCTIONS -> functionStyle
                        else -> null
                    }
                    if (style != null) builder.addStyle(style, start, i)
                    lineStart = false
                    prevNonWs = text[i - 1]
                }

                // Операторы и пунктуация
                c in OPERATOR_CHARS -> {
                    val start = i
                    while (i < n && text[i] in OPERATOR_CHARS && text[i] != '!') i++
                    if (i == start) i++
                    builder.addStyle(operatorStyle, start, i)
                    lineStart = false
                    prevNonWs = text[i - 1]
                }

                else -> { i++; lineStart = false; prevNonWs = c }
            }
        }
        return builder.toAnnotatedString()
    }
}
