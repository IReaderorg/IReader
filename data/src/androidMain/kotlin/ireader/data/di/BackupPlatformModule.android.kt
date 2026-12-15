package ireader.data.di

import ireader.data.backup.GoogleDriveAuthenticator
import ireader.data.backup.GoogleDriveAuthenticatorAndroid
import ireader.data.backup.GoogleDriveConfig
import ireader.domain.services.backup.googledrive.AndroidGoogleDriveSignInBridge
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Android-specific backup dependencies
 */
actual val backupPlatformModule: Module = module {
    single<GoogleDriveAuthenticator> {
        GoogleDriveAuthenticatorAndroid().apply {
            val clientId = GoogleDriveConfig.clientId ?: ""
            initialize(androidContext(), clientId)
        }
    }
    
    // Provide both concrete type and domain bridge interface for Activity-based auth flow
    single<GoogleDriveAuthenticatorAndroid> {
        get<GoogleDriveAuthenticator>() as GoogleDriveAuthenticatorAndroid
    }
    single<AndroidGoogleDriveSignInBridge> {
        get<GoogleDriveAuthenticator>() as GoogleDriveAuthenticatorAndroid
    }
}
