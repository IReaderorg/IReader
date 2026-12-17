package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.component.components.IrisSegmentedTabs
import ireader.presentation.ui.component.components.SegmentOption
import ireader.presentation.ui.component.withAnimationsEnabled
import ireader.presentation.ui.reader.components.ReadingTimeIndicator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.collections.immutable.persistentListOf

@OptIn(ExperimentalTestApi::class)
class ReaderControlsComposeTest {
    @Test
    fun readingClockOnlyTicksWhenVisibleWithAnActiveSession() = runComposeUiTest {
        mainClock.autoAdvance = false
        val visible = mutableStateOf(false)
        val start = mutableStateOf<Long?>(null)
        var reads = 0
        setContent {
            ReadingTimeIndicator(
                sessionStartTime = start.value,
                isVisible = visible.value,
                textColor = Color.Black,
                nowMillis = { (++reads) * 1000L }
            )
        }
        mainClock.advanceTimeBy(2100)
        assertEquals(0, reads)
        visible.value = true
        mainClock.advanceTimeBy(2100)
        assertEquals(0, reads)
        start.value = 0L
        mainClock.advanceTimeBy(2200)
        assertTrue(reads >= 3)
        visible.value = false
        mainClock.advanceTimeByFrame()
        val stopped = reads
        mainClock.advanceTimeBy(3100)
        assertEquals(stopped, reads)
    }

    @Test
    fun compactRtlTabsKeepTheirCountsAndSelectionWhenMotionIsDisabled() = withAnimationsEnabled(false) {
        runComposeUiTest {
            val selected = mutableIntStateOf(0)
            setContent {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    MaterialTheme {
                        Box(Modifier.width(320.dp)) {
                            IrisSegmentedTabs(
                                options = persistentListOf(
                                    SegmentOption("Installed", 4),
                                    SegmentOption("Available", 125)
                                ),
                                selectedIndex = selected.value,
                                onSelectedChange = { selected.value = it }
                            )
                        }
                    }
                }
            }
            onNodeWithText("Installed").assertIsSelected().assertHeightIsAtLeast(48.dp)
            onNodeWithText("125").assertIsDisplayed()
            onNodeWithText("Available").assertIsNotSelected().performClick()
            onNodeWithText("Available").assertIsSelected()
            onNodeWithText("Installed").assertIsNotSelected()
            assertEquals(1, selected.value)
        }
    }
}
