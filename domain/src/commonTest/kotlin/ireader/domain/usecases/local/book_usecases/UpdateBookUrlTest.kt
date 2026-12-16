package ireader.domain.usecases.local.book_usecases

import ireader.domain.usersource.importer.ChapterRange
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class UpdateBookUrlTest {

    @Test
    fun `getBaseUrl strips path query fragment and default ports without Ktor`() {
        assertEquals("https://example.com", getBaseUrl("https://example.com/novel/ch-1?ref=1#top"))
        assertEquals("https://example.com", getBaseUrl("https://example.com:443/novel"))
        assertEquals("http://example.com", getBaseUrl("http://example.com:80/novel"))
        assertEquals("http://localhost:8080", getBaseUrl("http://localhost:8080/api/books"))
        assertEquals("", getBaseUrl("not-a-url"))
    }

    @Test
    fun `getUrlWithoutDomain preserves path query fragment and encodes spaces`() {
        assertEquals("/novel/my%20book?p=2#sec", getUrlWithoutDomain("https://example.com/novel/my book?p=2#sec"))
        assertEquals("", getUrlWithoutDomain("https://example.com"))
        assertEquals("relative/path", getUrlWithoutDomain("relative/path"))
    }

    @Test
    fun `ChapterRange parse validates pattern and range without Ktor`() {
        val valid = ChapterRange.parse("https://example.org/chapter-{n}", 1, 10)
        assertNotNull(valid)
        assertEquals("https://example.org/chapter-5", valid.url(5))
        assertNull(ChapterRange.parse("ftp://example.org/ch-{n}", 1, 5))
        assertNull(ChapterRange.parse("https://example.org/ch-1", 1, 5))
    }
}
