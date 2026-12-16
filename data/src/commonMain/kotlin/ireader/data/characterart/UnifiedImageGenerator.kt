package ireader.data.characterart

import io.ktor.client.*
import ireader.domain.services.characterart.CharacterArtImageGenerator
import kotlinx.serialization.json.Json

/**
 * Unified image generator that supports multiple providers.
 * 
 * Providers:
 * - Gemini (Google) - Requires API key, high quality
 * - Pollinations.ai - Requires API key (free tier available)
 * - Qwen Fast - FREE, no API key, fast generation (~15 seconds)
 */
class UnifiedImageGenerator(
    private val httpClient: HttpClient
) : CharacterArtImageGenerator {
    private val geminiGenerator by lazy { GeminiImageGenerator(httpClient) }
    private val pollinationsGenerator by lazy { PollinationsImageGenerator(httpClient) }
    private val qwenFastGenerator by lazy { QwenFastImageGenerator(httpClient) }
    
    /**
     * Get all available providers
     */
    override fun getProviders(): List<ImageProvider> = ImageProvider.entries
    
    /**
     * Get available models for a provider
     */
    override suspend fun getModelsForProvider(provider: ImageProvider, apiKey: String): Result<List<ImageModel>> {
        return when (provider) {
            ImageProvider.GEMINI -> geminiGenerator.fetchAvailableModels(apiKey)
            ImageProvider.POLLINATIONS -> pollinationsGenerator.getAvailableModels(apiKey)
            ImageProvider.QWEN_FAST -> qwenFastGenerator.getAvailableModels(apiKey)
        }
    }
    
    /**
     * Generate image using specified provider
     */
    override suspend fun generateImage(
        provider: ImageProvider,
        apiKey: String,
        prompt: String,
        characterName: String,
        bookTitle: String,
        style: String,
        modelId: String?
    ): Result<GeneratedImage> {
        return when (provider) {
            ImageProvider.GEMINI -> {
                val model = modelId ?: "gemini-2.5-flash-image"
                geminiGenerator.generateImage(apiKey, prompt, characterName, bookTitle, style, model)
            }
            ImageProvider.POLLINATIONS -> {
                val model = modelId ?: "flux"
                pollinationsGenerator.generateWithModel(apiKey, prompt, characterName, bookTitle, style, model)
            }
            ImageProvider.QWEN_FAST -> {
                qwenFastGenerator.generateImage(apiKey, prompt, characterName, bookTitle, style)
            }
        }
    }
    
    /**
     * Try to generate with fallback providers if primary fails with rate limit
     */
    override suspend fun generateWithFallback(
        primaryProvider: ImageProvider,
        apiKey: String,
        prompt: String,
        characterName: String,
        bookTitle: String,
        style: String,
        modelId: String?
    ): Result<GeneratedImage> {
        // Try primary provider first
        val primaryResult = generateImage(primaryProvider, apiKey, prompt, characterName, bookTitle, style, modelId)
        
        if (primaryResult.isSuccess) {
            return primaryResult
        }
        
        // Check if it's a rate limit error
        val error = primaryResult.exceptionOrNull()
        val isRateLimit = error?.message?.contains("429", ignoreCase = true) == true ||
                          error?.message?.contains("rate limit", ignoreCase = true) == true
        
        if (isRateLimit) {
            // Fallback to Qwen Fast (free) if not already using it
            if (primaryProvider != ImageProvider.QWEN_FAST) {
                ireader.core.log.Log.debug { "Primary provider rate limited, falling back to Qwen Fast (free)" }
                return generateImage(ImageProvider.QWEN_FAST, "", prompt, characterName, bookTitle, style, null)
            }
            
            // If Qwen Fast also fails, try Pollinations
            if (primaryProvider != ImageProvider.POLLINATIONS) {
                ireader.core.log.Log.debug { "Falling back to Pollinations.ai" }
                return generateImage(ImageProvider.POLLINATIONS, "", prompt, characterName, bookTitle, style, "flux")
            }
        }
        
        return primaryResult
    }
}
