package ireader.presentation.ui.home.tts
import ireader.presentation.ui.component.components.IReaderSlider

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import ireader.core.icons.Icons
import ireader.core.icons.filled.Check
import ireader.core.icons.filled.CheckCircle
import ireader.core.icons.filled.Close
import ireader.core.icons.filled.Download
import ireader.core.icons.filled.FastForward
import ireader.core.icons.filled.FastRewind
import ireader.core.icons.filled.FormatAlignCenter
import ireader.core.icons.filled.FormatAlignJustify
import ireader.core.icons.filled.FormatAlignLeft
import ireader.core.icons.filled.FormatAlignRight
import ireader.core.icons.filled.Fullscreen
import ireader.core.icons.filled.FullscreenExit
import ireader.core.icons.filled.Pause
import ireader.core.icons.filled.PlayArrow
import ireader.core.icons.filled.RecordVoiceOver
import ireader.core.icons.filled.Schedule
import ireader.core.icons.filled.Settings
import ireader.core.icons.filled.SkipNext
import ireader.core.icons.filled.SkipPrevious
import ireader.core.icons.filled.Speed
import ireader.core.icons.filled.Translate
import ireader.core.icons.filled.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ireader.i18n.localize
import ireader.core.util.synchronized
import ireader.i18n.resources.*
import ireader.i18n.resources.auto_next
import ireader.i18n.resources.auto_next_chapter_1
import ireader.i18n.resources.automatically_play_next_chapter_when_current_ends
import ireader.i18n.resources.automatically_stop_playback_after_set_time
import ireader.i18n.resources.background_color
import ireader.i18n.resources.bilingual
import ireader.i18n.resources.bilingual_mode
import ireader.i18n.resources.cancel
import ireader.i18n.resources.center
import ireader.i18n.resources.color_theme
import ireader.i18n.resources.current_engine
import ireader.i18n.resources.downloading_chapter_audio
import ireader.i18n.resources.enable_sleep_timer
import ireader.i18n.resources.enable_sleep_timer_1
import ireader.i18n.resources.engine_settings
import ireader.i18n.resources.generating_audio_for_entire_chapter
import ireader.i18n.resources.justify
import ireader.i18n.resources.left
import ireader.i18n.resources.next_chapter
import ireader.i18n.resources.next_paragraph
import ireader.i18n.resources.no_content_available
import ireader.i18n.resources.pause
import ireader.i18n.resources.play
import ireader.i18n.resources.playback
import ireader.i18n.resources.previous_chapter
import ireader.i18n.resources.previous_paragraph
import ireader.i18n.resources.read_translated_text
import ireader.i18n.resources.right
import ireader.i18n.resources.select_engine
import ireader.i18n.resources.select_voice
import ireader.i18n.resources.selected
import ireader.i18n.resources.show_translation
import ireader.i18n.resources.sleep_timer
import ireader.i18n.resources.speed
import ireader.i18n.resources.text_alignment
import ireader.i18n.resources.text_color_1
import ireader.i18n.resources.this_may_take_a_few_minutes_for_long_chapters
import ireader.i18n.resources.translated
import ireader.i18n.resources.tts_engine
import ireader.i18n.resources.tts_settings
import ireader.i18n.resources.use_coqui_tts
import ireader.i18n.resources.use_custom_colors
import ireader.i18n.resources.voice
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.reader.components.countWords
import kotlinx.coroutines.delay
import ireader.domain.utils.extensions.currentTimeToLong
import ireader.i18n.resources.Res

