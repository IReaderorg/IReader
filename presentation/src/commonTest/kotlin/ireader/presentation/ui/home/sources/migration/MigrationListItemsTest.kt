package ireader.presentation.ui.home.sources.migration

import ireader.core.source.LocalSource
import ireader.domain.models.entities.BookItem
import ireader.domain.models.entities.CatalogBundled
import ireader.domain.models.entities.UserSourceCatalog
import ireader.domain.models.migration.MigrationMatch
import ireader.domain.usersource.model.UserSource
import kotlin.test.Test
import kotlin.test.assertEquals

class MigrationListItemsTest {
    @Test
    fun migrationSourcesSkipMissingIdsAndKeepTheFirstCatalogPerId() {
        val pinned = CatalogBundled(LocalSource(), isPinned = true)
        val custom = UserSourceCatalog("Custom", 42L, null, UserSource())
        val catalogs = listOf(
            pinned,
            CatalogBundled(null, name = "Missing A"),
            custom,
            CatalogBundled(null, name = "Missing B"),
            CatalogBundled(LocalSource()),
        )

        assertEquals(listOf(pinned, custom), catalogs.distinctMigrationSources())
    }

    @Test
    fun unsavedMatchesHaveUniqueKeysEvenWhenTheSourceRepeatsAResult() {
        val matches = listOf("/book/one", "/book/two", "/book/one").map { key ->
            MigrationMatch(
                novel = BookItem(sourceId = 42L, title = "Novel", key = key),
                confidenceScore = 1f,
                matchReason = "Same title",
            )
        }

        val keys = matches.mapIndexed(::migrationMatchKey)
        assertEquals(matches.size, keys.distinct().size)
    }
}
