package ireader.presentation.ui.home.tts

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

/**
 * Unified TTS Content Display
 * Works for both mobile and desktop with adaptive layout
 * 
 * Optimizations for low-end devices:
 * - Memoized display content and padding values
 * - Stable keys for LazyColumn items
 * - Reduced recomposition scope with derivedStateOf
 * - Lightweight paragraph items with minimal allocations
 * - Time-based sentence highlighting (no extra TTS API calls)
 */
@Composable
fun TTSContentDisplay(
    state: CommonTTSScreenState,
    actions: CommonTTSActions,
    lazyListState: LazyListState = rememberLazyListState(),
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    textColor: Color = MaterialTheme.colorScheme.onBackground, // Legacy - kept for backward compatibility
    currentParagraphColor: Color = MaterialTheme.colorScheme.onBackground,
    currentParagraphHighlightColor: Color = Color.Transparent,
    otherTextColor: Color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
    highlightColor: Color = MaterialTheme.colorScheme.primaryContainer,
    fontSize: Int = 18,
    textAlignment: TextAlign = TextAlign.Start,
    lineHeight: Int = 24,
    paragraphIndent: Int = 0,
    paragraphDistance: Int = 8,
    fontWeight: Int = 400,
    isTabletOrDesktop: Boolean = false,
    pageMode: Boolean = false,
    pagerState: PagerState? = null,
    modifier: Modifier = Modifier
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    
    // Use derivedStateOf for display content to minimize recompositions
    val displayContent by remember(state.showTranslation, state.translatedContent, state.content) {
        derivedStateOf {
            if (state.showTranslation && state.translatedContent != null) {
                state.translatedContent
            } else {
                state.content
            }
        }
    }
    
    // Use pre-computed property from state
    val hasTranslation = state.hasTranslation
    
    // Pre-compute content padding - only recalculate when dependencies change
    val contentPadding = remember(isTabletOrDesktop) {
        PaddingValues(
            horizontal = if (isTabletOrDesktop) 32.dp else 16.dp,
            vertical = 16.dp
        )
    }
    
    // Memoize paragraph click handler to prevent lambda recreation
    val onParagraphClick = remember(actions) { { index: Int -> actions.onParagraphClick(index) } }
    
    // Pre-compute font sizes to avoid repeated dp/sp conversions
    val fontSizeSp = remember(fontSize) { fontSize.sp }
    val smallerFontSizeSp = remember(fontSize) { (fontSize - 2).sp }
    val lineHeightSp = remember(lineHeight) { lineHeight.sp }
    val paragraphIndentDp = remember(paragraphIndent) { paragraphIndent.dp }
    val paragraphDistanceDp = remember(paragraphDistance) { paragraphDistance.dp }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        if (displayContent.isEmpty()) {
            // Empty state - lightweight composable
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator()
                } else {
                    Text(
                        text = localizeHelper.localize(Res.string.no_content_available),
                        color = textColor.copy(alpha = 0.6f),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        } else if (pageMode && pagerState != null) {
            // Page mode - one page per chunk (or per paragraph if chunk mode disabled)
            // When chunk mode is enabled, each page shows all paragraphs in that chunk
            val useChunkPages = state.isMergingEnabled && state.allChunksParagraphIndices.isNotEmpty()
            
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 1
            ) { pageIndex ->
                if (useChunkPages) {
                    // Chunk-based page mode: show all paragraphs of this chunk on one page
                    val chunkParagraphIndices = state.allChunksParagraphIndices.getOrElse(pageIndex) { emptyList() }
                    val isCurrentChunk = pageIndex == state.currentMergedChunkIndex
                    
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(contentPadding),
                        verticalArrangement = Arrangement.spacedBy(paragraphDistanceDp)
                    ) {
                        items(
                            count = chunkParagraphIndices.size,
                            key = { chunkParagraphIndices[it] }
                        ) { localIndex ->
                            val paragraphIndex = chunkParagraphIndices[localIndex]
                            val isCurrentParagraph = paragraphIndex == state.currentReadingParagraph
                            val shouldHighlight = isCurrentChunk
                            
                            TTSParagraphItemWithSentenceHighlight(
                                index = paragraphIndex,
                                text = displayContent.getOrElse(paragraphIndex) { "" },
                                originalText = state.content.getOrNull(paragraphIndex) ?: "",
                                translatedText = state.translatedContent?.getOrNull(paragraphIndex),
                                isCurrentParagraph = shouldHighlight,
                                isPlaying = state.isPlaying,
                                currentSentenceIndex = 0,
                                sentences = emptyList(),
                                isBilingualMode = state.bilingualMode,
                                hasTranslation = hasTranslation,
                                showCacheIndicator = false,
                                isCached = false,
                                isLoadingCache = false,
                                isInPlayingChunk = false,
                                textColor = textColor,
                                currentParagraphColor = currentParagraphColor,
                                currentParagraphHighlightColor = currentParagraphHighlightColor,
                                otherTextColor = otherTextColor,
                                highlightColor = highlightColor,
                                fontSize = fontSizeSp,
                                smallerFontSize = smallerFontSizeSp,
                                lineHeight = lineHeightSp,
                                textAlignment = textAlignment,
                                paragraphIndent = paragraphIndentDp,
                                fontWeight = fontWeight,
                                onParagraphClick = onParagraphClick
                            )
                        }
                    }
                } else {
                    // Non-chunk page mode: one paragraph per page
                    val index = pageIndex
                    val isCurrentParagraph = index == state.currentReadingParagraph
                    val isInMergedChunk = state.isParagraphInCurrentMergedChunk(index)
                    val shouldHighlight = if (state.isMergingEnabled) isInMergedChunk else isCurrentParagraph
                    
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(contentPadding),
                        contentAlignment = Alignment.TopStart
                    ) {
                        TTSParagraphItemWithSentenceHighlight(
                            index = index,
                            text = displayContent[index],
                            originalText = state.content.getOrNull(index) ?: "",
                            translatedText = state.translatedContent?.getOrNull(index),
                            isCurrentParagraph = shouldHighlight,
                            isPlaying = state.isPlaying,
                            currentSentenceIndex = 0,
                            sentences = emptyList(),
                            isBilingualMode = state.bilingualMode,
                            hasTranslation = hasTranslation,
                            showCacheIndicator = false,
                            isCached = false,
                            isLoadingCache = false,
                            isInPlayingChunk = false,
                            textColor = textColor,
                            currentParagraphColor = currentParagraphColor,
                            currentParagraphHighlightColor = currentParagraphHighlightColor,
                            otherTextColor = otherTextColor,
                            highlightColor = highlightColor,
                            fontSize = fontSizeSp,
                            smallerFontSize = smallerFontSizeSp,
                            lineHeight = lineHeightSp,
                            textAlignment = textAlignment,
                            paragraphIndent = paragraphIndentDp,
                            fontWeight = fontWeight,
                            onParagraphClick = onParagraphClick
                        )
                    }
                }
            }
            
            // Sync pager swipes back to TTS controller
            LaunchedEffect(pagerState, useChunkPages) {
                snapshotFlow { pagerState.currentPage }.collect { page ->
                    if (useChunkPages) {
                        // In chunk mode, page index = chunk index
                        // Convert to start paragraph of that chunk so jumpToParagraph maps correctly
                        if (page != state.currentMergedChunkIndex) {
                            val startParagraph = state.allChunksParagraphIndices
                                .getOrNull(page)?.firstOrNull() ?: 0
                            actions.onParagraphClick(startParagraph)
                        }
                    } else {
                        if (page != state.currentReadingParagraph) {
                            actions.onParagraphClick(page)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(paragraphDistanceDp)
            ) {
                items(
                    count = displayContent.size,
                    key = { index -> index }, // Use simple Int key for better performance
                    contentType = { "tts_paragraph" }
                ) { index ->
                    val isCurrentParagraph = index == state.currentReadingParagraph
                    // Check if this paragraph is part of the current merged chunk being read
                    val isInMergedChunk = state.isParagraphInCurrentMergedChunk(index)
                    // Highlight if it's the current paragraph OR part of the merged chunk
                    // When merging is enabled, highlight all paragraphs in the current chunk
                    val shouldHighlight = if (state.isMergingEnabled) {
                        isInMergedChunk // Highlight entire chunk
                    } else {
                        isCurrentParagraph // Highlight only current paragraph
                    }
                    
                    // Determine cache/download status for this paragraph
                    // Note: During chunk-based download, we don't show per-paragraph indicators
                    // because chunks don't map 1:1 to paragraphs. Progress is shown in download button.
                    val isChapterDownloaded = state.chapterDownloadedParagraphs.contains(index)
                    val isChapterDownloading = false // Don't show per-paragraph loading during download
                    
                    // For merged chunk reading: show loading for all paragraphs in current chunk being generated
                    // Show cached for paragraphs in chunks that have already been played
                    val isMergedChunkLoading = state.isMergingEnabled && isInMergedChunk && state.isLoading
                    val isMergedChunkCached = state.isMergingEnabled && isInMergedChunk && state.isPlaying && !state.isLoading
                    
                    // Show status icon when:
                    // 1. Cache indicators are enabled AND
                    // 2. Chapter download is in progress OR
                    // 3. Pre-caching upcoming paragraphs (non-merged mode) OR
                    // 4. Part of current merged chunk being processed
                    val showStatusIcon = state.showCacheIndicators && (
                        state.isDownloading || 
                        isInMergedChunk ||
                        (index > state.currentReadingParagraph && index <= state.currentReadingParagraph + 3)
                    )
                    
                    // Determine final cached/loading state
                    // Priority: merged chunk status > chapter download > pre-cache
                    val finalIsCached = isMergedChunkCached || isChapterDownloaded || state.cachedParagraphs.contains(index)
                    val finalIsLoading = isMergedChunkLoading || isChapterDownloading || state.loadingParagraphs.contains(index)
                    
                    // Determine if this paragraph is in a playing merged chunk (not the current one, but being read)
                    val isInPlayingChunk = isInMergedChunk && state.isPlaying && !state.isLoading
                    
                    // Extract item-specific state to minimize recomposition scope
                    TTSParagraphItemWithSentenceHighlight(
                        index = index,
                        text = displayContent[index],
                        originalText = state.content.getOrNull(index) ?: "",
                        translatedText = state.translatedContent?.getOrNull(index),
                        isCurrentParagraph = shouldHighlight,
                        isPlaying = state.isPlaying,
                        currentSentenceIndex = 0,
                        sentences = emptyList(),
                        isBilingualMode = state.bilingualMode,
                        hasTranslation = hasTranslation,
                        showCacheIndicator = showStatusIcon,
                        isCached = finalIsCached,
                        isLoadingCache = finalIsLoading,
                        isInPlayingChunk = isInPlayingChunk,
                        textColor = textColor,
                        currentParagraphColor = currentParagraphColor,
                        currentParagraphHighlightColor = currentParagraphHighlightColor,
                        otherTextColor = otherTextColor,
                        highlightColor = highlightColor,
                        fontSize = fontSizeSp,
                        smallerFontSize = smallerFontSizeSp,
                        lineHeight = lineHeightSp,
                        textAlignment = textAlignment,
                        paragraphIndent = paragraphIndentDp,
                        fontWeight = fontWeight,
                        onParagraphClick = onParagraphClick
                    )
                }
            }
        }
        
        // Progress indicator at bottom - lightweight
        TTSProgressIndicator(
            currentParagraph = state.currentReadingParagraph,
            totalParagraphs = displayContent.size,
            showTranslation = state.showTranslation && hasTranslation,
            textColor = textColor,
            isMergingEnabled = state.isMergingEnabled,
            currentChunk = state.currentMergedChunkIndex + 1,  // 1-based for display
            totalChunks = state.totalMergedChunks,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
        )
    }
}

