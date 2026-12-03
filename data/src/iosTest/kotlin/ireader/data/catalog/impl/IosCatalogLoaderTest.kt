package ireader.data.catalog.impl

import ireader.core.http.HttpClients
import ireader.core.source.model.ChapterInfo
import ireader.core.source.model.MangaInfo
import ireader.core.source.model.MangasPageInfo
import ireader.core.source.model.Page
import ireader.core.source.model.Text
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okio.FileSystem
import platform.Foundation.NSUUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class IosCatalogLoaderTest {
    @Test
    fun formerlyNativeSourceRequiresAndUsesItsInstalledScript() = runTest {
        val loader = IosCatalogLoader(HttpClients())
        val pkgName = "ireader.freewebnovel.en.test.${NSUUID().UUIDString}"
        val dir = iosJsPluginsDir()
        val metadata = dir / "$pkgName.meta.json"
        val script = dir / "$pkgName.js"
        val fs = FileSystem.SYSTEM
        fs.createDirectories(dir)

        try {
            fs.write(metadata) {
                writeUtf8(
                    Json.encodeToString(
                        InstalledJsSourceMeta(
                            id = 12L,
                            name = "FreeWebNovel",
                            lang = "en",
                            version = "1.0",
                            code = 1,
                            description = "",
                            icon = "",
                            nsfw = false,
                            fileName = script.name,
                            initFunction = "initFixture",
                        ),
                    ),
                )
            }
            assertNull(loader.loadLocalCatalog(pkgName))

            val book = MangaInfo(key = "fixture-book", title = "Installed fixture")
            val chapter = ChapterInfo(key = "fixture-chapter", name = "Chapter 1")
            val pages: List<Page> = listOf(Text("Content from the installed script"))
            fs.write(script) {
                writeUtf8(
                    """
                    function initFixture() {
                        globalThis.SourceRegistry = {
                            getSource: function (id) {
                                if (id !== "freewebnovel") return null;
                                return {
                                    getMangaList: function () { return ${Json.encodeToString(MangasPageInfo.lastPage(listOf(book)))}; },
                                    getChapterList: function () { return ${Json.encodeToString(listOf(chapter))}; },
                                    getPageList: function () { return ${Json.encodeToString(pages)}; }
                                };
                            }
                        };
                    }
                    """.trimIndent(),
                )
            }
            val source = assertIs<JsSourceWrapper>(assertNotNull(loader.loadLocalCatalog(pkgName)).source)
            assertEquals(listOf(book), source.getMangaList(sort = null, page = 1).mangas)
            assertEquals(listOf(chapter), source.getChapterList(book, emptyList()))
            assertEquals(pages, source.getPageList(chapter, emptyList()))
        } finally {
            fs.delete(metadata)
            fs.delete(script)
        }
    }
}
