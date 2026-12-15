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
 * Sentence highlighting data for TTS
 * Tracks which sentence within a paragraph is currently being read
 */
@Stable
data class SentenceHighlightState(
    val currentSentenceIndex: Int = 0,
    val sentences: List<String> = emptyList(),
    val sentenceStartTime: Long = 0L
) {
    val currentSentence: String? get() = sentences.getOrNull(currentSentenceIndex)
    val hasSentences: Boolean get() = sentences.isNotEmpty()
    val totalSentences: Int get() = sentences.size
}

/**
 * Utility object for sentence-level TTS highlighting
 * Uses time-based estimation to highlight sentences without additional TTS API calls
 * 
 * Splits text into sentences (not smaller chunks) for natural reading flow
 * 
 * ADAPTIVE CALIBRATION STRATEGY:
 * Instead of relying on a single calibration from the first paragraph, we use
 * a rolling average of actual paragraph durations to continuously improve accuracy.
 * 
 * Key improvements:
 * 1. Higher default WPM (200) to avoid lagging behind
 * 2. Lead factor (1.08x) to stay slightly ahead of speech
 * 3. Rolling calibration that improves with each paragraph
 * 4. Minimum duration reduced for short paragraphs
 * 
 * Optimizations:
 * - Pre-compiled regex patterns (static)
 * - Minimal allocations in hot paths
 * - Simple word counting without intermediate lists
 */
object SentenceHighlighter {
    // Default words per minute for TTS at 1.0x speed
    // Set to 200 WPM - most TTS engines read at 180-220 WPM
    // Better to be slightly ahead than behind the actual speech
    private const val DEFAULT_WORDS_PER_MINUTE = 200f
    
    // Lead factor to keep highlighter ahead of actual speech
    // 1.08 = 8% faster, which provides a comfortable buffer
    const val LEAD_FACTOR = 1.08f
    
    // Maximum words per sentence before splitting (keep sentences reasonably sized)
    private const val MAX_WORDS_PER_SENTENCE = 50
    
    // Pre-compiled regex patterns for better performance
    private val SENTENCE_END_PATTERN = Regex("(?<=[.!??!?;;])")
    private val COMMA_PATTERN = Regex("(?<=[,,])")
    private val WHITESPACE_PATTERN = Regex("\\s+")
    
    /**
     * Check if a string contains only punctuation/whitespace (no actual words)
     * TTS engines skip these, so they shouldn't affect timing
     */
    private fun isPunctuationOnly(text: String): Boolean {
        if (text.isBlank()) return true
        // Check if text has any letter or CJK character
        for (char in text) {
            if (char.isLetter() || char.code in 0x4E00..0x9FFF || char.code in 0x3040..0x30FF) {
                return false
            }
        }
        return true
    }
    
    private const val MAX_CACHE_SIZE = 512
    private val cacheLock = Any()
    private val sentenceCache = mutableMapOf<String, List<String>>()

    /**
     * Split text into sentences for highlighting
     * Only splits on sentence endings to keep chunks larger and more natural
     * Filters out punctuation-only chunks that TTS engines skip
     */
    fun splitIntoSentences(text: String): List<String> {
        if (text.isBlank()) return emptyList()
        
        val cached = synchronized(cacheLock) { sentenceCache[text] }
        if (cached != null) return cached
        
        // Split by sentence endings
        val sentences = text.split(SENTENCE_END_PATTERN)
        
        // Process sentences - avoid intermediate list allocations
        val result = ArrayList<String>(sentences.size)
        for (sentence in sentences) {
            val trimmed = sentence.trim()
            // Skip empty or punctuation-only chunks
            if (trimmed.isEmpty() || isPunctuationOnly(trimmed)) continue
            
            val wordCount = countWordsInternal(trimmed)
            // Skip chunks with no actual words
            if (wordCount == 0) continue
            
            if (wordCount > MAX_WORDS_PER_SENTENCE) {
                // Split long sentences by commas
                val parts = trimmed.split(COMMA_PATTERN)
                var addedAny = false
                for (part in parts) {
                    val partTrimmed = part.trim()
                    // Only add parts that have actual words
                    if (partTrimmed.isNotEmpty() && !isPunctuationOnly(partTrimmed) && countWordsInternal(partTrimmed) > 0) {
                        result.add(partTrimmed)
                        addedAny = true
                    }
                }
                if (!addedAny) result.add(trimmed)
            } else {
                result.add(trimmed)
            }
        }
        
        val finalResult = if (result.isEmpty()) listOf(text.trim()) else result
        synchronized(cacheLock) {
            if (sentenceCache.size >= MAX_CACHE_SIZE) {
                sentenceCache.clear()
            }
            sentenceCache[text] = finalResult
        }
        return finalResult
    }
    
