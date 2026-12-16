package ireader.domain.usecases.opds

import ireader.core.io.VirtualFile

enum class OpdsAction { BROWSE, EPUB, PDF }

data class OpdsEntry(
    val title: String,
    val url: String,
    val action: OpdsAction,
    val author: String = "",
)

data class OpdsPage(
    val title: String,
    val entries: List<OpdsEntry>,
    val next: String?,
)

/**
 * Pure domain contract for browsing OPDS catalogs and downloading OPDS books.
 * Ktor-backed implementation lives in `:data` (`ireader.data.opds.OpdsLibraryImpl`).
 */
interface OpdsLibrary {
    suspend fun browse(url: String): OpdsPage
    suspend fun download(book: OpdsEntry, importFile: suspend (VirtualFile) -> Unit)
}
