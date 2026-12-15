package ireader.domain.usecases.reader

import ireader.core.prefs.Preference
import ireader.core.prefs.PreferenceStore
import ireader.core.source.model.Text
import ireader.domain.data.repository.ContentFilterRepository
import ireader.domain.models.entities.ContentFilter
import ireader.domain.preferences.prefs.ReaderPreferences
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.KSerializer
import kotlinx.serialization.modules.SerializersModule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ContentFilterUseCaseTest {

    private class InMemoryPreferenceStore : PreferenceStore {
        private val values = mutableMapOf<String, Any>()

        override fun getString(key: String, defaultValue: String): Preference<String> =
            SimplePref(key, defaultValue, values)
        override fun getLong(key: String, defaultValue: Long): Preference<Long> =
            SimplePref(key, defaultValue, values)
        override fun getInt(key: String, defaultValue: Int): Preference<Int> =
            SimplePref(key, defaultValue, values)
        override fun getFloat(key: String, defaultValue: Float): Preference<Float> =
            SimplePref(key, defaultValue, values)
        override fun getBoolean(key: String, defaultValue: Boolean): Preference<Boolean> =
            SimplePref(key, defaultValue, values)
        override fun getStringSet(key: String, defaultValue: Set<String>): Preference<Set<String>> =
            SimplePref(key, defaultValue, values)
        override fun <T> getObject(
            key: String,
            defaultValue: T,
            serializer: (T) -> String,
            deserializer: (String) -> T
        ): Preference<T> = SimplePref(key, defaultValue, values)
        override fun <T> getJsonObject(
            key: String,
            defaultValue: T,
            serializer: KSerializer<T>,
            serializersModule: SerializersModule
        ): Preference<T> = SimplePref(key, defaultValue, values)
    }

    private class SimplePref<T>(
        private val key: String,
        private val defaultValue: T,
        private val values: MutableMap<String, Any>,
    ) : Preference<T> {
        @Suppress("UNCHECKED_CAST")
        override fun get(): T = values[key] as? T ?: defaultValue
        override fun set(value: T) { values[key] = value as Any }
        override fun isSet(): Boolean = values.containsKey(key)
        override fun delete() { values.remove(key) }
        override fun defaultValue(): T = defaultValue
        override fun key(): String = key
        override fun changes(): Flow<T> = MutableStateFlow(get())
        override fun stateIn(scope: CoroutineScope): StateFlow<T> = MutableStateFlow(get())
    }

    private class FakeContentFilterRepository(
        var globalPatterns: List<ContentFilter> = emptyList(),
        var bookPatterns: Map<Long, List<ContentFilter>> = emptyMap(),
        var throwOnQuery: Throwable? = null,
    ) : ContentFilterRepository {
        override fun getGlobalPatterns(): Flow<List<ContentFilter>> = flowOf(globalPatterns)
        override suspend fun getEnabledGlobalPatterns(): List<ContentFilter> {
            throwOnQuery?.let { throw it }
            return globalPatterns.filter { it.enabled }
        }
        override fun getPatternsForBook(bookId: Long): Flow<List<ContentFilter>> =
            flowOf(bookPatterns[bookId].orEmpty() + globalPatterns)
        override suspend fun getEnabledPatternsForBook(bookId: Long): List<ContentFilter> {
            throwOnQuery?.let { throw it }
            return (bookPatterns[bookId].orEmpty() + globalPatterns).filter { it.enabled }
        }
        override fun getBookSpecificPatterns(bookId: Long): Flow<List<ContentFilter>> =
            flowOf(bookPatterns[bookId].orEmpty())
        override suspend fun getPatternById(id: Long): ContentFilter? = null
        override suspend fun getPresetPatterns(): List<ContentFilter> = ContentFilter.PRESETS
        override suspend fun insert(filter: ContentFilter): Long = 1L
        override suspend fun update(filter: ContentFilter) {}
        override suspend fun toggleEnabled(id: Long) {}
        override suspend fun delete(id: Long) {}
        override suspend fun deleteBookPatterns(bookId: Long) {}
        override suspend fun initializePresets() {}
        override suspend fun countPatterns(): Long = globalPatterns.size.toLong()
        override suspend fun countEnabledPatterns(): Long = globalPatterns.count { it.enabled }.toLong()
    }

    @Test
    fun `filterPages removes regex matches without runBlocking`() = runTest {
        val prefs = ReaderPreferences(InMemoryPreferenceStore())
        prefs.contentFilterEnabled().set(true)
        val repo = FakeContentFilterRepository(
            globalPatterns = listOf(
                ContentFilter(
                    id = 1,
                    name = "Promo",
                    pattern = "Read more at example\\.com",
                    enabled = true,
                    createdAt = 0,
                    updatedAt = 0,
                )
            )
        )
        val useCase = ContentFilterUseCase(prefs, repo)

        val result = useCase.filterPages(
            listOf(
                Text("Chapter 1 begins."),
                Text("Read more at example.com"),
                Text("Next Chapter →"),
            )
        )

        assertEquals(listOf(Text("Chapter 1 begins.")), result)
    }

    @Test
    fun `filterText rethrows CancellationException instead of swallowing it`() = runTest {
        val prefs = ReaderPreferences(InMemoryPreferenceStore())
        prefs.contentFilterEnabled().set(true)
        val repo = FakeContentFilterRepository(throwOnQuery = CancellationException("cancelled"))
        val useCase = ContentFilterUseCase(prefs, repo)

        assertFailsWith<CancellationException> {
            useCase.filterText("Some paragraph")
        }
    }
}
