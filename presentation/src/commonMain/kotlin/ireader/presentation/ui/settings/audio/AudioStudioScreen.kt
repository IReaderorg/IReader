package ireader.presentation.ui.settings.audio
import ireader.presentation.ui.component.components.IReaderSlider

import ireader.presentation.ui.component.animations.AnimatedVisibility
import ireader.presentation.ui.component.animations.animateColorAsState
import ireader.presentation.ui.component.animations.fadeIn
import ireader.presentation.ui.component.animations.fadeOut
import ireader.presentation.ui.component.animations.slideInVertically
import ireader.presentation.ui.component.animations.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.ArrowBack
import ireader.core.icons.automirrored.outlined.VolumeMute
import ireader.core.icons.automirrored.outlined.VolumeUp
import ireader.core.icons.filled.Add
import ireader.core.icons.filled.Cloud
import ireader.core.icons.filled.Info
import ireader.core.icons.filled.PlayArrow
import ireader.core.icons.filled.Psychology
import ireader.core.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ireader.domain.models.tts.PiperVoice
import ireader.domain.services.platform.PlatformType
import ireader.domain.services.tts_service.GradioTTSConfig
import ireader.domain.services.tts_service.local.LocalTTSApiFormat
import ireader.domain.services.tts_service.local.LocalTTSHealthResponse
import ireader.domain.services.tts_service.local.LocalTTSVoice
import ireader.i18n.resources.*
import ireader.i18n.resources.Res
import ireader.presentation.ui.component.IScaffold
import ireader.presentation.ui.component.components.TitleToolbar
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.home.tts.PiperVoiceSelectionContent
import ireader.presentation.ui.settings.components.GradioConfigEditDialog
import ireader.presentation.ui.settings.components.GradioTTSSection
import ireader.presentation.ui.settings.components.TTSMergeAndCacheSection
import ireader.presentation.ui.settings.viewmodels.TestResult
import ireader.i18n.localize

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioStudioScreen(
    state: AudioStudioState,
    onNavigateUp: () -> Unit,
    onSelectEngine: (AudioEngineType) -> Unit,
    onSpeechRateChange: (Float) -> Unit,
    onSpeechPitchChange: (Float) -> Unit,
    onVoiceChange: (String) -> Unit,
    onToggleAutoNext: (Boolean) -> Unit,
    onToggleAutoScroll: (Boolean) -> Unit,
    onToggleSkipBlankLines: (Boolean) -> Unit,
    onSleepTimerChange: (Int) -> Unit,
    onTogglePlaySample: () -> Unit,
    onResetRateAndPitch: () -> Unit,
    // Cloud Callbacks
    onSelectCloudConfig: (String) -> Unit = {},
    onTestCloudConfig: (String) -> Unit = {},
    onOpenEditCloudDialog: (GradioTTSConfig?) -> Unit = {},
    onDismissEditCloudDialog: () -> Unit = {},
    onSaveCloudConfig: (GradioTTSConfig) -> Unit = {},
    onDeleteCloudConfig: (String) -> Unit = {},
    onClearCloudTestResult: () -> Unit = {},
    // Local Server Callbacks
    onLocalServerUrlChange: (String) -> Unit = {},
    onLocalServerVoiceChange: (String) -> Unit = {},
    onLocalServerApiFormatChange: (LocalTTSApiFormat) -> Unit = {},
    onLocalServerApiKeyChange: (String) -> Unit = {},
    onTestLocalServer: () -> Unit = {},
    onFetchLocalVoices: () -> Unit = {},
    onClearLocalServerError: () -> Unit = {},
    // Piper Callbacks (Desktop)
    onFilterPiperLanguage: (String?) -> Unit = {},
    onSelectPiperVoice: (PiperVoice) -> Unit = {},
    onDownloadPiperVoice: (PiperVoice) -> Unit = {},
    onDeletePiperVoice: (PiperVoice) -> Unit = {},
    onRefreshPiperVoices: () -> Unit = {},
    // Caching Callbacks
    onMergeWordsRemoteChange: (Int) -> Unit = {},
    onMergeWordsNativeChange: (Int) -> Unit = {},
    onChapterCacheEnabledChange: (Boolean) -> Unit = {},
    onChapterCacheDaysChange: (Int) -> Unit = {},
    onClearChapterCache: () -> Unit = {},
    onNavigateToFeatureStore: () -> Unit = {},
    onAutoDetectCloudSpace: ((String, String?, (Result<GradioTTSConfig>) -> Unit) -> Unit)? = null,
    onTestCustomCloudConfig: ((GradioTTSConfig, (Result<ByteArray>) -> Unit) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabTitles = listOf("Voices & Engines", "Cloud Models", "Playback & Cache", "Highlighting")
    val snackbarHostState = remember { SnackbarHostState() }
    var showPiperCatalogDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.cloudTestResult) {
        when (val result = state.cloudTestResult) {
            is TestResult.Success -> {
                snackbarHostState.showSnackbar("Cloud TTS connection successful!")
                onClearCloudTestResult()
            }
            is TestResult.Error -> {
                snackbarHostState.showSnackbar("Cloud TTS Error: ${result.message}")
                onClearCloudTestResult()
            }
            null -> {}
        }
    }

    IScaffold(
        modifier = modifier,
        topBar = { scrollBehavior ->
            TitleToolbar(
                title = "Audio & Voice Studio",
                popBackStack = onNavigateUp,
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // 1. Interactive Voice Test Bench Card
            item {
                VoiceTestBenchCard(
                    state = state,
                    onTogglePlaySample = onTogglePlaySample
                )
            }

            // 2. Tab Navigation
            item {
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
            }

            // Tab Content
            when (selectedTab) {
                0 -> {
                    // Tab 0: Engines & Voices
                    item {
                        EngineSelectionSection(
                            state = state,
                            onSelectEngine = onSelectEngine
                        )
                    }

                    // Engine-specific options
                    when (state.selectedEngine) {
                        AudioEngineType.GRADIO_AI -> {
                            item {
                                CloudVoiceSelectionCard(
                                    state = state,
                                    onSelectCloudConfig = onSelectCloudConfig,
                                    onOpenCloudManager = { selectedTab = 1 }
                                )
                            }
                        }
                        AudioEngineType.PIPER_NEURAL -> {
                            if (state.platformType == PlatformType.DESKTOP) {
                                item {
                                    DesktopPiperSelectionCard(
                                        state = state,
                                        onOpenCatalog = { showPiperCatalogDialog = true },
                                        onSelectPiperVoice = onSelectPiperVoice
                                    )
                                }
                            }
                        }
                        AudioEngineType.DEVICE_TTS -> {
                            if (state.platformType == PlatformType.ANDROID) {
                                item {
                                    AndroidSherpaRecommendationCard()
                                }
                            }
                        }
                        AudioEngineType.KOKORO_NEURAL -> {
                            item {
                                KokoroNeuralCard()
                            }
                        }
                        AudioEngineType.LOCAL_SERVER -> {
                            item {
                                LocalServerTTSCard(
                                    state = state,
                                    onUrlChange = onLocalServerUrlChange,
                                    onVoiceChange = onLocalServerVoiceChange,
                                    onApiFormatChange = onLocalServerApiFormatChange,
                                    onApiKeyChange = onLocalServerApiKeyChange,
                                    onTestConnection = onTestLocalServer,
                                    onFetchVoices = onFetchLocalVoices,
                                    onClearError = onClearLocalServerError
                                )
                            }
                        }
                    }

                    item {
                        VoiceAndSpeedSection(
                            state = state,
                            onSpeechRateChange = onSpeechRateChange,
                            onSpeechPitchChange = onSpeechPitchChange,
                            onVoiceChange = onVoiceChange,
                            onResetRateAndPitch = onResetRateAndPitch
                        )
                    }
                }
                1 -> {
                    // Tab 1: Cloud Models (Gradio Manager & Feature Store Plugins)
                    item {
                        FeatureStoreTTSPluginsCard(
                            plugins = state.installedTTSPlugins,
                            onOpenFeatureStore = onNavigateToFeatureStore
                        )
                    }
                    item {
                        GradioTTSSection(
                            useGradioTTS = state.selectedEngine == AudioEngineType.GRADIO_AI,
                            onUseGradioTTSChange = { enabled ->
                                onSelectEngine(if (enabled) AudioEngineType.GRADIO_AI else {
                                    if (state.platformType == PlatformType.DESKTOP) AudioEngineType.PIPER_NEURAL else AudioEngineType.DEVICE_TTS
                                })
                            },
                            configs = state.cloudConfigs,
                            activeConfigId = state.activeCloudConfigId,
                            onSelectConfig = onSelectCloudConfig,
                            onTestConfig = onTestCloudConfig,
                            onEditConfig = onOpenEditCloudDialog,
                            onDeleteConfig = onDeleteCloudConfig,
                            onAddCustomConfig = { onOpenEditCloudDialog(null) },
                            globalSpeed = state.speechRate,
                            onGlobalSpeedChange = onSpeechRateChange,
                            isTesting = state.isTestingCloudConfig,
                            testingConfigId = state.activeCloudConfigId
                        )
                    }
                }
                2 -> {
                    // Tab 2: Playback & Cache
                    item {
                        PlaybackControlsSection(
                            state = state,
                            onToggleAutoNext = onToggleAutoNext,
                            onToggleAutoScroll = onToggleAutoScroll,
                            onToggleSkipBlankLines = onToggleSkipBlankLines,
                            onSleepTimerChange = onSleepTimerChange
                        )
                    }

                    item {
                        TTSMergeAndCacheSection(
                            mergeWordsRemote = state.mergeWordsRemote,
                            onMergeWordsRemoteChange = onMergeWordsRemoteChange,
                            mergeWordsNative = state.mergeWordsNative,
                            onMergeWordsNativeChange = onMergeWordsNativeChange,
                            chapterCacheEnabled = state.chapterCacheEnabled,
                            onChapterCacheEnabledChange = onChapterCacheEnabledChange,
                            chapterCacheDays = state.chapterCacheDays,
                            onChapterCacheDaysChange = onChapterCacheDaysChange,
                            cacheEntryCount = state.cacheEntryCount,
                            cacheSizeMB = state.cacheSizeMB,
                            onClearCache = onClearChapterCache
                        )
                    }
                }
                3 -> {
                    // Tab 3: Highlighting & Visuals
                    item {
                        HighlightingPreviewSection(state = state)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }

    // Custom Cloud TTS Engine Studio Screen / Overlay
    AnimatedVisibility(
        visible = state.isEditCloudDialogOpen && state.editingCloudConfig != null,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
    ) {
        state.editingCloudConfig?.let { config ->
            CustomTTSEngineScreen(
                config = config,
                onDismiss = onDismissEditCloudDialog,
                onSave = onSaveCloudConfig,
                onAutoDetect = onAutoDetectCloudSpace,
                onTestCustomConfig = onTestCustomCloudConfig
            )
        }
    }

    // Piper Catalog Dialog (Desktop)
    if (showPiperCatalogDialog) {
        AlertDialog(
            onDismissRequest = { showPiperCatalogDialog = false },
            title = { Text(localize(Res.string.piper_neural_voice_catalog)) },
            text = {
                Box(modifier = Modifier.fillMaxWidth().height(450.dp)) {
                    PiperVoiceSelectionContent(
                        voices = state.piperVoices,
                        selectedVoiceId = state.piperVoices.find { it.name == state.selectedVoiceName }?.id,
                        isLoading = false,
                        isRefreshing = state.isRefreshingPiperVoices,
                        refreshError = state.piperErrorMessage,
                        downloadingVoiceId = state.downloadingPiperVoiceId,
                        downloadProgress = state.piperDownloadProgress,
                        filterLanguage = state.selectedPiperLanguage,
                        availableLanguages = state.availablePiperLanguages,
                        onVoiceSelect = { voice ->
                            onSelectPiperVoice(voice)
                            showPiperCatalogDialog = false
                        },
                        onVoiceDownload = onDownloadPiperVoice,
                        onRefresh = onRefreshPiperVoices,
                        onFilterLanguageChange = onFilterPiperLanguage,
                        onDismissError = {},
                        onVoiceDelete = onDeletePiperVoice
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showPiperCatalogDialog = false }) {
                    Text(localize(Res.string.done))
                }
            }
        )
    }
}

@Composable
private fun VoiceTestBenchCard(
    state: AudioStudioState,
    onTogglePlaySample: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (state.isPlayingSample) Icons.AutoMirrored.Outlined.VolumeUp else Icons.AutoMirrored.Outlined.VolumeMute,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = localize(Res.string.voice_test_bench),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = when (state.selectedEngine) {
                            AudioEngineType.DEVICE_TTS -> "Device TTS"
                            AudioEngineType.PIPER_NEURAL -> "Neural (Piper)"
                            AudioEngineType.KOKORO_NEURAL -> "Neural (Kokoro)"
                            AudioEngineType.GRADIO_AI -> "Cloud AI"
                            AudioEngineType.LOCAL_SERVER -> "Local Server"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "\"${state.sampleText}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Speed: ${((state.speechRate * 10).toInt() / 10f)}x | Pitch: ${((state.speechPitch * 10).toInt() / 10f)}x",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )

                Button(
                    onClick = onTogglePlaySample,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.isPlayingSample) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = if (state.isPlayingSample) Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (state.isPlayingSample) "Stop" else "Test Voice")
                }
            }
        }
    }
}