/**
 * Extracted paragraph item with sentence-level highlighting support.
 * Each paragraph only recomposes when its specific state changes.
 * 
 * Optimizations:
 * - Pre-computed colors and modifiers
 * - Minimal branching in composition
 * - Stable modifier chains
 */
@Composable
private fun TTSParagraphItemWithSentenceHighlight(
    index: Int,
    text: String,
    originalText: String,
    translatedText: String?,
    isCurrentParagraph: Boolean,
    isPlaying: Boolean,
    currentSentenceIndex: Int,
    sentences: List<String>,
    isBilingualMode: Boolean,
    hasTranslation: Boolean,
    showCacheIndicator: Boolean,
    isCached: Boolean,
    isLoadingCache: Boolean,
    isInPlayingChunk: Boolean = false,
    textColor: Color, // Legacy - kept for backward compatibility
    currentParagraphColor: Color = textColor,
    currentParagraphHighlightColor: Color = Color.Transparent,
    otherTextColor: Color = textColor.copy(alpha = 0.6f),
    highlightColor: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    smallerFontSize: androidx.compose.ui.unit.TextUnit,
    lineHeight: androidx.compose.ui.unit.TextUnit,
    textAlignment: TextAlign,
    paragraphIndent: androidx.compose.ui.unit.Dp,
    fontWeight: Int,
    onParagraphClick: (Int) -> Unit
) {
    // Use new color system: current paragraph vs other text
    val displayTextColor = if (isCurrentParagraph) currentParagraphColor else otherTextColor
    val paragraphBackgroundColor = if (isCurrentParagraph && currentParagraphHighlightColor != Color.Transparent) {
        currentParagraphHighlightColor
    } else {
        Color.Transparent
    }
    val showSentenceHighlight = isCurrentParagraph && sentences.isNotEmpty()
    
    // Pre-compute modifier to avoid recreation
    val textModifier = remember(paragraphIndent) {
        Modifier.fillMaxWidth().padding(horizontal = paragraphIndent)
    }
    
    // Memoize click handler
    val onClick = remember(index, onParagraphClick) { { onParagraphClick(index) } }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(paragraphBackgroundColor)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Download/Cache status icon at the start of paragraph (only show when enabled and loading or cached)
        if (showCacheIndicator && (isCached || isLoadingCache)) {
            ParagraphStatusIcon(
                isCached = isCached,
                isLoadingCache = isLoadingCache,
                isInPlayingChunk = isInPlayingChunk,
                textColor = textColor
            )
        }
        
        Column(modifier = Modifier.weight(1f)) {
            // Bilingual mode: show both original and translated
            if (isBilingualMode && hasTranslation && translatedText != null) {
                // Original text with sentence highlighting
                if (showSentenceHighlight) {
                    SentenceHighlightedText(
                        sentences = sentences,
                        currentSentenceIndex = currentSentenceIndex,
                        textColor = currentParagraphColor,
                        highlightColor = highlightColor,
                        fontSize = fontSize,
                        lineHeight = lineHeight,
                        textAlignment = textAlignment,
                        fontWeight = fontWeight,
                        modifier = textModifier
                    )
                } else {
                    Text(
                        text = originalText,
                        modifier = textModifier,
                        fontSize = fontSize,
                        textAlign = textAlignment,
                        color = displayTextColor,
                        lineHeight = lineHeight,
                        fontWeight = FontWeight(fontWeight)
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Translated text - pre-compute colors
                val translatedColor = remember(textColor, isCurrentParagraph) {
                    textColor.copy(alpha = if (isCurrentParagraph) 0.85f else 0.5f)
                }
                val bgColor = remember(textColor) { textColor.copy(alpha = 0.05f) }
                val translatedWeight = remember(fontWeight) { 
                    FontWeight((fontWeight - 100).coerceAtLeast(100)) 
                }
                
                Text(
                    text = translatedText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = paragraphIndent)
                        .background(bgColor)
                        .padding(4.dp),
                    fontSize = smallerFontSize,
                    textAlign = textAlignment,
                    color = translatedColor,
                    lineHeight = lineHeight,
                    fontWeight = translatedWeight
                )
            } else {
                // Single text display with sentence highlighting
                if (showSentenceHighlight) {
                    SentenceHighlightedText(
                        sentences = sentences,
                        currentSentenceIndex = currentSentenceIndex,
                        textColor = currentParagraphColor,
                        highlightColor = highlightColor,
                        fontSize = fontSize,
                        lineHeight = lineHeight,
                        textAlignment = textAlignment,
                        fontWeight = fontWeight,
                        modifier = textModifier
                    )
                } else {
                    val weight = if (isCurrentParagraph) FontWeight.Bold else FontWeight(fontWeight)
                    Text(
                        text = text,
                        modifier = textModifier,
                        fontSize = fontSize,
                        textAlign = textAlignment,
                        color = displayTextColor,
                        lineHeight = lineHeight,
                        fontWeight = weight
                    )
                }
            }
        }
        
        // Cache indicator removed for cleaner UI - status shown via ParagraphStatusIcon at start
    }
}

