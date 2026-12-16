package ireader.presentation.ui.sync.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.MenuBook
import ireader.core.icons.automirrored.filled.Send
import ireader.core.icons.filled.Bookmark
import ireader.core.icons.filled.BookmarkBorder
import ireader.core.icons.filled.DownloadDone
import ireader.core.icons.filled.Settings
import ireader.core.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ireader.domain.models.sync.DiscoveredDevice
import ireader.domain.models.sync.SyncTransferScope
import ireader.domain.models.sync.TransferPreset
import ireader.presentation.ui.component.components.IAlertDialog
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.cancel
import ireader.i18n.resources.library
import ireader.i18n.resources.progress
import ireader.i18n.resources.choose_what_to_transfer
import ireader.i18n.resources.everything
import ireader.i18n.resources.send_via_quick_share

/**
 * Quick Share / ShareMe style modal sheet for choosing exactly what to transfer
 * to the target device (e.g. Everything vs Progress vs Downloaded Chapters).
 */
@Composable
fun QuickShareTransferSheet(
    device: DiscoveredDevice,
    initialScope: SyncTransferScope,
    isDeviceSaved: Boolean,
    onToggleSaveDevice: () -> Unit,
    onStartTransfer: (SyncTransferScope) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var scope by remember(device) { mutableStateOf(initialScope) }

    IAlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier.fillMaxWidth(),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Device Avatar Icon
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = getDeviceIcon(device.deviceInfo.deviceType),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = device.deviceInfo.deviceName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${device.deviceInfo.deviceType.displayName} • ${device.deviceInfo.ipAddress}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onToggleSaveDevice) {
                    Icon(
                        imageVector = if (isDeviceSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (isDeviceSaved) "Remove from Your Devices" else "Save to Your Devices",
                        tint = if (isDeviceSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = localize(Res.string.choose_what_to_transfer),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Transfer Presets Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = scope.preset == TransferPreset.EVERYTHING,
                        onClick = {
                            scope = SyncTransferScope.Everything
                        },
                        label = { Text(localize(Res.string.everything)) },
                        modifier = Modifier.weight(1f)
                    )

                    FilterChip(
                        selected = scope.preset == TransferPreset.LIBRARY_AND_PROGRESS,
                        onClick = {
                            scope = SyncTransferScope.LibraryAndProgress
                        },
                        label = { Text(localize(Res.string.library)) },
                        modifier = Modifier.weight(1f)
                    )

                    FilterChip(
                        selected = scope.preset == TransferPreset.PROGRESS_ONLY,
                        onClick = {
                            scope = SyncTransferScope.ProgressOnly
                        },
                        label = { Text(localize(Res.string.progress)) },
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider()

                // Detailed Granular Toggles
                TransferOptionItem(
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    title = "Library Books",
                    subtitle = "Books, covers, authors & categories",
                    checked = scope.transferLibrary,
                    onCheckedChange = {
                        scope = scope.copy(transferLibrary = it, preset = TransferPreset.CUSTOM)
                    }
                )

                TransferOptionItem(
                    icon = Icons.Default.DownloadDone,
                    title = "Downloaded Chapters",
                    subtitle = "Offline readable chapter content (text & images)",
                    badge = "Offline Content",
                    checked = scope.transferDownloadedChapters,
                    onCheckedChange = {
                        scope = scope.copy(transferDownloadedChapters = it, preset = TransferPreset.CUSTOM)
                    }
                )

                TransferOptionItem(
                    icon = Icons.Default.Timeline,
                    title = "Reading Progress & History",
                    subtitle = "Bookmarks, position, history, reading totals and streaks",
                    checked = scope.transferReadingProgress,
                    onCheckedChange = {
                        scope = scope.copy(transferReadingProgress = it, preset = TransferPreset.CUSTOM)
                    }
                )

                TransferOptionItem(
                    icon = Icons.Default.Settings,
                    title = "App & Reader Settings",
                    subtitle = "Theme, fonts, reader layout & preferences",
                    checked = scope.transferSettings,
                    onCheckedChange = {
                        scope = scope.copy(transferSettings = it, preset = TransferPreset.CUSTOM)
                    }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onStartTransfer(scope) },
                enabled = scope.transferLibrary || scope.transferReadingProgress || scope.transferDownloadedChapters || scope.transferSettings
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(localize(Res.string.send_via_quick_share))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(localize(Res.string.cancel))
            }
        }
    )
}

@Composable
private fun TransferOptionItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    badge: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                if (badge != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.padding(vertical = 1.dp)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
