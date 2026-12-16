package ireader.domain.di

import ireader.core.util.DefaultDispatcherProvider
import ireader.core.util.DispatcherProvider
import ireader.domain.services.ChapterCacheService
import ireader.domain.services.ChapterCacheServiceImpl
import ireader.domain.services.SourceHealthChecker
import ireader.domain.services.SourceHealthCheckerImpl
import ireader.domain.services.translationService.TranslationServiceImpl
import ireader.domain.services.translationService.TranslationStateHolder
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Platform-specific core service bindings (DownloadService, TranslationService, etc.)
 * wired with constructor injection instead of Service Locator.
 */
expect val platformCoreServicesModule: Module

/**
 * Koin module for platform-agnostic services.
 *
 * Note: Services are created without immediate initialization to avoid blocking.
 * Each service implements lazy initialization on first use.
 */
val ServiceModule = module {
    single<DispatcherProvider> { DefaultDispatcherProvider }

    includes(platformCoreServicesModule)

    // Translation Service - shared state holder and implementation
    single<TranslationStateHolder> { TranslationStateHolder() }

    // TranslationServiceImpl is the core implementation (used internally by platform services)
    single {
        TranslationServiceImpl(
            chapterRepository = get(),
            bookRepository = get(),
            translationEnginesManager = get(),
            saveTranslatedChapter = get(),
            getTranslatedChapter = get(),
            translationPreferences = get(),
            readerPreferences = get(),
            remoteUseCases = get(),
            getLocalCatalog = get(),
            localCatalogSource = getOrNull(),
            stateHolder = get(),
            autoShareTranslationUseCase = getOrNull(),
            communityPreferences = getOrNull(),
            localizeHelper = get(),
            translationQueueManager = get()
        )
    }

    single<ChapterCacheService> {
        ChapterCacheServiceImpl(
            maxCapacity = 5,
            maxMemoryMB = 50
        )
    }

    single<SourceHealthChecker> {
        SourceHealthCheckerImpl(
            catalogStore = get()
        )
    }
}
