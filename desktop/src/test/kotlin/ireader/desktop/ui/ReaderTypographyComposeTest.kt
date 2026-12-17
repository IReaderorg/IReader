package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import ireader.domain.models.fonts.CustomFont
import ireader.domain.models.prefs.PreferenceValues.PreferenceTextAlignment
import ireader.domain.models.reading.ReadingPreset
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.cancel
import ireader.i18n.resources.clear_search
import ireader.i18n.resources.decrease
import ireader.i18n.resources.delete_font_1
import ireader.i18n.resources.increase
import ireader.i18n.resources.no_results_found
import ireader.i18n.resources.text_align_center
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.reader.components.FontPicker
import ireader.presentation.ui.reader.components.ReaderTypographyControls
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

@OptIn(ExperimentalTestApi::class)
class ReaderTypographyComposeTest {
    @Test
    fun searchCoversLocalAndOnlineFontsAndKeepsSelectionAndDeletionSeparate() = runComposeUiTest {
        val strings = LocalizeHelper()
        val custom = CustomFont(id = "a", name = "My local font", filePath = "fixture", dateAdded = 0L)
        val remote = custom.copy(id = "b", name = "Lora", filePath = "", isSystemFont = true)
        val calls = mutableListOf<String>()
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    Box(Modifier.size(304.dp, 344.dp)) {
                        FontPicker(
                            selectedFontId = custom.id,
                            customFonts = persistentListOf(custom),
                            systemFonts = persistentListOf(remote),
                            onChoose = { calls += it.id },
                            onDeleteFont = { calls += "delete $it" }
                        )
                    }
                }
            }
        }
        val field = onNode(hasSetTextAction())
        field.assertIsNotFocused().performTextInput("Missing")
        onNodeWithText(strings.localize(Res.string.no_results_found)).assertIsDisplayed()
        onNodeWithText(custom.name).assertDoesNotExist()
        field.performTextReplacement("LOCAL")
        onNodeWithText(custom.name).assertIsDisplayed().assertIsSelected()
        onNodeWithText(remote.name).assertDoesNotExist()
        val remove = onNodeWithContentDescription(strings.localize(Res.string.delete_font_1))
        remove.assertHeightIsAtLeast(48.dp).performClick()
        runOnIdle { assertEquals(emptyList(), calls) }
        onNodeWithText(strings.localize(Res.string.cancel)).performClick()
        onNodeWithContentDescription(strings.localize(Res.string.clear_search)).performClick()
        onNodeWithText(remote.name).performScrollTo().performClick()
        runOnIdle { assertEquals(listOf(remote.id), calls) }
    }

    @Test
    fun presetsAlignmentAndFontControlsRemainAccessibleAtLargeScale() = runComposeUiTest {
        val strings = LocalizeHelper()
        val presets = ReadingPreset.getDefaultPresets(false).toImmutableList()
        val selected = mutableStateOf(presets.first())
        val size = mutableIntStateOf(8)
        val alignment = mutableStateOf(PreferenceTextAlignment.Left)
        val font = mutableStateOf("Lora")
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings, LocalDensity provides Density(1f, 1.35f)) {
                MaterialTheme {
                    Box(Modifier.size(320.dp, 700.dp)) {
                        ReaderTypographyControls(
                            presets = presets,
                            isActive = { it == selected.value },
                            onPreset = { selected.value = it },
                            fontName = font.value,
                            fontPicker = { dismiss -> TestFontPicker(font.value, { font.value = it }, dismiss) },
                            fontSize = size.value,
                            onDecrease = { size.value-- },
                            onIncrease = { size.value++ },
                            alignment = alignment.value,
                            onAlignment = { alignment.value = it }
                        ) { Text("Slider") }
                    }
                }
            }
        }
        onNodeWithText(presets.first().name).assertIsSelected()
        onNodeWithText(presets[1].name).performScrollTo().performClick().assertIsSelected()
        onNodeWithText(presets[1].description).assertIsDisplayed()
        onNodeWithText("Lora").performClick()
        onNode(hasSetTextAction()).assertIsDisplayed()
        onNodeWithText("Roboto").performScrollTo().performClick()
        onNode(hasSetTextAction()).assertDoesNotExist()
        onNodeWithText("Roboto").assertIsDisplayed().performClick()
        onNode(hasSetTextAction()).assertIsDisplayed()
        onNodeWithText("Lora").performScrollTo().performClick()
        onNode(hasSetTextAction()).assertDoesNotExist()
        val decrease = onNodeWithContentDescription(strings.localize(Res.string.decrease))
        decrease.assertIsNotEnabled()
        onNodeWithContentDescription(strings.localize(Res.string.increase))
            .assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).performClick()
        decrease.assertIsEnabled().performClick()
        val center = onNodeWithContentDescription(strings.localize(Res.string.text_align_center))
        center.assertIsDisplayed().assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).performClick()
        center.assertIsSelected()
        assertEquals(Role.RadioButton, center.fetchSemanticsNode().config[SemanticsProperties.Role])
        runOnIdle {
            assertEquals("Lora", font.value)
            assertEquals(8, size.value)
            assertEquals(PreferenceTextAlignment.Center, alignment.value)
        }
    }
}

@Composable
internal fun TestFontPicker(selected: String, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    FontPicker(
        modifier = Modifier.fillMaxSize(),
        selectedFontId = selected,
        customFonts = persistentListOf(),
        systemFonts = listOf("Lora", "Roboto", "Open Sans").map {
            CustomFont(id = it, name = it, filePath = "", isSystemFont = true, dateAdded = 0L)
        }.toImmutableList(),
        onChoose = {
            onSelect(it.id)
            onDismiss()
        },
        onDeleteFont = {}
    )
}
