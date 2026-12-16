package org.ireader.app

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.media.session.MediaController
import android.media.session.MediaSession
import android.media.session.PlaybackState
import androidx.activity.ComponentActivity
import androidx.core.os.BundleCompat
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ireader.domain.services.tts_service.v2.EngineEvent
import ireader.domain.services.tts_service.v2.TTSCommand
import ireader.domain.services.tts_service.v2.TTSController
import ireader.domain.services.tts_service.v2.TTSEngine
import ireader.domain.services.tts_service.v2.TTSV2Service
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.component.KoinComponent

@RunWith(AndroidJUnit4::class)
class TTSMediaControlsTest : KoinComponent {
    @Test
    fun notificationPausesBufferingAndResumesWithTheActivityInBackground() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val service = Intent(context, TTSV2Service::class.java)
        val notifications = context.getSystemService(NotificationManager::class.java)
        val original = getKoin().get<TTSController>()
        val engine = BufferingEngine()
        val controller = TTSController(contentLoader = getKoin().get(), nativeEngineFactory = { engine })
        try {
            ActivityScenario.launch(ComponentActivity::class.java).use { activity ->
                getKoin().declare(controller, allowOverride = true)
                controller.dispatch(TTSCommand.SetContent(listOf("Sample paragraph")))
                controller.dispatch(TTSCommand.Play)
                activity.onActivity { it.startService(service) }
                val session = withTimeout(15_000L) {
                    var token: MediaSession.Token? = null
                    while (token == null) {
                        delay(50)
                        token = notifications.activeNotifications.firstNotNullOfOrNull {
                            BundleCompat.getParcelable(
                                it.notification.extras, Notification.EXTRA_MEDIA_SESSION, MediaSession.Token::class.java
                            )
                        }
                    }
                    MediaController(context, token)
                }
                activity.moveToState(Lifecycle.State.CREATED)
                session.awaitState(PlaybackState.STATE_BUFFERING) { controller.state.value.isLoading }
                session.transportControls.pause()
                session.awaitState(PlaybackState.STATE_PAUSED) { controller.state.value.isPaused }
                assertEquals(1, engine.pauses)
                session.transportControls.play()
                session.awaitState(PlaybackState.STATE_PLAYING) { controller.state.value.isPlaying }
                assertEquals(1, engine.resumes)
            }
        } finally {
            context.stopService(service)
            getKoin().declare(original, allowOverride = true)
            controller.destroy()
        }
    }

    // Media3 can publish the requested state before the controller has run the command.
    private suspend fun MediaController.awaitState(
        expected: Int,
        controllerReady: () -> Boolean
    ) = withTimeout(10_000L) {
        while (playbackState?.state != expected || !controllerReady()) delay(50)
    }

    // Hold the first utterance in buffering without a network request or an installed voice.
    internal class BufferingEngine : TTSEngine {
        override val events = emptyFlow<EngineEvent>()
        override val name = "Test"
        @Volatile var pauses = 0
        @Volatile var resumes = 0
        override fun isReady() = true
        override suspend fun speak(text: String, utteranceId: String) = Unit
        override fun pause() { pauses++ }
        override fun resume() { resumes++ }
        override fun stop() = Unit
        override fun release() = Unit
        override fun setSpeed(speed: Float) = Unit
        override fun setPitch(pitch: Float) = Unit
    }
}
