package com.qsp.editor.qsp

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

/**
 * Лёгкий лексер/подсветчик синтаксиса QSP.
 *
 * Строит [AnnotatedString] той же длины, что и исходный текст
 * (цвета накладываются поверх символов, символы не меняются),
 * поэтому его можно использовать как VisualTransformation для TextField
 * с тождественным отображением смещений курсора.
 */
object QspHighlight {

    private val commentStyle = SpanStyle(color = Color(0xFF6A9955), fontStyle = FontStyle.Italic)
    private val stringStyle = SpanStyle(color = Color(0xFFCE9178))
    private val numberStyle = SpanStyle(color = Color(0xFFB5CEA8))
    private val keywordStyle = SpanStyle(color = Color(0xFFC586C0), fontWeight = FontWeight.Bold)
    private val functionStyle = SpanStyle(color = Color(0xFF4EC9B0))
    private val constantStyle = SpanStyle(color = Color(0xFF569CD6))
    private val labelStyle = SpanStyle(color = Color(0xFFDCDCAA), fontWeight = FontWeight.Bold)
    private val operatorStyle = SpanStyle(color = Color(0xFFD4D4D4))

    private val OPERATOR_CHARS = "+-*/\\^&|!<>=%#.,:()[]{};".toSet()

    fun highlight(text: String): AnnotatedString {
        val builder = AnnotatedString.Builder()
        builder.append(text)
        var i = 0
        val n = text.length
        while (i < n) {
            val c = text[i]
            when {
                // Однострочный комментарий QSP начинается с апострофа
                c == '\'' -> {
                    val start = i
                    while (i < n && text[i] != '\n') i++
                    builder.addStyle(commentStyle, start, i)
                }
                // Строковый литерал в двойных кавычках, "" — экранированная кавычка
                c == '"' -> {
                    val start = i
                    i++
                    while (i < n) {
                        when {
                            text[i] == '"' && i + 1 < n && text[i + 1] == '"' -> i += 2
                            text[i] == '"' -> { i++; break }
                            text[i] == '\n' -> break
                            else -> i++
                        }
                    }
                    builder.addStyle(stringStyle, start, i)
                }
                // Числа (включая дробные и экспоненциальную запись)
                c.isDigit() -> {
                    val start = i
                    while (i < n && (text[i].isDigit() || text[i] == '.' ||
                            text[i].equals('e', true) || text[i] == '+' || text[i] == '-')
                    ) i++
                    builder.addStyle(numberStyle, start, i)
                }
                // Метка локации/действия в старом синтаксисе: строка, начинающаяся с '*'
                c == '*' && (i == 0 || text[i - 1] == '\n') -> {
                    val start = i
                    while (i < n && text[i] != '\n') i++
                    builder.addStyle(labelStyle, start, i)
                }
                // Идентификаторы, ключевые слова и функции
                c.isLetter() || c == '_' -> {
                    val start = i
                    while (i < n && (text[i].isLetterOrDigit() || text[i] == '_')) i++
                    val word = text.substring(start, i).lowercase()
                    val style = when {
                        word in QspKeywords.STRUCTURAL -> keywordStyle
                        word in QspKeywords.FUNCTIONS -> functionStyle
                        word in QspKeywords.CONSTANTS -> constantStyle
                        else -> null
                    }
                    if (style != null) builder.addStyle(style, start, i)
                }
                // Операторы и пунктуация
                c in OPERATOR_CHARS -> {
                    val start = i
                    while (i < n && text[i] in OPERATOR_CHARS) i++
                    builder.addStyle(operatorStyle, start, i)
                }
                else -> i++
            }
        }
        return builder.toAnnotatedString()
    }
}
