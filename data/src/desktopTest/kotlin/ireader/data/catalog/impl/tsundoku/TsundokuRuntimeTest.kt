package ireader.data.catalog.impl.tsundoku

import kotlin.test.Test
import kotlin.test.assertTrue

class TsundokuRuntimeTest {
    @Test
    fun hostProvidesJsonOkioBridgeForExternalExtensions() {
        // Extensions link against this class by its JVM name without bundling it.
        val bridge = Class.forName("kotlinx.serialization.json.okio.OkioStreamsKt")
        assertTrue(bridge.methods.any { it.name == "decodeFromBufferedSource" })
    }
}
