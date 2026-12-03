package ireader.presentation.ui.reader

import ireader.domain.preferences.prefs.ReadingMode
import ireader.presentation.ui.reader.viewmodel.ReaderPreloadPolicy
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReaderPreloadPolicyTest {

    @Test
    fun `cancelling an uncached transition clears the spinner`() = runTest {
        var spinnerVisible = false
        val transition = launch(start = CoroutineStart.UNDISPATCHED) {
            ReaderPreloadPolicy.awaitTransition { spinnerVisible = it }
        }

        assertTrue(spinnerVisible)
        transition.cancelAndJoin()
        assertFalse(spinnerVisible)
    }

    @Test
    fun `preload delay is skipped when chapter is in memory cache`() {
        assertFalse(
            ReaderPreloadPolicy.shouldDelayPreload(
                isCachedInMemory = true,
                dbContentAvailable = false,
            )
        )
    }

    @Test
    fun `preload delay is skipped when chapter has DB content`() {
        assertFalse(
            ReaderPreloadPolicy.shouldDelayPreload(
                isCachedInMemory = false,
                dbContentAvailable = true,
            )
        )
    }

    @Test
    fun `preload delay is kept when chapter is not cached and has no DB content`() {
        assertTrue(
            ReaderPreloadPolicy.shouldDelayPreload(
                isCachedInMemory = false,
                dbContentAvailable = false,
            )
        )
    }

    @Test
    fun `chapter is instant when DB content exists and no remote fetch is needed`() {
        assertTrue(
            ReaderPreloadPolicy.isInstantTransition(
                hasContent = true,
                needsRemoteFetch = false,
                forceRemote = false,
            )
        )
    }

    @Test
    fun `chapter is not instant when remote fetch is needed`() {
        assertFalse(
            ReaderPreloadPolicy.isInstantTransition(
                hasContent = false,
                needsRemoteFetch = true,
                forceRemote = false,
            )
        )
    }

    @Test
    fun `chapter is not instant when remote fetch is forced`() {
        assertFalse(
            ReaderPreloadPolicy.isInstantTransition(
                hasContent = true,
                needsRemoteFetch = false,
                forceRemote = true,
            )
        )
    }

    @Test
    fun `chapter is not instant when it has no content`() {
        assertFalse(
            ReaderPreloadPolicy.isInstantTransition(
                hasContent = false,
                needsRemoteFetch = false,
                forceRemote = false,
            )
        )
    }

    @Test
    fun `transition spinner is never shown in infinite scroll mode`() {
        assertFalse(
            ReaderPreloadPolicy.shouldShowTransitionSpinner(
                mode = ReadingMode.InfiniteScroll,
                instantTransition = false,
            )
        )
    }

    @Test
    fun `transition spinner is skipped for cached page and continuous transitions`() {
        listOf(ReadingMode.Page, ReadingMode.Continues).forEach { mode ->
            assertFalse(
                ReaderPreloadPolicy.shouldShowTransitionSpinner(
                    mode = mode,
                    instantTransition = true,
                )
            )
        }
    }

    @Test
    fun `transition spinner is shown for uncached page and continuous transitions`() {
        listOf(ReadingMode.Page, ReadingMode.Continues).forEach { mode ->
            assertTrue(
                ReaderPreloadPolicy.shouldShowTransitionSpinner(
                    mode = mode,
                    instantTransition = false,
                )
            )
        }
    }
}
