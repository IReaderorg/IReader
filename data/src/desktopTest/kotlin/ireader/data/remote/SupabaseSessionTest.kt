package ireader.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.user.UserInfo
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.spyk
import ireader.data.backend.BackendService
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SupabaseSessionTest {
    private val auth = mockk<Auth>()
    private val client = mockk<SupabaseClient> {
        every { pluginManager.installedPlugins } returns mapOf(Auth.key to auth)
    }
    private val backend = mockk<BackendService>()
    private val repository = SupabaseRemoteRepository(client, backend, mockk())
    private val account = mockk<UserInfo> { every { id } returns "reader" }

    @Test
    fun coldStartWaitsForStoredAccountBeforeSelectingSyncDestination() = runTest {
        var loaded = false
        coEvery { auth.awaitInitialization() } coAnswers {
            delay(100)
            loaded = true
        }
        every { auth.currentUserOrNull() } answers { if (loaded) account else null }
        coEvery { backend.query("users", mapOf("id" to "reader")) } returns Result.success(
            listOf(buildJsonObject {
                put("id", "reader")
                put("email", "reader@example.org")
            })
        )
        assertEquals("reader", repository.getCurrentUser().getOrThrow()?.id)
        every { auth.currentUserOrNull() } returns null
        assertEquals(null, repository.getCurrentUser().getOrThrow())
    }

    @Test
    fun backgroundStatisticsSyncWaitsForStoredAccountOnStartup() = runTest {
        val provider = spyk(MultiSupabaseClientProvider())
        every { provider.authClient } returns client
        var loaded = false
        coEvery { auth.awaitInitialization() } coAnswers {
            delay(100)
            loaded = true
        }
        every { auth.currentUserOrNull() } answers { if (loaded) account else null }

        assertEquals("reader", provider.getCurrentUserId())
    }

    @Test
    fun failedProfileReadDoesNotSelectAnonymousLibrary() = runTest {
        coEvery { auth.awaitInitialization() } returns Unit
        every { auth.currentUserOrNull() } returns account
        coEvery { backend.query("users", mapOf("id" to "reader")) } returns Result.failure(Exception("offline"))
        assertTrue(repository.getCurrentUser().isFailure)
    }
}
