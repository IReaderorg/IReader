package ireader.domain.services.backup.googledrive

/**
 * Platform-specific Google Drive OAuth authenticator contract.
 * Lives in `:domain` so `:presentation` never depends on `:data`.
 */
interface GoogleDriveAuthenticator {
    suspend fun authenticate(): Result<String>
    suspend fun getAccessToken(): String?
    suspend fun isAuthenticated(): Boolean
    suspend fun disconnect()
    suspend fun refreshToken(): Result<Unit>
    fun getUserEmail(): String? = null
}
