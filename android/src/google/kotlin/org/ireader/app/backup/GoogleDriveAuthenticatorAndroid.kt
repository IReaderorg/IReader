package org.ireader.app.backup

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import ireader.core.log.Log
import ireader.domain.security.AndroidKeystorePreferences
import ireader.domain.services.backup.googledrive.AndroidGoogleDriveSignInBridge
import ireader.domain.services.backup.googledrive.GoogleDriveConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.resume

internal val googleDriveModule = module {
    single<AndroidGoogleDriveSignInBridge> {
        GoogleDriveAuthenticatorAndroid().apply {
            initialize(androidContext(), GoogleDriveConfig.clientId.orEmpty())
        }
    }
}

/**
 * Android implementation of Google Drive authorization using Google Play Services
 * Identity [AuthorizationClient] (replaces deprecated `GoogleSignIn` and eliminates
 * `google-api-client-android` and `google-api-services-drive`).
 *
 * Access tokens are cached securely via [AndroidKeystorePreferences] and consumed by
 * `GoogleDriveBackupServiceImpl` over Ktor REST Drive v3.
 */
class GoogleDriveAuthenticatorAndroid : AndroidGoogleDriveSignInBridge {

    private var _context: Context? = null
    private var _prefs: AndroidKeystorePreferences? = null
    private var _clientId: String? = null
    private var pendingResolution: PendingIntent? = null

    private val json = Json { ignoreUnknownKeys = true }

    private fun getPrefs(context: Context): AndroidKeystorePreferences {
        val current = _prefs
        if (current != null && _context === context.applicationContext) return current
        _context = context.applicationContext
        return AndroidKeystorePreferences(context.applicationContext, PREFS_NAME).also {
            _prefs = it
        }
    }

    private fun buildAuthorizationRequest(): AuthorizationRequest {
        return AuthorizationRequest.builder()
            .setRequestedScopes(listOf(Scope(DRIVE_FILE_SCOPE)))
            .build()
    }

    private suspend fun requestAuthorization(context: Context): Result<AuthorizationResult> {
        return suspendCancellableCoroutine { continuation ->
            Identity.getAuthorizationClient(context)
                .authorize(buildAuthorizationRequest())
                .addOnSuccessListener { result ->
                    if (continuation.isActive) {
                        continuation.resume(Result.success(result))
                    }
                }
                .addOnFailureListener { error ->
                    if (continuation.isActive) {
                        continuation.resume(Result.failure(error))
                    }
                }
        }
    }

    override suspend fun authenticate(): Result<String> {
        val context = _context ?: return Result.failure(
            GoogleDriveAuthException("Context not initialized. Call initialize() first.")
        )

        val authResult = requestAuthorization(context).getOrElse { e ->
            return Result.failure(
                GoogleDriveAuthException("Authorization check failed: ${e.message}", cause = e)
            )
        }

        if (authResult.hasResolution()) {
            pendingResolution = authResult.pendingIntent
            return Result.failure(
                GoogleDriveAuthException(
                    "Authorization requires user consent. Call startSignIn() from an Activity.",
                    needsUserInteraction = true
                )
            )
        }

        val token = authResult.accessToken
        if (token.isNullOrBlank()) {
            return Result.failure(
                GoogleDriveAuthException(
                    "No access token returned. Call startSignIn() from an Activity.",
                    needsUserInteraction = true
                )
            )
        }

        return persistAuthorizedToken(context, token)
    }

    override fun startSignIn(activity: Activity, requestCode: Int) {
        startSignIn(activity) { intentSender ->
            try {
                activity.startIntentSenderForResult(
                    intentSender,
                    requestCode,
                    null,
                    0,
                    0,
                    0,
                )
            } catch (e: Exception) {
                Log.warn(e, "GoogleDriveAuthenticatorAndroid: Failed to launch authorization UI")
            }
        }
    }