/**
 * Text component with sentence-level highlighting using AnnotatedString.
 * Highlights the current sentence being read while dimming others.
 * 
 * Optimizations:
 * - Pre-computed SpanStyles to avoid object allocation per recomposition
 * - AnnotatedString is built only when currentSentenceIndex changes
 * - Cached highlight color to avoid repeated Color creation
 */
@Composable
private fun SentenceHighlightedText(
    sentences: List<String>,
    currentSentenceIndex: Int,
    textColor: Color,
    highlightColor: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    lineHeight: androidx.compose.ui.unit.TextUnit,
    textAlignment: TextAlign,
    fontWeight: Int,
    modifier: Modifier = Modifier
) {
    // Ensure currentSentenceIndex is valid
    val safeIndex = currentSentenceIndex.coerceIn(0, sentences.lastIndex.coerceAtLeast(0))
    
    // Pre-compute styles to avoid repeated object creation
    val highlightBgColor = remember { Color(0xFFFFEB3B).copy(alpha = 0.5f) }
    val currentStyle = remember(textColor, highlightBgColor) {
        SpanStyle(color = textColor, fontWeight = FontWeight.Bold, background = highlightBgColor)
    }
    val readStyle = remember(textColor, fontWeight) {
        SpanStyle(color = textColor.copy(alpha = 0.4f), fontWeight = FontWeight(fontWeight))
    }
    val upcomingStyle = remember(textColor, fontWeight) {
        SpanStyle(color = textColor.copy(alpha = 0.35f), fontWeight = FontWeight(fontWeight))
    }
    
    // Build annotated string with highlighted current chunk
    val annotatedText = remember(sentences, safeIndex, currentStyle, readStyle, upcomingStyle) {
        buildAnnotatedString {
            val lastIdx = sentences.lastIndex
            sentences.forEachIndexed { index, chunk ->
                val style = when {
                    index == safeIndex -> currentStyle
                    index < safeIndex -> readStyle
                    else -> upcomingStyle
                }
                withStyle(style) { append(chunk) }
                if (index < lastIdx) append(" ")
            }
        }
    }
    
    Text(
        text = annotatedText,
        modifier = modifier,
        fontSize = fontSize,
        textAlign = textAlignment,
        lineHeight = lineHeight
    )
}

