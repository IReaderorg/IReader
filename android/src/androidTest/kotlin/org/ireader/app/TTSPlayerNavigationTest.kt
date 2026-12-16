package org.ireader.app

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.Chapter
import ireader.domain.preferences.prefs.ReaderPreferences
import ireader.domain.services.tts_service.v2.TTSCommand
import ireader.domain.services.tts_service.v2.TTSContentLoader
import ireader.domain.services.tts_service.v2.TTSController
import ireader.domain.services.tts_service.v2.TTSV2ServiceStarter
import ireader.presentation.core.ProvideNavigator
import ireader.presentation.core.theme.AppTheme
import ireader.presentation.core.ui.TTSV2ScreenSpec
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.component.KoinComponent

@RunWith(AndroidJUnit4::class)
class TTSPlayerNavigationTest : KoinComponent {
    @get:Rule
    val ui = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun centerTapRevealsControlsAndBackPausesPlayback() {
        val prefs = getKoin().get<ReaderPreferences>()
        val saved = listOf(prefs.ttsImmersiveMode(), prefs.ttsPauseOnExit()).associateWith {
            if (it.isSet()) it.get() else null
        }
        val original = getKoin().get<TTSController>()
        val controller = TTSController(SampleChapter, { TTSMediaControlsTest.BufferingEngine() })
        getKoin().declare(controller, allowOverride = true)
        try {
            saved.keys.forEach { it.set(true) }
            ui.setContent {
                AppTheme(rememberCoroutineScope()) {
                    val nav = rememberNavController()
                    ProvideNavigator(nav) {
                        NavHost(nav, startDestination = "reader") {
                            composable("reader") { Text("Test reader") }
                            composable("player") { TTSV2ScreenSpec(-280, -281, -1).Content() }
                        }
                        LaunchedEffect(Unit) { nav.navigate("player") }
                    }
                }
            }
            ui.waitUntil(15_000L) { controller.state.value.hasContent }
            awaitStatusBar(visible = false)
            ui.onRoot().performTouchInput { click(center) }
            awaitStatusBar(visible = true)
            ui.onNodeWithText("Test chapter").assertExists()

            controller.dispatch(TTSCommand.Play)
            ui.waitUntil(5_000L) { controller.state.value.isLoading }
            ui.runOnUiThread { ui.activity.onBackPressedDispatcher.onBackPressed() }
            ui.waitUntil(5_000L) { controller.state.value.isPaused }
            ui.onNodeWithText("Test reader").assertExists()
        } finally {
            getKoin().get<TTSV2ServiceStarter>().stopService()
            getKoin().declare(original, allowOverride = true)
            controller.destroy()
            saved.forEach { (pref, value) -> if (value == null) pref.delete() else pref.set(value) }
        }
    }

    private fun awaitStatusBar(visible: Boolean) = ui.waitUntil(10_000L) {
        ui.runOnUiThread {
            ViewCompat.getRootWindowInsets(ui.activity.window.decorView)
                ?.isVisible(WindowInsetsCompat.Type.statusBars()) == visible
        }
    }

    private object SampleChapter : TTSContentLoader {
        override suspend fun loadChapter(bookId: Long, chapterId: Long) = TTSContentLoader.ChapterContent(
            Book(id = bookId, key = "test", title = "Test book", sourceId = -1),
            Chapter(id = chapterId, bookId = bookId, key = "test", name = "Test chapter"),
            listOf("First paragraph", "Second paragraph")
        )
        override suspend fun getNextChapterId(bookId: Long, currentChapterId: Long): Long? = null
        override suspend fun getPreviousChapterId(bookId: Long, currentChapterId: Long): Long? = null
        override fun subscribeChapters(bookId: Long) = emptyFlow<List<Chapter>>()
    }
}
