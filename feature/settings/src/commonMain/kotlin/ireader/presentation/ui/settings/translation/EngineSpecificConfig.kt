package ireader.presentation.ui.settings.translation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.ArrowForward
import ireader.core.icons.automirrored.filled.Login
import ireader.core.icons.filled.AutoAwesome
import ireader.core.icons.filled.Check
import ireader.core.icons.filled.CheckCircle
import ireader.core.icons.filled.Computer
import ireader.core.icons.filled.Download
import ireader.core.icons.filled.Error
import ireader.core.icons.filled.Extension
import ireader.core.icons.filled.Hub
import ireader.core.icons.filled.Key
import ireader.core.icons.filled.Memory

import ireader.core.icons.filled.NetworkCheck
import ireader.core.icons.filled.Refresh
import ireader.core.icons.filled.Save

import ireader.core.icons.filled.Visibility
import ireader.core.icons.filled.VisibilityOff
import androidx.compose.material3.Button

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults

import androidx.compose.material3.CircularProgressIndicator

import androidx.compose.material3.DropdownMenuItem

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType

import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults


import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.dp
import ireader.domain.plugins.PluginPreferences
import ireader.domain.usecases.translate.TranslationEnginesManager
import ireader.i18n.resources.Res
import ireader.i18n.resources.deepseek_configuration
import ireader.i18n.resources.download_language_models
import ireader.i18n.resources.enter_gemini_api_key
import ireader.i18n.resources.failed
import ireader.i18n.resources.free_and_open_source_no_api_key_required
import ireader.i18n.resources.from
import ireader.i18n.resources.gemini_api_key
import ireader.i18n.resources.gemini_model
import ireader.i18n.resources.get_your_api_key_from_huggingfacecosettingstokens
import ireader.i18n.resources.get_your_api_key_from_platformdeepseekcom
import ireader.i18n.resources.get_your_api_key_from_platformopenaicomapi_keys
import ireader.i18n.resources.google_ml_kit_requires_downloading
import ireader.i18n.resources.huggingface_configuration
import ireader.i18n.resources.install_ollama_from_ollamaai
import ireader.i18n.resources.install_ollama_from_ollamaai_make
import ireader.i18n.resources.libretranslate_no_api_key_required
import ireader.i18n.resources.libretranslate_ready_to_use
import ireader.i18n.resources.no_api_key_required
import ireader.i18n.resources.nvidia_api_key
import ireader.i18n.resources.nvidia_fetch_models
import ireader.i18n.resources.nvidia_info
import ireader.i18n.resources.nvidia_model
import ireader.i18n.resources.nvidia_nim
import ireader.i18n.resources.ok
import ireader.i18n.resources.ollama_configuration
import ireader.i18n.resources.openai_api_key
import ireader.i18n.resources.openai_api_url
import ireader.i18n.resources.openai_configuration
import ireader.i18n.resources.openai_model
import ireader.i18n.resources.openrouter_api_key
import ireader.i18n.resources.openrouter_fetch_models
import ireader.i18n.resources.openrouter_info
import ireader.i18n.resources.openrouter_model
import ireader.i18n.resources.ready
import ireader.i18n.resources.refresh_models
import ireader.i18n.resources.sign_in_required
import ireader.i18n.resources.test
import ireader.i18n.resources.to
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.settings.general.MlKitInitState
import ireader.presentation.ui.settings.general.TestConnectionState
import ireader.presentation.ui.settings.general.TranslationSettingsViewModel
import org.koin.compose.koinInject
import ireader.presentation.core.PerformanceExposedDropdownMenu
import ireader.i18n.localize
import ireader.i18n.resources.custom
import ireader.i18n.resources.character_limit_per_ai_request_larger_chunks_red
import ireader.i18n.resources.characters_per_request_e_g_25000
import ireader.i18n.resources.maximum_paragraphs_per_ai_request_smaller_chunks
import ireader.i18n.resources.paragraphs_per_request_1_100
import ireader.i18n.resources.recommended_5_15_paragraphs_per_chunk_for_fast_r
import ireader.i18n.resources.recommended_8_000_64_000_characters_depending_on

/**
 * Compact engine-specific configuration sections
 * Optimized for mobile screens
 */
