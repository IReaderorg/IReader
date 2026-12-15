package ireader.data.community.cloudflare

import ireader.core.util.randomUUID
import ireader.domain.community.cloudflare.CloudflareConfig
import ireader.domain.community.cloudflare.CommunityTranslationRepository
import ireader.domain.community.cloudflare.TextCompressor
import ireader.domain.community.cloudflare.TranslationLookupResult
import ireader.domain.community.cloudflare.TranslationMetadata
import ireader.domain.utils.extensions.currentTimeToLong

/**
 * Data-layer implementation of [CommunityTranslationRepository] using Cloudflare D1 + R2
 * (or the Cloudflare Worker proxy).
 */
class CommunityTranslationRepositoryImpl(
    private val d1Client: CloudflareD1Client,
    private val r2Client: CloudflareR2Client,
    private val config: CloudflareConfig
) : CommunityTranslationRepository {

    override suspend fun initialize(): Result<Unit> {
        return d1Client.initializeSchema()
    }

    override suspend fun findExistingTranslation(
        originalContent: String,
        targetLanguage: String,
        engineId: String
    ): TranslationLookupResult {
        val contentHash = TextCompressor.contentHash(originalContent)
        val metadata = d1Client.findByContentHash(contentHash, targetLanguage, engineId)

        if (metadata != null) {
            val contentResult = r2Client.downloadTranslation(metadata.r2ObjectKey)

            return if (contentResult.isSuccess) {
                val compressedContent = contentResult.getOrNull()!!
                val decompressedContent = TextCompressor.decompress(compressedContent)
                d1Client.incrementDownloadCount(metadata.id)

                TranslationLookupResult(
                    found = true,
                    metadata = metadata,
                    content = decompressedContent
                )
            } else {
                TranslationLookupResult(found = false)
            }
        }

        return TranslationLookupResult(found = false)
    }

    override suspend fun findByBookChapter(
        bookTitle: String,
        bookAuthor: String,
        chapterNumber: Float,
        targetLanguage: String
    ): TranslationLookupResult {
        val bookHash = TextCompressor.bookHash(bookTitle, bookAuthor)
        val translations = d1Client.findByBookChapter(bookHash, chapterNumber, targetLanguage)

        if (translations.isNotEmpty()) {
            val best = translations.first()
            val contentResult = r2Client.downloadTranslation(best.r2ObjectKey)

            return if (contentResult.isSuccess) {
                val compressedContent = contentResult.getOrNull()!!
                val decompressedContent = TextCompressor.decompress(compressedContent)
                d1Client.incrementDownloadCount(best.id)

                TranslationLookupResult(
                    found = true,
                    metadata = best,
                    content = decompressedContent
                )
            } else {
                TranslationLookupResult(found = false)
            }
        }

        return TranslationLookupResult(found = false)
    }

    override suspend fun submitTranslation(
        originalContent: String,
        translatedContent: String,
        bookTitle: String,
        bookAuthor: String,
        bookCover: String,
        chapterName: String,
        chapterNumber: Float,
        sourceLanguage: String,
        targetLanguage: String,
        engineId: String,
        contributorId: String,
        contributorName: String
    ): Result<String> {
        val contentHash = TextCompressor.contentHash(originalContent)
        val existing = d1Client.findByContentHash(contentHash, targetLanguage, engineId)

        if (existing != null) {
            return Result.success(existing.id)
        }

        val originalBytes = translatedContent.encodeToByteArray()
        val compressedBytes = if (config.enableCompression && originalBytes.size >= config.compressionThreshold) {
            TextCompressor.compress(translatedContent)
        } else {
            originalBytes
        }

        val compressionRatio = compressedBytes.size.toFloat() / originalBytes.size.toFloat()
        val bookHash = TextCompressor.bookHash(bookTitle, bookAuthor)

        val uploadResult = r2Client.uploadTranslation(
            compressedContent = compressedBytes,
            bookHash = bookHash,
            chapterNumber = chapterNumber,
            targetLanguage = targetLanguage,
            engineId = engineId
        )

        if (uploadResult.isFailure) {
            return Result.failure(uploadResult.exceptionOrNull() ?: Exception("R2 upload failed"))
        }

        val r2ObjectKey = uploadResult.getOrNull()!!
        val translationId = randomUUID()
        val now = currentTimeToLong()

        val metadata = TranslationMetadata(
            id = translationId,
            contentHash = contentHash,
            bookHash = bookHash,
            bookTitle = bookTitle,
            bookAuthor = bookAuthor,
            bookCover = bookCover,
            chapterName = chapterName,
            chapterNumber = chapterNumber,
            sourceLanguage = sourceLanguage,
            targetLanguage = targetLanguage,
            engineId = engineId,
            r2ObjectKey = r2ObjectKey,
            originalSize = originalBytes.size,
            compressedSize = compressedBytes.size,
            compressionRatio = compressionRatio,
            contributorId = contributorId,
            contributorName = contributorName,
            createdAt = now,
            updatedAt = now
        )

        val insertResult = d1Client.insertTranslation(metadata)

        if (insertResult.isFailure) {
            r2Client.deleteTranslation(r2ObjectKey)
            return Result.failure(insertResult.exceptionOrNull() ?: Exception("D1 insert failed"))
        }

        return Result.success(translationId)
    }

    override suspend fun getBookTranslations(
        bookTitle: String,
        bookAuthor: String,
        targetLanguage: String?
    ): List<TranslationMetadata> {
        val bookHash = TextCompressor.bookHash(bookTitle, bookAuthor)
        return d1Client.findByBook(bookHash, targetLanguage)
    }

    override suspend fun getTranslationContent(metadata: TranslationMetadata): Result<String> {
        val contentResult = r2Client.downloadTranslation(metadata.r2ObjectKey)

        return if (contentResult.isSuccess) {
            val compressedContent = contentResult.getOrNull()!!
            val decompressedContent = TextCompressor.decompress(compressedContent)
            d1Client.incrementDownloadCount(metadata.id)
            Result.success(decompressedContent)
        } else {
            Result.failure(contentResult.exceptionOrNull() ?: Exception("Failed to download content"))
        }
    }

    override suspend fun rateTranslation(translationId: String, rating: Int): Result<Unit> {
        if (rating < 1 || rating > 5) {
            return Result.failure(Exception("Rating must be between 1 and 5"))
        }
        return d1Client.updateRating(translationId, rating.toFloat(), 1)
    }

    override suspend fun searchTranslations(
        query: String,
        targetLanguage: String?,
        limit: Int
    ): List<TranslationMetadata> {
        return d1Client.searchByTitle(query, targetLanguage, limit)
    }

    override suspend fun getPopularTranslations(
        targetLanguage: String,
        limit: Int
    ): List<TranslationMetadata> {
        return d1Client.getPopularTranslations(targetLanguage, limit)
    }
}
