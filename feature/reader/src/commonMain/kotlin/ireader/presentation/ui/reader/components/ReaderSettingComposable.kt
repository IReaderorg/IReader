package ireader.presentation.ui.reader.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import ireader.domain.models.prefs.PreferenceValues
import ireader.domain.preferences.prefs.ReadingMode
import ireader.i18n.localize
import ireader.i18n.resources.*
import ireader.i18n.resources.alignment
import ireader.i18n.resources.autoscroll
import ireader.i18n.resources.bottom
import ireader.i18n.resources.content_padding
import ireader.i18n.resources.font
import ireader.i18n.resources.font_size
import ireader.i18n.resources.font_weight
import ireader.i18n.resources.interval
import ireader.i18n.resources.left
import ireader.i18n.resources.letter
import ireader.i18n.resources.line
import ireader.i18n.resources.line_height
import ireader.i18n.resources.margins
import ireader.i18n.resources.offset
import ireader.i18n.resources.padding
import ireader.i18n.resources.page
import ireader.i18n.resources.paragraph
import ireader.i18n.resources.paragraph_distance
import ireader.i18n.resources.paragraph_indent
import ireader.i18n.resources.reader
import ireader.i18n.resources.right
import ireader.i18n.resources.scrollIndicator
import ireader.i18n.resources.top
import ireader.i18n.resources.width
import ireader.presentation.ui.component.components.Build
import ireader.presentation.ui.component.components.Components
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.reader.viewmodel.ReaderScreenViewModel

import ireader.i18n.resources.Res

// The settings screen and the reader edit the same stored values.
object ReaderSliderRanges {
    val fontSize = 8f..180f
    val paragraphIndent = 0f..100f
    val paragraphDistance = 0f..10f
    val lineHeight = 22f..100f
    val autoScrollOffset = 1f..20f
}

/**
 * The footer clock is only offered where it is most useful: page mode hides the
 * scrolling layout, and immersive mode hides the system status-bar clock.
 */
internal fun shouldShowCurrentTimeToggle(readingMode: ReadingMode, immersiveMode: Boolean): Boolean =
    readingMode == ReadingMode.Page && immersiveMode

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReaderSettingMainLayout(
        modifier: Modifier = Modifier,
        vm: ReaderScreenViewModel,
        onFontSelected: (Int) -> Unit,
        onToggleAutoBrightness: () -> Unit,
        onChangeBrightness: (Float) -> Unit,
        onBackgroundChange: (themeId: Long) -> Unit,
        onTextAlign: (PreferenceValues.PreferenceTextAlignment) -> Unit,
        onNavigate: (String) -> Unit = {}
) {
    val reduced = remember(vm) { vm.readerPreferences.reducedAnimations().get() }
    ReaderSettingsPanel(reducedMotion = reduced, modifier = modifier) { page ->
        when (page) {
            0 -> ReaderScreenTab(vm, onTextAlign)
            1 -> GeneralScreenTab(vm, onNavigate = onNavigate)
            2 -> ColorScreenTab(vm, onChangeBrightness, onBackgroundChange)
            3 -> FontPickerTab(vm)
        }
    }
}