@Composable
private fun EngineSelectionSection(
    state: AudioStudioState,
    onSelectEngine: (AudioEngineType) -> Unit
) {
    Text(
        text = localize(Res.string.synthesis_engine),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary
    )

    Spacer(modifier = Modifier.height(8.dp))

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(state.availableEngines) { engine ->
            val isSelected = state.selectedEngine == engine
            FilterChip(
                selected = isSelected,
                onClick = { onSelectEngine(engine) },
                label = {
                    Text(
                        when (engine) {
                            AudioEngineType.DEVICE_TTS -> "Device TTS"
                            AudioEngineType.PIPER_NEURAL -> "Piper Neural"
                            AudioEngineType.KOKORO_NEURAL -> "Kokoro Neural"
                            AudioEngineType.GRADIO_AI -> "Cloud AI"
                            AudioEngineType.LOCAL_SERVER -> "Local Server"
                        }
                    )
                },
                leadingIcon = {
                    Icon(
                        when (engine) {
                            AudioEngineType.DEVICE_TTS -> Icons.Outlined.PhoneAndroid
                            AudioEngineType.PIPER_NEURAL -> Icons.Outlined.Psychology
                            AudioEngineType.KOKORO_NEURAL -> Icons.AutoMirrored.Outlined.VolumeUp
                            AudioEngineType.GRADIO_AI -> Icons.Outlined.Cloud
                            AudioEngineType.LOCAL_SERVER -> Icons.Outlined.Dns
                        },
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )
        }
    }
}

@Composable
private fun CloudVoiceSelectionCard(
    state: AudioStudioState,
    onSelectCloudConfig: (String) -> Unit,
    onOpenCloudManager: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Cloud, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(localize(Res.string.active_cloud_model), style = MaterialTheme.typography.titleSmall)
                }
                TextButton(onClick = onOpenCloudManager) {
                    Text(localize(Res.string.manage_spaces))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(state.cloudConfigs) { config ->
                    val isSelected = config.id == state.activeCloudConfigId
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectCloudConfig(config.id) },
                        label = { Text(config.name) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DesktopPiperSelectionCard(
    state: AudioStudioState,
    onOpenCatalog: () -> Unit,
    onSelectPiperVoice: (PiperVoice) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(localize(Res.string.piper_neural_voices_desktop), style = MaterialTheme.typography.titleSmall)
                }
                Button(onClick = onOpenCatalog) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(localize(Res.string.browse_catalog))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            val downloadedVoices = remember(state.piperVoices) { state.piperVoices.filter { it.isDownloaded } }

            if (downloadedVoices.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(downloadedVoices) { voice ->
                        val isSelected = voice.name == state.selectedVoiceName
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectPiperVoice(voice) },
                            label = { Text("${voice.name} (${voice.language})") }
                        )
                    }
                }
            } else {
                Text(
                    localize(Res.string.no_piper_models_downloaded_yet_click_browse_cata),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AndroidSherpaRecommendationCard() {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = localizeHelper.localize(Res.string.recommended_sherpa_tts_app),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                text = localizeHelper.localize(Res.string.for_more_powerful_and_natural),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = localizeHelper.localize(Res.string.high_quality_neural_voicesn_works),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun KokoroNeuralCard() {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = localize(Res.string.kokoro_onnx_neural_engine),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                text = localize(Res.string.next_generation_82m_open_weights_neural_text_to),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun VoiceAndSpeedSection(
    state: AudioStudioState,
    onSpeechRateChange: (Float) -> Unit,
    onSpeechPitchChange: (Float) -> Unit,
    onVoiceChange: (String) -> Unit,
    onResetRateAndPitch: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Voice Selector
            Text(localize(Res.string.selected_voice_model), style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(state.selectedVoiceName, style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Speech Rate Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(localize(Res.string.speech_speed), style = MaterialTheme.typography.titleSmall)
                Text("${((state.speechRate * 10).toInt() / 10f)}x", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            IReaderSlider(
                value = state.speechRate,
                onValueChange = onSpeechRateChange,
                valueRange = 0.5f..3.0f,
                steps = 24
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Speech Pitch Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(localize(Res.string.pitch), style = MaterialTheme.typography.titleSmall)
                Text("${((state.speechPitch * 10).toInt() / 10f)}x", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            IReaderSlider(
                value = state.speechPitch,
                onValueChange = onSpeechPitchChange,
                valueRange = 0.5f..2.0f,
                steps = 14
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onResetRateAndPitch,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(localize(Res.string.reset_speed_pitch_1_0x))
            }
        }
    }
}

@Composable
private fun PlaybackControlsSection(
    state: AudioStudioState,
    onToggleAutoNext: (Boolean) -> Unit,
    onToggleAutoScroll: (Boolean) -> Unit,
    onToggleSkipBlankLines: (Boolean) -> Unit,
    onSleepTimerChange: (Int) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Auto Next
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleAutoNext(!state.autoNextChapter) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(localize(Res.string.auto_next_chapter_2), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        localize(Res.string.seamlessly_continue_playback_into_next_chapter),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = state.autoNextChapter, onCheckedChange = onToggleAutoNext)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            // Auto Scroll
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleAutoScroll(!state.autoScrollWithSpeech) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(localize(Res.string.auto_scroll_with_speech), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        localize(Res.string.keep_currently_spoken_paragraph_centered_in_read),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = state.autoScrollWithSpeech, onCheckedChange = onToggleAutoScroll)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            // Skip Blank Lines
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleSkipBlankLines(!state.skipBlankLines) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(localize(Res.string.skip_blank_paragraphs), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        localize(Res.string.instantly_jump_over_empty_lines_without_pauses),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = state.skipBlankLines, onCheckedChange = onToggleSkipBlankLines)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            // Sleep Timer
            Text(localize(Res.string.sleep_timer), style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(0 to "Off", 15 to "15m", 30 to "30m", 45 to "45m", 60 to "60m").forEach { (mins, label) ->
                    FilterChip(
                        selected = state.sleepTimerMinutes == mins,
                        onClick = { onSleepTimerChange(mins) },
                        label = { Text(label) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HighlightingPreviewSection(state: AudioStudioState) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(localize(Res.string.paragraph_highlighting_preview), style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                localize(Res.string.when_tts_reads_chapters_the_active_paragraph_is),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = localize(Res.string.previous_non_active_paragraph_in_the_novel),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "▶ \"${state.sampleText}\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = localize(Res.string.next_non_active_paragraph_waiting_to_be_read),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureStoreTTSPluginsCard(
    plugins: List<ireader.domain.plugins.PluginInfo>,
    onOpenFeatureStore: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically, 
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        localize(Res.string.voice_plugins),
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                FilledTonalIconButton(
                    onClick = onOpenFeatureStore
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Browse Feature Store")
                }
            }

            if (plugins.isEmpty()) {
                Text(
                    text = localize(Res.string.install_cloud_tts_voice_models_and_neural_engine),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                )
            } else {
                Text(
                    text = "${plugins.size} voice plugin(s) installed and active in cloud synthesis:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )

                plugins.forEach { plugin ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(plugin.manifest.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text("v${plugin.manifest.version} • ${plugin.manifest.description}", style = MaterialTheme.typography.bodySmall, maxLines = 1)
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = localize(Res.string.active_downloads),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LocalServerTTSCard(
    state: AudioStudioState,
    onUrlChange: (String) -> Unit,
    onVoiceChange: (String) -> Unit,
    onApiFormatChange: (LocalTTSApiFormat) -> Unit,
    onApiKeyChange: (String) -> Unit,
    onTestConnection: () -> Unit,
    onFetchVoices: () -> Unit,
    onClearError: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Outlined.Dns,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            localize(Res.string.local_server_tts_chatterbox),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            localize(Res.string.self_hosted_ai_voice_synthesis_persian_multiling),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Health Badge
                if (state.localServerHealth != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF2E7D32).copy(alpha = 0.15f)
                    ) {
                        Text(
                            localize(Res.string.online),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else if (state.localServerError != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            localize(Res.string.offline),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Server URL Input
            OutlinedTextField(
                value = state.localServerUrl,
                onValueChange = onUrlChange,
                label = { Text(localize(Res.string.server_url)) },
                placeholder = { Text("http://127.0.0.1:8000") },
                leadingIcon = {
                    Icon(Icons.Outlined.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Protocol Selection
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    localize(Res.string.protocol),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                FilterChip(
                    selected = state.localServerApiFormat == LocalTTSApiFormat.SIMPLE_REST,
                    onClick = { onApiFormatChange(LocalTTSApiFormat.SIMPLE_REST) },
                    label = { Text("Simple REST (/api/tts)") }
                )
                FilterChip(
                    selected = state.localServerApiFormat == LocalTTSApiFormat.OPENAI_SPEECH,
                    onClick = { onApiFormatChange(LocalTTSApiFormat.OPENAI_SPEECH) },
                    label = { Text(localize(Res.string.openai_audio)) }
                )
            }

            // Optional API Key
            OutlinedTextField(
                value = state.localServerApiKey,
                onValueChange = onApiKeyChange,
                label = { Text(localize(Res.string.api_key_optional_2)) },
                placeholder = { Text(localize(Res.string.bearer_token_if_authentication_is_required)) },
                leadingIcon = {
                    Icon(Icons.Outlined.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Test Connection and Fetch Voices Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onTestConnection,
                    enabled = !state.isTestingLocalServer && state.localServerUrl.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    if (state.isTestingLocalServer) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(localize(Res.string.connecting_2))
                    } else {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(localize(Res.string.test_connection))
                    }
                }

                OutlinedButton(
                    onClick = onFetchVoices,
                    enabled = !state.isTestingLocalServer && state.localServerUrl.isNotBlank()
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(localize(Res.string.fetch_voices))
                }
            }

            // Health response info card
            state.localServerHealth?.let { health ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Connected: ${health.model.ifBlank { "Chatterbox TTS" }}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Device: ${health.device.uppercase()} | Sample Rate: ${health.sample_rate} Hz | Status: ${health.status}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Error info card
            state.localServerError?.let { error ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    Icons.Outlined.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    localize(Res.string.connection_failed),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            IconButton(onClick = onClearError, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Outlined.Close, contentDescription = "Dismiss", modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            error,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            localize(Res.string.make_sure_your_local_server_is_running_python_se),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // Voice Selector
            if (state.localServerVoices.isNotEmpty()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        localize(Res.string.available_server_voices),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.localServerVoices) { voice ->
                            val isSelected = voice.id == state.localServerVoice
                            FilterChip(
                                selected = isSelected,
                                onClick = { onVoiceChange(voice.id) },
                                label = { Text(voice.name) },
                                leadingIcon = if (isSelected) {
                                    { Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                                } else null
                            )
                        }
                    }
                }
            }
        }
    }
}



