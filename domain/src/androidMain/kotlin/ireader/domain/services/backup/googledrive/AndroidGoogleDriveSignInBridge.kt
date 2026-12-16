package ireader.domain.services.backup.googledrive

import android.app.Activity
import android.content.Intent
import android.content.IntentSender

/**
 * Android-specific Activity sign-in bridge supplied by the app flavor.
 * Keeps `:presentation` decoupled from `:data`.
 */
interface AndroidGoogleDriveSignInBridge : GoogleDriveAuthenticator {
    fun isInitialized(): Boolean
    fun startSignIn(activity: Activity, requestCode: Int)
    fun startSignIn(activity: Activity, launchIntentSender: (IntentSender) -> Unit) {
        startSignIn(activity, REQUEST_CODE_SIGN_IN)
    }
    suspend fun handleSignInResult(data: Intent?): Result<String>

    companion object {
        const val REQUEST_CODE_SIGN_IN = 9001
    }
}
