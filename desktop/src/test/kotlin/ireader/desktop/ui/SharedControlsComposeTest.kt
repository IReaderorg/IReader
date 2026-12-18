package ireader.desktop.ui

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.component.components.Build
import ireader.presentation.ui.component.components.ChoicePreference
import ireader.presentation.ui.component.components.Components
import ireader.presentation.ui.component.components.IAlertDialog
import ireader.presentation.ui.component.components.PreferenceRow
import ireader.presentation.ui.component.components.ReaderButtonSurface
import ireader.presentation.ui.component.components.ReaderSurface
import ireader.presentation.ui.component.components.ReaderSwitchRow
import ireader.presentation.ui.component.components.buildComponentList
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.settings.components.SettingsItem
import ireader.presentation.ui.settings.components.SettingsItemWithTrailing
import ireader.presentation.ui.settings.components.SettingsSingleChoiceDialog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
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

    @Test
    fun choiceRowsKeepDescriptionsAndExposeTheActualSelection() = runComposeUiTest {
        val language = mutableStateOf("en")
        val options = mapOf("en" to "English", "de" to "Deutsch")
        val events = mutableListOf<String>()
        setContent {
            MaterialTheme {
                Column(Modifier.width(320.dp)) {
                    ChoicePreference(
                        preference = language,
                        choices = options,
                        title = "App language",
                        subtitle = "Restart to apply",
                        onShowDialog = { events += "show" },
                        onItemSelected = { events += "selected" }
                    )
                    ChoicePreference(
                        preference = "de",
                        choices = options,
                        title = "Translate to",
                        onValue = { events += it }
                    )
                }
            }
        }
        onNodeWithText("Restart to apply").assertIsDisplayed()
        onNodeWithText("App language").performClick()
        val english = onNode(hasText("English") and isSelectable())
        val german = onNode(hasText("Deutsch") and isSelectable())
        english.assertIsSelected()
        german.assertIsNotSelected().assertHeightIsAtLeast(48.dp).performClick()
        german.assertDoesNotExist()
        assertEquals("de", language.value)
        onNodeWithText("Translate to").performClick()
        german.assertIsSelected()
        english.performClick()
        english.assertDoesNotExist()
        assertEquals(listOf("show", "selected", "en"), events)
    }

    @Test
    fun settingsDialogReportsTheSelectedIndexEvenWithDuplicateLabels() = runComposeUiTest {
        val events = mutableListOf<String>()
        setContent {
            MaterialTheme {
                SettingsSingleChoiceDialog(
                    title = "Engine",
                    options = listOf("local", "cloud"),
                    selectedIndex = 1,
                    optionLabel = { "Engine option" },
                    onOptionSelected = { index, option -> events += "$index-$option" },
                    onDismiss = { events += "dismiss" }
                )
            }
        }
        val options = onAllNodes(hasText("Engine option") and isSelectable())
        options[1].assertIsSelected()
        options[0].assertIsNotSelected().performClick()
        assertEquals(listOf("0-local", "dismiss"), events)
    }

    @Test
    fun dialogSlotsInheritTheirOwnContentColors() = runComposeUiTest {
        val colors = mutableMapOf<String, Color>()
        setContent {
            MaterialTheme {
                IAlertDialog(
                    iconContentColor = Color.Red,
                    titleContentColor = Color.Blue,
                    textContentColor = Color.Green,
                    icon = {
                        val color = LocalContentColor.current
                        SideEffect { colors["icon"] = color }
                    },
                    title = {
                        val color = LocalContentColor.current
                        SideEffect { colors["title"] = color }
                    },
                    text = {
                        val color = LocalContentColor.current
                        SideEffect { colors["text"] = color }
                    }
                )
            }
        }
        waitForIdle()
        assertEquals(mapOf("icon" to Color.Red, "title" to Color.Blue, "text" to Color.Green), colors)
    }

    @Test
    fun componentRowsOnlyAdvertiseActionsTheyCanPerform() = runComposeUiTest {
        val events = mutableListOf<String>()
        val rows = buildComponentList {
            row("Unavailable", enabled = false, onClick = { events += "disabled" })
            row("Hidden", visible = false)
            row("Storage used", action = { Text("25 MB") })
            row("Translation", onClick = { events += "open" })
            row("Sources", onClick = { events += "open" }, onLongClick = { events += "menu" })
        }
        setContent {
            MaterialTheme {
                Column(Modifier.width(300.dp)) {
                    rows.forEach { it.Build() }
                    Components.row("Information").Build()
                    SettingsItemWithTrailing("Disk space") { Text("1 GB") }
                    SettingsItem("Advanced", onClick = { events += "advanced" })
                }
            }
        }

        onNodeWithText("Unavailable").assertIsNotEnabled().performTouchInput { click() }
        onNodeWithText("Hidden").assertDoesNotExist()
        onNodeWithText("Storage used").assertHasNoClickAction()
        onNodeWithText("25 MB").assertIsDisplayed()
        onNodeWithText("Information").assertHasNoClickAction()
        onNodeWithText("Disk space").assertHasNoClickAction()
        onNodeWithText("1 GB").assertIsDisplayed()
        onNodeWithText("Advanced").performClick()
        onNodeWithText("Translation")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsActions.OnLongClick))
            .performClick()
        onNodeWithText("Sources").performTouchInput { longClick() }
        assertEquals(listOf("advanced", "open", "menu"), events)
    }

    @Test
    fun sharedSurfacesUseFlatOpaqueMaterial3FillsInsteadOfGlassSheen() = runComposeUiTest {
        val backdrop = mutableStateOf(Color.Black)
        setContent {
            MaterialTheme {
                Column(Modifier.background(backdrop.value)) {
                    ReaderSurface(
                        modifier = Modifier.size(160.dp, 64.dp).testTag("surface"),
                        containerColor = Color.White,
                    ) {
                        Box(Modifier.size(160.dp, 64.dp))
                    }
                    ReaderButtonSurface(
                        modifier = Modifier.size(160.dp, 48.dp).testTag("button-default"),
                        emphasized = false,
                    ) {
                        Box(Modifier.size(160.dp, 48.dp))
                    }
                    ReaderButtonSurface(
                        modifier = Modifier.size(160.dp, 48.dp).testTag("button-emphasized"),
                        emphasized = true,
                    ) {
                        Box(Modifier.size(160.dp, 48.dp))
                    }
                }
            }
        }
        val surface = onNodeWithTag("surface").captureToImage().toPixelMap()
        assertEquals(Color.White, surface[80, 12], "Material 3 surface must remain opaque over dark backdrops")
        assertEquals(surface[80, 12], surface[80, 52], "Material 3 surface must be flat without glass gradient")

        val defaultBtn = onNodeWithTag("button-default").captureToImage().toPixelMap()
        val emphasizedBtn = onNodeWithTag("button-emphasized").captureToImage().toPixelMap()
        assertEquals(defaultBtn[40, 12], defaultBtn[120, 36], "Default button surface uses a flat Material 3 fill")
        assertEquals(Color.Black, defaultBtn[1, 1], "Rounded button surface clips sharp square corners")
        assertNotEquals(defaultBtn[80, 24], emphasizedBtn[80, 24], "Emphasized button surface uses distinct M3 token")
    }
}
