package ireader.data.opds

import io.ktor.client.HttpClient
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.HttpHeaders
import io.ktor.http.Url
import io.ktor.http.contentLength
import io.ktor.http.isSuccess
import io.ktor.utils.io.readAvailable
import ireader.core.http.noCache
import ireader.core.io.FileSystem
import ireader.core.io.VirtualFile
import ireader.domain.di.getPlatformType
import ireader.domain.services.platform.PlatformType
import ireader.domain.usecases.opds.OpdsAction
import ireader.domain.usecases.opds.OpdsEntry
import ireader.domain.usecases.opds.OpdsLibrary
import ireader.domain.usecases.opds.OpdsPage
import ireader.domain.utils.extensions.ioDispatcher
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import okio.Buffer

/**
 * Ktor-backed implementation of [OpdsLibrary] living in `:data`.
 */
class OpdsLibraryImpl(
    private val client: HttpClient,
    private val files: FileSystem,
    private val formats: Set<OpdsAction> = when (getPlatformType()) {
        PlatformType.DESKTOP -> setOf(OpdsAction.EPUB, OpdsAction.PDF)
        PlatformType.ANDROID -> setOf(OpdsAction.EPUB)
        else -> setOf(OpdsAction.PDF)
    }
) : OpdsLibrary {

    override suspend fun browse(url: String): OpdsPage = withContext(ioDispatcher) {
        val data = Buffer()
        val location = fetch(url, 4 * 1024 * 1024, true) { bytes, count -> data.write(bytes, 0, count) }
        parseOpds(location, data.readUtf8().removePrefix("\uFEFF"), formats)
    }

    override suspend fun download(book: OpdsEntry, importFile: suspend (VirtualFile) -> Unit) = withContext(ioDispatcher) {
        require(book.action in formats) { "Unsupported book format" }
        val suffix = when (book.action) {
            OpdsAction.EPUB -> ".epub"
            OpdsAction.PDF -> ".pdf"
            OpdsAction.BROWSE -> throw IllegalArgumentException("Select a book to download")
        }
        val temp = files.createTempFile("opds", suffix)
        try {
            val stream = temp.outputStream()
            try {
                fetch(book.url, 128 * 1024 * 1024, false) { bytes, count ->
                    stream.write(bytes, 0, count)
                }
            } finally {
                withContext(NonCancellable) { stream.close() }
            }
            importFile(temp)
        } finally {
            withContext(NonCancellable) { temp.delete() }
        }
    }

    private suspend fun fetch(
        url: String,
        limit: Int,
        catalog: Boolean,
        consume: suspend (ByteArray, Int) -> Unit
    ): String {
        require(url.startsWith("https://", true) || url.startsWith("http://", true)) { "Enter an HTTP or HTTPS catalog URL" }
        val target = Url(url)
        require(target.user == null && target.password == null && target.host.isNotBlank()) { "Enter a public catalog URL" }
        return client.prepareGet(target) {
            noCache()
            if (catalog) headers.append(HttpHeaders.Accept, "application/opds+json, application/atom+xml, application/xml, application/json")
        }.execute { response ->
            check(response.status.isSuccess()) { "Server returned HTTP ${response.status.value}" }
            require((response.contentLength() ?: 0) <= limit) { "Download is too large" }
            val channel = response.bodyAsChannel()
            val buffer = ByteArray(32 * 1024)
            var total = 0
            while (true) {
                val count = channel.readAvailable(buffer)
                if (count < 0) break
                total += count
                require(total <= limit) { "Download is too large" }
                consume(buffer, count)
            }
            check(total > 0) { "Empty download" }
            response.call.request.url.toString()
        }
    }
}
