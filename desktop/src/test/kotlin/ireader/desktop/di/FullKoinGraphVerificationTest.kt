package ireader.desktop.di

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import ir.kazemcodes.infinityreader.Database
import ireader.core.http.HttpClients
import ireader.data.di.DataModule
import ireader.data.di.dataPlatformModule
import ireader.data.di.remoteModule
import ireader.data.di.remotePlatformModule
import ireader.data.di.repositoryInjectModule
import ireader.data.di.reviewModule
import ireader.domain.catalogs.CatalogStore
import ireader.domain.data.repository.BookRepository
import ireader.domain.data.repository.ChapterRepository
import ireader.domain.data.repository.HistoryRepository
import ireader.domain.di.CatalogModule
import ireader.domain.di.DomainModule
import ireader.domain.di.DomainServices
import ireader.domain.di.PluginModule
import ireader.domain.di.ServiceModule
import ireader.domain.di.UseCasesInject
import ireader.domain.di.localModule
import ireader.domain.di.platformServiceModule
import ireader.domain.di.preferencesInjectModule
import ireader.domain.di.repositoryUseCaseModule
import ireader.domain.di.useCaseModule
import ireader.domain.http.DomainHttpClient
import ireader.domain.preferences.prefs.AppPreferences
import ireader.domain.preferences.prefs.ReaderPreferences
import ireader.domain.preferences.prefs.UiPreferences
import ireader.presentation.core.di.PresentationModules
import ireader.presentation.core.di.presentationPlatformModule
import ireader.presentation.ui.home.history.viewmodel.HistoryViewModel
import ireader.presentation.ui.home.library.viewmodel.LibraryViewModel
import ireader.presentation.ui.home.updates.viewmodel.UpdatesViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.runBlocking
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Full-graph Koin DI verification across `:data`, `:domain`, `:presentation`, and `:desktop`.
 * Uses an in-memory SQLite driver override so tests never touch user disk state.
 */
class FullKoinGraphVerificationTest {

    @Test
    fun `full production Koin graph resolves core data domain and presentation bindings`() {
        val inMemoryDriver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also {
            Database.Schema.create(it)
        }
        val testOverrides = module {
            single<SqlDriver> { inMemoryDriver }
        }

        stopKoin()
        val app = startKoin {
            allowOverride(true)
            modules(
                localModule,
                dataPlatformModule,
                CatalogModule,
                DataModule,
                preferencesInjectModule,
                repositoryInjectModule,
                remotePlatformModule,
                remoteModule,
                reviewModule,
                platformServiceModule,
                DomainModule,
                ServiceModule,
                useCaseModule,
                repositoryUseCaseModule,
                UseCasesInject,
                PresentationModules,
                DomainServices,
                PluginModule,
                presentationPlatformModule,
                DesktopDI,
                testOverrides,
            )
        }

        val screenJobs = mutableListOf<Job>()
        try {
            val koin = app.koin

            // Core / Data layer
            assertNotNull(koin.get<ireader.core.util.DispatcherProvider>())
            assertNotNull(koin.get<HttpClients>())
            assertNotNull(koin.get<DomainHttpClient>())
            assertNotNull(koin.get<BookRepository>())
            assertNotNull(koin.get<ChapterRepository>())
            assertNotNull(koin.get<HistoryRepository>())

            // Domain layer
            assertNotNull(koin.get<AppPreferences>())
            assertNotNull(koin.get<UiPreferences>())
            assertNotNull(koin.get<ReaderPreferences>())
            assertNotNull(koin.get<CatalogStore>())

            // Presentation ViewModels (full multi-layer dependency chain)
            screenJobs += koin.get<LibraryViewModel>().scope.coroutineContext.job
            screenJobs += koin.get<HistoryViewModel>().scope.coroutineContext.job
            screenJobs += koin.get<UpdatesViewModel>().scope.coroutineContext.job
        } finally {
            // Resolving directly from Koin leaves these scopes without a ViewModelStore owner.
            screenJobs.forEach { it.cancel() }
            runBlocking { screenJobs.joinAll() }
            stopKoin()
            inMemoryDriver.close()
        }
        assertTrue(screenJobs.all { it.isCompleted }, "Screen work outlived the in-memory database")
    }
}
