package ireader.presentation.core.ui

/**
 * Android implementation of GoogleDriveOAuthLauncher.
 * Wired to GoogleDriveSignInHandler via [handler] when MainActivity registers its activity.
 */
actual object GoogleDriveOAuthLauncher {
    var handler: ((onSuccess: (String) -> Unit, onError: (String) -> Unit) -> Unit)? = null

    actual fun launchOAuthFlow(
        onSuccess: (email: String) -> Unit,
        onError: (errorMessage: String) -> Unit
    ) {
        val signIn = handler
        if (signIn != null) {
            signIn(onSuccess, onError)
        } else {
            onError("Google Drive sign-in is not initialized yet. Please try again.")
        }
    }
}
