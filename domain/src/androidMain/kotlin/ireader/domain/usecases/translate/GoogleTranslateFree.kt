package ireader.domain.usecases.translate

import ireader.core.http.HttpClients
import ireader.domain.data.engines.TranslateEngine
import ireader.i18n.UiText
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.concurrent.atomic.AtomicInteger

/**
 * Free Google Translate Web API Engine (Android implementation)
 *
 * Highly optimized with parallel requests, automated retries, and zero text drops.
 */
actual class GoogleTranslateFree actual constructor() : TranslateEngine(), KoinComponent {

    private val httpClients: HttpClients by inject()

    override val id: Long = 11L
    override val engineName: String = "Google Translate (Free)"
    override val requiresInitialization: Boolean = false
    override val requiresApiKey: Boolean = false
    
    companion object {
        private const val MAX_CONCURRENT_HTTP = 4
    }
    
    override val supportedLanguages: List<Pair<String, String>> = listOf(
        "auto" to "Auto-detect",
        "af" to "Afrikaans",
        "sq" to "Albanian",
        "ar" to "Arabic",
        "be" to "Belarusian",
        "bn" to "Bengali",
        "bg" to "Bulgarian",
        "ca" to "Catalan",
        "zh" to "Chinese",
        "zh-CN" to "Chinese (Simplified)",
        "zh-TW" to "Chinese (Traditional)",
        "hr" to "Croatian",
        "cs" to "Czech",
        "da" to "Danish",
        "nl" to "Dutch",
        "en" to "English",
        "eo" to "Esperanto",
        "et" to "Estonian",
        "fi" to "Finnish",
        "fr" to "French",
        "gl" to "Galician",
        "ka" to "Georgian",
        "de" to "German",
        "el" to "Greek",
        "gu" to "Gujarati",
        "ht" to "Haitian Creole",
        "he" to "Hebrew",
        "hi" to "Hindi",
        "hu" to "Hungarian",
        "is" to "Icelandic",
        "id" to "Indonesian",
        "ga" to "Irish",
        "it" to "Italian",
        "ja" to "Japanese",
        "kn" to "Kannada",
        "ko" to "Korean",
        "lv" to "Latvian",
        "lt" to "Lithuanian",
        "mk" to "Macedonian",
        "mr" to "Marathi",
        "ms" to "Malay",
        "mt" to "Maltese",
        "no" to "Norwegian",
        "fa" to "Persian",
        "pl" to "Polish",
        "pt" to "Portuguese",
        "ro" to "Romanian",
        "ru" to "Russian",
        "sr" to "Serbian",
        "sk" to "Slovak",
        "sl" to "Slovenian",
        "es" to "Spanish",
        "sw" to "Swahili",
        "sv" to "Swedish",
        "tl" to "Tagalog",
        "ta" to "Tamil",
        "te" to "Telugu",
        "th" to "Thai",
        "tr" to "Turkish",
        "uk" to "Ukrainian",
        "ur" to "Urdu",
        "vi" to "Vietnamese",
        "cy" to "Welsh"
    )
    
    actual override suspend fun translate(
        texts: List<String>,
        source: String,
        target: String,
        onProgress: (Int) -> Unit,
        onSuccess: (List<String>) -> Unit,
        onError: (UiText) -> Unit
    ) {
        if (texts.isEmpty()) {
            onError(UiText.DynamicString("No text to translate"))
            return
        }
        
        try {
            onProgress(0)
            val total = texts.size
            val results = Array(total) { "" }
            val completedCount = AtomicInteger(0)
            val semaphore = Semaphore(MAX_CONCURRENT_HTTP)
            
            coroutineScope {
                val deferreds = texts.mapIndexed { index, text ->
                    async(Dispatchers.Default) {
                        if (text.isBlank()) {
                            results[index] = text
                            val done = completedCount.incrementAndGet()
                            onProgress((done * 100) / total)
                        } else {
                            results[index] = semaphore.withPermit {
                                translateSingleWithRetry(text, source, target)
                            }
                            val done = completedCount.incrementAndGet()
                            onProgress((done * 100) / total)
                        }
                    }
                }
                deferreds.awaitAll()
            }
            
            onProgress(100)
            onSuccess(results.toList())
            
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            println("[GoogleTranslateFree] Translation error: ${e.message}")
            e.printStackTrace()
            
            val errorMessage = when {
                e.message?.contains("429") == true -> 
                    "Rate limit exceeded. Please wait a moment and try again."
                e.message?.contains("network") == true || e.message?.contains("connection") == true ->
                    "Network error. Please check your internet connection."
                else -> 
                    "Translation failed: ${e.message ?: "Unknown error"}"
            }
            
            onError(UiText.DynamicString(errorMessage))
        }
    }

    internal suspend fun translateSingleWithRetry(text: String, source: String, target: String): String =
        translateGoogleParagraph(httpClients.default, text, source, target)
}
