package ireader.domain.services.characterart

/**
 * Unified interface for single-provider image generation services.
 */
interface ImageGeneratorProvider {
    val name: String
    val requiresApiKey: Boolean

    suspend fun generateImage(
        apiKey: String,
        prompt: String,
        characterName: String,
        bookTitle: String,
        style: String = "digital art"
    ): Result<GeneratedImage>

    suspend fun getAvailableModels(apiKey: String): Result<List<ImageModel>>
}

/**
 * High-level multi-provider character art generator contract exposed to `:presentation`.
 * Implemented by `ireader.data.characterart.UnifiedImageGenerator` in `:data`.
 */
interface CharacterArtImageGenerator {
    fun getProviders(): List<ImageProvider>

    suspend fun getModelsForProvider(
        provider: ImageProvider,
        apiKey: String = ""
    ): Result<List<ImageModel>>

    suspend fun generateImage(
        provider: ImageProvider,
        apiKey: String,
        prompt: String,
        characterName: String,
        bookTitle: String,
        style: String = "digital art",
        modelId: String? = null
    ): Result<GeneratedImage>

    suspend fun generateWithFallback(
        primaryProvider: ImageProvider,
        apiKey: String,
        prompt: String,
        characterName: String,
        bookTitle: String,
        style: String = "digital art",
        modelId: String? = null
    ): Result<GeneratedImage>
}

enum class ImageProvider(
    val displayName: String,
    val emoji: String,
    val requiresApiKey: Boolean,
    val description: String
) {
    QWEN_FAST(
        displayName = "Qwen Fast",
        emoji = "⚡",
        requiresApiKey = false,
        description = "Free - Fast generation (~15 seconds)"
    ),
    GEMINI(
        displayName = "Google Gemini",
        emoji = "✨",
        requiresApiKey = true,
        description = "High quality, requires API key"
    ),
    POLLINATIONS(
        displayName = "Pollinations.ai",
        emoji = "🌸",
        requiresApiKey = true,
        description = "Paid - API key required (free tier available)"
    )
}

data class ProviderConfig(
    val provider: ImageProvider,
    val apiKey: String = "",
    val selectedModel: String = ""
)

data class ImageModel(
    val id: String,
    val displayName: String,
    val description: String = ""
)

data class GeneratedImage(
    val bytes: ByteArray,
    val mimeType: String,
    val prompt: String
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false
        other as GeneratedImage
        return bytes.contentEquals(other.bytes) && mimeType == other.mimeType && prompt == other.prompt
    }

    override fun hashCode(): Int {
        var result = bytes.contentHashCode()
        result = 31 * result + mimeType.hashCode()
        result = 31 * result + prompt.hashCode()
        return result
    }
}
