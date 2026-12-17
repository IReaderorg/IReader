package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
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
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ReaderControlsComposeTest {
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
