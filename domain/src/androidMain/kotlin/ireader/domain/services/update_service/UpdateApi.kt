package ireader.domain.services.update_service

import ireader.domain.models.update_service_models.Release

/**
 * Pure domain contract for fetching the latest application release metadata.
 * Ktor implementation lives in `:data` (`ireader.data.update.UpdateApiImpl`).
 */
interface UpdateApi {
    suspend fun checkRelease(): Release
}
