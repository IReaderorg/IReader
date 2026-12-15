package ireader.domain.preferences.prefs

import ireader.core.prefs.Preference
import ireader.core.prefs.PreferenceStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.KSerializer
import kotlinx.serialization.modules.SerializersModule
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Chapter list sort/filter/display settings must be scoped to a single book.
 * Reading a book with unusual chapter order should not reorder every other book.
 */
class ReaderPreferencesChapterSettingsTest {

    private class InMemoryPreferenceStore : PreferenceStore {
        val values = mutableMapOf<String, Any>()

        private class Pref<T>(
            private val key: String,
            private val defaultValue: T,
            private val read: () -> T?,
            private val write: (T) -> Unit,
            private val erase: () -> Unit,
        ) : Preference<T> {
            override fun key(): String = key
            override fun get(): T = read() ?: defaultValue
            override fun set(value: T) = write(value)
            override fun isSet(): Boolean = read() != null
            override fun delete() = erase()
            override fun defaultValue(): T = defaultValue
            override fun changes(): Flow<T> = MutableStateFlow(get())
            override fun stateIn(scope: CoroutineScope): StateFlow<T> = MutableStateFlow(get())
        }

        @Suppress("UNCHECKED_CAST")
        private fun <T> typed(key: String, defaultValue: T): Pref<T> = Pref(
            key = key,
            defaultValue = defaultValue,
            read = { values[key] as? T },
            write = { values[key] = it as Any },
            erase = { values.remove(key) },
        )

        override fun getString(key: String, defaultValue: String): Preference<String> =
            typed(key, defaultValue)

        override fun getLong(key: String, defaultValue: Long): Preference<Long> =
            typed(key, defaultValue)

        override fun getInt(key: String, defaultValue: Int): Preference<Int> =
            typed(key, defaultValue)

        override fun getFloat(key: String, defaultValue: Float): Preference<Float> =
            typed(key, defaultValue)

        override fun getBoolean(key: String, defaultValue: Boolean): Preference<Boolean> =
            typed(key, defaultValue)

        override fun getStringSet(key: String, defaultValue: Set<String>): Preference<Set<String>> =
            typed(key, defaultValue)

        override fun <T> getObject(
            key: String,
            defaultValue: T,
            serializer: (T) -> String,
            deserializer: (String) -> T,
        ): Preference<T> = object : Preference<T> {
            override fun key(): String = key
            override fun get(): T = (values[key] as? String)?.let(deserializer) ?: defaultValue
            override fun set(value: T) {
                values[key] = serializer(value)
            }
            override fun isSet(): Boolean = values.containsKey(key)
            override fun delete() {
                values.remove(key)
            }
            override fun defaultValue(): T = defaultValue
            override fun changes(): Flow<T> = MutableStateFlow(get())
            override fun stateIn(scope: CoroutineScope): StateFlow<T> = MutableStateFlow(get())
        }

        override fun <T> getJsonObject(
            key: String,
            defaultValue: T,
            serializer: KSerializer<T>,
            serializersModule: SerializersModule,
        ): Preference<T> = throw UnsupportedOperationException("Not needed for these tests")
    }

    private val store = InMemoryPreferenceStore()
    private val preferences = ReaderPreferences(store)

    @Test
    fun `chapter sort is stored per book`() {
        preferences.chapterSortType(1L).set("ByName")
        preferences.chapterSortAscending(1L).set(false)

        assertEquals("ByName", preferences.chapterSortType(1L).get())
        assertEquals(false, preferences.chapterSortAscending(1L).get())
        assertEquals("Default", preferences.chapterSortType(2L).get())
        assertEquals(true, preferences.chapterSortAscending(2L).get())
    }

    @Test
    fun `chapter filters are stored per book`() {
        preferences.chapterFilters(1L).set("Read,e")

        assertEquals("Read,e", preferences.chapterFilters(1L).get())
        assertEquals("", preferences.chapterFilters(2L).get())
    }

    @Test
    fun `unknown book ids share global filters and books can explicitly clear them`() {
        preferences.chapterFilters(0L).set("Read,e")
        assertEquals("Read,e", preferences.chapterFilters(-1L).get())
        assertEquals("Read,e", preferences.chapterFilters(7L).get())

        preferences.chapterFilters(7L).set("")
        preferences.chapterFilters(-1L).set("Downloaded,i")
        assertEquals("", preferences.chapterFilters(7L).get())
        assertEquals("Downloaded,i", preferences.chapterFilters(8L).get())
        assertEquals(setOf("chapter_filters", "chapter_filters_7"), store.values.keys)
    }

    @Test
    fun `chapter display mode is stored per book`() {
        preferences.showChapterNumberPreferences(1L).set(ChapterDisplayMode.ChapterNumber)

        assertEquals(
            ChapterDisplayMode.ChapterNumber,
            preferences.showChapterNumberPreferences(1L).get(),
        )
        assertEquals(
            ChapterDisplayMode.Default,
            preferences.showChapterNumberPreferences(2L).get(),
        )
    }

    @Test
    fun `per book settings fall back to global values until overridden`() {
        preferences.chapterSortType().set("ByChapterNumber")
        preferences.chapterSortAscending().set(false)
        preferences.showChapterNumberPreferences().set(ChapterDisplayMode.SourceTitle)

        assertEquals("ByChapterNumber", preferences.chapterSortType(7L).get())
        assertEquals(false, preferences.chapterSortAscending(7L).get())
        assertEquals(
            ChapterDisplayMode.SourceTitle,
            preferences.showChapterNumberPreferences(7L).get(),
        )
    }

    @Test
    fun `unknown book id uses global settings`() {
        preferences.chapterSortType().set("DateFetched")

        assertEquals("DateFetched", preferences.chapterSortType(0L).get())
        // No per-book entry should be created for the fallback.
        assertEquals(false, store.values.containsKey("chapter_sort_type_0"))
    }
}
