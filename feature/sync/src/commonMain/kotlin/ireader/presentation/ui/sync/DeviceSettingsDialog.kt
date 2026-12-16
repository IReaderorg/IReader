package ireader.presentation.ui.sync

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import ireader.domain.models.sync.DeviceType
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.cancel
import ireader.i18n.resources.downloaded_chapters_1
import ireader.i18n.resources.library
import ireader.i18n.resources.reading_progress
import ireader.i18n.resources.save
import ireader.i18n.resources.settings
import ireader.i18n.resources.device_name
import ireader.i18n.resources.device_settings
import ireader.i18n.resources.device_type
import ireader.i18n.resources.my_device
import ireader.i18n.resources.sync_app_preferences
import ireader.i18n.resources.sync_books_and_categories
import ireader.i18n.resources.sync_downloaded_chapter_content
import ireader.i18n.resources.sync_where_you_left_off_reading
import ireader.i18n.resources.transfer_options

/**
 * Dialog for configuring device settings for WiFi sync.
 * Allows users to:
 * - Set custom device name
 * - Select device type (Phone, Tablet, Desktop)
 * - Configure transfer options
 */
@Composable
fun DeviceSettingsDialog(
    currentDeviceName: String,
    currentDeviceType: DeviceType,
    syncLibrary: Boolean,
    syncReadingProgress: Boolean,
    syncDownloadedChapters: Boolean,
    syncSettings: Boolean,
    onDeviceNameChange: (String) -> Unit,
    onDeviceTypeChange: (DeviceType) -> Unit,
    onSyncLibraryChange: (Boolean) -> Unit,
    onSyncReadingProgressChange: (Boolean) -> Unit,
    onSyncDownloadedChaptersChange: (Boolean) -> Unit,
    onSyncSettingsChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(localize(Res.string.device_settings))
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Device name input
                OutlinedTextField(
                    value = currentDeviceName,
                    onValueChange = onDeviceNameChange,
                    label = { Text(localize(Res.string.device_name)) },
                    placeholder = { Text(localize(Res.string.my_device)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                // Device type selection
                Text(
                    text = localize(Res.string.device_type),
                    style = MaterialTheme.typography.labelLarge
                )
                
                Column(modifier = Modifier.selectableGroup()) {
                    listOf(DeviceType.PHONE, DeviceType.TABLET, DeviceType.DESKTOP, DeviceType.TV).forEach { deviceType ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = currentDeviceType == deviceType,
                                    onClick = { onDeviceTypeChange(deviceType) },
                                    role = Role.RadioButton
                                )
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = currentDeviceType == deviceType,
                                onClick = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = deviceType.displayName,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                
                HorizontalDivider()
                
                // Transfer options
                Text(
                    text = localize(Res.string.transfer_options),
                    style = MaterialTheme.typography.labelLarge
                )
                
                // Sync library
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = syncLibrary,
                        onCheckedChange = onSyncLibraryChange
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(localize(Res.string.library), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            localize(Res.string.sync_books_and_categories),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                // Sync reading progress
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = syncReadingProgress,
                        onCheckedChange = onSyncReadingProgressChange
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(localize(Res.string.reading_progress), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            localize(Res.string.sync_where_you_left_off_reading),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                // Sync downloaded chapters
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = syncDownloadedChapters,
                        onCheckedChange = onSyncDownloadedChaptersChange
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(localize(Res.string.downloaded_chapters_1), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            localize(Res.string.sync_downloaded_chapter_content),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                // Sync settings
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = syncSettings,
                        onCheckedChange = onSyncSettingsChange
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(localize(Res.string.settings), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            localize(Res.string.sync_app_preferences),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onSave) {
                Text(localize(Res.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(localize(Res.string.cancel))
            }
        }
    )
}
