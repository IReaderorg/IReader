package ireader.data

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import io.mockk.mockk
import ireader.data.core.JvmDatabaseHandler
import ireader.data.core.createDatabase
import ireader.data.sync.SyncLocalDataSourceImpl
import ireader.domain.models.sync.BookSyncData
import ireader.domain.models.sync.ChapterSyncData
import ireader.domain.models.sync.HistorySyncData
import ireader.domain.models.sync.SyncTrackItem
import ireader.domain.preferences.prefs.AppPreferences
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SyncLocalDataSourceTest {
    private fun book(id: String, favorite: Boolean = true) = BookSyncData(
        globalId = "1|$id", sourceId = "1", key = id, title = id,
        author = "", coverUrl = "", favorite = favorite, addedAt = 20, updatedAt = 20,
        genres = emptyList(), status = 0, description = ""
    )

    @Test
    fun `history matches the parent book when chapter URLs repeat`() = runTest {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        try {
            ir.kazemcodes.infinityreader.Database.Schema.create(driver)
            val db = createDatabase(driver)
            val source = SyncLocalDataSourceImpl(JvmDatabaseHandler(
                db = db, driver = driver, preferencesHelper = mockk<AppPreferences>(relaxed = true)
            ))
            source.applyBooks(listOf(book("first"), book("second", false)))
            source.applyBooks(listOf(book("second")))
            source.applyChapters(listOf(
                ChapterSyncData("1|same", "1|first", "same", "First"),
                ChapterSyncData("1|same", "1|second", "same", "Second")
            ))
            source.applyHistory(listOf(HistorySyncData("1|same", 1000, 300, 0.5, "1|second")))
            source.applyHistory(listOf(HistorySyncData("1|same", 2000, 0, 0.7, "1|second")))

            val second = db.bookQueries.findBookBySourceAndUrl(1, "second").executeAsOne()
            val chapter = db.chapterQueries.findChapterByBookAndUrl(second._id, "same").executeAsOne()
            assertEquals(chapter._id, db.historyQueries.getProgressWithChapters().executeAsOne().chapter_id)
            assertEquals(HistorySyncData("1|same", 2000, 300, 0.7, "1|second"), source.getHistory().single())
            assertTrue(second.favorite)
            val link = SyncTrackItem("1|second", 1, 42, "Second", 7f)
            source.applyTracking(listOf(link))
            val saved = db.trackQueries.getTrack(second._id, 1).executeAsOne()
            assertEquals(0L, saved.entry_id)
            source.applyTracking(listOf(link.copy(lastRead = 12f)))
            assertEquals(listOf(link.copy(lastRead = 12f)), source.getTracking())
            assertEquals(saved.id, db.trackQueries.getTrack(second._id, 1).executeAsOne().id)

            source.deleteBooksByGlobalIds(listOf("1|second"))
            assertFalse(source.getBooks().single { it.key == "second" }.favorite)
            assertEquals(2, source.getChapters().size)
            assertEquals(300L, source.getHistory().single().timeRead)
        } finally {
            driver.close()
        }
    }
}
