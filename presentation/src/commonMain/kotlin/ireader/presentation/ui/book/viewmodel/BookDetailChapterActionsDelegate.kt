package ireader.presentation.ui.book.viewmodel

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import ireader.core.util.IO
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.Chapter
import ireader.domain.models.entities.History
import ireader.domain.services.chapter.ChapterCommand
import ireader.domain.services.common.ServiceResult
import ireader.i18n.UiText
import ireader.i18n.resources.Res
import ireader.i18n.resources.batch_update_failed
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Delegate encapsulating chapter selection, destructive chapter actions, and batch/range download
 * dialogs for [BookDetailViewModel].
 */
@Stable
class BookDetailChapterActionsDelegate(
    private val scope: CoroutineScope,
    private val selection: SnapshotStateList<Long>,
    private val bookProvider: () -> Book?,
    private val chaptersProvider: () -> List<Chapter>,
    private val dispatchChapterCommand: (ChapterCommand) -> Unit,
    private val updateChaptersAction: suspend (List<Chapter>) -> Unit,
    private val deleteChaptersAction: suspend (List<Chapter>) -> Unit,
    private val clearChapterContentAction: suspend (List<Long>) -> Unit,
    private val queueChaptersDownload: suspend (List<Long>) -> ServiceResult<Unit>,
    private val queueBooksDownload: suspend (List<Long>) -> ServiceResult<Unit>,
    private val findHistoriesByBookId: suspend (Long) -> List<History>,
    private val onMessage: (String) -> Unit,
    private val onSnackBar: suspend (UiText) -> Unit,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    // Chapter range download dialog state
    var showChapterRangeDownloadDialog by mutableStateOf(false)
    var chapterRangeStart by mutableStateOf("")
        private set
    var chapterRangeEnd by mutableStateOf("")
        private set

    // Download next chapters dialog state
    var showDownloadNextChaptersDialog by mutableStateOf(false)
    var downloadNextStartChapter by mutableStateOf("")
        private set
    var downloadNextChapterCount by mutableStateOf("")
        private set

    // ==================== Selection ====================

    fun selectBetween() {
        val selectedIds = selection.toSet()
        val chapterIds = chaptersProvider().map { it.id }
        val filteredIds = chapterIds.filter { it in selectedIds }.sorted()

        if (filteredIds.isNotEmpty()) {
            val min = filteredIds.first()
            val max = filteredIds.last()
            dispatchChapterCommand(ChapterCommand.ClearSelection)
            (min..max).forEach { id ->
                dispatchChapterCommand(ChapterCommand.SelectChapter(id))
            }
        }
    }

    fun selectAllChapters() {
        val allChapterIds = chaptersProvider().map { it.id }
        dispatchChapterCommand(ChapterCommand.ClearSelection)
        allChapterIds.forEach { id ->
            dispatchChapterCommand(ChapterCommand.SelectChapter(id))
        }
    }

    fun invertSelection() {
        val allChapterIds = chaptersProvider().map { it.id }.toSet()
        val currentSelection = selection.toSet()
        val invertedSelection = allChapterIds - currentSelection
        dispatchChapterCommand(ChapterCommand.ClearSelection)
        invertedSelection.forEach { id ->
            dispatchChapterCommand(ChapterCommand.SelectChapter(id))
        }
    }

    fun clearSelection() {
        selection.clear()
        dispatchChapterCommand(ChapterCommand.ClearSelection)
    }

    private fun clearSelectionIfUnchanged(ids: Set<Long>) {
        if (selection.size == ids.size && selection.all { it in ids }) clearSelection()
    }

    fun toggleChapterSelection(chapterId: Long) {
        if (selection.contains(chapterId)) {
            dispatchChapterCommand(ChapterCommand.DeselectChapter(chapterId))
        } else {
            dispatchChapterCommand(ChapterCommand.SelectChapter(chapterId))
        }
    }

    // ==================== Chapter Actions ====================

    fun updateSelectedChapters(includePrevious: Boolean = false, edit: Chapter.() -> Chapter) {
        val ids = selection.toSet()
        if (ids.isEmpty()) return
        val chapters = chaptersProvider()
        scope.launch {
            try {
                withContext(ioDispatcher) {
                    val targets = if (includePrevious) {
                        val ordered = chapters.sortedBy { it.sourceOrder }
                        ordered.take(ordered.indexOfLast { it.id in ids } + 1)
                    } else {
                        chapters.filter { it.id in ids }
                    }
                    if (targets.isNotEmpty()) updateChaptersAction(targets.map(edit))
                }
                clearSelectionIfUnchanged(ids)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onSnackBar(UiText.MStringResource(Res.string.batch_update_failed, arrayOf(e.message.orEmpty())))
            }
        }
    }

    fun deleteChapters(chapters: List<Chapter>) {
        scope.launch {
            try {
                withContext(ioDispatcher) { deleteChaptersAction(chapters) }
                clearSelectionIfUnchanged(chapters.mapTo(mutableSetOf()) { it.id })
                onMessage("Chapters deleted")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onMessage("Failed to delete chapters: ${e.message}")
            }
        }
    }

    fun deleteChapterContent(chapters: List<Chapter>) {
        scope.launch {
            try {
                val ids = chapters.map { it.id }
                withContext(ioDispatcher) { clearChapterContentAction(ids) }
                clearSelectionIfUnchanged(ids.toSet())
                onMessage("Chapter content deleted")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onMessage("Failed to delete chapter content: ${e.message}")
            }
        }
    }

    // ==================== Download Actions ====================

    fun downloadChapters() {
        val selectedIds = selection.toList()
        if (selectedIds.isEmpty()) {
            onMessage("No chapters selected")
            return
        }

        scope.launch {
            when (val result = queueChaptersDownload(selectedIds)) {
                is ServiceResult.Success -> {
                    onMessage("${selectedIds.size} chapters queued for download")
                    clearSelectionIfUnchanged(selectedIds.toSet())
                }
                is ServiceResult.Error -> {
                    onMessage("Download failed: ${result.message ?: "Unknown error"}")
                }
                else -> {}
            }
        }
    }

    fun startDownloadService(book: Book) {
        scope.launch {
            val currentChapters = chaptersProvider()
            val needsDownload = currentChapters.count {
                it.content.joinToString("").let { c -> c.isEmpty() || c.length < 50 }
            }
            if (currentChapters.isNotEmpty() && needsDownload == 0) {
                onSnackBar(UiText.DynamicString("All ${currentChapters.size} chapters already downloaded"))
                return@launch
            }
            when (val result = queueBooksDownload(listOf(book.id))) {
                is ServiceResult.Success -> {
                    val msg = if (needsDownload > 0) {
                        "Queued $needsDownload chapter${if (needsDownload == 1) "" else "s"} for download"
                    } else {
                        "Book queued for download"
                    }
                    onSnackBar(UiText.DynamicString(msg))
                }
                is ServiceResult.Error -> {
                    onSnackBar(UiText.DynamicString("Download failed: ${result.message ?: "Unknown error"}"))
                }
                else -> {}
            }
        }
    }

    fun downloadUnreadChapters() {
        scope.launch {
            val currentBook = bookProvider()
            if (currentBook == null) {
                onMessage("No book loaded")
                return@launch
            }

            val allChapters = chaptersProvider()
            if (allChapters.isEmpty()) {
                onMessage("No chapters available")
                return@launch
            }

            val histories = findHistoriesByBookId(currentBook.id)
            val lastReadHistory = histories.maxByOrNull { it.readAt ?: 0L }

            val chaptersToDownload = if (lastReadHistory != null) {
                val lastReadChapterIndex = allChapters.indexOfFirst { it.id == lastReadHistory.chapterId }
                if (lastReadChapterIndex >= 0) {
                    allChapters.drop(lastReadChapterIndex + 1)
                        .filter { it.content.joinToString("").isBlank() }
                } else {
                    allChapters.filter { it.content.joinToString("").isBlank() }
                }
            } else {
                allChapters.filter { it.content.joinToString("").isBlank() }
            }

            val chapterIds = chaptersToDownload.map { it.id }
            if (chapterIds.isEmpty()) {
                onMessage("No chapters to download")
                return@launch
            }

            when (val result = queueChaptersDownload(chapterIds)) {
                is ServiceResult.Success -> {
                    onMessage("Downloading ${chapterIds.size} chapters from last read position")
                }
                is ServiceResult.Error -> {
                    onMessage("Download failed: ${result.message ?: "Unknown error"}")
                }
                else -> {}
            }
        }
    }

    fun downloadUndownloadedChapters() {
        val undownloadedChapterIds = chaptersProvider()
            .filter { it.content.joinToString("").isBlank() }
            .map { it.id }
        if (undownloadedChapterIds.isEmpty()) {
            onMessage("All chapters already downloaded")
            return
        }

        scope.launch {
            when (val result = queueChaptersDownload(undownloadedChapterIds)) {
                is ServiceResult.Success -> {
                    onMessage("Downloading ${undownloadedChapterIds.size} chapters")
                }
                is ServiceResult.Error -> {
                    onMessage("Download failed: ${result.message ?: "Unknown error"}")
                }
                else -> {}
            }
        }
    }

    // ==================== Chapter Range Download ====================

    fun showChapterRangeDownloadDialog() {
        chapterRangeStart = ""
        chapterRangeEnd = ""
        showChapterRangeDownloadDialog = true
    }

    fun hideChapterRangeDownloadDialog() {
        showChapterRangeDownloadDialog = false
        chapterRangeStart = ""
        chapterRangeEnd = ""
    }

    fun updateChapterRangeStart(value: String) {
        chapterRangeStart = value
    }

    fun updateChapterRangeEnd(value: String) {
        chapterRangeEnd = value
    }

    // ==================== Download Next Chapters ====================

    fun showDownloadNextChaptersDialog() {
        downloadNextStartChapter = ""
        downloadNextChapterCount = "10"
        showDownloadNextChaptersDialog = true
    }

    fun hideDownloadNextChaptersDialog() {
        showDownloadNextChaptersDialog = false
        downloadNextStartChapter = ""
        downloadNextChapterCount = ""
    }

    fun updateDownloadNextStartChapter(value: String) {
        downloadNextStartChapter = value
    }

    fun updateDownloadNextChapterCount(value: String) {
        downloadNextChapterCount = value
    }

    fun downloadNextChapters() {
        val allChapters = chaptersProvider()
        if (allChapters.isEmpty()) {
            onMessage("No chapters available")
            hideDownloadNextChaptersDialog()
            return
        }

        val startNum = downloadNextStartChapter.toIntOrNull()
        if (startNum == null || startNum < 1) {
            onMessage("Please enter a valid start chapter number")
            return
        }

        if (startNum > allChapters.size) {
            onMessage("Start chapter exceeds available chapters (${allChapters.size})")
            return
        }

        val remainingChapters = allChapters.drop(startNum - 1)
        val chaptersToDownload = if (downloadNextChapterCount.isBlank()) {
            remainingChapters
        } else {
            val count = downloadNextChapterCount.toIntOrNull()
            if (count == null || count < 1) {
                onMessage("Please enter a valid number of chapters")
                return
            }
            remainingChapters.take(count)
        }

        if (chaptersToDownload.isEmpty()) {
            onMessage("No chapters to download")
            hideDownloadNextChaptersDialog()
            return
        }

        hideDownloadNextChaptersDialog()
        selectAndQueue(chaptersToDownload)
        onMessage("Downloading ${chaptersToDownload.size} chapters")
    }

    fun downloadChapterRange() {
        val allChapters = chaptersProvider()
        if (allChapters.isEmpty()) {
            onMessage("No chapters available")
            hideChapterRangeDownloadDialog()
            return
        }

        val start = chapterRangeStart.toIntOrNull()
        val end = chapterRangeEnd.toIntOrNull()

        if (start == null || end == null) {
            onMessage("Please enter valid chapter numbers")
            return
        }

        if (start < 1 || end < 1) {
            onMessage("Chapter numbers must be greater than 0")
            return
        }

        if (start > end) {
            onMessage("Start chapter must be less than or equal to end chapter")
            return
        }

        if (start > allChapters.size || end > allChapters.size) {
            onMessage("Chapter range exceeds available chapters (${allChapters.size})")
            return
        }

        val chaptersInRange = allChapters.subList(start - 1, end)
        hideChapterRangeDownloadDialog()
        selectAndQueue(chaptersInRange)
    }

    private fun selectAndQueue(targets: List<Chapter>) {
        selection.clear()
        targets.forEach { selection.add(it.id) }
        dispatchChapterCommand(ChapterCommand.ClearSelection)
        targets.forEach { dispatchChapterCommand(ChapterCommand.SelectChapter(it.id)) }
        downloadChapters()
    }
}
