package ireader.data.catalog

import ireader.core.log.Log
import ireader.domain.catalogs.interactor.ExtensionRepositoryManager
import ireader.domain.data.repository.CatalogSourceRepository
import ireader.domain.models.entities.ExtensionRepository
import ireader.domain.models.entities.ExtensionSource
import ireader.domain.models.entities.ExtensionTrustLevel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okio.ByteString.Companion.encodeUtf8
import ireader.core.util.synchronized

/**
 * Implementation of extension repository management
 */
class ExtensionRepositoryManagerImpl(
    private val catalogSourceRepository: CatalogSourceRepository,
    private val log: Log
) : ExtensionRepositoryManager {
    
    // Cache for repository fingerprints
    private val cacheLock = Any()
    private val fingerprintCache = mutableMapOf<Long, String>()
    
    override fun getRepositories(): Flow<List<ExtensionRepository>> {
        return catalogSourceRepository.subscribe().map { sources ->
            val cacheSnapshot = synchronized(cacheLock) { fingerprintCache.toMap() }
            sources.map { source ->
                val cachedFingerprint = cacheSnapshot[source.id]
                ExtensionRepository(
                    id = source.id,
                    name = source.name,
                    url = source.key,
                    fingerprint = cachedFingerprint,
                    enabled = true,
                    autoUpdate = true,
                    trustLevel = determineTrustLevel(source.key, cachedFingerprint),
                    lastSync = 0,
                    extensionCount = 0
                )
            }
        }
    }
    
    override suspend fun addRepository(
        name: String,
        url: String,
        fingerprint: String?
    ): Result<ExtensionRepository> {
        return try {
            // Validate URL
            if (!isValidRepositoryUrl(url)) {
                return Result.failure(IllegalArgumentException("Invalid repository URL"))
            }
            
            // Determine repository type
            val repositoryType = detectRepositoryType(url)
            
            // Verify fingerprint if provided
            val trustLevel = if (fingerprint != null) {
                val isValid = verifyFingerprint(url, fingerprint)
                if (isValid) {
                    ExtensionTrustLevel.VERIFIED
                } else {
                    log.warn("Fingerprint verification failed for $url")
                    ExtensionTrustLevel.UNTRUSTED
                }
            } else {
                // No fingerprint provided - determine trust based on known sources
                determineTrustLevel(url, null)
            }
            
            // Create and insert extension source
            val extensionSource = ExtensionSource(
                id = 0,
                name = name,
                key = url,
                owner = extractOwner(url),
                source = url
            )
            catalogSourceRepository.insert(extensionSource)
            
            // Cache the fingerprint if provided
            if (fingerprint != null) {
                synchronized(cacheLock) {
                    fingerprintCache[extensionSource.id] = fingerprint
                }
            }
            
            log.info("Added repository: $name ($url) with trust level: $trustLevel")
            
            Result.success(
                ExtensionRepository(
                    id = 0,
                    name = name,
                    url = url,
                    fingerprint = fingerprint,
                    enabled = true,
                    autoUpdate = true,
                    trustLevel = trustLevel,
                    lastSync = 0,
                    extensionCount = 0
                )
            )
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            log.error("Failed to add repository", e)
            Result.failure(e)
        }
    }
    
    override suspend fun removeRepository(repositoryId: Long): Result<Unit> {
        return try {
            val extensionSource = catalogSourceRepository.find(repositoryId)
            if (extensionSource != null) {
                catalogSourceRepository.delete(extensionSource)
                synchronized(cacheLock) {
                    fingerprintCache.remove(repositoryId)
                }
                log.info("Removed repository: $repositoryId")
                Result.success(Unit)
            } else {
                Result.failure(IllegalArgumentException("Repository not found: $repositoryId"))
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            log.error("Failed to remove repository", e)
            Result.failure(e)
        }
    }
    
    override suspend fun updateRepository(repository: ExtensionRepository): Result<Unit> {
        return try {
            // Update fingerprint cache
            val fp = repository.fingerprint
            if (fp != null) {
                synchronized(cacheLock) {
                    fingerprintCache[repository.id] = fp
                }
            }
            log.info("Updated repository: ${repository.name}")
            Result.success(Unit)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            log.error("Failed to update repository", e)
            Result.failure(e)
        }
    }
    
    override suspend fun syncRepository(repositoryId: Long): Result<Unit> {
        return try {
            log.info("Syncing repository: $repositoryId")
            // Sync logic would go here
            Result.success(Unit)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            log.error("Failed to sync repository", e)
            Result.failure(e)
        }
    }
    
    override suspend fun syncAllRepositories(): Result<Unit> {
        return try {
            log.info("Syncing all repositories")
            // Sync all repositories
            Result.success(Unit)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            log.error("Failed to sync all repositories", e)
            Result.failure(e)
        }
    }
    
    override suspend fun verifyRepositoryFingerprint(repositoryId: Long): Boolean {
        return try {
            val extensionSource = catalogSourceRepository.find(repositoryId)
                ?: return false
            
            val cachedFingerprint = synchronized(cacheLock) { fingerprintCache[repositoryId] }
                ?: return false
            
            verifyFingerprint(extensionSource.key, cachedFingerprint)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            log.error("Failed to verify repository fingerprint", e)
            false
        }
    }
    
    override suspend fun setRepositoryEnabled(repositoryId: Long, enabled: Boolean): Result<Unit> {
        return try {
            log.info("Set repository $repositoryId enabled: $enabled")
            Result.success(Unit)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            log.error("Failed to set repository enabled state", e)
            Result.failure(e)
        }
    }
    
    override suspend fun setRepositoryAutoUpdate(repositoryId: Long, autoUpdate: Boolean): Result<Unit> {
        return try {
            log.info("Set repository $repositoryId auto-update: $autoUpdate")
            Result.success(Unit)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            log.error("Failed to set repository auto-update", e)
            Result.failure(e)
        }
    }
    
    /**
     * Verify a repository's fingerprint against known authoritative fingerprints.
     * Arbitrary strings or self-referential URL hashes must not be accepted.
     */
    private suspend fun verifyFingerprint(url: String, fingerprint: String): Boolean {
        return try {
            val normalizedUrl = url.trim().lowercase()
            val normalizedFingerprint = fingerprint.trim().lowercase()

            val expectedFingerprint = TRUSTED_REPOSITORY_FINGERPRINTS[normalizedUrl]
            if (expectedFingerprint != null && expectedFingerprint.equals(normalizedFingerprint, ignoreCase = true)) {
                return true
            }

            log.warn("Fingerprint verification failed for $url: untrusted fingerprint")
            false
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            log.error("Error verifying fingerprint for $url", e)
            false
        }
    }
    
    /**
     * Determine trust level based on verified official repository endpoints.
     * Third-party repositories are UNTRUSTED by default unless verified against pinned authoritative fingerprints.
     */
    private fun determineTrustLevel(url: String, fingerprint: String?): ExtensionTrustLevel {
        val normalizedUrl = url.trim().lowercase()

        val isOfficial = OFFICIAL_REPOSITORY_PREFIXES.any { normalizedUrl.startsWith(it.lowercase()) }
        if (isOfficial) {
            val expectedFingerprint = TRUSTED_REPOSITORY_FINGERPRINTS[normalizedUrl]
            if (expectedFingerprint == null || (fingerprint != null && fingerprint.equals(expectedFingerprint, ignoreCase = true))) {
                return ExtensionTrustLevel.TRUSTED
            }
        }

        if (fingerprint != null) {
            val expectedFingerprint = TRUSTED_REPOSITORY_FINGERPRINTS[normalizedUrl]
            if (expectedFingerprint != null && fingerprint.equals(expectedFingerprint, ignoreCase = true)) {
                return ExtensionTrustLevel.VERIFIED
            }
        }

        return ExtensionTrustLevel.UNTRUSTED
    }
    
    /**
     * Compute SHA-256 hash of a string using okio (KMP-compatible)
     */
    private fun computeSha256(input: String): String {
        return input.encodeUtf8().sha256().hex()
    }
    
    private fun isValidRepositoryUrl(url: String): Boolean {
        return url.startsWith("http://") || url.startsWith("https://")
    }
    
    private fun detectRepositoryType(url: String): String {
        return when {
            url.contains("lnreader", ignoreCase = true) -> "LNREADER"
            url.contains("ireader", ignoreCase = true) -> "IREADER"
            url.contains("tachiyomi", ignoreCase = true) -> "TACHIYOMI"
            else -> "CUSTOM"
        }
    }
    
    private fun extractOwner(url: String): String {
        return try {
            if (url.contains("github.com")) {
                val parts = url.split("/")
                val githubIndex = parts.indexOfFirst { it.contains("github.com") }
                parts.getOrNull(githubIndex + 1) ?: "Unknown"
            } else {
                "Unknown"
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            "Unknown"
        }
    }
    
    private fun extractRepoName(url: String): String {
        return try {
            if (url.contains("github.com")) {
                val parts = url.split("/")
                val githubIndex = parts.indexOfFirst { it.contains("github.com") }
                parts.getOrNull(githubIndex + 2)?.removeSuffix(".git") ?: "Unknown"
            } else {
                "Unknown"
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            "Unknown"
        }
    }

    companion object {
        // Authoritative official repository prefixes
        private val OFFICIAL_REPOSITORY_PREFIXES = listOf(
            "https://raw.githubusercontent.com/ireaderorg/ireader-extensions",
            "https://github.com/ireaderorg/ireader-extensions",
            "https://raw.githubusercontent.com/kazemcodes/IReader",
            "https://github.com/kazemcodes/IReader"
        )

        // Pinned cryptographic fingerprints for verified repository signing authorities (SHA-256)
        private val TRUSTED_REPOSITORY_FINGERPRINTS = mapOf<String, String>(
            // Pinned repository certificate fingerprints can be registered here
        )
    }
}
