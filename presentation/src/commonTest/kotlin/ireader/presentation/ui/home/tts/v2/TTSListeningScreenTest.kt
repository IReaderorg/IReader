package ireader.presentation.ui.home.tts.v2

import ireader.domain.models.entities.Book
import ireader.domain.services.tts_service.v2.PlaybackState
import ireader.domain.services.tts_service.v2.TTSState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TTSListeningScreenTest {
    @Test
    fun fullscreenHidesSystemBarsOnlyWhenListeningScreenHasResumed() {
        val fullscreen = TTSDisplayMode.Fullscreen
        assertFalse(fullscreen.shouldHideSystemBars(resumed = false, controlsObscured = false))
        assertTrue(fullscreen.shouldHideSystemBars(resumed = true, controlsObscured = false))
        assertFalse(fullscreen.shouldHideSystemBars(resumed = true, controlsObscured = true))
        assertFalse(fullscreen.onCenterTap().shouldHideSystemBars(resumed = true, controlsObscured = false))
        assertFalse(TTSDisplayMode.Standard.shouldHideSystemBars(resumed = true, controlsObscured = false))
    }

    @Test
    fun immersiveModeRevealsControlsWithoutChangingNormalParagraphTaps() {
        val normal = TTSDisplayMode.Standard
        assertEquals(normal, normal.onCenterTap())
        val hidden = normal.toggleFullscreen()
        assertEquals(TTSDisplayMode.Fullscreen, hidden)
        val controls = hidden.onCenterTap()
        assertEquals(TTSDisplayMode.Controls, controls)
        assertEquals(hidden, controls.onCenterTap())
        assertEquals(normal, controls.toggleFullscreen())
        assertTrue(controls.shouldAutoHide(playing = true, controlsObscured = false))
        assertFalse(controls.shouldAutoHide(playing = false, controlsObscured = false))
        assertFalse(controls.shouldAutoHide(playing = true, controlsObscured = true))
        assertFalse(normal.shouldAutoHide(playing = true, controlsObscured = false))
    }

    @Test
    fun pauseOnExitOnlyAffectsActivePlaybackOfTheBookBeingClosed() {
        val playing = TTSState(
            book = Book(id = 5, title = "Novel", key = "novel", sourceId = 7),
            playbackState = PlaybackState.PLAYING,
        )

        assertFalse(playing.shouldPauseOnExit(enabled = false, bookId = 5))
        assertTrue(playing.shouldPauseOnExit(enabled = true, bookId = 5))
        assertTrue(playing.copy(playbackState = PlaybackState.LOADING).shouldPauseOnExit(true, 5))
        assertFalse(playing.copy(playbackState = PlaybackState.PAUSED).shouldPauseOnExit(true, 5))
        assertFalse(playing.shouldPauseOnExit(enabled = true, bookId = 6))
    }
}
