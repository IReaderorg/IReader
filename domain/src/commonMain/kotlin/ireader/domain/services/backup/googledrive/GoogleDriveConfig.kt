package ireader.domain.services.backup.googledrive

/**
 * Configuration holder for Google Drive backup feature.
 * Lives in `:domain` so app roots, `:data`, and `:presentation` share it without layer violations.
 */
object GoogleDriveConfig {
    var clientId: String? = null
        private set

    var clientSecret: String? = null
        private set

    fun initialize(clientId: String, clientSecret: String? = null) {
        this.clientId = clientId.trim()
        if (!clientSecret.isNullOrBlank()) {
            this.clientSecret = clientSecret.trim()
        }
    }

    fun setCredentials(clientId: String, clientSecret: String? = null) {
        this.clientId = clientId.trim()
        this.clientSecret = clientSecret?.trim()
    }

    fun isInitialized(): Boolean = !clientId.isNullOrBlank()

    fun requireClientId(): String = clientId
        ?: throw IllegalStateException("Google Drive client ID not configured. Call GoogleDriveConfig.initialize() first.")
}
