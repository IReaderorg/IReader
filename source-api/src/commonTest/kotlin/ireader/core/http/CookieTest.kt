package ireader.core.http

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CookieTest {

    @Test
    fun `parse extracts cookie attributes and falls back to URL host for domain`() {
        val cookie = Cookie.parse(
            url = "https://novels.example.com:8443/book/1",
            setCookieHeader = "session=abc123; Path=/reader; Max-Age=3600; Secure; HttpOnly",
        )

        assertNotNull(cookie)
        assertEquals("session", cookie.name)
        assertEquals("abc123", cookie.value)
        assertEquals("novels.example.com", cookie.domain)
        assertEquals("/reader", cookie.path)
        assertTrue(cookie.secure)
        assertTrue(cookie.httpOnly)
        assertTrue(cookie.persistent)
        assertFalse(cookie.isExpired())
        assertEquals("session=abc123", cookie.toHeaderString())
    }

    @Test
    fun `parse returns null on malformed header and parseAll filters invalid entries`() {
        assertNull(Cookie.parse("https://example.com", "malformed-without-equals"))

        val parsed = Cookie.parseAll(
            url = "https://example.com",
            setCookieHeaders = listOf("a=1; Domain=example.com", "invalid", "b=2"),
        )
        assertEquals(2, parsed.size)
        assertEquals("a", parsed[0].name)
        assertEquals("b", parsed[1].name)
    }
}
