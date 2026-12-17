package ireader.desktop.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ireader.core.prefs.Preference
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.reading_break_reminder
import ireader.presentation.ui.component.components.Build
import ireader.presentation.ui.component.components.ChipChoicePreference
import ireader.presentation.ui.component.components.ChoicePreference
import ireader.presentation.ui.component.components.Components
import ireader.presentation.ui.component.components.ReaderSwitch
import ireader.presentation.ui.component.components.SwitchPreference
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.core.ui.PreferenceMutableState
import ireader.presentation.ui.reader.components.ReadingBreakSettingsCompact
import ireader.presentation.ui.settings.components.SettingsSwitchItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow

@OptIn(ExperimentalTestApi::class)
class ReaderSwitchComposeTest {
    @Test
    fun preferenceHasASingleLabeledToggleForTheWholeRow() = runComposeUiTest {
        val enabled = mutableStateOf(false)
        val changes = mutableListOf<Boolean>()
        setContent {
            MaterialTheme {
                SwitchPreference(enabled.value, "Keep screen on", "While reading") {
                    enabled.value = it
                    changes.add(it)
                }
            }
        }

        onAllNodes(hasClickAction(), useUnmergedTree = true).assertCountEquals(1)
        onNodeWithText("While reading").assertHeightIsAtLeast(48.dp).assertIsOff().performClick()
        onNodeWithText("Keep screen on").assertIsOn()
        assertEquals(listOf(true), changes)
    }

    @Test
    fun readOnlyPreferenceAnnouncesItsStateAndIsDisabled() = runComposeUiTest {
        setContent {
            MaterialTheme {
                SwitchPreference(true, "Auto sync", onValueChange = null)
            }
        }
        onNodeWithText("Auto sync").assertIsOn().assertIsNotEnabled()
    }

    @Test
    fun draggingTheThumbTowardTheEndTogglesOnceInRtl() = runComposeUiTest {
        val enabled = mutableStateOf(false)
        val changes = mutableListOf<Boolean>()
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    SettingsSwitchItem(
                        title = "Read aloud",
                        checked = enabled.value,
                        onCheckedChange = {
                            changes.add(it)
                            enabled.value = it
                        },
                        modifier = Modifier.width(280.dp).testTag("row")
                    )
                }
            }
        }

        val row = onNodeWithTag("row")
        row.assertIsOff().performTouchInput { swipe(Offset(50f, centerY), Offset(98f, centerY)) }
        row.assertIsOff()
        assertEquals(emptyList(), changes)
        row.performTouchInput { swipe(Offset(50f, centerY), Offset(8f, centerY)) }
        row.assertIsOn()
        assertEquals(listOf(true), changes)
        row.performTouchInput { swipe(Offset(24f, centerY), Offset(74f, centerY)) }
        row.assertIsOff()
        assertEquals(listOf(true, false), changes)
    }

    @Test
    fun settingsRespectDisabledRowsAndDeferSavingForSetupActions() = runComposeUiTest {
        val preference = TestPreference()
        val requests = mutableListOf<Boolean>()
        setContent {
            val scope = rememberCoroutineScope()
            val state = remember { PreferenceMutableState(preference, scope) }
            MaterialTheme {
                Column {
                    Components.Switch(preference = state, title = "Unavailable", enabled = false).Build()
                    Components.Switch(
                        preference = state,
                        title = "Set up",
                        onValue = { requests.add(it) }
                    ).Build()
                    Components.Switch(preference = state, title = "Immediate").Build()
                }
            }
        }

        onNodeWithText("Unavailable").assertIsNotEnabled().assertIsOff()
        onNodeWithText("Set up").performClick()
        assertEquals(listOf(true), requests)
        assertEquals(false, preference.get())
        onNodeWithText("Immediate").performClick()
        onNodeWithText("Immediate").assertIsOn()
        assertEquals(true, preference.get())
    }

    @Test
    fun compactReaderSettingsToggleFromTheLabel() = runComposeUiTest {
        val helper = LocalizeHelper()
        val changes = mutableListOf<Boolean>()
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLocalizeHelper provides helper) {
                    ReadingBreakSettingsCompact(false, 30, { changes.add(it) }, {})
                }
            }
        }
        onNodeWithText(helper.localize(Res.string.reading_break_reminder)).assertIsOff().performClick()
        assertEquals(listOf(true), changes)
    }

    @Test
    fun releasingAFullyDraggedThumbKeepsItAtTheDestination() = runComposeUiTest {
        val enabled = mutableStateOf(false)
        setContent {
            MaterialTheme {
                ReaderSwitch(enabled.value, { enabled.value = it }, Modifier.testTag("switch"))
            }
        }
        val button = onNodeWithTag("switch")
        button.assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
        mainClock.autoAdvance = false
        button.performTouchInput { swipe(Offset(14f, centerY), Offset(46f, centerY)) }
        mainClock.advanceTimeByFrame()
        button.assertIsOn()
        val pixels = button.captureToImage().toPixelMap()
        assertTrue(pixels[34, 24].luminance() > pixels[14, 24].luminance())
    }

    @Test
    fun choiceRowsPersistByDefaultAndDelegateWhenRequested() = runComposeUiTest {
        val preference = TestPreference()
        val requests = mutableListOf<Boolean>()
        val choices = mapOf(false to "Original", true to "Translated")
        setContent {
            val scope = rememberCoroutineScope()
            val state = remember { PreferenceMutableState(preference, scope) }
            MaterialTheme {
                Column(Modifier.width(300.dp)) {
                    ChipChoicePreference(preference = state, choices = choices, title = "Reader")
                    ChoicePreference(
                        preference = state,
                        choices = choices,
                        title = "Preview",
                        onValue = { requests.add(it) }
                    )
                }
            }
        }

        onNodeWithText("Reader").performClick()
        val translated = onNode(hasText("Translated") and isSelectable())
        translated.performClick()
        assertEquals(true, preference.get())
        onNodeWithText("Preview").performClick()
        translated.assertIsSelected()
        onNode(hasText("Original") and isSelectable()).performClick()
        assertEquals(listOf(false), requests)
        assertEquals(true, preference.get())
    }

    private class TestPreference : Preference<Boolean> {
        private val source = MutableStateFlow(false)

        override fun key() = "reader-switch-test"
        override fun get() = source.value
        override fun set(value: Boolean) { source.value = value }
        override fun isSet() = true
        override fun delete() { source.value = false }
        override fun defaultValue() = false
        override fun changes() = source
        override fun stateIn(scope: CoroutineScope) = source
    }
}
