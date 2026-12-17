package ireader.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ireader.presentation.core.AnimatedNavHost
import ireader.presentation.core.RetainedTab
import ireader.presentation.ui.component.AnimationPolicy
import ireader.presentation.ui.component.withAnimationsEnabled
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class NavigationFadeComposeTest {
    @Test
    fun routesFadeInPlaceAndSettleQuicklyInBothDirections() = withAnimationsEnabled(true) {
        runComposeUiTest {
            lateinit var controller: NavHostController
            setContent {
                controller = rememberNavController()
                AnimatedNavHost(
                    navController = controller,
                    startDestination = "first",
                    modifier = Modifier.size(120.dp).testTag("viewport"),
                    backgroundColor = Color.Black
                ) {
                    composable("first") { Box(Modifier.fillMaxSize().background(Color.Red)) }
                    composable("second") { Box(Modifier.fillMaxSize().background(Color.Blue)) }
                }
            }
            waitForIdle()
            mainClock.autoAdvance = false
            runOnIdle { controller.navigate("second") }
            assertShortFade(Color.Blue)
            runOnIdle { controller.popBackStack() }
            assertShortFade(Color.Red)
        }
    }

    @Test
    fun homeTabsFadeOnFirstVisitAndKeepTheirState() = withAnimationsEnabled(true) {
        runComposeUiTest {
            val second = mutableStateOf(false)
            var firstCreations = 0
            setContent {
                Box(Modifier.size(120.dp).background(Color.Black).testTag("viewport")) {
                    RetainedTab(isVisible = !second.value, isInitialized = true) {
                        remember { firstCreations++ }
                        Box(Modifier.fillMaxSize().background(Color.Red).testTag("first"))
                    }
                    RetainedTab(isVisible = second.value, isInitialized = second.value) {
                        Box(Modifier.fillMaxSize().background(Color.Blue).testTag("second"))
                    }
                }
            }
            waitForIdle()
            mainClock.autoAdvance = false
            second.value = true
            assertShortFade(Color.Blue)
            onNodeWithTag("first").assertDoesNotExist()
            second.value = false
            assertShortFade(Color.Red)
            assertEquals(1, firstCreations)
        }
    }

    @Test
    fun disablingAnimationsDuringATabChangeShowsOnlyTheDestination() = withAnimationsEnabled(true) {
        runComposeUiTest {
            val second = mutableStateOf(false)
            setContent {
                Box(Modifier.size(100.dp).testTag("viewport")) {
                    RetainedTab(isVisible = !second.value, isInitialized = true) {
                        Box(Modifier.fillMaxSize().background(Color.Red).testTag("first"))
                    }
                    RetainedTab(isVisible = second.value, isInitialized = true) {
                        Box(Modifier.fillMaxSize().background(Color.Blue).testTag("second"))
                    }
                }
            }

            waitForIdle()
            mainClock.autoAdvance = false
            second.value = true
            mainClock.advanceTimeBy(48)
            AnimationPolicy.animationsEnabled = false
            mainClock.advanceTimeByFrame()
            val viewport = onNodeWithTag("viewport")
            assertEquals(Color.Blue, viewport.captureToImage().toPixelMap()[40, 40])
            onNodeWithTag("first").assertDoesNotExist()
            second.value = false
            mainClock.advanceTimeByFrame()
            assertEquals(Color.Red, viewport.captureToImage().toPixelMap()[40, 40])
            onNodeWithTag("second").assertDoesNotExist()
        }
    }

    private fun ComposeUiTest.assertShortFade(destination: Color) {
        mainClock.advanceTimeBy(80)
        val viewport = onNodeWithTag("viewport")
        val frame = viewport.captureToImage().toPixelMap()
        val center = frame[frame.width / 2, frame.height / 2]
        assertTrue(center.red > 0f && center.blue > 0f, "Expected both pages during the fade, saw $center")
        assertEquals(center, frame[1, 1], "The page should stay in place")
        assertEquals(center, frame[frame.width - 2, frame.height - 2])
        mainClock.advanceTimeBy(96)
        assertEquals(destination, viewport.captureToImage().toPixelMap()[1, 1])
    }
}