@Composable
fun EngineSpecificConfig(
    engineId: Long,
    viewModel: TranslationSettingsViewModel,
    onNavigateToLogin: ((String) -> Unit)? = null,
    currentPluginEngine: PluginTranslateEngineWrapper? = null,
    translationEnginesManager: TranslationEnginesManager? = null,
    modifier: Modifier = Modifier
) {
    // Check if this is a plugin engine
    if (currentPluginEngine != null) {
        PluginEngineConfig(
            pluginEngine = currentPluginEngine,
            translationEnginesManager = translationEnginesManager,
            modifier = modifier
        )
        return
    }
    
    // Built-in engine configurations
    when (engineId) {
        0L -> GoogleMlKitConfig(
            initState = viewModel.mlKitInitState,
            initProgress = viewModel.mlKitInitProgress,
            onInitialize = { source, target -> viewModel.initializeGoogleMlKit(source, target) },
            onResetState = { viewModel.resetMlKitInitState() },
            modifier = modifier
        )
        2L -> OpenAIConfig(
            baseUrl = viewModel.openAIBaseUrl.value,
            model = viewModel.openAIModel.value,
            apiKey = viewModel.openAIApiKey.value,
            contextSize = viewModel.getEngineContextSize(2L).value,
            paragraphSize = viewModel.getEngineParagraphChunkSize(2L).value,
            onBaseUrlChange = { viewModel.updateOpenAIBaseUrl(it) },
            onModelChange = { viewModel.updateOpenAIModel(it) },
            onApiKeyChange = { viewModel.updateOpenAIApiKey(it) },
            onContextSizeChange = { viewModel.updateEngineContextSize(2L, it) },
            onParagraphSizeChange = { viewModel.updateEngineParagraphChunkSize(2L, it) },
            onTestConnection = { viewModel.testConnection() },
            testState = viewModel.testConnectionState,
            modifier = modifier
        )
        5L -> OllamaConfig(
            ollamaUrl = viewModel.ollamaUrl.value,
            ollamaModel = viewModel.ollamaModel.value,
            contextSize = viewModel.getEngineContextSize(5L).value,
            paragraphSize = viewModel.getEngineParagraphChunkSize(5L).value,
            onUrlChange = { viewModel.updateOllamaUrl(it) },
            onModelChange = { viewModel.updateOllamaModel(it) },
            onContextSizeChange = { viewModel.updateEngineContextSize(5L, it) },
            onParagraphSizeChange = { viewModel.updateEngineParagraphChunkSize(5L, it) },
            onTestConnection = { viewModel.testConnection() },
            testState = viewModel.testConnectionState,
            modifier = modifier
        )
        4L -> LibreTranslateInfo(modifier = modifier)
        6L -> WebViewLoginConfig(
            engineName = "ChatGPT",
            onLoginClick = { onNavigateToLogin?.invoke("chatgpt") },
            modifier = modifier
        )
        7L -> WebViewLoginConfig(
            engineName = "DeepSeek",
            onLoginClick = { onNavigateToLogin?.invoke("deepseek") },
            modifier = modifier
        )
        8L -> GeminiConfig(
            apiKey = viewModel.geminiApiKey.value,
            selectedModel = viewModel.geminiModel.value,
            contextSize = viewModel.getEngineContextSize(8L).value,
            paragraphSize = viewModel.getEngineParagraphChunkSize(8L).value,
            onApiKeyChange = { viewModel.updateGeminiApiKey(it) },
            onModelChange = { viewModel.updateGeminiModel(it) },
            onContextSizeChange = { viewModel.updateEngineContextSize(8L, it) },
            onParagraphSizeChange = { viewModel.updateEngineParagraphChunkSize(8L, it) },
            onLoadModels = { viewModel.loadGeminiModels() },
            availableModels = viewModel.geminiModels,
            isLoadingModels = viewModel.isLoadingGeminiModels,
            modifier = modifier
        )
        9L -> OpenRouterConfig(
            apiKey = viewModel.openRouterApiKey.value,
            selectedModel = viewModel.openRouterModel.value,
            contextSize = viewModel.getEngineContextSize(9L).value,
            paragraphSize = viewModel.getEngineParagraphChunkSize(9L).value,
            onApiKeyChange = { viewModel.updateOpenRouterApiKey(it) },
            onModelChange = { viewModel.updateOpenRouterModel(it) },
            onContextSizeChange = { viewModel.updateEngineContextSize(9L, it) },
            onParagraphSizeChange = { viewModel.updateEngineParagraphChunkSize(9L, it) },
            onLoadModels = { viewModel.loadOpenRouterModels() },
            availableModels = viewModel.openRouterModels,
            isLoadingModels = viewModel.isLoadingOpenRouterModels,
            modifier = modifier
        )
        10L -> NvidiaConfig(
            apiKey = viewModel.nvidiaApiKey.value,
            selectedModel = viewModel.nvidiaModel.value,
            contextSize = viewModel.getEngineContextSize(10L).value,
            paragraphSize = viewModel.getEngineParagraphChunkSize(10L).value,
            onApiKeyChange = { viewModel.updateNvidiaApiKey(it) },
            onModelChange = { viewModel.updateNvidiaModel(it) },
            onContextSizeChange = { viewModel.updateEngineContextSize(10L, it) },
            onParagraphSizeChange = { viewModel.updateEngineParagraphChunkSize(10L, it) },
            onLoadModels = { viewModel.loadNvidiaModels() },
            availableModels = viewModel.nvidiaModels,
            isLoadingModels = viewModel.isLoadingNvidiaModels,
            modifier = modifier
        )
    }
}

