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
import androidx.compose.material3.Slider
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import ireader.presentation.ui.component.components.ReaderSwitch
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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

/**
 * Unified Media Controls for TTS
 * Adapts to mobile/tablet/desktop layouts
 * 
 * Optimizations for low-end devices:
 * - Memoized progress text to avoid string allocations
 * - Pre-computed icon sizes
 * - Extracted sub-components for better recomposition control
 */
@Composable
fun TTSMediaControls(
    state: CommonTTSScreenState,
    actions: CommonTTSActions,
    isTabletOrDesktop: Boolean = false,
    modifier: Modifier = Modifier
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    
    // Pre-compute sizes to avoid repeated calculations
    val tonalElevation = remember(isTabletOrDesktop) { if (isTabletOrDesktop) 8.dp else 4.dp }
    val iconSize = remember(isTabletOrDesktop) { if (isTabletOrDesktop) 32.dp else 28.dp }
    val fabSize = remember(isTabletOrDesktop) { if (isTabletOrDesktop) 72.dp else 64.dp }
    val fabIconSize = remember(isTabletOrDesktop) { if (isTabletOrDesktop) 40.dp else 32.dp }
    
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = tonalElevation
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Progress bar - only render if content exists
            if (state.hasContent) {
                TTSProgressBar(
                    currentParagraph = state.currentReadingParagraph,
                    totalParagraphs = state.contentSize,
                    progressFraction = state.progressFraction,
                    sleepModeEnabled = state.sleepModeEnabled,
                    sleepTimeRemaining = state.sleepTimeRemaining,
                    selectedVoiceModel = state.selectedVoiceModel,
                    isLoading = state.isLoading,
                    currentEngine = state.currentEngine
                )
            }
            
            // Audio playback progress bar (shown when playing cached audio)
            if (state.usingCachedAudio && state.audioPlaybackDuration > 0) {
                AudioPlaybackProgressBar(
                    currentPosition = state.audioPlaybackPosition,
                    duration = state.audioPlaybackDuration,
                    onSeek = actions::onSeekAudio
                )
            }
            
            // Main playback controls - extracted for better recomposition
            TTSPlaybackControls(
                isPlaying = state.isPlaying,
                isLoading = state.isLoading,
                isTTSReady = state.isTTSReady,
                currentParagraph = state.currentReadingParagraph,
                contentLastIndex = state.content.lastIndex,
                hasChapter = state.chapterName.isNotEmpty(),
                iconSize = iconSize,
                fabSize = fabSize,
                fabIconSize = fabIconSize,
                onPreviousChapter = actions::onPreviousChapter,
                onPreviousParagraph = actions::onPreviousParagraph,
                onPlayPause = { if (state.isPlaying) actions.onPause() else actions.onPlay() },
                onNextParagraph = actions::onNextParagraph,
                onNextChapter = actions::onNextChapter
            )
            
            // Speed and additional controls
            if (isTabletOrDesktop) {
                DesktopTTSControls(state, actions)
            } else {
                MobileTTSControls(state, actions)
            }
        }
    }
}

/**
 * Extracted progress bar component for better recomposition control
 */
