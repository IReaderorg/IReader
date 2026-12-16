package ireader.data.usersource

import com.fleeksoft.ksoup.Ksoup
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import ireader.core.source.LocalSource
import ireader.domain.data.repository.BookRepository
import ireader.domain.data.repository.ChapterRepository
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.Chapter
import ireader.domain.usecases.epub.EpubTextExtractor
import ireader.domain.usersource.importer.ChapterRange
import ireader.domain.usersource.importer.ImportChapterRange
import ireader.domain.usersource.importer.ImportChapterRange.Result
import ireader.domain.utils.extensions.currentTimeToLong
import ireader.domain.utils.extensions.withIOContext
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Ktor-backed data-layer implementation of [ImportChapterRange].
 * A failed request or cancellation leaves no partial book.
 */
class ImportChapterRangeImpl(
    private val client: HttpClient,
    private val books: BookRepository,
    private val chapters: ChapterRepository,
) : ImportChapterRange {

    private val saveLock = Mutex()

    override suspend operator fun invoke(
        title: String,
        range: ChapterRange,
        selector: String,
        chapterLabel: String,
        onChapter: (Int) -> Unit,
    ): Result = withIOContext {
        require(title.isNotBlank())
        val key = "chapter-range:${range.url(range.numbers.first)}:${range.numbers.last}"
        if (books.find(key, LocalSource.SOURCE_ID) != null) return@withIOContext Result.DUPLICATE
        val pending = mutableListOf<Chapter>()
        var characters = 0
        for (number in range.numbers) {
            if (pending.isNotEmpty()) delay(350)
            onChapter(number)
            val url = range.url(number)
            val response = client.get(url)
            if (!response.status.isSuccess()) return@withIOContext Result.REQUEST_FAILED
            val html = response.bodyAsText()
            if (html.length > 2_000_000) return@withIOContext Result.TOO_LARGE
            val page = Ksoup.parse(html, url)
            page.select("script, style, noscript, template").remove()
            val document = if (selector.isBlank()) page else {
                val matches = page.select(selector.trim())
                if (matches.isEmpty()) return@withIOContext Result.NO_CONTENT
                Ksoup.parse(matches.joinToString("\n") { it.outerHtml() }, url)
            }
            val content = EpubTextExtractor.extractTextContent(document)
            if (content.isEmpty()) return@withIOContext Result.NO_CONTENT
            characters += content.sumOf { it.text.length }
            if (characters > 8_000_000) return@withIOContext Result.TOO_LARGE
            pending.add(
                Chapter(
                    bookId = 0,
                    key = url,
                    name = "$chapterLabel $number",
                    number = number.toFloat(),
                    sourceOrder = pending.size.toLong(),
                    content = content,
                )
            )
        }

        saveLock.withLock {
            if (books.find(key, LocalSource.SOURCE_ID) != null) return@withLock Result.DUPLICATE
            ensureActive()
            withContext(NonCancellable) {
                val now = currentTimeToLong()
                val bookId = books.upsert(
                    Book(
                        key = key, sourceId = LocalSource.SOURCE_ID, title = title.trim(),
                        initialized = true, favorite = true, dateAdded = now, lastUpdate = now,
                    )
                )
                try {
                    chapters.insertChapters(pending.map { it.copy(bookId = bookId, dateFetch = now) })
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (error: Exception) {
                    books.deleteBookById(bookId)
                    throw error
                }
                Result.SAVED
            }
        }
    }
}
