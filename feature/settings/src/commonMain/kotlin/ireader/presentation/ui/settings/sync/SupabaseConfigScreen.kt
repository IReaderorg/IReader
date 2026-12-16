package ireader.presentation.ui.settings.sync

import ireader.presentation.core.LocalNavigator

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.ArrowBack
import ireader.core.icons.automirrored.filled.TrendingUp
import ireader.core.icons.filled.Book
import ireader.core.icons.filled.Check
import ireader.core.icons.filled.Cloud
import ireader.core.icons.filled.CloudSync
import ireader.core.icons.filled.ContentCopy
import ireader.core.icons.filled.Delete
import ireader.core.icons.filled.Download
import ireader.core.icons.filled.ExpandLess
import ireader.core.icons.filled.ExpandMore
import ireader.core.icons.filled.Info
import ireader.core.icons.filled.Key
import ireader.core.icons.filled.Link
import ireader.core.icons.filled.People
import ireader.core.icons.filled.Save
import ireader.core.icons.filled.Share
import ireader.core.icons.filled.Star
import ireader.core.icons.filled.Sync
import ireader.core.icons.filled.TrendingUp
import ireader.core.icons.filled.Visibility
import ireader.core.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.component.components.Toolbar
import org.koin.compose.koinInject
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.i18n.resources.*
import ireader.i18n.resources.Res
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import kotlinx.coroutines.launch
import ireader.domain.utils.extensions.currentTimeToLong
import ireader.presentation.core.safePopBackStack
import ireader.i18n.localize
class SupabaseConfigScreen  {
    
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun Content() {
        val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
        val navController = requireNotNull(LocalNavigator.current) { "LocalNavigator not provided" }
        val viewModel: SupabaseConfigViewModel = koinInject()
        val state by viewModel.state.collectAsState()
        val snackbarHostState = remember { SnackbarHostState() }
        val coroutineScope = rememberCoroutineScope()
        val clipboardManager = LocalClipboardManager.current
        var advancedExpanded by remember { mutableStateOf(false) }
        
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Toolbar(
                    title = { Text(localizeHelper.localize(Res.string.supabase_configuration)) },
                    navigationIcon = {
                        IconButton(onClick = { navController.safePopBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = localizeHelper.localize(Res.string.back))
                        }
                    }
                )
            }
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Single Project Card (Personal Supabase - Recommended)
                item {
                    SingleProjectCard(
                        url = state.singleProjectUrl,
                        apiKey = state.singleProjectKey,
                        isConfigured = state.isPersonalConfigured,
                        isTesting = state.isTesting,
                        testResult = state.testResult,
                        onUrlChanged = { viewModel.setSingleProjectUrl(it) },
                        onApiKeyChanged = { viewModel.setSingleProjectKey(it) },
                        onSave = {
                            viewModel.saveSingleProjectConfig()
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Personal Supabase configuration saved!")
                            }
                        },
                        onTest = { viewModel.testConnection() },
                        onClear = {
                            viewModel.clearPersonalConfig()
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Personal Supabase configuration cleared.")
                            }
                        },
                        onCopySetupSql = {
                            clipboardManager.setText(AnnotatedString(viewModel.getSetupSqlScript()))
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Setup SQL script copied to clipboard!")
                            }
                        },
                        onShareConfig = {
                            val exported = viewModel.exportConfig()
                            clipboardManager.setText(AnnotatedString(exported))
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Configuration copied to clipboard!")
                            }
                        },
                        onOpenImportDialog = { viewModel.setShowImportDialog(true) }
                    )
                }

                // 2. Granular Content Selection (Books, Chapters, Progress)
                item {
                    ContentSyncSelectionCard(
                        syncBooks = state.syncBooksEnabled,
                        syncChapters = state.syncChaptersEnabled,
                        syncChapterContent = state.syncChapterContentEnabled,
                        syncProgress = state.syncProgressEnabled,
                        onToggleBooks = { viewModel.toggleSyncBooks(it) },
                        onToggleChapters = { viewModel.toggleSyncChapters(it) },
                        onToggleChapterContent = { viewModel.toggleSyncChapterContent(it) },
                        onToggleProgress = { viewModel.toggleSyncProgress(it) }
                    )
                }

                // 3. Community Backend Server Card
                item {
                    CommunityServerCard(
                        useCustom = state.useCustomCommunityServer,
                        customUrl = state.customCommunityUrl,
                        customApiKey = state.customCommunityApiKey,
                        defaultUrl = state.defaultCommunityUrl,
                        isTesting = state.isTesting,
                        onToggleCustom = { viewModel.toggleUseCustomCommunityServer(it) },
                        onUrlChanged = { viewModel.setCustomCommunityUrl(it) },
                        onApiKeyChanged = { viewModel.setCustomCommunityApiKey(it) },
                        onSave = {
                            viewModel.saveCommunityServerConfig()
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Custom Community Server configuration saved!")
                            }
                        },
                        onReset = {
                            viewModel.resetCommunityServerToDefault()
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Reset to built-in community backend.")
                            }
                        },
                        onTest = { viewModel.testCommunityConnection() }
                    )
                }

                // 4. Sync Settings Card
                item {
                    SyncSettingsCard(
                        autoSyncEnabled = state.autoSyncEnabled,
                        syncOnWifiOnly = state.syncOnWifiOnly,
                        onAutoSyncChanged = { viewModel.setAutoSync(it) },
                        onWifiOnlyChanged = { viewModel.setWifiOnly(it) }
                    )
                }
                
                // 3. Last Sync Card
                item {
                    LastSyncCard(
                        lastSyncTime = state.lastSyncTime,
                        onManualSync = { viewModel.triggerManualSync() },
                        isSyncing = state.isSyncing
                    )
                }

                // 4. Advanced 7-Project Architecture
                item {
                    AdvancedArchitectureCard(
                        expanded = advancedExpanded,
                        onExpandChanged = { advancedExpanded = it }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            DefaultConfigInfoCard(
                                hasDefaultConfig = state.hasDefaultConfig,
                                useCustom = state.useCustomSupabase
                            )

                            CustomConfigToggleCard(
                                hasDefaultConfig = state.hasDefaultConfig,
                                useCustom = state.useCustomSupabase,
                                onToggle = { viewModel.setUseCustomSupabase(it) }
                            )

                            MultiProjectCard(
                                authUrl = state.authUrl,
                                authApiKey = state.authApiKey,
                                readingUrl = state.readingUrl,
                                readingApiKey = state.readingApiKey,
                                libraryUrl = state.libraryUrl,
                                libraryApiKey = state.libraryApiKey,
                                bookReviewsUrl = state.bookReviewsUrl,
                                bookReviewsApiKey = state.bookReviewsApiKey,
                                chapterReviewsUrl = state.chapterReviewsUrl,
                                chapterReviewsApiKey = state.chapterReviewsApiKey,
                                badgesUrl = state.badgesUrl,
                                badgesApiKey = state.badgesApiKey,
                                analyticsUrl = state.analyticsUrl,
                                analyticsApiKey = state.analyticsApiKey,
                                onAuthUrlChanged = { viewModel.setAuthUrl(it) },
                                onAuthApiKeyChanged = { viewModel.setAuthApiKey(it) },
                                onReadingUrlChanged = { viewModel.setReadingUrl(it) },
                                onReadingApiKeyChanged = { viewModel.setReadingApiKey(it) },
                                onLibraryUrlChanged = { viewModel.setLibraryUrl(it) },
                                onLibraryApiKeyChanged = { viewModel.setLibraryApiKey(it) },
                                onBookReviewsUrlChanged = { viewModel.setBookReviewsUrl(it) },
                                onBookReviewsApiKeyChanged = { viewModel.setBookReviewsApiKey(it) },
                                onChapterReviewsUrlChanged = { viewModel.setChapterReviewsUrl(it) },
                                onChapterReviewsApiKeyChanged = { viewModel.setChapterReviewsApiKey(it) },
                                onBadgesUrlChanged = { viewModel.setBadgesUrl(it) },
                                onBadgesApiKeyChanged = { viewModel.setBadgesApiKey(it) },
                                onAnalyticsUrlChanged = { viewModel.setAnalyticsUrl(it) },
                                onAnalyticsApiKeyChanged = { viewModel.setAnalyticsApiKey(it) },
                                onFillAllWithSame = { url, key -> viewModel.fillAllWithSame(url, key) },
                                onSave = { viewModel.saveConfiguration() },
                                onTest = { viewModel.testConnection() },
                                isTesting = state.isTesting,
                                testResult = state.testResult
                            )
                        }
                    }
                }
                
                // 5. Database Schema
                item {
                    DatabaseSchemaCard()
                }
            }
        }

        if (state.showImportDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.setShowImportDialog(false) },
                title = { Text(localize(Res.string.import_supabase_configuration)) },
                text = {
                    Column {
                        Text(
                            localize(Res.string.paste_the_exported_configuration_json_below),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = state.importInputText,
                            onValueChange = { viewModel.setImportInputText(it) },
                            modifier = Modifier.fillMaxWidth().height(140.dp),
                            placeholder = { Text("{\"url\": \"https://...\", \"anonKey\": \"...\"}") },
                            maxLines = 6
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val success = viewModel.importConfig(state.importInputText)
                            viewModel.setShowImportDialog(false)
                            coroutineScope.launch {
                                if (success) {
                                    snackbarHostState.showSnackbar("Configuration imported successfully!")
                                } else {
                                    snackbarHostState.showSnackbar("Invalid configuration format.")
                                }
                            }
                        },
                        enabled = state.importInputText.isNotBlank()
                    ) {
                        Text(localize(Res.string.import_action))
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { viewModel.setShowImportDialog(false) }) {
                        Text(localize(Res.string.cancel))
                    }
                }
            )
        }
        
        state.error?.let { error ->
            LaunchedEffect(error) {
                snackbarHostState.showSnackbar(error)
                viewModel.clearError()
            }
        }
    }
}



