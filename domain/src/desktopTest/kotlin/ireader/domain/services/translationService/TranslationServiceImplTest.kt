package ireader.domain.services.translationService

import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import ireader.core.source.model.Page
import ireader.core.source.model.Text
import ireader.domain.data.repository.BookRepository
import ireader.domain.data.repository.ChapterRepository
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.Chapter
import ireader.domain.preferences.prefs.TranslationPreferences
import ireader.domain.services.common.ServiceState
import ireader.domain.usecases.translate.GoogleTranslateFree
import ireader.domain.usecases.translate.TranslationEngineSource
import ireader.domain.usecases.translate.TranslationEnginesManager
import ireader.domain.usecases.translation.SaveTranslatedChapterUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class TranslationServiceImplTest {
    private val requests = mutableListOf<List<String>>()
    private val saved = mutableListOf<List<String>>()
    private val state = TranslationStateHolder()
    private var halfwayCount = 0

    @Test
    fun defaultEngineFailureDoesNotResendOrSaveAnIncompleteChapter() = runTest {
        val lines = listOf("First", "Second")
        translateChapters(lines, incomplete = true)

        assertEquals(emptyList(), saved)
        assertEquals(listOf(lines), requests)
    }

    @Test
    fun defaultEngineReceivesWholeParagraphsAndHandlesItsOwnBatching() = runTest {
        val lines = List(13) { "Line $it" } + "书".repeat(4200)

        translateChapters(lines)

        assertEquals(1, requests.size)
        assertEquals(lines, requests.single())
        assertEquals(lines.map { it.uppercase() }, saved.single())
        assertEquals(7, halfwayCount)
    }

    @Test
    fun partialCacheHitsDoNotDuplicateOrDropParagraphs() = runTest {
        translateChapters(listOf("Repeat"), listOf("Repeat", "New", "", "Last"))

        assertEquals(listOf("REPEAT", "NEW", "", "LAST"), saved.last())
        assertEquals(listOf(listOf("Repeat"), listOf("New", "Last")), requests)
    }

    private suspend fun translateChapters(vararg content: List<String>, incomplete: Boolean = false) {
        val chapters = content.mapIndexed { index, lines ->
            Chapter(index + 1L, 1L, "/$index", "Chapter $index", content = lines.map { Text(it) })
        }
        val books = mockk<BookRepository>()
        val repository = mockk<ChapterRepository>()
        coEvery { books.findBookById(1L) } returns Book(1L, 2L, "Book", "/book")
        coEvery { repository.findChaptersByBookId(1L) } returns chapters
        chapters.forEach { chapter -> coEvery { repository.findChapterById(chapter.id) } returns chapter }
        val preferences = mockk<TranslationPreferences>()
        every { preferences.translationWarningThreshold().get() } returns 10
        every { preferences.translationRateLimitDelayMs().get() } returns 0L
        val engines = mockk<TranslationEnginesManager>()
        val engine = GoogleTranslateFree()
        every { engines.getEngineById(engine.id.toString()) } returns TranslationEngineSource.BuiltIn(engine)
        coEvery {
            engines.translateWithContext(any(), any(), any(), any(), any(), any(), any(), any(), any())
        } coAnswers {
            val lines = firstArg<List<String>>()
            requests.add(lines)
            arg<(Int) -> Unit>(6)(50)
            halfwayCount = state.translationProgress.value.getValue(1L).translatedParagraphs
            val reply = if (incomplete) lines.dropLast(1) else lines
            arg<(List<String>) -> Unit>(7)(reply.map { it.uppercase() })
        }
        val save = mockk<SaveTranslatedChapterUseCase>()
        coEvery { save.execute(any(), any(), "en", "es", engine.id) } coAnswers {
            saved.add(secondArg<List<Page>>().filterIsInstance<Text>().map { it.text })
            firstArg<Chapter>().id
        }
        val service = TranslationServiceImpl(
            repository, books, engines, save, mockk(), preferences, mockk(), mockk(), mockk(),
            stateHolder = state, localizeHelper = mockk(),
        )
        try {
            service.queueChapters(1L, chapters.map { it.id }, "en", "es", engine.id, true, false)
            service.state.first { it == ServiceState.IDLE }
        } finally {
            service.cleanup()
        }
    }
}