/**
 * Lightweight cache indicator component (small dot on the right)
 */
@Composable
private fun CacheIndicator(
    isCached: Boolean,
    isLoadingCache: Boolean,
    textColor: Color
) {
    Box(
        modifier = Modifier
            .size(8.dp)
            .padding(top = 6.dp)
    ) {
        val indicatorColor = when {
            isCached -> Color(0xFF4CAF50) // Green for cached
            isLoadingCache -> Color(0xFFFFC107) // Yellow for loading
            else -> textColor.copy(alpha = 0.2f) // Gray for not cached
        }
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(indicatorColor, shape = CircleShape)
        )
    }
}

/**
 * Paragraph status icon shown at the start of paragraph
 * Shows download/cache status with icons
 * 
 * Icons:
 * - Green checkmark: Cached/downloaded
 * - Yellow spinner: Currently loading/downloading
 */
@Composable
private fun ParagraphStatusIcon(
    isCached: Boolean,
    isLoadingCache: Boolean,
    isInPlayingChunk: Boolean = false,
    textColor: Color
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    // Only show icon if loading or cached (removed blue play icon for cleaner UI)
    if (!isLoadingCache && !isCached) return
    
    Box(
        modifier = Modifier
            .padding(end = 2.dp, top = 2.dp)
            .size(14.dp),
        contentAlignment = Alignment.Center
    ) {
        when {
            isLoadingCache -> {
                // Loading indicator for downloading paragraphs
                CircularProgressIndicator(
                    modifier = Modifier.size(10.dp),
                    strokeWidth = 1.dp,
                    color = Color(0xFFFFC107) // Yellow/Orange
                )
            }
            isCached -> {
                // Checkmark icon for cached paragraphs
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = localizeHelper.localize(Res.string.cached),
                    modifier = Modifier.size(12.dp),
                    tint = Color(0xFF4CAF50) // Green
                )
            }
        }
    }
}

/**
 * Lightweight progress indicator component
 * Shows only paragraph progress (chunk info removed for cleaner UI)
 */
@Composable
private fun TTSProgressIndicator(
    currentParagraph: Int,
    totalParagraphs: Int,
    showTranslation: Boolean,
    textColor: Color,
    isMergingEnabled: Boolean = false,
    currentChunk: Int = 0,
    totalChunks: Int = 0,
    modifier: Modifier = Modifier
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Always show paragraph progress only (chunk info removed)
            Text(
                text = "${currentParagraph + 1}/$totalParagraphs",
                style = MaterialTheme.typography.labelSmall,
                color = textColor.copy(alpha = 0.7f)
            )
            
            if (showTranslation) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.Translate,
                    contentDescription = localizeHelper.localize(Res.string.translated),
                    modifier = Modifier.size(12.dp),
                    tint = textColor.copy(alpha = 0.7f)
                )
            }
        }
    }
}


