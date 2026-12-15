package ireader.data.di

import ireader.data.backup.GoogleDriveAuthenticator
import ireader.domain.services.backup.googledrive.AndroidGoogleDriveSignInBridge
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Android-specific backup dependencies
 */
actual val backupPlatformModule: Module = module {
    // The app flavor supplies the sign-in bridge used by both backup services and the UI.
    single<GoogleDriveAuthenticator> { get<AndroidGoogleDriveSignInBridge>() }
}
