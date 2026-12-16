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
import ireader.i18n.resources.downloading_1
import ireader.i18n.resources.initialize
import ireader.i18n.resources.model
import ireader.i18n.resources.gpt_3_5_turbo
import ireader.i18n.resources.mistral_llama2_gemma
import ireader.i18n.resources.openai_compatible_endpoints
import ireader.i18n.resources.server_url
import ireader.i18n.resources.sign_in_2
import ireader.i18n.resources.supports_openai_groq_vllm_ollama_lm_studio_etc
import ireader.i18n.resources.testing

@Composable
internal fun OllamaConfig(
    ollamaUrl: String,
    ollamaModel: String,
    contextSize: Int = 0,
    paragraphSize: Int = 0,
    onUrlChange: (String) -> Unit,
    onModelChange: (String) -> Unit,
    onContextSizeChange: (Int) -> Unit = {},
    onParagraphSizeChange: (Int) -> Unit = {},
    onTestConnection: () -> Unit,
    testState: TestConnectionState,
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
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // URL Input
            OutlinedTextField(
                value = ollamaUrl,
                onValueChange = onUrlChange,
                label = { Text(localize(Res.string.server_url), maxLines = 1) },
                placeholder = { Text("http://localhost:11434", maxLines = 1) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                textStyle = MaterialTheme.typography.bodyMedium
            )

            // Model Input
            OutlinedTextField(
                value = ollamaModel,
                onValueChange = onModelChange,
                label = { Text(localize(Res.string.model), maxLines = 1) },
                placeholder = { Text(localize(Res.string.mistral_llama2_gemma), maxLines = 1) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium
            )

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

            // Test Connection Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Test Button
                FilledTonalButton(
                    onClick = onTestConnection,
                    enabled = ollamaUrl.isNotBlank() && ollamaModel.isNotBlank() && testState !is TestConnectionState.Testing,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    if (testState is TestConnectionState.Testing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(localize(Res.string.testing), style = MaterialTheme.typography.labelMedium)
                    } else {
                        Icon(
                            imageVector = Icons.Default.NetworkCheck,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(localize(Res.string.test), style = MaterialTheme.typography.labelMedium)
                    }
                }

                // Status indicator
                when (testState) {
                    is TestConnectionState.Success -> {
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
                                text = localizeHelper.localize(Res.string.ok),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    is TestConnectionState.Error -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Error,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = localizeHelper.localize(Res.string.failed),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    else -> {}
                }
            }

            // Error message
            if (testState is TestConnectionState.Error) {
                Text(
                    text = testState.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    maxLines = 2
                )
            }

            // Info
            Text(
                text = localizeHelper.localize(Res.string.install_ollama_from_ollamaai),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun OpenAIConfig(
    baseUrl: String,
    model: String,
    apiKey: String,
    contextSize: Int = 0,
    paragraphSize: Int = 0,
    onBaseUrlChange: (String) -> Unit,
    onModelChange: (String) -> Unit,
    onApiKeyChange: (String) -> Unit,
    onContextSizeChange: (Int) -> Unit = {},
    onParagraphSizeChange: (Int) -> Unit = {},
    onTestConnection: () -> Unit,
    testState: TestConnectionState,
    modifier: Modifier = Modifier
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    var showApiKey by remember { mutableStateOf(false) }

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
                    text = localize(Res.string.openai_compatible_endpoints),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Base URL Input
            OutlinedTextField(
                value = baseUrl,
                onValueChange = onBaseUrlChange,
                label = { Text(localizeHelper.localize(Res.string.openai_api_url), maxLines = 1) },
                placeholder = { Text("https://api.openai.com/v1", maxLines = 1) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium
            )

            // Model Input
            OutlinedTextField(
                value = model,
                onValueChange = onModelChange,
                label = { Text(localizeHelper.localize(Res.string.openai_model), maxLines = 1) },
                placeholder = { Text(localize(Res.string.gpt_3_5_turbo), maxLines = 1) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium
            )

            // API Key Input
            OutlinedTextField(
                value = apiKey,
                onValueChange = onApiKeyChange,
                label = { Text(localizeHelper.localize(Res.string.openai_api_key) + " (Optional for local)", maxLines = 1) },
                placeholder = { Text("sk-...", maxLines = 1) },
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

            // Test Connection Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = localize(Res.string.supports_openai_groq_vllm_ollama_lm_studio_etc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onTestConnection,
                    enabled = testState !is TestConnectionState.Testing
                ) {
                    if (testState is TestConnectionState.Testing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(localizeHelper.localize(Res.string.test))
                    }
                }
            }

            if (testState is TestConnectionState.Success) {
                Text(
                    text = testState.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            } else if (testState is TestConnectionState.Error) {
                Text(
                    text = testState.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
internal fun LibreTranslateInfo(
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
            Text(
                text = localizeHelper.localize(Res.string.libretranslate_no_api_key_required),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun WebViewLoginConfig(
    engineName: String,
    onLoginClick: () -> Unit,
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$engineName WebView",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = localizeHelper.localize(Res.string.sign_in_required),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            
            FilledTonalButton(
                onClick = onLoginClick,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Login,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(modifier = Modifier.width(4.dp))
                Text(localize(Res.string.sign_in_2), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}


@Composable
internal fun GoogleMlKitConfig(
    initState: MlKitInitState,
    initProgress: Int,
    onInitialize: (String, String) -> Unit,
    onResetState: () -> Unit,
    modifier: Modifier = Modifier
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    var sourceLanguage by remember { mutableStateOf("en") }
    var targetLanguage by remember { mutableStateOf("es") }
    var expanded by remember { mutableStateOf(false) }
    
    // All supported languages for Google ML Kit
    val languages = listOf(
        "af" to "Afrikaans",
        "sq" to "Albanian",
        "ar" to "Arabic",
        "be" to "Belarusian",
        "bn" to "Bengali",
        "bg" to "Bulgarian",
        "ca" to "Catalan",
        "zh" to "Chinese",
        "hr" to "Croatian",
        "cs" to "Czech",
        "da" to "Danish",
        "nl" to "Dutch",
        "en" to "English",
        "eo" to "Esperanto",
        "et" to "Estonian",
        "fi" to "Finnish",
        "fr" to "French",
        "gl" to "Galician",
        "ka" to "Georgian",
        "de" to "German",
        "el" to "Greek",
        "gu" to "Gujarati",
        "ht" to "Haitian Creole",
        "he" to "Hebrew",
        "hi" to "Hindi",
        "hu" to "Hungarian",
        "is" to "Icelandic",
        "id" to "Indonesian",
        "ga" to "Irish",
        "it" to "Italian",
        "ja" to "Japanese",
        "kn" to "Kannada",
        "ko" to "Korean",
        "lv" to "Latvian",
        "lt" to "Lithuanian",
        "mk" to "Macedonian",
        "mr" to "Marathi",
        "ms" to "Malay",
        "mt" to "Maltese",
        "no" to "Norwegian",
        "fa" to "Persian",
        "pl" to "Polish",
        "pt" to "Portuguese",
        "ro" to "Romanian",
        "ru" to "Russian",
        "sr" to "Serbian",
        "sk" to "Slovak",
        "sl" to "Slovenian",
        "es" to "Spanish",
        "sw" to "Swahili",
        "sv" to "Swedish",
        "tl" to "Tagalog",
        "ta" to "Tamil",
        "te" to "Telugu",
        "th" to "Thai",
        "tr" to "Turkish",
        "uk" to "Ukrainian",
        "ur" to "Urdu",
        "vi" to "Vietnamese",
        "cy" to "Welsh"
    )
    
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
                    imageVector = Icons.Default.Download,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = localizeHelper.localize(Res.string.download_language_models),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            // Info text
            Text(
                text = localizeHelper.localize(Res.string.google_ml_kit_requires_downloading),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            // Language selection row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Source language dropdown
                LanguageDropdown(
                    label = localizeHelper.localize(Res.string.from),
                    selectedCode = sourceLanguage,
                    languages = languages,
                    onLanguageSelected = { sourceLanguage = it },
                    modifier = Modifier.weight(1f)
                )
                
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )

                
                // Target language dropdown
                LanguageDropdown(
                    label = localizeHelper.localize(Res.string.to),
                    selectedCode = targetLanguage,
                    languages = languages,
                    onLanguageSelected = { targetLanguage = it },
                    modifier = Modifier.weight(1f)
                )
            }
            
            // Initialize button and status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = { onInitialize(sourceLanguage, targetLanguage) },
                    enabled = initState !is MlKitInitState.Initializing && sourceLanguage != targetLanguage,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    if (initState is MlKitInitState.Initializing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(localize(Res.string.downloading_1), style = MaterialTheme.typography.labelMedium)
                    } else {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(localize(Res.string.initialize), style = MaterialTheme.typography.labelMedium)
                    }
                }
                
                // Status indicator
                when (initState) {
                    is MlKitInitState.Success -> {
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
                                text = localizeHelper.localize(Res.string.ready),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    is MlKitInitState.Error -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Error,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = localizeHelper.localize(Res.string.failed),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    else -> {}
                }
            }
            
            // Progress bar during initialization
            if (initState is MlKitInitState.Initializing && initProgress > 0) {
                LinearProgressIndicator(
                    progress = { initProgress / 100f },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            
            // Success/Error message
            when (initState) {
                is MlKitInitState.Success -> {
                    Text(
                        text = initState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 2
                    )
                }
                is MlKitInitState.Error -> {
                    Text(
                        text = initState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        maxLines = 3
                    )
                }
                else -> {}
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LanguageDropdown(
    label: String,
    selectedCode: String,
    languages: List<Pair<String, String>>,
    onLanguageSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedName = remember(languages, selectedCode) { 
        languages.find { it.first == selectedCode }?.second ?: selectedCode 
    }
    
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            readOnly = true,
            label = { Text(label, maxLines = 1) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),



            singleLine = true,
            textStyle = MaterialTheme.typography.bodySmall
        )
        
        PerformanceExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            languages.forEach { (code, name) ->
                DropdownMenuItem(
                    text = { Text(name, style = MaterialTheme.typography.bodySmall) },
                    onClick = {
                        onLanguageSelected(code)
                        expanded = false
                    }
                )
            }
        }
    }
}

