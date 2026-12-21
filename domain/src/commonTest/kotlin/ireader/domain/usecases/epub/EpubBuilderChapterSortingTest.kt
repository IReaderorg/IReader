package ireader.domain.usecases.epub

import ireader.core.source.model.Text
import ireader.domain.epub.EpubBuilder
import ireader.domain.epub.RemoteBytesFetcher
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.Chapter
import ireader.domain.models.epub.ChapterExportSort
import ireader.domain.models.epub.ExportOptions
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.zip.ZipFile
import kotlin.test.ExperimentalKotlinTestApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.runBlocking
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath

/**
 * Regression test: chapters must be exported in the configured sort order regardless of
 * the order they are supplied to [EpubBuilder.createEpub].
 */
@OptIn(ExperimentalKotlinTestApi::class, ExperimentalTime::class)
class EpubBuilderChapterSortingTest {

    private val book = Book(
        sourceId = 1L,
        title = "Test Book",
        key = "test-book",
        author = "Test Author",
        cover = "",
    )

    private fun chapter(id: Long, name: String, sourceOrder: Long): Chapter =
        Chapter(
            id = id,
            bookId = 1L,
            key = "chapter-$id",
            name = name,
            content = listOf(Text("Content of $name")),
            read = false,
            bookmark = false,
            dateUpload = 0L,
            dateFetch = Clock.System.now().toEpochMilliseconds(),
            sourceOrder = sourceOrder,
            number = -1f,
            translator = "",
            lastPageRead = 0L,
            type = 0L,
        )

    private fun unsortedChapters() = listOf(
        chapter(3L, "Chapter 3", sourceOrder = 3L),
        chapter(1L, "Chapter 1", sourceOrder = 1L),
        chapter(2L, "Chapter 2", sourceOrder = 2L),
    )

    private fun extractTitles(zip: ZipFile): List<String> {
        val navEntry = zip.getEntry("OEBPS/nav.xhtml") ?: error("nav.xhtml not found in EPUB")
        val navContent = zip.getInputStream(navEntry).use { input ->
            BufferedReader(InputStreamReader(input)).readText()
        }

        val chapterTitles = mutableListOf<String>()
        val linkRegex = Regex("""<a [^>]*>([^<]+)</a>""")
        for (match in linkRegex.findAll(navContent)) {
            val title = match.groups.get(1)?.value
            if (title != null && title != "Synopsis" && title != "Table of Contents") {
                chapterTitles.add(title)
            }
        }
        return chapterTitles
    }

    private suspend fun exportAndExtract(
        builder: EpubBuilder,
        chapters: List<Chapter>,
        sortType: ChapterExportSort,
        tempDir: Path,
        sortAscending: Boolean = true,
    ): List<String> {
        val outputFile = tempDir / "export.epub"
        val result = builder.createEpub(
            book = book,
            chapters = chapters,
            options = ExportOptions(
                includeCover = false,
                includeImages = false,
                sortType = sortType,
                sortAscending = sortAscending,
            ),
            outputUri = outputFile.toString(),
        )
        assertTrue(result.isSuccess) { "Export failed: ${result.exceptionOrNull()?.message}" }
        assertTrue(FileSystem.SYSTEM.exists(outputFile))
        return ZipFile(outputFile.toString()).use { extractTitles(it) }
    }

    private fun createTempDir(): Path {
        val tempDir = System.getProperty("java.io.tmpdir")
            .toPath() / "epub_sort_test_${Clock.System.now().toEpochMilliseconds()}"
        FileSystem.SYSTEM.createDirectories(tempDir)
        return tempDir
    }

    @Test
    fun `createEpub exports chapters in source order when sortType is BySource`() = runBlocking {
        // Given: chapters supplied in a non-source order (3, 1, 2)
        val chapters = unsortedChapters()

        val builder = EpubBuilder(
            remoteBytesFetcher = RemoteBytesFetcher { url ->
                throw AssertionError("Unexpected image fetch: $url")
            },
            fileSystem = FileSystem.SYSTEM,
        )

        // When: creating the EPUB with BySource sort
        val titles = exportAndExtract(builder, chapters, ChapterExportSort.BySource, createTempDir())

        // Then: chapter titles in the EPUB nav are in source order (Chapter 1, 2, 3)
        assertEquals(
            listOf("Chapter 1", "Chapter 2", "Chapter 3"),
            titles,
            "EPUB chapters should be exported in source reading order",
        )
    }

    @Test
    fun `createEpub preserves input order when sortType is Default`() = runBlocking {
        // Given: chapters supplied in a non-source order (3, 1, 2)
        val chapters = unsortedChapters()

        val builder = EpubBuilder(
            remoteBytesFetcher = RemoteBytesFetcher { url ->
                throw AssertionError("Unexpected image fetch: $url")
            },
            fileSystem = FileSystem.SYSTEM,
        )

        // When: creating the EPUB with Default sort (no re-sorting)
        val titles = exportAndExtract(builder, chapters, ChapterExportSort.Default, createTempDir())

        // Then: chapter titles remain in input order (Chapter 3, 1, 2)
        assertEquals(
            listOf("Chapter 3", "Chapter 1", "Chapter 2"),
            titles,
            "EPUB chapters should preserve input order with Default sort",
        )
    }

    @Test
    fun `createEpub reverses input order when sortType is Default descending`() = runBlocking {
        // Given: chapters supplied in a non-source order (3, 1, 2)
        val chapters = unsortedChapters()

        val builder = EpubBuilder(
            remoteBytesFetcher = RemoteBytesFetcher { url ->
                throw AssertionError("Unexpected image fetch: $url")
            },
            fileSystem = FileSystem.SYSTEM,
        )

        // When: creating the EPUB with Default sort descending
        val titles = exportAndExtract(
            builder,
            chapters,
            ChapterExportSort.Default,
            createTempDir(),
            sortAscending = false,
        )

        // Then: chapter titles are in reverse input order (Chapter 2, 1, 3)
        assertEquals(
            listOf("Chapter 2", "Chapter 1", "Chapter 3"),
            titles,
            "EPUB chapters should be in reverse input order with Default sort descending",
        )
    }
}
