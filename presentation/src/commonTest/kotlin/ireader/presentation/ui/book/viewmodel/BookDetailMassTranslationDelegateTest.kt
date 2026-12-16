package ireader.presentation.ui.book.viewmodel

import androidx.compose.runtime.mutableStateListOf
import ireader.core.prefs.Preference
import ireader.core.prefs.PreferenceStore
import ireader.domain.models.entities.Book
import ireader.domain.preferences.prefs.ReaderPreferences
import ireader.domain.services.common.ServiceResult
import ireader.domain.services.common.ServiceState
import ireader.domain.services.common.TranslationProgress
import ireader.domain.services.common.TranslationQueueResult
import ireader.domain.services.common.TranslationService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.KSerializer
import kotlinx.serialization.modules.SerializersModule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class BookDetailMassTranslationDelegateTest {

    private class FakePrefStore : PreferenceStore {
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

    private class FakeTranslationService(
        var nextResult: ServiceResult<TranslationQueueResult> = ServiceResult.Success(TranslationQueueResult.Success(2))
    ) : TranslationService {
        override val state: StateFlow<ServiceState> = MutableStateFlow(ServiceState.IDLE)
        override val translationProgress: StateFlow<Map<Long, TranslationProgress>> = MutableStateFlow(emptyMap())
        override val currentBookId: StateFlow<Long?> = MutableStateFlow(null)
        var cancelled = false
        override suspend fun initialize() {}
        override suspend fun start() {}
        override suspend fun stop() {}
        override fun isRunning(): Boolean = false
        override suspend fun cleanup() {}
        override suspend fun queueChapters(
            bookId: Long,
            chapterIds: List<Long>,
            sourceLanguage: String,
            targetLanguage: String,
            engineId: Long,
            bypassWarning: Boolean,
            priority: Boolean,
        ): ServiceResult<TranslationQueueResult> = nextResult
        override suspend fun pause() {}
        override suspend fun resume() {}
        override suspend fun cancelTranslation(chapterId: Long): ServiceResult<Unit> = ServiceResult.Success(Unit)
        override suspend fun cancelAll(): ServiceResult<Unit> {
            cancelled = true
            return ServiceResult.Success(Unit)
        }
        override suspend fun retryTranslation(chapterId: Long): ServiceResult<Unit> = ServiceResult.Success(Unit)
        override fun getTranslationStatus(chapterId: Long) = null
        override fun requiresRateLimiting(engineId: Long): Boolean = false
        override fun isOfflineEngine(engineId: Long): Boolean = false
    }

    @Test
    fun `startMassTranslation handles rate limit warning then confirmation`() = runTest {
        val selection = mutableStateListOf(1L, 2L)
        val prefs = ReaderPreferences(FakePrefStore())
        val service = FakeTranslationService(
            ServiceResult.Success(TranslationQueueResult.RateLimitWarning(chapterCount = 25, estimatedTime = 180_000L, message = "Rate limited"))
        )
        val messages = mutableListOf<String>()
        val delegate = BookDetailMassTranslationDelegate(
            scope = this,
            selection = selection,
            bookProvider = { Book(id = 10L, sourceId = 1L, title = "Book", key = "k") },
            readerPreferences = prefs,
            translationService = service,
            onMessage = { messages += it },
        )

        delegate.startMassTranslation(engineId = 2L, sourceLang = "zh", targetLang = "en")
        advanceUntilIdle()

        assertTrue(delegate.showTranslationWarningDialog)
        assertEquals(25, delegate.translationWarningChapterCount)
        assertEquals(3L, delegate.translationWarningEstimatedTime)

        service.nextResult = ServiceResult.Success(TranslationQueueResult.Success(2))
        delegate.confirmMassTranslation()
        advanceUntilIdle()

        assertFalse(delegate.showTranslationWarningDialog)
        assertTrue(delegate.showTranslationProgressDialog)
        assertTrue(selection.isEmpty())
        assertTrue(messages.any { it.contains("2 chapters queued") })

        delegate.cancelTranslation()
        advanceUntilIdle()
        assertFalse(delegate.showTranslationProgressDialog)
        assertTrue(service.cancelled)
    }
}
