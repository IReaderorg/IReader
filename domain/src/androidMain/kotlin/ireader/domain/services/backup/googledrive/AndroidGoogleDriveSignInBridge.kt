package ireader.domain.services.backup.googledrive

import android.app.Activity
import android.content.Intent

/**
 * Android-specific Activity sign-in bridge implemented by `:data`'s `GoogleDriveAuthenticatorAndroid`.
 * Keeps `:presentation` decoupled from `:data`.
 */
interface AndroidGoogleDriveSignInBridge : GoogleDriveAuthenticator {
    fun isInitialized(): Boolean
    fun startSignIn(activity: Activity, requestCode: Int)
    suspend fun handleSignInResult(data: Intent?): Result<String>

    companion object {
        const val REQUEST_CODE_SIGN_IN = 9001
    }
}
