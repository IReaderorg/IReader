package ireader.domain.usecases.translate

import ireader.domain.data.engines.TranslateEngine

/**
 * Provider interface for remote Ktor-backed [TranslateEngine] implementations supplied by `:data`.
 * Keeps `:domain` decoupled from concrete HTTP translation clients.
 */
fun interface TranslationEngineProvider {
    fun createEngines(): List<TranslateEngine>
}
