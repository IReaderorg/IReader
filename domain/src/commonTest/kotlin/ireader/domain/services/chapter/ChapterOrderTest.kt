package ireader.domain.services.chapter

import ireader.domain.models.entities.Chapter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ChapterOrderTest {
    @Test
    fun sourceOrderAcceptsProgressButRejectsReorderedRows() {
        val first = Chapter(id = 1, bookId = 1, key = "a", name = "A", sourceOrder = 1)
        val second = first.copy(id = 2, sourceOrder = 2)
        val previous = listOf(second, first)
        val updated = first.copy(lastPageRead = 42)
        assertEquals(listOf(second, updated), reuseSourceOrder(previous, listOf(updated, second)))
        assertNull(reuseSourceOrder(previous, listOf(first.copy(sourceOrder = 3), second)))
    }

    @Test
    fun progressReusesNumericOrderWithFreshRowsButRenamesRequireSorting() {
        val ten = Chapter(id = 10, bookId = 1, key = "10", name = "Chapter 10")
        val two = Chapter(id = 2, bookId = 1, key = "2", name = "Chapter 2")
        val sorted = listOf(two, ten)
        val updated = two.copy(lastPageRead = 37, read = true)
        assertEquals(listOf(updated, ten), reuseNumberOrder(sorted, listOf(ten, updated)))
        assertNull(reuseNumberOrder(sorted, listOf(ten, two.copy(name = "Chapter 20"))))
        assertNull(reuseNumberOrder(sorted, listOf(ten)))
    }
}
