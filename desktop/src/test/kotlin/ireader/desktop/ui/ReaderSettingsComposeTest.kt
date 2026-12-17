package ireader.desktop.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.colors
import ireader.i18n.resources.fonts
import ireader.i18n.resources.general
import ireader.i18n.resources.reader
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.reader.components.ReaderSettingsBottomSheet
import ireader.presentation.ui.reader.components.ReaderSettingsPanel
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ReaderSettingsComposeTest {
    @Test
    fun aSingleSettingsSheetHostsAndDismissesTheSuppliedContent() = runComposeUiTest {
        val visible = mutableStateOf(true)
        val dismiss = { visible.value = false }
        setContent {
            MaterialTheme {
                if (visible.value) {
                    ReaderSettingsBottomSheet(onDismiss = dismiss) { contentModifier ->
                        Box(contentModifier) {
                            Text("Close settings", Modifier.clickable(onClick = dismiss))
                        }
                    }
                }
            }
        }
        onNodeWithText("Close settings").assertIsDisplayed().performClick()
        onNodeWithText("Close settings").assertDoesNotExist()
    }

    @Test
    fun openingThePanelOnlyComposesTheSelectedPage() = runComposeUiTest {
        val strings = LocalizeHelper()
        val mounted = mutableSetOf<Int>()
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    Box(Modifier.size(360.dp, 410.dp)) {
                        ReaderSettingsPanel(reducedMotion = false) { index ->
                            SideEffect { mounted += index }
                            Text("Settings $index")
                        }
                    }
                }
            }
        }
        onNodeWithText(strings.localize(Res.string.reader)).assertIsSelected()
        runOnIdle { assertEquals(setOf(0), mounted) }
        onNodeWithText(strings.localize(Res.string.colors)).assertHeightIsAtLeast(48.dp).performClick()
        onNodeWithText("Settings 2").assertIsDisplayed()
        onNodeWithText(strings.localize(Res.string.colors)).assertIsSelected()
    }

    @Test
    fun largeRtlTabsCanReachEveryPageWithMotionOff() = runComposeUiTest {
        val strings = LocalizeHelper()
        setContent {
            CompositionLocalProvider(
                LocalLocalizeHelper provides strings,
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalDensity provides Density(1f, 1.5f)
            ) {
                MaterialTheme {
                    Box(Modifier.size(320.dp, 360.dp)) {
                        ReaderSettingsPanel(reducedMotion = true) { index -> Text("Settings $index") }
                    }
                }
            }
        }
        val tabs = listOf(Res.string.reader, Res.string.general, Res.string.colors, Res.string.fonts)
        for (index in listOf(3, 1, 2, 0)) {
            val tab = onNodeWithText(strings.localize(tabs[index]))
            tab.assertIsDisplayed().performClick()
            tab.assertIsDisplayed().assertIsSelected()
            onNodeWithText("Settings $index").assertIsDisplayed()
        }
    }
}
