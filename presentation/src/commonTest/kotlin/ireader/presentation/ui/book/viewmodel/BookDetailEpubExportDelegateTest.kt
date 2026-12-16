package ireader.presentation.ui.book.viewmodel

import ireader.domain.models.entities.Book
import ireader.domain.models.entities.Chapter
import ireader.domain.models.entities.TranslatedChapter
import ireader.presentation.ui.book.components.EpubExportProgress
import ireader.presentation.ui.book.components.ExportOptions
import ireader.presentation.ui.book.components.FormatOptions
import ireader.presentation.ui.book.components.Typography
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class BookDetailEpubExportDelegateTest {

    private val sampleBook = Book(id = 1L, sourceId = 1L, title = "Sample Book", key = "k1", author = "Author")
    private val sampleChapters = listOf(
        Chapter(id = 10L, bookId = 1L, key = "c1", name = "Chapter 1"),
        Chapter(id = 11L, bookId = 1L, key = "c2", name = "Chapter 2"),
    )

    private val sampleOptions = ExportOptions(
        includeCover = true,
        selectedChapters = emptyList(),
        formatOptions = FormatOptions(
            paragraphSpacing = 1.2f,
            chapterHeadingSize = 1.5f,
            typography = Typography.SERIF,
        ),
    )

    @Test
    fun `checkTranslationsForExport sets availability and target language`() = runTest {
        val delegate = BookDetailEpubExportDelegate(
            scope = this,
            bookProvider = { sampleBook },
            chaptersProvider = { sampleChapters },
            getTranslatedChapters = {
                listOf(
                    TranslatedChapter(
                        id = 1L,
                        chapterId = 10L,
                        bookId = 1L,
                        sourceLanguage = "zh",
                        targetLanguage = "fr",
                        translatorEngineId = 2L,
                        translatedContent = emptyList(),
                        createdAt = 1L,
                        updatedAt = 1L,
                    )
                )
            },
            createExportUri = { _, _ -> null },
            exportBookAsEpub = { _, _, _, _ -> Result.success("/tmp/out.epub") },
            onMessage = {},
        )

        delegate.checkTranslationsForExport()
        advanceUntilIdle()

        assertTrue(delegate.hasTranslationsForExport)
        assertEquals("fr", delegate.translationExportTargetLanguage)
    }

    @Test
    fun `exportAsEpub reports progress and completes cleanly`() = runTest {
        val observed = mutableListOf<EpubExportProgress>()
        val delegate = BookDetailEpubExportDelegate(
            scope = this,
            bookProvider = { sampleBook },
            chaptersProvider = { sampleChapters },
            getTranslatedChapters = { emptyList() },
            createExportUri = { _, _ -> "file:///tmp/sample.epub" },
            exportBookAsEpub = { _, _, _, onProgress ->
                onProgress("Exporting chapter 1/2: Chapter 1")
                onProgress("Compressing archive...")
                Result.success("/tmp/sample.epub")
            },
            onMessage = {},
        )

        val parsedChapter = delegate.parseProgressUpdate("Exporting chapter 1/2: Chapter 1", 2)
        assertIs<EpubExportProgress.InProgress>(parsedChapter)
        assertEquals(1, parsedChapter.currentChapter)
        assertEquals(2, parsedChapter.totalChapters)
        assertEquals("Chapter 1", parsedChapter.chapterName)

        delegate.exportAsEpub(sampleOptions)
        advanceUntilIdle()

        val finalState = delegate.epubExportProgress.value
        assertIs<EpubExportProgress.Complete>(finalState)
        assertEquals("/tmp/sample.epub", finalState.filePath)

        delegate.dismissEpubExportProgress()
        assertIs<EpubExportProgress.Idle>(delegate.epubExportProgress.value)
        assertTrue(observed.isEmpty())
    }

    @Test
    fun `exportAsEpub handles user cancelling save location`() = runTest {
        val messages = mutableListOf<String>()
        val delegate = BookDetailEpubExportDelegate(
            scope = this,
            bookProvider = { sampleBook },
            chaptersProvider = { sampleChapters },
            getTranslatedChapters = { emptyList() },
            createExportUri = { _, _ -> null },
            exportBookAsEpub = { _, _, _, _ -> Result.success("/never") },
            onMessage = { messages += it },
        )

        delegate.exportAsEpub(sampleOptions)
        advanceUntilIdle()

        assertIs<EpubExportProgress.Idle>(delegate.epubExportProgress.value)
        assertEquals(listOf("Export cancelled"), messages)
        assertFalse(delegate.hasTranslationsForExport)
    }
}
