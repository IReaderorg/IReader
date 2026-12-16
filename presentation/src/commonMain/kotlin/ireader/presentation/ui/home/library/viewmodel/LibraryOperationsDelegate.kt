package ireader.presentation.ui.home.library.viewmodel

import ireader.core.log.Log
import ireader.domain.models.common.Uri
import ireader.domain.models.entities.LibraryBook
import ireader.domain.services.library.LibraryCommand
import ireader.domain.di.getPlatformType
import ireader.domain.services.platform.PlatformType
import ireader.domain.usecases.opds.OpdsAction
import ireader.domain.usecases.opds.OpdsEntry
import ireader.domain.usecases.opds.OpdsLibrary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Delegate encapsulating batch library operations, EPUB/PDF import & export,
 * library refresh/sync, and clipboard helpers for [LibraryViewModel].
 */
class LibraryOperationsDelegate(
    private val scope: CoroutineScope,
    private val uiState: MutableStateFlow<LibraryUiState>,
    private val booksProvider: () -> List<LibraryBook>,
    private val dispatchLibraryCommand: (LibraryCommand) -> Unit,
    private val startLibraryUpdateAction: suspend (forceUpdate: Boolean) -> Unit,
    private val syncLibraryAction: (suspend () -> Unit)?,
    private val parseEpubAction: suspend (List<Uri>) -> Unit,
    private val parsePdfAction: suspend (List<Uri>) -> Unit,
    private val markAsReadAction: suspend (List<Long>) -> Unit,
    private val markAsUnreadAction: suspend (List<Long>) -> Unit,
    private val queueBooksDownloadAction: suspend (List<Long>) -> Unit,
    private val downloadUnreadChaptersAction: suspend (List<Long>) -> Unit,
    private val copyTextAction: suspend (String) -> Unit,
    private val onResetAllPagination: () -> Unit,
    private val onRefreshCurrentCategory: () -> Unit,
) {
    fun refreshUpdate() {
        dispatchLibraryCommand(LibraryCommand.RefreshLibrary)
        onResetAllPagination()
    }

    fun updateLibrary() {
        scope.launch {
            uiState.update { it.copy(isUpdatingLibrary = true) }
            try {
                startLibraryUpdateAction(false)
            } finally {
                uiState.update { it.copy(isUpdatingLibrary = false) }
            }
        }
    }

    fun updateAllBooks() {
        scope.launch {
            uiState.update { it.copy(isUpdatingLibrary = true) }
            try {
                startLibraryUpdateAction(true)
            } finally {
                uiState.update { it.copy(isUpdatingLibrary = false) }
            }
        }
    }

    fun syncWithRemote() {
        scope.launch { syncLibraryAction?.invoke() }
    }

    fun openRandomEntry(): Long? {
        val booksList = booksProvider()
        return if (booksList.isNotEmpty()) booksList.random().id else null
    }

    internal suspend fun importCatalogBook(library: OpdsLibrary, entry: OpdsEntry) {
        library.download(entry) { file ->
            val uri = Uri.parse(if (getPlatformType() == PlatformType.ANDROID) "file://${file.path}" else file.path)
            when (entry.action) {
                OpdsAction.EPUB -> parseEpubAction(listOf(uri))
                OpdsAction.PDF -> parsePdfAction(listOf(uri))
                OpdsAction.BROWSE -> error("Expected a book")
            }
        }
        onRefreshCurrentCategory()
    }

    fun setShowImportEpubDialog(show: Boolean) {
        uiState.update { it.copy(showImportEpubDialog = show) }
    }

    fun importEpubFiles(uris: List<String>) {
        scope.launch {
            uiState.update {
                it.copy(
                    epubImportState = it.epubImportState.copy(
                        showProgress = true,
                        selectedUris = uris,
                    ),
                )
            }
            try {
                parseEpubAction(uris.map { Uri.parse(it) })
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error(e, "Failed to import EPUB files")
            } finally {
                uiState.update {
                    it.copy(
                        epubImportState = it.epubImportState.copy(showProgress = false),
                        showImportEpubDialog = false,
                    )
                }
            }
        }
    }

    fun setShowImportPdfDialog(show: Boolean) {
        uiState.update { it.copy(showImportPdfDialog = show) }
    }

    fun importPdfFiles(uris: List<String>) {
        scope.launch {
            uiState.update {
                it.copy(
                    epubImportState = it.epubImportState.copy(
                        showProgress = true,
                        selectedUris = uris,
                    ),
                )
            }
            try {
                parsePdfAction(uris.map { Uri.parse(it) })
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error(e, "Failed to import PDF files")
            } finally {
                uiState.update {
                    it.copy(
                        epubImportState = it.epubImportState.copy(showProgress = false),
                        showImportPdfDialog = false,
                    )
                }
            }
        }
    }

    fun markAsReadWithUndo(bookIds: List<Long>) {
        scope.launch { markAsReadAction(bookIds) }
    }

    fun markAsUnreadWithUndo(bookIds: List<Long>) {
        scope.launch { markAsUnreadAction(bookIds) }
    }

    fun downloadChapters(bookIds: List<Long>) {
        scope.launch { queueBooksDownloadAction(bookIds) }
    }

    fun downloadUnreadChapters(bookIds: List<Long>) {
        scope.launch { downloadUnreadChaptersAction(bookIds) }
    }

    fun copyBookTitle(title: String) {
        scope.launch { copyTextAction(title) }
    }

    fun exportBookAsEpub(@Suppress("UnusedParameter") bookId: Long) {
        scope.launch {
            uiState.update { it.copy(epubExportState = it.epubExportState.copy(showProgress = true)) }
            uiState.update { it.copy(epubExportState = it.epubExportState.copy(showProgress = false)) }
        }
    }
}
