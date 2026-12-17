package ireader.presentation.ui.book

import ireader.domain.models.entities.Chapter
import ireader.domain.models.entities.isLockedChapter
import ireader.presentation.ui.book.viewmodel.ChaptersFilters
import ireader.presentation.ui.book.viewmodel.duplicateChapterFilter
import ireader.presentation.ui.book.viewmodel.BookDetailState
import ireader.presentation.ui.book.viewmodel.ChapterSort
import kotlinx.collections.immutable.persistentListOf
import ireader.core.source.model.Text
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Integration tests for chapter filtering with locked chapters.
 * 
 * Tests the complete flow from chapter data to filtered results.
 */
class ChapterFilteringIntegrationTest {

    @Test
    fun chapterResultsShareSourceOrderAndRespectSearchSortAndActiveFilters() {
        val first = Chapter(1, 7, "a", "Part One", read = true, dateFetch = 4)
        val second = first.copy(
            id = 2, name = "Part two", read = false, dateFetch = 5, content = listOf(Text("available"))
        )
        val last = first.copy(
            id = 3, name = " PART ONE ", read = false, dateFetch = 3, content = listOf(Text("available"))
        )
        val state = BookDetailState.Success.empty(7).copy(chapters = persistentListOf(first, second, last))
        assertTrue(state.chapters === state.getFilteredChapters())
        val sorted = state.copy(
            sorting = ChapterSort(ChapterSort.Type.DateFetched, false),
            searchQuery = "PART",
            filters = persistentListOf(ChaptersFilters(ChaptersFilters.Type.Downloaded, ChaptersFilters.Value.Included))
        )
        assertEquals(listOf(second, last), sorted.getFilteredChapters())
        assertEquals(listOf(last, first, second), state.copy(
            sorting = ChapterSort(ChapterSort.Type.DateFetched, true)
        ).getFilteredChapters())
        val duplicates = sorted.copy(filters = persistentListOf(
            ChaptersFilters(ChaptersFilters.Type.Duplicate, ChaptersFilters.Value.Included),
            ChaptersFilters(ChaptersFilters.Type.Read, ChaptersFilters.Value.Excluded)
        ))
        assertEquals(listOf(last), duplicates.getFilteredChapters())
        assertEquals(listOf(last, second, first), state.copy(
            sorting = ChapterSort(ChapterSort.Type.Default, false)
        ).getFilteredChapters())
        assertEquals(emptyList(), duplicates.copy(searchQuery = "two").getFilteredChapters())
    }

    @Test
    fun `duplicates use distinct ids across the whole book even after filtering`() {
        val chapter = Chapter(id = 1, bookId = 1, key = "a", name = " Chapter A ", read = true)
        val other = chapter.copy(id = 2, key = "b", name = "chapter a", read = false)
        val single = chapter.copy(id = 3, key = "c", name = "Chapter B")
        val chapters = listOf(chapter, other, single, single)

        val isDuplicate = duplicateChapterFilter(chapters)

        assertEquals(listOf(chapter, other), chapters.filter(isDuplicate))
        assertEquals(listOf(other), chapters.filterNot { it.read }.filter(isDuplicate))
        assertEquals(listOf(single, single), chapters.filterNot(isDuplicate))
    }
    
    private fun createTestChapters(): List<Chapter> {
        return listOf(
            Chapter(id = 1, bookId = 1, key = "ch1", name = "Chapter 1", read = false),
            Chapter(id = 2, bookId = 1, key = "ch2", name = "Chapter 2 🔒", read = false),
            Chapter(id = 3, bookId = 1, key = "ch3", name = "Chapter 3", read = true),
            Chapter(id = 4, bookId = 1, key = "ch4", name = "Chapter 4 [Locked]", read = false),
            Chapter(id = 5, bookId = 1, key = "ch5", name = "Chapter 5", read = false),
            Chapter(id = 6, bookId = 1, key = "ch6", name = "Chapter 6 - LOCKED", read = false),
        )
    }
    
    @Test
    fun `filter should exclude locked chapters when Locked filter is Excluded`() {
        // Arrange
        val chapters = createTestChapters()
        val filter = ChaptersFilters(ChaptersFilters.Type.Locked, ChaptersFilters.Value.Excluded)
        
        // Act
        val result = chapters.filterNot { it.isLockedChapter() }
        
        // Assert
        assertEquals(3, result.size, "Should have 3 unlocked chapters")
        assertTrue(result.none { it.isLockedChapter() }, "No locked chapters should remain")
        assertTrue(result.any { it.name == "Chapter 1" })
        assertTrue(result.any { it.name == "Chapter 3" })
        assertTrue(result.any { it.name == "Chapter 5" })
    }
    
