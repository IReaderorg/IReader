package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.cancel
import ireader.presentation.ui.component.components.IrisSegmentedTabs
import ireader.presentation.ui.component.components.SegmentOption
import ireader.presentation.ui.component.withAnimationsEnabled
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.reader.ReadingViewport
import ireader.presentation.ui.reader.components.ReadingTimeIndicator
import ireader.presentation.ui.reader.components.TranslationProgressIndicator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.collections.immutable.persistentListOf

@OptIn(ExperimentalTestApi::class)
class ReaderControlsComposeTest {
    @Test
    fun translationPanelReadsTheEngineOnlyWhenVisibleAndKeepsCancelReachable() = withAnimationsEnabled(false) {
        runComposeUiTest {
            val strings = LocalizeHelper()
            val visible = mutableStateOf(false)
            val completed = mutableIntStateOf(25)
            var engineLookups = 0
            setContent {
                CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                    MaterialTheme {
                        Box(Modifier.width(320.dp)) {
                            TranslationProgressIndicator(
                                isVisible = visible.value,
                                progress = { completed.intValue / 100f },
                                engineName = { engineLookups++; "Local translation" },
                                onCancel = { visible.value = false },
                            )
                        }
                    }
                }
            }
            runOnIdle { assertEquals(0, engineLookups) }
            visible.value = true
            onNodeWithText("Local translation").assertIsDisplayed()
            onNodeWithText("25%").assertIsDisplayed()
            completed.intValue = 72
            onNodeWithText("72%").assertIsDisplayed()
            onNodeWithContentDescription(strings.localize(Res.string.cancel))
                .assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).performClick()
            onNodeWithText("Local translation").assertDoesNotExist()
            assertEquals(1, engineLookups)
        }
    }

    @Test
    fun readingViewportShowsOneCopyOfControlsWhenTextIsReady() = withAnimationsEnabled(false) {
        runComposeUiTest {
            val loading = mutableStateOf(true)
            setContent {
                ReadingViewport(
                    loading = loading.value,
                    background = Color.White,
                    overlays = { Text("Reader actions") },
                ) { Text("Chapter text") }
            }
            onNodeWithText("Chapter text").assertDoesNotExist()
            onNodeWithText("Reader actions").assertDoesNotExist()
            loading.value = false
            onNodeWithText("Chapter text").assertIsDisplayed()
            onNodeWithText("Reader actions").assertIsDisplayed()
            loading.value = true
            onNodeWithText("Reader actions").assertDoesNotExist()
        }
    }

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
