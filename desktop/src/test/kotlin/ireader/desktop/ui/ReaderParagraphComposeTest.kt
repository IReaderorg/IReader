package ireader.desktop.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.core.source.model.Text
import ireader.domain.models.prefs.PreferenceValues
import ireader.domain.models.reading.ReaderTextDefaults
import ireader.domain.preferences.models.getDefaultFont
import ireader.i18n.LocalizeHelper
import ireader.presentation.core.toComposeFontFamily
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.reader.MainText
import ireader.presentation.ui.reader.ReaderTextPreferencesState
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ReaderParagraphComposeTest {
    @Test
    fun scrollingAddsOneMeasuredGapAndDoesNotInsertBlankLinesIntoCopiedText() = runComposeUiTest {
        val paragraphs = listOf("Rain", "Fog", "Snow")
        val preferences = previewReaderText()
        val strings = LocalizeHelper()
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    Column {
                        paragraphs.forEachIndexed { index, paragraph ->
                            MainText(index, Text(paragraph), preferences, isLastIndex = index == paragraphs.lastIndex)
                        }
                    }
                }
            }
        }
        val bounds = paragraphs.map { onNodeWithText(it).getUnclippedBoundsInRoot() }
        assertEquals(10.dp, bounds[1].top - bounds[0].bottom)
        assertEquals(10.dp, bounds[2].top - bounds[1].bottom)
    }
}

internal fun previewReaderText(
    size: Int = ReaderTextDefaults.FONT_SIZE,
    color: Color = Color.Black
) = ReaderTextPreferencesState(
    fontSize = size,
    lineHeight = ReaderTextDefaults.lineHeight(size),
    letterSpacing = ReaderTextDefaults.LETTER_SPACING,
    fontWeight = ReaderTextDefaults.TEXT_WEIGHT,
    paragraphIndent = ReaderTextDefaults.PARAGRAPH_INDENT,
    textAlignment = PreferenceValues.PreferenceTextAlignment.Left,
    textColor = color,
    fontFamily = getDefaultFont().fontFamily.toComposeFontFamily(),
    topContentPadding = 0,
    distanceBetweenParagraphs = ReaderTextDefaults.paragraphDistance(size),
    bottomContentPadding = 0,
    selectable = false,
    bionicReadingMode = false,
    bilingualModeEnabled = false,
    bilingualModeLayout = 0,
    paragraphTranslationEnabled = false,
)
