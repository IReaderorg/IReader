package ireader.presentation.ui.sync

import ireader.domain.models.sync.SyncError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SyncErrorMapperTest {

    @Test
    fun `maps network and connection errors with actionable suggestions`() {
        val net = SyncErrorMapper.mapError(SyncError.NetworkUnavailable)
        assertEquals("WiFi connection lost", net.message)
        assertNotNull(net.suggestion)

        val conn = SyncErrorMapper.mapError(SyncError.ConnectionFailed("timeout"))
        assertEquals("Failed to connect to device", conn.message)
        assertTrue(conn.suggestion!!.startsWith("Ensure"))
    }

    @Test
    fun `formats storage sizes in megabytes for InsufficientStorage`() {
        val requiredBytes = 150L * 1024 * 1024
        val availableBytes = 40L * 1024 * 1024
        val mapped = SyncErrorMapper.mapError(SyncError.InsufficientStorage(requiredBytes, availableBytes))

        assertTrue(mapped.message.contains("150MB"))
        assertTrue(mapped.message.contains("40MB"))
        assertNotNull(mapped.suggestion)
    }

    @Test
    fun `includes local and remote versions for IncompatibleVersion`() {
        val mapped = SyncErrorMapper.mapError(SyncError.IncompatibleVersion(1, 2))
        assertTrue(mapped.message.contains("local: 1"))
        assertTrue(mapped.message.contains("remote: 2"))
    }

    @Test
    fun `returns null suggestion for Cancelled error`() {
        val mapped = SyncErrorMapper.mapError(SyncError.Cancelled)
        assertEquals("Sync operation was cancelled", mapped.message)
        assertNull(mapped.suggestion)
    }
}
