package ireader.domain.usersource.catalog

import ireader.domain.models.entities.UserSourceCatalog
import kotlinx.coroutines.flow.Flow

/**
 * Pure domain contract for loading user-defined sources as catalogs for CatalogStore.
 * Ktor-backed implementation lives in `:data` (`ireader.data.usersource.UserSourceCatalogLoaderImpl`).
 */
interface UserSourceCatalogLoader {
    suspend fun getEnabledCatalogs(): List<UserSourceCatalog>
    suspend fun getAllCatalogs(): List<UserSourceCatalog>
    fun getCatalogsFlow(): Flow<List<UserSourceCatalog>>
    suspend fun getCatalogById(sourceId: Long): UserSourceCatalog?
    suspend fun getCatalogByUrl(sourceUrl: String): UserSourceCatalog?
}
