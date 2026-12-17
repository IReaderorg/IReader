package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import ireader.domain.models.prefs.PreferenceValues.PreferenceTextAlignment
import ireader.domain.models.reading.ReadingPreset
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.decrease
import ireader.i18n.resources.increase
import ireader.i18n.resources.text_align_center
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.reader.components.ReaderTypographyControls
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ReaderTypographyComposeTest {
    @Test
    fun presetsAlignmentAndFontControlsRemainAccessibleAtLargeScale() = runComposeUiTest {
        val strings = LocalizeHelper()
        val presets = ReadingPreset.getDefaultPresets(false)
        val selected = mutableStateOf(presets.first())
        val size = mutableStateOf(8)
        val alignment = mutableStateOf(PreferenceTextAlignment.Left)
        var opened = false
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings, LocalDensity provides Density(1f, 1.35f)) {
                MaterialTheme {
                    Box(Modifier.size(320.dp, 700.dp)) {
                        ReaderTypographyControls(
                            presets = presets,
                            isActive = { it == selected.value },
                            onPreset = { selected.value = it },
                            fontName = "Lora",
                            onFont = { opened = true },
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
        val decrease = onNodeWithContentDescription(strings.localize(Res.string.decrease))
        decrease.assertIsNotEnabled()
        onNodeWithContentDescription(strings.localize(Res.string.increase))
            .assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).performClick()
        decrease.assertIsEnabled().performClick()
        val center = onNodeWithContentDescription(strings.localize(Res.string.text_align_center))
        center.assertIsDisplayed().assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).performClick()
        center.assertIsSelected()
        runOnIdle {
            assertEquals(true, opened)
            assertEquals(8, size.value)
            assertEquals(PreferenceTextAlignment.Center, alignment.value)
        }
    }
}
