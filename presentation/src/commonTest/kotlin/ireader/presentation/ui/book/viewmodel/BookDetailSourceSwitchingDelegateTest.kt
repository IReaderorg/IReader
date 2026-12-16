package ireader.presentation.ui.book.viewmodel

import ireader.domain.models.entities.Book
import ireader.domain.models.entities.SourceComparison
import ireader.domain.usecases.source.MigrateToSourceUseCase
import ireader.i18n.UiText
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class BookDetailSourceSwitchingDelegateTest {

    @Test
    fun `checkSourceAvailability shows banner when better source exists and dismisses cleanly`() = runTest {
        var paginationChecked = false
        val comparison = SourceComparison(
            bookId = 1L,
            currentSourceId = 10L,
            betterSourceId = 20L,
            chapterDifference = 15,
            cachedAt = 1L,
        )
        val delegate = BookDetailSourceSwitchingDelegate(
            scope = this,
            bookProvider = { Book(id = 1L, sourceId = 10L, title = "Novel", key = "k") },
            catalogsProvider = { emptyList() },
            catalogLookup = { null },
            checkSourceAvailabilityAction = { Result.success(comparison) },
            migrateToSourceAction = { _, _, _ ->
                flowOf(MigrateToSourceUseCase.MigrationProgress(currentStep = "Done", progress = 1f, isComplete = true))
            },
            onCheckPaginationSupport = { paginationChecked = true },
            onSnackBar = {},
        )

        delegate.checkSourceAvailability(1L)
        advanceUntilIdle()

        assertTrue(paginationChecked)
        assertTrue(delegate.sourceSwitchingState.showBanner)
        assertEquals(comparison, delegate.sourceSwitchingState.sourceComparison)

        delegate.dismissSourceSwitchingBanner()
        assertFalse(delegate.sourceSwitchingState.showBanner)
    }

    @Test
    fun `startMigration completes and emits snackbar`() = runTest {
        val snackbars = mutableListOf<UiText>()
        val delegate = BookDetailSourceSwitchingDelegate(
            scope = this,
            bookProvider = { Book(id = 1L, sourceId = 10L, title = "Novel", key = "k") },
            catalogsProvider = { emptyList() },
            catalogLookup = { null },
            checkSourceAvailabilityAction = { Result.success(null) },
            migrateToSourceAction = { _, _, _ ->
                flowOf(MigrateToSourceUseCase.MigrationProgress(currentStep = "Done", progress = 1f, isComplete = true))
            },
            onCheckPaginationSupport = {},
            onSnackBar = { snackbars += it },
        )

        delegate.startMigration(targetSourceId = 20L)
        advanceUntilIdle()

        assertFalse(delegate.sourceSwitchingState.showMigrationDialog)
        assertEquals(1, snackbars.size)
    }
}
