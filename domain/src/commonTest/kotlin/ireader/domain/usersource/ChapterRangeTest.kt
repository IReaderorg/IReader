package ireader.domain.usersource

import ireader.domain.usersource.importer.ChapterRange
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ChapterRangeTest {
    @Test
    fun numberedChapterUrlsIncludeBothEndsOfAnOrderedRange() {
        val range = assertNotNull(ChapterRange.parse("https://example.org/15353/chapter-{n}", 800, 802))
        assertEquals(
            listOf("https://example.org/15353/chapter-800", "https://example.org/15353/chapter-801",
                "https://example.org/15353/chapter-802"),
            range.numbers.map(range::url),
        )
        val single = assertNotNull(ChapterRange.parse("https://example.org/1513/%s", 0, 0))
        assertEquals("https://example.org/1513/0", single.url(0))
        assertNull(ChapterRange.parse("https://example.org/1513/{n}", 5, 3))
        assertNull(ChapterRange.parse("https://example.org/1513/{n}", 0, Int.MAX_VALUE))
        assertNull(ChapterRange.parse("https://example.org/1513/123", 1, 2))
        assertNull(ChapterRange.parse("https://example.org/{n}/%s", 1, 2))
        assertNull(ChapterRange.parse("file:///1513/{n}", 1, 2))
        assertNull(ChapterRange.parse("https://{n}.example.org/1513", 1, 2))
    }
}
