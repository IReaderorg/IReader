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


@Composable
fun TranslationEngineStatusCard(
    engine: TranslateEngine,
    vm: ReaderScreenViewModel
) {
    val currentKey = when (engine.id) {
        2L -> vm.openAIApiKey.value
        3L -> vm.deepSeekApiKey.value
        8L -> vm.geminiApiKey.value
        9L -> vm.openRouterApiKey.value
        10L -> vm.nvidiaApiKey.value
        13L -> vm.claudeApiKey.value
        else -> null
    }

    var showKeyInputDialog by remember { mutableStateOf(false) }
    var tempKey by remember(currentKey) { mutableStateOf(currentKey ?: "") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        ),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (engine.supportsAI) Icons.Default.SmartToy else if (engine.isOffline) Icons.Default.CloudOff else Icons.Default.Cloud,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = engine.engineName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (engine.supportsAI) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = if (engine.supportsAI) "AI Engine" else if (engine.isOffline) "Offline" else "Online Free",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        color = if (engine.supportsAI) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            if (engine.requiresApiKey) {
                val isSet = !currentKey.isNullOrBlank()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = null,
                            tint = if (isSet) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isSet) "API Key Set (${currentKey.take(4)}...)" else "API Key Required",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSet) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    TextButton(
                        onClick = { showKeyInputDialog = true },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(if (isSet) "Change Key" else "Set Key")
                    }
                }
            }
        }
    }

    if (showKeyInputDialog) {
        AlertDialog(
            onDismissRequest = { showKeyInputDialog = false },
            title = { Text("Set ${engine.engineName} API Key") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = localize(Res.string.enter_your_api_key_below_the_key_is_saved_locall),
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = tempKey,
                        onValueChange = { tempKey = it },
                        label = { Text(localize(Res.string.api_key)) },
                        placeholder = { Text("sk-...") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val key = tempKey.trim()
                        when (engine.id) {
                            2L -> vm.openAIApiKey.value = key
                            3L -> vm.deepSeekApiKey.value = key
                            8L -> vm.geminiApiKey.value = key
                            9L -> vm.openRouterApiKey.value = key
                            10L -> vm.nvidiaApiKey.value = key
                            13L -> vm.claudeApiKey.value = key
                        }
                        showKeyInputDialog = false
                    }
                ) {
                    Text(localize(Res.string.save_key))
                }
            },
            dismissButton = {
                TextButton(onClick = { showKeyInputDialog = false }) {
                    Text(localize(Res.string.cancel))
                }
            }
        )
    }
}

