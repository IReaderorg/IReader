package ireader.presentation.ui.tts.components
import ireader.presentation.ui.component.components.IReaderSlider

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.FormatAlignLeft
import ireader.core.icons.automirrored.filled.FormatAlignRight
import ireader.core.icons.filled.Close
import ireader.core.icons.filled.FormatAlignCenter
import ireader.core.icons.filled.FormatAlignJustify
import ireader.core.icons.filled.RecordVoiceOver
import ireader.core.icons.filled.Settings


import androidx.compose.material3.DrawerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ireader.i18n.resources.Res
import ireader.i18n.resources.auto_next_chapter_1
import ireader.i18n.resources.color_theme
import ireader.i18n.resources.current_engine
import ireader.i18n.resources.immersive_mode
import ireader.i18n.resources.playback
import ireader.i18n.resources.read_translated_text
import ireader.i18n.resources.select_voice
import ireader.i18n.resources.text_alignment
import ireader.i18n.resources.tts_engine
import ireader.i18n.resources.tts_immersive_summary
import ireader.i18n.resources.tts_pause_on_exit
import ireader.i18n.resources.tts_pause_on_exit_summary
import ireader.i18n.resources.tts_settings
import ireader.i18n.resources.use_coqui_tts
import ireader.i18n.resources.use_custom_colors
import ireader.i18n.resources.voice
import ireader.presentation.ui.component.components.ColorPickerDialog
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.domain.utils.formatMultiplier
import ireader.i18n.localize
import ireader.i18n.resources.settings
import ireader.i18n.resources.background
import ireader.i18n.resources.color_for_non_current_paragraphs
import ireader.i18n.resources.current_paragraph_color
import ireader.i18n.resources.current_paragraph_highlight
import ireader.i18n.resources.manage_text_replacements
import ireader.i18n.resources.other_text_color
import ireader.i18n.resources.replace_text_patterns_e_g_khan_khaaan
import ireader.i18n.resources.set_to_transparent_to_disable_highlighting

