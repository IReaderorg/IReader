package ireader.domain.js.update

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.hours

/**
 * Desktop implementation of plugin update scheduler using structured coroutines
 * (no dedicated OS scheduler thread and no `runBlocking`).
 */
actual class JSPluginUpdateScheduler(
    private val updateChecker: JSPluginUpdateChecker,
    private val updateNotifier: JSPluginUpdateNotifier
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var periodicJob: Job? = null

    actual fun schedulePeriodicCheck(intervalHours: Int) {
        cancelPeriodicCheck()

        val interval = intervalHours.coerceAtLeast(1).hours
        periodicJob = scope.launch {
            while (isActive) {
                delay(interval)
                try {
                    val updates = updateChecker.checkForUpdates()
                    if (updates.isNotEmpty()) {
                        updateNotifier.showUpdateNotification(updates)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // Silently ignore update check errors
                }
            }
        }
    }

    actual fun cancelPeriodicCheck() {
        periodicJob?.cancel()
        periodicJob = null
    }

    actual fun isScheduled(): Boolean {
        return periodicJob?.isActive == true
    }
}
