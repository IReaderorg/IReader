package ireader.data.di

import io.mockk.mockk
import ireader.core.http.HttpClients
import ireader.core.io.FakeFileSystem
import ireader.core.io.FileSystem
import ireader.core.prefs.PreferenceStore
import ireader.data.catalog.PiperVoiceCatalogFetcher
import ireader.data.translate.InMemoryPreferenceStore
import ireader.domain.community.CommunityPreferences
import ireader.domain.community.CommunityRepository
import ireader.domain.community.cloudflare.AutoShareTranslationUseCase
import ireader.domain.community.cloudflare.CommunityTranslationRepository
import ireader.domain.data.repository.BookRepository
import ireader.domain.data.repository.ChapterRepository
import ireader.domain.epub.RemoteBytesFetcher
import ireader.domain.preferences.prefs.ReaderPreferences
import ireader.domain.preferences.prefs.SupabasePreferences
import ireader.domain.services.tts_service.PiperVoicesJsonFetcher
import ireader.domain.usecases.fonts.GoogleFontsDownloader
import ireader.domain.usecases.fonts.RemoteFontCatalog
import ireader.domain.usecases.opds.OpdsLibrary
import ireader.domain.usecases.translate.TranslationEngineProvider
import ireader.domain.usersource.catalog.UserSourceCatalogLoader
import ireader.domain.usersource.importer.ImportChapterRange
import ireader.domain.usersource.repository.UserSourceRepository
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Verifies that Koin bindings for all `:domain` interfaces implemented in `:data`
 * resolve cleanly without runtime `NoDefinitionFoundException`.
 */
class DataDiWiringTest {

    @Test
    fun `all decoupled domain-to-data Koin bindings resolve cleanly`() {
        val prefStore = InMemoryPreferenceStore()
        val testSupportModule = module {
            single<PreferenceStore> { prefStore }
            single<HttpClients> { HttpClients(prefStore) }
            single<FileSystem> { FakeFileSystem() }
            single { CommunityPreferences(prefStore) }
            single { SupabasePreferences(prefStore) }
            single { ReaderPreferences(prefStore) }
            single<BookRepository> { mockk(relaxed = true) }
            single<ChapterRepository> { mockk(relaxed = true) }
            single<UserSourceRepository> { mockk(relaxed = true) }
        }

        val app = koinApplication {
            allowOverride(true)
            modules(
                repositoryInjectModule,
                testSupportModule,
            )
        }

        try {
            val koin = app.koin
            assertNotNull(koin.get<ireader.domain.http.DomainHttpClient>())
            assertNotNull(koin.get<CommunityRepository>())
            assertNotNull(koin.get<CommunityTranslationRepository>())
            assertNotNull(koin.get<AutoShareTranslationUseCase>())
            assertNotNull(koin.get<PiperVoiceCatalogFetcher>())
            assertNotNull(koin.get<OpdsLibrary>())
            assertNotNull(koin.get<RemoteFontCatalog>())
            assertNotNull(koin.get<RemoteBytesFetcher>())
            assertNotNull(koin.get<PiperVoicesJsonFetcher>())
            assertNotNull(koin.get<UserSourceCatalogLoader>())
            assertNotNull(koin.get<ImportChapterRange>())
            assertNotNull(koin.get<GoogleFontsDownloader>())

            val provider = koin.get<TranslationEngineProvider>()
            val engines = provider.createEngines()
            assertTrue(engines.size >= 8, "Expected all 8 remote Ktor translation engines, got ${engines.size}")
        } finally {
            app.close()
        }
    }
}
