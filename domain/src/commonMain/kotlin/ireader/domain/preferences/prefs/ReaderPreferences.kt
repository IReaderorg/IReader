package ireader.domain.preferences.prefs

import ireader.core.prefs.Preference
import ireader.core.prefs.PreferenceStore
import ireader.core.prefs.getEnum
import ireader.domain.models.prefs.PreferenceValues
import ireader.domain.models.reading.ReaderTextDefaults
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn

class ReaderPreferences constructor(
    private val preferenceStore: PreferenceStore,
) {
    companion object PreferenceKeys {
        private const val FOLLOW_FONT_SIZE = -1
        const val SAVED_FONT_SIZE_PREFERENCES = "reader_font_size"
        const val SELECTED_FONT_ID = "selected_font_id"

        const val SAVED_BRIGHTNESS_PREFERENCES = "reader_brightness"
        const val SAVED_IMMERSIVE_MODE_PREFERENCES = "reader_immersive_mode"
        const val SAVED_AUTO_BRIGHTNESS_PREFERENCES = "reader_auto_brightness"
        const val READING_MODE = "reader_mode"


        const val SAVED_TEXT_COLOR = "text_color"
        const val SAVED_FONT_HEIGHT = "font_height"
        const val SAVED_PARAGRAPH_DISTANCE = "paragraph_distance"
        const val SAVED_PARAGRAPH_INDENT = "paragraph_indent"
        const val SAVED_ORIENTATION = "orientation_reader_screen"
        const val SLEEP_TIMER = "tts_sleep_timer"
        const val SLEEP_TIMER_MODE = "tts_sleep_mode"

        const val SCROLL_MODE = "scroll_mode"
        const val AUTO_SCROLL_MODE_INTERVAL = "auto_scroll_mode_interval"
        const val AUTO_SCROLL_MODE_OFFSET = "auto_scroll_mode_offset"
        const val SCROLL_INDICATOR_PADDING = "scroll_indicator_padding"
        const val SCROLL_INDICATOR_WIDTH = "scroll_indicator_width"
        const val SCROLL_INDICATOR_IS_ENABLE = "scroll_indicator_is_enable"
        const val SCROLL_INDICATOR_IS_DRAGGABLE = "scroll_indicator_is_draggable"
        const val SCROLL_INDICATOR_SELECTED_COLOR = "scroll_indicator_selected_color"
        const val SCROLL_INDICATOR_UNSELECTED_COLOR = "scroll_indicator_unselected_color"
        const val SCROLL_INDICATOR_ALIGNMENT = "scroll_indicator_alignment"
        const val SELECTABLE_TEXT = "selectable_text"
        const val TEXT_ALIGNMENT = "text_alignment"
        const val SHOW_CURRENT_TIME = "pref_show_current_time"

        const val TEXT_READER_SPEECH_RATE = "text_reader_speech_rate"
        const val TEXT_READER_SPEECH_PITCH = "text_reader_speech_pitch"
        const val TEXT_READER_SPEECH_LANGUAGE = "text_reader_speech_language"
        const val TEXT_READER_SPEECH_VOICE = "text_reader_speech_selected_voice"
        const val TEXT_READER_AUTO_NEXT = "text_reader_auto_next"
        
        // Default content filter patterns for common navigation hints and website promotions
        // Users can add more patterns or modify these in settings
        const val DEFAULT_CONTENT_FILTER_PATTERNS = """Use arrow keys.*chapter
(?:A|D|←|→).*(?:PREV|NEXT).*chapter
(?:Previous|Next).*Chapter.*(?:←|→|A|D)
Read more at.*
Visit.*for more chapters"""
    }

    fun brightness(): Preference<Float> {
        return preferenceStore.getFloat(SAVED_BRIGHTNESS_PREFERENCES, .5F)
    }

    fun immersiveMode(): Preference<Boolean> {
        return preferenceStore.getBoolean(SAVED_IMMERSIVE_MODE_PREFERENCES, false)
    }

    fun autoBrightness(): Preference<Boolean> {
        return preferenceStore.getBoolean(SAVED_AUTO_BRIGHTNESS_PREFERENCES, true)
    }

    fun fontSize(): Preference<Int> {
        return preferenceStore.getInt(SAVED_FONT_SIZE_PREFERENCES, ReaderTextDefaults.FONT_SIZE)
    }

    // Keep the stored keys and distinguish an absent override from an intentional zero.
    private fun relativeToFontSize(key: String, scale: (Int) -> Int): Preference<Int> {
        val stored = preferenceStore.getInt(key, FOLLOW_FONT_SIZE)
        val size = fontSize()
        return object : Preference<Int> by stored {
            override fun defaultValue() = scale(size.get())

            override fun get() = stored.get().takeUnless { it == FOLLOW_FONT_SIZE } ?: defaultValue()

            override fun changes() = combine(stored.changes(), size.changes()) { value, fontSize ->
                if (value == FOLLOW_FONT_SIZE) scale(fontSize) else value
            }.distinctUntilChanged()

            override fun stateIn(scope: CoroutineScope) = changes().stateIn(scope, SharingStarted.Eagerly, get())
        }
    }

    fun selectedFontId(): Preference<String> {
        return preferenceStore.getString(SELECTED_FONT_ID, "")
    }

    fun followTTSSpeaker(): Preference<Boolean> {
        return preferenceStore.getBoolean("follow_tts_speaker",false)
    }



    fun webViewIntegration(): Preference<Boolean> {
        return preferenceStore.getBoolean("webView_integration", false)
    }
    
    fun backgroundImageId(): Preference<String> = preferenceStore.getString("reader_background_image_id", "")

    fun textShadow(): Preference<Boolean> = preferenceStore.getBoolean("reader_text_shadow", false)

    fun webViewBackgroundMode(): Preference<Boolean> {
        return preferenceStore.getBoolean("webView_background_mode", true)
    }





    fun scrollBarAlignment(): Preference<PreferenceValues.PreferenceTextAlignment> {
        return preferenceStore.getEnum(SCROLL_INDICATOR_ALIGNMENT, PreferenceValues.PreferenceTextAlignment.Right)
    }
    fun ttsIconAlignments(): Preference<PreferenceValues.PreferenceAlignment> {
        return preferenceStore.getEnum("tts_icons_alignments", PreferenceValues.PreferenceAlignment.TopLeft)
    }

    fun lineHeight() = relativeToFontSize(SAVED_FONT_HEIGHT, ReaderTextDefaults::lineHeight)

    fun readingMode(): Preference<ReadingMode> {
        return preferenceStore.getEnum(READING_MODE, ReadingMode.Continues)
    }

    /**
     * Persists the mode the reader actually observes and the default used for new books.
     * Both must be written: settings screens use [defaultReadingMode] while the reader screen
     * observes [readingMode].
     */
    fun setActiveReadingMode(mode: ReadingMode) {
        readingMode().set(mode)
        defaultReadingMode().set(mode)
    }

    fun paragraphDistance() = relativeToFontSize(SAVED_PARAGRAPH_DISTANCE, ReaderTextDefaults::paragraphDistance)


    fun sleepTime(): Preference<Long> {
        return preferenceStore.getLong(SLEEP_TIMER, 15)
    }

    fun sleepMode(): Preference<Boolean> {
        return preferenceStore.getBoolean(SLEEP_TIMER_MODE, false)
    }

    fun bionicReading(): Preference<Boolean> {
        return preferenceStore.getBoolean("ENABLE_BIONIC_READING", false)
    }

    fun textAlign(): Preference<PreferenceValues.PreferenceTextAlignment> {
        return preferenceStore.getEnum(
            TEXT_ALIGNMENT,
            PreferenceValues.PreferenceTextAlignment.Left
        )
    }

    fun paragraphIndent(): Preference<Int> {
        return preferenceStore.getInt(SAVED_PARAGRAPH_INDENT, ReaderTextDefaults.PARAGRAPH_INDENT)
    }

    fun topMargin() = relativeToFontSize("reader_top_margin", ReaderTextDefaults::verticalMargin)

    fun leftMargin() = relativeToFontSize("reader_left_margin", ReaderTextDefaults::sideMargin)

    fun rightMargin() = relativeToFontSize("reader_right_margin", ReaderTextDefaults::sideMargin)

    fun bottomMargin() = relativeToFontSize("reader_bottom_margin", ReaderTextDefaults::verticalMargin)

    fun topContentPadding(): Preference<Int> {
        return preferenceStore.getInt("reader_top_padding", 0)
    }

    fun bottomContentPadding(): Preference<Int> {
        return preferenceStore.getInt("reader_bottom_padding", 0)
    }

    fun betweenLetterSpaces(): Preference<Int> {
        return preferenceStore.getInt("reader_text_space", ReaderTextDefaults.LETTER_SPACING)
    }

    fun textWeight(): Preference<Int> {
        return preferenceStore.getInt("reader_text_weight", ReaderTextDefaults.TEXT_WEIGHT)
    }

    fun screenAlwaysOn(): Preference<Boolean> {
        return preferenceStore.getBoolean("reader_always_on", false)
    }

    fun scrollMode(): Preference<Boolean> {
        return preferenceStore.getBoolean(SCROLL_MODE, true)
    }

    fun showScrollIndicator(): Preference<Boolean> {
        return preferenceStore.getBoolean(SCROLL_INDICATOR_IS_ENABLE, true)
    }

    fun scrollbarMode(): Preference<PreferenceValues.ScrollbarSelectionMode> {
        return preferenceStore.getEnum(
            SCROLL_INDICATOR_IS_DRAGGABLE,
            PreferenceValues.ScrollbarSelectionMode.Full
        )
    }

    fun selectableText(): Preference<Boolean> {
        return preferenceStore.getBoolean(SELECTABLE_TEXT, false)
    }

    fun autoScrollInterval(): Preference<Long> {
        return preferenceStore.getLong(AUTO_SCROLL_MODE_INTERVAL, 5000L)
    }

    fun autoScrollOffset(): Preference<Int> {
        return preferenceStore.getInt(AUTO_SCROLL_MODE_OFFSET, 1)
    }

    fun readingSpeedWPM(): Preference<Int> {
        return preferenceStore.getInt("reading_speed_wpm", 225)
    }

    fun scrollIndicatorWith(): Preference<Int> {
        return preferenceStore.getInt(SCROLL_INDICATOR_WIDTH, 2)
    }

    fun scrollIndicatorPadding(): Preference<Int> {
        return preferenceStore.getInt(SCROLL_INDICATOR_PADDING, 4)
    }

    fun speechRate(): Preference<Float> {
        return preferenceStore.getFloat(TEXT_READER_SPEECH_RATE, .8f)
    }

    fun readerAutoNext(): Preference<Boolean> {
        return preferenceStore.getBoolean(TEXT_READER_AUTO_NEXT, false)
    }

    fun autoNextChapter(): Preference<Boolean> {
        return preferenceStore.getBoolean(TEXT_READER_AUTO_NEXT, false)
    }

    fun speechPitch(): Preference<Float> {
        return preferenceStore.getFloat(TEXT_READER_SPEECH_PITCH, .8f)
    }

    fun speechVoice(): Preference<String> {
        return preferenceStore.getString(TEXT_READER_SPEECH_VOICE, "")
    }

    fun speechLanguage(): Preference<String> {
        return preferenceStore.getString(TEXT_READER_SPEECH_LANGUAGE, "")
    }


    fun showChapterNumberPreferences(): Preference<ChapterDisplayMode> {
        return preferenceStore.getEnum("chapter_layout_mode", ChapterDisplayMode.Default)
    }

    /**
     * Chapter list display mode for a single book.
     *
     * Defaults to the global chapter display mode so existing books keep their
     * current look until the reader changes it for that book.
     */
    fun showChapterNumberPreferences(bookId: Long): Preference<ChapterDisplayMode> {
        if (bookId <= 0L) return showChapterNumberPreferences()
        return preferenceStore.getEnum(
            perBookChapterKey("chapter_layout_mode", bookId),
            showChapterNumberPreferences().get(),
        )
    }
    fun translatorEngine(): Preference<Long> {
        return preferenceStore.getLong("translatorEngine", 11L)
    }
    
    // Plugin-based translation engine ID (if using a plugin)
    // Requirements: 4.2
    fun translatorPluginId(): Preference<String> {
        return preferenceStore.getString("translator_plugin_id", "")
    }

    fun translatorOriginLanguage(): Preference<String> {
        return preferenceStore.getString("translator_origin_language", "en")
    }
    fun translatorTargetLanguage(): Preference<String> {
        return preferenceStore.getString("translator_target_language", "en")
    }
    fun translatorContentType(): Preference<Int> {
        return preferenceStore.getInt("translator_content_type", 0)
    }
    fun translatorToneType(): Preference<Int> {
        return preferenceStore.getInt("translator_tone_type", 0)
    }
    fun translatorPreserveStyle(): Preference<Boolean> {
        return preferenceStore.getBoolean("translator_preserve_style", true)
    }
    fun translationContextSize(): Preference<Int> {
        return preferenceStore.getInt("translation_context_size", 0)
    }
    fun engineContextSize(engineId: Long): Preference<Int> {
        return preferenceStore.getInt("translator_context_size_$engineId", 0)
    }
    fun getEffectiveContextSize(engineId: Long, defaultSize: Int): Int {
        val engineSpecific = engineContextSize(engineId).get()
        if (engineSpecific > 0) return engineSpecific
        val global = translationContextSize().get()
        if (global > 0) return global
        return defaultSize
    }
    fun translationParagraphChunkSize(): Preference<Int> {
        return preferenceStore.getInt("translation_paragraph_chunk_size", 0)
    }
    fun engineParagraphChunkSize(engineId: Long): Preference<Int> {
        return preferenceStore.getInt("translator_paragraph_chunk_size_$engineId", 0)
    }
    fun getEffectiveParagraphChunkSize(engineId: Long, defaultSize: Int = 12): Int {
        val engineSpecific = engineParagraphChunkSize(engineId).get()
        if (engineSpecific > 0) return engineSpecific
        val global = translationParagraphChunkSize().get()
        if (global > 0) return global
        return defaultSize
    }
    fun openAIApiKey(): Preference<String> {
        return preferenceStore.getString("openai_api_key", "")
    }
    fun openAIBaseUrl(): Preference<String> {
        return preferenceStore.getString("openai_base_url", "https://api.openai.com/v1")
    }
    fun openAIModel(): Preference<String> {
        return preferenceStore.getString("openai_model", "gpt-3.5-turbo")
    }
    fun deepSeekApiKey(): Preference<String> {
        return preferenceStore.getString("deepseek_api_key", "")
    }
    fun geminiApiKey(): Preference<String> {
        return preferenceStore.getString("gemini_api_key", "")
    }
    
    fun claudeApiKey(): Preference<String> {
        return preferenceStore.getString("claude_api_key", "")
    }
    fun claudeModel(): Preference<String> {
        return preferenceStore.getString("claude_model", "claude-3-5-sonnet-20241022")
    }
    
    fun pollinationsApiKey(): Preference<String> {
        return preferenceStore.getString("pollinations_api_key", "")
    }
    
    fun openRouterApiKey(): Preference<String> {
        return preferenceStore.getString("openrouter_api_key", "")
    }
    fun openRouterModel(): Preference<String> {
        return preferenceStore.getString("openrouter_model", "openrouter/auto")
    }
    
    fun nvidiaApiKey(): Preference<String> {
        return preferenceStore.getString("nvidia_api_key", "")
    }
    fun nvidiaModel(): Preference<String> {
        return preferenceStore.getString("nvidia_model", "meta/llama-3.1-8b-instruct")
    }
    
    fun huggingFaceApiKey(): Preference<String> {
        return preferenceStore.getString("huggingface_api_key", "")
    }
    
    fun stabilityAiApiKey(): Preference<String> {
        return preferenceStore.getString("stability_ai_api_key", "")
    }

    fun ollamaServerUrl(): Preference<String> {
        return preferenceStore.getString("ollama_server_url", "http://localhost:11434")
    }
    fun ollamaModel(): Preference<String> {
        return preferenceStore.getString("ollama_model", "llama2")
    }
    fun chatGptCookies(): Preference<String> {
        return preferenceStore.getString("chatgpt_cookies", "")
    }
    
    fun deepSeekCookies(): Preference<String> {
        return preferenceStore.getString("deepseek_cookies", "")
    }
    
    fun autoPreloadNextChapter(): Preference<Boolean> {
        return preferenceStore.getBoolean("auto_preload_next_chapter", true)
    }
    
    fun preloadOnlyOnWifi(): Preference<Boolean> {
        return preferenceStore.getBoolean("preload_only_on_wifi", true)
    }
    
    fun chatGptPrompt(): Preference<String> {
        return preferenceStore.getString("chatgpt_prompt", "")
    }

    // User-selected Gemini model preference
    fun geminiModel(): Preference<String> {
        return preferenceStore.getString("gemini_model", "")
    }
    
    // Custom prompt to append to translation prompts for user customization
    fun translationCustomPrompt(): Preference<String> {
        return preferenceStore.getString("translation_custom_prompt", "")
    }

    fun chapterSortType(): Preference<String> {
        return preferenceStore.getString("chapter_sort_type", "Default")
    }

    fun chapterSortAscending(): Preference<Boolean> {
        return preferenceStore.getBoolean("chapter_sort_ascending", true)
    }

    /**
     * Chapter sort type for a single book.
     *
     * Each book can keep its own chapter order; until a book is given an
     * override it follows the global default.
     */
    fun chapterSortType(bookId: Long): Preference<String> {
        if (bookId <= 0L) return chapterSortType()
        return preferenceStore.getString(
            perBookChapterKey("chapter_sort_type", bookId),
            chapterSortType().get(),
        )
    }

    /**
     * Chapter sort direction for a single book.
     */
    fun chapterSortAscending(bookId: Long): Preference<Boolean> {
        if (bookId <= 0L) return chapterSortAscending()
        return preferenceStore.getBoolean(
            perBookChapterKey("chapter_sort_ascending", bookId),
            chapterSortAscending().get(),
        )
    }

    /**
     * Serialized chapter filters for a single book.
     *
     * Empty means no filters are active for that book.
     */
    fun chapterFilters(bookId: Long): Preference<String> {
        val global = preferenceStore.getString("chapter_filters", "")
        if (bookId <= 0L) return global
        return preferenceStore.getString(perBookChapterKey("chapter_filters", bookId), global.get())
    }

    private fun perBookChapterKey(base: String, bookId: Long): String = "${base}_$bookId"
    
    // Translation mode preferences
    fun showTranslatedContent(): Preference<Boolean> {
        return preferenceStore.getBoolean("show_translated_content", false)
    }
    
    fun autoSaveTranslations(): Preference<Boolean> {
        return preferenceStore.getBoolean("auto_save_translations", true)
    }
    
    fun applyGlossaryToTranslations(): Preference<Boolean> {
        return preferenceStore.getBoolean("apply_glossary_to_translations", true)
    }
    
    // Bilingual mode preferences
    fun bilingualModeEnabled(): Preference<Boolean> {
        return preferenceStore.getBoolean("bilingual_mode_enabled", false)
    }
    
    fun bilingualModeLayout(): Preference<Int> {
        // 0 = SIDE_BY_SIDE, 1 = PARAGRAPH_BY_PARAGRAPH
        return preferenceStore.getInt("bilingual_mode_layout", 0)
    }
    
    // Volume key navigation
    fun volumeKeyNavigation(): Preference<Boolean> {
        return preferenceStore.getBoolean("volume_key_navigation", false)
    }

    fun volumeKeyInverted(): Preference<Boolean> {
        return preferenceStore.getBoolean("reader_volume_keys_inverted", false)
    }

    // Paragraph translation menu
    fun paragraphTranslationEnabled(): Preference<Boolean> {
        return preferenceStore.getBoolean("paragraph_translation_enabled", false)
    }
    
    // TTS with translated text
    fun useTTSWithTranslatedText(): Preference<Boolean> {
        return preferenceStore.getBoolean("use_tts_with_translated_text", false)
    }
    
    // Auto-translate next chapter when TTS advances
    fun autoTranslateNextChapter(): Preference<Boolean> {
        return preferenceStore.getBoolean("auto_translate_next_chapter", false)
    }
    
    // Default reading mode for new books
    fun defaultReadingMode(): Preference<ReadingMode> {
        return preferenceStore.getEnum("default_reading_mode", ReadingMode.Continues)
    }
    
    // Reading break reminder preferences
    fun readingBreakReminderEnabled(): Preference<Boolean> {
        return preferenceStore.getBoolean("reading_break_reminder_enabled", false)
    }
    
    fun readingBreakInterval(): Preference<Int> {
        // Interval in minutes: 30, 45, 60, 90, 120
        return preferenceStore.getInt("reading_break_interval", 60)
    }
    
    fun lastReadingBreakPromptTime(): Preference<Long> {
        return preferenceStore.getLong("last_reading_break_prompt_time", 0L)
    }


    // ========== Advanced Reader System (Mihon-inspired) ==========
    // Requirements: 5.1, 5.2, 11.1, 11.2, 11.4, 11.5, 8.1, 8.2

    // Page transitions and animations
    fun pageTransitions(): Preference<Boolean> {
        return preferenceStore.getBoolean("pref_enable_transitions_key", true)
    }

    fun flashOnPageChange(): Preference<Boolean> {
        return preferenceStore.getBoolean("pref_reader_flash", false)
    }

    fun flashDurationMillis(): Preference<Int> {
        return preferenceStore.getInt("pref_reader_flash_duration", 100)
    }

    fun flashPageInterval(): Preference<Int> {
        return preferenceStore.getInt("pref_reader_flash_interval", 1)
    }

    fun flashColor(): Preference<FlashColor> {
        return preferenceStore.getEnum("pref_reader_flash_mode", FlashColor.BLACK)
    }

    fun doubleTapAnimSpeed(): Preference<Int> {
        return preferenceStore.getInt("pref_double_tap_anim_speed", 500)
    }

    // Display preferences
    fun showPageNumber(): Preference<Boolean> {
        return preferenceStore.getBoolean("pref_show_page_number_key", true)
    }

    fun showCurrentTime(): Preference<Boolean> {
        return preferenceStore.getBoolean(SHOW_CURRENT_TIME, false)
    }

    fun showReadingMode(): Preference<Boolean> {
        return preferenceStore.getBoolean("pref_show_reading_mode", true)
    }

    fun fullscreen(): Preference<Boolean> {
        return preferenceStore.getBoolean("fullscreen", true)
    }

    fun drawUnderCutout(): Preference<Boolean> {
        return preferenceStore.getBoolean("cutout_short", true)
    }

    fun keepScreenOn(): Preference<Boolean> {
        return preferenceStore.getBoolean("pref_keep_screen_on_key", false)
    }

    // Viewer modes and orientation
    fun defaultReaderMode(): Preference<Int> {
        return preferenceStore.getInt("pref_default_reading_mode_key", ReaderMode.VERTICAL.flagValue)
    }

    fun defaultOrientationType(): Preference<Int> {
        return preferenceStore.getInt("pref_default_orientation_type_key", ReaderOrientation.FREE.flagValue)
    }

    // Zoom and scaling
    fun webtoonDoubleTapZoomEnabled(): Preference<Boolean> {
        return preferenceStore.getBoolean("pref_enable_double_tap_zoom_webtoon", true)
    }

    fun imageScaleType(): Preference<Int> {
        return preferenceStore.getInt("pref_image_scale_type_key", 1)
    }

    fun zoomStart(): Preference<Int> {
        return preferenceStore.getInt("pref_zoom_start_key", 1)
    }

    fun landscapeZoom(): Preference<Boolean> {
        return preferenceStore.getBoolean("landscape_zoom", true)
    }

    fun navigateToPan(): Preference<Boolean> {
        return preferenceStore.getBoolean("navigate_pan", true)
    }

    // Cropping and padding
    fun cropBorders(): Preference<Boolean> {
        return preferenceStore.getBoolean("crop_borders", false)
    }

    fun cropBordersWebtoon(): Preference<Boolean> {
        return preferenceStore.getBoolean("crop_borders_webtoon", false)
    }

    fun webtoonSidePadding(): Preference<Int> {
        return preferenceStore.getInt("webtoon_side_padding", 0)
    }

    fun webtoonDisableZoomOut(): Preference<Boolean> {
        return preferenceStore.getBoolean("webtoon_disable_zoom_out", false)
    }

    // Theme and appearance
    fun readerTheme(): Preference<Int> {
        return preferenceStore.getInt("pref_reader_theme_key", 1)
    }

    fun alwaysShowChapterTransition(): Preference<Boolean> {
        return preferenceStore.getBoolean("always_show_chapter_transition", true)
    }

    fun readerHideThreshold(): Preference<ReaderHideThreshold> {
        return preferenceStore.getEnum("reader_hide_threshold", ReaderHideThreshold.LOW)
    }

    // Dual page support
    fun dualPageSplitPaged(): Preference<Boolean> {
        return preferenceStore.getBoolean("pref_dual_page_split", false)
    }

    fun dualPageInvertPaged(): Preference<Boolean> {
        return preferenceStore.getBoolean("pref_dual_page_invert", false)
    }

    fun dualPageSplitWebtoon(): Preference<Boolean> {
        return preferenceStore.getBoolean("pref_dual_page_split_webtoon", false)
    }

    fun dualPageInvertWebtoon(): Preference<Boolean> {
        return preferenceStore.getBoolean("pref_dual_page_invert_webtoon", false)
    }

    fun dualPageRotateToFit(): Preference<Boolean> {
        return preferenceStore.getBoolean("pref_dual_page_rotate", false)
    }

    fun dualPageRotateToFitInvert(): Preference<Boolean> {
        return preferenceStore.getBoolean("pref_dual_page_rotate_invert", false)
    }

    fun dualPageRotateToFitWebtoon(): Preference<Boolean> {
        return preferenceStore.getBoolean("pref_dual_page_rotate_webtoon", false)
    }

    fun dualPageRotateToFitInvertWebtoon(): Preference<Boolean> {
        return preferenceStore.getBoolean("pref_dual_page_rotate_invert_webtoon", false)
    }

    // Color filter system
    fun customBrightness(): Preference<Boolean> {
        return preferenceStore.getBoolean("pref_custom_brightness_key", false)
    }

    fun customBrightnessValue(): Preference<Int> {
        return preferenceStore.getInt("custom_brightness_value", 0)
    }

    fun colorFilter(): Preference<Boolean> {
        return preferenceStore.getBoolean("pref_color_filter_key", false)
    }

    fun colorFilterValue(): Preference<Int> {
        return preferenceStore.getInt("color_filter_value", 0)
    }

    fun colorFilterMode(): Preference<Int> {
        return preferenceStore.getInt("color_filter_mode", 0)
    }

    fun grayscale(): Preference<Boolean> {
        return preferenceStore.getBoolean("pref_grayscale", false)
    }

    fun invertedColors(): Preference<Boolean> {
        return preferenceStore.getBoolean("pref_inverted_colors", false)
    }

    // Navigation controls
    fun readWithLongTap(): Preference<Boolean> {
        return preferenceStore.getBoolean("reader_long_tap", true)
    }

    fun readWithVolumeKeys(): Preference<Boolean> = volumeKeyNavigation()
    fun readWithVolumeKeysInverted(): Preference<Boolean> = volumeKeyInverted()

    fun navigationModePager(): Preference<Int> {
        return preferenceStore.getInt("reader_navigation_mode_pager", 0)
    }

    fun navigationModeWebtoon(): Preference<Int> {
        return preferenceStore.getInt("reader_navigation_mode_webtoon", 0)
    }

    fun pagerNavInverted(): Preference<TappingInvertMode> {
        return preferenceStore.getEnum("reader_tapping_inverted", TappingInvertMode.NONE)
    }

    fun webtoonNavInverted(): Preference<TappingInvertMode> {
        return preferenceStore.getEnum("reader_tapping_inverted_webtoon", TappingInvertMode.NONE)
    }

    fun showNavigationOverlayNewUser(): Preference<Boolean> {
        return preferenceStore.getBoolean("reader_navigation_overlay_new_user", true)
    }

    fun showNavigationOverlayOnStart(): Preference<Boolean> {
        return preferenceStore.getBoolean("reader_navigation_overlay_on_start", false)
    }

    // Chapter navigation
    fun skipRead(): Preference<Boolean> {
        return preferenceStore.getBoolean("skip_read", false)
    }

    fun skipFiltered(): Preference<Boolean> {
        return preferenceStore.getBoolean("skip_filtered", true)
    }

    fun skipDupe(): Preference<Boolean> {
        return preferenceStore.getBoolean("skip_dupe", false)
    }

    // Reader statistics tracking
    fun trackReadingTime(): Preference<Boolean> {
        return preferenceStore.getBoolean("track_reading_time", true)
    }

    fun totalReadingTimeMillis(): Preference<Long> {
        return preferenceStore.getLong("total_reading_time_millis", 0L)
    }

    fun currentSessionStartTime(): Preference<Long> {
        return preferenceStore.getLong("current_session_start_time", 0L)
    }

    fun pagesRead(): Preference<Long> {
        return preferenceStore.getLong("pages_read", 0L)
    }

    fun chaptersCompleted(): Preference<Long> {
        return preferenceStore.getLong("chapters_completed", 0L)
    }


    // Daily reading goal (in minutes)
    fun dailyReadingGoal(): Preference<Int> {
        return preferenceStore.getInt("daily_reading_goal", 30)
    }
    
    // Show reading time indicator in reader screen
    fun showReadingTimeIndicator(): Preference<Boolean> {
        return preferenceStore.getBoolean("show_reading_time_indicator", false)
    }

    // TTS preferences
    fun ttsSpeed(): Preference<Float> {
        return preferenceStore.getFloat("tts_speed", 1.0f)
    }

    fun ttsPitch(): Preference<Float> {
        return preferenceStore.getFloat("tts_pitch", 1.0f)
    }

    fun ttsVoice(): Preference<String> {
        return preferenceStore.getString("tts_voice", "")
    }

    fun ttsAutoPlay(): Preference<Boolean> {
        return preferenceStore.getBoolean("tts_auto_play", false)
    }

    fun ttsPauseOnExit(): Preference<Boolean> {
        return preferenceStore.getBoolean("tts_pause_on_exit", true)
    }

    fun ttsImmersiveMode(): Preference<Boolean> {
        return preferenceStore.getBoolean("tts_immersive_mode", immersiveMode().get())
    }

    fun ttsHighlightText(): Preference<Boolean> {
        return preferenceStore.getBoolean("tts_highlight_text", true)
    }

    fun ttsSkipEmptyLines(): Preference<Boolean> {
        return preferenceStore.getBoolean("tts_skip_empty_lines", true)
    }
    
    // Performance preferences for older devices
    fun reducedAnimations(): Preference<Boolean> {
        return preferenceStore.getBoolean("reduced_animations", false)
    }
    
    // ========== Content Regex Filter ==========
    // Allows users to remove unwanted text patterns from chapter content
    // Applied to both Reader and TTS screens
    
    /**
     * Enable regex-based content filtering
     */
    fun contentFilterEnabled(): Preference<Boolean> {
        return preferenceStore.getBoolean("content_filter_enabled", false)
    }
    
    /**
     * Regex patterns to remove from content (one per line)
     * 
     * Default patterns include common navigation hints and website promotions.
     * Users can add their own patterns or modify existing ones.
     * 
     * Pattern syntax:
     * - Use .* for "any characters"
     * - Use \\[ and \\] for literal brackets
     * - Patterns are case-insensitive
     */
    fun contentFilterPatterns(): Preference<String> {
        return preferenceStore.getString("content_filter_patterns", DEFAULT_CONTENT_FILTER_PATTERNS)
    }
    
    // TTS Screen Display Preferences
    fun ttsUseCustomColors(): Preference<Boolean> {
        return preferenceStore.getBoolean("tts_use_custom_colors", false)
    }
    
    fun ttsBackgroundColor(): Preference<Long> {
        // Default: Dark color 0xFF1E1E1E
        return preferenceStore.getLong("tts_background_color", 0xFF1E1E1E)
    }
    
    fun ttsTextColor(): Preference<Long> {
        // Default: White 0xFFFFFFFF
        return preferenceStore.getLong("tts_text_color", 0xFFFFFFFF)
    }
    
    fun ttsCurrentParagraphColor(): Preference<Long> {
        // Default: White 0xFFFFFFFF (current reading paragraph)
        return preferenceStore.getLong("tts_current_paragraph_color", 0xFFFFFFFF)
    }
    
    fun ttsCurrentParagraphHighlightColor(): Preference<Long> {
        // Default: Transparent 0x00000000 (no highlight)
        return preferenceStore.getLong("tts_current_paragraph_highlight_color", 0x00000000)
    }
    
    fun ttsOtherTextColor(): Preference<Long> {
        // Default: Gray 0xFF808080 (non-current paragraphs)
        return preferenceStore.getLong("tts_other_text_color", 0xFF808080)
    }
    
    fun ttsFontSize(): Preference<Int> {
        return preferenceStore.getInt("tts_font_size", 18)
    }
    
    fun ttsTextAlignment(): Preference<PreferenceValues.PreferenceTextAlignment> {
        return preferenceStore.getEnum("tts_text_alignment", PreferenceValues.PreferenceTextAlignment.Left)
    }
    
    // Sentence-level highlighting for TTS (time-based estimation)
    fun ttsSentenceHighlight(): Preference<Boolean> {
        return preferenceStore.getBoolean("tts_sentence_highlight", false)
    }
    
    // ========== TTS Text Merging Settings ==========
    // Merge multiple paragraphs into one request for better reading experience
    
    /**
     * Number of words to merge for remote TTS engines (Gradio, etc.)
     * Higher values = fewer requests, smoother reading
     * Range: 50-500 words, 0 = disabled
     */
    fun ttsMergeWordsRemote(): Preference<Int> {
        return preferenceStore.getInt("tts_merge_words_remote", 0)
    }
    
    /**
     * Number of words to merge for native TTS engines (Android TTS, Piper, etc.)
     * Range: 50-500 words, 0 = disabled
     */
    fun ttsMergeWordsNative(): Preference<Int> {
        return preferenceStore.getInt("tts_merge_words_native", 0)
    }
    
    // ========== TTS Chapter Audio Caching (Remote Engines Only) ==========
    
    /**
     * Enable downloading and caching whole chapter audio for remote engines
     */
    fun ttsChapterCacheEnabled(): Preference<Boolean> {
        return preferenceStore.getBoolean("tts_chapter_cache_enabled", false)
    }
    
    /**
     * Number of days to keep cached chapter audio before auto-deletion
     * Range: 1-30 days
     */
    fun ttsChapterCacheDays(): Preference<Int> {
        return preferenceStore.getInt("tts_chapter_cache_days", 7)
    }
    
    /**
     * Use TTS v2 architecture (experimental)
     * When enabled, uses the new clean architecture TTS implementation
     */
    fun useTTSV2(): Preference<Boolean> {
        return preferenceStore.getBoolean("use_tts_v2", false)
    }
}