    // Internal word count - counts only actual words, not punctuation
    // A "word" must contain at least one letter or CJK character
    private fun countWordsInternal(text: String): Int {
        if (text.isEmpty()) return 0
        var count = 0
        var inWord = false
        var hasLetterInCurrentWord = false
        
        for (char in text) {
            if (char.isWhitespace()) {
                // End of potential word - only count if it had letters
                if (inWord && hasLetterInCurrentWord) {
                    count++
                }
                inWord = false
                hasLetterInCurrentWord = false
            } else {
                inWord = true
                // Check if this character is a letter or CJK character (actual word content)
                if (char.isLetter() || char.code in 0x4E00..0x9FFF || char.code in 0x3040..0x30FF) {
                    hasLetterInCurrentWord = true
                }
            }
        }
        // Don't forget the last word
        if (inWord && hasLetterInCurrentWord) {
            count++
        }
        return count
    }
    
    /**
     * Count total words in a text
     */
    fun countTotalWords(text: String): Int = countWordsInternal(text)
    
    /**
     * Calculate calibrated words per minute based on first paragraph timing
     * @param wordCount Number of words in the calibration paragraph
     * @param durationMs How long it took TTS to read the paragraph
     * @param speechSpeed Current speech speed setting
     * @return Calibrated WPM for this TTS engine at 1.0x speed
     */
    fun calculateCalibratedWPM(wordCount: Int, durationMs: Long, speechSpeed: Float): Float {
        if (durationMs <= 0 || wordCount <= 0) return DEFAULT_WORDS_PER_MINUTE
        val actualWPM = (wordCount.toFloat() / durationMs) * 60000f
        // Normalize to 1.0x speed
        return actualWPM / speechSpeed
    }
    
    /**
     * Estimate reading duration for a text chunk in milliseconds
     * @param chunk The text chunk to estimate
     * @param speechSpeed Current speech speed setting (e.g., 1.0, 1.5, 2.0)
     * @param calibratedWPM Calibrated words per minute (null = use default)
     * 
     * PUNCTUATION HANDLING:
     * - Uses countWordsInternal which only counts actual words (not punctuation)
     * - Adds small pauses for punctuation marks that TTS engines pause on
     * - Sentence-ending punctuation gets longer pauses than mid-sentence punctuation
     */
    fun estimateSentenceDuration(chunk: String, speechSpeed: Float, calibratedWPM: Float? = null): Long {
        // Use internal word count that ignores punctuation-only tokens
        val wordCount = countWordsInternal(chunk).coerceAtLeast(1)
        
        // Use calibrated WPM if available, otherwise use default (200 WPM)
        // Apply LEAD_FACTOR to keep highlighting slightly ahead of speech
        val baseWPM = calibratedWPM ?: DEFAULT_WORDS_PER_MINUTE
        val wordsPerMinute = baseWPM * speechSpeed * LEAD_FACTOR
        val durationMinutes = wordCount / wordsPerMinute
        
        // Calculate pause time based on punctuation
        // TTS engines add pauses for punctuation, but we want to stay ahead
        // so we use minimal pause estimates (divided by speechSpeed for faster speech)
        val basePauseMs = when {
            // Sentence-ending punctuation - longer pause
            chunk.endsWith(".") || chunk.endsWith("!") || chunk.endsWith("?") ||
            chunk.endsWith("?") || chunk.endsWith("!") || chunk.endsWith("?") -> 12
            // Mid-sentence punctuation (comma, semicolon, colon) - shorter pause
            chunk.contains(",") || chunk.contains(",") || 
            chunk.contains(";") || chunk.contains(";") ||
            chunk.contains(":") || chunk.contains(":") -> 5
            else -> 2
        }
        val pauseMs = (basePauseMs / speechSpeed).toLong().coerceAtLeast(1)
        
        return (durationMinutes * 60 * 1000).toLong() + pauseMs
    }
    
    /**
     * Calculate cumulative durations for all chunks
     * @param sentences List of text chunks
     * @param speechSpeed Current speech speed setting
     * @param calibratedWPM Calibrated words per minute (null = use default)
     * @return List of cumulative end times in milliseconds
     */
    fun calculateSentenceTimings(sentences: List<String>, speechSpeed: Float, calibratedWPM: Float? = null): List<Long> {
        var cumulativeTime = 0L
        return sentences.map { sentence ->
            cumulativeTime += estimateSentenceDuration(sentence, speechSpeed, calibratedWPM)
            cumulativeTime
        }
    }
    
    /**
     * Get current sentence index based on elapsed time
     */
    fun getCurrentSentenceIndex(
        elapsedTimeMs: Long,
        sentenceTimings: List<Long>
    ): Int {
        if (sentenceTimings.isEmpty()) return 0
        
        for ((index, endTime) in sentenceTimings.withIndex()) {
            if (elapsedTimeMs < endTime) {
                return index
            }
        }
        return sentenceTimings.lastIndex
    }
}