/**
 * TTS Settings Panel - Modern modal bottom sheet with scrolling
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TTSSettingsPanelCommon(
    useCustomColors: Boolean,
    customBackgroundColor: Color,
    customTextColor: Color,
    fontSize: Int,
    textAlignment: TextAlign,
    sleepModeEnabled: Boolean,
    sleepTimeMinutes: Int,
    speechSpeed: Float,
    speechPitch: Float = 1.0f,
    autoNextChapter: Boolean,
    pageMode: Boolean = false,
    useGradioTTS: Boolean = false,
    currentEngineName: String = "System TTS",
    readTranslatedText: Boolean = false,
    hasTranslation: Boolean = false,
    sentenceHighlightEnabled: Boolean = true,
    // Content filter parameters
    contentFilterEnabled: Boolean = false,
    contentFilterPatterns: String = "",
    onContentFilterEnabledChange: (Boolean) -> Unit = {},
    onContentFilterPatternsChange: (String) -> Unit = {},
    onUseCustomColorsChange: (Boolean) -> Unit,
    onBackgroundColorChange: (Color) -> Unit,
    onTextColorChange: (Color) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onTextAlignmentChange: (TextAlign) -> Unit,
    onSleepModeChange: (Boolean) -> Unit,
    onSleepTimeChange: (Int) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onPitchChange: (Float) -> Unit = {},
    onAutoNextChange: (Boolean) -> Unit,
    onCoquiTTSChange: (Boolean) -> Unit = {},
    onReadTranslatedTextChange: (Boolean) -> Unit = {},
    onSentenceHighlightChange: (Boolean) -> Unit = {},
    onPageModeChange: (Boolean) -> Unit = {},
    onOpenEngineSettings: () -> Unit = {},
    onDismiss: () -> Unit,
    isTabletOrDesktop: Boolean = false,
    modifier: Modifier = Modifier
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    val scrollState = rememberScrollState()
    
    Surface(
        modifier = modifier
            .fillMaxWidth(if (isTabletOrDesktop) 0.6f else 0.95f)
            .fillMaxHeight(if (isTabletOrDesktop) 0.85f else 0.92f),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with drag handle indicator
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Drag handle
                Box(
                    modifier = Modifier
                        .padding(bottom = 12.dp)
                        .size(width = 40.dp, height = 4.dp)
                        .background(
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            shape = MaterialTheme.shapes.extraLarge
                        )
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = localizeHelper.localize(Res.string.tts_settings),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, "Close")
                    }
                }
            }
            
            HorizontalDivider()
            
            // Scrollable settings content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // TTS Engine Selection
                SettingSectionCommon(title = localizeHelper.localize(Res.string.tts_engine)) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Current engine info with settings button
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
                            OutlinedButton(
                                onClick = onOpenEngineSettings
                            ) {
                                Icon(
                                    Icons.Default.Settings,
                                    contentDescription = localizeHelper.localize(Res.string.engine_settings),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(localizeHelper.localize(Res.string.engine_settings))
                            }
                        }
                        
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        
                        // Coqui TTS toggle (for online TTS)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = localizeHelper.localize(Res.string.use_coqui_tts),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = if (useGradioTTS) "High-quality neural TTS (requires server)" else "System TTS engine",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = useGradioTTS,
                                onCheckedChange = onCoquiTTSChange
                            )
                        }
                    }
                }
                
                // Speed Control
                SettingSectionCommon(title = "Speech Speed: ${ireader.domain.utils.formatMultiplier(speechSpeed)}") {
                    IReaderSlider(
                        value = speechSpeed,
                        onValueChange = onSpeedChange,
                        valueRange = 0.5f..2.0f,
                        steps = 14,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                
                // Pitch Control
                SettingSectionCommon(title = "Speech Pitch: ${ireader.domain.utils.formatMultiplier(speechPitch)}") {
                    IReaderSlider(
                        value = speechPitch,
                        onValueChange = onPitchChange,
                        valueRange = 0.5f..2.0f,
                        steps = 14,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                
                // Auto-next Chapter
                SettingSectionCommon(title = localizeHelper.localize(Res.string.playback)) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = localizeHelper.localize(Res.string.auto_next_chapter_1),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = localizeHelper.localize(Res.string.automatically_play_next_chapter_when_current_ends),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = autoNextChapter,
                                onCheckedChange = onAutoNextChange
                            )
                        }
                        
                        
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = localizeHelper.localize(Res.string.read_translated_text),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = if (readTranslatedText) "TTS will read translated content" else "TTS will read original content",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = readTranslatedText,
                                    onCheckedChange = onReadTranslatedTextChange
                                )
                            }
                            
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            
                            // Sentence-level highlighting toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = localizeHelper.localize(Res.string.sentence_highlighting),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = if (sentenceHighlightEnabled) 
                                            "Highlights current sentence being read" 
                                        else 
                                            "Highlights entire paragraph",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = sentenceHighlightEnabled,
                                    onCheckedChange = onSentenceHighlightChange
                                )
                            }
                            
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            
                            // Page mode toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = localize(Res.string.page_mode),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = if (pageMode) 
                                            "Swipe left/right to turn pages" 
                                        else 
                                            "Scroll through paragraphs",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = pageMode,
                                    onCheckedChange = onPageModeChange
                                )
                            }

                    }
                }
                
                // Content Filter Section
                SettingSectionCommon(title = localizeHelper.localize(Res.string.content_filter)) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = localizeHelper.localize(Res.string.enable_content_filter),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = localizeHelper.localize(Res.string.remove_unwanted_text_patterns_using_regex),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = contentFilterEnabled,
                                onCheckedChange = onContentFilterEnabledChange
                            )
                        }
                        
                        if (contentFilterEnabled) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            
                            // Pattern input
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = localizeHelper.localize(Res.string.filter_patterns_one_regex_per_line),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = localizeHelper.localize(Res.string.syntax_any_chars_ab_a_or_bnn) +
                                           "Examples:\n" +
                                           "• Use arrow keys.*chapter - nav hints\n" +
                                           "• (?:A|D|←|→).*chapter - keyboard shortcuts\n" +
                                           "• Read more at.* - promotions\n" +
                                           "• \\[TL:.*?\\] - translator notes",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                
                                androidx.compose.material3.OutlinedTextField(
                                    value = contentFilterPatterns,
                                    onValueChange = onContentFilterPatternsChange,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp),
                                    placeholder = { Text(localizeHelper.localize(Res.string.use_arrow_keyschapternadchapternread_more_at)) },
                                    textStyle = MaterialTheme.typography.bodySmall,
                                    minLines = 4,
                                    maxLines = 8
                                )
                            }
                        }
                    }
                }
                
                // Custom Colors Toggle
                SettingSectionCommon(title = localizeHelper.localize(Res.string.color_theme)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = localizeHelper.localize(Res.string.use_custom_colors),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = if (useCustomColors) "Custom colors enabled" else "Using app theme colors",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = useCustomColors,
                            onCheckedChange = onUseCustomColorsChange
                        )
                    }
                }
                
                // Background Color (only if custom colors enabled)
                if (useCustomColors) {
                    SettingSectionCommon(title = localizeHelper.localize(Res.string.background_color)) {
                        ColorPickerCommon(
                            selectedColor = customBackgroundColor,
                            onColorSelected = onBackgroundColorChange,
                            colors = listOf(
                                Color(0xFF1E1E1E), // Dark
                                Color(0xFF2C2C2C), // Dark Gray
                                Color(0xFF1A1A2E), // Dark Blue
                                Color(0xFF16213E), // Navy
                                Color(0xFF0F3460), // Deep Blue
                                Color(0xFFFFFBF0), // Cream
                                Color(0xFFF5F5DC), // Beige
                                Color(0xFFE8E8E8), // Light Gray
                            )
                        )
                    }
                    
                    // Text Color
                    SettingSectionCommon(title = localizeHelper.localize(Res.string.text_color_1)) {
                        ColorPickerCommon(
                            selectedColor = customTextColor,
                            onColorSelected = onTextColorChange,
                            colors = listOf(
                                Color.White,
                                Color(0xFFE0E0E0),
                                Color(0xFFFFF8DC),
                                Color(0xFFFFE4B5),
                                Color.Black,
                                Color(0xFF333333),
                                Color(0xFF4A4A4A),
                                Color(0xFF2196F3),
                            )
                        )
                    }
                }
                
                // Font Size
                SettingSectionCommon(title = "Font Size: ${fontSize}sp") {
                    IReaderSlider(
                        value = fontSize.toFloat(),
                        onValueChange = { onFontSizeChange(it.toInt()) },
                        valueRange = 12f..32f,
                        steps = 19,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                
                // Text Alignment
                SettingSectionCommon(title = localizeHelper.localize(Res.string.text_alignment)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        AlignmentButtonCommon(
                            icon = Icons.Default.FormatAlignLeft,
                            label = localizeHelper.localize(Res.string.left),
                            isSelected = textAlignment == TextAlign.Start,
                            onClick = { onTextAlignmentChange(TextAlign.Start) }
                        )
                        AlignmentButtonCommon(
                            icon = Icons.Default.FormatAlignCenter,
                            label = localizeHelper.localize(Res.string.center),
                            isSelected = textAlignment == TextAlign.Center,
                            onClick = { onTextAlignmentChange(TextAlign.Center) }
                        )
                        AlignmentButtonCommon(
                            icon = Icons.Default.FormatAlignRight,
                            label = localizeHelper.localize(Res.string.right),
                            isSelected = textAlignment == TextAlign.End,
                            onClick = { onTextAlignmentChange(TextAlign.End) }
                        )
                        AlignmentButtonCommon(
                            icon = Icons.Default.FormatAlignJustify,
                            label = localizeHelper.localize(Res.string.justify),
                            isSelected = textAlignment == TextAlign.Justify,
                            onClick = { onTextAlignmentChange(TextAlign.Justify) }
                        )
                    }
                }
                
                // Sleep Mode
                SettingSectionCommon(title = localizeHelper.localize(Res.string.enable_sleep_timer)) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = localizeHelper.localize(Res.string.enable_sleep_timer_1),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = localizeHelper.localize(Res.string.automatically_stop_playback_after_set_time),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = sleepModeEnabled,
                                onCheckedChange = onSleepModeChange
                            )
                        }
                        
                        if (sleepModeEnabled) {
                            Column {
                                Text(
                                    text = "Sleep after: $sleepTimeMinutes minutes",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                IReaderSlider(
                                    value = sleepTimeMinutes.toFloat(),
                                    onValueChange = { onSleepTimeChange(it.toInt()) },
                                    valueRange = 5f..120f,
                                    steps = 22,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
                
                // Bottom padding for better scrolling
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SettingSectionCommon(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
        content()
    }
}

@Composable
private fun ColorPickerCommon(
    selectedColor: Color,
    onColorSelected: (Color) -> Unit,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        colors.forEach { color ->
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color, shape = MaterialTheme.shapes.small)
                    .clickable { onColorSelected(color) }
                    .then(
                        if (color == selectedColor) {
                            Modifier.padding(2.dp)
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (color == selectedColor) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = localizeHelper.localize(Res.string.selected),
                        tint = if (color.luminance() > 0.5f) Color.Black else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AlignmentButtonCommon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        FilledTonalIconButton(
            onClick = onClick,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = if (isSelected)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Icon(icon, label)
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected)
                MaterialTheme.colorScheme.primary
            else
                MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Extension function to calculate color luminance
private fun Color.luminance(): Float {
    return (0.299f * red + 0.587f * green + 0.114f * blue)
}

/**
 * Download Progress Dialog - Desktop feature
 */
