package ireader.presentation.ui.book.viewmodel

import ireader.core.prefs.Preference
import ireader.core.prefs.PreferenceStore
import ireader.domain.models.entities.Chapter
import ireader.domain.preferences.prefs.ReaderPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.KSerializer
import kotlinx.serialization.modules.SerializersModule
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class BookDetailChapterFilterDelegateTest {

    private class InMemoryStore : PreferenceStore {
        private val map = mutableMapOf<String, Any?>()
        override fun getString(key: String, defaultValue: String): Preference<String> = pref(key, defaultValue)
        override fun getLong(key: String, defaultValue: Long): Preference<Long> = pref(key, defaultValue)
        override fun getInt(key: String, defaultValue: Int): Preference<Int> = pref(key, defaultValue)
        override fun getFloat(key: String, defaultValue: Float): Preference<Float> = pref(key, defaultValue)
        override fun getBoolean(key: String, defaultValue: Boolean): Preference<Boolean> = pref(key, defaultValue)
        @Suppress("UNCHECKED_CAST")
        private fun <T> pref(key: String, defaultValue: T): Preference<T> = object : Preference<T> {
            private val flow = MutableStateFlow(map[key] as? T ?: defaultValue)
            override fun key() = key
            override fun get(): T = map[key] as? T ?: defaultValue
            override fun set(value: T) { map[key] = value; flow.value = value }
            override fun isSet() = map.containsKey(key)
            override fun delete() { map.remove(key); flow.value = defaultValue }
            override fun defaultValue() = defaultValue
            override fun changes(): Flow<T> = flow
            override fun stateIn(scope: CoroutineScope): StateFlow<T> = flow
        }
        override fun getStringSet(key: String, defaultValue: Set<String>): Preference<Set<String>> = error("unused")
        override fun <T> getObject(key: String, defaultValue: T, serializer: (T) -> String, deserializer: (String) -> T): Preference<T> = error("unused")
        override fun <T> getJsonObject(key: String, defaultValue: T, serializer: KSerializer<T>, serializersModule: SerializersModule): Preference<T> = error("unused")
    }

    @Test
    fun removingAnActiveFilterDoesNotReverseItOrChangeOtherFilters() = runTest {
        val preferences = ReaderPreferences(InMemoryStore())
        val delegate = BookDetailChapterFilterDelegate(
            scope = this,
            bookIdProvider = { 55L },
            readerPreferences = preferences,
            getTranslationsMapAction = { emptyMap() }
        )
        val include = ChaptersFilters(ChaptersFilters.Type.Downloaded, ChaptersFilters.Value.Included)
        val exclude = ChaptersFilters(ChaptersFilters.Type.Locked, ChaptersFilters.Value.Excluded)
        delegate.filters.value = listOf(include, exclude)
        delegate.removeFilter(include.type)
        assertEquals(listOf(include.copy(value = ChaptersFilters.Value.Missing), exclude), delegate.filters.value)
        assertEquals(listOf(exclude).serialize(), preferences.chapterFilters(55L).get())
        delegate.removeFilter(exclude.type)
        assertEquals("", preferences.chapterFilters(55L).get())
    }

    @Test
    fun `toggleFilter cycles states and toggleSort flips ascending`() = runTest {
        val prefs = ReaderPreferences(InMemoryStore())
        val delegate = BookDetailChapterFilterDelegate(
            scope = this,
            bookIdProvider = { 99L },
            readerPreferences = prefs,
            getTranslationsMapAction = { emptyMap() },
        )

        val initialSort = delegate.sorting.value
        delegate.toggleSort(initialSort.type)
        assertEquals(!initialSort.isAscending, delegate.sorting.value.isAscending)

        val type = ChaptersFilters.Type.Unread
        val before = delegate.filters.value.first { it.type == type }.value
        delegate.toggleFilter(type)
        val after = delegate.filters.value.first { it.type == type }.value
        assertEquals(
            when (before) {
                ChaptersFilters.Value.Included -> ChaptersFilters.Value.Excluded
                ChaptersFilters.Value.Excluded -> ChaptersFilters.Value.Missing
                ChaptersFilters.Value.Missing -> ChaptersFilters.Value.Included
            },
            after,
        )

        delegate.saveScrollPosition(12, 40)
        assertEquals(12, delegate.savedScrollIndex)
        assertEquals(40, delegate.savedScrollOffset)
        delegate.resetScrollPosition()
        assertEquals(0, delegate.savedScrollIndex)

        val chapters = listOf(
            Chapter(id = 1L, bookId = 99L, key = "1", name = "1"),
            Chapter(id = 2L, bookId = 99L, key = "2", name = "2"),
        )
        assertEquals(1, delegate.getLastChapterIndex(chapters.asReversed(), 1L, 2))
        assertEquals(0, delegate.getLastChapterIndex(chapters, 1L, 2))
        assertEquals(7, delegate.getLastChapterIndex(chapters, 1L, 9))
        assertEquals(8, delegate.getLastChapterIndex(chapters.asReversed(), 1L, 9))
        assertEquals(-1, delegate.getLastChapterIndex(chapters.drop(1), 1L, 8))
        assertEquals(-1, delegate.getLastChapterIndex(chapters, null, 9))
        assertEquals(-1, delegate.getLastChapterIndex(chapters, 1L, 0))
    }
}
