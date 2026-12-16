package ireader.data.fonts

import io.ktor.client.call.body
import io.ktor.client.request.get
import ireader.core.http.HttpClients
import ireader.domain.usecases.fonts.RemoteFontCatalog

class KtorRemoteFontCatalog(
    private val clients: HttpClients,
) : RemoteFontCatalog {
    override suspend fun fetchDirectoryXml(): String {
        return clients.default.get("https://fonts.gstatic.com/s/a/directory.xml", block = {}).body()
    }
}