/**
 * TTS Settings Drawer - Right-side drawer containing all TTS settings
 * Replaces the TTSSettingsPanelCommon overlay
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TTSSettingsDrawer(
    drawerState: DrawerState,
    useCustomColors: Boolean,
    customBackgroundColor: Color,
    customTextColor: Color,
    currentParagraphColor: Color,
    currentParagraphHighlightColor: Color,
    otherTextColor: Color,
    fontSize: Int,
    textAlignment: TextAlign,
    sleepModeEnabled: Boolean,
    sleepTimeMinutes: Int,
    speechSpeed: Float,
    speechPitch: Float,
    autoNextChapter: Boolean,
    pauseOnExit: Boolean,
    pageMode: Boolean,
    immersiveMode: Boolean,
    useGradioTTS: Boolean,
    currentEngineName: String,
    readTranslatedText: Boolean,
    hasTranslation: Boolean,
    sentenceHighlightEnabled: Boolean,
    contentFilterEnabled: Boolean,
    contentFilterPatterns: String,
    onUseCustomColorsChange: (Boolean) -> Unit,
    onBackgroundColorChange: (Color) -> Unit,
    onTextColorChange: (Color) -> Unit,
    onCurrentParagraphColorChange: (Color) -> Unit,
    onCurrentParagraphHighlightColorChange: (Color) -> Unit,
    onOtherTextColorChange: (Color) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onTextAlignmentChange: (TextAlign) -> Unit,
    onSleepModeChange: (Boolean) -> Unit,
    onSleepTimeChange: (Int) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onPitchChange: (Float) -> Unit,
    onAutoNextChange: (Boolean) -> Unit,
    onPauseOnExitChange: (Boolean) -> Unit,
    onCoquiTTSChange: (Boolean) -> Unit,
    onReadTranslatedTextChange: (Boolean) -> Unit,
    onSentenceHighlightChange: (Boolean) -> Unit,
    onPageModeChange: (Boolean) -> Unit,
    onImmersiveModeChange: (Boolean) -> Unit,
    onContentFilterEnabledChange: (Boolean) -> Unit,
    onContentFilterPatternsChange: (String) -> Unit,
    onOpenEngineSettings: () -> Unit,
    onSelectVoice: () -> Unit,
    onNavigateToTextReplacement: () -> Unit,
    onClose: () -> Unit,
    content: @Composable () -> Unit
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier
            ) {
                val scrollState = rememberScrollState()
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = localizeHelper.localize(Res.string.tts_settings),
                            style = MaterialTheme.typography.headlineSmall
                        )
                        IconButton(onClick = onClose) {
                            Icon(Icons.Default.Close, "Close")
                        }
                    }
                    
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    
                    // Scrollable settings
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(scrollState),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // TTS Engine
                        SettingSection(title = localizeHelper.localize(Res.string.tts_engine)) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = localizeHelper.localize(Res.string.current_engine),
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = currentEngineName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    OutlinedButton(onClick = onOpenEngineSettings) {
                                        Icon(
                                            Icons.Default.Settings,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(localize(Res.string.settings), style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                
                                HorizontalDivider()
                                
                                SettingRow(
                                    title = localizeHelper.localize(Res.string.use_coqui_tts),
                                    subtitle = if (useGradioTTS) "High-quality neural TTS" else "System TTS",
                                    checked = useGradioTTS,
                                    onCheckedChange = onCoquiTTSChange
                                )
                            }
                        }
                        
                        // Voice Selection
                        SettingSection(title = localizeHelper.localize(Res.string.voice)) {
                            OutlinedButton(
                                onClick = onSelectVoice,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RecordVoiceOver,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(localizeHelper.localize(Res.string.select_voice))
                            }
                        }
                        
                        // Speed
                        SettingSection(title = "Speed: ${formatMultiplier(speechSpeed)}") {
                            IReaderSlider(
                                value = speechSpeed,
                                onValueChange = onSpeedChange,
                                valueRange = 0.5f..2.0f,
                                steps = 14
                            )
                        }
                        
                        // Pitch
                        SettingSection(title = "Pitch: ${formatMultiplier(speechPitch)}") {
                            IReaderSlider(
                                value = speechPitch,
                                onValueChange = onPitchChange,
                                valueRange = 0.5f..2.0f,
                                steps = 14
                            )
                        }
                        
                        // Playback
                        SettingSection(title = localizeHelper.localize(Res.string.playback)) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SettingRow(
                                    title = localizeHelper.localize(Res.string.auto_next_chapter_1),
                                    subtitle = "Play next chapter automatically",
                                    checked = autoNextChapter,
                                    onCheckedChange = onAutoNextChange
                                )

                                HorizontalDivider()

                                SettingRow(
                                    title = localizeHelper.localize(Res.string.tts_pause_on_exit),
                                    subtitle = localizeHelper.localize(Res.string.tts_pause_on_exit_summary),
                                    checked = pauseOnExit,
                                    onCheckedChange = onPauseOnExitChange
                                )
                                
                                HorizontalDivider()
                                
                                SettingRow(
                                    title = localizeHelper.localize(Res.string.read_translated_text),
                                    subtitle = if (readTranslatedText) "Reading translated" else "Reading original",
                                    checked = readTranslatedText,
                                    onCheckedChange = onReadTranslatedTextChange
                                )
                                
                                HorizontalDivider()
                                
                                SettingRow(
                                    title = "Sentence Highlighting",
                                    subtitle = if (sentenceHighlightEnabled) "Highlights sentences" else "Highlights paragraphs",
                                    checked = sentenceHighlightEnabled,
                                    onCheckedChange = onSentenceHighlightChange
                                )
                                
                                HorizontalDivider()
                                
                                SettingRow(
                                    title = "Page Mode",
                                    subtitle = if (pageMode) "Swipe to turn pages" else "Scroll paragraphs",
                                    checked = pageMode,
                                    onCheckedChange = onPageModeChange
                                )

                                HorizontalDivider()

                                SettingRow(
                                    title = localizeHelper.localize(Res.string.immersive_mode),
                                    subtitle = localizeHelper.localize(Res.string.tts_immersive_summary),
                                    checked = immersiveMode,
                                    onCheckedChange = onImmersiveModeChange
                                )
                            }
                        }
                        
                        // Text Replacement
                        SettingSection(title = "Text Replacement") {
                            OutlinedButton(
                                onClick = onNavigateToTextReplacement,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(localize(Res.string.manage_text_replacements))
                            }
                            Text(
                                text = localize(Res.string.replace_text_patterns_e_g_khan_khaaan),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        // Colors
                        SettingSection(title = localizeHelper.localize(Res.string.color_theme)) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SettingRow(
                                    title = localizeHelper.localize(Res.string.use_custom_colors),
                                    subtitle = if (useCustomColors) "Custom colors" else "App theme",
                                    checked = useCustomColors,
                                    onCheckedChange = onUseCustomColorsChange
                                )
                                
                                if (useCustomColors) {
                                    HorizontalDivider()
                                    
                                    Text(localize(Res.string.background), style = MaterialTheme.typography.bodySmall)
                                    ColorPickerButton(
                                        selectedColor = customBackgroundColor,
                                        onColorSelected = onBackgroundColorChange,
                                        label = "Background"
                                    )
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Text(
                                        localize(Res.string.current_paragraph_color),
                                        style = MaterialTheme.typography.bodySmall)
                                    ColorPickerButton(
                                        selectedColor = currentParagraphColor,
                                        onColorSelected = onCurrentParagraphColorChange,
                                        label = "Current Paragraph"
                                    )
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Text(
                                        localize(Res.string.current_paragraph_highlight),
                                        style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        text = localize(Res.string.set_to_transparent_to_disable_highlighting),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp
                                    )
                                    ColorPickerButton(
                                        selectedColor = currentParagraphHighlightColor,
                                        onColorSelected = onCurrentParagraphHighlightColorChange,
                                        label = "Highlight",
                                        allowTransparent = true
                                    )
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Text(
                                        localize(Res.string.other_text_color),
                                        style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        text = localize(Res.string.color_for_non_current_paragraphs),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp
                                    )
                                    ColorPickerButton(
                                        selectedColor = otherTextColor,
                                        onColorSelected = onOtherTextColorChange,
                                        label = "Other Text"
                                    )
                                }
                            }
                        }
                        
                        // Font Size
                        SettingSection(title = "Font Size: ${fontSize}sp") {
                            IReaderSlider(
                                value = fontSize.toFloat(),
                                onValueChange = { onFontSizeChange(it.toInt()) },
                                valueRange = 12f..32f,
                                steps = 19
                            )
                        }
                        
                        // Text Alignment
                        SettingSection(title = localizeHelper.localize(Res.string.text_alignment)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                AlignmentButton(
                                    icon = Icons.AutoMirrored.Filled.FormatAlignLeft,
                                    isSelected = textAlignment == TextAlign.Start,
                                    onClick = { onTextAlignmentChange(TextAlign.Start) }
                                )
                                AlignmentButton(
                                    icon = Icons.Default.FormatAlignCenter,
                                    isSelected = textAlignment == TextAlign.Center,
                                    onClick = { onTextAlignmentChange(TextAlign.Center) }
                                )
                                AlignmentButton(
                                    icon = Icons.AutoMirrored.Filled.FormatAlignRight,
                                    isSelected = textAlignment == TextAlign.End,
                                    onClick = { onTextAlignmentChange(TextAlign.End) }
                                )
                                AlignmentButton(
                                    icon = Icons.Default.FormatAlignJustify,
                                    isSelected = textAlignment == TextAlign.Justify,
                                    onClick = { onTextAlignmentChange(TextAlign.Justify) }
                                )



                            }
                        }
                        
                        // Sleep Timer
                        SettingSection(title = "Sleep Timer") {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SettingRow(
                                    title = "Enable Timer",
                                    subtitle = "Auto-stop after set time",
                                    checked = sleepModeEnabled,
                                    onCheckedChange = onSleepModeChange
                                )
                                
                                if (sleepModeEnabled) {
                                    Text("Sleep after: $sleepTimeMinutes min", style = MaterialTheme.typography.bodySmall)
                                    IReaderSlider(
                                        value = sleepTimeMinutes.toFloat(),
                                        onValueChange = { onSleepTimeChange(it.toInt()) },
                                        valueRange = 5f..120f,
                                        steps = 22
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        },
        content = content
    )
}

@Composable
private fun SettingSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
        content()
    }
}

@Composable
private fun SettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ColorPickerButton(
    selectedColor: Color,
    onColorSelected: (Color) -> Unit,
    label: String,
    allowTransparent: Boolean = false
) {
    var showDialog by remember { mutableStateOf(false) }
    
    // Color preview button
    OutlinedButton(
        onClick = { showDialog = true },
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Select $label Color")
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(selectedColor, MaterialTheme.shapes.small)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline,
                        MaterialTheme.shapes.small
                    )
            )
        }
    }
    
    // Color picker dialog
    if (showDialog) {
        ColorPickerDialog(
            title = { Text("$label Color") },
            onDismissRequest = { showDialog = false },
            onSelected = { color ->
                onColorSelected(color)
                showDialog = false
            },
            initialColor = selectedColor
        )
    }
}

@Composable
private fun AlignmentButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .background(
                if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                shape = MaterialTheme.shapes.small
            )
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun formatMultiplier(value: Float): String {
    return formatMultiplier(value, 1)
}
