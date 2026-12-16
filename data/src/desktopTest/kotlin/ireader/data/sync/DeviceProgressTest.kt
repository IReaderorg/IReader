package ireader.data.sync

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import ireader.data.sync.datasource.SyncLocalDataSource
import ireader.data.sync.datasource.TransferDataSource
import ireader.data.sync.repository.SyncRepositoryImpl
import ireader.domain.models.sync.ChapterSyncData
import ireader.domain.models.sync.HistorySyncData
import ireader.domain.models.sync.SyncData
import ireader.domain.models.sync.SyncManifest
import ireader.domain.models.sync.SyncReadingStats
import ireader.domain.preferences.prefs.SyncPreferences
import ireader.domain.repositories.Connection
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DeviceProgressTest {
    @Test
    fun `wifi does not send history or reading totals when only chapter metadata is selected`() = runTest {
        val chapter = ChapterSyncData("1|one", "1|novel", "one", "One", dateFetch = 100)
        val local = mockk<SyncLocalDataSource>(relaxed = true) {
            coEvery { getChapters(false) } returns listOf(chapter)
            coEvery { getHistory() } returns listOf(HistorySyncData("1|one", 1000, 300, 0.5, "1|novel"))
            coEvery { getSyncMetadata(any()) } returns null
        }
        val prefs = mockk<SyncPreferences> {
            every { isServer() } returns false
            every { deviceName().get() } returns "Phone"
            every { deviceType().get() } returns ""
            every { syncLibrary().get() } returns true
            every { syncDownloadedChapters().get() } returns false
            every { syncReadingProgress().get() } returns false
        }
        val sent = io.mockk.slot<SyncData>()
        val transfer = mockk<TransferDataSource> {
            coEvery { sendManifest(any()) } returns Result.success(Unit)
            coEvery { receiveManifest() } returns Result.success(SyncManifest("tablet", 1, emptyList()))
            coEvery { sendData(capture(sent)) } returns Result.success(Unit)
        }
        val repository = SyncRepositoryImpl(
            discoveryDataSource = mockk { every { observeDiscoveredDevices() } returns emptyFlow() },
            transferDataSource = transfer,
            localDataSource = local,
            platformConfig = mockk { every { getDeviceId() } returns "phone" },
            syncPreferences = prefs
        )
        val connection = Connection("tablet", "Tablet")
        val (phone, tablet) = repository.exchangeManifests(connection).getOrThrow()
        assertEquals(null, phone.readingStats)
        assertTrue(repository.performSync(connection, phone, tablet).isSuccess)
        assertEquals(listOf(chapter), sent.captured.chapters)
        assertTrue(sent.captured.history.isEmpty())
    }

    @Test
    fun `wifi transfers reading totals even when both libraries already match`() = runTest {
        val stats = SyncReadingStats(150_000, 90_000, 60, 30, 41, 1000)
        val local = mockk<SyncLocalDataSource>(relaxed = true) {
            coEvery { mergeReadingStats(null) } returns stats
            coEvery { getSyncMetadata(any()) } returns null
        }
        val prefs = mockk<SyncPreferences> {
            every { isServer() } returns false
            every { deviceName().get() } returns "Phone"
            every { deviceType().get() } returns ""
            every { syncLibrary().get() } returns true
            every { syncDownloadedChapters().get() } returns false
            every { syncReadingProgress().get() } returns true
        }
        var wire = ""
        val transfer = mockk<TransferDataSource> {
            coEvery { sendManifest(any()) } answers {
                wire = Json.encodeToString(firstArg<SyncManifest>())
                Result.success(Unit)
            }
            coEvery { receiveManifest() } answers { Result.success(Json.decodeFromString<SyncManifest>(wire)) }
        }
        val repository = SyncRepositoryImpl(
            discoveryDataSource = mockk { every { observeDiscoveredDevices() } returns emptyFlow() },
            transferDataSource = transfer,
            localDataSource = local,
            platformConfig = mockk { every { getDeviceId() } returns "phone" },
            syncPreferences = prefs
        )
        val connection = Connection("tablet", "Tablet")
        val (phone, tablet) = repository.exchangeManifests(connection).getOrThrow()
        assertTrue(repository.performSync(connection, phone, tablet).isSuccess)
        coVerify(exactly = 1) { local.mergeReadingStats(stats) }
    }
}
