package ireader.data.translate

import io.mockk.mockk
import ireader.core.http.HttpClients
import ireader.core.prefs.Preference
import ireader.core.prefs.PreferenceStore
import ireader.domain.preferences.prefs.ReaderPreferences
import ireader.domain.usecases.translate.TranslationEnginesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.KSerializer
import kotlinx.serialization.modules.SerializersModule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

internal class InMemoryPreferenceStore : PreferenceStore {
    private val values = mutableMapOf<String, Any?>()

    override fun getString(key: String, defaultValue: String): Preference<String> = createPref(key, defaultValue)
    override fun getLong(key: String, defaultValue: Long): Preference<Long> = createPref(key, defaultValue)
    override fun getInt(key: String, defaultValue: Int): Preference<Int> = createPref(key, defaultValue)
    override fun getFloat(key: String, defaultValue: Float): Preference<Float> = createPref(key, defaultValue)
    override fun getBoolean(key: String, defaultValue: Boolean): Preference<Boolean> = createPref(key, defaultValue)

    @Suppress("UNCHECKED_CAST")
    private fun <T> createPref(key: String, defaultValue: T): Preference<T> {
        return object : Preference<T> {
            private val flow = MutableStateFlow(values[key] as? T ?: defaultValue)
            override fun key(): String = key
            override fun get(): T = (values[key] as? T) ?: defaultValue
            override fun set(value: T) {
                values[key] = value
                flow.value = value
            }
            override fun isSet(): Boolean = values.containsKey(key)
            override fun delete() {
                values.remove(key)
                flow.value = defaultValue
            }
            override fun defaultValue(): T = defaultValue
            override fun changes(): Flow<T> = flow
            override fun stateIn(scope: CoroutineScope): StateFlow<T> = flow
        }
    }

    override fun getStringSet(key: String, defaultValue: Set<String>): Preference<Set<String>> = throw UnsupportedOperationException()
    override fun <T> getObject(key: String, defaultValue: T, serializer: (T) -> String, deserializer: (String) -> T): Preference<T> = throw UnsupportedOperationException()
    override fun <T> getJsonObject(key: String, defaultValue: T, serializer: KSerializer<T>, serializersModule: SerializersModule): Preference<T> = throw UnsupportedOperationException()
}

class TranslationEnginesManagerTest {

    private fun createManager(store: PreferenceStore = InMemoryPreferenceStore()): Pair<ReaderPreferences, TranslationEnginesManager> {
        val readerPrefs = ReaderPreferences(store)
        val httpClients = mockk<HttpClients>(relaxed = true)
        val provider = DataTranslationEngineProvider(httpClients, readerPrefs)
        return readerPrefs to TranslationEnginesManager(readerPrefs, httpClients, engineProvider = provider)
    }

    @Test
    fun testAllBuiltInEnginesPresent() {
        val (_, manager) = createManager()
        val engineIds = manager.builtInEngines.map { it.id }

        assertTrue(engineIds.contains(0L), "Google ML Kit (0L) should be present")
        assertTrue(engineIds.contains(11L), "Google Translate Free (11L) should be present")
        assertTrue(engineIds.contains(12L), "Gemini Nano (12L) should be present")
        assertTrue(engineIds.contains(13L), "Claude AI (13L) should be present")
        assertTrue(engineIds.contains(8L), "Gemini AI (8L) should be present")
        assertTrue(engineIds.contains(2L), "OpenAI (2L) should be present")
        assertTrue(engineIds.contains(3L), "DeepSeek AI (3L) should be present")
        assertTrue(engineIds.contains(9L), "OpenRouter AI (9L) should be present")
        assertTrue(engineIds.contains(10L), "NVIDIA NIM (10L) should be present")
        assertTrue(engineIds.contains(5L), "Ollama (5L) should be present")
        assertTrue(engineIds.contains(4L), "LibreTranslate (4L) should be present")
        assertTrue(engineIds.contains(7L), "Free AI (7L) should be present")
    }

