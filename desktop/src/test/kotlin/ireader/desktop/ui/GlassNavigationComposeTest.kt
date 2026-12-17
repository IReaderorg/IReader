package ireader.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.AutoStories
import ireader.presentation.core.theme.LocalEInkMode
import ireader.presentation.ui.component.HomeTabViewport
import ireader.presentation.ui.component.LocalPerformanceConfig
import ireader.presentation.ui.component.PerformanceConfig
import ireader.presentation.ui.component.navigation.ModernBottomNavigationBar
import ireader.presentation.ui.component.navigation.ModernNavigationItem
import ireader.presentation.ui.component.navigationContentPadding
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GlassNavigationComposeTest {
    @Test
    fun softwareRenderingUsesATintedShieldInsteadOfUnfilteredTypeBehindTheLabels() = runComposeUiTest {
        val config = PerformanceConfig.Default.copy(enableHardwareAcceleration = false)
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalPerformanceConfig provides config) {
                    Box(Modifier.size(320.dp, 460.dp).testTag("page")) {
                        HomeTabViewport(PaddingValues(bottom = 76.dp)) {
                            Box(Modifier.fillMaxSize().background(Color.Black))
                        }
                    }
                }
            }
        }
        val image = onNodeWithTag("page").captureToImage().toPixelMap()
        assertEquals(Color.Black, image[80, 200])
        assertTrue(image[80, 420].red > 0.72f, "Keep the label area light enough when blur is unavailable")
    }

    @Test
    fun glassSoftensOnlyTheBottomStripAndFollowsChangesBehindIt() = runComposeUiTest {
        val color = mutableStateOf(Color.Red)
        setContent {
            MaterialTheme {
                Box(Modifier.size(320.dp, 460.dp).testTag("page")) {
                    HomeTabViewport(PaddingValues(bottom = 76.dp)) {
                        Box(Modifier.fillMaxSize().drawBehind {
                            drawRect(color.value)
                            for (x in 0 until 160 step 8) {
                                drawRect(Color.Black, Offset(x.toFloat(), 0f), Size(4f, size.height))
                            }
                        })
                    }
                }
            }
        }
        val page = onNodeWithTag("page")
        val red = page.captureToImage().toPixelMap()
        assertEquals(Color.Black, red[41, 200])
        assertEquals(Color.Red, red[45, 200])
        val variation = (40..79).map { red[it, 420].red }
        assertTrue(variation.max() - variation.min() < 0.06f, "Sharp edges still cross the navigation labels")
        assertTrue(red[232, 420].red - red[232, 420].blue > 0.18f, "Keep the color of the page visible")
        color.value = Color.Blue
        val blue = page.captureToImage().toPixelMap()
        assertTrue(blue[232, 420].blue - blue[232, 420].red > 0.18f, "The glass must follow scrolling content")
    }

    @Test
    fun listsScrollBehindTheBarButEndAboveItsMeasuredHeight() = runComposeUiTest {
        val height = mutableStateOf(76.dp)
        val ink = mutableStateOf(false)
        val floating = mutableStateOf(true)
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalEInkMode provides ink.value) {
                    Box(Modifier.size(320.dp, 460.dp)) {
                        HomeTabViewport(PaddingValues(top = 20.dp, bottom = height.value), floating = floating.value) {
                            LazyColumn(
                                Modifier.fillMaxSize().testTag("list"),
                                contentPadding = navigationContentPadding(bottom = 8.dp)
                            ) {
                                items(50) { Spacer(Modifier.height(40.dp).width(100.dp).testTag("book $it")) }
                            }
                        }
                    }
                }
            }
        }
        val list = onNodeWithTag("list")
        val last = onNodeWithTag("book 49")
        fun checkBounds() {
            val viewport = list.getUnclippedBoundsInRoot()
            assertEquals(20.dp, viewport.top)
            val bottom = if (ink.value || !floating.value) 460.dp - height.value else 460.dp
            assertEquals(bottom, viewport.bottom)
            list.performScrollToIndex(49)
            assertEquals(460.dp - height.value - 8.dp, last.getUnclippedBoundsInRoot().bottom)
        }
        checkBounds()
        height.value = 112.dp
        checkBounds()
        ink.value = true
        checkBounds()
        ink.value = false
        floating.value = false
        checkBounds()
        height.value = 0.dp
        checkBounds()
    }

    @Test
    fun navigationFloatsAndFallsBackToSolidColorsForEInkAndPerformanceMode() = runComposeUiTest {
        val ink = mutableStateOf(false)
        val config = mutableStateOf(PerformanceConfig.Default)
        setContent {
            CompositionLocalProvider(LocalEInkMode provides ink.value, LocalPerformanceConfig provides config.value) {
                MaterialTheme {
                    Box(Modifier.width(320.dp).background(Color.Black).testTag("bar")) {
                        ModernBottomNavigationBar(containerColor = Color.White) {
                            Spacer(Modifier.height(56.dp))
                        }
                    }
                }
            }
        }
        val bar = onNodeWithTag("bar")
        val normal = bar.captureToImage().toPixelMap()
        assertEquals(Color.Black, normal[1, normal.height / 2], "Outer gutter should show the page")
        assertNotEquals(normal[160, 16], normal[160, normal.height - 16])
        ink.value = true
        val paper = bar.captureToImage().toPixelMap()
        assertEquals(Color.White, paper[160, 16])
        assertEquals(Color.White, paper[160, paper.height - 16])
        ink.value = false
        config.value = PerformanceConfig.MaxPerformance
        val fast = bar.captureToImage().toPixelMap()
        assertEquals(Color.White, fast[160, 16])
        assertEquals(Color.White, fast[160, fast.height - 16])
    }

    @Test
    fun glassShowsTheBackdropWithoutLosingTheLightSurface() = runComposeUiTest {
        val page = mutableStateOf(Color.White)
        setContent {
            MaterialTheme {
                Box(Modifier.width(320.dp).background(page.value).testTag("glass")) {
                    ModernBottomNavigationBar(containerColor = Color.White) {
                        Spacer(Modifier.height(56.dp))
                    }
                }
            }
        }
        val glass = onNodeWithTag("glass")
        val white = glass.captureToImage().toPixelMap()[160, 38]
        page.value = Color.Black
        val black = glass.captureToImage().toPixelMap()[160, 38]
        assertTrue(white.red - black.red > 0.22f, "Let the backdrop color show through the lens")
        assertTrue(black.red > 0.61f, "Keep a legible base over dark content")
    }

    @Test
    fun touchFeedbackStaysInsideTheCapsuleAndClearsOnCancel() = runComposeUiTest {
        setContent {
            MaterialTheme {
                Row(Modifier.width(112.dp).background(Color.White)) {
                    ModernNavigationItem(
                        selected = false,
                        onClick = {},
                        icon = rememberVectorPainter(Icons.Default.AutoStories),
                        label = "Books",
                        modifier = Modifier.testTag("tab")
                    )
                }
            }
        }
        val tab = onNodeWithTag("tab")
        val idle = tab.captureToImage().toPixelMap()
        tab.performTouchInput { down(centerLeft + Offset(12f, 0f)) }
        mainClock.advanceTimeBy(400)
        val held = tab.captureToImage().toPixelMap()
        val y = held.height / 2
        assertNotEquals(idle[9, y], held[9, y], "A press gives immediate feedback")
        assertEquals(idle[2, 2], held[2, 2], "Feedback cannot reach the square corners")
        assertEquals(held[9, y], held[held.width - 10, y], "The whole pill responds uniformly")
        tab.performTouchInput {
            moveTo(centerLeft - Offset(80f, 0f))
            up()
        }
        mainClock.advanceTimeBy(400)
        assertEquals(idle[9, y], tab.captureToImage().toPixelMap()[9, y])
    }

    @Test
    fun fiveDestinationsKeepTheirHitAreasAndShortcuts() = runComposeUiTest {
        val selected = mutableIntStateOf(0)
        var shortcuts = 0
        setContent {
            MaterialTheme {
                Box(Modifier.width(320.dp)) {
                    ModernBottomNavigationBar {
                        val icon = rememberVectorPainter(Icons.Default.AutoStories)
                        repeat(5) { index ->
                            ModernNavigationItem(
                                selected = selected.intValue == index,
                                onClick = { selected.intValue = index },
                                icon = icon,
                                label = "Tab $index",
                                onDoubleClick = { shortcuts++ }
                            )
                        }
                    }
                }
            }
        }
        repeat(5) { index ->
            onNodeWithText("Tab $index").assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
        }
        val last = onNodeWithText("Tab 4")
        last.performClick().assertIsSelected()
        assertEquals(0, shortcuts)
        last.performClick()
        assertEquals(1, shortcuts)
    }
}
