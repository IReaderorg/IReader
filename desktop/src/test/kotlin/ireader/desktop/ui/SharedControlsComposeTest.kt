package ireader.desktop.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.click
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.component.components.PreferenceRow
import ireader.presentation.ui.component.components.ReaderSwitchRow
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SharedControlsComposeTest {
    @Test
    fun slottedActionsHonorTheirPaletteInteractionSourceAndLongPress() = runComposeUiTest {
        val enabled = mutableStateOf(false)
        val source = MutableInteractionSource()
        val events = mutableListOf<String>()
        var isPressed = false
        var tint = Color.Unspecified
        setContent {
            MaterialTheme {
                val pressed = source.collectIsPressedAsState().value
                SideEffect { isPressed = pressed }
                AppIconButton(
                    modifier = Modifier.testTag("action"),
                    enabled = enabled.value,
                    interactionSource = source,
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = Color.Blue,
                        disabledContentColor = Color.Gray
                    ),
                    onClick = { events += "click" },
                    onLongClick = { events += "long" }
                ) {
                    val color = LocalContentColor.current
                    SideEffect { tint = color }
                    Box(Modifier.size(24.dp))
                }
            }
        }
        val action = onNodeWithTag("action")
        action.assertIsNotEnabled().assertWidthIsAtLeast(48.dp).performTouchInput { click() }
        assertEquals(Color.Gray, tint)
        enabled.value = true
        waitForIdle()
        assertEquals(Color.Blue, tint)
        action.performTouchInput { down(center) }
        waitForIdle()
        assertTrue(isPressed)
        action.performTouchInput { cancel() }
        action.performTouchInput { longClick() }
        action.performTouchInput { click() }
        assertEquals(listOf("long", "click"), events)
    }

    @Test
    fun settingsRowsKeepIndependentTrailingContentAndRespectNonClickableRows() = runComposeUiTest {
        val events = mutableListOf<String>()
        setContent {
            MaterialTheme {
                Column(Modifier.width(320.dp)) {
                    PreferenceRow(
                        title = "Storage",
                        subtitle = "Choose where books are saved",
                        onClick = { events += "row" },
                        onLongClick = { events += "long" },
                        action = { Text("Open") }
                    )
                    PreferenceRow(
                        modifier = Modifier.testTag("static"),
                        title = "Storage used",
                        clickable = false,
                        onClick = { events += "unexpected" },
                        action = {
                            AppIconButton(
                                modifier = Modifier.testTag("manage"),
                                onClick = { events += "manage" },
                                onLongClick = {}
                            ) { Text("Edit") }
                        }
                    )
                    ReaderSwitchRow("Auto download", false, { events += "switch" })
                }
            }
        }
        onNodeWithTag("static").assertHasNoClickAction()
        onNodeWithTag("manage").performTouchInput { click() }
        onNodeWithText("Open").assertIsDisplayed()
        val row = onNodeWithText("Storage").assertHeightIsAtLeast(48.dp)
        row.performTouchInput { click() }
        row.performTouchInput { longClick() }
        onNodeWithText("Auto download").performTouchInput { click() }
        assertEquals(listOf("manage", "row", "long", "switch"), events)
    }
}
