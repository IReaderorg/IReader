package ireader.core.deeplink

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DeepLinkHandlerTest {

    @Test
    fun `parses and dispatches ireader scheme book and chapter deep links`() {
        val handler = DeepLinkHandler()
        var receivedBookId: Long? = null
        var receivedChapterId: Long? = null

        handler.registerHandler(DeepLinkType.BOOK) { receivedBookId = it.bookId }
        handler.registerHandler(DeepLinkType.CHAPTER) { receivedChapterId = it.chapterId }

        assertTrue(handler.handleDeepLink("ireader://book/42"))
        assertEquals(42L, receivedBookId)

        assertTrue(handler.handleDeepLink("ireader://chapter/108"))
        assertEquals(108L, receivedChapterId)
    }

    @Test
    fun `returns false for invalid or unregistered deep links`() {
        val handler = DeepLinkHandler()

        assertFalse(handler.handleDeepLink("ireader://book/not-a-number"))
        assertFalse(handler.handleDeepLink("ftp://unsupported.example/file"))
        assertFalse(handler.handleDeepLink("ireader://library"))
    }
}
