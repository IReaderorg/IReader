package ireader.domain.di

import ireader.domain.services.common.BackgroundTaskService
import ireader.domain.services.common.BackupService
import ireader.domain.services.common.CacheService
import ireader.domain.services.common.DesktopBackgroundTaskService
import ireader.domain.services.common.DesktopBackupService
import ireader.domain.services.common.DesktopCacheService
import ireader.domain.services.common.DesktopDownloadService
import ireader.domain.services.common.DesktopExtensionService
import ireader.domain.services.common.DesktopFileService
import ireader.domain.services.common.DesktopLibraryUpdateService
import ireader.domain.services.common.DesktopNotificationService
import ireader.domain.services.common.DesktopSyncService
import ireader.domain.services.common.DesktopTTSService
import ireader.domain.services.common.DesktopTranslationService
import ireader.domain.services.common.DownloadService
import ireader.domain.services.common.ExtensionService
import ireader.domain.services.common.FileService
import ireader.domain.services.common.LibraryUpdateService
import ireader.domain.services.common.NotificationService
import ireader.domain.services.common.SyncService
import ireader.domain.services.common.TTSService
import ireader.domain.services.common.TranslationService
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformCoreServicesModule: Module = module {
    single<BackgroundTaskService> { DesktopBackgroundTaskService() }
    single<DownloadService> {
        DesktopDownloadService(
            downloadManager = get(),
            downloadServiceState = get(),
            startDownloadServicesUseCaseProvider = { get() },
            bookRepository = get(),
            chapterRepository = get(),
            downloadRepository = get(),
            dispatchers = get(),
        )
    }
    single<FileService> { DesktopFileService() }
    single<NotificationService> { DesktopNotificationService() }
    single<LibraryUpdateService> { DesktopLibraryUpdateService() }
    single<ExtensionService> { DesktopExtensionService() }
    single<BackupService> { DesktopBackupService() }
    single<CacheService> { DesktopCacheService() }
    single<TTSService> { DesktopTTSService() }
    single<SyncService> { DesktopSyncService() }
    single<TranslationService> { DesktopTranslationService(translationServiceImpl = get()) }
}
