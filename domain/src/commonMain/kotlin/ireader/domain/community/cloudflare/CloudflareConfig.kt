package ireader.domain.community.cloudflare

/**
 * Configuration for Cloudflare D1 + R2 community translation storage.
 * 
 * D1: SQLite database for metadata and translation index
 * R2: Object storage for compressed translation content
 */
data class CloudflareConfig(
    /** Cloudflare Account ID */
    val accountId: String,
    /** API Token with D1 and R2 permissions */
    val apiToken: String,
    /** D1 Database ID for translation metadata */
    val d1DatabaseId: String,
    /** R2 Bucket name for translation content */
    val r2BucketName: String,
    /** R2 Public URL for reading content (optional, for CDN) */
    val r2PublicUrl: String = "",
    /** R2 S3-compatible endpoint (required for uploads) */
    val r2S3Endpoint: String = "",
    /** R2 Access Key ID for S3 API */
    val r2AccessKeyId: String = "",
    /** R2 Secret Access Key for S3 API */
    val r2SecretAccessKey: String = "",
    /** Enable compression for translations */
    val enableCompression: Boolean = true,
    /** Minimum text length to compress (bytes) */
    val compressionThreshold: Int = 500,
    /**
     * Optional Cloudflare Worker proxy base URL (e.g. `https://ireader-community-proxy.example.workers.dev`).
     * When set, all D1 & R2 operations route through the Worker without requiring client-side API tokens.
     */
    val proxyUrl: String = "",
) {
    /** True when routing through the server-side Cloudflare Worker proxy */
    val useProxy: Boolean
        get() = proxyUrl.isNotBlank()

    /** Normalized proxy base URL without trailing slash */
    val normalizedProxyUrl: String
        get() = proxyUrl.trim().trimEnd('/')

    /** D1 REST API base URL */
    val d1ApiUrl: String
        get() = "https://api.cloudflare.com/client/v4/accounts/$accountId/d1/database/$d1DatabaseId"
    
    /** R2 S3-compatible API endpoint */
    val r2ApiUrl: String
        get() = r2S3Endpoint.ifBlank { 
            "https://$accountId.r2.cloudflarestorage.com"
        }
    
    fun isValid(): Boolean = useProxy || (
        accountId.isNotBlank() &&
        apiToken.isNotBlank() &&
        d1DatabaseId.isNotBlank() &&
        r2BucketName.isNotBlank()
    )
    
    /** Check if R2 uploads are available (via Worker proxy or legacy direct API token) */
    fun isR2Configured(): Boolean = useProxy || (apiToken.isNotBlank() && r2BucketName.isNotBlank())
}

/**
 * Translation metadata stored in D1
 */
data class TranslationMetadata(
    val id: String,
    /** Hash of original content for deduplication */
    val contentHash: String,
    /** Book identifier (title + author hash) */
    val bookHash: String,
    val bookTitle: String,
    val bookAuthor: String,
    /** Book cover URL from original source */
    val bookCover: String = "",
    val chapterName: String,
    val chapterNumber: Float,
    val sourceLanguage: String,
    val targetLanguage: String,
    /** Translation engine used (e.g., "openai", "gemini", "deepseek") */
    val engineId: String,
    /** R2 object key for compressed content */
    val r2ObjectKey: String,
    /** Original content size in bytes */
    val originalSize: Int,
    /** Compressed content size in bytes */
    val compressedSize: Int,
    /** Compression ratio (compressed/original) */
    val compressionRatio: Float,
    val contributorId: String,
    val contributorName: String,
    val rating: Float = 0f,
    val ratingCount: Int = 0,
    val downloadCount: Long = 0,
    val createdAt: Long,
    val updatedAt: Long
)

/**
 * Result of checking for existing translation
 */
data class TranslationLookupResult(
    val found: Boolean,
    val metadata: TranslationMetadata? = null,
    val content: String? = null
)
