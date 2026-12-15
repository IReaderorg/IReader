package ireader.domain.services

import android.content.Context
import ireader.domain.security.AndroidKeystorePreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Android implementation of SecureSessionStorage
 * Uses Android Keystore (AES-256-GCM) backed preferences
 */
class AndroidSecureSessionStorage(
    private val context: Context
) : SecureSessionStorage {

    private val securePrefs: AndroidKeystorePreferences by lazy {
        AndroidKeystorePreferences(context, PREFS_NAME)
    }

    override suspend fun storeWalletAddress(walletAddress: String) = withContext(Dispatchers.IO) {
        securePrefs.putString(KEY_WALLET_ADDRESS, walletAddress)
    }

    override suspend fun getWalletAddress(): String? = withContext(Dispatchers.IO) {
        securePrefs.getString(KEY_WALLET_ADDRESS)
    }

    override suspend fun storeSessionToken(token: String) = withContext(Dispatchers.IO) {
        securePrefs.putString(KEY_SESSION_TOKEN, token)
        securePrefs.putLong(KEY_SESSION_TIMESTAMP, System.currentTimeMillis())
    }

    override suspend fun getSessionToken(): String? = withContext(Dispatchers.IO) {
        securePrefs.getString(KEY_SESSION_TOKEN)
    }

    override suspend fun clearSession() = withContext(Dispatchers.IO) {
        securePrefs.removeKeys(KEY_WALLET_ADDRESS, KEY_SESSION_TOKEN, KEY_SESSION_TIMESTAMP)
    }

    override suspend fun hasValidSession(): Boolean = withContext(Dispatchers.IO) {
        val walletAddress = securePrefs.getString(KEY_WALLET_ADDRESS)
        val sessionToken = securePrefs.getString(KEY_SESSION_TOKEN)
        val timestamp = securePrefs.getLong(KEY_SESSION_TIMESTAMP, 0L)

        // Check if session exists and is not expired (30 days)
        val isExpired = System.currentTimeMillis() - timestamp > SESSION_EXPIRY_MS

        !walletAddress.isNullOrBlank() && !sessionToken.isNullOrBlank() && !isExpired
    }

    companion object {
        private const val PREFS_NAME = "ireader_secure_session_v2"
        private const val KEY_WALLET_ADDRESS = "wallet_address"
        private const val KEY_SESSION_TOKEN = "session_token"
        private const val KEY_SESSION_TIMESTAMP = "session_timestamp"
        private const val SESSION_EXPIRY_MS = 30L * 24 * 60 * 60 * 1000 // 30 days
    }
}
