package ireader.domain.usecases.local.book_usecases

import ireader.domain.models.entities.Book
import ireader.domain.models.entities.takeIf
import ireader.domain.utils.extensions.currentTimeToLong

fun updateBook(newBook: Book, oldBook: Book): Book {
    val newKey = if (newBook.key.isNotBlank() && newBook.key != getBaseUrl(newBook.key)) {
        newBook.key
    } else {
        oldBook.key
    }
    return Book(
        id = oldBook.id,
        sourceId = oldBook.sourceId,
        customCover = oldBook.customCover,
        flags = oldBook.flags,
        key = newKey,
        dateAdded = oldBook.dateAdded,
        lastUpdate = currentTimeToLong(),
        favorite = oldBook.favorite,
        title = newBook.title.takeIf(statement = {
            newBook.title.isNotBlank() && newBook.title != oldBook.title
        }, oldBook.title),
        status = if (newBook.status != 0L) newBook.status else oldBook.status,
        genres = newBook.genres.ifEmpty { oldBook.genres },
        description = newBook.description.takeIf(statement = {
            newBook.description.isNotBlank() && newBook.description != oldBook.description
        }, oldBook.description),
        author = newBook.author.takeIf(statement = {
            newBook.author.isNotBlank() && newBook.author != oldBook.author
        }, oldBook.author),
        cover = newBook.cover.takeIf(statement = {
            newBook.cover.isNotBlank() && newBook.cover != oldBook.cover
        }, oldBook.cover),
        viewer = if (newBook.viewer != 0L) newBook.viewer else oldBook.viewer,
        initialized = oldBook.initialized,
    )
}

/**
 * Extract `scheme://host[:port]` using pure Kotlin stdlib (zero Ktor dependency).
 */
fun getBaseUrl(url: String): String {
    val schemeIdx = url.indexOf("://")
    if (schemeIdx <= 0) return ""
    val scheme = url.substring(0, schemeIdx).lowercase()
    val rest = url.substring(schemeIdx + 3)
    val authorityEnd = rest.indexOfFirst { it == '/' || it == '?' || it == '#' }
    val authority = (if (authorityEnd == -1) rest else rest.substring(0, authorityEnd))
        .substringAfterLast('@')
    if (authority.isBlank()) return ""
    val colonIdx = authority.lastIndexOf(':')
    val hostPort = if (colonIdx > 0 && !authority.endsWith("]")) {
        val host = authority.substring(0, colonIdx)
        val port = authority.substring(colonIdx + 1).toIntOrNull()
        val defaultPort = when (scheme) {
            "http" -> 80
            "https" -> 443
            else -> -1
        }
        if (port == null || port == defaultPort) host else "$host:$port"
    } else {
        authority
    }
    return "$scheme://$hostPort"
}

/**
 * Extract path, query, and fragment from a URL using pure Kotlin stdlib (zero Ktor dependency).
 */
fun getUrlWithoutDomain(orig: String): String {
    val encoded = orig.replace(" ", "%20")
    val schemeIdx = encoded.indexOf("://")
    if (schemeIdx <= 0) return orig
    val afterScheme = encoded.substring(schemeIdx + 3)
    val pathIdx = afterScheme.indexOfFirst { it == '/' || it == '?' || it == '#' }
    return if (pathIdx == -1) "" else afterScheme.substring(pathIdx)
}
