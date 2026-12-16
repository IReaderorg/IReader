package ireader.presentation.core.ui

import android.app.Activity
import android.content.Intent
import android.content.IntentSender
import ireader.domain.services.backup.googledrive.AndroidGoogleDriveSignInBridge
import ireader.presentation.ui.settings.backups.GoogleDriveViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Android-specific Google Sign-In flow handler
 */
private object GoogleDriveSignInHandler : KoinComponent {
    private val authenticator: AndroidGoogleDriveSignInBridge by inject()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    // Store reference to current activity and Activity Result launcher for sign-in flow
    private var currentActivity: Activity? = null
    private var intentSenderLauncher: ((IntentSender) -> Unit)? = null
    private var pendingSuccessCallback: ((String) -> Unit)? = null
    private var pendingErrorCallback: ((String) -> Unit)? = null

    fun setActivity(activity: Activity?, launcher: ((IntentSender) -> Unit)? = null) {
        currentActivity = activity
        intentSenderLauncher = if (activity != null) launcher else null
    }

    fun startSignIn(
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val activity = currentActivity
        if (!authenticator.isInitialized()) {
            onError("Google Drive sign-in is unavailable in this build.")
        } else if (activity != null) {
            pendingSuccessCallback = onSuccess
            pendingErrorCallback = onError
            scope.launch {
                val silentResult = authenticator.authenticate()
                if (silentResult.isSuccess) {
                    pendingSuccessCallback = null
                    pendingErrorCallback = null
                    onSuccess(silentResult.getOrThrow())
                } else {
                    val launcher = intentSenderLauncher
                    if (launcher != null) {
                        authenticator.startSignIn(activity, launcher)
                    } else {
                        authenticator.startSignIn(activity, AndroidGoogleDriveSignInBridge.REQUEST_CODE_SIGN_IN)
                    }
                }
            }
        } else {
            onError("Google Drive not initialized. Please restart the app.")
        }
    }

    /**
     * Handle the Activity Result from Google Sign-In (Activity Result Contracts).
     */
    fun handleSignInIntentResult(data: Intent?) {
        val successCb = pendingSuccessCallback
        val errorCb = pendingErrorCallback
        pendingSuccessCallback = null
        pendingErrorCallback = null

        scope.launch {
            val result = authenticator.handleSignInResult(data)
            result.onSuccess { email ->
                successCb?.invoke(email)
            }.onFailure { error ->
                errorCb?.invoke(error.message ?: "Sign-in failed")
            }
        }
    }

    /**
     * Legacy fallback for callers using Activity.onActivityResult.
     */
    fun handleActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == AndroidGoogleDriveSignInBridge.REQUEST_CODE_SIGN_IN) {
            handleSignInIntentResult(data)
        }
    }

    /**
     * Process OAuth callback (for compatibility with existing code)
     */
    fun processOAuthCallback(viewModel: GoogleDriveViewModel, authCode: String) {
        viewModel.onOAuthError("Please use the Sign In button to authenticate with Google Drive.")
    }
}

/**
 * Set the current activity and Activity Result launcher for Google Sign-In flow.
 * Call this from MainActivity's onResume/onPause.
 */
fun setGoogleDriveOAuthActivity(
    activity: Activity?,
    launchIntentSender: ((IntentSender) -> Unit)? = null
) {
    GoogleDriveOAuthLauncher.handler = GoogleDriveSignInHandler::startSignIn
    GoogleDriveSignInHandler.setActivity(activity, launchIntentSender)
}

/**
 * Handle activity result for Google Sign-In from an Activity Result Contract launcher.
 */
fun handleGoogleDriveActivityResult(data: Intent?) {
    GoogleDriveSignInHandler.handleSignInIntentResult(data)
}

/**
 * Legacy overload retained for binary compatibility.
 */
fun handleGoogleDriveActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
    GoogleDriveSignInHandler.handleActivityResult(requestCode, resultCode, data)
}

actual fun startOAuthFlow() {
    // No-op - use GoogleDriveOAuthLauncher.launchOAuthFlow instead
}

actual fun startOAuthFlowWithViewModel(viewModel: GoogleDriveViewModel) {
    GoogleDriveOAuthLauncher.launchOAuthFlow(viewModel::onOAuthSuccess, viewModel::onOAuthError)
}

actual fun processOAuthCallback(viewModel: GoogleDriveViewModel, authCode: String) {
    GoogleDriveSignInHandler.processOAuthCallback(viewModel, authCode)
}
