package ireader.domain.di

import ireader.domain.usersource.interactor.*
import org.koin.dsl.module

/**
 * Koin module for pure domain User Source use cases.
 * Repository, UserSourceCatalogLoader, and ImportChapterRange implementations are registered in `:data`.
 */
val userSourceModule = module {
    factory { GetUserSources(get()) }
    factory { GetUserSource(get()) }
    factory { SaveUserSource(get()) }
    factory { DeleteUserSource(get()) }
    factory { ToggleUserSourceEnabled(get()) }
    factory { ImportExportUserSources(get()) }
    factory { ValidateUserSource() }
}
