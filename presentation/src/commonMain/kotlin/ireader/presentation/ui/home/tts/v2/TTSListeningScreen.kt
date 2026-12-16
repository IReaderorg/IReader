package ireader.presentation.ui.home.tts.v2

import ireader.domain.services.tts_service.v2.TTSState

internal fun TTSState.shouldPauseOnExit(enabled: Boolean, bookId: Long): Boolean =
    enabled && book?.id == bookId && (isPlaying || isLoading)

internal enum class TTSDisplayMode {
    Standard, Fullscreen, Controls;

    fun toggleFullscreen(): TTSDisplayMode = if (this == Standard) Fullscreen else Standard

    fun onCenterTap(): TTSDisplayMode = when (this) {
        Standard -> Standard
        Fullscreen -> Controls
        Controls -> Fullscreen
    }

    fun shouldAutoHide(playing: Boolean, controlsObscured: Boolean): Boolean =
        this == Controls && playing && !controlsObscured

    fun shouldHideSystemBars(resumed: Boolean, controlsObscured: Boolean): Boolean =
        this == Fullscreen && resumed && !controlsObscured
}