enum class ReadingMode {
    Page,
    Continues,
    InfiniteScroll;

    companion object {
        fun valueOf(index: Int): ReadingMode {
            return entries.getOrElse(index) { Page }
        }

        /** Maps legacy settings-screen values to the enum names persisted by the reader. */
        fun fromSettingValue(value: String): ReadingMode = when (value) {
            "pager", "Page" -> Page
            "continuous_vertical", "Continues" -> Continues
            "webtoon", "InfiniteScroll" -> InfiniteScroll
            else -> Continues
        }
    }

    /** Legacy value used by the enhanced reader settings screen. */
    val settingValue: String
        get() = when (this) {
            Page -> "pager"
            Continues -> "continuous_vertical"
            InfiniteScroll -> "webtoon"
        }
}

enum class ChapterDisplayMode {
    Default,
    SourceTitle,
    ChapterNumber
}

// ========== Advanced Reader Enums (Mihon-inspired) ==========

enum class FlashColor {
    BLACK,
    WHITE,
    WHITE_BLACK
}

enum class ReaderMode(val flagValue: Int) {
    LEFT_TO_RIGHT(1),
    RIGHT_TO_LEFT(2),
    VERTICAL(3),
    WEBTOON(4),
    CONTINUOUS_VERTICAL(5);

    companion object {
        fun fromFlagValue(value: Int): ReaderMode {
            return entries.find { it.flagValue == value } ?: RIGHT_TO_LEFT
        }
    }
}

enum class ReaderOrientation(val flagValue: Int) {
    FREE(0),
    PORTRAIT(1),
    LANDSCAPE(2),
    LOCKED_PORTRAIT(3),
    LOCKED_LANDSCAPE(4);

    companion object {
        fun fromFlagValue(value: Int): ReaderOrientation {
            return entries.find { it.flagValue == value } ?: FREE
        }
    }
}

enum class TappingInvertMode {
    NONE,
    HORIZONTAL,
    VERTICAL,
    BOTH;

    val shouldInvertHorizontal: Boolean
        get() = this == HORIZONTAL || this == BOTH

    val shouldInvertVertical: Boolean
        get() = this == VERTICAL || this == BOTH
}

enum class ReaderHideThreshold(val threshold: Int) {
    HIGHEST(5),
    HIGH(13),
    LOW(31),
    LOWEST(47)
}
