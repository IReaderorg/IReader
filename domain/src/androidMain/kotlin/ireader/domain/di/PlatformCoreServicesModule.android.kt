package ireader.domain.di

import ireader.domain.services.common.AndroidBackgroundTaskService
import ireader.domain.services.common.AndroidBackupService
import ireader.domain.services.common.AndroidCacheService
import ireader.domain.services.common.AndroidDownloadService
import ireader.domain.services.common.AndroidExtensionService
import ireader.domain.services.common.AndroidFileService
import ireader.domain.services.common.AndroidLibraryUpdateService
import ireader.domain.services.common.AndroidNotificationService
import ireader.domain.services.common.AndroidSyncService
import ireader.domain.services.common.AndroidTTSService
import ireader.domain.services.common.AndroidTranslationService
import ireader.domain.services.common.BackgroundTaskService
import ireader.domain.services.common.BackupService
import ireader.domain.services.common.CacheService
import ireader.domain.services.common.DownloadService
import ireader.domain.services.common.ExtensionService
import ireader.domain.services.common.FileService
import ireader.domain.services.common.LibraryUpdateService
import ireader.domain.services.common.NotificationService
import ireader.domain.services.common.SyncService
import ireader.domain.services.common.TTSService
import ireader.domain.services.common.TranslationService
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformCoreServicesModule: Module = module {
    single<BackgroundTaskService> { AndroidBackgroundTaskService(androidContext()) }
    single<DownloadService> {
        AndroidDownloadService(
            context = androidContext(),
            downloadServiceState = get(),
            bookRepository = get(),
            chapterRepository = get(),
            downloadRepository = get(),
            dispatchers = get(),
        )
    }
    single<FileService> { AndroidFileService(androidContext()) }
    single<NotificationService> { AndroidNotificationService(androidContext()) }
    single<LibraryUpdateService> { AndroidLibraryUpdateService(androidContext()) }
    single<ExtensionService> { AndroidExtensionService(androidContext()) }
    single<BackupService> { AndroidBackupService(androidContext()) }
    single<CacheService> { AndroidCacheService(androidContext()) }
    single<TTSService> { AndroidTTSService(androidContext()) }
    single<SyncService> { AndroidSyncService(androidContext()) }
    single<TranslationService> {
        AndroidTranslationService(
            context = androidContext(),
            translationServiceImpl = get(),
            dispatchers = get(),
        )
    }
}
