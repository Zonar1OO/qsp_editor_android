package com.qsp.editor.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.qsp.editor.qsp.QspHighlight

/**
 * Редактор кода QSP на базе BasicTextField с подсветкой синтаксиса.
 *
 * Подсветка реализована через VisualTransformation: мы отдаём уже
 * разукрашенный AnnotatedString той же длины, а смещения курсора
 * отображаем тождественно (OffsetMapping.Identity).
 */
@Composable
fun CodeEditor(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = LocalTextStyle.current,
    onTextLayout: (TextLayoutResult) -> Unit = {},
) {
    val highlighted = remember(value.text) { QspHighlight.highlight(value.text) }
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxSize(),
        textStyle = textStyle,
        cursorBrush = SolidColor(Color.White),
        visualTransformation = HighlightTransformation(highlighted),
        onTextLayout = onTextLayout,
    )
}

private class HighlightTransformation(
    private val annotated: AnnotatedString
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        return TransformedText(annotated, OffsetMapping.Identity)
    }
}
