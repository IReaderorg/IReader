package ireader.data.usersource

import io.ktor.client.HttpClient
import ireader.domain.models.entities.UserSourceCatalog
import ireader.domain.usersource.catalog.UserSourceCatalogLoader
import ireader.domain.usersource.repository.UserSourceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Data-layer implementation of [UserSourceCatalogLoader] backed by [UserSourceCatalogSource] and Ktor.
 */
class UserSourceCatalogLoaderImpl(
    private val userSourceRepository: UserSourceRepository,
    private val httpClient: HttpClient
) : UserSourceCatalogLoader {

    override suspend fun getEnabledCatalogs(): List<UserSourceCatalog> {
        return userSourceRepository.getEnabled().map { userSource ->
            val catalogSource = UserSourceCatalogSource(userSource, httpClient)
            UserSourceCatalog(
                name = catalogSource.name,
                sourceId = catalogSource.id,
                source = catalogSource,
                userSource = userSource
            )
        }
    }

    override suspend fun getAllCatalogs(): List<UserSourceCatalog> {
        return userSourceRepository.getAll().map { userSource ->
            val catalogSource = UserSourceCatalogSource(userSource, httpClient)
            UserSourceCatalog(
                name = catalogSource.name,
                sourceId = catalogSource.id,
                source = catalogSource,
                userSource = userSource
            )
        }
    }

    override fun getCatalogsFlow(): Flow<List<UserSourceCatalog>> {
        return userSourceRepository.getAllAsFlow().map { userSources ->
            userSources.map { userSource ->
                val catalogSource = UserSourceCatalogSource(userSource, httpClient)
                UserSourceCatalog(
                    name = catalogSource.name,
                    sourceId = catalogSource.id,
                    source = catalogSource,
                    userSource = userSource
                )
            }
        }
    }

    override suspend fun getCatalogById(sourceId: Long): UserSourceCatalog? {
        val userSource = userSourceRepository.getById(sourceId) ?: return null
        val catalogSource = UserSourceCatalogSource(userSource, httpClient)
        return UserSourceCatalog(
            name = catalogSource.name,
            sourceId = catalogSource.id,
            source = catalogSource,
            userSource = userSource
        )
    }

    override suspend fun getCatalogByUrl(sourceUrl: String): UserSourceCatalog? {
        val userSource = userSourceRepository.getByUrl(sourceUrl) ?: return null
        val catalogSource = UserSourceCatalogSource(userSource, httpClient)
        return UserSourceCatalog(
            name = catalogSource.name,
            sourceId = catalogSource.id,
            source = catalogSource,
            userSource = userSource
        )
    }
}