@Composable
internal fun SingleProjectCard(
    url: String,
    apiKey: String,
    isConfigured: Boolean,
    isTesting: Boolean,
    testResult: String?,
    onUrlChanged: (String) -> Unit,
    onApiKeyChanged: (String) -> Unit,
    onSave: () -> Unit,
    onTest: () -> Unit,
    onClear: () -> Unit,
    onCopySetupSql: () -> Unit,
    onShareConfig: () -> Unit,
    onOpenImportDialog: () -> Unit
) {
    var showApiKey by remember { mutableStateOf(false) }
    var showInstructions by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isConfigured) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
        )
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = localize(Res.string.personal_supabase_database),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isConfigured) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = localize(Res.string.sync_library_progress_categories_to_your_own_sup),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isConfigured) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isConfigured) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = if (isConfigured) "Configured" else "Not Setup",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isConfigured) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action row: Setup SQL, Share, Import
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCopySetupSql,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(localize(Res.string.copy_sql), style = MaterialTheme.typography.labelSmall)
                }

                OutlinedButton(
                    onClick = onShareConfig,
                    modifier = Modifier.weight(1f),
                    enabled = isConfigured
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(localize(Res.string.share), style = MaterialTheme.typography.labelSmall)
                }

                OutlinedButton(
                    onClick = onOpenImportDialog,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(localize(Res.string.import_action), style = MaterialTheme.typography.labelSmall)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Step-by-step instructions collapsible
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = localize(Res.string.how_to_setup_your_free_supabase),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(onClick = { showInstructions = !showInstructions }, modifier = Modifier.size(24.dp)) {
                            Icon(
                                imageVector = if (showInstructions) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (showInstructions) "Hide" else "Show"
                            )
                        }
                    }

                    if (showInstructions) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "1. Create a free project at supabase.com\n" +
                                   "2. In your Supabase dashboard, click 'SQL Editor'\n" +
                                   "3. Tap 'Copy SQL' above, paste it into the editor, and click 'RUN'\n" +
                                   "4. Go to Project Settings > API, copy 'Project URL' and 'anon' public key, and paste them below!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = url,
                onValueChange = onUrlChanged,
                label = { Text(localize(Res.string.project_url)) },
                placeholder = { Text("https://xyzcompany.supabase.co") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = apiKey,
                onValueChange = onApiKeyChanged,
                label = { Text(localize(Res.string.api_anon_key)) },
                placeholder = { Text("eyJhbGciOiJIUzI1NiIsIn...") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = { showApiKey = !showApiKey }) {
                        Icon(
                            imageVector = if (showApiKey) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (showApiKey) "Hide" else "Show"
                        )
                    }
                },
                visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true
            )

            testResult?.let { result ->
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (result.contains("✓")) 
                            MaterialTheme.colorScheme.primaryContainer 
                        else 
                            MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = result,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onTest,
                    modifier = Modifier.weight(1f),
                    enabled = !isTesting && url.isNotBlank() && apiKey.isNotBlank()
                ) {
                    if (isTesting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(localize(Res.string.test))
                }

                Button(
                    onClick = onSave,
                    modifier = Modifier.weight(1.5f),
                    enabled = url.isNotBlank() && apiKey.isNotBlank()
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(localize(Res.string.save_config))
                }

                if (isConfigured) {
                    IconButton(onClick = onClear) {
                        Icon(Icons.Default.Delete, contentDescription = "Clear", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
internal fun AdvancedArchitectureCard(
    expanded: Boolean,
    onExpandChanged: (Boolean) -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = localize(Res.string.advanced_7_project_architecture),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = localize(Res.string.configure_separate_supabase_microservices_per_fe),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = { onExpandChanged(!expanded) }) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Collapse" else "Expand"
                    )
                }
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))
                content()
            }
        }
    }
}

