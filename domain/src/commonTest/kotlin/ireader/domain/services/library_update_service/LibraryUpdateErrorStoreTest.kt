@file:Suppress("PackageNaming")
package ireader.domain.services.library_update_service

import ireader.core.prefs.Preference
import ireader.core.prefs.PreferenceStore
import ireader.domain.models.updates.LibraryUpdateErrorRecord
import ireader.domain.preferences.prefs.LibraryPreferences
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.EmptySerializersModule
import kotlinx.serialization.modules.SerializersModule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LibraryUpdateErrorStoreTest {

    private class FakePreferenceStore : PreferenceStore {
        val data = mutableMapOf<String, Any?>()
        private val json = Json { ignoreUnknownKeys = true }
        override fun getString(key: String, defaultValue: String): Preference<String> = pref(key, defaultValue)
        override fun getLong(key: String, defaultValue: Long): Preference<Long> = pref(key, defaultValue)
        override fun getInt(key: String, defaultValue: Int): Preference<Int> = pref(key, defaultValue)
        override fun getFloat(key: String, defaultValue: Float): Preference<Float> = pref(key, defaultValue)
        override fun getBoolean(
            key: String,
            defaultValue: Boolean,
        ): Preference<Boolean> = pref(key, defaultValue)
        override fun getStringSet(
            key: String,
            defaultValue: Set<String>,
        ): Preference<Set<String>> = pref(key, defaultValue)
        override fun <T> getObject(
            key: String,
            defaultValue: T,
            serializer: (T) -> String,
            deserializer: (String) -> T,
        ): Preference<T> {
            if (!data.containsKey(key)) data[key] = serializer(defaultValue)
            return object : Preference<T> {
                override fun key(): String = key
                override fun get(): T = deserializer(data[key] as String)
                override fun set(value: T) { data[key] = serializer(value) }
                override fun isSet(): Boolean = data.containsKey(key)
                override fun delete() { data.remove(key) }
                override fun defaultValue(): T = defaultValue
                override fun changes() =
                    kotlinx.coroutines.flow.flowOf(get())
                override fun stateIn(
                    scope: kotlinx.coroutines.CoroutineScope,
                ) = kotlinx.coroutines.flow.MutableStateFlow(get())
            }
        }
        override fun <T> getJsonObject(
            key: String,
            defaultValue: T,
            serializer: KSerializer<T>,
            serializersModule: SerializersModule,
        ): Preference<T> {
            val ser = { v: T -> json.encodeToString(serializer, v) }
            val de = { s: String -> json.decodeFromString(serializer, s) }
            if (!data.containsKey(key)) data[key] = ser(defaultValue)
            return object : Preference<T> {
                override fun key(): String = key
                override fun get(): T = de(data[key] as String)
                override fun set(value: T) { data[key] = ser(value) }
                override fun isSet(): Boolean = data.containsKey(key)
                override fun delete() { data.remove(key) }
                override fun defaultValue(): T = defaultValue
                override fun changes() =
                    kotlinx.coroutines.flow.flowOf(get())
                override fun stateIn(
                    scope: kotlinx.coroutines.CoroutineScope,
                ) = kotlinx.coroutines.flow.MutableStateFlow(get())
            }
        }
        @Suppress("UNCHECKED_CAST")
        private fun <T> pref(key: String, defaultValue: T): Preference<T> {
            if (!data.containsKey(key)) data[key] = defaultValue
            return object : Preference<T> {
                override fun key(): String = key
                override fun get(): T = data[key] as T
                override fun set(value: T) { data[key] = value }
                override fun isSet(): Boolean = data.containsKey(key)
                override fun delete() { data.remove(key) }
                override fun defaultValue(): T = defaultValue
                override fun changes() =
                    kotlinx.coroutines.flow.flowOf(get())
                override fun stateIn(
                    scope: kotlinx.coroutines.CoroutineScope,
                ) = kotlinx.coroutines.flow.MutableStateFlow(get())
            }
        }
    }

    private fun store(): LibraryUpdateErrorStore {
        return LibraryUpdateErrorStore(LibraryPreferences(FakePreferenceStore()))
    }

    @Test
    fun recordError_replacesExistingForSameBook() {
        val s = store()
        s.recordError(LibraryUpdateErrorRecord(1, "A", "old", 1))
        s.recordError(LibraryUpdateErrorRecord(1, "A", "new", 2))
        val all = s.getAll()
        assertEquals(1, all.size)
        assertEquals("new", all.first().message)
    }

    @Test
    fun replaceAll_sortsByTimestampDesc() {
        val s = store()
        s.replaceAll(listOf(
            LibraryUpdateErrorRecord(1, "A", "e1", 10),
            LibraryUpdateErrorRecord(2, "B", "e2", 20),
        ))
        assertEquals(listOf(2L, 1L), s.getAll().map { it.bookId })
    }

    @Test
    fun remove_deletesOnlySelectedBooks() {
        val s = store()
        s.replaceAll(listOf(
            LibraryUpdateErrorRecord(1, "A", "e1", 10),
            LibraryUpdateErrorRecord(2, "B", "e2", 20),
        ))
        s.remove(listOf(1))
        assertEquals(listOf(2L), s.getAll().map { it.bookId })
    }

    @Test
    fun clearAll_emptiesStore() {
        val s = store()
        s.recordError(LibraryUpdateErrorRecord(1, "A", "e", 1))
        s.clearAll()
        assertTrue(s.getAll().isEmpty())
    }
}
