package ireader.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.user.UserInfo
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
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
    fun `cold start waits for the stored account before choosing a sync destination`() = runTest {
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
    fun `a failed signed-in profile read must not select the anonymous library`() = runTest {
        coEvery { auth.awaitInitialization() } returns Unit
        every { auth.currentUserOrNull() } returns account
        coEvery { backend.query("users", mapOf("id" to "reader")) } returns Result.failure(Exception("offline"))
        assertTrue(repository.getCurrentUser().isFailure)
    }
}
