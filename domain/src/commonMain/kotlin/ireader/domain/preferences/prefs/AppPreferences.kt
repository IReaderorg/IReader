package ireader.domain.preferences.prefs

import ireader.core.prefs.Preference
import ireader.core.prefs.PreferenceStore
import ireader.domain.models.common.DomainColor
import ireader.domain.models.library.LibrarySort
import ireader.domain.preferences.models.ReaderColors
import ireader.domain.preferences.models.prefs.IReaderVoice
import ireader.domain.preferences.models.prefs.asDomainColor
import ireader.domain.preferences.models.prefs.asReaderTheme
import ireader.domain.preferences.models.prefs.asVoice

class AppPreferences(
    private val preferenceStore: PreferenceStore,
) {
    companion object PreferenceKeys {
        val DEFAULT_VERSION = 1
        const val SAVED_LIBRARY_LAYOUT_KEY = "library_layout_type"
        const val SAVED_BROWSE_LAYOUT_KEY = "browser_layout_type"

        const val SORT_LIBRARY_SCREEN = "sort_library_screen"
        const val SORT_DESC_LIBRARY_SCREEN = "sort_desc_library_screen"

        /** Services **/
        const val Last_UPDATE_CHECK = "last_update_check"

        /** Setting Pref**/
        const val SAVED_DOH_KEY = "SAVED_DOH_KEY"
        const val DEFAULT_IMAGE_LOADER = "default_image_loader"
        const val SAVED_BACKGROUND_COLOR = "background_color"
        const val SAVED_FONT_PREFERENCES = "reader_font_family"
        const val DATABASE_VERSION = "database_version"
        
        /** WebView Auto-Fetch Preferences **/
        const val AUTO_FETCH_ENABLED = "auto_fetch_enabled"
        const val AUTO_FETCH_BOOK_ENABLED = "auto_fetch_book_enabled"
        const val AUTO_FETCH_CHAPTERS_ENABLED = "auto_fetch_chapters_enabled"
        const val AUTO_FETCH_CHAPTER_CONTENT_ENABLED = "auto_fetch_chapter_content_enabled"
        
        /** Piper TTS Preferences **/
        const val SELECTED_PIPER_MODEL = "selected_piper_model"
        const val DOWNLOADED_MODELS = "downloaded_models"
        
        /** TTS Performance Preferences **/
        const val MAX_CONCURRENT_TTS_PROCESSES = "max_concurrent_tts_processes"

        enum class Orientation {
            Portrait,
            Landscape,
            Unspecified
        }
    }
    fun readerTheme(): Preference<ReaderColors> {
        return preferenceStore.getLong("readerTheme", 0).asReaderTheme()
    }
    fun textColorReader(): Preference<DomainColor> {
        return preferenceStore.getInt(ReaderPreferences.SAVED_TEXT_COLOR, 0xFFE9E9E9.toInt()).asDomainColor()
    }
     fun backgroundColorReader(): Preference<DomainColor> {
        return preferenceStore.getInt(SAVED_BACKGROUND_COLOR, 0xff262626.toInt()).asDomainColor()
    }
     fun backgroundColorTTS(): Preference<ReaderColors> {
        return preferenceStore.getLong("background_color_tts").asReaderTheme()
    }
    fun libraryLayoutType(): Preference<Long> {
        return preferenceStore.getLong(SAVED_LIBRARY_LAYOUT_KEY, 0)
    }
    fun unselectedScrollBarColor(): Preference<DomainColor> {
        return preferenceStore.getInt(ReaderPreferences.SCROLL_INDICATOR_SELECTED_COLOR, 0xFF2A59B6.toInt())
                .asDomainColor()
    }
    fun selectedScrollBarColor(): Preference<DomainColor> {
        return preferenceStore.getInt(ReaderPreferences.SCROLL_INDICATOR_UNSELECTED_COLOR, 0xFF5281CA.toInt())
                .asDomainColor()
    }
    fun orientation(): Preference<Int> {
        return preferenceStore.getInt(
                ReaderPreferences.SAVED_ORIENTATION,
                Orientation.Unspecified.ordinal
        )
    }

    fun exploreLayoutType(): Preference<Long> {
        return preferenceStore.getLong(SAVED_BROWSE_LAYOUT_KEY, 0)
    }
    fun speechVoice(): Preference<IReaderVoice> {
        return preferenceStore.getString(ReaderPreferences.TEXT_READER_SPEECH_VOICE, "").asVoice()
    }

    fun dohStateKey(): Preference<Int> {
        return preferenceStore.getInt(SAVED_DOH_KEY, 0)
    }

    fun appUpdater(): Preference<Boolean> {
        return preferenceStore.getBoolean("app_updater", true)
    }
    fun database_version(): Preference<Int> {
        return preferenceStore.getInt(DATABASE_VERSION, DEFAULT_VERSION)
    }

    fun sortLibraryScreen(): Preference<String> {
        return preferenceStore.getString(SORT_LIBRARY_SCREEN, LibrarySort.Type.LastRead.name)
    }

    fun sortDescLibraryScreen(): Preference<Boolean> {
        return preferenceStore.getBoolean(SORT_DESC_LIBRARY_SCREEN, true)
    }

    fun lastUpdateCheck(): Preference<Long> {
        return preferenceStore.getLong(Last_UPDATE_CHECK, 0)
    }
    
    /**
     * Master toggle for auto-fetch functionality
     */
    fun autoFetchEnabled(): Preference<Boolean> {
        return preferenceStore.getBoolean(AUTO_FETCH_ENABLED, false)
    }
    
    /**
     * Enable auto-fetch for book details
     */
    fun autoFetchBookEnabled(): Preference<Boolean> {
        return preferenceStore.getBoolean(AUTO_FETCH_BOOK_ENABLED, true)
    }
    
    /**
     * Enable auto-fetch for chapter lists
     */
    fun autoFetchChaptersEnabled(): Preference<Boolean> {
        return preferenceStore.getBoolean(AUTO_FETCH_CHAPTERS_ENABLED, true)
    }
    
    /**
     * Enable auto-fetch for chapter content
     */
    fun autoFetchChapterContentEnabled(): Preference<Boolean> {
        return preferenceStore.getBoolean(AUTO_FETCH_CHAPTER_CONTENT_ENABLED, false)
    }
    
    /**
     * Last time a donation prompt was shown (in milliseconds)
     * Used to enforce 30-day cooldown between prompts
     */
    fun lastDonationPromptTime(): Preference<Long> {
        return preferenceStore.getLong("last_donation_prompt_time", 0L)
    }
    
    /**
     * Whether user has completed their first source migration
     * Used to trigger first migration donation prompt
     */
    fun hasCompletedMigration(): Preference<Boolean> {
        return preferenceStore.getBoolean("has_completed_migration", false)
    }
    
    /**
     * Last chapter milestone for which donation prompt was shown
     * Used to avoid showing the same milestone prompt multiple times
     */
    fun lastDonationMilestone(): Preference<Int> {
        return preferenceStore.getInt("last_donation_milestone", 0)
    }
    
    /**
     * Selected Piper TTS voice model ID
     */
    fun selectedPiperModel(): Preference<String> {
        return preferenceStore.getString(SELECTED_PIPER_MODEL, "")
    }
    
    /**
     * List of downloaded Piper voice model IDs (comma-separated)
     */
    fun downloadedModels(): Preference<Set<String>> {
        return preferenceStore.getStringSet(DOWNLOADED_MODELS, emptySet())
    }
    
    /**
     * Maximum number of concurrent TTS processes (for Kokoro/Maya)
     * Default: 2, Range: 1-4
     */
    fun maxConcurrentTTSProcesses(): Preference<Int> {
        return preferenceStore.getInt(MAX_CONCURRENT_TTS_PROCESSES, 2)
    }
    
    /**
     * Selected Kokoro TTS voice ID
     * Default: "af_bella" (Bella - American Female, warm and friendly)
     * Available voices: af_bella, af_sarah, am_adam, bf_emma, bm_george, etc.
     */
    fun selectedKokoroVoice(): Preference<String> {
        return preferenceStore.getString("selected_kokoro_voice", "af_bella")
    }

    /**
     * Whether Kokoro TTS is installed and verified. Persists across launches so the user
     * doesn't re-run Install every time. True after a successful install/verify; false
     * only on uninstall or failed verification.
     */
    fun kokoroAvailable(): Preference<Boolean> {
        return preferenceStore.getBoolean("kokoro_available", false)
    }

    /**
     * User's preferred TTS engine for reading. Values: "PIPER", "KOKORO", "GRADIO",
     * "SIMULATION" (matches DesktopTTSService.TTSEngine and v2 EngineType names).
     */
    fun selectedTTSEngine(): Preference<String> {
        return preferenceStore.getString("selected_tts_engine", "PIPER")
    }

    /**
     * Optional override for the Python interpreter Kokoro TTS uses. Empty = auto-discover
     * (PATH + common install locations). Set from Settings -> TTS if Python lives somewhere
     * non-standard (pyenv, conda, a venv, a system package). Must be Python 3.8-3.12.
     */
    fun kokoroPythonPath(): Preference<String> {
        return preferenceStore.getString("kokoro_python_path", "")
    }
    
    /**
     * Selected AI TTS provider
     */
    fun selectedAITTSProvider(): Preference<String> {
        return preferenceStore.getString("selected_ai_tts_provider", "NATIVE_ANDROID")
    }
    
    /**
     * Enable AI TTS
     */
    fun useAITTS(): Preference<Boolean> {
        return preferenceStore.getBoolean("use_ai_tts", false)
    }
    
    /**
     * Selected AI voice ID
     */
    fun selectedAIVoiceId(): Preference<String> {
        return preferenceStore.getString("selected_ai_voice_id", "en_US-amy-low")
    }
    // ==================== Gradio TTS Settings ====================
    
    /**
     * Enable Gradio TTS (generic support for any Gradio-based TTS)
     */
    fun useGradioTTS(): Preference<Boolean> {
        return preferenceStore.getBoolean("use_gradio_tts", false)
    }
    
    /**
     * Active Gradio TTS configuration ID
     */
    fun activeGradioConfigId(): Preference<String> {
        return preferenceStore.getString("active_gradio_config_id", "")
    }
    
    /**
     * Gradio TTS configurations JSON (stores all preset and custom configs)
     */
    fun gradioTTSConfigs(): Preference<String> {
        return preferenceStore.getString("gradio_tts_configs", "")
    }
    
    /**
     * Gradio TTS speech speed (global override)
     */
    fun gradioTTSSpeed(): Preference<Float> {
        return preferenceStore.getFloat("gradio_tts_speed", 1.0f)
    }
    
    /**
     * Gradio TTS Space URL (direct URL input)
     */
    fun activeGradioSpaceUrl(): Preference<String> {
        return preferenceStore.getString("active_gradio_space_url", "")
    }
    
    /**
     * Gradio TTS API Key (for private spaces)
     */
    fun activeGradioApiKey(): Preference<String> {
        return preferenceStore.getString("active_gradio_api_key", "")
    }

    // ==================== Local Server TTS Settings ====================

    /**
     * Whether to use Local TTS server (e.g. Chatterbox Persian TTS)
     */
    fun useLocalTTS(): Preference<Boolean> {
        return preferenceStore.getBoolean("use_local_tts", false)
    }

    /**
     * Local TTS Server configurations JSON
     */
    fun localTTSConfig(): Preference<String> {
        return preferenceStore.getString("local_tts_config", "")
    }

    // ==================== App Update Settings ====================
    
    /**
     * Timestamp when user clicked "Remind me later" for app update
     * Update dialog will be shown again after 7 days
     */
    fun updateRemindLaterTime(): Preference<Long> {
        return preferenceStore.getLong("update_remind_later_time", 0L)
    }
    
    /**
     * Version that was skipped by user (won't show update dialog for this version)
     */
    fun skippedUpdateVersion(): Preference<String> {
        return preferenceStore.getString("skipped_update_version", "")
    }
    
    /**
     * Whether to show the full-screen update dialog on app start
     */
    fun showUpdateDialog(): Preference<Boolean> {
        return preferenceStore.getBoolean("show_update_dialog", true)
    }
}
