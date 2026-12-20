package ireader.presentation.ui.reader.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.FormatAlignLeft
import ireader.core.icons.automirrored.filled.FormatAlignRight
import ireader.core.icons.filled.Cloud
import ireader.core.icons.filled.CloudOff
import ireader.core.icons.filled.FormatAlignCenter
import ireader.core.icons.filled.FormatAlignJustify
import ireader.core.icons.filled.Key
import ireader.core.icons.filled.SmartToy
import ireader.core.icons.filled.Translate
import androidx.compose.foundation.layout.size

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ireader.domain.data.engines.TranslateEngine
import ireader.domain.models.prefs.PreferenceValues
import ireader.domain.models.theme.ReaderTheme
import ireader.domain.preferences.models.FontType
import ireader.domain.preferences.prefs.ReadingMode
import ireader.domain.utils.extensions.launchIO
import ireader.i18n.UiText
import ireader.presentation.core.toComposeColor
import ireader.presentation.ui.component.components.ColorPickerDialog
import ireader.i18n.localize
import ireader.i18n.resources.*
import ireader.i18n.resources.alignment
import ireader.i18n.resources.auto_translate_next_chapter
import ireader.i18n.resources.auto_translate_next_chapter_summary
import ireader.i18n.resources.autoscroll
import ireader.i18n.resources.background_color
import ireader.i18n.resources.background_webview_mode
import ireader.i18n.resources.bilingual_layout
import ireader.i18n.resources.bionic_reading
import ireader.i18n.resources.bottom
import ireader.i18n.resources.bypass_bot_detection_invisibly_without
import ireader.i18n.resources.colors
import ireader.i18n.resources.content_padding
import ireader.i18n.resources.continues
import ireader.i18n.resources.custom
import ireader.i18n.resources.custom_background_color
import ireader.i18n.resources.custom_brightness
import ireader.i18n.resources.custom_text_color
import ireader.i18n.resources.default_reading_mode_for_new_books
import ireader.i18n.resources.delete_custom_theme
import ireader.i18n.resources.disable
import ireader.i18n.resources.enable_bilingual_mode
import ireader.i18n.resources.font
import ireader.i18n.resources.font_size
import ireader.i18n.resources.font_weight
import ireader.i18n.resources.full
import ireader.i18n.resources.general
import ireader.i18n.resources.horizontal
import ireader.i18n.resources.immersive_mode
import ireader.i18n.resources.interval
import ireader.i18n.resources.left
import ireader.i18n.resources.letter
import ireader.i18n.resources.line
import ireader.i18n.resources.line_height
import ireader.i18n.resources.manage_glossary
import ireader.i18n.resources.margins
import ireader.i18n.resources.offset
import ireader.i18n.resources.origin_language
import ireader.i18n.resources.padding
import ireader.i18n.resources.page
import ireader.i18n.resources.paragraph
import ireader.i18n.resources.paragraph_distance
import ireader.i18n.resources.paragraph_indent
import ireader.i18n.resources.paragraph_translation_menu
import ireader.i18n.resources.partial
import ireader.i18n.resources.presents
import ireader.i18n.resources.preview
import ireader.i18n.resources.reader
import ireader.i18n.resources.reading_mode
import ireader.i18n.resources.right
import ireader.i18n.resources.save_custom_theme
import ireader.i18n.resources.screen_always_on
import ireader.i18n.resources.scrollIndicator
import ireader.i18n.resources.scroll_mode
import ireader.i18n.resources.scrollbar_mode
import ireader.i18n.resources.select
import ireader.i18n.resources.selectable_mode
import ireader.i18n.resources.show_reading_time
import ireader.i18n.resources.show_scrollbar
import ireader.i18n.resources.show_webView_during_fetching
import ireader.i18n.resources.target_language
import ireader.i18n.resources.text_align
import ireader.i18n.resources.text_align_center
import ireader.i18n.resources.text_align_justify
import ireader.i18n.resources.text_align_left
import ireader.i18n.resources.text_align_right
import ireader.i18n.resources.text_color_1
import ireader.i18n.resources.theme_was_deleted
import ireader.i18n.resources.theme_was_saved
import ireader.i18n.resources.top
import ireader.i18n.resources.translate_now
import ireader.i18n.resources.translating
import ireader.i18n.resources.translation_engine
import ireader.i18n.resources.translation_settings
import ireader.i18n.resources.tts_with_translated_text
import ireader.i18n.resources.use_translated_text_for_text
import ireader.i18n.resources.vertical
import ireader.i18n.resources.volume_key_navigation
import ireader.i18n.resources.width
import ireader.presentation.ui.component.components.Build
import ireader.presentation.ui.component.components.ChipChoicePreference
import ireader.presentation.ui.component.components.ChipPreference
import ireader.presentation.ui.component.components.Components
import ireader.presentation.ui.component.components.PreferenceRow
import ireader.presentation.ui.component.components.SwitchPreference
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.component.reusable_composable.MidSizeTextComposable
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.core.theme.ReaderTheme
import ireader.presentation.ui.reader.viewmodel.ReaderScreenViewModel
import ireader.presentation.core.NavigationRoutes
import kotlinx.coroutines.launch