    override fun startSignIn(activity: Activity, launchIntentSender: (IntentSender) -> Unit) {
        val cachedResolution = pendingResolution
        pendingResolution = null
        if (cachedResolution != null) {
            launchResolution(cachedResolution, launchIntentSender)
            return
        }

        Identity.getAuthorizationClient(activity)
            .authorize(buildAuthorizationRequest())
            .addOnSuccessListener { result ->
                val resolution = result.pendingIntent
                val token = result.accessToken
                if (result.hasResolution() && resolution != null) {
                    launchResolution(resolution, launchIntentSender)
                } else if (!token.isNullOrBlank()) {
                    getPrefs(activity).putString(KEY_ACCESS_TOKEN, token)
                    getPrefs(activity).putLong(
                        KEY_TOKEN_EXPIRY,
                        System.currentTimeMillis() + DEFAULT_TOKEN_TTL_MS,
                    )
                }
            }
            .addOnFailureListener { error ->
                Log.warn(error, "GoogleDriveAuthenticatorAndroid: Failed to start authorization")
            }
    }

    private fun launchResolution(pendingIntent: PendingIntent, launchIntentSender: (IntentSender) -> Unit) {
        try {
            launchIntentSender(pendingIntent.intentSender)
        } catch (e: Exception) {
            Log.warn(e, "GoogleDriveAuthenticatorAndroid: Failed to launch authorization UI")
        }
    }

    override suspend fun handleSignInResult(data: Intent?): Result<String> = withContext(Dispatchers.IO) {
        val context = _context ?: return@withContext Result.failure(
            GoogleDriveAuthException("Context not initialized.")
        )
        try {
            val authResult = Identity.getAuthorizationClient(context)
                .getAuthorizationResultFromIntent(data)
            val token = authResult.accessToken
            if (token.isNullOrBlank()) {
                return@withContext Result.failure(
                    GoogleDriveAuthException("Google Drive authorization was cancelled or returned no token.")
                )
            }
            persistAuthorizedToken(context, token)
        } catch (e: CancellationException) {
            throw e
        } catch (e: ApiException) {
            val message = when (e.statusCode) {
                12501, 16 -> "Sign-in cancelled by user"
                7 -> "Network error. Please check your connection."
                else -> "Sign-in failed: ${e.statusMessage ?: "Error code ${e.statusCode}"}"
            }
            Result.failure(GoogleDriveAuthException(message, cause = e))
        } catch (e: Exception) {
            Result.failure(GoogleDriveAuthException("Sign-in failed: ${e.message}", cause = e))
        }
    }

    override suspend fun refreshToken(): Result<Unit> {
        val context = _context ?: return Result.failure(Exception("Context not initialized"))
        val authResult = requestAuthorization(context).getOrElse { e ->
            return Result.failure(Exception("Token refresh failed: ${e.message}", e))
        }

        val token = authResult.accessToken
        if (authResult.hasResolution() || token.isNullOrBlank()) {
            return Result.failure(Exception("User re-authorization required"))
        }

        val prefs = getPrefs(context)
        prefs.putString(KEY_ACCESS_TOKEN, token)
        prefs.putLong(KEY_TOKEN_EXPIRY, System.currentTimeMillis() + DEFAULT_TOKEN_TTL_MS)
        return Result.success(Unit)
    }

    override suspend fun isAuthenticated(): Boolean {
        val context = _context ?: return false
        val prefs = getPrefs(context)
        val cached = prefs.getString(KEY_ACCESS_TOKEN)
        val expiry = prefs.getLong(KEY_TOKEN_EXPIRY, 0L)
        if (!cached.isNullOrBlank() && System.currentTimeMillis() < expiry) {
            return true
        }
        val authResult = requestAuthorization(context).getOrNull() ?: return false
        val token = authResult.accessToken
        if (!authResult.hasResolution() && !token.isNullOrBlank()) {
            prefs.putString(KEY_ACCESS_TOKEN, token)
            prefs.putLong(KEY_TOKEN_EXPIRY, System.currentTimeMillis() + DEFAULT_TOKEN_TTL_MS)
            return true
        }
        return false
    }

