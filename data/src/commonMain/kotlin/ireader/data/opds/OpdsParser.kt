package ireader.data.opds

import com.fleeksoft.ksoup.Ksoup
import com.fleeksoft.ksoup.nodes.Element
import com.fleeksoft.ksoup.parser.Parser
import io.ktor.http.URLBuilder
import io.ktor.http.Url
import io.ktor.http.takeFrom
import ireader.domain.usecases.opds.OpdsAction
import ireader.domain.usecases.opds.OpdsEntry
import ireader.domain.usecases.opds.OpdsPage
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

internal fun catalogUrl(base: String, href: String): String? {
    if (href.isBlank()) return null
    return runCatching {
        val target = URLBuilder(Url(base)).apply {
            parameters.clear()
            takeFrom(href.trim())
            val path = mutableListOf<String>()
            for (part in encodedPathSegments) {
                when (part) {
                    "." -> Unit
                    ".." -> if (path.size > 1) path.removeAt(path.lastIndex)
                    else -> path.add(part)
                }
            }
            encodedPathSegments = path
        }.build()
        require(target.protocol.name in setOf("http", "https") && target.host.isNotBlank())
        require(target.user == null && target.password == null)
        target.toString()
    }.getOrNull()
}

private data class Link(val href: String, val type: String, val rel: String) {
    fun action(): OpdsAction? {
        val mime = type.substringBefore(';').trim().lowercase()
        val relation = rel.removePrefix("https://").removePrefix("http://")
        if (relation in listOf("opds-spec.org/acquisition", "opds-spec.org/acquisition/open-access")) {
            return when (mime) {
                "application/epub+zip" -> OpdsAction.EPUB
                "application/pdf" -> OpdsAction.PDF
                else -> null
            }
        }
        return if (mime in listOf("application/atom+xml", "application/opds+json", "application/opds-publication+json") &&
            rel in listOf("", "subsection", "alternate", "collection")
        ) OpdsAction.BROWSE else null
    }
}

private fun entry(base: String, title: String, author: String, links: List<Link>, formats: Set<OpdsAction>): OpdsEntry? =
    links.mapNotNull { link ->
        val action = link.action() ?: return@mapNotNull null
        if (action != OpdsAction.BROWSE && action !in formats) return@mapNotNull null
        val url = catalogUrl(base, link.href) ?: return@mapNotNull null
        OpdsEntry(title.ifBlank { url }, url, action, author)
    }.minByOrNull {
        when (it.action) {
            OpdsAction.EPUB -> 0
            OpdsAction.PDF -> 1
            OpdsAction.BROWSE -> 2
        }
    }

private fun Element.named(name: String) = children().filter { it.tagName().substringAfter(':') == name }
private fun Element.links() = named("link").map { Link(it.attr("href"), it.attr("type"), it.attr("rel")) }

internal fun parseOpds(
    base: String,
    body: String,
    formats: Set<OpdsAction> = setOf(OpdsAction.EPUB, OpdsAction.PDF)
): OpdsPage {
    if (body.trimStart().startsWith("{")) return parseJsonFeed(base, Json.parseToJsonElement(body).jsonObject, formats)
    val root = Ksoup.parse(body, Parser.xmlParser()).children().firstOrNull()
    require(root != null && root.tagName().substringAfter(':') in listOf("feed", "entry")) { "Expected an OPDS feed" }
    val feedUrl = catalogUrl(base, root.attr("xml:base")) ?: base
    val items = if (root.tagName().substringAfter(':') == "entry") listOf(root) else root.named("entry")
    return OpdsPage(
        root.named("title").firstOrNull()?.text().orEmpty(),
        items.mapNotNull { item ->
            entry(
                catalogUrl(feedUrl, item.attr("xml:base")) ?: feedUrl,
                item.named("title").firstOrNull()?.text().orEmpty(),
                item.named("author").mapNotNull { it.named("name").firstOrNull()?.text() }.joinToString(),
                item.links(),
                formats
            )
        },
        root.links().firstOrNull { it.rel == "next" }?.let { catalogUrl(feedUrl, it.href) }
    )
}

private fun JsonObject.text(key: String) = (get(key) as? JsonPrimitive)?.contentOrNull.orEmpty()
private fun JsonObject.items(key: String) = (get(key) as? JsonArray).orEmpty().filterIsInstance<JsonObject>()
private fun JsonObject.links() = items("links").flatMap { link ->
    val rel = link["rel"]
    val relations = if (rel is JsonArray) rel.map { it.jsonPrimitive.content } else listOf(link.text("rel"))
    relations.map { Link(link.text("href"), link.text("type"), it) }
}

private fun parseJsonFeed(base: String, root: JsonObject, formats: Set<OpdsAction>): OpdsPage {
    val entries = mutableListOf<OpdsEntry>()
    val title = (root["metadata"] as? JsonObject)?.text("title").orEmpty()
    require(root.keys.any { it in setOf("navigation", "publications", "groups", "metadata") }) { "Expected an OPDS catalog" }
    for (section in listOf(root) + root.items("groups")) {
        for (link in section.items("navigation")) {
            val url = catalogUrl(base, link.text("href")) ?: continue
            entries += OpdsEntry(link.text("title").ifBlank { url }, url, OpdsAction.BROWSE)
        }
        val publications = section.items("publications").ifEmpty { listOf(section) }
        for (book in publications) {
            val metadata = book["metadata"] as? JsonObject ?: continue
            val author = metadata["author"]
            val authors = if (author is JsonArray) author.toList() else listOfNotNull(author)
            val names = authors.joinToString { (it as? JsonObject)?.text("name") ?: (it as? JsonPrimitive)?.contentOrNull.orEmpty() }
            entry(base, metadata.text("title"), names, book.links(), formats)?.let(entries::add)
        }
    }
    return OpdsPage(title, entries, root.links().firstOrNull { it.rel == "next" }?.let { catalogUrl(base, it.href) })
}
