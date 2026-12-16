package ireader.domain.services.tts_service

import ireader.core.log.Log
import ireader.domain.data.repository.ChapterRepository
import ireader.domain.preferences.prefs.AppPreferences
import ireader.domain.services.tts_service.kokoro.KokoroTTSAdapter
import ireader.domain.services.tts_service.piper.AudioData
import ireader.domain.services.tts_service.piper.PiperSpeechSynthesizer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import java.io.File

/**
 * Handles paragraph pre-generation and offline chapter audio downloads for Desktop TTS.
 */
internal class DesktopTTSChapterAudioDelegate(
    private val chapterRepo: ChapterRepository,
    private val appPrefs: AppPreferences,
    private val audioCache: TTSAudioCache,
    private val chapterDownloader: ChapterAudioDownloader,
    private val synthesizer: PiperSpeechSynthesizer,
    private val kokoroAdapterProvider: () -> KokoroTTSAdapter,
    private val stateProvider: () -> DesktopTTSState,
    private val currentEngineProvider: () -> DesktopTTSService.TTSEngine,
    private val isKokoroAvailable: () -> Boolean,
    private val isGradioReady: () -> Boolean,
    private val loadChapter: suspend (Long) -> Unit,
) {
    suspend fun preGenerateParagraphs(count: Int = 5) {
        val state = stateProvider()
        val translatedContent = state.translatedTTSContent.value
        val content = if (!translatedContent.isNullOrEmpty()) translatedContent else state.ttsContent.value
        if (content == null) return

        val currentIndex = state.currentReadingParagraph.value
        val upcomingParagraphs = content
            .drop(currentIndex + 1)
            .take(count)
            .filter { it.isNotBlank() }

        if (upcomingParagraphs.isEmpty()) return

        val engine = currentEngineProvider()
        val voice = when (engine) {
            DesktopTTSService.TTSEngine.KOKORO -> appPrefs.selectedKokoroVoice().get()
            else -> return
        }

        audioCache.preGenerate(
            paragraphs = upcomingParagraphs,
            voice = voice,
            speed = state.speechSpeed.value,
            synthesizer = { text ->
                when (currentEngineProvider()) {
                    DesktopTTSService.TTSEngine.KOKORO ->
                        kokoroAdapterProvider().synthesize(text, voice, state.speechSpeed.value)
                    else -> Result.failure(Exception("Engine not supported"))
                }
            },
        )
    }

    suspend fun downloadChapterAudio(
        chapterId: Long,
        onProgress: (Int, Int) -> Unit = { _, _ -> },
    ): Result<File> {
        val chapter = chapterRepo.findChapterById(chapterId)
            ?: return Result.failure(Exception("Chapter not found"))

        if (chapter.isEmpty()) {
            loadChapter(chapterId)
            delay(1000)
        }

        val state = stateProvider()
        val updatedChapter = state.ttsChapter.value
            ?: return Result.failure(Exception("Failed to load chapter content"))

        val engine = currentEngineProvider()
        when (engine) {
            DesktopTTSService.TTSEngine.PIPER -> {
                if (!synthesizer.isInitialized()) {
                    return Result.failure(Exception("Piper TTS not initialized. Please select a voice model first."))
                }
            }
            DesktopTTSService.TTSEngine.KOKORO -> {
                if (!isKokoroAvailable()) {
                    return Result.failure(Exception("Kokoro TTS not available. Please initialize it first."))
                }
            }
            DesktopTTSService.TTSEngine.GRADIO -> {
                if (!isGradioReady()) {
                    return Result.failure(Exception("Gradio TTS not available. Please configure it first."))
                }
            }
            DesktopTTSService.TTSEngine.SIMULATION -> {
                return Result.failure(Exception("Cannot download in simulation mode"))
            }
        }

        val synthesizerFn: suspend (String) -> Result<AudioData> = { text ->
            try {
                when (currentEngineProvider()) {
                    DesktopTTSService.TTSEngine.PIPER -> synthesizer.synthesize(text)
                    DesktopTTSService.TTSEngine.KOKORO -> {
                        val voice = appPrefs.selectedKokoroVoice().get()
                        kokoroAdapterProvider().synthesize(text, voice, state.speechSpeed.value)
                    }
                    DesktopTTSService.TTSEngine.GRADIO ->
                        Result.failure(Exception("Gradio TTS doesn't support chapter download"))
                    DesktopTTSService.TTSEngine.SIMULATION ->
                        Result.failure(Exception("Cannot download in simulation mode"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error { "Synthesis error during chapter download: ${e.message}" }
                Result.failure(e)
            }
        }

        return chapterDownloader.downloadChapter(
            chapter = updatedChapter,
            synthesizer = synthesizerFn,
            onProgress = onProgress,
        )
    }

    fun getDownloadedChapters(): List<ChapterAudioDownloader.ChapterAudioInfo> =
        chapterDownloader.getDownloadedChapters()

    fun deleteChapterAudio(chapterId: Long): Boolean =
        chapterDownloader.deleteChapterAudio(chapterId)

    suspend fun getCacheStats(): TTSAudioCache.CacheStats = audioCache.getStats()

    suspend fun clearCache() = audioCache.clear()
}