@Composable
fun TranslateButton(
    onClick: (forceRetranslate: Boolean) -> Unit,
    isTranslating: Boolean,
    translationProgress: Float,
    engine: TranslateEngine,
    vm: ReaderScreenViewModel,
) {
    val successState = vm.state.value as? ireader.presentation.ui.reader.viewmodel.ReaderState.Success
    val hasExistingTranslation = successState?.hasTranslation == true

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isTranslating) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Translating with ${engine.engineName}...",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${(translationProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                LinearProgressIndicator(
                    progress = { translationProgress },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                )
            } else {
                Button(
                    onClick = { onClick(false) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (hasExistingTranslation) "Re-translate Chapter" else "Translate Chapter Now",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }

                if (hasExistingTranslation) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "✓ Translation ready",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        TextButton(
                            onClick = { onClick(true) },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(localize(Res.string.force_cloud_refresh), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}



/**
 * Font Picker Tab for selecting custom fonts and Google Fonts
 */
@Composable
fun FontPickerTab(
    vm: ReaderScreenViewModel,
    onSelect: () -> Unit = {}
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    
    // Convert Google Fonts list to CustomFont format for display
    val googleFonts = remember(vm.fonts) {
        vm.fonts.map { fontName ->
            ireader.domain.models.fonts.CustomFont(
                id = "google_${fontName.lowercase().replace(" ", "_")}",
                name = fontName,
                filePath = "", // Empty for Google Fonts
                isSystemFont = true,
                dateAdded = 0L
            )
        }
    }
    
    // Determine the currently selected font ID
    // Check both the selectedFontId (for custom fonts) and the font preference (for Google Fonts)
    val fontPref = vm.font
    val currentSelectedId = remember(vm.selectedFontId.value, fontPref.value) {
        val customFontId = vm.selectedFontId.value
        val googleFontName = fontPref.value.name
        
        when {
            customFontId.isNotEmpty() -> customFontId
            googleFontName.isNotEmpty() -> "google_${googleFontName.lowercase().replace(" ", "_")}"
            else -> ""
        }
    }

    
    FontPicker(
        selectedFontId = currentSelectedId,
        customFonts = vm.customFonts,
        systemFonts = googleFonts, // Use Google Fonts as system fonts
        onFontSelected = { fontId ->
            // If it's a Google Font, download and apply it asynchronously
            if (fontId.startsWith("google_")) {
                val fontName = googleFonts.find { it.id == fontId }?.name
                if (fontName != null) {
                    vm.selectGoogleFont(fontName)
                }
            } else {
                // Custom font - clear Google Font preference and set custom font
                vm.platformUiPreferences.font().set(
                    ireader.domain.preferences.models.FontType(
                        name = "Default",
                        fontFamily = ireader.domain.models.common.FontFamilyModel.Default
                    )
                )
                vm.selectFont(fontId)
            }
            onSelect()
        },
        onImportFont = { /* Import button removed */ },
        onDeleteFont = { fontId ->
            vm.deleteFont(fontId)
        },
        isLoading = vm.fontsLoading,
        modifier = Modifier.fillMaxSize()
    )
}


/**
 * Content Filter Patterns Editor
 * Allows users to add/edit regex patterns to remove unwanted text from chapters.
 */
@Composable
fun ContentFilterPatternsEditor(
    patterns: String,
    onPatternsChange: (String) -> Unit,
    contentFilterUseCase: ireader.domain.usecases.reader.ContentFilterUseCase,
    modifier: Modifier = Modifier
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    var editedPatterns by remember { mutableStateOf(patterns) }
    var testText by remember { mutableStateOf("") }
    var testResult by remember { mutableStateOf<String?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }
    
    androidx.compose.runtime.LaunchedEffect(patterns) {
        editedPatterns = patterns
    }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        val hasValidationError = validationError != null
        val errorText = validationError ?: ""
        androidx.compose.material3.OutlinedTextField(
            value = editedPatterns,
            onValueChange = { newValue: String ->
                editedPatterns = newValue
                val lines = newValue.split("\n").filter { line -> line.isNotBlank() }
                val errors = lines.mapNotNull { pattern ->
                    contentFilterUseCase.validatePattern(pattern.trim())?.let { err -> "$pattern: $err" }
                }
                validationError = if (errors.isNotEmpty()) errors.joinToString("\n") else null
            },
            label = { Text(localizeHelper.localize(Res.string.regex_patterns_one_per_line)) },
            placeholder = { Text(localizeHelper.localize(Res.string.use_arrow_keyschapternadchapternread_more_at)) },
            modifier = Modifier.fillMaxWidth().height(150.dp),
            isError = hasValidationError,
            supportingText = if (hasValidationError) {
                { Text(errorText, color = MaterialTheme.colorScheme.error) }
            } else null,
            maxLines = 8
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = {
                    if (validationError == null) {
                        onPatternsChange(editedPatterns)
                    }
                },
                enabled = validationError == null && editedPatterns != patterns
            ) {
                Text(localizeHelper.localize(Res.string.save_patterns))
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = localizeHelper.localize(Res.string.test_filter),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        androidx.compose.material3.OutlinedTextField(
            value = testText,
            onValueChange = { newValue: String -> testText = newValue },
            label = { Text(localizeHelper.localize(Res.string.sample_text)) },
            placeholder = { Text(localizeHelper.localize(Res.string.paste_text_to_test_the_filter)) },
            modifier = Modifier.fillMaxWidth().height(80.dp),
            maxLines = 3
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = {
                    testResult = contentFilterUseCase.testPatterns(testText, editedPatterns)
                },
                enabled = testText.isNotBlank() && editedPatterns.isNotBlank()
            ) {
                Text(localizeHelper.localize(Res.string.test))
            }
            
            val hasTestResult = testResult != null
            if (hasTestResult) {
                TextButton(onClick = { testResult = null }) {
                    Text(localizeHelper.localize(Res.string.clear_1))
                }
            }
        }
        
        val currentTestResult: String? = testResult
        if (currentTestResult != null) {
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = localizeHelper.localize(Res.string.result),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            val isEmpty = currentTestResult.isEmpty()
            val resultText: String = if (isEmpty) "(empty - all text removed)" else currentTestResult
            val resultColor = if (isEmpty) 
                MaterialTheme.colorScheme.error 
            else 
                MaterialTheme.colorScheme.onSurfaceVariant
            
            androidx.compose.material3.Surface(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = resultText,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = resultColor
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = localizeHelper.localize(Res.string.tip_use_regex_patterns_to_remove_unwanted_textn) +
                   "• .* = any characters\n" +
                   "• (?:A|B) = A or B\n" +
                   "• \\\\[ and \\\\] = literal brackets\n\n" +
                   "Examples:\n" +
                   "• \"Use arrow keys.*chapter\" - navigation hints\n" +
                   "• \"(?:A|D|←|→).*chapter\" - keyboard shortcuts\n" +
                   "• \"Read more at.*\" - promotions\n" +
                   "• \"\\\\[TL:.*?\\\\]\" - translator notes",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
    }
}