    override suspend fun getAccessToken(): String? {
        val context = _context ?: return null
        val prefs = getPrefs(context)
        val cached = prefs.getString(KEY_ACCESS_TOKEN)
        val expiry = prefs.getLong(KEY_TOKEN_EXPIRY, 0L)
        if (!cached.isNullOrBlank() && System.currentTimeMillis() < expiry) {
            return cached
        }

        val authResult = requestAuthorization(context).getOrNull() ?: return null
        val token = authResult.accessToken
        if (!authResult.hasResolution() && !token.isNullOrBlank()) {
            prefs.putString(KEY_ACCESS_TOKEN, token)
            prefs.putLong(KEY_TOKEN_EXPIRY, System.currentTimeMillis() + DEFAULT_TOKEN_TTL_MS)
            return token
        }
        return null
    }

    override suspend fun disconnect() {
        val context = _context ?: return
        val prefs = getPrefs(context)
        val token = prefs.getString(KEY_ACCESS_TOKEN)

        withContext(Dispatchers.IO) {
            if (!token.isNullOrBlank()) {
                try {
                    val url = URL("$REVOKE_ENDPOINT?token=$token")
                    val conn = url.openConnection() as HttpURLConnection
                    conn.requestMethod = "POST"
                    conn.connectTimeout = 5_000
                    conn.readTimeout = 5_000
                    conn.responseCode
                    conn.disconnect()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.warn(e, "GoogleDriveAuthenticatorAndroid: Token revocation failed")
                }
            }
        }

        pendingResolution = null
        prefs.removeKeys(KEY_ACCESS_TOKEN, KEY_TOKEN_EXPIRY, KEY_USER_EMAIL)
    }

    fun initialize(context: Context, clientId: String) {
        _context = context.applicationContext
        _clientId = clientId
        getPrefs(context.applicationContext)
    }

    override fun isInitialized(): Boolean = _context != null

    fun getStoredEmail(): String? {
        val context = _context ?: return null
        return getPrefs(context).getString(KEY_USER_EMAIL)
    }

    override fun getUserEmail(): String? = getStoredEmail()

    private suspend fun persistAuthorizedToken(context: Context, token: String): Result<String> {
        val prefs = getPrefs(context)
        prefs.putString(KEY_ACCESS_TOKEN, token)
        prefs.putLong(KEY_TOKEN_EXPIRY, System.currentTimeMillis() + DEFAULT_TOKEN_TTL_MS)

        val email = fetchUserEmail(token) ?: prefs.getString(KEY_USER_EMAIL) ?: "Google Drive"
        prefs.putString(KEY_USER_EMAIL, email)
        return Result.success(email)
    }

    private suspend fun fetchUserEmail(accessToken: String): String? = withContext(Dispatchers.IO) {
        try {
            val conn = URL(USERINFO_ENDPOINT).openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.setRequestProperty("Authorization", "Bearer $accessToken")
            conn.connectTimeout = 5_000
            conn.readTimeout = 5_000
            val code = conn.responseCode
            val body = if (code in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
            conn.disconnect()
            body?.let { json.parseToJsonElement(it).jsonObject["email"]?.jsonPrimitive?.content }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.debug { "GoogleDriveAuthenticatorAndroid: Could not fetch user email: ${e.message}" }
            null
        }
    }

    companion object {
        private const val PREFS_NAME = "google_drive_auth_identity_v2"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_TOKEN_EXPIRY = "token_expiry"
        private const val KEY_USER_EMAIL = "user_email"

        private const val DRIVE_FILE_SCOPE = "https://www.googleapis.com/auth/drive.file"
        private const val REVOKE_ENDPOINT = "https://oauth2.googleapis.com/revoke"
        private const val USERINFO_ENDPOINT = "https://www.googleapis.com/oauth2/v2/userinfo"
        private const val DEFAULT_TOKEN_TTL_MS = 50L * 60 * 1000 // 50 minutes

        const val REQUEST_CODE_SIGN_IN = 9001
    }
}

/**
 * Custom exception for Google Drive authentication errors
 */
class GoogleDriveAuthException(
    message: String,
    val needsUserInteraction: Boolean = false,
    cause: Throwable? = null
) : Exception(message, cause)
