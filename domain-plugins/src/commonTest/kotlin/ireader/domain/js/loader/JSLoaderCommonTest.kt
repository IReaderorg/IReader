package ireader.domain.js.loader

import ireader.domain.js.engine.NoJSEngineException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class JSLoaderCommonTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun parseNovelListParsesValidJsonArray() {
        val raw = """
            [
              {"name": "Solo Leveling", "url": "https://example.com/sl", "cover": "https://example.com/sl.jpg"},
              {"name": "ORV", "url": "https://example.com/orv"}
            ]
        """.trimIndent()

        val result = JSPluginJsonParser.parseNovelList(json, raw)

        assertEquals(2, result.size)
        assertEquals("Solo Leveling", result[0].name)
        assertEquals("https://example.com/sl.jpg", result[0].cover)
        assertEquals("ORV", result[1].name)
        assertEquals("", result[1].cover)
    }

    @Test
    fun parseNovelListReturnsEmptyOnMalformedJson() {
        assertEquals(emptyList(), JSPluginJsonParser.parseNovelList(json, "not json"))
    }

    @Test
    fun parseNovelDetailsParsesFieldsAndDefaults() {
        val raw = """
            {
              "name": "Lord of the Mysteries",
              "url": "https://example.com/lotm",
              "cover": "https://example.com/lotm.png",
              "author": "Cuttlefish",
              "description": "Steampunk mystery",
              "genres": ["Fantasy", "Mystery"],
              "status": "Completed",
              "totalChapterPages": "14"
            }
        """.trimIndent()

        val details = JSPluginJsonParser.parseNovelDetails(json, raw)

        assertEquals("Lord of the Mysteries", details.name)
        assertEquals("Cuttlefish", details.author)
        assertEquals(listOf("Fantasy", "Mystery"), details.genres)
        assertEquals(14, details.totalChapterPages)
    }

    @Test
    fun parseChapterPageHandlesPaginationAndInvalidPayload() {
        val raw = """
            {
              "chapters": [
                {"name": "Ch 1", "url": "/ch/1", "releaseTime": "2025-01-01"},
                {"name": "Ch 2", "url": "/ch/2"}
              ],
              "totalPages": "5",
              "currentPage": "2"
            }
        """.trimIndent()

        val page = JSPluginJsonParser.parseChapterPage(json, raw)
        assertEquals(2, page.chapters.size)
        assertEquals("2025-01-01", page.chapters[0].releaseTime)
        assertNull(page.chapters[1].releaseTime)
        assertEquals(5, page.totalPages)
        assertEquals(2, page.currentPage)

        val fallback = JSPluginJsonParser.parseChapterPage(json, "{}")
        assertEquals(emptyList(), fallback.chapters)
        assertEquals(1, fallback.totalPages)
    }

    @Test
    fun adapterCodeConfiguresDesktopAndAndroidVariants() {
        val desktop = JSAdapterCode.desktopCode
        val android = JSAdapterCode.androidCode

        assertTrue(desktop.contains("__consoleLogs"))
        assertTrue(desktop.contains("globalThis.Intl = IntlPolyfill"))
        assertTrue(desktop.contains("globalThis.URL = function"))

        assertFalse(android.contains("__consoleLogs"))
        assertFalse(android.contains("globalThis.Intl = IntlPolyfill"))
        assertTrue(android.contains("globalThis.URL = function"))
    }

    @Test
    fun stubJsEngineReportsRequiredPluginName() = runTest {
        val engine = StubJSEngine("GraalVM JavaScript Engine")
        assertFalse(engine.isLoaded())
        val ex = assertFailsWith<NoJSEngineException> {
            engine.loadPlugin("console.log('hi')", "test-plugin")
        }
        assertTrue(ex.message.orEmpty().contains("GraalVM JavaScript Engine"))
    }
}
