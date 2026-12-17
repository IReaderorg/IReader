package ireader.presentation.ui.reader.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import ireader.presentation.ui.core.ui.rememberClipboardCopy
import ireader.presentation.ui.reader.withMatch
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

@Composable
fun SelectableTranslatableText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 16.sp,
    fontFamily: FontFamily? = null,
    textAlign: TextAlign? = null,
    color: Color = Color.Unspecified,
    lineHeight: TextUnit = TextUnit.Unspecified,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    selectable: Boolean = true,
    paragraphTranslationEnabled: Boolean = false,
    onTextSelected: (String) -> Unit = {},
    highlight: IntRange? = null,
    onTranslateRequest: (String) -> Unit = {}
) {
    val copyToClipboard = rememberClipboardCopy()
    var selectedText by remember(text, paragraphTranslationEnabled) { mutableStateOf<String?>(null) }
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    val target = if (highlight != null) rememberMatchTarget(text, highlight.first, textLayoutResult) else null
    Box(modifier = modifier) {
        val paragraph = @Composable {
            Text(
                text = text.withMatch(highlight),
                fontSize = fontSize,
                fontFamily = fontFamily,
                textAlign = textAlign,
                color = color,
                lineHeight = lineHeight,
                letterSpacing = letterSpacing,
                fontWeight = fontWeight,
                onTextLayout = { if (paragraphTranslationEnabled || target != null) textLayoutResult = it },
                modifier = (if (target != null) Modifier.bringIntoViewRequester(target) else Modifier)
                    .then(if (!paragraphTranslationEnabled) Modifier else Modifier.pointerInput(text) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val press = awaitLongPressOrCancellation(down.id) ?: return@awaitEachGesture
                            val layout = textLayoutResult ?: return@awaitEachGesture
                            val position = layout.getOffsetForPosition(press.position)
                            val selection = extractParagraphAtPosition(text, position)
                            if (selection.isNotBlank()) {
                                press.consume()
                                selectedText = selection
                            }
                        }
                    })
            )
        }
        if (selectable) SelectionContainer(content = paragraph) else paragraph()

        selectedText?.let { selection ->
            ParagraphTranslationMenu(
                selectedText = selection,
                onTranslate = { onTranslateRequest(selection) },
                onCopy = { copyToClipboard(selection) },
                onDismiss = { selectedText = null }
            )
        }
    }
}

@Composable
private fun rememberMatchTarget(text: String, start: Int, layout: TextLayoutResult?): BringIntoViewRequester {
    val target = remember { BringIntoViewRequester() }
    LaunchedEffect(text, start, layout) {
        if (layout != null && start in text.indices && layout.layoutInput.text.text == text) {
            target.bringIntoView(layout.getBoundingBox(start))
        }
    }
    return target
}

/**
 * Extract the paragraph containing the given position
 * A paragraph is defined as text between newlines or the entire text if no newlines
 */
private fun extractParagraphAtPosition(text: String, position: Int): String {
    if (position < 0 || position >= text.length) return ""

    // Find the start of the paragraph (previous newline or start of text)
    var start = position
    while (start > 0 && text[start - 1] != '\n') {
        start--
    }

    // Find the end of the paragraph (next newline or end of text)
    var end = position
    while (end < text.length && text[end] != '\n') {
        end++
    }

    return text.substring(start, end).trim()
}
