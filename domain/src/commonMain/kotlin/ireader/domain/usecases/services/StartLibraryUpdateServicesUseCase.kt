package ireader.domain.usecases.services

import kotlinx.coroutines.flow.StateFlow

/**
 * Emitted by [StartLibraryUpdateServicesUseCase.libraryUpdateState] to report the
 * lifecycle of a library update so the UI can react to completion instead of
 * guessing with a fixed delay.
 */
sealed class LibraryUpdateState {
    object Idle : LibraryUpdateState()
    object Running : LibraryUpdateState()
    data class Success(val updatedBooks: Int = 0, val skippedBooks: Int = 0) : LibraryUpdateState()
    data class Error(val message: String) : LibraryUpdateState()
}

expect class StartLibraryUpdateServicesUseCase {
    fun start(
        forceUpdate: Boolean = false
    )
    fun stop()

    /**
     * Current library update lifecycle state. Emits [LibraryUpdateState.Running] when an
     * update starts and [LibraryUpdateState.Success] / [LibraryUpdateState.Error] when it
     * finishes, so callers can refresh their UI exactly when new chapters are persisted.
     */
    val libraryUpdateState: StateFlow<LibraryUpdateState>
}
