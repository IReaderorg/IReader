package ireader.domain.usecases.translate

/**
 * Pure domain capability interface for translation engines that support listing and
 * dynamically refreshing available remote AI models (e.g. OpenRouter, NVIDIA NIM).
 */
interface DynamicModelTranslateEngine {
    val availableModels: List<Pair<String, String>>
    suspend fun fetchAvailableModels(): Result<List<Pair<String, String>>>
}
