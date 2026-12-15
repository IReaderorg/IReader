package ireader.presentation.ui.home.sources.migration

import ireader.domain.models.entities.CatalogLocal
import ireader.domain.models.migration.MigrationMatch

// User-defined catalogs can keep their own ID even when their source is unavailable.
internal fun List<CatalogLocal>.distinctMigrationSources(): List<CatalogLocal> =
    filterNot { it.source == null && it.sourceId == -1L }.distinctBy { it.sourceId }

// Search results have no database ID yet, and a source may return the same URL twice.
internal fun migrationMatchKey(index: Int, match: MigrationMatch): String =
    "${match.novel.sourceId}:${match.novel.key}:$index"
