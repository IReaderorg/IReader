package ireader.data.di

import app.cash.sqldelight.db.SqlDriver
import ireader.core.db.Transactions
import ireader.core.http.cloudflare.CloudflareBypassPluginManager
import ireader.core.http.cloudflare.FlareSolverrProvider
import ireader.core.http.cloudflare.initializeCloudflareBypass
import ireader.core.prefs.PreferenceStore
import ireader.core.prefs.PreferenceStoreFactory
import org.koin.core.qualifier.named
import ireader.data.catalog.impl.DesktopCatalogInstallationChanges
import ireader.data.catalog.impl.DesktopCatalogInstaller
import ireader.data.catalog.impl.DesktopCatalogLoader
import ireader.data.catalog.impl.DesktopInstallCatalog
import ireader.data.catalog.impl.DesktopUninstallCatalogs
import ireader.data.core.DatabaseDriverFactory
import ireader.data.core.DatabaseHandler
import ireader.data.core.DatabaseTransactions
import ireader.data.core.JvmDatabaseHandler
import ireader.data.monitoring.DesktopMemoryTracker
import ireader.data.repository.NotificationRepositoryImpl
import ireader.data.security.BiometricAuthenticator
import ireader.data.security.BiometricAuthenticatorImpl
import ireader.domain.catalogs.interactor.InstallCatalog
import ireader.domain.catalogs.interactor.UninstallCatalogs
import ireader.domain.catalogs.service.CatalogInstallationChanges
import ireader.domain.catalogs.service.CatalogInstaller
import ireader.domain.catalogs.service.CatalogLoader
import ireader.domain.data.repository.NotificationRepository
import ireader.domain.monitoring.MemoryTracker
import org.koin.core.module.Module
import org.koin.dsl.module

actual val dataPlatformModule: Module = module {
    single<DatabaseHandler> { JvmDatabaseHandler(get(),get(), preferencesHelper = get(),) }
    single<SqlDriver> { DatabaseDriverFactory().create() }
    single<Transactions> { DatabaseTransactions(get()) }
    
    // Database optimizations - provides caching, batch operations, and performance monitoring
    single<ireader.data.core.DatabaseOptimizations> { ireader.data.core.DatabaseOptimizations(get()) }
    
    // Database preloader - warms up cache during app startup
    single<ireader.data.core.DatabasePreloader> { ireader.data.core.DatabasePreloader(get(), get(), get()) }
    single<CatalogLoader> { DesktopCatalogLoader(get(), get(), get(), getOrNull()) }
    single<DesktopCatalogInstallationChanges> { DesktopCatalogInstallationChanges() }
    single<CatalogInstallationChanges> { DesktopCatalogInstallationChanges() }
    single<InstallCatalog> { DesktopInstallCatalog(get()) }
    single<CatalogInstaller> { DesktopCatalogInstaller(get(),get(),get()) }
    single<DesktopCatalogInstaller> { DesktopCatalogInstaller(get(),get(),get()) }
    single<UninstallCatalogs> { DesktopUninstallCatalogs(get()) }
    single<PreferenceStoreFactory> { PreferenceStoreFactory() }
    single<BiometricAuthenticator> { BiometricAuthenticatorImpl() }
    single<MemoryTracker> { DesktopMemoryTracker() }
    single<NotificationRepository> { NotificationRepositoryImpl() }
    single<ireader.domain.usecases.fonts.GoogleFontsDownloader> { ireader.data.fonts.GoogleFontsDownloaderImpl(get()) }

    // Basic HTTP client for FlareSolverr (without Cloudflare interceptor to avoid circular dependency)
    single<io.ktor.client.HttpClient>(named("flareSolverrClient")) {
        io.ktor.client.HttpClient(io.ktor.client.engine.okhttp.OkHttp) {
            install(io.ktor.client.plugins.UserAgent) {
                agent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
            }
            install(io.ktor.client.plugins.HttpTimeout) {
                requestTimeoutMillis = 120_000
                connectTimeoutMillis = 10_000
                socketTimeoutMillis = 120_000
            }
            engine {
                config {
                    connectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
                    readTimeout(120, java.util.concurrent.TimeUnit.SECONDS)
                    writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                    retryOnConnectionFailure(true)
                }
            }
        }
    }

    // CloudflareBypassPluginManager with built-in FlareSolverr provider registered on creation
    single<CloudflareBypassPluginManager> {
        val manager = CloudflareBypassPluginManager()
        val httpClient: io.ktor.client.HttpClient = get(named("flareSolverrClient"))
        val preferenceStore: PreferenceStore = get()
        val urlPref = preferenceStore.getString("flaresolverr_url", "http://127.0.0.1:8191/v1")
        val autoStarter = ireader.core.http.cloudflare.DesktopFlareSolverrAutoStarter()
        val provider = FlareSolverrProvider(
            httpClient = httpClient,
            getServerUrl = { urlPref.get() },
            autoStarter = autoStarter,
        )
        initializeCloudflareBypass(manager, provider)
        manager
    }
}
