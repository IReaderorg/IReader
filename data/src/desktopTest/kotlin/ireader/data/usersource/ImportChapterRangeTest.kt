package ireader.data.usersource

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import ireader.core.source.LocalSource
import ireader.core.source.model.Text
import ireader.domain.data.repository.BookRepository
import ireader.domain.data.repository.ChapterRepository
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.Chapter
import ireader.domain.usersource.importer.ChapterRange
import ireader.domain.usersource.importer.ImportChapterRange
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ImportChapterRangeTest {
    private val books = mockk<BookRepository>()
    private val chapters = mockk<ChapterRepository>()
    private val range = assertNotNull(ChapterRange.parse("https://example.org/chapter-{n}", 800, 801))

    @Test
    fun importsSelectedParagraphsAsOfflineChaptersInOneLibraryBook() = runTest {
        val engine = MockEngine { request ->
            respond("""<header>Menu</header><article><p>${request.url.encodedPath}</p><p>Second</p></article>""")
        }
        val book = slot<Book>()
        val batch = slot<List<Chapter>>()
        coEvery { books.find(any(), LocalSource.SOURCE_ID) } returns null
        coEvery { books.upsert(capture(book)) } returns 42L
        coEvery { chapters.insertChapters(capture(batch)) } returns listOf(1L, 2L)
        HttpClient(engine).use { client ->
            val importer = ImportChapterRangeImpl(client, books, chapters)
            val progress = mutableListOf<Int>()
            assertEquals(ImportChapterRange.Result.SAVED, importer("Novel", range, "article", "Chapter") { progress.add(it) })
            assertEquals(listOf(800, 801), progress)
        }
        assertTrue(book.captured.favorite)
        assertEquals("Novel", book.captured.title)
        assertEquals(LocalSource.SOURCE_ID, book.captured.sourceId)
        val saved = batch.captured
        assertEquals(listOf(800f, 801f), saved.map { it.number })
        assertTrue(saved.all { it.bookId == 42L })
        assertEquals(listOf("/chapter-800", "Second"), saved.first().content.map { (it as Text).text })
    }

    @Test
    fun missingSelectorAndFailedRequestsDoNotCreatePartialBooks() = runTest {
        val engine = MockEngine { request ->
            if (request.url.encodedPath.endsWith("800")) respond("<p>Text</p>")
            else respond("Not found", HttpStatusCode.NotFound)
        }
        coEvery { books.find(any(), LocalSource.SOURCE_ID) } returns null
        HttpClient(engine).use { client ->
            val importer = ImportChapterRangeImpl(client, books, chapters)
            assertEquals(ImportChapterRange.Result.NO_CONTENT, importer("Novel", range, "article", "Chapter") {})
            assertEquals(ImportChapterRange.Result.REQUEST_FAILED, importer("Novel", range, "", "Chapter") {})
            coVerify(exactly = 0) { books.upsert(any()) }
        }
    }

    @Test
    fun blankSelectorReadsBodyAndCleansUpOnDatabaseFailure() = runTest {
        val engine = MockEngine { respond("<p>One</p><p>Two</p><script>hidden</script>") }
        val batch = slot<List<Chapter>>()
        coEvery { books.find(any(), LocalSource.SOURCE_ID) } returns null
        coEvery { books.upsert(any()) } returns 43L
        coEvery { books.deleteBookById(43L) } returns Unit
        coEvery { chapters.insertChapters(capture(batch)) } throws IllegalStateException()
        HttpClient(engine).use { client ->
            val importer = ImportChapterRangeImpl(client, books, chapters)
            assertFailsWith<IllegalStateException> { importer("Novel", range, "", "Chapter") {} }
            assertEquals(listOf("One", "Two"), batch.captured.first().content.map { (it as Text).text })
            coVerify { books.deleteBookById(43L) }
        }
    }
}
