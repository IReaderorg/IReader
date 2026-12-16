package ireader.data

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import ireader.data.core.JvmDatabaseHandler
import ireader.data.core.createDatabase
import ireader.data.statistics.ReadingStatisticsRepositoryImpl
import ireader.data.sync.SyncLocalDataSourceImpl
import ireader.domain.models.sync.BookSyncData
import ireader.domain.models.sync.ChapterSyncData
import ireader.domain.models.sync.HistorySyncData
import ireader.domain.models.sync.SyncTrackItem
import ireader.domain.models.sync.SyncProviderType
import ireader.domain.models.sync.UnifiedSyncManifest
import ireader.domain.preferences.prefs.AppPreferences
import ireader.domain.preferences.prefs.SyncPreferences
import ireader.domain.services.sync.SyncProvider
import ireader.domain.services.sync.UnifiedSyncEngine
import ireader.domain.usecases.statistics.TrackReadingProgressUseCase
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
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
    fun `cloud progress restores the library and reading totals to an empty device`() = runTest {
        val tablet = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        val phone = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        try {
            var cloud: String? = null
            val provider = mockk<SyncProvider> {
                every { type } returns SyncProviderType.GOOGLE_DRIVE
                every { name } returns "Test Drive"
                coEvery { isAuthenticated() } returns true
                coEvery { fetchRemoteManifest() } answers {
                    Result.success(cloud?.let { Json.decodeFromString<UnifiedSyncManifest>(it) })
                }
                coEvery { uploadManifest(any()) } answers {
                    cloud = Json.encodeToString(firstArg<UnifiedSyncManifest>())
                    Result.success(Unit)
                }
            }
            val preferences = mockk<SyncPreferences>(relaxed = true) {
                every { getSelectedProviderType() } returns provider.type
                every { lastSyncTimestamp().get() } returns 0L
                every { syncOnWifiOnly().get() } returns false
                every { syncChapterContentEnabled().get() } returns false
                every { syncReaderSettingsEnabled().get() } returns false
                every { syncTrackingEnabled().get() } returns false
                every { syncBooksEnabled().get() } returns true
                every { syncChaptersEnabled().get() } returns true
                every { syncProgressEnabled().get() } returns true
            }
            fun database(driver: JdbcSqliteDriver): JvmDatabaseHandler {
                ir.kazemcodes.infinityreader.Database.Schema.create(driver)
                return JvmDatabaseHandler(db = createDatabase(driver), driver = driver, preferencesHelper = mockk(relaxed = true))
            }
            val from = database(tablet)
            val to = database(phone)
            val source = SyncLocalDataSourceImpl(from)
            val target = SyncLocalDataSourceImpl(to)
            source.applyBooks(listOf(book("novel")))
            source.applyChapters(listOf(ChapterSyncData("1|one", "1|novel", "one", "One", read = true)))
            source.applyHistory(listOf(HistorySyncData("1|one", 1000, 300, 0.5, "1|novel")))
            from.await { readingStatisticsQueries.updateStatistics(90000, 150000, 30, 1000, 789) }
            ReadingStatisticsRepositoryImpl(from).incrementBooksCompleted()

            UnifiedSyncEngine(preferences, listOf(provider), source).syncNow().getOrThrow()
            val receiver = UnifiedSyncEngine(preferences, listOf(provider), target)
            receiver.syncNow().getOrThrow()
            assertEquals("novel", target.getBooks().single().key)
            assertTrue(target.getChapters().single().read)
            assertEquals(source.getHistory(), target.getHistory())
            val stats = ReadingStatisticsRepositoryImpl(to)
            assertEquals(150000L, stats.getStatistics().totalReadingTimeMinutes)
            assertEquals(90000, stats.getStatistics().totalChaptersRead)
            assertEquals(30, stats.getCurrentStreak())
            assertEquals(1, stats.getBooksCompleted())
            stats.addReadingTime(5)
            receiver.syncNow().getOrThrow()
            assertEquals(150005L, stats.getStatistics().totalReadingTimeMinutes)
        } finally {
            phone.close()
            tablet.close()
        }
    }

    @Test
    fun `a restored streak continues on the next day but a stale device cannot revive it after a gap`() = runTest {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        try {
            ir.kazemcodes.infinityreader.Database.Schema.create(driver)
            val handler = JvmDatabaseHandler(db = createDatabase(driver), driver = driver, preferencesHelper = mockk(relaxed = true))
            val stats = ReadingStatisticsRepositoryImpl(handler)
            val source = SyncLocalDataSourceImpl(handler)
            val day = 86_400_000L
            stats.updateStreakWithLongest(41, day)
            stats.updateStreakWithLongest(30, 50 * day)
            val tablet = source.mergeReadingStats(null)
            stats.resetStatistics()
            source.mergeReadingStats(tablet)
            val tracker = TrackReadingProgressUseCase(stats)
            tracker.updateReadingStreak(51 * day)
            assertEquals(31, stats.getCurrentStreak())
            assertEquals(41, stats.getLongestStreak())

            tracker.updateReadingStreak(54 * day)
            source.mergeReadingStats(tablet)
            assertEquals(1, stats.getCurrentStreak())
            assertEquals(54 * day, stats.getLastReadDate())
            assertEquals(41, stats.getLongestStreak())
        } finally {
            driver.close()
        }
    }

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
