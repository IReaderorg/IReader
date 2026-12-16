package ireader.presentation.ui.book.viewmodel

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import ireader.domain.models.entities.Book
import ireader.domain.preferences.prefs.ReaderPreferences
import ireader.domain.services.common.ServiceResult
import ireader.domain.services.common.TranslationQueueResult
import ireader.domain.services.common.TranslationService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Delegate encapsulating mass chapter translation state and actions for [BookDetailViewModel].
 */
@Stable
class BookDetailMassTranslationDelegate(
    private val scope: CoroutineScope,
    private val selection: SnapshotStateList<Long>,
    private val bookProvider: () -> Book?,
    private val readerPreferences: ReaderPreferences,
    private val translationService: TranslationService?,
    private val onMessage: (String) -> Unit,
) {
    var showTranslationOptionsDialog by mutableStateOf(false)
    var showTranslationWarningDialog by mutableStateOf(false)
    var showTranslationProgressDialog by mutableStateOf(false)
    var translationWarningChapterCount by mutableStateOf(0)
    var translationWarningEstimatedTime by mutableStateOf(0L)
    var translationWarningEngineName by mutableStateOf("")
    var selectedTranslationEngineId by mutableStateOf(-1L)
    var translationSourceLanguage by mutableStateOf("en")
    var translationTargetLanguage by mutableStateOf("en")

    fun showMassTranslationDialog() {
        val selectedIds = selection.toList()
        if (selectedIds.isEmpty()) {
            onMessage("No chapters selected")
            return
        }
        if (translationService == null) {
            onMessage("Translation service not available")
            return
        }

        selectedTranslationEngineId = readerPreferences.translatorEngine().get()
        translationSourceLanguage = readerPreferences.translatorOriginLanguage().get()
        translationTargetLanguage = readerPreferences.translatorTargetLanguage().get()
        showTranslationOptionsDialog = true
    }

    fun quickTranslateSelectedChapters() {
        val selectedIds = selection.toList()
        if (bookProvider() == null) return

        if (selectedIds.isEmpty()) {
            onMessage("No chapters selected")
            return
        }
        if (translationService == null) {
            onMessage("Translation service not available")
            return
        }

        val engineId = readerPreferences.translatorEngine().get()
        val sourceLang = readerPreferences.translatorOriginLanguage().get()
        val targetLang = readerPreferences.translatorTargetLanguage().get()

        if (engineId < 0) {
            showMassTranslationDialog()
            return
        }

        startMassTranslation(
            engineId = engineId,
            sourceLang = sourceLang,
            targetLang = targetLang,
            bypassWarning = false,
        )
    }

    fun startMassTranslation(
        engineId: Long = selectedTranslationEngineId,
        sourceLang: String = translationSourceLanguage,
        targetLang: String = translationTargetLanguage,
        bypassWarning: Boolean = false,
    ) {
        val selectedIds = selection.toList()
        val currentBook = bookProvider() ?: return

        if (translationService == null) {
            onMessage("Translation service not available")
            return
        }

        showTranslationOptionsDialog = false
        readerPreferences.translatorEngine().set(engineId)
        readerPreferences.translatorOriginLanguage().set(sourceLang)
        readerPreferences.translatorTargetLanguage().set(targetLang)

        scope.launch {
            val result = translationService.queueChapters(
                bookId = currentBook.id,
                chapterIds = selectedIds,
                sourceLanguage = sourceLang,
                targetLanguage = targetLang,
                engineId = engineId,
                bypassWarning = bypassWarning,
            )

            when (result) {
                is ServiceResult.Success -> {
                    when (val queueResult = result.data) {
                        is TranslationQueueResult.Success -> {
                            showTranslationProgressDialog = true
                            selection.clear()
                            onMessage("${queueResult.queuedCount} chapters queued for translation")
                        }
                        is TranslationQueueResult.RateLimitWarning -> {
                            translationWarningChapterCount = queueResult.chapterCount
                            translationWarningEstimatedTime = queueResult.estimatedTime / 60000
                            showTranslationWarningDialog = true
                        }
                        is TranslationQueueResult.PreviousTranslationCancelled -> {
                            onMessage("Previous translation cancelled. Please try again.")
                        }
                    }
                }
                is ServiceResult.Error -> {
                    onMessage("Translation failed: ${result.message ?: "Unknown error"}")
                }
                else -> {}
            }
        }
    }

    fun confirmMassTranslation() {
        showTranslationWarningDialog = false
        startMassTranslation(bypassWarning = true)
    }

    fun pauseTranslation() {
        scope.launch { translationService?.pause() }
    }

    fun resumeTranslation() {
        scope.launch { translationService?.resume() }
    }

    fun cancelTranslation() {
        scope.launch {
            translationService?.cancelAll()
            showTranslationProgressDialog = false
            onMessage("Translation cancelled")
        }
    }

    fun getTranslationService(): TranslationService? = translationService
}
