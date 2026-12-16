package ireader.data.opds

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import ireader.core.io.FakeFileSystem
import ireader.domain.usecases.opds.OpdsAction
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OpdsCatalogTest {
    @Test
    fun preferEpubAndHideUnsupportedImports() = runTest {
        val engine = MockEngine {
            respond(
                """<feed><entry><title>Both</title>
                <link rel="http://opds-spec.org/acquisition" type="application/pdf" href="/book.pdf"/>
                <link rel="http://opds-spec.org/acquisition" type="application/epub+zip" href="/book.epub"/>
                </entry><entry><title>PDF only</title>
                <link rel="http://opds-spec.org/acquisition" type="application/pdf" href="/paper.pdf"/>
                </entry></feed>"""
            )
        }
        HttpClient(engine).use { client ->
            val page = OpdsLibraryImpl(client, FakeFileSystem(), setOf(OpdsAction.EPUB)).browse("https://books.example/feed")
            assertEquals("https://books.example/book.epub", page.entries.single().url)
        }
    }

    @Test
    fun importStreamsOnlyChosenBookAndCleansUpOnFailure() = runTest {
        val files = FakeFileSystem()
        val engine = MockEngine { request ->
            if (request.url.encodedPath == "/feed") {
                respond(
                    """<feed><entry><title>Book</title>
                    <link rel="http://opds-spec.org/acquisition" type="application/pdf" href="/book"/>
                </entry></feed>"""
                )
            } else respond("%PDF-sample")
        }
        HttpClient(engine).use { client ->
            val library = OpdsLibraryImpl(client, files, setOf(OpdsAction.PDF))
            val book = library.browse("https://books.example/feed").entries.single()
            assertEquals(1, engine.requestHistory.size)
            var temp = ""
            assertFailsWith<IllegalStateException> {
                library.download(book) { file ->
                    temp = file.path
                    assertEquals("%PDF-sample", file.readText())
                    error("Invalid PDF")
                }
            }
            assertTrue(temp.endsWith(".pdf"))
            assertFalse(files.getFile(temp).exists())
            assertFailsWith<IllegalArgumentException> { library.browse("file:///tmp/test") }
            assertEquals(2, engine.requestHistory.size)
        }
    }

    @Test
    fun jsonCatalogIncludesSectionsAndGroupedBooks() {
        val page = parseOpds(
            "https://books.example/opds/",
            """
            {"metadata":{"title":"Shelf"},
             "navigation":[{"title":"New","href":"new"}],
             "groups":[{"publications":[
                {"metadata":{"title":"Sun","author":{"name":"A"}},
                 "links":[{"type":"application/pdf","rel":["http://opds-spec.org/acquisition"],"href":"/sun.pdf"}]}
             ]}],"links":[{"rel":"next","href":"more"}]}
            """.trimIndent()
        )
        assertEquals("Shelf", page.title)
        assertEquals("https://books.example/opds/more", page.next)
        assertEquals(listOf("New", "Sun"), page.entries.map { it.title })
        assertEquals(OpdsAction.PDF, page.entries.last().action)
        assertEquals("A", page.entries.last().author)
    }

    @Test
    fun atomCatalogResolvesNavigationPaginationAndFreeEpubOnly() {
        val page = parseOpds(
            "https://books.example/opds/list?q=1",
            """
            <feed xmlns="http://www.w3.org/2005/Atom">
              <title>Library</title>
              <link rel="next" href="?page=2"/>
              <entry><title>Recent</title><link type="application/atom+xml" href="recent"/></entry>
              <entry><title>Story &amp; Sun</title><author><name>A</name></author>
                <link rel="http://opds-spec.org/acquisition/buy" type="application/epub+zip" href="/buy"/>
                <link rel="http://opds-spec.org/acquisition/open-access" type="application/epub+zip" href="../story.epub"/>
              </entry>
              <entry><title>Blocked</title><link type="application/atom+xml" href="file:///tmp/file"/></entry>
            </feed>
            """.trimIndent()
        )
        assertEquals("Library", page.title)
        assertEquals("https://books.example/opds/list?page=2", page.next)
        assertEquals(listOf("Recent", "Story & Sun"), page.entries.map { it.title })
        assertEquals("https://books.example/opds/recent", page.entries[0].url)
        assertEquals("https://books.example/story.epub", page.entries[1].url)
        assertEquals("A", page.entries[1].author)
        assertEquals(OpdsAction.EPUB, page.entries[1].action)
    }
}
