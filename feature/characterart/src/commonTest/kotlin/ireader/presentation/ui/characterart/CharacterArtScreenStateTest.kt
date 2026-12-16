package ireader.presentation.ui.characterart

import ireader.domain.models.characterart.ArtStyleFilter
import ireader.domain.models.characterart.CharacterArtSort
import ireader.domain.models.characterart.GalleryViewMode
import ireader.domain.services.characterart.ImageProvider
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CharacterArtScreenStateTest {

    @Test
    fun `default state selects Qwen Fast provider and clean gallery defaults`() {
        val state = CharacterArtScreenState()

        assertEquals(ArtStyleFilter.ALL, state.selectedFilter)
        assertEquals(CharacterArtSort.NEWEST, state.selectedSort)
        assertEquals(GalleryViewMode.GRID, state.viewMode)
        assertEquals(ImageProvider.QWEN_FAST, state.selectedProvider)
        assertTrue(state.availableProviders.isNotEmpty())
        assertTrue(state.hasMorePages)
        assertFalse(state.isLoading)
        assertFalse(state.isGenerating)
        assertNull(state.error)
    }

    @Test
    fun `copy updates filter and search query without mutating unrelated fields`() {
        val updated = CharacterArtScreenState().copy(
            searchQuery = "Klein",
            selectedSort = CharacterArtSort.MOST_LIKED,
            isLoading = true,
        )

        assertEquals("Klein", updated.searchQuery)
        assertEquals(CharacterArtSort.MOST_LIKED, updated.selectedSort)
        assertTrue(updated.isLoading)
        assertEquals(0, updated.currentPage)
    }
}
