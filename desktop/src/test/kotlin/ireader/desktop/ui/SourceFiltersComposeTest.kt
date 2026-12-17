package ireader.desktop.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.core.source.model.Filter
import ireader.i18n.LocalizeHelper
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.home.explore.FilterGroupItem
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SourceFiltersComposeTest {
    @Test
    fun emptyOptionsAreDisabledAndAnInvalidIndexCanBeRecoveredFromTheRowLabel() = runComposeUiTest {
        val source = listOf(
            Filter.Select("Format", emptyArray()),
            Filter.Sort("Rating", emptyArray()),
            Filter.Select("Language", arrayOf("English", "French"), value = 7)
        )
        var changes = 0
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides LocalizeHelper()) {
                MaterialTheme {
                    Column(Modifier.width(300.dp)) {
                        FilterGroupItem(name = "", filters = source, onUpdate = { changes++ })
                    }
                }
            }
        }
        onNodeWithText("Format").assertIsNotEnabled()
        onNodeWithText("Rating").assertIsNotEnabled()
        onNodeWithText("English").assertIsDisplayed()
        onNodeWithText("Language").assertHeightIsAtLeast(48.dp).performClick()
        onNodeWithText("French").assertIsDisplayed().performClick()
        onNodeWithText("French").assertIsDisplayed()
        assertEquals(1, changes)
        assertEquals(1, source.last().value)
    }
}