@Composable
fun DownloadProgressDialog(
    isDownloading: Boolean,
    progress: Float,
    elapsedSeconds: Long,
    onCancel: () -> Unit,
    onDismiss: () -> Unit
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    if (isDownloading) {
        AlertDialog(
            onDismissRequest = { /* Prevent dismissal during download */ },
            title = { Text(localizeHelper.localize(Res.string.downloading_chapter_audio)) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = localizeHelper.localize(Res.string.generating_audio_for_entire_chapter),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        Text(
                            text = "${elapsedSeconds}s",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    Text(
                        text = localizeHelper.localize(Res.string.this_may_take_a_few_minutes_for_long_chapters),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = onCancel) {
                    Text(localizeHelper.localize(Res.string.cancel))
                }
            }
        )
    }
}

/**
 * TTS Engine Settings Screen
 * 
 * Platform-specific behavior:
 * - Android: Shows option to open system TTS settings or IReader TTS manager
 * - Desktop: Shows IReader TTS Engine Manager directly
 */
@Composable
expect fun TTSEngineSettingsScreen(
    isDesktop: Boolean,
    onDismiss: () -> Unit,
    onNavigateToTTSManager: () -> Unit = {}
)

/**
 * TTS Voice Selection Screen
 * 
 * Platform-specific behavior:
 * - Android: Shows available system TTS voices
 * - Desktop: Shows available Piper/Kokoro voices
 */
@Composable
expect fun TTSVoiceSelectionScreen(
    isDesktop: Boolean,
    onDismiss: () -> Unit
)