    @Test
    fun testEngineRetrievalAndSync() {
        val (readerPrefs, manager) = createManager()

        readerPrefs.translatorEngine().set(13L)
        assertEquals(13L, manager.get().id)
        assertEquals("Claude AI (Anthropic)", manager.get().engineName)

        readerPrefs.translatorEngine().set(3L)
        assertEquals(3L, manager.get().id)
        assertEquals("DeepSeek AI", manager.get().engineName)

        readerPrefs.translatorEngine().set(2L)
        assertEquals(2L, manager.get().id)
        assertEquals("OpenAI (GPT)", manager.get().engineName)
    }

    @Test
    fun testDefaultEngineIsGoogleTranslateFree() {
        val (readerPrefs, manager) = createManager()

        assertEquals(11L, readerPrefs.translatorEngine().get())
        assertEquals(11L, manager.getSelectedEngineId())
        assertEquals(11L, manager.get().id)
        assertEquals("Google Translate (Free)", manager.get().engineName)
    }

    @Test
    fun testApiKeyResolutionForAllAIEngines() {
        val (readerPrefs, manager) = createManager()

        readerPrefs.translatorEngine().set(13L)
        readerPrefs.claudeApiKey().set("sk-ant-claude-test-key")
        assertEquals("sk-ant-claude-test-key", manager.getApiKeyForCurrentEngine())

        readerPrefs.translatorEngine().set(3L)
        readerPrefs.deepSeekApiKey().set("sk-deepseek-test-key")
        assertEquals("sk-deepseek-test-key", manager.getApiKeyForCurrentEngine())

        readerPrefs.translatorEngine().set(2L)
        readerPrefs.openAIApiKey().set("sk-openai-test-key")
        assertEquals("sk-openai-test-key", manager.getApiKeyForCurrentEngine())

        readerPrefs.translatorEngine().set(8L)
        readerPrefs.geminiApiKey().set("gemini-test-key")
        assertEquals("gemini-test-key", manager.getApiKeyForCurrentEngine())

        readerPrefs.translatorEngine().set(9L)
        readerPrefs.openRouterApiKey().set("sk-or-test-key")
        assertEquals("sk-or-test-key", manager.getApiKeyForCurrentEngine())

        readerPrefs.translatorEngine().set(10L)
        readerPrefs.nvidiaApiKey().set("nvapi-test-key")
        assertEquals("nvapi-test-key", manager.getApiKeyForCurrentEngine())
    }

    @Test
    fun testAiModelsAliasAndGetAiModel() {
        val (_, manager) = createManager()

        assertEquals(manager.builtInEngines, manager.aiModels)
        assertEquals(manager.get(), manager.getAiModel())
    }

    @Test
    fun testOpenAICustomBaseUrlAndModel() {
        val (readerPrefs, manager) = createManager()
        val openAIEngine = manager.builtInEngines.first { it.id == 2L } as OpenAITranslateEngine

        assertEquals("https://api.openai.com/v1", openAIEngine.getBaseUrl())
        assertEquals("https://api.openai.com/v1/chat/completions", openAIEngine.getChatEndpoint())
        assertEquals("gpt-3.5-turbo", openAIEngine.getModel())

        readerPrefs.openAIBaseUrl().set("https://api.groq.com/openai/v1")
        readerPrefs.openAIModel().set("llama-3.1-70b-versatile")

        assertEquals("https://api.groq.com/openai/v1", openAIEngine.getBaseUrl())
        assertEquals("https://api.groq.com/openai/v1/chat/completions", openAIEngine.getChatEndpoint())
        assertEquals("llama-3.1-70b-versatile", openAIEngine.getModel())

        readerPrefs.openAIBaseUrl().set("http://localhost:11434/v1/chat/completions")
        assertEquals("http://localhost:11434/v1/chat/completions", openAIEngine.getChatEndpoint())
    }
}
