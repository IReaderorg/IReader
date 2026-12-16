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
import ireader.domain.repositories.SyncChange
import ireader.domain.services.sync.SyncProvider
import ireader.domain.services.sync.UnifiedSyncEngine
import ireader.domain.usecases.statistics.TrackReadingProgressUseCase
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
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
    fun readingStatisticsTriggerSyncOnlyWhenTransferredValuesChange() = runTest {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        ir.kazemcodes.infinityreader.Database.Schema.create(driver)
        val db = createDatabase(driver)
        val handler = JvmDatabaseHandler(
            db = db, driver = driver, preferencesHelper = mockk(relaxed = true),
            queryDispatcher = StandardTestDispatcher(testScheduler)
        )
        val changes = mutableListOf<SyncChange>()
        val collector = launch { SyncLocalDataSourceImpl(handler).observeSyncChanges().collect { changes += it } }
        try {
            testScheduler.advanceUntilIdle()
            db.readingStatisticsQueries.initializeIfNeeded()
            testScheduler.advanceUntilIdle()
            db.readingStatisticsQueries.updateLastInteractionTime(99L)
            testScheduler.advanceUntilIdle()
            assertTrue(changes.isEmpty(), "No-op and buddy changes should not trigger a sync: $changes")

            db.readingStatisticsQueries.addReadingTime(5)
            testScheduler.advanceUntilIdle()
            assertEquals(listOf(SyncChange.HISTORY), changes)
        } finally {
            collector.cancelAndJoin()
            driver.close()
        }
    }

    @Test
    fun cloudProgressRestoresLibraryAndReadingTotalsOnEmptyDevice() = runTest {
        val tablet = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        val phone = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        try {
            val provider = inMemoryProvider()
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
            val from = database(tablet)
            val to = database(phone)
            val source = SyncLocalDataSourceImpl(from)
            val target = SyncLocalDataSourceImpl(to)
            source.applyBooks(listOf(book("novel")))
            source.applyChapters(listOf(ChapterSyncData("1|one", "1|novel", "one", "One", read = true)))
            source.applyHistory(listOf(HistorySyncData("1|one", 1000, 300, 0.5, "1|novel")))
            from.await { readingStatisticsQueries.updateStatistics(90000, 150000, 30, 1000, 789) }
            ReadingStatisticsRepositoryImpl(from).incrementBooksCompleted()

            val sender = UnifiedSyncEngine(preferences, listOf(provider), source)
            assertEquals(provider.type, sender.syncNow().getOrThrow().provider)
            val receiver = UnifiedSyncEngine(preferences, listOf(provider), target)
            val restored = receiver.syncNow().getOrThrow()
            assertEquals(1, restored.booksSyncedCount)
            assertEquals(1, restored.chaptersSyncedCount)
            assertEquals(1, restored.progressSyncedCount)
            assertEquals("novel", target.getBooks().single().key)
            assertTrue(target.getChapters().single().read)
            assertEquals(source.getHistory(), target.getHistory())
            val stats = ReadingStatisticsRepositoryImpl(to)
            assertEquals(150000L, stats.getStatistics().totalReadingTimeMinutes)
            assertEquals(90000, stats.getStatistics().totalChaptersRead)
            assertEquals(30, stats.getCurrentStreak())
            assertEquals(1, stats.getBooksCompleted())
            stats.addReadingTime(5)
            assertEquals(0, receiver.syncNow().getOrThrow().progressSyncedCount)
            assertEquals(150005L, stats.getStatistics().totalReadingTimeMinutes)
        } finally {
            phone.close()
            tablet.close()
        }
    }

    private fun inMemoryProvider(): SyncProvider {
        var manifest: String? = null
        return mockk<SyncProvider> {
            every { type } returns SyncProviderType.GOOGLE_DRIVE
            every { name } returns "Test Drive"
            coEvery { isAuthenticated() } returns true
            coEvery { fetchRemoteManifest() } answers {
                Result.success(manifest?.let { Json.decodeFromString<UnifiedSyncManifest>(it) })
            }
            coEvery { uploadManifest(any()) } answers {
                manifest = Json.encodeToString(firstArg<UnifiedSyncManifest>())
                Result.success(Unit)
            }
        }
    }

    private fun database(driver: JdbcSqliteDriver): JvmDatabaseHandler {
        ir.kazemcodes.infinityreader.Database.Schema.create(driver)
        return JvmDatabaseHandler(
            db = createDatabase(driver), driver = driver, preferencesHelper = mockk(relaxed = true)
        )
    }

    @Test
    fun restoredStreakContinuesUntilGapAndIgnoresStaleDevice() = runTest {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        try {
            val handler = database(driver)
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
