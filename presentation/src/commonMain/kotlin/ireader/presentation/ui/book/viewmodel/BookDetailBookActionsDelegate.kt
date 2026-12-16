package ireader.presentation.ui.book.viewmodel

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ireader.core.log.Log
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.CategoryWithCount
import ireader.domain.services.book.BookCommand
import ireader.domain.services.common.ServiceResult
import ireader.domain.utils.extensions.currentTimeToLong
import ireader.domain.utils.extensions.ioDispatcher
import ireader.i18n.UiText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Delegate encapsulating book-level actions for [BookDetailViewModel]:
 * library favorite/categories, archive/unarchive, share/clipboard, and custom cover management.
 */
@Stable
class BookDetailBookActionsDelegate(
    private val scope: CoroutineScope,
    private val applicationScope: CoroutineScope,
    private val bookProvider: () -> Book?,
    private val updateSuccessState: ((BookDetailState.Success) -> BookDetailState.Success) -> Unit,
    private val getAvailableCategoriesAction: suspend () -> List<CategoryWithCount>,
    private val addToLibraryWithCategoriesAction: suspend (Book, Set<Long>) -> Long,
    private val getBookByIdAction: suspend (Long) -> Book?,
    private val syncBookToRemoteAction: (suspend (Book) -> Unit)?,
    private val dispatchBookCommand: (BookCommand) -> Unit,
    private val removeFromLibraryAction: suspend (Book) -> Unit,
    private val updateArchiveStatusAction: suspend (Long, Boolean) -> Unit,
    private val shareTextAction: suspend (String, String) -> ServiceResult<Unit>,
    private val copyTextAction: suspend (String, String) -> ServiceResult<Unit>,
    private val copyImageToCustomCoverAction: suspend (String, Long) -> String?,
    private val updateBookAction: suspend (Book) -> Unit,
    private val onMessage: suspend (String) -> Unit,
    private val onSnackBar: suspend (UiText) -> Unit,
    private val dispatcher: CoroutineDispatcher = ioDispatcher,
) {
    var showImagePickerDialog by mutableStateOf(false)
    var showCategorySelectionDialog by mutableStateOf(false)
    var showCoverPreviewDialog by mutableStateOf(false)

    private val _availableCategories = MutableStateFlow<List<CategoryWithCount>>(emptyList())
    val availableCategories: StateFlow<List<CategoryWithCount>> = _availableCategories.asStateFlow()

    private var pendingBookForLibrary: Book? = null

    fun toggleInLibrary(book: Book) {
        if (book.favorite) {
            removeFromLibrary(book)
        } else {
            scope.launch {
                val categories = withContext(dispatcher) { getAvailableCategoriesAction() }
                if (categories.isNotEmpty()) {
                    pendingBookForLibrary = book
                    _availableCategories.value = categories
                    showCategorySelectionDialog = true
                } else {
                    addToLibraryWithCategories(book, emptySet())
                }
            }
        }
    }

    fun confirmCategorySelection(selectedCategoryIds: Set<Long>) {
        val book = pendingBookForLibrary ?: return
        showCategorySelectionDialog = false
        pendingBookForLibrary = null
        addToLibraryWithCategories(book, selectedCategoryIds)
    }

    fun dismissCategorySelection() {
        showCategorySelectionDialog = false
        pendingBookForLibrary = null
    }

    private fun addToLibraryWithCategories(book: Book, categoryIds: Set<Long>) {
        updateSuccessState { it.copy(isInLibraryLoading = true) }

        applicationScope.launch {
            try {
                val bookId = withContext(dispatcher) {
                    addToLibraryWithCategoriesAction(book, categoryIds)
                }

                if (bookId > 0) {
                    withContext(dispatcher) {
                        val updatedBook = getBookByIdAction(bookId)
                        if (updatedBook != null && syncBookToRemoteAction != null) {
                            try {
                                syncBookToRemoteAction(updatedBook)
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                Log.warn { "Failed to sync book to remote: ${e.message}" }
                            }
                        }
                    }
                    updateSuccessState { state ->
                        state.copy(
                            isInLibraryLoading = false,
                            book = state.book.copy(id = bookId, favorite = true),
                        )
                    }
                    onMessage("Added to library")
                } else {
                    updateSuccessState { it.copy(isInLibraryLoading = false) }
                    onMessage("Failed to add to library")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                updateSuccessState { it.copy(isInLibraryLoading = false) }
                onMessage("Failed to add to library: ${e.message}")
            }
        }
    }

    private fun removeFromLibrary(book: Book) {
        updateSuccessState { it.copy(isInLibraryLoading = true) }
        dispatchBookCommand(BookCommand.ToggleFavorite)

        applicationScope.launch {
            try {
                withContext(dispatcher) { removeFromLibraryAction(book) }
                updateSuccessState { it.copy(isInLibraryLoading = false) }
                onMessage("Removed from library")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                updateSuccessState { it.copy(isInLibraryLoading = false) }
                onMessage("Failed to update library: ${e.message}")
            }
        }
    }

    fun archiveBook(book: Book) {
        applicationScope.launch {
            try {
                updateArchiveStatusAction(book.id, true)
                onSnackBar(UiText.DynamicString("Book archived: ${book.title}"))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onSnackBar(UiText.ExceptionString(e))
            }
        }
    }

    fun unarchiveBook(book: Book) {
        applicationScope.launch {
            try {
                updateArchiveStatusAction(book.id, false)
                onSnackBar(UiText.DynamicString("Book unarchived: ${book.title}"))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onSnackBar(UiText.ExceptionString(e))
            }
        }
    }

    fun shareBook() {
        val currentBook = bookProvider() ?: return
        scope.launch {
            try {
                val shareText = buildString {
                    append(currentBook.title)
                    if (currentBook.author.isNotBlank()) {
                        append(" by ${currentBook.author}")
                    }
                    append("\n\n")
                    if (currentBook.description.isNotBlank()) {
                        append(currentBook.description)
                        append("\n\n")
                    }
                    append("Read on iReader")
                }
                when (val result = shareTextAction(shareText, currentBook.title)) {
                    is ServiceResult.Error -> onMessage("Failed to share: ${result.message}")
                    else -> Unit
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error("Error sharing book", e)
                onMessage("Failed to share: ${e.message}")
            }
        }
    }

    fun shareText(text: String, title: String) {
        scope.launch { shareTextAction(text, title) }
    }

    fun copyToClipboard(label: String, text: String) {
        scope.launch {
            when (val result = copyTextAction(text, label)) {
                is ServiceResult.Success -> onMessage("Copied to clipboard")
                is ServiceResult.Error -> onMessage("Failed to copy: ${result.message ?: "Unknown error"}")
                else -> Unit
            }
        }
    }

    fun handleImageSelected(sourceUri: String) {
        val currentBook = bookProvider() ?: return
        scope.launch {
            try {
                val localFileUri = copyImageToCustomCoverAction(sourceUri, currentBook.id)
                if (localFileUri != null) {
                    val updatedBook = currentBook.copy(
                        customCover = localFileUri,
                        lastUpdate = currentTimeToLong(),
                    )
                    updateBookAction(updatedBook)
                    onMessage("Custom cover set successfully")
                } else {
                    onMessage("Failed to copy image")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error("Failed to set custom cover", e)
                onMessage("Failed to set custom cover: ${e.message}")
            }
        }
    }

    fun updateCustomCoverFromLocal(localFileUri: String) {
        val currentBook = bookProvider() ?: return
        scope.launch {
            try {
                updateBookAction(currentBook.copy(customCover = localFileUri))
                onMessage("Custom cover set successfully")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error("Failed to update custom cover", e)
                onMessage("Failed to set custom cover: ${e.message}")
            }
        }
    }

    fun resetCustomCover() {
        val currentBook = bookProvider() ?: return
        scope.launch {
            try {
                updateBookAction(
                    currentBook.copy(
                        customCover = "",
                        lastUpdate = currentTimeToLong(),
                    ),
                )
                Log.info { "Custom cover reset to original" }
                onMessage("Cover reset to original")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error("Failed to reset custom cover", e)
                onMessage("Failed to reset cover: ${e.message}")
            }
        }
    }
}
