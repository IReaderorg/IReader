package ireader.presentation.ui.book.viewmodel

import ireader.domain.models.entities.Book
import ireader.domain.models.entities.Category
import ireader.domain.models.entities.CategoryWithCount
import ireader.domain.services.common.ServiceResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class BookDetailBookActionsDelegateTest {

    @Test
    fun `handleImageSelected and resetCustomCover update book and notify`() = runTest {
        val currentBook = Book(id = 7L, sourceId = 1L, title = "Novel", key = "k")
        val updatedBooks = mutableListOf<Book>()
        val messages = mutableListOf<String>()

        val delegate = BookDetailBookActionsDelegate(
            scope = this,
            applicationScope = this,
            bookProvider = { currentBook },
            updateSuccessState = {},
            getAvailableCategoriesAction = { emptyList() },
            addToLibraryWithCategoriesAction = { _, _ -> 7L },
            getBookByIdAction = { currentBook },
            syncBookToRemoteAction = null,
            dispatchBookCommand = {},
            removeFromLibraryAction = {},
            updateArchiveStatusAction = { _, _ -> },
            shareTextAction = { _, _ -> ServiceResult.Success(Unit) },
            copyTextAction = { _, _ -> ServiceResult.Success(Unit) },
            copyImageToCustomCoverAction = { _, id -> "file:///covers/$id.jpg" },
            updateBookAction = { updatedBooks.add(it) },
            onMessage = { messages.add(it) },
            onSnackBar = {},
        )

        delegate.handleImageSelected("content://img/1")
        advanceUntilIdle()
        assertEquals("file:///covers/7.jpg", updatedBooks.last().customCover)
        assertTrue(messages.contains("Custom cover set successfully"))

        delegate.resetCustomCover()
        advanceUntilIdle()
        assertEquals("", updatedBooks.last().customCover)
        assertTrue(messages.contains("Cover reset to original"))
    }

    @Test
    fun `toggleInLibrary opens category dialog when categories exist and dismiss clears it`() = runTest {
        val currentBook = Book(id = 7L, sourceId = 1L, title = "Novel", key = "k", favorite = false)
        val categories = listOf(CategoryWithCount(Category(id = 1L, name = "Fantasy"), bookCount = 3))

        val delegate = BookDetailBookActionsDelegate(
            scope = this,
            applicationScope = this,
            bookProvider = { currentBook },
            updateSuccessState = {},
            getAvailableCategoriesAction = { categories },
            addToLibraryWithCategoriesAction = { _, _ -> 7L },
            getBookByIdAction = { currentBook },
            syncBookToRemoteAction = null,
            dispatchBookCommand = {},
            removeFromLibraryAction = {},
            updateArchiveStatusAction = { _, _ -> },
            shareTextAction = { _, _ -> ServiceResult.Success(Unit) },
            copyTextAction = { _, _ -> ServiceResult.Success(Unit) },
            copyImageToCustomCoverAction = { _, _ -> null },
            updateBookAction = {},
            onMessage = {},
            onSnackBar = {},
            dispatcher = StandardTestDispatcher(testScheduler),
        )

        delegate.toggleInLibrary(currentBook)
        advanceUntilIdle()
        assertTrue(delegate.showCategorySelectionDialog)
        assertEquals(1, delegate.availableCategories.value.size)

        delegate.dismissCategorySelection()
        assertFalse(delegate.showCategorySelectionDialog)
    }
}
