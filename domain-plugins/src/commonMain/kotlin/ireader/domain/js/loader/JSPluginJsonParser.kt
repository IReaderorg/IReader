package ireader.domain.js.loader

import ireader.domain.js.bridge.ChapterPage
import ireader.domain.js.bridge.PluginChapter
import ireader.domain.js.bridge.PluginNovel
import ireader.domain.js.bridge.PluginNovelDetails
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Shared JSON parsers for LNReader JS plugin results across Desktop (GraalVM) and Android (J2V8).
 */
internal object JSPluginJsonParser {

    fun parseNovelList(json: Json, jsonStr: String): List<PluginNovel> {
        return try {
            val array = json.parseToJsonElement(jsonStr).jsonArray
            array.map { element ->
                val obj = element.jsonObject
                PluginNovel(
                    name = obj["name"]?.jsonPrimitive?.content ?: "",
                    url = obj["url"]?.jsonPrimitive?.content ?: "",
                    cover = obj["cover"]?.jsonPrimitive?.content ?: "",
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun parseNovelDetails(json: Json, jsonStr: String): PluginNovelDetails {
        return try {
            val obj = json.parseToJsonElement(jsonStr).jsonObject
            PluginNovelDetails(
                name = obj["name"]?.jsonPrimitive?.content ?: "",
                url = obj["url"]?.jsonPrimitive?.content ?: "",
                cover = obj["cover"]?.jsonPrimitive?.content ?: "",
                author = obj["author"]?.jsonPrimitive?.content,
                description = obj["description"]?.jsonPrimitive?.content,
                genres = obj["genres"]?.jsonArray?.map { it.jsonPrimitive.content } ?: emptyList(),
                status = obj["status"]?.jsonPrimitive?.content,
                totalChapterPages = obj["totalChapterPages"]?.jsonPrimitive?.content?.toIntOrNull() ?: 1,
            )
        } catch (_: Exception) {
            PluginNovelDetails("", "", "", null, null, emptyList(), null)
        }
    }

    fun parseChapterList(json: Json, jsonStr: String): List<PluginChapter> {
        return try {
            val array = json.parseToJsonElement(jsonStr).jsonArray
            array.map { element ->
                val obj = element.jsonObject
                PluginChapter(
                    name = obj["name"]?.jsonPrimitive?.content ?: "",
                    url = obj["url"]?.jsonPrimitive?.content ?: "",
                    releaseTime = obj["releaseTime"]?.jsonPrimitive?.content,
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun parseChapterPage(json: Json, jsonStr: String): ChapterPage {
        return try {
            val obj = json.parseToJsonElement(jsonStr).jsonObject
            val chaptersArray = obj["chapters"]?.jsonArray ?: return ChapterPage(emptyList(), 1, 1)
            val chapters = chaptersArray.map { element ->
                val chapterObj = element.jsonObject
                PluginChapter(
                    name = chapterObj["name"]?.jsonPrimitive?.content ?: "",
                    url = chapterObj["url"]?.jsonPrimitive?.content ?: "",
                    releaseTime = chapterObj["releaseTime"]?.jsonPrimitive?.content,
                )
            }
            ChapterPage(
                chapters = chapters,
                totalPages = obj["totalPages"]?.jsonPrimitive?.content?.toIntOrNull() ?: 1,
                currentPage = obj["currentPage"]?.jsonPrimitive?.content?.toIntOrNull() ?: 1,
            )
        } catch (_: Exception) {
            ChapterPage(emptyList(), 1, 1)
        }
    }
}
