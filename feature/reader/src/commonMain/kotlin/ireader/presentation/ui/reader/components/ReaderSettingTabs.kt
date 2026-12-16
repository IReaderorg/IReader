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


@Composable
fun GeneralScreenTab(
        vm: ReaderScreenViewModel,
        onNavigate: (String) -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    LazyColumn(
        verticalArrangement = Arrangement.Top,
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Components.Header(
                localizeHelper.localize(Res.string.translation_settings)
            ).Build()
        }
        item {
            // Requirements: 6.6, 6.7 - Use stable API to get and set translation engine preference
            val engines = vm.translationEnginesManager.getAvailableEngines()
            val engineChoices = engines.mapNotNull { source ->
                when (source) {
                    is ireader.domain.usecases.translate.TranslationEngineSource.BuiltIn -> 
                        source.engine.id to source.engine.engineName
                    is ireader.domain.usecases.translate.TranslationEngineSource.Plugin -> {
                        // Include plugin engines with their manifest ID hash as the engine ID
                        val pluginId = source.plugin.manifest.id.hashCode().toLong()
                        pluginId to "${source.plugin.manifest.name} (Plugin)"
                    }
                }
            }.toMap()
            
            ChipChoicePreference(
                preference = vm.translatorEngine,
                choices = engineChoices,
                title = localize(
                    Res.string.translation_engine
                )
            )
        }
        item {
            val currentEngine = remember(vm.translatorEngine.value) {
                vm.translationEnginesManager.get()
            }
            TranslationEngineStatusCard(
                engine = currentEngine,
                vm = vm
            )
        }
        item {
            val currentEngine = remember(vm.translatorEngine.value) {
                vm.translationEnginesManager.get()
            }
            val originChoices = remember(currentEngine) {
                val langs = currentEngine.supportedLanguages.associate { it.first to it.second }
                if (!langs.containsKey("auto")) {
                    mapOf("auto" to "Auto-detect") + langs
                } else {
                    langs
                }
            }
            ChipChoicePreference(
                preference = vm.translatorOriginLanguage,
                choices = originChoices,
                title = localize(
                    Res.string.origin_language
                )
            )
        }
        item {
            val currentEngine = remember(vm.translatorEngine.value) {
                vm.translationEnginesManager.get()
            }
            val targetChoices = remember(currentEngine) {
                currentEngine.supportedLanguages.associate { it.first to it.second }
            }
            ChipChoicePreference(
                preference = vm.translatorTargetLanguage,
                choices = targetChoices,
                title = localize(
                    Res.string.target_language
                )
            )
        }
        item {
            SwitchPreference(
                preference = vm.showTranslatedContent.value,
                title = "Show Translated Content",
                subtitle = "Display translated chapter text instead of original source text",
                onValueChange = { vm.showTranslatedContent.value = it }
            )
        }
        item {
            SwitchPreference(
                preference = vm.bilingualModeEnabled.value,
                title = "Bilingual Mode",
                subtitle = "Show original and translated text together",
                onValueChange = { vm.bilingualModeEnabled.value = it }
            )
        }
        item {
            SwitchPreference(
                preference = vm.autoTranslateNextChapter,
                title = localizeHelper.localize(Res.string.auto_translate_next_chapter),
                subtitle = localizeHelper.localize(Res.string.auto_translate_next_chapter_summary)
            )
        }
        
        item {
            val currentEngine = remember(vm.translatorEngine.value) {
                vm.translationEnginesManager.get()
            }
            // Android 17+ (issue #295): rationale + Nearby devices request
            // before translating to a LAN endpoint; proceeds immediately otherwise.
            val requestLocalNetworkPermission = ireader.presentation.core.ui.rememberLocalNetworkPermissionRequest(
                url = vm.translationEndpointUrl
            )
            var pendingForceRetranslate by remember { androidx.compose.runtime.mutableStateOf(false) }
            val translateWithPermission = ireader.presentation.core.ui.rememberLocalNetworkPermissionWithRationale(
                url = vm.translationEndpointUrl,
                requestPermission = requestLocalNetworkPermission,
                onProceed = { vm.translateCurrentChapter(forceRetranslate = pendingForceRetranslate) }
            )
            TranslateButton(
                onClick = { forceRetranslate ->
                    pendingForceRetranslate = forceRetranslate
                    translateWithPermission()
                },
                isTranslating = vm.translationViewModel.isTranslating,
                translationProgress = vm.translationViewModel.translationProgress,
                engine = currentEngine,
                vm = vm
            )
        }
        
        // Glossary button
        item {
            PreferenceRow(
                onClick = {
                    vm.loadGlossary()
                    vm.translationViewModel.translationState.showGlossaryDialog = true
                },
                title = localizeHelper.localize(Res.string.manage_glossary)
            )
        }
        
        item {
            Components.Header(
                "Reading Settings"
            ).Build()
        }
        item {
            val isDesktop = ireader.domain.di.getPlatformType() == ireader.domain.services.platform.PlatformType.DESKTOP
            val modeChoices = listOf(
                localizeHelper.localize(Res.string.page),
                localizeHelper.localize(Res.string.continues),
                "Infinite",
            )
            val currentMode = vm.readingMode.value
            val selectedOrdinal = when (currentMode) {
                ReadingMode.Page -> 0
                ReadingMode.Continues -> 1
                ReadingMode.InfiniteScroll -> 2
            }
            ChipPreference(
                preference = modeChoices,
                selected = selectedOrdinal,
                onValueChange = {
                    val mode = when (it) {
                        0 -> ReadingMode.Page
                        1 -> ReadingMode.Continues
                        2 -> ReadingMode.InfiniteScroll
                        else -> ReadingMode.Continues
                    }
                    vm.readingMode.value = mode
                    vm.readerPreferences.setActiveReadingMode(mode)
                },
                title = localizeHelper.localize(Res.string.scroll_mode)
            )
        }
        item {
            Components.Header(
                "Display Settings"
            ).Build()
        }
        item {
            ChipPreference(
                preference = listOf(
                    localizeHelper.localize(Res.string.full),
                    localizeHelper.localize(Res.string.partial),
                    localizeHelper.localize(Res.string.disable),
                ),
                selected = vm.isScrollIndicatorDraggable.value.ordinal,
                onValueChange = {
                    vm.isScrollIndicatorDraggable.value =
                        PreferenceValues.ScrollbarSelectionMode.valueOf(it)
                },
                title = localizeHelper.localize(Res.string.scrollbar_mode)
            )
        }
        item {
            SwitchPreference(
                preference = vm.autoScrollMode,
                title = localizeHelper.localize(Res.string.autoscroll),
                onValueChange = { vm.autoScrollMode = it }
            )
        }
        item {
            SwitchPreference(
                preference = vm.immersiveMode,
                title = localizeHelper.localize(Res.string.immersive_mode),
                subtitle = "Hide system status/navigation bars and controls while reading. Tap center to reveal."
            )
        }
        if (shouldShowCurrentTimeToggle(vm.readingMode.value, vm.immersiveMode.value)) {
            item {
                SwitchPreference(
                    preference = vm.showCurrentTime,
                    title = localizeHelper.localize(Res.string.show_current_time),
                    subtitle = "Display the current time in the page mode footer"
                )
            }
        }
        item {
            SwitchPreference(
                preference = vm.bionicReadingMode,
                title = localizeHelper.localize(Res.string.bionic_reading),
            )
        }
        item {
            SwitchPreference(
                preference = vm.webViewIntegration,
                title = localizeHelper.localize(Res.string.show_webView_during_fetching),
            )
        }
        if (vm.webViewIntegration.value) {
            item {
                SwitchPreference(
                    preference = vm.webViewBackgroundMode,
                    title = localizeHelper.localize(Res.string.background_webview_mode),
                    subtitle = localizeHelper.localize(Res.string.bypass_bot_detection_invisibly_without)
                )
            }
        }
        item {
            SwitchPreference(
                preference = vm.screenAlwaysOn,
                title = localizeHelper.localize(Res.string.screen_always_on),
            )
        }
        item {
            SwitchPreference(
                preference = vm.selectableMode,
                title = localizeHelper.localize(Res.string.selectable_mode),
            )
        }
        item {
            SwitchPreference(
                preference = vm.showScrollIndicator,
                title = localizeHelper.localize(Res.string.show_scrollbar),
            )
        }
        item {
            SwitchPreference(
                preference = vm.showReadingTimeIndicator,
                title = localizeHelper.localize(Res.string.show_reading_time),
            )
        }
        item {
            SwitchPreference(
                preference = vm.volumeKeyNavigation,
                title = localizeHelper.localize(Res.string.volume_key_navigation),
            )
        }
        if (vm.volumeKeyNavigation.value) {
            item {
                SwitchPreference(
                    preference = vm.volumeKeyInverted,
                    title = localizeHelper.localize(Res.string.invert_volume_keys),
                )
            }
        }
        item {
            SwitchPreference(
                preference = vm.paragraphTranslationEnabled,
                title = localizeHelper.localize(Res.string.paragraph_translation_menu),
            )
        }
        item {
            Components.Header(
                "Performance"
            ).Build()
        }
        item {
            // Reduced animations toggle for older devices
            SwitchPreference(
                preference = vm.readerPreferences.reducedAnimations().get(),
                title = localizeHelper.localize(Res.string.reduced_animations),
                subtitle = localizeHelper.localize(Res.string.disable_animations_for_better_performance),
                onValueChange = { enabled ->
                    vm.readerPreferences.reducedAnimations().set(enabled)
                }
            )
        }
        item {
            Components.Header(
                "Text Replacement"
            ).Build()
        }
        item {
            PreferenceRow(
                title = "Manage Text Replacements",
                subtitle = "Replace text patterns (e.g., 'khan' → 'khaaan')",
                onClick = {
                    onNavigate(ireader.presentation.core.NavigationRoutes.textReplacement)
                }
            )
        }
        item {
            Components.Header(
                "Text-to-Speech Settings"
            ).Build()
        }
        item {
            SwitchPreference(
                preference = vm.useTTSWithTranslatedText,
                title = localizeHelper.localize(Res.string.tts_with_translated_text),
                subtitle = localizeHelper.localize(Res.string.use_translated_text_for_text)
            )
        }
        item {
            Components.Header(
                "Bilingual Mode"
            ).Build()
        }
        item {
            SwitchPreference(
                preference = vm.bilingualModeEnabled,
                title = localizeHelper.localize(Res.string.enable_bilingual_mode)
            )
        }
        item {
            ChipPreference(
                preference = listOf(
                    "Side by Side",
                    "Paragraph by Paragraph",
                ),
                selected = vm.bilingualModeLayout.value,
                onValueChange = {
                    vm.switchBilingualLayout()
                },
                title = localizeHelper.localize(Res.string.bilingual_layout)
            )
        }
        item {
            Components.Header(
                "Actions"
            ).Build()
        }
        item {
            PreferenceRow(
                onClick = {
                    vm.enterCopyMode()
                },
                title = "Copy Quote",
                subtitle = "Enable text selection to copy quotes from this chapter"
            )
        }
        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun ColorScreenTab(
        vm: ReaderScreenViewModel,
        onChangeBrightness: (Float) -> Unit,
        onBackgroundChange: (themeId: Long) -> Unit,
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    val scope = rememberCoroutineScope()
    var showBackgroundColorPicker by remember { mutableStateOf(false) }
    var showTextColorPicker by remember { mutableStateOf(false) }
    
    LazyColumn(
        modifier = androidx.compose.ui.Modifier
            .fillMaxSize()
    ) {
        item {
            Components.Dynamic {
                Spacer(modifier = Modifier.height(16.dp))
            }.Build()
        }
        item {
            Components.Switch(
                preference = vm.autoBrightnessMode,
                title = localizeHelper.localize(Res.string.custom_brightness),
            ).Build()
        }
        item {
            Components.Dynamic {
                BrightnessSliderComposable(
                    viewModel = vm,
                    onChangeBrightness = onChangeBrightness
                )
            }.Build()
        }
        item {
            Components.Dynamic {
                ReaderBackgroundComposable(
                    viewModel = vm,
                    onBackgroundChange = { id ->
                        onBackgroundChange(id)
                        vm.readerThemeSavable = false
                    },
                    themes = vm.readerColors,
                )
            }.Build()
        }
        
        item {
            ireader.presentation.ui.reader.ReaderBackdropSettings(vm)
        }

        // Custom Background Color Picker
        item {
            Components.Dynamic {
                Spacer(modifier = Modifier.height(8.dp))
            }.Build()
        }
        item {
            Components.Dynamic {
                PreferenceRow(
                    title = localizeHelper.localize(Res.string.background_color),
                    subtitle = localizeHelper.localize(Res.string.custom_background_color),
                    onClick = {
                        showBackgroundColorPicker = true
                    }
                )
            }.Build()
        }
        
        // Custom Text Color Picker
        item {
            Components.Dynamic {
                PreferenceRow(
                    title = localizeHelper.localize(Res.string.text_color_1),
                    subtitle = localizeHelper.localize(Res.string.custom_text_color),
                    onClick = {
                        showTextColorPicker = true
                    }
                )
            }.Build()
        }
        
        item {
            Components.Dynamic {
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (vm.readerThemeSavable) {
                        TextButton(onClick = {
                            vm.readerThemeSavable = false
                            scope.launchIO {
                                vm.readerThemeRepository.insert(
                                    ReaderTheme(
                                        backgroundColor = vm.backgroundColor.value.toArgb(),
                                        onTextColor = vm.textColor.value.toArgb(),
                                    )
                                )
                                vm.showSnackBar(UiText.MStringResource(Res.string.theme_was_saved))
                            }
                        }) {
                            MidSizeTextComposable(text = localizeHelper.localize(Res.string.save_custom_theme))
                        }
                    } else if (!vm.readerTheme.value.isDefault) {
                        TextButton(onClick = {
                            scope.launchIO {
                                vm.readerThemeRepository.delete(
                                    vm.readerTheme.value.ReaderTheme()
                                )
                                vm.showSnackBar(UiText.MStringResource(Res.string.theme_was_deleted))
                            }
                        }) {
                            MidSizeTextComposable(text = localizeHelper.localize(Res.string.delete_custom_theme))
                        }
                    }
                }
            }.Build()
        }
        item {
            Components.Space.Build()
        }
    }
    
    // Background Color Picker Dialog
    if (showBackgroundColorPicker) {
        ColorPickerDialog(
            title = { Text(localizeHelper.localize(Res.string.background_color)) },
            onDismissRequest = { showBackgroundColorPicker = false },
            onSelected = { color ->
                vm.settingsViewModel.setReaderBackgroundColor(color)
                vm.readerThemeSavable = true
                showBackgroundColorPicker = false
            },
            initialColor = vm.backgroundColor.value.toComposeColor(),
        )
    }
    
    // Text Color Picker Dialog
    if (showTextColorPicker) {
        ColorPickerDialog(
            title = { Text(localizeHelper.localize(Res.string.text_color_1)) },
            onDismissRequest = { showTextColorPicker = false },
            onSelected = { color ->
                vm.settingsViewModel.setReaderTextColor(color)
                vm.readerThemeSavable = true
                showTextColorPicker = false
            },
            initialColor = vm.textColor.value.toComposeColor(),
        )
    }
}