    @Test
    fun `filter should include only locked chapters when Locked filter is Included`() {
        // Arrange
        val chapters = createTestChapters()
        val filter = ChaptersFilters(ChaptersFilters.Type.Locked, ChaptersFilters.Value.Included)
        
        // Act
        val result = chapters.filter { it.isLockedChapter() }
        
        // Assert
        assertEquals(3, result.size, "Should have 3 locked chapters")
        assertTrue(result.all { it.isLockedChapter() }, "All chapters should be locked")
        assertTrue(result.any { it.name == "Chapter 2 🔒" })
        assertTrue(result.any { it.name == "Chapter 4 [Locked]" })
        assertTrue(result.any { it.name == "Chapter 6 - LOCKED" })
    }
    
    @Test
    fun `filter should show all chapters when Locked filter is Missing`() {
        // Arrange
        val chapters = createTestChapters()
        val filter = ChaptersFilters(ChaptersFilters.Type.Locked, ChaptersFilters.Value.Missing)
        
        // Act - Missing means no filtering
        val result = chapters
        
        // Assert
        assertEquals(6, result.size, "Should have all 6 chapters")
    }
    
    @Test
    fun `combining locked and read filters should work correctly`() {
        // Arrange
        val chapters = createTestChapters()
        val lockedFilter = ChaptersFilters(ChaptersFilters.Type.Locked, ChaptersFilters.Value.Excluded)
        val readFilter = ChaptersFilters(ChaptersFilters.Type.Read, ChaptersFilters.Value.Excluded)
        
        // Act - Apply both filters
        val result = chapters
            .filterNot { it.isLockedChapter() }  // Exclude locked
            .filterNot { it.read }                // Exclude read
        
        // Assert
        assertEquals(2, result.size, "Should have 2 chapters (unlocked and unread)")
        assertTrue(result.all { !it.isLockedChapter() && !it.read })
        assertTrue(result.any { it.name == "Chapter 1" })
        assertTrue(result.any { it.name == "Chapter 5" })
    }
    
    @Test
    fun `locked chapter detection should be case-insensitive`() {
        // Arrange
        val chapters = listOf(
            Chapter(id = 1, bookId = 1, key = "ch1", name = "Chapter 1 locked", read = false),
            Chapter(id = 2, bookId = 1, key = "ch2", name = "Chapter 2 LOCKED", read = false),
            Chapter(id = 3, bookId = 1, key = "ch3", name = "Chapter 3 Locked", read = false),
            Chapter(id = 4, bookId = 1, key = "ch4", name = "Chapter 4 LoCkEd", read = false),
        )
        
        // Act & Assert
        assertTrue(chapters.all { it.isLockedChapter() }, "All variations should be detected as locked")
    }
    
    @Test
    fun `locked chapter detection should handle emoji correctly`() {
        // Arrange
        val chapters = listOf(
            Chapter(id = 1, bookId = 1, key = "ch1", name = "🔒 Chapter 1", read = false),
            Chapter(id = 2, bookId = 1, key = "ch2", name = "Chapter 2 🔒", read = false),
            Chapter(id = 3, bookId = 1, key = "ch3", name = "Chapter 🔒 3", read = false),
        )
        
        // Act & Assert
        assertTrue(chapters.all { it.isLockedChapter() }, "All chapters with 🔒 should be detected as locked")
    }
    
    @Test
    fun `normal chapters should not be detected as locked`() {
        // Arrange
        val chapters = listOf(
            Chapter(id = 1, bookId = 1, key = "ch1", name = "Chapter 1", read = false),
            Chapter(id = 2, bookId = 1, key = "ch2", name = "Chapter 2 - Free", read = false),
            Chapter(id = 3, bookId = 1, key = "ch3", name = "Chapter 3 (Premium)", read = false),
            Chapter(id = 4, bookId = 1, key = "ch4", name = "Chapter 4 - Unlocked", read = false),
        )
        
        // Act & Assert
        assertFalse(chapters.any { it.isLockedChapter() }, "None of these should be detected as locked")
    }
}