@Composable
fun ReaderScreenTab(
        vm: ReaderScreenViewModel,
        onTextAlign: (PreferenceValues.PreferenceTextAlignment) -> Unit
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    LazyColumn(
        verticalArrangement = Arrangement.Top,
        modifier = Modifier.fillMaxSize()
    ) {
        item(key = "reader-typography") {
            ReaderTypographyControls(
                presets = vm.presets,
                isActive = vm::isPresetActive,
                onPreset = vm::applyPreset,
                fontName = vm.font.value.name,
                onFont = vm::toggleFontPicker,
                fontSize = vm.fontSize.value,
                onDecrease = vm::decreaseFontSize,
                onIncrease = vm::increaseFontSize,
                alignment = vm.textAlignment.value,
                onAlignment = onTextAlign
            ) {
                Components.Slider(
                    preferenceAsInt = vm.fontSize,
                    title = localizeHelper.localize(Res.string.font_size),
                    trailingFormatter = { "${it.toInt()} sp" },
                    valueRange = ReaderSliderRanges.fontSize
                ).Build()
            }
        }
        item {
            Components.Slider(
                preferenceAsInt = vm.textWeight,
                title = localizeHelper.localize(Res.string.font_weight),
                trailingFormatter = { value -> value.toInt().toString() },
                valueRange = 1f..900F,
                onValueChange = {
                    // Real-time update - no need to make transparent
                }
            ).Build()
        }
        item {
            Components.Header(
                localizeHelper.localize(Res.string.paragraph)
            ).Build()
        }
        item {
            Components.Slider(
                preferenceAsInt = vm.paragraphsIndent,
                title = localizeHelper.localize(Res.string.paragraph_indent),
                trailingFormatter = { value -> value.toInt().toString() },
                valueRange = ReaderSliderRanges.paragraphIndent,
                onValueChange = {
                    // Real-time update
                }
            ).Build()
        }
        item {
            Components.Slider(
                preferenceAsInt = vm.distanceBetweenParagraphs,
                title = localizeHelper.localize(Res.string.paragraph_distance),
                trailingFormatter = { value -> value.toInt().toString() },
                valueRange = ReaderSliderRanges.paragraphDistance,
                onValueChange = {
                    // Real-time update
                }
            ).Build()
        }
        item {
            Components.Header(
                localizeHelper.localize(Res.string.line)
            ).Build()
        }
        item {
            Components.Slider(
                preferenceAsInt = vm.lineHeight,
                title = localizeHelper.localize(Res.string.line_height),
                trailingFormatter = { value -> "${value.toInt()} sp" },
                valueRange = ReaderSliderRanges.lineHeight,
                onValueChange = {
                    // Real-time update with smooth transition
                }
            ).Build()
        }
        item {
            Components.Header(
                localizeHelper.localize(Res.string.autoscroll)
            ).Build()
        }
        item {
            Components.Slider(
                preferenceAsLong = vm.autoScrollInterval,
                title = localizeHelper.localize(Res.string.interval),
                valueUnit = "ms",
                valueRange = 500.0F..10000.0F
            ).Build()
        }
        item {
            Components.Slider(
                preferenceAsInt = vm.autoScrollOffset,
                title = localizeHelper.localize(Res.string.offset),
                valueRange = ReaderSliderRanges.autoScrollOffset
            ).Build()
        }
        item {
            Components.Header(
                localizeHelper.localize(Res.string.scrollIndicator)
            ).Build()
        }
        item {
            Components.Slider(
                preferenceAsInt = vm.scrollIndicatorPadding,
                title = localizeHelper.localize(Res.string.padding),
                trailing = vm.scrollIndicatorPadding.lazyValue.toString(),
                valueRange = 0F..32F
            ).Build()
        }
        item {
            Components.Slider(
                preferenceAsInt = vm.scrollIndicatorWith,
                title = localizeHelper.localize(Res.string.width),
                trailing = vm.scrollIndicatorWith.lazyValue.toString(),
                valueRange = 0F..32F
            ).Build()
        }
        item {
            Components.Chip(
                preference = listOf(
                    localizeHelper.localize(Res.string.right),
                    localizeHelper.localize(Res.string.left),
                ),
                title = localizeHelper.localize(Res.string.alignment),
                onValueChange = {
                    when (it) {
                        0 -> vm.scrollIndicatorAlignment.value =
                            PreferenceValues.PreferenceTextAlignment.Right
                        1 -> vm.scrollIndicatorAlignment.value =
                            PreferenceValues.PreferenceTextAlignment.Left
                    }
                },
                selected = vm.scrollIndicatorAlignment.value.ordinal
            ).Build()
        }
        item {
            Components.Header(
                localizeHelper.localize(Res.string.margins)
            ).Build()
        }
        item {
            Components.Slider(
                preferenceAsInt = vm.topMargin,
                title = localizeHelper.localize(Res.string.top),
                trailing = vm.topMargin.lazyValue.toString(),
                valueRange = 0F..200F
            ).Build()
        }
        item {
            Components.Slider(
                preferenceAsInt = vm.bottomMargin,
                title = localizeHelper.localize(Res.string.bottom),
                trailing = vm.bottomMargin.lazyValue.toString(),
                valueRange = 0F..200F
            ).Build()
        }
        item {
            Components.Slider(
                preferenceAsInt = vm.leftMargin,
                title = localizeHelper.localize(Res.string.left),
                trailing = vm.leftMargin.lazyValue.toString(),
                valueRange = 0F..200F
            ).Build()
        }
        item {
            Components.Slider(
                preferenceAsInt = vm.rightMargin,
                title = localizeHelper.localize(Res.string.right),
                trailing = vm.rightMargin.lazyValue.toString(),
                valueRange = 0F..200F
            ).Build()
        }
        item {
            Components.Header(
                localizeHelper.localize(Res.string.content_padding)
            ).Build()
        }
        item {
            Components.Slider(
                preferenceAsInt = vm.topContentPadding,
                title = localizeHelper.localize(Res.string.top),
                trailing = vm.topContentPadding.lazyValue.toString(),
                valueRange = 0F..32F
            ).Build()
        }
        item {
            Components.Slider(
                preferenceAsInt = vm.bottomContentPadding,
                title = localizeHelper.localize(Res.string.bottom),
                trailing = vm.bottomContentPadding.lazyValue.toString(),
                valueRange = 0F..32F
            ).Build()
        }
        item {
            Components.Slider(
                preferenceAsInt = vm.betweenLetterSpaces,
                title = localizeHelper.localize(Res.string.letter),
                trailing = vm.betweenLetterSpaces.lazyValue.toString(),
                valueRange = 0F..32F
            ).Build()
        }
        item {
            Components.Space.Build()
        }

    }
}

fun Boolean.isTrue(): Int {
    return if (this) {
        1
    } else {
        0
    }
}

