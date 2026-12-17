package ireader.presentation.ui.reader

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle

/** Result navigation does not animate through every intervening paragraph. */
@Composable
fun ReaderMatchEffect(list: LazyListState, match: ChapterMatch?, firstParagraph: Int = 0) {
    LaunchedEffect(list, match, firstParagraph) {
        if (match == null) return@LaunchedEffect
        val target = match.paragraph + firstParagraph
        val layout = list.layoutInfo
        val visible = layout.visibleItemsInfo.firstOrNull { it.index == target }
        if (visible == null || visible.offset < layout.viewportStartOffset ||
            visible.offset + visible.size > layout.viewportEndOffset
        ) {
            list.scrollToItem(target, -layout.viewportSize.height / 4)
        }
    }
}

@Composable
internal fun String.withMatch(range: IntRange?): AnnotatedString =
    remember(this) { AnnotatedString(this) }.withMatch(range)

@Composable
internal fun AnnotatedString.withMatch(range: IntRange?): AnnotatedString {
    if (range == null || range.isEmpty() || range.first < 0 || range.last >= length) return this
    val colors = MaterialTheme.colorScheme
    return remember(this, range, colors) {
        AnnotatedString.Builder(this).apply {
            addStyle(
                SpanStyle(color = colors.onPrimary, background = colors.primary),
                range.first,
                range.last + 1
            )
        }.toAnnotatedString()
    }
}
