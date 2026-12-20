package ireader.presentation.ui.book.viewmodel

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ireader.core.log.Log
import ireader.domain.models.common.Uri
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.Chapter
import ireader.domain.models.entities.TranslatedChapter
import ireader.domain.models.epub.ChapterExportSort
import ireader.presentation.ui.book.components.EpubExportProgress
import ireader.presentation.ui.book.components.ExportOptions
import ireader.presentation.ui.book.components.Typography
import ireader.presentation.ui.book.viewmodel.ChapterSort
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Delegate encapsulating EPUB export orchestration and progress reporting for [BookDetailViewModel].
 */
@Stable
class BookDetailEpubExportDelegate(
    private val scope: CoroutineScope,
    private val bookProvider: () -> Book?,
    private val chaptersProvider: () -> List<Chapter>,
    private val sortProvider: () -> ChapterSort,
    private val getTranslatedChapters: suspend (Long) -> List<TranslatedChapter>,
    private val createExportUri: suspend (title: String, author: String) -> String?,
    private val exportBookAsEpub: suspend (
        bookId: Long,
        outputUri: Uri,
        options: ireader.domain.models.epub.ExportOptions,
        onProgress: (String) -> Unit,
    ) -> Result<String>,
    private val onMessage: (String) -> Unit,
) {
    var showEpubExportDialog by mutableStateOf(false)
    var hasTranslationsForExport by mutableStateOf(false)
        private set
    var translationExportTargetLanguage by mutableStateOf("en")
        private set

    private val _epubExportProgress = MutableStateFlow<EpubExportProgress>(EpubExportProgress.Idle)
    val epubExportProgress: StateFlow<EpubExportProgress> = _epubExportProgress.asStateFlow()

    fun checkTranslationsForExport() {
        val currentBook = bookProvider() ?: return
        scope.launch {
            try {
                val translations = getTranslatedChapters(currentBook.id)
                hasTranslationsForExport = translations.isNotEmpty()
                translations.firstOrNull()?.let {
                    translationExportTargetLanguage = it.targetLanguage
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error("Failed to check translations for export", e)
                hasTranslationsForExport = false
            }
        }
    }

    fun exportAsEpub(options: ExportOptions) {
        val currentBook = bookProvider() ?: return
        val chaptersToExport = chaptersProvider()

        scope.launch {
            try {
                _epubExportProgress.value = EpubExportProgress.Starting("Preparing export...")

                val outputUri = try {
                    createExportUri(currentBook.title, currentBook.author)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.error("Failed to create export URI", e)
                    _epubExportProgress.value = EpubExportProgress.Error("Failed to select save location: ${e.message}")
                    return@launch
                }

                if (outputUri == null) {
                    _epubExportProgress.value = EpubExportProgress.Idle
                    onMessage("Export cancelled")
                    return@launch
                }

                val domainOptions = ireader.domain.models.epub.ExportOptions(
                    selectedChapters = options.selectedChapters.toSet(),
                    includeCover = options.includeCover,
                    paragraphSpacing = options.formatOptions.paragraphSpacing,
                    chapterHeadingSize = options.formatOptions.chapterHeadingSize,
                    fontFamily = when (options.formatOptions.typography) {
                        Typography.SERIF -> "serif"
                        Typography.SANS_SERIF -> "sans-serif"
                        else -> "serif"
                    },
                    fontSize = 16,
                    useTranslatedContent = options.useTranslatedContent,
                    translationTargetLanguage = options.translationTargetLanguage,
                    sortType = when (sortProvider().type) {
                        ChapterSort.Type.Default -> ChapterExportSort.Default
                        ChapterSort.Type.ByName -> ChapterExportSort.ByName
                        ChapterSort.Type.BySource -> ChapterExportSort.BySource
                        ChapterSort.Type.ByChapterNumber -> ChapterExportSort.ByChapterNumber
                        ChapterSort.Type.DateFetched -> ChapterExportSort.DateFetched
                        ChapterSort.Type.DateUpload -> ChapterExportSort.DateUpload
                        ChapterSort.Type.Bookmark -> ChapterExportSort.Bookmark
                        ChapterSort.Type.Read -> ChapterExportSort.Read
                    },
                    sortAscending = sortProvider().isAscending,
                )

                val totalChapters = if (options.selectedChapters.isEmpty()) {
                    chaptersToExport.size
                } else {
                    options.selectedChapters.size
                }

                val result = exportBookAsEpub(
                    currentBook.id,
                    Uri.parse(outputUri),
                    domainOptions,
                ) { progressMessage ->
                    parseProgressUpdate(progressMessage, totalChapters)?.let {
                        _epubExportProgress.value = it
                    }
                }

                result.onSuccess { filePath ->
                    val exportType = if (options.useTranslatedContent) "translated " else ""
                    _epubExportProgress.value = EpubExportProgress.Complete(
                        filePath = filePath,
                        message = "${exportType}EPUB exported successfully",
                    )
                }.onFailure { error ->
                    _epubExportProgress.value = EpubExportProgress.Error(error.message ?: "Export failed")
                    Log.error("EPUB export failed", error)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error("Error in EPUB export", e)
                _epubExportProgress.value = EpubExportProgress.Error(e.message ?: "Export failed")
            }
        }
    }

    fun dismissEpubExportProgress() {
        _epubExportProgress.value = EpubExportProgress.Idle
    }

    internal fun parseProgressUpdate(progressMessage: String, totalChapters: Int): EpubExportProgress? = when {
        progressMessage.contains("chapter", ignoreCase = true) -> {
            val match = CHAPTER_PROGRESS_REGEX.find(progressMessage)
            if (match != null) {
                val current = match.groupValues[1].toIntOrNull() ?: 0
                val total = match.groupValues[2].toIntOrNull() ?: totalChapters
                val chapterName = progressMessage.substringAfter(":").trim().ifEmpty { "Processing..." }
                EpubExportProgress.InProgress(
                    currentChapter = current,
                    totalChapters = total,
                    chapterName = chapterName,
                )
            } else {
                null
            }
        }
        progressMessage.contains("Creating", ignoreCase = true) ||
            progressMessage.contains("Compressing", ignoreCase = true) ->
            EpubExportProgress.Compressing(progressMessage)
        progressMessage.contains("Saving", ignoreCase = true) ||
            progressMessage.contains("Writing", ignoreCase = true) ->
            EpubExportProgress.Writing(progressMessage)
        else -> null
    }

    companion object {
        private val CHAPTER_PROGRESS_REGEX = """(\d+)/(\d+)""".toRegex()
    }
}
