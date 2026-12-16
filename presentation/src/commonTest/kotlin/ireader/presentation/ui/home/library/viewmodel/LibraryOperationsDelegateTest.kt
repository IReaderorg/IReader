package ireader.presentation.ui.home.library.viewmodel

import ireader.domain.models.common.Uri
import ireader.domain.services.library.LibraryCommand
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryOperationsDelegateTest {

    @Test
    fun `updateLibrary and importEpubFiles manage loading state and invoke callbacks`() = runTest {
        val uiState = MutableStateFlow(LibraryUiState())
        val commands = mutableListOf<LibraryCommand>()
        var forceUpdated: Boolean? = null
        val importedUris = mutableListOf<Uri>()
        val copiedTitles = mutableListOf<String>()

        val delegate = LibraryOperationsDelegate(
            scope = this,
            uiState = uiState,
            booksProvider = { emptyList() },
            dispatchLibraryCommand = { commands.add(it) },
            startLibraryUpdateAction = { force -> forceUpdated = force },
            syncLibraryAction = null,
            parseEpubAction = { importedUris.addAll(it) },
            parsePdfAction = {},
            markAsReadAction = {},
            markAsUnreadAction = {},
            queueBooksDownloadAction = {},
            downloadUnreadChaptersAction = {},
            copyTextAction = { copiedTitles.add(it) },
            onResetAllPagination = {},
            onRefreshCurrentCategory = {},
        )

        assertNull(delegate.openRandomEntry())

        delegate.updateAllBooks()
        advanceUntilIdle()
        assertEquals(true, forceUpdated)
        assertFalse(uiState.value.isUpdatingLibrary)

        delegate.setShowImportEpubDialog(true)
        assertTrue(uiState.value.showImportEpubDialog)
        delegate.importEpubFiles(listOf("file:///a.epub"))
        advanceUntilIdle()
        assertEquals(1, importedUris.size)
        assertFalse(uiState.value.showImportEpubDialog)
        assertFalse(uiState.value.epubImportState.showProgress)

        delegate.copyBookTitle("My Novel")
        advanceUntilIdle()
        assertEquals(listOf("My Novel"), copiedTitles)
    }
}
