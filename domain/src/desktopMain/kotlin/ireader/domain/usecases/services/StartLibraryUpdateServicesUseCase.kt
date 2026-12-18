package ireader.domain.usecases.services

import ireader.domain.catalogs.interactor.GetLocalCatalog
import ireader.domain.services.library_update_service.runLibraryUpdateService
import ireader.domain.usecases.remote.RemoteUseCases
import ireader.domain.notification.PlatformNotificationManager
import ireader.domain.utils.extensions.launchIO
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

actual class StartLibraryUpdateServicesUseCase(
    private val getBookUseCases: ireader.domain.usecases.local.LocalGetBookUseCases,
    private val getChapterUseCase: ireader.domain.usecases.local.LocalGetChapterUseCase,
    private val remoteUseCases: RemoteUseCases,
    private val getLocalCatalog: GetLocalCatalog,
    private val insertUseCases: ireader.domain.usecases.local.LocalInsertUseCases,
    private val notificationManager: PlatformNotificationManager,
) {
    private val workerJob = Job()
    val scope = CoroutineScope(Dispatchers.Main.immediate + workerJob)

    private val _libraryUpdateState = MutableStateFlow<LibraryUpdateState>(LibraryUpdateState.Idle)
    actual val libraryUpdateState: StateFlow<LibraryUpdateState> = _libraryUpdateState.asStateFlow()

    actual fun start(forceUpdate: Boolean) {
        // Mark running synchronously so callers observing libraryUpdateState see a fresh run begin.
        _libraryUpdateState.value = LibraryUpdateState.Running

        var updatedBooks = 0
        var skippedBooks = 0
        scope.launchIO {
            val result = runLibraryUpdateService(
                getBookUseCases = getBookUseCases,
                getChapterUseCase = getChapterUseCase,
                remoteUseCases = remoteUseCases,
                getLocalCatalog = getLocalCatalog,
                insertUseCases = insertUseCases,
                notificationManager = notificationManager,
                forceUpdate = forceUpdate,
                updateProgress = { max: Int, progress: Int, inProgress: Boolean -> },
                updateTitle = { title: String -> },
                updateSubtitle = { subtitle: String -> },
                updateNotification = { id: Int -> },
                onSuccess = { bookSize: Int, skippedBook: Int ->
                    updatedBooks = bookSize
                    skippedBooks = skippedBook
                },
                onCancel = { e: Throwable -> }
            )
            _libraryUpdateState.value = if (result) {
                LibraryUpdateState.Success(updatedBooks, skippedBooks)
            } else {
                LibraryUpdateState.Error("Library update failed")
            }
        }
    }

    actual fun stop() {
        workerJob.cancel()
        _libraryUpdateState.value = LibraryUpdateState.Idle
    }
}