/**
 * Common TTS Screen State that works across platforms
 * This provides a unified interface for TTS functionality
 * 
 * Marked as @Stable to help Compose skip recomposition when state hasn't changed
 */
@Stable
data class CommonTTSScreenState(
    val currentReadingParagraph: Int = 0,
    val previousReadingParagraph: Int = 0,
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val content: List<String> = emptyList(),
    val translatedContent: List<String>? = null,
    val showTranslation: Boolean = false,
    val bilingualMode: Boolean = false,
    val chapterName: String = "",
    val bookTitle: String = "",
    val speechSpeed: Float = 1.0f,
    val autoNextChapter: Boolean = false,
    val fullScreenMode: Boolean = false,
    // Cache status for Coqui TTS
    val cachedParagraphs: Set<Int> = emptySet(),
    val loadingParagraphs: Set<Int> = emptySet(),
    // Whether to show cache indicators (green checkmarks, loading spinners)
    val showCacheIndicators: Boolean = true,
    // Sleep timer
    val sleepTimeRemaining: Long = 0L,
    val sleepModeEnabled: Boolean = false,
    // Desktop-specific features
    val hasDownloadFeature: Boolean = false,
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f,
    // Chapter download progress - which paragraph is currently being downloaded
    val chapterDownloadCurrentParagraph: Int = -1,
    val chapterDownloadTotalParagraphs: Int = 0,
    // Set of paragraphs that have been downloaded during chapter download
    val chapterDownloadedParagraphs: Set<Int> = emptySet(),
    val selectedVoiceModel: String? = null,
    val availableEngines: List<String> = emptyList(),
    val currentEngine: String = "Default",
    // Sentence-level highlighting - timestamp when current paragraph started playing
    val paragraphStartTime: Long = 0L,
    // Enable/disable sentence highlighting (can be toggled in settings)
    val sentenceHighlightEnabled: Boolean = true,
    // TTS Speed Calibration - calculated from first paragraph timing
    // null = not yet calibrated (first paragraph), value = calibrated WPM at 1.0x speed
    val calibratedWPM: Float? = null,
    // Whether calibration is complete (first paragraph has finished)
    val isCalibrated: Boolean = false,
    // Whether TTS engine is ready to speak
    val isTTSReady: Boolean = false,
    // Text merging state - tracks which original paragraphs are in current merged chunk
    val mergedChunkParagraphs: List<Int> = emptyList(),
    val isMergingEnabled: Boolean = false,
    val currentMergedChunkIndex: Int = 0,  // Current chunk index (0-based)
    val totalMergedChunks: Int = 0,  // Total number of merged chunks
    // All chunks' paragraph indices - used by page mode to show one page per chunk
    val allChunksParagraphIndices: List<List<Int>> = emptyList(),
    // Chunk generation progress (for showing progress when generating audio in chunk mode)
    val isGeneratingChunkAudio: Boolean = false,
    val chunkGenerationCurrentChunk: Int = 0,
    val chunkGenerationTotalChunks: Int = 0,
    val chunkGenerationEstimatedTimeMs: Long = 0L,
    // Cached audio playback state (for media player UI when playing downloaded audio)
    val usingCachedAudio: Boolean = false,
    val audioPlaybackPosition: Long = 0L,  // Current position in ms
    val audioPlaybackDuration: Long = 0L   // Total duration in ms
) {
    // Pre-computed properties to avoid repeated calculations during recomposition
    val contentSize: Int get() = content.size
    val hasContent: Boolean get() = content.isNotEmpty()
    val hasTranslation: Boolean get() = translatedContent != null && translatedContent.isNotEmpty()
    val progressFraction: Float get() = if (contentSize > 0) (currentReadingParagraph + 1).toFloat() / contentSize else 0f
    // Check if a paragraph is part of the current merged chunk being read
    fun isParagraphInCurrentMergedChunk(index: Int): Boolean = isMergingEnabled && index in mergedChunkParagraphs
}

/**
 * Common TTS Screen Actions interface
 * Marked as @Stable to help Compose understand this interface is stable
 */
@Stable
interface CommonTTSActions {
    fun onPlay()
    fun onPause()
    fun onNextParagraph()
    fun onPreviousParagraph()
    fun onNextChapter()
    fun onPreviousChapter()
    fun onParagraphClick(index: Int)
    fun onToggleTranslation()
    fun onToggleBilingualMode()
    fun onToggleFullScreen()
    fun onSpeedChange(speed: Float)
    fun onAutoNextChange(enabled: Boolean)
    // Desktop-specific actions
    fun onDownloadChapter() {}
    fun onCancelDownload() {}
    fun onSelectEngine(engine: String) {}
    fun onSelectVoice() {}
    fun onOpenSettings() {}
    // Audio seek action for cached audio playback
    fun onSeekAudio(positionMs: Long) {}
}


