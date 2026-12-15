package ireader.core.http

import io.ktor.client.plugins.HttpRedirect
import io.ktor.client.plugins.api.Send
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.plugins.pluginOrNull
import io.ktor.client.request.setBody
import io.ktor.client.utils.EmptyContent
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.URLBuilder
import io.ktor.http.takeFrom

// Ktor only follows GET/HEAD by default. A redirected search form needs a fresh GET.
internal val FormPostRedirect = createClientPlugin("FormPostRedirect") {
    on(Send) { request ->
        val call = proceed(request)
        if (call.request.method != HttpMethod.Post || client.pluginOrNull(HttpRedirect) == null) return@on call
        when (call.response.status) {
            HttpStatusCode.MovedPermanently, HttpStatusCode.Found, HttpStatusCode.SeeOther -> Unit
            else -> return@on call
        }
        if (call.request.content.contentType?.match(ContentType.Application.FormUrlEncoded) != true) return@on call
        val location = call.response.headers[HttpHeaders.Location] ?: return@on call
        val origin = call.request.url
        val target = URLBuilder(origin).apply {
            parameters.clear()
            takeFrom(location)
        }.build()
        if (target.protocol != origin.protocol || target.host != origin.host || target.port != origin.port) {
            return@on call
        }

        request.url.takeFrom(target)
        request.method = HttpMethod.Get
        request.setBody(EmptyContent)
        request.headers.remove(HttpHeaders.ContentType)
        request.headers.remove(HttpHeaders.ContentLength)
        proceed(request)
    }
}
