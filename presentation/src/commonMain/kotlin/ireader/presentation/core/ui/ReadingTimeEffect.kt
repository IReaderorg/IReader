package ireader.presentation.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import ireader.core.log.Log
import ireader.domain.preferences.prefs.ReaderPreferences
import ireader.domain.services.ForegroundReadingTime
import ireader.domain.usecases.statistics.TrackReadingProgressUseCase
import ireader.domain.utils.extensions.currentTimeToLong
import ireader.domain.utils.extensions.ioDispatcher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun ReadingTimeEffect(
    preferences: ReaderPreferences,
    progress: TrackReadingProgressUseCase,
    active: Boolean = true,
) {
    val preference = remember(preferences) { preferences.trackReadingTime() }
    val enabled by remember(preference) { preference.changes() }.collectAsState(
        initial = remember(preference) { preference.get() }
    )
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val time = remember(progress) { ForegroundReadingTime() }
    LaunchedEffect(lifecycle, time, enabled, active) {
        if (!enabled || !active) return@LaunchedEffect

        suspend fun save(flush: Boolean) {
            val minutes = time.takeMinutes(flush)
            if (minutes == 0L) return
            val timestamp = currentTimeToLong()
            // Finish an already credited write even when navigation cancels the screen.
            withContext(NonCancellable + ioDispatcher) {
                try {
                    progress.trackReadingTime(minutes * 60_000)
                    progress.updateReadingStreak(timestamp)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.error(e, "Failed to save reading time")
                }
            }
        }

        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            time.resume()
            try {
                while (true) {
                    delay(60_000)
                    // Reserve the minutes on Main, but let a pause stop the clock
                    // immediately even if the database is still finishing a write.
                    launch(start = CoroutineStart.UNDISPATCHED) { save(flush = false) }
                }
            } finally {
                time.pause()
                save(flush = true)
            }
        }
    }
}
