package ireader.presentation.ui.reader.viewmodel

import ireader.domain.preferences.prefs.ReadingMode
import ireader.presentation.ui.reader.ReaderConstants
import kotlinx.coroutines.delay

/**
 * Reader preload and chapter-transition delays.
 *
 * Keeping these decisions free of ViewModel/Compose state makes the "instant
 * chapter change" behaviour testable without standing up the whole reader.
 */
object ReaderPreloadPolicy {

    /**
     * The preload debounce only protects against back-to-back remote fetches.
     * A chapter already in memory or with saved DB content is ready now.
     */
    fun shouldDelayPreload(
        isCachedInMemory: Boolean,
        dbContentAvailable: Boolean,
    ): Boolean = !isCachedInMemory && !dbContentAvailable

    /**
     * A chapter can skip the transition gate only when it has content that was
     * read locally. Forced or required remote fetches must keep the spinner.
     */
    fun isInstantTransition(
        hasContent: Boolean,
        needsRemoteFetch: Boolean,
        forceRemote: Boolean,
    ): Boolean = hasContent && !needsRemoteFetch && !forceRemote

    /**
     * InfiniteScroll already shows its own bottom loading indicator and is a
     * continuous stream, so it never uses the full-screen transition spinner.
     */
    fun shouldShowTransitionSpinner(
        mode: ReadingMode,
        instantTransition: Boolean,
    ): Boolean = mode != ReadingMode.InfiniteScroll && !instantTransition

    internal suspend fun awaitTransition(onSpinnerVisibilityChanged: (Boolean) -> Unit) {
        onSpinnerVisibilityChanged(true)
        try {
            delay(ReaderConstants.TRANSITION_DELAY_MS)
        } finally {
            onSpinnerVisibilityChanged(false)
        }
    }
}
