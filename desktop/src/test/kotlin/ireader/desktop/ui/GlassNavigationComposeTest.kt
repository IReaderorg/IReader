package ireader.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.AutoStories
import ireader.presentation.core.theme.LocalEInkMode
import ireader.presentation.ui.component.LocalPerformanceConfig
import ireader.presentation.ui.component.PerformanceConfig
import ireader.presentation.ui.component.navigation.ModernBottomNavigationBar
import ireader.presentation.ui.component.navigation.ModernNavigationItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@OptIn(ExperimentalTestApi::class)
class GlassNavigationComposeTest {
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
