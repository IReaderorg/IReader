package ireader.presentation.ui.home.tts.v2

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.exit_fullscreen
import ireader.presentation.ui.core.theme.LocalISystemUIController
import kotlinx.coroutines.delay

@Composable
internal fun ttsFullscreenModifier(
    mode: TTSDisplayMode,
    playing: Boolean,
    controlsObscured: Boolean,
    onModeChange: (TTSDisplayMode) -> Unit,
): Modifier {
    val systemUi = LocalISystemUIController.current
    // The outgoing reader restores bars on disposal. Wait until this destination owns the window.
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateFlow.collectAsState()
    val resumed = lifecycleState == Lifecycle.State.RESUMED
    val hideBars = mode.shouldHideSystemBars(resumed, controlsObscured)
    DisposableEffect(systemUi, hideBars) {
        if (hideBars) systemUi?.enableImmersiveModel()
        onDispose {
            if (hideBars) systemUi?.disableImmersiveModel()
        }
    }

    val autoHide = resumed && mode.shouldAutoHide(playing, controlsObscured)
    LaunchedEffect(autoHide) {
        if (autoHide) {
            delay(4_000)
            onModeChange(TTSDisplayMode.Fullscreen)
        }
    }

    if (mode == TTSDisplayMode.Standard || controlsObscured) return Modifier
    val exitLabel = localize(Res.string.exit_fullscreen)
    return Modifier.semantics {
        customActions = listOf(CustomAccessibilityAction(exitLabel) {
            onModeChange(TTSDisplayMode.Standard)
            true
        })
    }.pointerInput(mode) {
        awaitEachGesture {
            // Only intercept the end of a center tap. Leave scrolling, paging and other
            // paragraph taps to the content underneath.
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            if (down.position.x !in size.width * 0.25f..size.width * 0.75f ||
                down.position.y !in size.height * 0.33f..size.height * 0.67f
            ) return@awaitEachGesture
            val up = waitForUpOrCancellation(pass = PointerEventPass.Initial) ?: return@awaitEachGesture
            if ((up.position - down.position).getDistance() <= viewConfiguration.touchSlop) {
                up.consume()
                onModeChange(mode.onCenterTap())
            }
        }
    }
}
