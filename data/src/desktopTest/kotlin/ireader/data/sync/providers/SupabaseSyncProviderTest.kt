package ireader.data.sync.providers

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import ireader.domain.data.repository.RemoteRepository
import ireader.domain.models.remote.User
import ireader.domain.models.sync.UnifiedSyncManifest
import ireader.domain.preferences.prefs.SupabasePreferences
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.assertEquals

class SupabaseSyncProviderTest {
    private val remote = mockk<RemoteRepository>()
    private val preferences = mockk<SupabasePreferences>()
    private val provider = SupabaseSyncProvider(remote, preferences)

    init {
        every { preferences.isPersonalSupabaseConfigured() } returns true
        every { preferences.getEffectiveSyncUrl() } returns "https://personal.example.org"
        coEvery { remote.getCurrentUser() } returns Result.success(
            User("reader", "reader@example.org", "reader", null, 1, false)
        )
    }

    @Test
    fun `failed manifest lookup cannot fall back to an empty library`() = runTest {
        coEvery { remote.getSyncManifest("reader") } returns Result.failure(Exception("offline"))
        coEvery { remote.getSyncedBooks("reader") } returns Result.success(emptyList())

        assertTrue(provider.fetchRemoteManifest().isFailure)
        coVerify(exactly = 0) { remote.getSyncedBooks(any()) }
    }

    @Test
    fun `failed manifest save cannot report success`() = runTest {
        coEvery { remote.getSyncManifest("reader") } returns Result.success("""{"version":1,"timestamp":100}""")
        coEvery { remote.saveSyncManifest("reader", any()) } returns Result.failure(Exception("quota"))

        provider.fetchRemoteManifest().getOrThrow()
        assertTrue(provider.uploadManifest(UnifiedSyncManifest()).isFailure)
        coVerify(exactly = 1) { remote.saveSyncManifest("reader", any()) }
    }

    @Test
    fun `a database switch after reading cannot upload to a different destination`() = runTest {
        coEvery { remote.getSyncManifest("reader") } returns Result.success("""{"version":1,"timestamp":100}""")
        coEvery { remote.saveSyncManifest(any(), any()) } returns Result.success(Unit)
        assertEquals(100L, provider.fetchRemoteManifest().getOrThrow()?.timestamp)
        every { preferences.getEffectiveSyncUrl() } returns "https://second.example.org"
        assertTrue(provider.uploadManifest(UnifiedSyncManifest()).isFailure)
        coVerify(exactly = 0) { remote.saveSyncManifest(any(), any()) }
    }
}