@Composable
private fun TTSProgressBar(
    currentParagraph: Int,
    totalParagraphs: Int,
    progressFraction: Float,
    sleepModeEnabled: Boolean,
    sleepTimeRemaining: Long,
    selectedVoiceModel: String?,
    isLoading: Boolean = false,
    currentEngine: String = ""
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    
    // Memoize progress text to avoid string allocation on every recomposition
    val progressText = remember(currentParagraph, totalParagraphs) {
        "Paragraph ${currentParagraph + 1} / $totalParagraphs"
    }
    
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (isLoading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(bottom = 2.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(12.dp),
                    strokeWidth = 1.5.dp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (currentEngine.contains("Gradio", ignoreCase = true))
                        "Loading Gradio TTS voice..."
                    else
                        "Loading TTS voice...",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = progressText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Sleep timer indicator - only render when active
                if (sleepModeEnabled && sleepTimeRemaining > 0) {
                    val timerText = remember(sleepTimeRemaining) {
                        val minutes = sleepTimeRemaining / 60000
                        val seconds = (sleepTimeRemaining % 60000) / 1000
                        "${minutes}:${seconds.toString().padStart(2, '0')}"
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = localizeHelper.localize(Res.string.sleep_timer),
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = timerText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
                
                selectedVoiceModel?.let { model ->
                    Text(
                        text = model,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        
        LinearProgressIndicator(
            progress = { progressFraction },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Audio playback progress bar for cached audio
 * Shows current position, duration, and allows seeking
 */
@Composable
private fun AudioPlaybackProgressBar(
    currentPosition: Long,
    duration: Long,
    onSeek: (Long) -> Unit
) {
    var sliderPosition by remember { mutableStateOf(currentPosition.toFloat()) }
    var isDragging by remember { mutableStateOf(false) }
    
    // Update slider position when not dragging
    LaunchedEffect(currentPosition) {
        if (!isDragging) {
            sliderPosition = currentPosition.toFloat()
        }
    }
    
    // Format time as mm:ss
    fun formatTime(ms: Long): String {
        val totalSeconds = ms / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return "${minutes}:${seconds.toString().padStart(2, '0')}"
    }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        // Slider
        IReaderSlider(
            value = sliderPosition,
            onValueChange = { 
                isDragging = true
                sliderPosition = it 
            },
            onValueChangeFinished = {
                isDragging = false
                onSeek(sliderPosition.toLong())
            },
            valueRange = 0f..duration.toFloat().coerceAtLeast(1f),
            modifier = Modifier.fillMaxWidth()
        )
        
        // Time labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatTime(if (isDragging) sliderPosition.toLong() else currentPosition),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = formatTime(duration),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Extracted playback controls for better recomposition control
 */
@Composable
private fun TTSPlaybackControls(
    isPlaying: Boolean,
    isLoading: Boolean,
    isTTSReady: Boolean,
    currentParagraph: Int,
    contentLastIndex: Int,
    hasChapter: Boolean,
    iconSize: androidx.compose.ui.unit.Dp,
    fabSize: androidx.compose.ui.unit.Dp,
    fabIconSize: androidx.compose.ui.unit.Dp,
    onPreviousChapter: () -> Unit,
    onPreviousParagraph: () -> Unit,
    onPlayPause: () -> Unit,
    onNextParagraph: () -> Unit,
    onNextChapter: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Previous Chapter
        IconButton(
            onClick = onPreviousChapter,
            enabled = hasChapter
        ) {
            Icon(
                Icons.Default.SkipPrevious,
                contentDescription = localize(Res.string.previous_chapter),
                modifier = Modifier.size(iconSize)
            )
        }
        
        // Previous Paragraph
        IconButton(
            onClick = onPreviousParagraph,
            enabled = currentParagraph > 0
        ) {
            Icon(
                Icons.Default.FastRewind,
                contentDescription = localize(Res.string.previous_paragraph),
                modifier = Modifier.size(iconSize)
            )
        }
        
        // Play/Pause (Large circular button)
        // States:
        // 1. Initial (not playing, TTS ready or not): Show play icon
        // 2. User pressed play but TTS not ready yet (isLoading or !isTTSReady while waiting): Show loading
        // 3. TTS is playing: Show pause icon
        // 
        // isLoading = user requested play but TTS is initializing
        val isWaitingForTTS = isLoading || (!isTTSReady && !isPlaying && isLoading)
        
        FloatingActionButton(
            onClick = onPlayPause,
            modifier = Modifier.size(fabSize),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = CircleShape
        ) {
            when {
                isLoading -> {
                    // User pressed play, TTS is initializing - show loading spinner
                    CircularProgressIndicator(
                        modifier = Modifier.size(32.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                isPlaying -> {
                    // TTS is actively playing - show pause icon
                    Icon(
                        imageVector = Icons.Default.Pause,
                        contentDescription = localize(Res.string.pause),
                        modifier = Modifier.size(fabIconSize)
                    )
                }
                else -> {
                    // Initial state or paused - show play icon
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = localize(Res.string.play),
                        modifier = Modifier.size(fabIconSize)
                    )
                }
            }
        }
        
        // Next Paragraph
        IconButton(
            onClick = onNextParagraph,
            enabled = currentParagraph < contentLastIndex
        ) {
            Icon(
                Icons.Default.FastForward,
                contentDescription = localize(Res.string.next_paragraph),
                modifier = Modifier.size(iconSize)
            )
        }
        
        // Next Chapter
        IconButton(
            onClick = onNextChapter,
            enabled = hasChapter
        ) {
            Icon(
                Icons.Default.SkipNext,
                contentDescription = localize(Res.string.next_chapter),
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/**
 * Desktop/Tablet specific TTS controls with more options
 * Optimized with memoized values for low-end devices
 */
@Composable
private fun DesktopTTSControls(
    state: CommonTTSScreenState,
    actions: CommonTTSActions
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    
    // Memoize speed text to avoid String.format on every recomposition
    val speedText = remember(state.speechSpeed) {
        ireader.domain.utils.formatMultiplier(state.speechSpeed)
    }
    
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Speed control
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = localizeHelper.localize(Res.string.speed),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = speedText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                
                IReaderSlider(
                    value = state.speechSpeed,
                    onValueChange = actions::onSpeedChange,
                    valueRange = 0.5f..2.0f,
                    steps = 14,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            // Auto-next chapter toggle
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val autoNext = localizeHelper.localize(Res.string.auto_next)
                Text(
                    text = autoNext,
                    style = MaterialTheme.typography.labelSmall
                )
                ReaderSwitch(
                    modifier = Modifier.semantics { contentDescription = autoNext },
                    checked = state.autoNextChapter,
                    onCheckedChange = actions::onAutoNextChange
                )
            }
        }
        
        // Engine and Voice Selection (Desktop only)
        if (state.availableEngines.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Engine Selector
                OutlinedButton(
                    onClick = actions::onOpenSettings,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = localizeHelper.localize(Res.string.select_engine),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = state.currentEngine,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                
                // Voice Selection Button
                OutlinedButton(
                    onClick = { actions.onSelectVoice() },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.RecordVoiceOver,
                        contentDescription = localizeHelper.localize(Res.string.select_voice),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = localizeHelper.localize(Res.string.voice),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                
                // Download button (Desktop only)
                if (state.hasDownloadFeature) {
                    IconButton(
                        onClick = { actions.onDownloadChapter() },
                        enabled = !state.isDownloading
                    ) {
                        if (state.isDownloading) {
                            CircularProgressIndicator(
                                progress = { state.downloadProgress },
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Icon(Icons.Default.Download, "Download Chapter")
                        }
                    }
                }
            }
        }
        
        // Translation controls - use pre-computed property
        if (state.hasTranslation) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = state.showTranslation,
                    onClick = actions::onToggleTranslation,
                    label = { Text(localizeHelper.localize(Res.string.show_translation)) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Translate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
                
                FilterChip(
                    selected = state.bilingualMode,
                    onClick = actions::onToggleBilingualMode,
                    label = { Text(localizeHelper.localize(Res.string.bilingual)) },
                    enabled = state.showTranslation
                )
            }
        }
    }
}


/**
 * Mobile specific TTS controls - more compact
 * Optimized for low-end devices with memoized values
 */
@Composable
private fun MobileTTSControls(
    state: CommonTTSScreenState,
    actions: CommonTTSActions
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    
    // Use pre-computed property from state
    val hasTranslation = state.hasTranslation
    
    // Memoize speed text to avoid String.format on every recomposition
    val speedText = remember(state.speechSpeed) {
        ireader.domain.utils.formatMultiplier(state.speechSpeed)
    }
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Speed indicator
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                Icons.Default.Speed,
                contentDescription = localizeHelper.localize(Res.string.speed),
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = speedText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        // Translation toggle (if available)
        if (hasTranslation) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SmallFloatingActionButton(
                    onClick = actions::onToggleTranslation,
                    modifier = Modifier.size(36.dp),
                    containerColor = if (state.showTranslation)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Icon(
                        imageVector = Icons.Default.Translate,
                        contentDescription = if (state.showTranslation) "Show Original" else "Show Translation",
                        modifier = Modifier.size(18.dp)
                    )
                }
                
                if (state.showTranslation) {
                    SmallFloatingActionButton(
                        onClick = actions::onToggleBilingualMode,
                        modifier = Modifier.size(36.dp),
                        containerColor = if (state.bilingualMode)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Icon(
                            imageVector = Icons.Default.ViewAgenda,
                            contentDescription = localizeHelper.localize(Res.string.bilingual_mode),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
        
        // Fullscreen toggle
        SmallFloatingActionButton(
            onClick = actions::onToggleFullScreen,
            modifier = Modifier.size(36.dp),
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Icon(
                imageVector = if (state.fullScreenMode) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                contentDescription = if (state.fullScreenMode) "Exit Fullscreen" else "Fullscreen",
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

