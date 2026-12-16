package ireader.domain.js.loader

import ireader.domain.js.bridge.LNReaderPlugin
import ireader.domain.js.engine.NoJSEngineException

/**
 * Shared fallback [JSEngine] used when a platform's optional JS engine plugin
 * (GraalVM on Desktop, J2V8 on Android) has not been installed yet.
 */
internal class StubJSEngine(
    private val requiredPluginName: String,
) : JSEngine {
    override suspend fun loadPlugin(jsCode: String, pluginId: String): LNReaderPlugin {
        throw NoJSEngineException(
            "JavaScript engine not available. Please install the '$requiredPluginName' " +
                "plugin from the Feature Store to use JavaScript-based sources.",
        )
    }

    override fun close() = Unit

    override fun isLoaded(): Boolean = false
}
