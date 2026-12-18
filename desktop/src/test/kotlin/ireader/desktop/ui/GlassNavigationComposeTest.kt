package ireader.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.AutoStories
import ireader.presentation.core.theme.LocalEInkMode
import ireader.presentation.ui.component.HomeTabViewport
import ireader.presentation.ui.component.navigation.ModernBottomNavigationBar
import ireader.presentation.ui.component.navigation.ModernNavigationItem
import ireader.presentation.ui.component.navigationContentPadding
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class GlassNavigationComposeTest {
    @Test
    fun listsScrollBehindTheFloatingPillButEndAboveItsMeasuredHeight() = runComposeUiTest {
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
    fun navigationFloatsAsACenteredCurvedPillWithOpaqueMaterial3Surface() = runComposeUiTest {
        val page = mutableStateOf(Color.Black)
        setContent {
            MaterialTheme {
                Box(Modifier.width(320.dp).background(page.value).testTag("bar")) {
                    ModernBottomNavigationBar(containerColor = Color.White) {
                        Spacer(Modifier.height(56.dp))
                    }
                }
            }
        }
        val bar = onNodeWithTag("bar")
        val overBlack = bar.captureToImage().toPixelMap()
        assertEquals(Color.Black, overBlack[1, overBlack.height / 2], "Outer gutter should show the page")
        assertEquals(Color.Black, overBlack[18, 10], "Curved pill corner should remain rounded")
        assertEquals(overBlack[160, 20], overBlack[160, overBlack.height - 20], "Surface must be flat without glass sheen")

        page.value = Color.White
        val overWhite = bar.captureToImage().toPixelMap()
        assertEquals(overBlack[160, 38], overWhite[160, 38], "Opaque pill must not let backdrop bleed through")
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
