package ireader.desktop.ui

import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import ireader.domain.models.BookCover
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.HistoryWithRelations
import ireader.presentation.ui.core.coil.rememberBookCover
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class BookCoverComposeTest {
    @Test
    fun customCoverAndSourceUpdatesTakeEffectWithoutReopeningTheBook() = runComposeUiTest {
        val first = Book(id = 7L, sourceId = 2, key = "novel", title = "Moonrise", cover = "source.jpg")
        val book = mutableStateOf(first)
        lateinit var rendered: BookCover
        setContent {
            val cover = rememberBookCover(book.value)
            SideEffect { rendered = cover }
        }
        runOnIdle { assertEquals(BookCover.from(first), rendered) }
        book.value = first.copy(customCover = "local.jpg", lastUpdate = 1)
        runOnIdle {
            assertEquals("local.jpg", rendered.cover)
            assertTrue(rendered.hasCustomCover)
        }
        book.value = first.copy(cover = "new.jpg", lastUpdate = 2)
        runOnIdle { assertEquals(BookCover.from(book.value), rendered) }
    }

    @Test
    fun historyUsesFreshArtworkForTheSameReadingEntry() = runComposeUiTest {
        val first = Book(id = 7L, sourceId = 2, key = "novel", title = "Moonrise", cover = "source.jpg")
        val entry = mutableStateOf(
            HistoryWithRelations(
                id = 2, chapterId = 9, bookId = first.id, title = first.title,
                chapterName = "Moonlight", chapterNumber = 1f, readDuration = 42L, coverData = BookCover.from(first)
            )
        )
        lateinit var rendered: BookCover
        setContent {
            val cover = rememberBookCover(entry.value)
            SideEffect { rendered = cover }
        }
        runOnIdle { assertEquals(entry.value.coverData, rendered) }
        entry.value = entry.value.copy(coverData = BookCover.from(first.copy(customCover = "custom.jpg")))
        runOnIdle { assertEquals(entry.value.coverData, rendered) }
    }
}
