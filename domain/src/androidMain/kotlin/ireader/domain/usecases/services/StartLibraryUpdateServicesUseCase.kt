package ireader.domain.usecases.services

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import ireader.domain.services.library_update_service.LibraryUpdatesService
import ireader.domain.services.library_update_service.LibraryUpdatesService.Companion.LibraryUpdateTag
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

actual class StartLibraryUpdateServicesUseCase(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    private val _libraryUpdateState = MutableStateFlow<LibraryUpdateState>(LibraryUpdateState.Idle)
    actual val libraryUpdateState: StateFlow<LibraryUpdateState> = _libraryUpdateState.asStateFlow()

    private var pollJob: Job? = null

    actual fun start(forceUpdate: Boolean) {
        pollJob?.cancel()
        // Mark running synchronously so callers observing libraryUpdateState see a fresh run begin.
        _libraryUpdateState.value = LibraryUpdateState.Running

        val work =
            OneTimeWorkRequestBuilder<LibraryUpdatesService>().apply {
                addTag(LibraryUpdatesService.LibraryUpdateTag)
                setInputData(
                    Data.Builder().apply {
                        putBoolean(LibraryUpdatesService.FORCE_UPDATE, forceUpdate)
                    }.build()
                )
            }.build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            LibraryUpdatesService.LibraryUpdateTag,
            ExistingWorkPolicy.REPLACE,
            work
        )

        // Poll WorkManager until the tagged work reaches a terminal state, then publish
        // Success/Error so the UI can refresh exactly when new chapters are persisted.
        pollJob = scope.launch {
            while (true) {
                val infos: List<WorkInfo> = withContext(Dispatchers.IO) {
                    // getWorkInfosByTag returns a ListenableFuture; block on it so we
                    // observe the terminal state of the work request.
                    WorkManager.getInstance(context)
                        .getWorkInfosByTag(LibraryUpdatesService.LibraryUpdateTag)
                        .get()
                }
                val active = infos.any { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.RUNNING }
                if (!active) {
                    val succeeded = infos.any { it.state == WorkInfo.State.SUCCEEDED }
                    if (succeeded) {
                        _libraryUpdateState.value = LibraryUpdateState.Success()
                    } else {
                        _libraryUpdateState.value =
                            LibraryUpdateState.Error("Library update did not complete successfully")
                    }
                    break
                }
                delay(500)
            }
        }
    }

    actual fun stop() {
        pollJob?.cancel()
        pollJob = null
        WorkManager.getInstance(context).cancelUniqueWork(LibraryUpdateTag)
        _libraryUpdateState.value = LibraryUpdateState.Idle
    }
}
