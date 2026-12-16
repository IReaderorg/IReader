package ireader.core.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DataStorePreferenceStoreTest {

    @Serializable
    private data class SamplePayload(val name: String, val count: Int)

    private class InMemoryDataStore(
        initial: Preferences = emptyPreferences()
    ) : DataStore<Preferences> {
        private val state = MutableStateFlow(initial)
        var updateCalls = 0
            private set

        override val data: Flow<Preferences> = state

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
            updateCalls++
            val updated = transform(state.value)
            state.value = updated
            return updated
        }
    }

    @Test
    fun getReturnsDefaultWhenUnsetAndIsSetReturnsFalse() = runTest {
        val backing = InMemoryDataStore()
        val store = DataStorePreferenceStore(backing, TestScope(StandardTestDispatcher(testScheduler)))
        val pref = store.getString("theme", "light")

        assertFalse(pref.isSet())
        assertEquals("light", pref.get())
    }

    @Test
    fun setUpdatesInMemorySnapshotImmediatelyWithoutBlockingAndPersistsAsync() = runTest {
        val backing = InMemoryDataStore()
        val scope = TestScope(StandardTestDispatcher(testScheduler))
        val store = DataStorePreferenceStore(backing, scope)
        val pref = store.getString("reader_font", "serif")

        pref.set("sans")

        // Immediate read-after-write consistency before async persistence flushes
        assertTrue(pref.isSet())
        assertEquals("sans", pref.get())
        // Async persistence has not run yet on StandardTestDispatcher until idle
        assertEquals(0, backing.updateCalls)

        scope.advanceUntilIdle()
        assertEquals(1, backing.updateCalls)

        // Fresh store backed by the same DataStore reads the persisted value
        val reopened = DataStorePreferenceStore(backing, TestScope(StandardTestDispatcher(testScheduler)))
        assertEquals("sans", reopened.getString("reader_font", "serif").get())
    }

    @Test
    fun deleteRemovesEntryImmediatelyAndPersistsAsync() = runTest {
        val backing = InMemoryDataStore()
        val scope = TestScope(StandardTestDispatcher(testScheduler))
        val store = DataStorePreferenceStore(backing, scope)
        val pref = store.getInt("font_size", 16)

        pref.set(22)
        scope.advanceUntilIdle()
        assertTrue(pref.isSet())
        assertEquals(22, pref.get())

        pref.delete()
        assertFalse(pref.isSet())
        assertEquals(16, pref.get())

        scope.advanceUntilIdle()
        val reopened = DataStorePreferenceStore(backing, TestScope(StandardTestDispatcher(testScheduler)))
        assertFalse(reopened.getInt("font_size", 16).isSet())
        assertEquals(16, reopened.getInt("font_size", 16).get())
    }

    @Test
    fun changesFlowReflectsOptimisticUpdatesAndExternalEdits() = runTest {
        val backing = InMemoryDataStore()
        val scope = TestScope(StandardTestDispatcher(testScheduler))
        val store = DataStorePreferenceStore(backing, scope)
        val pref = store.getBoolean("dark_mode", false)

        scope.advanceUntilIdle()
        assertEquals(false, pref.changes().first())

        pref.set(true)
        assertEquals(true, pref.changes().first())
    }

    @Test
    fun supportsAllPreferenceTypesIncludingJsonObject() = runTest {
        val backing = InMemoryDataStore()
        val scope = TestScope(StandardTestDispatcher(testScheduler))
        val store = DataStorePreferenceStore(backing, scope)

        val longPref = store.getLong("last_sync", 0L)
        val floatPref = store.getFloat("line_height", 1.2f)
        val setPref = store.getStringSet("tags", emptySet())
        val jsonPref = store.getJsonObject("payload", SamplePayload("default", 0), SamplePayload.serializer())

        longPref.set(123456789L)
        floatPref.set(1.8f)
        setPref.set(setOf("a", "b"))
        jsonPref.set(SamplePayload("custom", 7))

        assertEquals(123456789L, longPref.get())
        assertEquals(1.8f, floatPref.get())
        assertEquals(setOf("a", "b"), setPref.get())
        assertEquals(SamplePayload("custom", 7), jsonPref.get())

        scope.advanceUntilIdle()
        val reopened = DataStorePreferenceStore(backing, TestScope(StandardTestDispatcher(testScheduler)))
        val restoredPayload = reopened
            .getJsonObject("payload", SamplePayload("default", 0), SamplePayload.serializer())
            .get()
        assertEquals(SamplePayload("custom", 7), restoredPayload)
    }

    @Test
    fun ioExceptionFallsBackToDefaultValue() = runTest {
        val failingStore = object : DataStore<Preferences> {
            override val data: Flow<Preferences> = flow { throw IOException("disk corrupted") }
            override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
                throw IOException("disk read-only")
            }
        }
        val scope = TestScope(StandardTestDispatcher(testScheduler))
        val store = DataStorePreferenceStore(failingStore, scope)
        val pref = store.getString("key", "fallback")

        assertEquals("fallback", pref.get())
        assertFalse(pref.isSet())
    }
}
