package ireader.presentation.ui.settings.sync

import ireader.presentation.ui.component.animations.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.ArrowBack
import ireader.core.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import ireader.domain.models.sync.SyncProviderType
import ireader.domain.preferences.prefs.SyncPreferences
import ireader.domain.services.sync.UnifiedSyncEngine
import ireader.i18n.resources.*
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onStart
import ireader.domain.utils.extensions.currentTimeToLong
import ireader.presentation.ui.component.IScaffold
import ireader.presentation.ui.component.components.TitleToolbar

import ireader.presentation.ui.settings.backups.GoogleDriveCredentialsDialog
import ireader.i18n.localize
import ireader.i18n.resources.Res

/** The navigation host owns this job so leaving the sync screen does not stop it. */
@Composable
fun AutomaticCloudSync() {
    val koin = org.koin.compose.getKoin()
    LaunchedEffect(koin) {
        val prefs = koin.getOrNull<SyncPreferences>() ?: return@LaunchedEffect
        val selected = prefs.selectedProvider()
        val changes = prefs.autoSyncOnChapterFinish()
        selected.changes().onStart { emit(selected.get()) }.distinctUntilChanged().collectLatest {
            when (prefs.getSelectedProviderType()) {
                SyncProviderType.NONE, SyncProviderType.LOCAL_WIFI -> return@collectLatest
                else -> Unit
            }
            if (prefs.autoSyncOnLaunch().get()) koin.getOrNull<UnifiedSyncEngine>()?.syncOnLaunch()
            changes.changes().onStart { emit(changes.get()) }.distinctUntilChanged().collectLatest { enabled ->
                if (enabled) koin.getOrNull<UnifiedSyncEngine>()?.syncOnChanges()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnifiedSyncScreen(
    state: UnifiedSyncScreenState,
    onNavigateUp: () -> Unit,
    onSelectProvider: (SyncProviderType) -> Unit,
    onSyncNow: () -> Unit,
    onCancelSync: () -> Unit,
    onToggleAutoSyncOnLaunch: (Boolean) -> Unit,
    onToggleAutoSyncOnChapterFinish: (Boolean) -> Unit,
    onToggleSyncOnWifiOnly: (Boolean) -> Unit,
    onConnectGoogleDrive: () -> Unit = {},
    onDisconnectGoogleDrive: () -> Unit = {},
    onConfigureGoogleDrive: () -> Unit = {},
    onSaveGoogleDriveCredentials: (clientId: String, clientSecret: String) -> Unit = { _, _ -> },
    onDismissGoogleDriveCredentials: () -> Unit = {},
    onClearGoogleDriveError: () -> Unit = {},
    onOpenSupabaseAuth: () -> Unit = {},
    onSignOutSupabase: () -> Unit = {},
    onOpenWifiSync: () -> Unit = {},
    onConnectCustomCloud: () -> Unit = {},
    onDisconnectCustomCloud: () -> Unit = {},
    onConfigureCustomCloud: () -> Unit = {},
    onSaveCustomCloudCredentials: (url: String, user: String, pass: String, type: String, path: String) -> Unit = { _, _, _, _, _ -> },
    onDismissCustomCloudDialog: () -> Unit = {},
    onToggleSyncBooks: (Boolean) -> Unit = {},
    onToggleSyncChapters: (Boolean) -> Unit = {},
    onToggleSyncChapterContent: (Boolean) -> Unit = {},
    onToggleSyncProgress: (Boolean) -> Unit = {},
    onToggleSyncTracking: (Boolean) -> Unit = {},
    onToggleReaderSettings: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = requireNotNull(LocalLocalizeHelper.current)
    IScaffold(
        modifier = modifier,
        topBar = { scrollBehavior ->
            TitleToolbar(
                title = "Sync & Cloud Backup",
                popBackStack = onNavigateUp,
                scrollBehavior = scrollBehavior
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Error Banner if present
            if (state.googleDriveError != null) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = state.googleDriveError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onClearGoogleDriveError,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Close,
                                    contentDescription = "Dismiss",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }
            }

            // 1. Sync Status Card
            item {
                SyncStatusCard(
                    state = state,
                    onSyncNow = if (state.selectedProvider == SyncProviderType.LOCAL_WIFI) onOpenWifiSync else onSyncNow,
                    onCancelSync = onCancelSync
                )
            }

            // 2. Provider Selection Header
            item {
                Text(
                    text = strings.localize(Res.string.sync_cloud_guide),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                Text(
                    text = localize(Res.string.sync_provider),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Provider Cards
            item {
                ProviderOptionCard(
                    title = "Google Drive",
                    subtitle = strings.localize(Res.string.sync_cloud_drive_description),
                    icon = Icons.Outlined.CloudUpload,
                    isSelected = state.selectedProvider == SyncProviderType.GOOGLE_DRIVE,
                    accountStatus = if (state.isGoogleDriveConnected) "Connected as ${state.googleDriveEmail ?: "Google Account"}" else "Not connected",
                    isConnected = state.isGoogleDriveConnected,
                    isLoading = state.isGoogleDriveConnecting,
                    onSelect = { onSelectProvider(SyncProviderType.GOOGLE_DRIVE) },
                    primaryActionText = if (state.isGoogleDriveConnected) "Disconnect" else "Log In / Connect",
                    onPrimaryAction = if (state.isGoogleDriveConnected) onDisconnectGoogleDrive else onConnectGoogleDrive,
                    secondaryActionIcon = Icons.Outlined.Settings,
                    onSecondaryAction = onConfigureGoogleDrive
                )
            }

            item {
                ProviderOptionCard(
                    title = "Personal Supabase Cloud",
                    subtitle = strings.localize(Res.string.sync_cloud_supabase_description),
                    icon = Icons.Outlined.Storage,
                    isSelected = state.selectedProvider == SyncProviderType.SUPABASE,
                    accountStatus = if (state.isSupabaseConnected) "Connected (${state.supabaseEmail ?: "Personal DB"})" else "Setup required (Personal Supabase)",
                    isConnected = state.isSupabaseConnected,
                    onSelect = { onSelectProvider(SyncProviderType.SUPABASE) },
                    primaryActionText = if (state.isSupabaseConnected) "Sign Out / Disconnect" else "Setup Personal Supabase",
                    onPrimaryAction = if (state.isSupabaseConnected) onSignOutSupabase else onOpenSupabaseAuth,
                    secondaryActionIcon = Icons.Outlined.Settings,
                    onSecondaryAction = onOpenSupabaseAuth
                )
            }

            item {
                ProviderOptionCard(
                    title = "Custom Cloud (WebDAV / Nextcloud / TrueNAS)",
                    subtitle = "Self-hosted storage via standard WebDAV (Nextcloud, TrueNAS, Apache, ownCloud)",
                    icon = Icons.Outlined.Cloud,
                    isSelected = state.selectedProvider == SyncProviderType.CUSTOM_CLOUD,
                    accountStatus = if (state.isCustomCloudConnected) "Connected to ${state.customCloudUrl}" else "Not configured",
                    isConnected = state.isCustomCloudConnected,
                    onSelect = { onSelectProvider(SyncProviderType.CUSTOM_CLOUD) },
                    primaryActionText = if (state.isCustomCloudConnected) "Disconnect" else "Configure Server",
                    onPrimaryAction = if (state.isCustomCloudConnected) onDisconnectCustomCloud else onConfigureCustomCloud,
                    secondaryActionIcon = Icons.Outlined.Settings,
                    onSecondaryAction = onConfigureCustomCloud
                )
            }

            item {
                ProviderOptionCard(
                    title = "Local Wi-Fi P2P",
                    subtitle = "Direct device-to-device sync over local network (Discovery, Pairing PIN, Server Mode)",
                    icon = Icons.Outlined.Wifi,
                    isSelected = state.selectedProvider == SyncProviderType.LOCAL_WIFI,
                    accountStatus = "Ready for local discovery",
                    isConnected = true,
                    onSelect = { onSelectProvider(SyncProviderType.LOCAL_WIFI) },
                    primaryActionText = "Open P2P Console",
                    onPrimaryAction = onOpenWifiSync
                )
            }

            item {
                ProviderOptionCard(
                    title = "Disabled",
                    subtitle = "Fully offline mode (no cloud or device sync)",
                    icon = Icons.Outlined.CloudOff,
                    isSelected = state.selectedProvider == SyncProviderType.NONE,
                    accountStatus = "Sync inactive",
                    isConnected = true,
                    onSelect = { onSelectProvider(SyncProviderType.NONE) }
                )
            }

            // 3. Sync Content Settings
            item {
                Text(
                    text = localize(Res.string.sync_content),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleSyncBooks(!state.syncBooksEnabled) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    localize(Res.string.sync_books_library), style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    localize(Res.string.save_and_sync_book_details_metadata),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(checked = state.syncBooksEnabled, onCheckedChange = onToggleSyncBooks)
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleSyncChapters(!state.syncChaptersEnabled) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    localize(Res.string.sync_chapters_status),
                                    style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    localize(Res.string.sync_chapter_numbers_read_status_bookmarks_and_l),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(checked = state.syncChaptersEnabled, onCheckedChange = onToggleSyncChapters)
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleSyncChapterContent(!state.syncChapterContentEnabled) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    localize(Res.string.sync_chapter_content_full_text),
                                    style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    localize(Res.string.upload_downloaded_chapter_bodies_to_self_hosted),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(checked = state.syncChapterContentEnabled, onCheckedChange = onToggleSyncChapterContent)
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleSyncProgress(!state.syncProgressEnabled) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.localize(Res.string.sync_cloud_progress), style = MaterialTheme.typography.bodyLarge)
                                Text(strings.localize(Res.string.sync_cloud_progress_description), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = state.syncProgressEnabled, onCheckedChange = onToggleSyncProgress)
                        }
                        CloudSyncOption(
                            strings.localize(Res.string.sync_cloud_tracking),
                            strings.localize(Res.string.sync_cloud_tracking_description),
                            state.syncTrackingEnabled, onToggleSyncTracking
                        )
                        CloudSyncOption(
                            strings.localize(Res.string.sync_cloud_appearance),
                            strings.localize(Res.string.sync_cloud_appearance_description),
                            state.syncReaderSettingsEnabled, onToggleReaderSettings
                        )
                    }
                }
            }

            // 4. Sync Triggers & Settings
            item {
                Text(
                    text = localize(Res.string.sync_settings),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleAutoSyncOnLaunch(!state.autoSyncOnLaunch) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    localize(Res.string.auto_sync_on_app_launch),
                                    style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    localize(Res.string.check_for_cloud_updates_when_opening_app),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(checked = state.autoSyncOnLaunch, onCheckedChange = onToggleAutoSyncOnLaunch)
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleAutoSyncOnChapterFinish(!state.autoSyncOnChapterFinish) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.localize(Res.string.sync_cloud_on_changes), style = MaterialTheme.typography.bodyLarge)
                                Text(strings.localize(Res.string.sync_cloud_on_changes_description), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = state.autoSyncOnChapterFinish, onCheckedChange = onToggleAutoSyncOnChapterFinish)
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleSyncOnWifiOnly(!state.syncOnWifiOnly) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    localize(Res.string.sync_on_wi_fi_only), style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    localize(Res.string.prevent_background_mobile_data_usage),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(checked = state.syncOnWifiOnly, onCheckedChange = onToggleSyncOnWifiOnly)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (state.showGoogleDriveCredentialsDialog) {
        GoogleDriveCredentialsDialog(
            initialClientId = state.customClientId,
            initialClientSecret = state.customClientSecret,
            onDismiss = onDismissGoogleDriveCredentials,
            onSave = onSaveGoogleDriveCredentials,
            onConnect = {
                onDismissGoogleDriveCredentials()
                onConnectGoogleDrive()
            }
        )
    }

    if (state.showCustomCloudDialog) {
        CustomCloudCredentialsDialog(
            initialUrl = state.customCloudUrl,
            initialUsername = state.customCloudUsername,
            initialServerType = state.customCloudServerType,
            initialPath = state.customCloudPath,
            onDismiss = onDismissCustomCloudDialog,
            onSave = onSaveCustomCloudCredentials
        )
    }
}

@Composable
private fun CloudSyncOption(title: String, description: String, enabled: Boolean, onChange: (Boolean) -> Unit) {
    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onChange(!enabled) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = enabled, onCheckedChange = onChange)
    }
}

@Composable
private fun SyncStatusCard(
    state: UnifiedSyncScreenState,
    onSyncNow: () -> Unit,
    onCancelSync: () -> Unit
) {
    val syncState = state.syncState
    val isSyncing = syncState.isSyncing

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (syncState.errorMessage != null) {
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
            } else {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Status: ${state.selectedProvider.name.replace("_", " ")}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (state.lastSyncTimestamp > 0) "Last synced: ${formatTimestamp(state.lastSyncTimestamp)}" else "Not synced yet",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }

                if (state.selectedProvider != SyncProviderType.NONE) {
                    if (isSyncing) {
                        OutlinedButton(onClick = onCancelSync) {
                            Text(localize(Res.string.cancel))
                        }
                    } else {
                        Button(onClick = onSyncNow) {
                            Icon(Icons.Outlined.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(localize(Res.string.sync_now))
                        }
                    }
                }
            }

            AnimatedVisibility(visible = isSyncing) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    LinearProgressIndicator(
                        progress = { syncState.progress },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = syncState.currentStep.ifEmpty { "Syncing in progress..." },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            AnimatedVisibility(visible = syncState.errorMessage != null) {
                Text(
                    text = "Error: ${syncState.errorMessage}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun ProviderOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isSelected: Boolean,
    accountStatus: String,
    isConnected: Boolean,
    isLoading: Boolean = false,
    onSelect: () -> Unit,
    primaryActionText: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    secondaryActionIcon: ImageVector? = null,
    onSecondaryAction: (() -> Unit)? = null
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(32.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = accountStatus,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                RadioButton(
                    selected = isSelected,
                    onClick = onSelect
                )
            }

            // In-card Action Row
            if (primaryActionText != null || secondaryActionIcon != null || isLoading) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    if (secondaryActionIcon != null && onSecondaryAction != null) {
                        IconButton(
                            onClick = onSecondaryAction,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = secondaryActionIcon,
                                contentDescription = "Settings",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else if (primaryActionText != null && onPrimaryAction != null) {
                        if (isConnected) {
                            OutlinedButton(
                                onClick = onPrimaryAction,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(primaryActionText, style = MaterialTheme.typography.labelMedium)
                            }
                        } else {
                            Button(
                                onClick = onPrimaryAction,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(primaryActionText, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    if (timestamp <= 0) return "Never"
    val diffMs = currentTimeToLong() - timestamp
    val seconds = diffMs / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24

    return when {
        seconds < 60 -> "Just now"
        minutes < 60 -> "$minutes min ago"
        hours < 24 -> "$hours hours ago"
        else -> "$days days ago"
    }
}

@Composable
fun CustomCloudCredentialsDialog(
    initialUrl: String,
    initialUsername: String,
    initialServerType: String,
    initialPath: String,
    onDismiss: () -> Unit,
    onSave: (url: String, user: String, pass: String, type: String, path: String) -> Unit
) {
    var url by remember(initialUrl) { mutableStateOf(initialUrl) }
    var username by remember(initialUsername) { mutableStateOf(initialUsername) }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var serverType by remember(initialServerType) { mutableStateOf(if (initialServerType.isBlank()) "Nextcloud" else initialServerType) }
    var path by remember(initialPath) { mutableStateOf(if (initialPath.isBlank()) "/IReader" else initialPath) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(localize(Res.string.custom_cloud_webdav_setup))
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = localize(Res.string.connect_your_private_cloud_or_nas_storage_nextcl),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Server Type Presets
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("Nextcloud", "TrueNAS", "Generic WebDAV").forEach { type ->
                        FilterChip(
                            selected = serverType.equals(type, ignoreCase = true),
                            onClick = {
                                serverType = type
                                if (type == "Nextcloud" && url.isBlank()) {
                                    url = "https://your-nextcloud.com/remote.php/dav/files/USERNAME/"
                                } else if (type == "TrueNAS" && url.isBlank()) {
                                    url = "http://your-nas-ip:8080"
                                }
                            },
                            label = { Text(type, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(localize(Res.string.server_webdav_url)) },
                    placeholder = { Text("https://example.com/remote.php/webdav") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(localize(Res.string.username)) },
                    placeholder = { Text(localize(Res.string.admin_username)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(localize(Res.string.app_password_token)) },
                    placeholder = { Text(localize(Res.string.password_or_generated_app_token)) },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = path,
                    onValueChange = { path = it },
                    label = { Text(localize(Res.string.sync_directory_path)) },
                    placeholder = { Text("/IReader") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(url, username, password, serverType, path)
                    onDismiss()
                },
                enabled = url.isNotBlank()
            ) {
                Text(localize(Res.string.save_connect))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(localize(Res.string.cancel))
            }
        }
    )
}

