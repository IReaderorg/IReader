package ireader.presentation.ui.reader

import ireader.core.source.model.Page
import ireader.core.source.model.Text
import kotlinx.coroutines.ensureActive
import kotlin.coroutines.coroutineContext

/** Offset within the source paragraph, independent of indentation and pagination. */
data class ChapterMatch(val paragraph: Int, val range: IntRange) {
    fun inFragment(index: Int, sourceStart: Int, length: Int): IntRange? {
        if (index != paragraph) return null
        val start = (range.first - sourceStart).coerceAtLeast(0)
        val end = (range.last - sourceStart).coerceAtMost(length - 1)
        return if (start <= end) start..end else null
    }
}

suspend fun findInPages(pages: List<Page>, query: String, firstParagraph: Int = 0): List<ChapterMatch> {
    if (query.isEmpty()) return emptyList()
    val matches = mutableListOf<ChapterMatch>()
    pages.forEachIndexed { index, page ->
        coroutineContext.ensureActive()
        if (page is Text) {
            var from = 0
            while (from < page.text.length) {
                val start = page.text.indexOf(query, from, ignoreCase = true)
                if (start < 0) break
                from = start + query.length
                matches += ChapterMatch(firstParagraph + index, start until from)
            }
        }
    }
    return matches
}
