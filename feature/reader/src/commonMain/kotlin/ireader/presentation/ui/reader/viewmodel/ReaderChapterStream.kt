package ireader.presentation.ui.reader.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ireader.core.log.Log
import ireader.core.source.model.Page
import ireader.domain.models.entities.Chapter
import kotlinx.coroutines.CancellationException

/** One contiguous block of paragraphs followed by its chapter actions. */
class ReaderChapterSection(
    chapter: Chapter,
    val pages: List<Page>,
    val chapterIndex: Int,
    val start: Int
) {
    var chapter by mutableStateOf(chapter)
        private set

    internal fun updateBookmark(updated: Chapter) {
        if (updated.id == chapter.id) chapter = chapter.copy(bookmark = updated.bookmark)
    }

    val footer = start + pages.size
    fun relativePosition(index: Int) = (index - start).coerceIn(0, pages.size)
}

internal class ReaderChapterStream(anchor: Chapter, index: Int, pages: List<Page>) {
    val sections = mutableStateListOf(ReaderChapterSection(anchor, pages, index, 0))
    var loading by mutableStateOf(false)
        private set
    var hasMore by mutableStateOf(true)
        private set

    fun sectionAt(index: Int): ReaderChapterSection {
        val result = sections.binarySearch { it.start.compareTo(index) }
        return sections[if (result >= 0) result else (-result - 2).coerceAtLeast(0)]
    }

    suspend fun append(chapters: List<Chapter>, count: Int, fetch: suspend (Chapter) -> List<Page>) {
        if (loading || !hasMore || chapters.isEmpty()) return
        loading = true
        try {
            val last = sections.last()
            var index = last.chapterIndex
            if (chapters.getOrNull(index)?.id != last.chapter.id) {
                index = chapters.indexOfFirst { it.id == last.chapter.id }
            }
            if (index < 0) {
                hasMore = false
                return
            }
            repeat(count) {
                val next = chapters.getOrNull(++index)
                if (next == null) {
                    hasMore = false
                    return
                }
                val pages = fetch(next)
                if (pages.isEmpty()) {
                    hasMore = false
                    return
                }
                sections += ReaderChapterSection(next, pages, index, sections.last().footer + 1)
            }
            hasMore = index < chapters.lastIndex
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            hasMore = false
            Log.error("Could not load the following chapter", e)
        } finally {
            loading = false
        }
    }
}
