package ireader.domain.di

import ireader.domain.services.common.BackgroundTaskService
import ireader.domain.services.common.BackupService
import ireader.domain.services.common.CacheService
import ireader.domain.services.common.DownloadService
import ireader.domain.services.common.ExtensionService
import ireader.domain.services.common.FileService
import ireader.domain.services.common.LibraryUpdateService
import ireader.domain.services.common.NotificationService
import ireader.domain.services.common.ServiceFactory
import ireader.domain.services.common.SyncService
import ireader.domain.services.common.TTSService
import ireader.domain.services.common.TranslationService
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformCoreServicesModule: Module = module {
    single<BackgroundTaskService> { ServiceFactory.createBackgroundTaskService() }
    single<DownloadService> { ServiceFactory.createDownloadService() }
    single<FileService> { ServiceFactory.createFileService() }
    single<NotificationService> { ServiceFactory.createNotificationService() }
    single<LibraryUpdateService> { ServiceFactory.createLibraryUpdateService() }
    single<ExtensionService> { ServiceFactory.createExtensionService() }
    single<BackupService> { ServiceFactory.createBackupService() }
    single<CacheService> { ServiceFactory.createCacheService() }
    single<TTSService> { ServiceFactory.createTTSService() }
    single<SyncService> { ServiceFactory.createSyncService() }
    single<TranslationService> { ServiceFactory.createTranslationService() }
}
