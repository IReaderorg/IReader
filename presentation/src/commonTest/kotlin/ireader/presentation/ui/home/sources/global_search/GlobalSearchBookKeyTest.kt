package ireader.presentation.ui.home.sources.global_search

import ireader.domain.models.entities.Book
import kotlin.test.Test
import kotlin.test.assertEquals

class GlobalSearchBookKeyTest {
    @Test
    fun repeatedSourceKeysKeepEverySearchResultAddressable() {
        val books = listOf("-1", "-1", "/book/a", "/book/a").mapIndexed { index, key ->
            Book(sourceId = 42L, title = "Result $index", key = key)
        }

        val keys = books.mapIndexed(::globalSearchBookKey)

        assertEquals(books.size, keys.distinct().size)
    }
}
