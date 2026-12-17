package ireader.data

import io.mockk.mockk
import ireader.core.source.model.Text
import ireader.data.core.JvmDatabaseHandler
import ireader.data.core.createDatabase
import ireader.data.repository.LibraryRepositoryImpl
import ireader.domain.models.entities.LibraryBook
import ireader.domain.preferences.prefs.AppPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LibraryDownloadCountTest {
    @Test
    fun readChaptersAreNotDownloads() {
        val book = LibraryBook(id = 12, sourceId = 3, key = "t", title = "Tide", status = 0, cover = "")
        book.readCount = 6
        book.unreadCount = 1
        assertNull(book.toBookItem().downloaded)
        assertEquals(7, book.toBookItem().totalChapters)
    }

    @Test
    fun countsAreGroupedByBookAndFollowStoredContentRegardlessOfReadState() = runTest {
        val driver = createTestDriver()
        try {
            ir.kazemcodes.infinityreader.Database.Schema.create(driver)
            val db = createDatabase(driver)
            val repository = LibraryRepositoryImpl(
                JvmDatabaseHandler(db = db, driver = driver, preferencesHelper = mockk<AppPreferences>(relaxed = true))
            )
            fun chapter(id: Long, bookId: Long, read: Boolean, downloaded: Boolean) {
                db.chapterQueries.upsert(
                    id = id,
                    bookId = bookId,
                    key = "chapter-$id",
                    name = "Chapter $id",
                    translator = "",
                    read = read,
                    bookmark = false,
                    last_page_read = 0L,
                    chapter_number = id.toFloat(),
                    source_order = id,
                    date_fetch = 0L,
                    date_upload = 0L,
                    content = if (downloaded) listOf(Text("The boat returned in the morning.")) else emptyList(),
                    type = 1L,
                )
            }
            chapter(1, 14, read = true, downloaded = false)
            chapter(2, 14, read = false, downloaded = true)
            chapter(3, 15, read = true, downloaded = true)
            chapter(4, 15, read = false, downloaded = true)
            chapter(5, 16, read = true, downloaded = false)

            val counts = repository.subscribeDownloadedChapterCounts()
            assertEquals(mapOf(14L to 1, 15L to 2), counts.first())
            db.chapterQueries.clearChapterContent(listOf(4L))
            assertEquals(mapOf(14L to 1, 15L to 1), counts.first())
        } finally {
            driver.close()
        }
    }
}
