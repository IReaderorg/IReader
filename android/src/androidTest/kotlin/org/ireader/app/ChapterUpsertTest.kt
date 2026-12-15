package org.ireader.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import ireader.core.source.model.Text
import ireader.domain.data.repository.BookRepository
import ireader.domain.data.repository.ChapterRepository
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.Chapter
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.UUID

// Run on API 29 and 30+ to cover both SQLite implementations.
@RunWith(AndroidJUnit4::class)
class ChapterUpsertTest : KoinComponent {
    private val books: BookRepository by inject()
    private val chapters: ChapterRepository by inject()

    @Test
    fun refreshingAndRenamingImportedChapterPreservesIdAndContent() = runBlocking {
        val book = Book(sourceId = 1L, title = "Test EPUB", key = UUID.randomUUID().toString())
        val bookId = books.upsert(book)
        assertTrue(bookId > 0)
        try {
            val imported = Chapter(
                bookId = bookId, key = "chapter.xhtml", name = "One",
                content = listOf(Text("Original chapter text")),
            )
            chapters.insertChapters(listOf(imported))
            val id = chapters.findChaptersByBookId(bookId).single().id

            chapters.insertChapter(imported.copy(name = "Updated", content = emptyList()))
            val refreshed = chapters.findChaptersByBookIdWithContent(bookId).single()
            assertEquals(id, refreshed.id)
            assertEquals("Updated", refreshed.name)
            assertEquals(imported.content, refreshed.content)

            chapters.insertChapter(refreshed.copy(key = "renamed.xhtml", content = emptyList()))
            val renamed = chapters.findChaptersByBookIdWithContent(bookId).single()
            assertEquals(id, renamed.id)
            assertEquals("renamed.xhtml", renamed.key)
            assertEquals(imported.content, renamed.content)
        } finally {
            books.deleteBookById(bookId)
        }
    }
}