import ireader.presentation.ui.component.animations.scrollToPageRespectingPolicy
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
    val pagerState = rememberPagerState(
        initialPage = 0,
        initialPageOffsetFraction = 0f
    ) {
      4  // Updated to 4 tabs
    }
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }

    val readerTab: TabItem = remember {
        TabItem(
            localizeHelper.localize(Res.string.reader)
        ) {
            ReaderScreenTab(vm, onTextAlign)
        }
    }
    val generalTab: TabItem = remember(onNavigate) {
        TabItem(
            localizeHelper.localize(Res.string.general)
        ) {
            GeneralScreenTab(vm, onNavigate = onNavigate)
        }
    }

    val colorTabItem = remember {
        TabItem(localizeHelper.localize(Res.string.colors)) {
            ColorScreenTab(vm, onChangeBrightness, onBackgroundChange)
        }
    }
    
    val fontsTabItem = remember {
        TabItem("Fonts") {
            FontPickerTab(vm)
        }
    }

    val tabs = remember {
        listOf<TabItem>(
            readerTab,
            generalTab,
            colorTabItem,
            fontsTabItem
        )
    }

    /** There is Some issue here were sheet content is not need , not sure why**/
    Column(modifier = Modifier.fillMaxSize()) {
        Tabs(libraryTabs = tabs, pagerState = pagerState)
        TabsContent(
            libraryTabs = tabs,
            pagerState = pagerState,
        )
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
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            // Reading Presets Section
            Text(
                text = localize(Res.string.reading_presets),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(vm.presets.size) { index ->
                    val preset = vm.presets[index]
                    val isSelected = vm.isPresetActive(preset)
                    
                    Button(
                        onClick = { vm.applyPreset(preset) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) 
                                MaterialTheme.colorScheme.primary 
                            else 
                                MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) 
                                    MaterialTheme.colorScheme.onPrimary 
                                else 
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = preset.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSelected) 
                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                                else 
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        item {
            // Font Size Control
            PreferenceRow(
                title = localizeHelper.localize(Res.string.font_size),
                action = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { vm.decreaseFontSize() },
                            enabled = vm.fontSize.value > 8
                        ) {
                            Text("-")
                        }
                        Text(
                            text = "${vm.fontSize.value}",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Button(
                            onClick = { vm.increaseFontSize() },
                            enabled = vm.fontSize.value < 40
                        ) {
                            Text("+")
                        }
                    }
                }
            )
        }
        
        item {
            // Font Picker Button
            PreferenceRow(
                title = localizeHelper.localize(Res.string.font),
                action = {
                    TextButton(onClick = { vm.toggleFontPicker() }) {
                        Text(vm.font.value.name)
                    }
                }
            )
        }
        
        item {
            PreferenceRow(
                title = localizeHelper.localize(Res.string.text_align),
                action = {
                    LazyRow {
                        item {
                            AppIconButton(
                                imageVector = Icons.AutoMirrored.Filled.FormatAlignLeft,
                                contentDescription = localize(Res.string.text_align_left),
                                onClick = {
                                    onTextAlign(PreferenceValues.PreferenceTextAlignment.Left)
                                },
                                tint = if (vm.textAlignment.value == PreferenceValues.PreferenceTextAlignment.Left) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                            )
                            AppIconButton(
                                imageVector = Icons.Default.FormatAlignCenter,
                                contentDescription = localize(Res.string.text_align_center),
                                onClick = {
                                    onTextAlign(PreferenceValues.PreferenceTextAlignment.Center)
                                },
                                tint = if (vm.textAlignment.value == PreferenceValues.PreferenceTextAlignment.Center) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                            )
                            AppIconButton(
                                imageVector = Icons.Default.FormatAlignJustify,
                                contentDescription = localize(Res.string.text_align_justify),
                                onClick = {
                                    onTextAlign(PreferenceValues.PreferenceTextAlignment.Justify)
                                },
                                tint = if (vm.textAlignment.value == PreferenceValues.PreferenceTextAlignment.Justify) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                            )
                            AppIconButton(
                                imageVector = Icons.AutoMirrored.Filled.FormatAlignRight,
                                contentDescription = localize(Res.string.text_align_right),
                                onClick = {
                                    onTextAlign(PreferenceValues.PreferenceTextAlignment.Right)
                                },
                                tint = if (vm.textAlignment.value == PreferenceValues.PreferenceTextAlignment.Right) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                            )
                        }

                    }
                }
            )
        }
        item {
            Components.Slider(
                preferenceAsInt = vm.fontSize,
                title = localizeHelper.localize(Res.string.font_size),
                trailingFormatter = { value -> "${value.toInt()} sp" },
                valueRange = ReaderSliderRanges.fontSize,
                onValueChange = {
                    // Real-time update - no need to make transparent
                    // The change is immediately reflected in the reader
                }
            ).Build()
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


data class TabItem(
    val name: String,
    val screen: @Composable () -> Unit
)


@OptIn(ExperimentalFoundationApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun Tabs(libraryTabs: List<TabItem>, pagerState: androidx.compose.foundation.pager.PagerState) {
    val scope = rememberCoroutineScope()
    androidx.compose.material3.PrimaryTabRow(
        selectedTabIndex = pagerState.currentPage,
    ) {
        libraryTabs.forEachIndexed { index, tab ->
            Tab(
                text = { MidSizeTextComposable(text = tab.name) },
                selected = pagerState.currentPage == index,
                onClick = {
                    scope.launch { pagerState.scrollToPageRespectingPolicy(index) }
                },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TabsContent(
    libraryTabs: List<TabItem>,
    pagerState: androidx.compose.foundation.pager.PagerState,
) {
    HorizontalPager(
        modifier = Modifier.fillMaxSize(),
        state = pagerState,
        pageSpacing = 0.dp,
        userScrollEnabled = true,
        reverseLayout = false,
        contentPadding = PaddingValues(0.dp),
        pageSize = PageSize.Fill,
        key = null,

        pageContent =  { page ->
            libraryTabs[page].screen()
        }
    )
}

fun Boolean.isTrue(): Int {
    return if (this) {
        1
    } else {
        0
    }
}

