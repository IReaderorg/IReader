package org.ireader.app.backup

import android.app.Activity
import android.content.Intent
import ireader.domain.services.backup.googledrive.AndroidGoogleDriveSignInBridge
import org.koin.dsl.module

internal val googleDriveModule = module {
    single<AndroidGoogleDriveSignInBridge> { UnavailableGoogleDrive }
}

private object UnavailableGoogleDrive : AndroidGoogleDriveSignInBridge {
    private fun unavailable() = Result.failure<Nothing>(
        UnsupportedOperationException("Google Drive sign-in requires Google Play Services.")
    )

    override fun isInitialized() = false
    override fun startSignIn(activity: Activity, requestCode: Int) = Unit
    override suspend fun handleSignInResult(data: Intent?) = unavailable()
    override suspend fun authenticate() = unavailable()
    override suspend fun refreshToken() = unavailable()
    override suspend fun getAccessToken(): String? = null
    override suspend fun isAuthenticated() = false
    override suspend fun disconnect() = Unit
}