/**
 * Reusable Context & Chunk Size Selector for AI Models
 * Allows users to set chunk character limits (Auto, 8K, 16K, 32K, 64K, Custom).
 */
@Composable
fun ContextSizeSelector(
    contextSize: Int,
    onContextSizeChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Context & Chunk Size"
) {
    val presets = listOf(
        0 to "Auto",
        8000 to "8K",
        16000 to "16K",
        32000 to "32K",
        64000 to "64K"
    )
    val isStandardPreset = contextSize in listOf(0, 8000, 16000, 32000, 64000)
    var showCustomInput by remember { mutableStateOf(!isStandardPreset && contextSize > 0) }
    var customText by remember(contextSize) {
        mutableStateOf(if (!isStandardPreset && contextSize > 0) contextSize.toString() else "")
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = localize(Res.string.character_limit_per_ai_request_larger_chunks_red),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            presets.forEach { (size, chipLabel) ->
                val selected = !showCustomInput && contextSize == size
                FilterChip(
                    selected = selected,
                    onClick = {
                        showCustomInput = false
                        onContextSizeChange(size)
                    },
                    label = { Text(chipLabel, style = MaterialTheme.typography.labelSmall) }
                )
            }
            FilterChip(
                selected = showCustomInput,
                onClick = {
                    showCustomInput = true
                },
                label = { Text(localize(Res.string.custom), style = MaterialTheme.typography.labelSmall) }
            )
        }

        if (showCustomInput) {
            OutlinedTextField(
                value = customText,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() }
                    customText = filtered
                    val parsed = filtered.toIntOrNull()
                    if (parsed != null && parsed in 1000..500000) {
                        onContextSizeChange(parsed)
                    }
                },
                label = { Text(localize(Res.string.characters_per_request_e_g_25000)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = {
                    Text(localize(Res.string.recommended_8_000_64_000_characters_depending_on))
                }
            )
        }
    }
}

/**
 * Reusable Paragraph Chunk Size Selector for AI Models
 * Allows users to configure how many paragraphs are sent per request (Auto (12), 5, 10, 15, 20, Custom).
 */
@Composable
fun ParagraphChunkSizeSelector(
    paragraphSize: Int,
    onParagraphSizeChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Paragraphs Per Request"
) {
    val presets = listOf(
        0 to "Auto (12)",
        5 to "5",
        10 to "10",
        15 to "15",
        20 to "20"
    )
    val isStandardPreset = paragraphSize in listOf(0, 5, 10, 15, 20)
    var showCustomInput by remember { mutableStateOf(!isStandardPreset && paragraphSize > 0) }
    var customText by remember(paragraphSize) {
        mutableStateOf(if (!isStandardPreset && paragraphSize > 0) paragraphSize.toString() else "")
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = localize(Res.string.maximum_paragraphs_per_ai_request_smaller_chunks),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            presets.forEach { (size, chipLabel) ->
                val selected = !showCustomInput && paragraphSize == size
                FilterChip(
                    selected = selected,
                    onClick = {
                        showCustomInput = false
                        onParagraphSizeChange(size)
                    },
                    label = { Text(chipLabel, style = MaterialTheme.typography.labelSmall) }
                )
            }
            FilterChip(
                selected = showCustomInput,
                onClick = {
                    showCustomInput = true
                },
                label = { Text(localize(Res.string.custom), style = MaterialTheme.typography.labelSmall) }
            )
        }

        if (showCustomInput) {
            OutlinedTextField(
                value = customText,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() }
                    customText = filtered
                    val parsed = filtered.toIntOrNull()
                    if (parsed != null && parsed in 1..100) {
                        onParagraphSizeChange(parsed)
                    }
                },
                label = { Text(localize(Res.string.paragraphs_per_request_1_100)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = {
                    Text(localize(Res.string.recommended_5_15_paragraphs_per_chunk_for_fast_r))
                }
            )
        }
    }
}
