package ireader.data.translate

import io.ktor.client.call.body
import io.ktor.client.plugins.timeout
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import ireader.core.http.HttpClients
import ireader.core.log.Log
import ireader.domain.data.engines.ContentType as TranslationContentType
import ireader.domain.data.engines.ToneType
import ireader.domain.data.engines.TranslateEngine
import ireader.domain.data.engines.TranslationContext
import ireader.domain.preferences.prefs.ReaderPreferences
import ireader.i18n.UiText
import ireader.i18n.resources.Res
import ireader.i18n.resources.*
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

class OpenAITranslateEngine(
    private val client: HttpClients,
    private val readerPreferences: ReaderPreferences,
) : TranslateEngine() {

    override val id: Long = 2
    override val engineName: String = "OpenAI (GPT)"
    override val supportsAI: Boolean = true
    override val supportsContextAwareTranslation: Boolean = true
    override val supportsStylePreservation: Boolean = true
    override val requiresApiKey: Boolean = true
    
    // ~4 chars per token, 3500 chars is safe for OpenAI-compatible and free models
    override val defaultMaxCharsPerRequest: Int = 3500
    override val maxCharsPerRequest: Int
        get() = readerPreferences.getEffectiveContextSize(id, defaultMaxCharsPerRequest)
    override val maxParagraphsPerRequest: Int = 12
    
    // OpenAI rate limits vary by tier, 3 seconds is safe for most
    override val rateLimitDelayMs: Long = 3000L
    
    override val isOffline: Boolean = false

    fun getBaseUrl(): String {
        val url = readerPreferences.openAIBaseUrl().get().trim()
        return if (url.isBlank()) "https://api.openai.com/v1" else url.trimEnd('/')
    }

    fun getChatEndpoint(): String {
        val base = getBaseUrl()
        return if (base.endsWith("/chat/completions")) base else "$base/chat/completions"
    }

    fun getModel(): String {
        val model = readerPreferences.openAIModel().get().trim()
        return if (model.isBlank()) "gpt-3.5-turbo" else model
    }
    
    /**
     * Generate content using OpenAI API or compatible endpoint
     */
    override suspend fun generateContent(
        systemPrompt: String,
        userPrompt: String,
        temperature: Float,
        maxTokens: Int
    ): Result<String> {
        val baseUrl = getBaseUrl()
        val isOfficial = baseUrl.contains("api.openai.com", ignoreCase = true)
        val apiKey = readerPreferences.openAIApiKey().get().trim().ifEmpty {
            if (!isOfficial) "dummy-key" else ""
        }
        if (apiKey.isBlank() && isOfficial) {
            return Result.failure(Exception("OpenAI API key not configured"))
        }
        
        return try {
            val response = client.default.post(getChatEndpoint()) {
                headers {
                    append(HttpHeaders.Authorization, "Bearer $apiKey")
                }
                contentType(ContentType.Application.Json)
                timeout {
                    requestTimeoutMillis = 60000
                    connectTimeoutMillis = 15000
                    socketTimeoutMillis = 60000
                }
                setBody(OpenAIRequest(
                    model = getModel(),
                    messages = listOf(
                        Message(role = "system", content = systemPrompt),
                        Message(role = "user", content = userPrompt)
                    ),
                    temperature = temperature.toDouble(),
                    max_tokens = maxTokens
                ))
            }
            
            if (response.status.value !in 200..299) {
                return Result.failure(Exception("OpenAI API error: HTTP ${response.status.value}"))
            }
            
            val result = response.body<OpenAIResponse>()
            val generatedText = result.choices?.firstOrNull()?.message?.content
            
            if (generatedText.isNullOrBlank()) {
                Result.failure(Exception("Empty response from OpenAI API"))
            } else {
                Result.success(generatedText.trim())
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("OpenAI API error: ${e.message}"))
        }
    }
    
    override val supportedLanguages: List<Pair<String, String>> = listOf(
        "auto" to "Auto-detect",
        "af" to "Afrikaans",
        "sq" to "Albanian",
        "am" to "Amharic",
        "ar" to "Arabic",
        "hy" to "Armenian",
        "az" to "Azerbaijani",
        "eu" to "Basque",
        "be" to "Belarusian",
        "bn" to "Bengali",
        "bs" to "Bosnian",
        "bg" to "Bulgarian",
        "my" to "Burmese",
        "ca" to "Catalan",
        "ny" to "Chichewa",
        "zh" to "Chinese",
        "co" to "Corsican",
        "hr" to "Croatian",
        "cs" to "Czech",
        "da" to "Danish",
        "nl" to "Dutch",
        "en" to "English",
        "eo" to "Esperanto",
        "et" to "Estonian",
        "tl" to "Filipino",
        "fi" to "Finnish",
        "fr" to "French",
        "gl" to "Galician",
        "ka" to "Georgian",
        "de" to "German",
        "el" to "Greek",
        "gu" to "Gujarati",
        "ht" to "Haitian Creole",
        "ha" to "Hausa",
        "he" to "Hebrew",
        "hi" to "Hindi",
        "hu" to "Hungarian",
        "is" to "Icelandic",
        "id" to "Indonesian",
        "ga" to "Irish",
        "it" to "Italian",
        "ja" to "Japanese",
        "jv" to "Javanese",
        "kn" to "Kannada",
        "kk" to "Kazakh",
        "km" to "Khmer",
        "rw" to "Kinyarwanda",
        "ko" to "Korean",
        "ku" to "Kurdish",
        "ky" to "Kyrgyz",
        "lo" to "Lao",
        "la" to "Latin",
        "lv" to "Latvian",
        "lt" to "Lithuanian",
        "lb" to "Luxembourgish",
        "mk" to "Macedonian",
        "mg" to "Malagasy",
        "ms" to "Malay",
        "ml" to "Malayalam",
        "mt" to "Maltese",
        "mi" to "Māori",
        "mr" to "Marathi",
        "mn" to "Mongolian",
        "ne" to "Nepali",
        "no" to "Norwegian",
        "or" to "Oriya",
        "ps" to "Pashto",
        "fa" to "Persian",
        "pl" to "Polish",
        "pt" to "Portuguese",
        "pa" to "Punjabi",
        "ro" to "Romanian",
        "ru" to "Russian",
        "sm" to "Samoan",
        "sr" to "Serbian",
        "st" to "Sesotho",
        "sn" to "Shona",
        "sd" to "Sindhi",
        "si" to "Sinhala",
        "sk" to "Slovak",
        "sl" to "Slovene",
        "so" to "Somali",
        "es" to "Spanish",
        "su" to "Sundanese",
        "sw" to "Swahili",
        "sv" to "Swedish",
        "tg" to "Tajik",
        "ta" to "Tamil",
        "tt" to "Tatar",
        "te" to "Telugu",
        "th" to "Thai",
        "tr" to "Turkish",
        "tk" to "Turkmen",
        "uk" to "Ukrainian",
        "ur" to "Urdu",
        "ug" to "Uyghur",
        "uz" to "Uzbek",
        "vi" to "Vietnamese",
        "cy" to "Welsh",
        "fy" to "Western Frisian",
        "xh" to "Xhosa",
        "yi" to "Yiddish",
        "yo" to "Yoruba",
        "zu" to "Zulu",
    ).sortedBy { it.second }

    override suspend fun translate(
        texts: List<String>,
        source: String,
        target: String,
        onProgress: (Int) -> Unit,
        onSuccess: (List<String>) -> Unit,
        onError: (UiText) -> Unit
    ) {
        translateWithContext(
            texts, 
            source, 
            target, 
            TranslationContext(), 
            onProgress,
            onSuccess, 
            onError
        )
    }

    override suspend fun translateWithContext(
        texts: List<String>,
        source: String,
        target: String,
        context: TranslationContext,
        onProgress: (Int) -> Unit,
        onSuccess: (List<String>) -> Unit,
        onError: (UiText) -> Unit
    ) {
        // Validate inputs and handle empty or null lists
        if (texts.isNullOrEmpty()) {
            onError(UiText.MStringResource(Res.string.no_text_to_translate))
            return
        }
        
        val baseUrl = getBaseUrl()
        val isOfficial = baseUrl.contains("api.openai.com", ignoreCase = true)
        val apiKey = readerPreferences.openAIApiKey().get().trim().ifEmpty {
            if (!isOfficial) "dummy-key" else ""
        }
        
        if (apiKey.isBlank() && isOfficial) {
            onError(UiText.MStringResource(Res.string.openai_api_key_not_set))
            return
        }
        
        try {
            onProgress(0)
            val sourceLanguage = if (source == "auto") "the source language" else getLanguageName(source)
            val targetLanguage = getLanguageName(target)
            val maxOutputTokens = maxOf(2048, (maxCharsPerRequest * 0.75).toInt().coerceAtMost(4096))
            
            val chunks = chunkTexts(texts, maxCharsPerRequest, maxParagraphsPerRequest)
            val allResults = mutableListOf<String>()
            val totalChunks = chunks.size
            
            try {
                for ((chunkIndex, chunk) in chunks.withIndex()) {
                    val startProgress = (chunkIndex * 100) / totalChunks
                    onProgress(startProgress + 20 / totalChunks)
                    
                    val combinedText = chunk.joinToString("\n---PARAGRAPH_BREAK---\n")
                    val prompt = buildPrompt(combinedText, sourceLanguage, targetLanguage, context)
                    
                    onProgress(startProgress + 40 / totalChunks)
                    val response = client.default.post(getChatEndpoint()) {
                        headers {
                            append(HttpHeaders.Authorization, "Bearer $apiKey")
                        }
                        contentType(ContentType.Application.Json)
                        timeout {
                            requestTimeoutMillis = 90000
                            connectTimeoutMillis = 15000
                            socketTimeoutMillis = 90000
                        }
                        setBody(OpenAIRequest(
                            model = getModel(),
                            messages = listOf(
                                Message(role = "system", content = "You are a professional translator with expertise in multiple languages."),
                                Message(role = "user", content = prompt)
                            ),
                            temperature = 0.3, // Lower for more predictable translations
                            max_tokens = maxOutputTokens
                        ))
                    }
                    
                    // Check the response status code
                    if (response.status.value == 402 || response.status.value == 429) {
                        Log.warn { "OpenAI API error: HTTP ${response.status.value} - Quota exceeded or rate limited" }
                        onError(UiText.MStringResource(Res.string.openai_quota_exceeded))
                        return
                    } else if (response.status.value == 401) {
                        Log.warn { "OpenAI API error: HTTP 401 - Invalid API key" }
                        onError(UiText.MStringResource(Res.string.openai_api_key_invalid))
                        return
                    }
                    
                    onProgress(startProgress + 80 / totalChunks)
                    val result = response.body<OpenAIResponse>()
                    
                    val choice = result.choices?.firstOrNull()
                    val messageContent = choice?.message?.content
                    
                    if (messageContent.isNullOrBlank()) {
                        Log.warn { "OpenAI API returned empty message content" }
                        onError(UiText.MStringResource(Res.string.empty_response))
                        return
                    }
                    
                    val translatedText = messageContent.trim()
                    val splitTexts = splitByParagraphMarkers(translatedText, chunk.size)
                    val sanitizedChunk = sanitizeTranslatedParagraphs(splitTexts)
                    val adjustedTexts = if (sanitizedChunk.size == chunk.size) {
                        sanitizedChunk
                    } else {
                        adjustParagraphCount(sanitizedChunk, chunk)
                    }
                    allResults.addAll(adjustedTexts)
                }
                
                val sanitizedAll = sanitizeTranslatedParagraphs(allResults)
                val finalTexts = if (sanitizedAll.size == texts.size) {
                    sanitizedAll
                } else {
                    adjustParagraphCount(sanitizedAll, texts)
                }
                
                onProgress(100)
                onSuccess(finalTexts)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error(e, "OpenAI API error")
                
                // Determine if it's an authentication/API key issue or a different error
                val errorMessage = when {
                    e.message?.contains("401") == true || e.message?.contains("unauthorized") == true || 
                    e.message?.contains("authentication") == true || e.message?.contains("invalid_api_key") == true -> 
                        UiText.MStringResource(Res.string.openai_api_key_invalid)
                    
                    e.message?.contains("429") == true || e.message?.contains("rate limit") == true ->
                        UiText.MStringResource(Res.string.api_rate_limit_exceeded)
                        
                    e.message?.contains("insufficient_quota") == true || e.message?.contains("402") == true ->
                        UiText.MStringResource(Res.string.openai_quota_exceeded)
                        
                    e is NullPointerException && e.message?.contains("Collection.isEmpty()") == true ->
                        UiText.MStringResource(Res.string.api_response_error)
                        
                    e.message?.contains("timeout", ignoreCase = true) == true ||
                    e.message?.contains("timed out", ignoreCase = true) == true ->
                        UiText.DynamicString("Translation request timed out. The server or model took too long to respond.")

                    else -> UiText.ExceptionString(e)
                }
                
                onProgress(0) // Reset progress indicator
                onError(errorMessage)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            onProgress(0) // Reset progress indicator
            Log.error(e, "OpenAI translation error")
            onError(UiText.ExceptionString(e))
        }
    }
    
    private fun buildPrompt(
        text: String,
        sourceLanguage: String,
        targetLanguage: String,
        context: TranslationContext
    ): String {
        val contentTypeInstruction = when (context.contentType) {
            TranslationContentType.LITERARY -> "This is literary content. Preserve the literary style, metaphors, and flow."
            TranslationContentType.TECHNICAL -> "This is technical content. Maintain precise terminology and clarity."
            TranslationContentType.CONVERSATION -> "This is conversational content. Keep it natural and flowing as spoken language."
            TranslationContentType.POETRY -> "This is poetic content. Preserve rhythm, rhyme if present, and poetic devices where possible."
            TranslationContentType.ACADEMIC -> "This is academic content. Maintain formal language and precise terminology."
            else -> "Translate accurately while maintaining the original meaning."
        }
        
        val toneInstruction = when (context.toneType) {
            ToneType.FORMAL -> "Use formal language appropriate for professional or academic contexts."
            ToneType.CASUAL -> "Use casual, everyday language as if speaking to a friend."
            ToneType.PROFESSIONAL -> "Use professional language suitable for business contexts."
            ToneType.HUMOROUS -> "Maintain any humor or light tone in the original where appropriate."
            else -> "Use a neutral tone that's appropriate for general reading."
        }
        
        val stylePreservation = if (context.preserveStyle) {
            "Carefully preserve the original style, voice, and narrative techniques."
        } else {
            "Focus on accuracy of meaning rather than preserving the exact style."
        }
        
        val formattingPreservation = if (context.preserveFormatting) {
            "Maintain the original formatting, including paragraph breaks (marked by ---PARAGRAPH_BREAK---)."
        } else {
            "You may adjust formatting for readability in the target language."
        }
        
        // Get custom prompt from preferences
        val customPrompt = readerPreferences.translationCustomPrompt().get()
        val customInstruction = if (customPrompt.isNotBlank()) {
            "\n\nAdditional instructions: $customPrompt"
        } else {
            ""
        }
        
        return """
            Translate the following text from $sourceLanguage to $targetLanguage:
            
            $contentTypeInstruction
            $toneInstruction
            $stylePreservation
            $formattingPreservation$customInstruction
            
            Please translate only the content and do not add any explanations or notes.
            
            TEXT TO TRANSLATE:
            $text
        """.trimIndent()
    }
    
    private fun getLanguageName(languageCode: String): String {
        return supportedLanguages.find { it.first == languageCode }?.second ?: languageCode
    }

    @Serializable
    private data class OpenAIRequest(
        val model: String,
        val messages: List<Message>,
        val temperature: Double = 0.7,
        @SerialName("max_tokens")
        val max_tokens: Int = 2000
    )

    @Serializable
    private data class Message(
        val role: String,
        val content: String
    )

    @Serializable
    private data class OpenAIResponse(
        val id: String = "",
        val choices: List<Choice>? = null
    )

    @Serializable
    private data class Choice(
        val message: Message? = null,
        @SerialName("finish_reason")
        val finishReason: String = ""
    )
} 
