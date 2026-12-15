package ireader.core.http

import com.sun.net.httpserver.HttpServer
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.parametersOf
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import java.net.InetSocketAddress
import kotlin.test.Test
import kotlin.test.assertEquals

class HttpClientsRedirectTest {
    @Test
    fun searchPostFollowsFoundAsGetWithoutReplayingForm() = withSearchServer { clients, url ->
        for (client in listOf(clients.default, clients.cloudflareClient)) {
            val result = client.search(url)
            assertEquals(HttpStatusCode.OK, result.status)
            assertEquals("GET /results?page=1 0", result.bodyAsText())
        }
    }

    @Test
    fun clientWithRedirectsDisabledReturnsOriginalResponse() = withSearchServer { clients, url ->
        clients.default.config { followRedirects = false }.use { client ->
            assertEquals(HttpStatusCode.Found, client.search(url).status)
        }
    }

    @Test
    fun redirectToAnotherOriginIsLeftToTheCaller() =
        withSearchServer(location = { port -> "http://localhost:$port/results" }) { clients, url ->
            assertEquals(HttpStatusCode.Found, clients.default.search(url).status)
        }

    @Test
    fun methodPreservingRedirectIsNotFollowed() = withSearchServer(status = 307) { clients, url ->
        assertEquals(HttpStatusCode.TemporaryRedirect, clients.default.search(url).status)
    }

    @Test
    fun unrelatedApiPostIsNotRedirected() = withSearchServer { clients, url ->
        val response = clients.default.post(url) {
            contentType(ContentType.Application.Json)
            setBody("""{"query":"novel"}""")
        }
        assertEquals(HttpStatusCode.Found, response.status)
    }

    private suspend fun HttpClient.search(url: String) =
        submitForm(url = url, formParameters = parametersOf("query", "novel"))

    private fun withSearchServer(
        status: Int = 302,
        location: (Int) -> String = { "/results?page=1" },
        test: suspend (HttpClients, String) -> Unit,
    ) = runBlocking {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/search") { exchange ->
            exchange.use {
                if (it.requestMethod != "POST" || it.requestBody.readBytes().isEmpty()) {
                    it.sendResponseHeaders(400, -1)
                    return@use
                }
                it.responseHeaders.add("Location", location(server.address.port))
                it.sendResponseHeaders(status, -1)
            }
        }
        server.createContext("/results") { exchange ->
            exchange.use {
                val body = "${it.requestMethod} ${it.requestURI} ${it.requestBody.readBytes().size}".toByteArray()
                it.sendResponseHeaders(200, body.size.toLong())
                it.responseBody.write(body)
            }
        }
        val clients = HttpClients(mockk(), NetworkConfig(enableCaching = false))
        server.start()
        try {
            test(clients, "http://127.0.0.1:${server.address.port}/search")
        } finally {
            clients.default.close()
            clients.cloudflareClient.close()
            server.stop(0)
        }
    }
}
