package ireader.data.catalog.impl

import ireader.data.catalog.js.JsRuntimeHost
import platform.JavaScriptCore.JSContext
import kotlin.test.Test
import kotlin.test.assertEquals

class JsRuntimePreludeTest {
    @Test
    fun fetchProvidesUtf8BytesAndHonorsAbortedSignals() {
        val context = JSContext()
        context.evaluateScript(JsRuntimeHost.prelude())
        context.evaluateScript(
            """
            var bytes;
            var decoded;
            var abortError;
            fetch("https://example.invalid").then(response => response.body.getReader().read())
                .then(chunk => {
                    bytes = Array.from(chunk.value).join(",");
                    decoded = new TextDecoder().decode(chunk.value);
                });
            var controller = new AbortController();
            fetch("https://example.invalid/cancelled", { signal: controller.signal })
                .catch(error => { abortError = error.name; });
            controller.abort();
            """.trimIndent(),
        )
        context.evaluateScript(
            JsRuntimeHost.deliverFetch(1, 200, "https://example.invalid", "ü", emptyMap()),
        )

        assertEquals("195,188", context.evaluateScript("bytes")?.toString())
        assertEquals("ü", context.evaluateScript("decoded")?.toString())
        assertEquals("AbortError", context.evaluateScript("abortError")?.toString())
        assertEquals("1", context.evaluateScript("__fetchQueue.length")?.toString())
    }
}
