package ireader.domain.services.tts_service

import ireader.core.log.Log
import ireader.domain.models.tts.VoiceGender
import ireader.domain.models.tts.VoiceQuality
import ireader.domain.preferences.prefs.AppPreferences
import ireader.domain.services.tts_service.piper.PiperModelManager
import ireader.domain.services.tts_service.piper.PiperSpeechSynthesizer
import ireader.domain.services.tts_service.piper.UsageAnalytics
import ireader.domain.services.tts_service.piper.VoiceModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

/**
 * Manages Piper voice model discovery, selection, switching, download, and deletion for Desktop TTS.
 */
internal class DesktopTTSVoiceModelDelegate(
    private val appPrefs: AppPreferences,
    private val modelManager: PiperModelManager,
    private val piperVoiceService: PiperVoiceService,
    private val synthesizer: PiperSpeechSynthesizer,
    private val usageAnalytics: UsageAnalytics,
    private val stateProvider: () -> DesktopTTSState,
    private val onSimulationMode: (String) -> Unit,
    private val onApplySavedSettings: () -> Unit,
    private val onPiperReady: () -> Unit,
    private val onPauseReading: () -> Unit,
    private val onStopReading: () -> Unit,
    private val onPlayReading: suspend () -> Unit,
) {
    private val state: DesktopTTSState get() = stateProvider()

    suspend fun loadAvailableModels() {
        Log.info { "DesktopTTSVoiceModelDelegate.loadAvailableModels() - START" }
        try {
            val allModels = modelManager.getAvailableModels()
            if (allModels.isEmpty()) {
                Log.warn { "No models returned from modelManager! Voice selection will be empty." }
            }
            val downloadedModelIds = appPrefs.downloadedModels().get()
            state.availableVoiceModels = allModels.map { model ->
                model.copy(isDownloaded = downloadedModelIds.contains(model.id))
            }
            val selectedModelId = appPrefs.selectedPiperModel().get()
            if (selectedModelId.isNotEmpty()) {
                state.selectedVoiceModel = state.availableVoiceModels.find { it.id == selectedModelId }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error(e, "Failed to load available models")
        }
    }

    suspend fun loadSelectedVoiceModel() {
        try {
            val selectedModelId = appPrefs.selectedPiperModel().get()
            if (selectedModelId.isNotEmpty()) {
                val paths = modelManager.getModelPaths(selectedModelId)
                if (paths != null) {
                    val result = synthesizer.initialize(paths.modelPath, paths.configPath)
                    result.onSuccess {
                        onPiperReady()
                        onApplySavedSettings()
                    }.onFailure { error ->
                        Log.error { "Failed to load Piper voice model: ${error.message}" }
                        onSimulationMode("Failed to initialize Piper TTS: ${error.message}")
                    }
                } else {
                    onSimulationMode("Voice model not found. Please download a voice model.")
                }
            } else {
                onSimulationMode("No voice model selected. Using simulation mode.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error { "Error loading voice model: ${e.message}" }
            onSimulationMode("Error loading voice model: ${e.message}")
        }
    }

    suspend fun selectVoiceModel(modelId: String) {
        try {
            Log.info { "Selecting voice model: $modelId" }
            var model = findOrRefreshModel(modelId)

            if (model == null) {
                val piperVoice = piperVoiceService.getById(modelId)
                if (piperVoice != null) {
                    model = VoiceModel(
                        id = piperVoice.id,
                        name = piperVoice.name,
                        language = piperVoice.locale,
                        quality = when (piperVoice.quality) {
                            VoiceQuality.LOW -> VoiceModel.Quality.LOW
                            VoiceQuality.MEDIUM -> VoiceModel.Quality.MEDIUM
                            VoiceQuality.HIGH, VoiceQuality.PREMIUM -> VoiceModel.Quality.HIGH
                        },
                        gender = when (piperVoice.gender) {
                            VoiceGender.MALE -> VoiceModel.Gender.MALE
                            VoiceGender.FEMALE -> VoiceModel.Gender.FEMALE
                            VoiceGender.NEUTRAL -> VoiceModel.Gender.NEUTRAL
                        },
                        sizeBytes = piperVoice.modelSize,
                        modelUrl = piperVoice.downloadUrl,
                        configUrl = piperVoice.configUrl,
                        modelChecksum = piperVoice.checksum.takeIf { it.isNotEmpty() },
                        configChecksum = null,
                        isDownloaded = piperVoice.isDownloaded || modelManager.getModelPaths(modelId) != null,
                    )
                }
            }

            if (model == null) {
                throw IllegalArgumentException("Voice model not found: $modelId")
            }

            val isActuallyDownloaded = model.isDownloaded || modelManager.getModelPaths(modelId) != null
            if (!isActuallyDownloaded) {
                throw IllegalStateException("Voice model not downloaded: $modelId. Please download it first.")
            }

            appPrefs.selectedPiperModel().set(modelId)
            state.selectedVoiceModel = model.copy(isDownloaded = true)
            loadSelectedVoiceModel()
            Log.info { "Voice model selection saved: $modelId" }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error { "Failed to select voice model: ${e.message}" }
            throw e
        }
    }

    suspend fun switchVoiceModel(modelId: String, resumePlayback: Boolean = false) {
        try {
            val wasPlaying = state.isPlaying.value
            val currentParagraph = state.currentReadingParagraph.value
            if (wasPlaying) onPauseReading()

            selectVoiceModel(modelId)
            usageAnalytics.recordFeatureUsage("switch_voice_model")
            delay(500)

            if (resumePlayback && wasPlaying) {
                state.setCurrentReadingParagraph(currentParagraph)
                onPlayReading()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error { "Failed to switch voice model: ${e.message}" }
            throw e
        }
    }

    suspend fun downloadVoiceModel(modelId: String, onProgress: (Float) -> Unit = {}) {
        try {
            val model = findOrRefreshModel(modelId)
                ?: throw IllegalArgumentException("Voice model not found: $modelId")

            modelManager.downloadModel(model).collect { progress ->
                val progressPercent = if (progress.total > 0) {
                    progress.downloaded.toFloat() / progress.total.toFloat()
                } else {
                    0f
                }
                onProgress(progressPercent)

                if (progress.status == "Complete") {
                    updateDownloadedModels()
                    usageAnalytics.recordFeatureUsage("download_voice_model")
                    if (appPrefs.selectedPiperModel().get().isEmpty()) {
                        selectVoiceModel(modelId)
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error { "Error downloading voice model: ${e.message}" }
            throw e
        }
    }

    suspend fun deleteVoiceModel(modelId: String) {
        try {
            val currentModelId = appPrefs.selectedPiperModel().get()
            if (currentModelId == modelId) {
                if (state.isPlaying.value) onStopReading()
                synthesizer.shutdown()
                appPrefs.selectedPiperModel().set("")
                state.selectedVoiceModel = null
                onSimulationMode("Voice model deleted")
            }

            modelManager.deleteModel(modelId)
                .onSuccess { updateDownloadedModels() }
                .onFailure { error ->
                    Log.error { "Failed to delete voice model: ${error.message}" }
                    throw error
                }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error { "Error deleting voice model: ${e.message}" }
            throw e
        }
    }

    suspend fun updateDownloadedModels() {
        try {
            val downloadedModels = modelManager.getDownloadedModels()
            val modelIds = downloadedModels.map { it.id }.toSet()
            appPrefs.downloadedModels().set(modelIds)
            state.availableVoiceModels = modelManager.getAvailableModels().map { model ->
                model.copy(isDownloaded = modelIds.contains(model.id))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error { "Failed to update downloaded models list: ${e.message}" }
        }
    }

    private suspend fun findOrRefreshModel(modelId: String): VoiceModel? {
        state.availableVoiceModels.find { it.id == modelId }?.let { return it }
        val allModels = modelManager.getAvailableModels()
        val found = allModels.find { it.id == modelId } ?: return null
        val downloadedIds = appPrefs.downloadedModels().get()
        state.availableVoiceModels = allModels.map { m ->
            m.copy(isDownloaded = downloadedIds.contains(m.id) || modelManager.getModelPaths(m.id) != null)
        }
        return state.availableVoiceModels.find { it.id == modelId } ?: found
    }
}