@Composable
internal fun DefaultConfigInfoCard(
    hasDefaultConfig: Boolean,
    useCustom: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (hasDefaultConfig && !useCustom) 
                MaterialTheme.colorScheme.primaryContainer 
            else 
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = if (hasDefaultConfig && !useCustom) 
                    MaterialTheme.colorScheme.primary 
                else 
                    MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(32.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column {
                Text(
                    text = if (hasDefaultConfig) {
                        if (useCustom) "Using Custom Configuration" else "Using Default Configuration"
                    } else {
                        "No Default Configuration"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (hasDefaultConfig) {
                        if (useCustom) {
                            "You're using your own Supabase instance. Toggle off to use the default backend."
                        } else {
                            "App is using the default Supabase backend. You can optionally use your own instance."
                        }
                    } else {
                        "No default backend configured. Please configure your own Supabase instance below."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (hasDefaultConfig && !useCustom) 
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
internal fun CustomConfigToggleCard(
    hasDefaultConfig: Boolean,
    useCustom: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    if (!hasDefaultConfig) {
        // No toggle needed if there's no default config
        return
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = localizeHelper.localize(Res.string.use_custom_supabase),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = localizeHelper.localize(Res.string.enable_to_use_your_own),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Switch(
                checked = useCustom,
                onCheckedChange = onToggle
            )
        }
    }
}

@Composable
internal fun SyncSettingsCard(
    autoSyncEnabled: Boolean,
    syncOnWifiOnly: Boolean,
    onAutoSyncChanged: (Boolean) -> Unit,
    onWifiOnlyChanged: (Boolean) -> Unit
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = localizeHelper.localize(Res.string.sync_settings),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = localizeHelper.localize(Res.string.auto_sync),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = localizeHelper.localize(Res.string.automatically_sync_reading_progress),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Switch(
                    checked = autoSyncEnabled,
                    onCheckedChange = onAutoSyncChanged
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = localizeHelper.localize(Res.string.wifi_only),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = localizeHelper.localize(Res.string.sync_only_when_connected_to_wifi),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Switch(
                    checked = syncOnWifiOnly,
                    onCheckedChange = onWifiOnlyChanged,
                    enabled = autoSyncEnabled
                )
            }
        }
    }
}

@Composable
internal fun LastSyncCard(
    lastSyncTime: Long,
    onManualSync: () -> Unit,
    isSyncing: Boolean
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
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
                Column {
                    Text(
                        text = localizeHelper.localize(Res.string.last_sync),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (lastSyncTime > 0) formatTime(lastSyncTime) else "Never",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Button(
                    onClick = onManualSync,
                    enabled = !isSyncing
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.Default.Sync, contentDescription = null)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(localizeHelper.localize(Res.string.sync_now))
                }
            }
        }
    }
}

