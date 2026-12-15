package ireader.domain.community.cloudflare

/**
 * Repository contract for community translation storage (backed by Cloudflare D1 + R2
 * or the Cloudflare Worker community proxy in `:data`).
 */
interface CommunityTranslationRepository {

    /**
     * Initialize the repository (create schema if needed).
     */
    suspend fun initialize(): Result<Unit>

    /**
     * Check if a translation already exists for the given content.
     * Uses content hash for deduplication.
     */
    suspend fun findExistingTranslation(
        originalContent: String,
        targetLanguage: String,
        engineId: String
    ): TranslationLookupResult

    /**
     * Find translation by book and chapter.
     */
    suspend fun findByBookChapter(
        bookTitle: String,
        bookAuthor: String,
        chapterNumber: Float,
        targetLanguage: String
    ): TranslationLookupResult

    /**
     * Submit a new translation to the community.
     */
    suspend fun submitTranslation(
        originalContent: String,
        translatedContent: String,
        bookTitle: String,
        bookAuthor: String,
        bookCover: String = "",
        chapterName: String,
        chapterNumber: Float,
        sourceLanguage: String,
        targetLanguage: String,
        engineId: String,
        contributorId: String,
        contributorName: String
    ): Result<String>

    /**
     * Get all translations for a book.
     */
    suspend fun getBookTranslations(
        bookTitle: String,
        bookAuthor: String,
        targetLanguage: String? = null
    ): List<TranslationMetadata>

    /**
     * Get translation content by metadata.
     */
    suspend fun getTranslationContent(metadata: TranslationMetadata): Result<String>

    /**
     * Rate a translation.
     */
    suspend fun rateTranslation(translationId: String, rating: Int): Result<Unit>

    /**
     * Search translations by book title.
     */
    suspend fun searchTranslations(
        query: String,
        targetLanguage: String? = null,
        limit: Int = 50
    ): List<TranslationMetadata>

    /**
     * Get popular translations.
     */
    suspend fun getPopularTranslations(
        targetLanguage: String,
        limit: Int = 50
    ): List<TranslationMetadata>

    /**
     * Calculate storage statistics.
     */
    fun calculateStorageSaved(metadata: TranslationMetadata): StorageStats {
        val saved = metadata.originalSize - metadata.compressedSize
        val percentage = ((1 - metadata.compressionRatio) * 100).toInt()
        return StorageStats(
            originalSize = metadata.originalSize,
            compressedSize = metadata.compressedSize,
            savedBytes = saved,
            savedPercentage = percentage
        )
    }
}

/**
 * Storage statistics for a translation.
 */
data class StorageStats(
    val originalSize: Int,
    val compressedSize: Int,
    val savedBytes: Int,
    val savedPercentage: Int
)
