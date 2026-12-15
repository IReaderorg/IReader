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

/**
 * Configuration UI for plugin-based translation engines
 */
@Composable
internal fun PluginEngineConfig(
    pluginEngine: PluginTranslateEngineWrapper,
    translationEnginesManager: TranslationEnginesManager?,
    modifier: Modifier = Modifier
) {
    // Use dynamic config renderer for all plugins
    DynamicPluginConfigRenderer(
        pluginEngine = pluginEngine,
        modifier = modifier
    )
}

/**
 * Ollama plugin configuration
 */
@Composable
private fun OllamaPluginConfig(
    pluginEngine: PluginTranslateEngineWrapper,
    modifier: Modifier = Modifier
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    val plugin = pluginEngine.getPlugin()
    
    // Load saved values from plugin
    var serverUrl by remember { mutableStateOf("http://localhost:11434") }
    var model by remember { mutableStateOf("mistral") }
    
    // Load saved values from plugin on first composition
    LaunchedEffect(pluginEngine) {
        // Get current values from plugin
        val savedUrl = plugin.getConfigValue("server_url") as? String
        val savedModel = plugin.getConfigValue("model") as? String
        
        if (!savedUrl.isNullOrBlank()) {
            serverUrl = savedUrl
        }
        if (!savedModel.isNullOrBlank()) {
            model = savedModel
        }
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Computer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = localizeHelper.localize(Res.string.ollama_configuration),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            // URL Input
            OutlinedTextField(
                value = serverUrl,
                onValueChange = { newUrl ->
                    serverUrl = newUrl
                    // Save to plugin config
                    plugin.onConfigChanged("server_url", newUrl)
                },
                label = { Text("Server URL", maxLines = 1) },
                placeholder = { Text("http://localhost:11434", maxLines = 1) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                textStyle = MaterialTheme.typography.bodyMedium
            )

            // Model Input
            OutlinedTextField(
                value = model,
                onValueChange = { newModel ->
                    model = newModel
                    // Save to plugin config as custom model
                    plugin.onConfigChanged("custom_model", newModel)
                },
                label = { Text("Model", maxLines = 1) },
                placeholder = { Text("mistral, llama2, gemma", maxLines = 1) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium
            )

            // Info
            Text(
                text = localizeHelper.localize(Res.string.install_ollama_from_ollamaai_make),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

/**
 * LibreTranslate plugin info
 */
@Composable
private fun LibreTranslatePluginInfo(
    modifier: Modifier = Modifier
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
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
            Column {
                Text(
                    text = localizeHelper.localize(Res.string.libretranslate_ready_to_use),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = localizeHelper.localize(Res.string.free_and_open_source_no_api_key_required),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * HuggingFace plugin configuration
 */
@Composable
private fun HuggingFacePluginConfig(
    pluginEngine: PluginTranslateEngineWrapper,
    modifier: Modifier = Modifier
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    val pluginPreferences: PluginPreferences = koinInject()
    val plugin = pluginEngine.getPlugin()
    val pluginId = pluginEngine.pluginId
    
    var apiKey by remember { mutableStateOf("") }
    var showApiKey by remember { mutableStateOf(false) }
    var saveSuccess by remember { mutableStateOf(false) }
    
    // Load saved API key from PluginPreferences (persistent storage)
    LaunchedEffect(pluginId) {
        val savedApiKey = pluginPreferences.getPluginApiKey(pluginId).get()
        if (!savedApiKey.isNullOrBlank()) {
            apiKey = savedApiKey
            // Also configure the plugin with the saved key
            plugin.configureApiKey(savedApiKey)
        }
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Key,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = localizeHelper.localize(Res.string.huggingface_configuration),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (saveSuccess) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Saved",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            
            // API Key Input
            OutlinedTextField(
                value = apiKey,
                onValueChange = { newKey ->
                    apiKey = newKey
                },
                label = { Text("API Key", maxLines = 1) },
                placeholder = { Text("hf_...", maxLines = 1) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    Row {
                        if (apiKey.isNotBlank()) {
                            IconButton(onClick = {
                                // Save to persistent storage
                                pluginPreferences.setPluginApiKey(pluginId, apiKey)
                                // Configure the plugin
                                plugin.configureApiKey(apiKey)
                                plugin.onConfigChanged("api_key", apiKey)
                                saveSuccess = true
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Save,
                                    contentDescription = "Save"
                                )
                            }
                        }
                        IconButton(onClick = { showApiKey = !showApiKey }) {
                            Icon(
                                imageVector = if (showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showApiKey) "Hide" else "Show"
                            )
                        }
                    }
                },
                textStyle = MaterialTheme.typography.bodyMedium
            )
            
            // Save button for clarity
            if (apiKey.isNotBlank()) {
                Button(
                    onClick = {
                        pluginPreferences.setPluginApiKey(pluginId, apiKey)
                        plugin.configureApiKey(apiKey)
                        plugin.onConfigChanged("api_key", apiKey)
                        saveSuccess = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save API Key")
                }
            }

            // Info
            Text(
                text = localizeHelper.localize(Res.string.get_your_api_key_from_huggingfacecosettingstokens),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

/**
 * OpenAI plugin configuration
 */
@Composable
private fun OpenAIPluginConfig(
    pluginEngine: PluginTranslateEngineWrapper,
    modifier: Modifier = Modifier
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    val pluginPreferences: PluginPreferences = koinInject()
    val plugin = pluginEngine.getPlugin()
    val pluginId = pluginEngine.pluginId
    
    var apiKey by remember { mutableStateOf("") }
    var showApiKey by remember { mutableStateOf(false) }
    var saveSuccess by remember { mutableStateOf(false) }
    
    // Load saved API key from PluginPreferences (persistent storage)
    LaunchedEffect(pluginId) {
        val savedApiKey = pluginPreferences.getPluginApiKey(pluginId).get()
        if (!savedApiKey.isNullOrBlank()) {
            apiKey = savedApiKey
            plugin.configureApiKey(savedApiKey)
        }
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Key,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = localizeHelper.localize(Res.string.openai_configuration),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (saveSuccess) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Saved",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            
            // API Key Input
            OutlinedTextField(
                value = apiKey,
                onValueChange = { newKey ->
                    apiKey = newKey
                },
                label = { Text("API Key", maxLines = 1) },
                placeholder = { Text("sk-...", maxLines = 1) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    Row {
                        if (apiKey.isNotBlank()) {
                            IconButton(onClick = {
                                pluginPreferences.setPluginApiKey(pluginId, apiKey)
                                plugin.configureApiKey(apiKey)
                                plugin.onConfigChanged("api_key", apiKey)
                                saveSuccess = true
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Save,
                                    contentDescription = "Save"
                                )
                            }
                        }
                        IconButton(onClick = { showApiKey = !showApiKey }) {
                            Icon(
                                imageVector = if (showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showApiKey) "Hide" else "Show"
                            )
                        }
                    }
                },
                textStyle = MaterialTheme.typography.bodyMedium
            )
            
            // Save button
            if (apiKey.isNotBlank()) {
                Button(
                    onClick = {
                        pluginPreferences.setPluginApiKey(pluginId, apiKey)
                        plugin.configureApiKey(apiKey)
                        plugin.onConfigChanged("api_key", apiKey)
                        saveSuccess = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save API Key")
                }
            }

            // Info
            Text(
                text = localizeHelper.localize(Res.string.get_your_api_key_from_platformopenaicomapi_keys),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

/**
 * DeepSeek plugin configuration
 */
@Composable
private fun DeepSeekPluginConfig(
    pluginEngine: PluginTranslateEngineWrapper,
    modifier: Modifier = Modifier
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    val pluginPreferences: PluginPreferences = koinInject()
    val plugin = pluginEngine.getPlugin()
    val pluginId = pluginEngine.pluginId
    
    var apiKey by remember { mutableStateOf("") }
    var showApiKey by remember { mutableStateOf(false) }
    var saveSuccess by remember { mutableStateOf(false) }
    
    // Load saved API key from PluginPreferences (persistent storage)
    LaunchedEffect(pluginId) {
        val savedApiKey = pluginPreferences.getPluginApiKey(pluginId).get()
        if (!savedApiKey.isNullOrBlank()) {
            apiKey = savedApiKey
            plugin.configureApiKey(savedApiKey)
        }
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Key,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = localizeHelper.localize(Res.string.deepseek_configuration),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (saveSuccess) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Saved",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            
            // API Key Input
            OutlinedTextField(
                value = apiKey,
                onValueChange = { newKey ->
                    apiKey = newKey
                },
                label = { Text("API Key", maxLines = 1) },
                placeholder = { Text("sk-...", maxLines = 1) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    Row {
                        if (apiKey.isNotBlank()) {
                            IconButton(onClick = {
                                pluginPreferences.setPluginApiKey(pluginId, apiKey)
                                plugin.configureApiKey(apiKey)
                                plugin.onConfigChanged("api_key", apiKey)
                                saveSuccess = true
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Save,
                                    contentDescription = "Save"
                                )
                            }
                        }
                        IconButton(onClick = { showApiKey = !showApiKey }) {
                            Icon(
                                imageVector = if (showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showApiKey) "Hide" else "Show"
                            )
                        }
                    }
                },
                textStyle = MaterialTheme.typography.bodyMedium
            )
            
            // Save button
            if (apiKey.isNotBlank()) {
                Button(
                    onClick = {
                        pluginPreferences.setPluginApiKey(pluginId, apiKey)
                        plugin.configureApiKey(apiKey)
                        plugin.onConfigChanged("api_key", apiKey)
                        saveSuccess = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save API Key")
                }
            }

            // Info
            Text(
                text = localizeHelper.localize(Res.string.get_your_api_key_from_platformdeepseekcom),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

/**
 * Generic plugin configuration for unknown plugins
 */
@Composable
private fun GenericPluginConfig(
    pluginEngine: PluginTranslateEngineWrapper,
    modifier: Modifier = Modifier
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    val pluginPreferences: PluginPreferences = koinInject()
    val plugin = pluginEngine.getPlugin()
    val pluginId = pluginEngine.pluginId
    val requiresApiKey = pluginEngine.requiresApiKey
    
    var apiKey by remember { mutableStateOf("") }
    var showApiKey by remember { mutableStateOf(false) }
    var saveSuccess by remember { mutableStateOf(false) }
    
    // Load saved API key from PluginPreferences (persistent storage)
    LaunchedEffect(pluginId) {
        if (requiresApiKey) {
            val savedApiKey = pluginPreferences.getPluginApiKey(pluginId).get()
            if (!savedApiKey.isNullOrBlank()) {
                apiKey = savedApiKey
                plugin.configureApiKey(savedApiKey)
            }
        }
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Extension,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = pluginEngine.engineName,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (saveSuccess) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Saved",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            
            // Description from manifest
            Text(
                text = pluginEngine.manifest.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            // API Key Input if required
            if (requiresApiKey) {
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { newKey ->
                        apiKey = newKey
                    },
                    label = { Text("API Key", maxLines = 1) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        Row {
                            if (apiKey.isNotBlank()) {
                                IconButton(onClick = {
                                    pluginPreferences.setPluginApiKey(pluginId, apiKey)
                                    plugin.configureApiKey(apiKey)
                                    plugin.onConfigChanged("api_key", apiKey)
                                    saveSuccess = true
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Save,
                                        contentDescription = "Save"
                                    )
                                }
                            }
                            IconButton(onClick = { showApiKey = !showApiKey }) {
                                Icon(
                                    imageVector = if (showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showApiKey) "Hide" else "Show"
                                )
                            }
                        }
                    },
                    textStyle = MaterialTheme.typography.bodyMedium
                )
                
                // Save button
                if (apiKey.isNotBlank()) {
                    Button(
                        onClick = {
                            pluginPreferences.setPluginApiKey(pluginId, apiKey)
                            plugin.configureApiKey(apiKey)
                            plugin.onConfigChanged("api_key", apiKey)
                            saveSuccess = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save API Key")
                    }
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = localizeHelper.localize(Res.string.no_api_key_required),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

