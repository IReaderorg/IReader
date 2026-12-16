package ireader.presentation.ui.settings.translation_suite

import ireader.presentation.ui.component.animations.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.ArrowBack
import ireader.core.icons.automirrored.filled.ArrowForward
import ireader.core.icons.automirrored.filled.Login
import ireader.core.icons.filled.*
import ireader.core.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import ireader.domain.data.engines.ContentType
import ireader.domain.data.engines.ToneType
import ireader.domain.models.entities.TextReplacement
import ireader.presentation.ui.component.IScaffold
import ireader.presentation.ui.component.components.TitleToolbar
import ireader.presentation.ui.settings.general.MlKitInitState
import ireader.presentation.ui.settings.general.TestConnectionState
import ireader.presentation.ui.settings.translation.ContextSizeSelector
import ireader.presentation.ui.settings.translation.ParagraphChunkSizeSelector
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.add
import ireader.i18n.resources.add_rule
import ireader.i18n.resources.ai_model
import ireader.i18n.resources.cancel
import ireader.i18n.resources.content_type
import ireader.i18n.resources.deepseek_configuration
import ireader.i18n.resources.tone_type
import ireader.i18n.resources.active_translation_engine_configured_and_ready
import ireader.i18n.resources.add_custom_regex_or_plain_text_find_replace_patt
import ireader.i18n.resources.add_glossary_term
import ireader.i18n.resources.add_names_locations_and_special_terms_to_ensure
import ireader.i18n.resources.add_replacement_rule
import ireader.i18n.resources.add_term
import ireader.i18n.resources.api_base_url
import ireader.i18n.resources.auto_translate_next_chapters
import ireader.i18n.resources.auto_translate_novel_titles
import ireader.i18n.resources.automatically_strips_recurring_noise_aggregator
import ireader.i18n.resources.automation
import ireader.i18n.resources.claude_ai_anthropic_configuration
import ireader.i18n.resources.connection_test
import ireader.i18n.resources.custom_replacement_rules
import ireader.i18n.resources.custom_system_prompt_optional
import ireader.i18n.resources.custom_translation_engine
import ireader.i18n.resources.downloads_language_models_directly_onto_the_devi
import ireader.i18n.resources.find_pattern
import ireader.i18n.resources.force_exact_translations_for_names_and_world_bui
import ireader.i18n.resources.glossary_dictionary
import ireader.i18n.resources.google_gemini_configuration
import ireader.i18n.resources.google_ml_kit_offline_translation
import ireader.i18n.resources.gpt_3_5_turbo
import ireader.i18n.resources.login_with_chatgpt_web_session
import ireader.i18n.resources.login_with_deepseek_web_session
import ireader.i18n.resources.maintains_line_breaks_quotes_and_punctuation_cad
import ireader.i18n.resources.model_name
import ireader.i18n.resources.model_name_e_g_claude_3_5_sonnet_20241022_claude
import ireader.i18n.resources.model_name_e_g_llama3_qwen
import ireader.i18n.resources.no_custom_replacement_rules
import ireader.i18n.resources.no_glossary_terms_yet
import ireader.i18n.resources.notes_optional_2
import ireader.i18n.resources.nvidia_nim_configuration
import ireader.i18n.resources.ollama_local_llm_configuration
import ireader.i18n.resources.ollama_server_url
import ireader.i18n.resources.one_click_cleanup_presets
import ireader.i18n.resources.online_free_translation
import ireader.i18n.resources.openai_compatible_configuration
import ireader.i18n.resources.openrouter_configuration
import ireader.i18n.resources.plugin_engine
import ireader.i18n.resources.pre_translate_chapters_in_background_while_readi
import ireader.i18n.resources.preserve_novel_style
import ireader.i18n.resources.ready_to_use_out_of_the_box_with_zero_setup_or_a
import ireader.i18n.resources.regex_plain_text_find_replace_rules
import ireader.i18n.resources.replace_with
import ireader.i18n.resources.search_glossary_terms
import ireader.i18n.resources.source_term_e_g
import ireader.i18n.resources.supports_openai_groq_vllm_ollama_lm_studio_local
import ireader.i18n.resources.target_translation_e_g_xiao_yan
import ireader.i18n.resources.translate_untranslated_novel_names_in_explore_li
import ireader.i18n.resources.translation_context_tone
import ireader.i18n.resources.treat_as_regular_expression_regex

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TranslationSuiteScreen(
    state: TranslationSuiteState,
    onNavigateUp: () -> Unit,
    onSelectEngineId: (Long) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onOpenAIApiKeyChange: (String) -> Unit = {},
    onOpenAIBaseUrlChange: (String) -> Unit = {},
    onOpenAIModelChange: (String) -> Unit = {},
    onDeepSeekApiKeyChange: (String) -> Unit = {},
    onGeminiApiKeyChange: (String) -> Unit = {},
    onGeminiModelChange: (String) -> Unit = {},
    onRefreshGeminiModels: () -> Unit = {},
    onClaudeApiKeyChange: (String) -> Unit = {},
    onClaudeModelChange: (String) -> Unit = {},
    onOpenRouterApiKeyChange: (String) -> Unit = {},
    onOpenRouterModelChange: (String) -> Unit = {},
    onLoadOpenRouterModels: () -> Unit = {},
    onNvidiaApiKeyChange: (String) -> Unit = {},
    onNvidiaModelChange: (String) -> Unit = {},
    onLoadNvidiaModels: () -> Unit = {},
    onOllamaUrlChange: (String) -> Unit = {},
    onOllamaModelChange: (String) -> Unit = {},
    onTestConnection: () -> Unit = {},
    onRequestLocalNetworkPermission: ((onResult: (Boolean) -> Unit) -> Unit)? = null,
    onResetTestConnectionState: () -> Unit = {},
    onInitializeGoogleMlKit: (String, String) -> Unit = { _, _ -> },
    onNavigateToLogin: ((String) -> Unit)? = null,
    // Context & Style
    onContentTypeChange: (ContentType) -> Unit = {},
    onToneTypeChange: (ToneType) -> Unit = {},
    onPreserveStyleChange: (Boolean) -> Unit = {},
    onCustomPromptChange: (String) -> Unit = {},
    onContextSizeChange: (Int) -> Unit = {},
    onParagraphChunkSizeChange: (Int) -> Unit = {},
    onToggleAutoTranslateChapters: (Boolean) -> Unit = {},
    onToggleAutoTranslateNovelNames: (Boolean) -> Unit = {},
    onToggleAutoShareTranslations: (Boolean) -> Unit = {},
    onContributorNameChange: (String) -> Unit = {},
    // Glossary
    onGlossarySearch: (String) -> Unit = {},
    onAddGlossaryTerm: (String, String, String) -> Unit = { _, _, _ -> },
    onDeleteGlossaryTerm: (Long) -> Unit = {},
    onSetShowAddGlossaryDialog: (Boolean) -> Unit = {},
    // Text Cleanup
    onTogglePreset: (String, Boolean) -> Unit = { _, _ -> },
    onSetShowAddRuleDialog: (Boolean) -> Unit = {},
    onAddCustomReplacement: (String, String, Boolean) -> Unit = { _, _, _ -> },
    onDeleteCustomReplacement: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabTitles = listOf("AI Models", "Context & Style", "Glossary", "Text Cleanup")
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.testConnectionState) {
        when (val result = state.testConnectionState) {
            is TestConnectionState.Success -> {
                snackbarHostState.showSnackbar(result.message)
                onResetTestConnectionState()
            }
            is TestConnectionState.Error -> {
                snackbarHostState.showSnackbar(result.message)
                onResetTestConnectionState()
            }
            else -> {}
        }
    }

    IScaffold(
        modifier = modifier,
        topBar = { scrollBehavior ->
            TitleToolbar(
                title = "Translation & Text Suite",
                popBackStack = onNavigateUp,
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.fillMaxWidth()
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 10.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Tab 0: Engines & Models
                if (selectedTab == 0) {
                    item {
                        EngineSelectionHeader(
                            state = state,
                            onSelectEngineId = onSelectEngineId
                        )
                    }

                    item {
                        ActiveEngineDetailCard(
                            state = state,
                            onOpenAIApiKeyChange = onOpenAIApiKeyChange,
                            onOpenAIBaseUrlChange = onOpenAIBaseUrlChange,
                            onOpenAIModelChange = onOpenAIModelChange,
                            onDeepSeekApiKeyChange = onDeepSeekApiKeyChange,
                            onGeminiApiKeyChange = onGeminiApiKeyChange,
                            onGeminiModelChange = onGeminiModelChange,
                            onRefreshGeminiModels = onRefreshGeminiModels,
                            onClaudeApiKeyChange = onClaudeApiKeyChange,
                            onClaudeModelChange = onClaudeModelChange,
                            onOpenRouterApiKeyChange = onOpenRouterApiKeyChange,
                            onOpenRouterModelChange = onOpenRouterModelChange,
                            onLoadOpenRouterModels = onLoadOpenRouterModels,
                            onNvidiaApiKeyChange = onNvidiaApiKeyChange,
                            onNvidiaModelChange = onNvidiaModelChange,
                            onLoadNvidiaModels = onLoadNvidiaModels,
                            onOllamaUrlChange = onOllamaUrlChange,
                            onOllamaModelChange = onOllamaModelChange,
                            onContextSizeChange = onContextSizeChange,
                            onParagraphChunkSizeChange = onParagraphChunkSizeChange,
                            onTestConnection = onTestConnection,
                            onInitializeGoogleMlKit = onInitializeGoogleMlKit,
                            onNavigateToLogin = onNavigateToLogin,
                            onRequestLocalNetworkPermission = onRequestLocalNetworkPermission
                        )
                    }
                }

                // Tab 1: Context & Style
                if (selectedTab == 1) {
                    item {
                        ContextAndStyleSection(
                            state = state,
                            onContentTypeChange = onContentTypeChange,
                            onToneTypeChange = onToneTypeChange,
                            onPreserveStyleChange = onPreserveStyleChange,
                            onCustomPromptChange = onCustomPromptChange,
                            onContextSizeChange = onContextSizeChange,
                            onParagraphChunkSizeChange = onParagraphChunkSizeChange,
                            onToggleAutoTranslateChapters = onToggleAutoTranslateChapters,
                            onToggleAutoTranslateNovelNames = onToggleAutoTranslateNovelNames,
                            onToggleAutoShareTranslations = onToggleAutoShareTranslations,
                            onContributorNameChange = onContributorNameChange
                        )
                    }
                }

                // Tab 2: Glossary Dictionary
                if (selectedTab == 2) {
                    item {
                        GlossaryHeaderSection(
                            searchQuery = state.glossarySearchQuery,
                            onSearchChange = onGlossarySearch,
                            onAddClick = { onSetShowAddGlossaryDialog(true) }
                        )
                    }

                    val filteredTerms = if (state.glossarySearchQuery.isBlank()) {
                        state.glossaryTerms
                    } else {
                        state.glossaryTerms.filter {
                            it.sourceTerm.contains(state.glossarySearchQuery, ignoreCase = true) ||
                            it.targetTerm.contains(state.glossarySearchQuery, ignoreCase = true)
                        }
                    }

                    if (filteredTerms.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Translate,
                                        contentDescription = null,
                                        modifier = Modifier.size(36.dp),
                                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        localize(Res.string.no_glossary_terms_yet),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        localize(Res.string.add_names_locations_and_special_terms_to_ensure),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredTerms, key = { it.id }) { term ->
                            GlossaryTermCard(
                                term = term,
                                onDelete = { onDeleteGlossaryTerm(term.id) }
                            )
                        }
                    }
                }

            // Tab 3: Text Cleanup & Rules
            if (selectedTab == 3) {
                item {
                    TextCleanupPresetsSection(
                        presets = state.activePresets,
                        onTogglePreset = onTogglePreset
                    )
                }

                item {
                    CustomReplacementRulesHeader(
                        onAddRuleClick = { onSetShowAddRuleDialog(true) }
                    )
                }

                if (state.textReplacements.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Rule,
                                    contentDescription = null,
                                    modifier = Modifier.size(40.dp),
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    localize(Res.string.no_custom_replacement_rules),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    localize(Res.string.add_custom_regex_or_plain_text_find_replace_patt),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(state.textReplacements, key = { it.id }) { rule ->
                        CustomReplacementRuleCard(
                            rule = rule,
                            onDelete = { onDeleteCustomReplacement(rule.id) }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
        }

        // Add Glossary Dialog
        if (state.showAddGlossaryDialog) {
            AddGlossaryDialog(
                onDismiss = { onSetShowAddGlossaryDialog(false) },
                onConfirm = { src, tgt, notes -> onAddGlossaryTerm(src, tgt, notes) }
            )
        }

        // Add Replacement Rule Dialog
        if (state.showAddRuleDialog) {
            AddReplacementRuleDialog(
                onDismiss = { onSetShowAddRuleDialog(false) },
                onConfirm = { find, replace, isRegex -> onAddCustomReplacement(find, replace, isRegex) }
            )
        }
    }
}

@Composable
private fun EngineSelectionHeader(
    state: TranslationSuiteState,
    onSelectEngineId: (Long) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                text = localize(Res.string.ai_model),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            val defaultEngineNames = listOf(
                11L to "Google Translate (Free)",
                8L to "Gemini AI",
                3L to "DeepSeek AI",
                2L to "OpenAI (ChatGPT)",
                13L to "Claude AI",
                9L to "OpenRouter AI",
                10L to "NVIDIA NIM",
                5L to "Ollama (Local LLM)",
                0L to "Google ML Kit (Offline)"
            )

            val engines = if (state.availableEngines.isNotEmpty()) {
                state.availableEngines.map { it.id to it.engineName }
            } else {
                defaultEngineNames
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(engines) { (id, name) ->
                    val isSelected = state.selectedEngineId == id
                    val isPluginEngine = id !in listOf(0L, 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L)
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectEngineId(id) },
                        label = { Text(name, maxLines = 1) },
                        leadingIcon = if (isPluginEngine) {
                            {
                                Icon(
                                    imageVector = Icons.Default.Extension,
                                    contentDescription = "Plugin Engine",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        } else null
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveEngineDetailCard(
    state: TranslationSuiteState,
    onOpenAIApiKeyChange: (String) -> Unit,
    onOpenAIBaseUrlChange: (String) -> Unit,
    onOpenAIModelChange: (String) -> Unit,
    onDeepSeekApiKeyChange: (String) -> Unit,
    onGeminiApiKeyChange: (String) -> Unit,
    onGeminiModelChange: (String) -> Unit,
    onRefreshGeminiModels: () -> Unit,
    onClaudeApiKeyChange: (String) -> Unit,
    onClaudeModelChange: (String) -> Unit,
    onOpenRouterApiKeyChange: (String) -> Unit,
    onOpenRouterModelChange: (String) -> Unit,
    onLoadOpenRouterModels: () -> Unit,
    onNvidiaApiKeyChange: (String) -> Unit,
    onNvidiaModelChange: (String) -> Unit,
    onLoadNvidiaModels: () -> Unit,
    onOllamaUrlChange: (String) -> Unit,
    onOllamaModelChange: (String) -> Unit,
    onContextSizeChange: (Int) -> Unit = {},
    onParagraphChunkSizeChange: (Int) -> Unit = {},
    onTestConnection: () -> Unit,
    onInitializeGoogleMlKit: (String, String) -> Unit,
    onNavigateToLogin: ((String) -> Unit)?,
    onRequestLocalNetworkPermission: ((onResult: (Boolean) -> Unit) -> Unit)? = null
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (state.selectedEngineId) {
                13L -> {
                    // Claude AI (Anthropic)
                    Text(
                        localize(Res.string.claude_ai_anthropic_configuration),
                        style = MaterialTheme.typography.titleSmall)
                    ApiKeyField(
                        value = state.claudeApiKey,
                        onValueChange = onClaudeApiKeyChange,
                        label = "Anthropic API Key (sk-ant-...)"
                    )
                    OutlinedTextField(
                        value = if (state.claudeModel.isNotBlank()) state.claudeModel else "claude-3-5-sonnet-20241022",
                        onValueChange = onClaudeModelChange,
                        label = { Text(localize(Res.string.model_name_e_g_claude_3_5_sonnet_20241022_claude)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                8L -> {
                    // Gemini AI
                    Text(localize(Res.string.google_gemini_configuration), style = MaterialTheme.typography.titleSmall)
                    ApiKeyField(
                        value = state.geminiApiKey,
                        onValueChange = onGeminiApiKeyChange,
                        label = "Gemini API Key"
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = if (state.geminiModel.isNotBlank()) state.geminiModel else "gemini-2.0-flash",
                            onValueChange = onGeminiModelChange,
                            label = { Text(localize(Res.string.model_name)) },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = onRefreshGeminiModels) {
                            Icon(Icons.Default.Refresh, contentDescription = "Fetch Models")
                        }
                    }
                }
                3L -> {
                    // DeepSeek
                    Text(localize(Res.string.deepseek_configuration), style = MaterialTheme.typography.titleSmall)
                    ApiKeyField(
                        value = state.deepSeekApiKey,
                        onValueChange = onDeepSeekApiKeyChange,
                        label = "DeepSeek API Key"
                    )
                    onNavigateToLogin?.let { onLogin ->
                        OutlinedButton(onClick = { onLogin("deepseek") }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(localize(Res.string.login_with_deepseek_web_session))
                        }
                    }
                }
                2L -> {
                    // OpenAI
                    Text(
                        localize(Res.string.openai_compatible_configuration),
                        style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(
                        value = state.openAIBaseUrl,
                        onValueChange = onOpenAIBaseUrlChange,
                        label = { Text(localize(Res.string.api_base_url)) },
                        placeholder = { Text("https://api.openai.com/v1") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = state.openAIModel,
                        onValueChange = onOpenAIModelChange,
                        label = { Text(localize(Res.string.model_name)) },
                        placeholder = { Text(localize(Res.string.gpt_3_5_turbo)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    ApiKeyField(
                        value = state.openAIApiKey,
                        onValueChange = onOpenAIApiKeyChange,
                        label = "OpenAI API Key (Optional for local)"
                    )
                    Text(
                        text = localize(Res.string.supports_openai_groq_vllm_ollama_lm_studio_local),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    onNavigateToLogin?.let { onLogin ->
                        OutlinedButton(onClick = { onLogin("chatgpt") }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(localize(Res.string.login_with_chatgpt_web_session))
                        }
                    }
                }
                9L -> {
                    // OpenRouter
                    Text(localize(Res.string.openrouter_configuration), style = MaterialTheme.typography.titleSmall)
                    ApiKeyField(
                        value = state.openRouterApiKey,
                        onValueChange = onOpenRouterApiKeyChange,
                        label = "OpenRouter API Key"
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = if (state.openRouterModel.isNotBlank()) state.openRouterModel else "google/gemini-2.0-flash-exp:free",
                            onValueChange = onOpenRouterModelChange,
                            label = { Text(localize(Res.string.model_name)) },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = onLoadOpenRouterModels) {
                            Icon(Icons.Default.Refresh, contentDescription = "Fetch Models")
                        }
                    }
                }
                10L -> {
                    // NVIDIA NIM
                    Text(localize(Res.string.nvidia_nim_configuration), style = MaterialTheme.typography.titleSmall)
                    ApiKeyField(
                        value = state.nvidiaApiKey,
                        onValueChange = onNvidiaApiKeyChange,
                        label = "NVIDIA API Key"
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = if (state.nvidiaModel.isNotBlank()) state.nvidiaModel else "meta/llama-3.1-70b-instruct",
                            onValueChange = onNvidiaModelChange,
                            label = { Text(localize(Res.string.model_name)) },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = onLoadNvidiaModels) {
                            Icon(Icons.Default.Refresh, contentDescription = "Fetch Models")
                        }
                    }
                }
                5L -> {
                    // Ollama
                    Text(
                        localize(Res.string.ollama_local_llm_configuration),
                        style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(
                        value = state.ollamaUrl,
                        onValueChange = onOllamaUrlChange,
                        label = { Text(localize(Res.string.ollama_server_url)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = state.ollamaModel,
                        onValueChange = onOllamaModelChange,
                        label = { Text(localize(Res.string.model_name_e_g_llama3_qwen)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                0L -> {
                    // Google ML Kit
                    Text(
                        localize(Res.string.google_ml_kit_offline_translation),
                        style = MaterialTheme.typography.titleSmall)
                    Text(
                        localize(Res.string.downloads_language_models_directly_onto_the_devi),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(
                        onClick = { onInitializeGoogleMlKit("en", "es") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (state.mlKitInitState is MlKitInitState.Initializing) "Downloading (${state.mlKitInitProgress}%)..." else "Download Offline Language Pack")
                    }
                }
                11L -> {
                    // Google Translate Free / Default
                    Text(localize(Res.string.online_free_translation), style = MaterialTheme.typography.titleSmall)
                    Text(
                        localize(Res.string.ready_to_use_out_of_the_box_with_zero_setup_or_a),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                else -> {
                    val pluginEngine = state.availableEngines.find { it.id == state.selectedEngineId }
                    if (pluginEngine != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Extension, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text(pluginEngine.engineName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = localize(Res.string.plugin_engine),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Translation engine provided by an installed plugin. Supports ${pluginEngine.supportedLanguages.size} language pair(s).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    } else {
                        Text(
                            localize(Res.string.custom_translation_engine), style = MaterialTheme.typography.titleSmall)
                        Text(
                            localize(Res.string.active_translation_engine_configured_and_ready),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (state.selectedEngineId in listOf(2L, 3L, 5L, 8L, 9L, 10L, 13L)) {
                ContextSizeSelector(
                    contextSize = state.translationContextSize,
                    onContextSizeChange = onContextSizeChange
                )
                ParagraphChunkSizeSelector(
                    paragraphSize = state.translationParagraphChunkSize,
                    onParagraphSizeChange = onParagraphChunkSizeChange
                )
            }

            HorizontalDivider()

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = localize(Res.string.connection_test),
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(onClick = {
                    // Android 17+ needs ACCESS_LOCAL_NETWORK for LAN endpoints
                    // (issue #295). Request first, then run the test regardless so
                    // denial degrades to the existing error message.
                    if (onRequestLocalNetworkPermission != null) {
                        onRequestLocalNetworkPermission { onTestConnection() }
                    } else {
                        onTestConnection()
                    }
                }) {
                    Icon(Icons.Default.NetworkCheck, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (state.testConnectionState is TestConnectionState.Testing) "Testing..." else "Test Connection")
                }
            }
        }
    }
}

@Composable
private fun ApiKeyField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String
) {
    var passwordVisible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                Icon(
                    imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                    contentDescription = if (passwordVisible) "Hide API key" else "Show API key"
                )
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ContextAndStyleSection(
    state: TranslationSuiteState,
    onContentTypeChange: (ContentType) -> Unit,
    onToneTypeChange: (ToneType) -> Unit,
    onPreserveStyleChange: (Boolean) -> Unit,
    onCustomPromptChange: (String) -> Unit,
    onContextSizeChange: (Int) -> Unit = {},
    onParagraphChunkSizeChange: (Int) -> Unit = {},
    onToggleAutoTranslateChapters: (Boolean) -> Unit,
    onToggleAutoTranslateNovelNames: (Boolean) -> Unit,
    onToggleAutoShareTranslations: (Boolean) -> Unit,
    onContributorNameChange: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(
                localize(Res.string.translation_context_tone),
                style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

            // Content Type
            Text(localize(Res.string.content_type), style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    ContentType.GENERAL to "General",
                    ContentType.LITERARY to "Literary",
                    ContentType.CREATIVE to "Creative",
                    ContentType.CONVERSATION to "Dialogue"
                ).forEach { (type, label) ->
                    FilterChip(
                        selected = state.contentType == type,
                        onClick = { onContentTypeChange(type) },
                        label = { Text(label) }
                    )
                }
            }

            // Tone
            Text(localize(Res.string.tone_type), style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    ToneType.NEUTRAL to "Neutral",
                    ToneType.FORMAL to "Formal",
                    ToneType.CASUAL to "Casual",
                    ToneType.HUMOROUS to "Humorous"
                ).forEach { (tone, label) ->
                    FilterChip(
                        selected = state.toneType == tone,
                        onClick = { onToneTypeChange(tone) },
                        label = { Text(label) }
                    )
                }
            }

            // Preserve Style
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(localize(Res.string.preserve_novel_style), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        localize(Res.string.maintains_line_breaks_quotes_and_punctuation_cad),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = state.preserveStyle, onCheckedChange = onPreserveStyleChange)
            }

            // Custom Prompt
            OutlinedTextField(
                value = state.customPrompt,
                onValueChange = onCustomPromptChange,
                label = { Text(localize(Res.string.custom_system_prompt_optional)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            // Context Size
            ContextSizeSelector(
                contextSize = state.translationContextSize,
                onContextSizeChange = onContextSizeChange
            )

            // Paragraph Chunk Size
            ParagraphChunkSizeSelector(
                paragraphSize = state.translationParagraphChunkSize,
                onParagraphSizeChange = onParagraphChunkSizeChange
            )

            HorizontalDivider()

            // Automation
            Text(localize(Res.string.automation), style = MaterialTheme.typography.titleSmall)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(localize(Res.string.auto_translate_novel_titles), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        localize(Res.string.translate_untranslated_novel_names_in_explore_li),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = state.autoTranslateNovelNames, onCheckedChange = onToggleAutoTranslateNovelNames)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(localize(Res.string.auto_translate_next_chapters), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        localize(Res.string.pre_translate_chapters_in_background_while_readi),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = state.autoTranslateChapters, onCheckedChange = onToggleAutoTranslateChapters)
            }
        }
    }
}

@Composable
private fun GlossaryHeaderSection(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(localize(Res.string.glossary_dictionary), style = MaterialTheme.typography.titleMedium)
                Text(
                    localize(Res.string.force_exact_translations_for_names_and_world_bui),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FilledTonalButton(
                onClick = onAddClick,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(localize(Res.string.add_term))
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text(localize(Res.string.search_glossary_terms)) },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }
}

@Composable
private fun GlossaryTermCard(
    term: GlossaryTermItem,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(term.sourceTerm, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.padding(horizontal = 6.dp).size(14.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(term.targetTerm, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                if (term.notes.isNotBlank()) {
                    Text(term.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun TextCleanupPresetsSection(
    presets: List<TextCleanupPreset>,
    onTogglePreset: (String, Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                localize(Res.string.one_click_cleanup_presets),
                style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(
                localize(Res.string.automatically_strips_recurring_noise_aggregator),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            presets.forEach { preset ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(preset.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(preset.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = preset.isEnabled, onCheckedChange = { onTogglePreset(preset.id, it) })
                }
            }
        }
    }
}

@Composable
private fun CustomReplacementRulesHeader(
    onAddRuleClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(localize(Res.string.custom_replacement_rules), style = MaterialTheme.typography.titleMedium)
            Text(
                localize(Res.string.regex_plain_text_find_replace_rules),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Button(onClick = onAddRuleClick) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(localize(Res.string.add_rule))
        }
    }
}

@Composable
private fun CustomReplacementRuleCard(
    rule: TextReplacement,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(rule.findText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text("➔ \"${rule.replaceText}\"", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun AddGlossaryDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var source by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(localize(Res.string.add_glossary_term)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = source,
                    onValueChange = { source = it },
                    label = { Text(localize(Res.string.source_term_e_g)) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it },
                    label = { Text(localize(Res.string.target_translation_e_g_xiao_yan)) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(localize(Res.string.notes_optional_2)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (source.isNotBlank() && target.isNotBlank()) {
                        onConfirm(source, target, notes)
                    }
                },
                enabled = source.isNotBlank() && target.isNotBlank()
            ) {
                Text(localize(Res.string.add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(localize(Res.string.cancel)) }
        }
    )
}

@Composable
private fun AddReplacementRuleDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Boolean) -> Unit
) {
    var findText by remember { mutableStateOf("") }
    var replaceText by remember { mutableStateOf("") }
    var isRegex by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(localize(Res.string.add_replacement_rule)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = findText,
                    onValueChange = { findText = it },
                    label = { Text(localize(Res.string.find_pattern)) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = replaceText,
                    onValueChange = { replaceText = it },
                    label = { Text(localize(Res.string.replace_with)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isRegex, onCheckedChange = { isRegex = it })
                    Text(localize(Res.string.treat_as_regular_expression_regex))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (findText.isNotBlank()) {
                        onConfirm(findText, replaceText, isRegex)
                    }
                },
                enabled = findText.isNotBlank()
            ) {
                Text(localize(Res.string.add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(localize(Res.string.cancel)) }
        }
    )
}


