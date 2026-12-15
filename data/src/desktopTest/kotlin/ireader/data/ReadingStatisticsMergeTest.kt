package ireader.data

import io.mockk.mockk
import ireader.data.core.JvmDatabaseHandler
import ireader.data.core.createDatabase
import ireader.data.statistics.ReadingStatisticsRepositoryImpl
import ireader.domain.preferences.prefs.AppPreferences
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ReadingStatisticsMergeTest {
    @Test
    fun `repeated imports keep higher totals and local reading details`() = runTest {
        val driver = createTestDriver()
        try {
            ir.kazemcodes.infinityreader.Database.Schema.create(driver)
            val db = createDatabase(driver)
            val repository = ReadingStatisticsRepositoryImpl(
                JvmDatabaseHandler(db = db, driver = driver, preferencesHelper = mockk<AppPreferences>(relaxed = true))
            )
            db.readingStatisticsQueries.updateStatistics(12, 20, 3, 456, 789)
            db.readingStatisticsQueries.updateBuddyProgress(5, 300)

            repository.mergeRemoteStatistics(minutes = 150_000, chapters = 8, books = 60, streak = 27)
            repository.incrementChaptersRead()
            repository.addReadingTime(5)
            repository.mergeRemoteStatistics(minutes = 150_000, chapters = 8, books = 60, streak = 27)

            val row = db.readingStatisticsQueries.getStatistics().executeAsOne()
            assertEquals(150_005L, row.total_reading_time_minutes)
            assertEquals(13L, row.total_chapters_read)
            assertEquals(60L, row.books_completed)
            assertEquals(27L, row.reading_streak)
            assertEquals(27L, row.longest_streak)
            assertEquals(456L, row.last_read_date)
            assertEquals(789L, row.total_words_read)
            assertEquals(300L, row.buddy_experience)
        } finally {
            driver.close()
        }
    }
}
