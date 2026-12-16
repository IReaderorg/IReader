package ireader.presentation.ui.settings.translation
import ireader.presentation.ui.component.components.IReaderSlider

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
import ireader.i18n.resources.google_gemini
import ireader.i18n.resources.loading_models
import ireader.i18n.resources.openrouter_ai
import ireader.i18n.resources.ready_to_use_no_configuration_needed

/**
 * Gemini API configuration
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun GeminiConfig(
    apiKey: String,
    selectedModel: String,
    contextSize: Int = 0,
    paragraphSize: Int = 0,
    onApiKeyChange: (String) -> Unit,
    onModelChange: (String) -> Unit,
    onContextSizeChange: (Int) -> Unit = {},
    onParagraphSizeChange: (Int) -> Unit = {},
    onLoadModels: () -> Unit,
    availableModels: List<Pair<String, String>>,
    isLoadingModels: Boolean,
    modifier: Modifier = Modifier
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    var showApiKey by remember { mutableStateOf(false) }
    var modelExpanded by remember { mutableStateOf(false) }
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = localize(Res.string.google_gemini),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            // API Key Input
            OutlinedTextField(
                value = apiKey,
                onValueChange = onApiKeyChange,
                label = { Text(localizeHelper.localize(Res.string.gemini_api_key), maxLines = 1) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showApiKey = !showApiKey }) {
                        Icon(
                            imageVector = if (showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (showApiKey) "Hide" else "Show"
                        )
                    }
                },
                textStyle = MaterialTheme.typography.bodyMedium
            )
            
            // Model Selection
            ExposedDropdownMenuBox(
                expanded = modelExpanded,
                onExpandedChange = { modelExpanded = it }
            ) {
                OutlinedTextField(
                    value = availableModels.find { it.first == selectedModel }?.second ?: selectedModel,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(localizeHelper.localize(Res.string.gemini_model), maxLines = 1) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modelExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),



                    textStyle = MaterialTheme.typography.bodyMedium
                )
                
                PerformanceExposedDropdownMenu(
                    expanded = modelExpanded,
                    onDismissRequest = { modelExpanded = false }
                ) {
                    availableModels.forEach { (modelId, modelName) ->
                        DropdownMenuItem(
                            text = { Text(modelName, style = MaterialTheme.typography.bodySmall) },
                            onClick = {
                                onModelChange(modelId)
                                modelExpanded = false
                            }
                        )
                    }
                }
            }
            
            // Load Models Button
            FilledTonalButton(
                onClick = onLoadModels,
                enabled = apiKey.isNotBlank() && !isLoadingModels,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoadingModels) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(localize(Res.string.loading_models))
                } else {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(localizeHelper.localize(Res.string.refresh_models))
                }
            }
            
            // Context & Chunk Size
            ContextSizeSelector(
                contextSize = contextSize,
                onContextSizeChange = onContextSizeChange
            )

            // Paragraph Chunk Size
            ParagraphChunkSizeSelector(
                paragraphSize = paragraphSize,
                onParagraphSizeChange = onParagraphSizeChange
            )

            // Info
            Text(
                text = localizeHelper.localize(Res.string.enter_gemini_api_key),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

/**
 * OpenRouter API configuration
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OpenRouterConfig(
    apiKey: String,
    selectedModel: String,
    contextSize: Int = 0,
    paragraphSize: Int = 0,
    onApiKeyChange: (String) -> Unit,
    onModelChange: (String) -> Unit,
    onContextSizeChange: (Int) -> Unit = {},
    onParagraphSizeChange: (Int) -> Unit = {},
    onLoadModels: () -> Unit,
    availableModels: List<Pair<String, String>>,
    isLoadingModels: Boolean,
    modifier: Modifier = Modifier
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    var modelExpanded by remember { mutableStateOf(false) }
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Hub,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = localize(Res.string.openrouter_ai),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            // Model Selection
            ExposedDropdownMenuBox(
                expanded = modelExpanded,
                onExpandedChange = { modelExpanded = it }
            ) {
                OutlinedTextField(
                    value = availableModels.find { it.first == selectedModel }?.second ?: selectedModel.ifEmpty { "Auto (Best Value)" },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(localizeHelper.localize(Res.string.openrouter_model), maxLines = 1) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modelExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),



                    textStyle = MaterialTheme.typography.bodyMedium
                )
                
                PerformanceExposedDropdownMenu(
                    expanded = modelExpanded,
                    onDismissRequest = { modelExpanded = false }
                ) {
                    availableModels.forEach { (modelId, modelName) ->
                        DropdownMenuItem(
                            text = { Text(modelName, style = MaterialTheme.typography.bodySmall) },
                            onClick = {
                                onModelChange(modelId)
                                modelExpanded = false
                            }
                        )
                    }
                }
            }
            
            // Load Models Button
            FilledTonalButton(
                onClick = onLoadModels,
                enabled = apiKey.isNotBlank() && !isLoadingModels,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoadingModels) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(localize(Res.string.loading_models))
                } else {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(localizeHelper.localize(Res.string.openrouter_fetch_models))
                }
            }
            
            // Context & Chunk Size
            ContextSizeSelector(
                contextSize = contextSize,
                onContextSizeChange = onContextSizeChange
            )

            // Paragraph Chunk Size
            ParagraphChunkSizeSelector(
                paragraphSize = paragraphSize,
                onParagraphSizeChange = onParagraphSizeChange
            )

            // Info
            Text(
                text = localizeHelper.localize(Res.string.openrouter_info),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

/**
 * NVIDIA NIM configuration UI
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NvidiaConfig(
    apiKey: String,
    selectedModel: String,
    contextSize: Int = 0,
    paragraphSize: Int = 0,
    onApiKeyChange: (String) -> Unit,
    onModelChange: (String) -> Unit,
    onContextSizeChange: (Int) -> Unit = {},
    onParagraphSizeChange: (Int) -> Unit = {},
    onLoadModels: () -> Unit,
    availableModels: List<Pair<String, String>>,
    isLoadingModels: Boolean,
    modifier: Modifier = Modifier
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    var modelExpanded by remember { mutableStateOf(false) }
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Memory,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = localizeHelper.localize(Res.string.nvidia_nim),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            // Model Selection
            ExposedDropdownMenuBox(
                expanded = modelExpanded,
                onExpandedChange = { modelExpanded = it }
            ) {
                OutlinedTextField(
                    value = availableModels.find { it.first == selectedModel }?.second ?: selectedModel.ifEmpty { "Llama 3.1 8B" },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(localizeHelper.localize(Res.string.nvidia_model), maxLines = 1) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modelExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),



                    textStyle = MaterialTheme.typography.bodyMedium
                )
                
                PerformanceExposedDropdownMenu(
                    expanded = modelExpanded,
                    onDismissRequest = { modelExpanded = false }
                ) {
                    availableModels.forEach { (modelId, modelName) ->
                        DropdownMenuItem(
                            text = { Text(modelName, style = MaterialTheme.typography.bodySmall) },
                            onClick = {
                                onModelChange(modelId)
                                modelExpanded = false
                            }
                        )
                    }
                }
            }
            
            // Load Models Button
            FilledTonalButton(
                onClick = onLoadModels,
                enabled = apiKey.isNotBlank() && !isLoadingModels,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoadingModels) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(localize(Res.string.loading_models))
                } else {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(localizeHelper.localize(Res.string.nvidia_fetch_models))
                }
            }
            
            // Context & Chunk Size
            ContextSizeSelector(
                contextSize = contextSize,
                onContextSizeChange = onContextSizeChange
            )

            // Paragraph Chunk Size
            ParagraphChunkSizeSelector(
                paragraphSize = paragraphSize,
                onParagraphSizeChange = onParagraphSizeChange
            )

            // Info
            Text(
                text = localizeHelper.localize(Res.string.nvidia_info),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}


// ==================== Dynamic Plugin Config Renderer ====================

/**
 * Dynamic renderer that builds UI from plugin's getConfigFields()
 * Supports all PluginConfig types defined in the API
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DynamicPluginConfigRenderer(
    pluginEngine: PluginTranslateEngineWrapper,
    modifier: Modifier = Modifier
) {
    val plugin = pluginEngine.getPlugin()
    // Use a refresh key to force recomposition when config changes
    var refreshKey by remember { mutableStateOf(0) }
    val configFields = remember(plugin, refreshKey) { plugin.getConfigFields() }
    
    if (configFields.isEmpty()) {
        // No config fields - show simple info card
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = localize(Res.string.ready_to_use_no_configuration_needed),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        return
    }
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            configFields.forEach { config ->
                RenderConfigField(config, plugin, refreshKey) {
                    // Trigger refresh when action is performed
                    refreshKey++
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RenderConfigField(
    config: ireader.plugin.api.PluginConfig<*>,
    plugin: ireader.plugin.api.TranslationPlugin,
    refreshKey: Int = 0,
    onRefresh: () -> Unit = {}
) {
    // Force state reload after plugin initialization or refresh
    var reloadTrigger by remember { mutableStateOf(0) }
    
    LaunchedEffect(plugin, refreshKey) {
        // Give plugin time to initialize and load preferences
        delay(50)
        reloadTrigger++
    }
    
    when (config) {
        is ireader.plugin.api.PluginConfig.Header -> {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = config.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                config.description?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        
        is ireader.plugin.api.PluginConfig.Text -> {
            var textValue by remember(plugin, config.key, reloadTrigger) { 
                mutableStateOf(plugin.getConfigValue(config.key) as? String ?: config.defaultValue) 
            }
            
            OutlinedTextField(
                value = textValue,
                onValueChange = { newValue ->
                    textValue = newValue
                    plugin.onConfigChanged(config.key, newValue)
                },
                label = { Text(config.name) },
                placeholder = config.placeholder?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = config.description?.let { { Text(it, style = MaterialTheme.typography.bodySmall) } },
                keyboardOptions = when (config.inputType) {
                    ireader.plugin.api.TextInputType.URL -> KeyboardOptions(keyboardType = KeyboardType.Uri)
                    ireader.plugin.api.TextInputType.EMAIL -> KeyboardOptions(keyboardType = KeyboardType.Email)
                    ireader.plugin.api.TextInputType.NUMBER -> KeyboardOptions(keyboardType = KeyboardType.Number)
                    ireader.plugin.api.TextInputType.PHONE -> KeyboardOptions(keyboardType = KeyboardType.Phone)
                    else -> KeyboardOptions.Default
                }
            )
        }
        
        is ireader.plugin.api.PluginConfig.Password -> {
            var passwordValue by remember(plugin, config.key, reloadTrigger) { 
                mutableStateOf(plugin.getConfigValue(config.key) as? String ?: config.defaultValue) 
            }
            var passwordVisible by remember { mutableStateOf(false) }
            
            OutlinedTextField(
                value = passwordValue,
                onValueChange = { newValue ->
                    passwordValue = newValue
                    plugin.onConfigChanged(config.key, newValue)
                },
                label = { Text(config.name) },
                placeholder = config.placeholder?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = config.description?.let { { Text(it, style = MaterialTheme.typography.bodySmall) } },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password"
                        )
                    }
                }
            )
        }
        
        is ireader.plugin.api.PluginConfig.TextArea -> {
            var textValue by remember(plugin, config.key, reloadTrigger) { 
                mutableStateOf(plugin.getConfigValue(config.key) as? String ?: config.defaultValue) 
            }
            
            OutlinedTextField(
                value = textValue,
                onValueChange = { newValue ->
                    textValue = newValue
                    plugin.onConfigChanged(config.key, newValue)
                },
                label = { Text(config.name) },
                placeholder = config.placeholder?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = config.maxLines,
                supportingText = config.description?.let { { Text(it, style = MaterialTheme.typography.bodySmall) } }
            )
        }
        
        is ireader.plugin.api.PluginConfig.Select -> {
            var expanded by remember { mutableStateOf(false) }
            // Include refreshKey in the key to force recomposition when models are refreshed
            var selectedIndex by remember(plugin, config.key, reloadTrigger, refreshKey) { 
                mutableStateOf(plugin.getConfigValue(config.key) as? Int ?: config.defaultValue) 
            }
            
            // For "model" key, try to get options from plugin preferences
            // Use refreshKey to force reload when refresh button is clicked
            val dynamicOptions = remember(plugin, config.key, refreshKey, reloadTrigger) {
                if (config.key == "model") {
                    // Get models list from a special config value
                    (plugin.getConfigValue("cached_models_list") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
                } else {
                    config.options
                }
            }
            
            // Update selected index if it's out of bounds
            LaunchedEffect(dynamicOptions.size, refreshKey) {
                if (dynamicOptions.isNotEmpty() && selectedIndex >= dynamicOptions.size) {
                    selectedIndex = 0
                    plugin.onConfigChanged(config.key, 0)
                }
            }
            
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = config.name,
                    style = MaterialTheme.typography.labelMedium
                )
                
                if (dynamicOptions.isEmpty()) {
                    // Show placeholder when no models are available
                    OutlinedTextField(
                        value = "Click 'Refresh Models' above",
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = it }
                    ) {
                        OutlinedTextField(
                            value = dynamicOptions.getOrNull(selectedIndex) ?: dynamicOptions.firstOrNull() ?: "",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),



                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                        )
                        
                        PerformanceExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            dynamicOptions.forEachIndexed { index, option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        selectedIndex = index
                                        plugin.onConfigChanged(config.key, index)
                                        expanded = false
                                    },
                                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                                )
                            }
                        }
                    }
                }
                
                config.description?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        
        is ireader.plugin.api.PluginConfig.Toggle -> {
            var toggleValue by remember(plugin, config.key, reloadTrigger) { 
                mutableStateOf(plugin.getConfigValue(config.key) as? Boolean ?: config.defaultValue) 
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = config.name,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    config.description?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = toggleValue,
                    onCheckedChange = { newValue ->
                        toggleValue = newValue
                        plugin.onConfigChanged(config.key, newValue)
                    }
                )
            }
        }
        
        is ireader.plugin.api.PluginConfig.Number -> {
            var numberValue by remember(plugin, config.key, reloadTrigger) { 
                mutableStateOf((plugin.getConfigValue(config.key) as? Int ?: config.defaultValue).toString()) 
            }
            
            OutlinedTextField(
                value = numberValue,
                onValueChange = { newValue ->
                    numberValue = newValue
                    newValue.toIntOrNull()?.let { intValue ->
                        val minValue = config.min
                        val maxValue = config.max
                        val clamped = when {
                            minValue != null && intValue < minValue -> minValue
                            maxValue != null && intValue > maxValue -> maxValue
                            else -> intValue
                        }
                        plugin.onConfigChanged(config.key, clamped)
                    }
                },
                label = { Text(config.name) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = config.description?.let { { Text(it, style = MaterialTheme.typography.bodySmall) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        }
        
        is ireader.plugin.api.PluginConfig.Slider -> {
            var sliderValue by remember(plugin, config.key, reloadTrigger) { 
                mutableStateOf(plugin.getConfigValue(config.key) as? Float ?: config.defaultValue) 
            }
            
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = config.name,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = config.valueFormat?.let { formatValue(it, sliderValue) } ?: sliderValue.toString(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                
                IReaderSlider(
                    value = sliderValue,
                    onValueChange = { newValue ->
                        sliderValue = newValue
                        plugin.onConfigChanged(config.key, newValue)
                    },
                    valueRange = config.min..config.max,
                    steps = config.steps
                )
                
                config.description?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        
        is ireader.plugin.api.PluginConfig.Note -> {
            val icon = when (config.noteType) {
                ireader.plugin.api.NoteType.INFO -> Icons.Default.CheckCircle
                ireader.plugin.api.NoteType.WARNING -> Icons.Default.Error
                ireader.plugin.api.NoteType.ERROR -> Icons.Default.Error
                ireader.plugin.api.NoteType.SUCCESS -> Icons.Default.Check
                ireader.plugin.api.NoteType.TIP -> Icons.Default.AutoAwesome
            }
            
            val color = when (config.noteType) {
                ireader.plugin.api.NoteType.INFO -> MaterialTheme.colorScheme.primary
                ireader.plugin.api.NoteType.WARNING -> MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                ireader.plugin.api.NoteType.ERROR -> MaterialTheme.colorScheme.error
                ireader.plugin.api.NoteType.SUCCESS -> MaterialTheme.colorScheme.primary
                ireader.plugin.api.NoteType.TIP -> MaterialTheme.colorScheme.tertiary
            }
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = config.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = color
                    )
                    config.description?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        
        is ireader.plugin.api.PluginConfig.Link -> {
            val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
            
            FilledTonalButton(
                onClick = { uriHandler.openUri(config.url) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.Start) {
                    Text(config.name)
                    config.description?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
        
        is ireader.plugin.api.PluginConfig.Action -> {
            var isLoading by remember { mutableStateOf(false) }
            val coroutineScope = rememberCoroutineScope()
            
            Button(
                onClick = {
                    // Trigger action callback
                    isLoading = true
                    plugin.onConfigChanged(config.key, Unit)
                    // Delay refresh to allow async operations to complete
                    // Increased delay for model fetching operations
                    coroutineScope.launch {
                        delay(2000) // Increased from 1000ms to 2000ms for model fetching
                        isLoading = false
                        onRefresh()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = when (config.actionType) {
                            ireader.plugin.api.ActionType.TEST_CONNECTION -> Icons.Default.NetworkCheck
                            ireader.plugin.api.ActionType.DANGER -> Icons.Default.Error
                            else -> Icons.Default.Refresh
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isLoading) "Loading..." else (config.buttonText ?: config.name))
            }
            config.description?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        is ireader.plugin.api.PluginConfig.Divider -> {
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
        
        else -> {
            // Unsupported config type - show placeholder
            Text(
                text = "Unsupported config type: ${config::class.simpleName}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

/**
 * KMP-compatible value formatting function
 * Replaces String.format() which is JVM-only
 * 
 * Supports common format patterns:
 * - "%.1f" -> 1 decimal place
 * - "%.2f" -> 2 decimal places
 * - "%d%%" -> integer with % suffix
 */
internal fun formatValue(format: String, value: Float): String {
    return when {
        // Float with decimal places: %.1f, %.2f, etc.
        format.matches(Regex("%\\.(\\d+)f")) -> {
            val decimals = format.substringAfter(".").substringBefore("f").toIntOrNull() ?: 1
            val multiplier = pow(10.0, decimals)
            val rounded = kotlin.math.round(value * multiplier) / multiplier
            
            // Manual decimal formatting
            val intPart = rounded.toInt()
            val fracPart = ((rounded - intPart) * multiplier).toInt()
            
            if (decimals == 0) {
                intPart.toString()
            } else {
                val fracStr = fracPart.toString().padStart(decimals, '0')
                "$intPart.$fracStr"
            }
        }
        // Integer with percentage: %d%%
        format == "%d%%" -> "${value.toInt()}%"
        // Integer: %d
        format == "%d" -> value.toInt().toString()
        // Default: just show the value
        else -> value.toString()
    }
}

internal fun pow(base: Double, exponent: Int): Double {
    var result = 1.0
    repeat(exponent) {
        result *= base
    }
    return result
}

