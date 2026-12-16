package ireader.data.translate

import ireader.core.http.HttpClients
import ireader.domain.data.engines.TranslateEngine
import ireader.domain.preferences.prefs.ReaderPreferences
import ireader.domain.usecases.translate.TranslationEngineProvider

/**
 * Supplies Ktor-backed remote translation engines from `:data` to `:domain`'s
 * [ireader.domain.usecases.translate.TranslationEnginesManager].
 */
class DataTranslationEngineProvider(
    private val httpClients: HttpClients,
    private val readerPreferences: ReaderPreferences,
) : TranslationEngineProvider {

    override fun createEngines(): List<TranslateEngine> = listOf(
        ClaudeTranslateEngine(httpClients, readerPreferences),     // id=13, Claude AI (Anthropic)
        OpenAITranslateEngine(httpClients, readerPreferences),     // id=2, OpenAI (ChatGPT)
        DeepSeekTranslateEngine(httpClients, readerPreferences),   // id=3, DeepSeek AI
        OpenRouterTranslateEngine(httpClients, readerPreferences), // id=9, OpenRouter AI
        NvidiaTranslateEngine(httpClients, readerPreferences),     // id=10, NVIDIA NIM
        OllamaTranslateEngine(httpClients, readerPreferences),     // id=5, Ollama Local LLM
        LibreTranslateEngine(httpClients),                         // id=4, LibreTranslate
        FreeAITranslateEngine(httpClients),                        // id=7, AI Webscraping / HF Inference
    )
}
