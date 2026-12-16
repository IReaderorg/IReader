package ireader.presentation.ui.sync.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ireader.domain.models.sync.SyncStatus
import ireader.presentation.ui.sync.SyncErrorMapper
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.connecting_2
import ireader.i18n.resources.discovering_devices
import ireader.i18n.resources.ready_to_sync
import ireader.i18n.resources.start_discovery_to_find_nearby_devices_and_begin
import ireader.i18n.resources.sync_completed
import ireader.i18n.resources.sync_failed

/**
 * Composable that displays the current sync status.
 * 
 * Shows different UI based on the sync status (connecting, syncing, completed, failed).
 * Follows Material Design 3 guidelines with proper status indication.
 * 
 * @param syncStatus Current sync status
 * @param modifier Optional modifier for the card
 */
@Composable
fun SyncStatusCard(
    syncStatus: SyncStatus,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = when (syncStatus) {
                is SyncStatus.Failed -> MaterialTheme.colorScheme.errorContainer
                is SyncStatus.Completed -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            when (syncStatus) {
                is SyncStatus.Idle -> {
                    SyncStatusIdle()
                }
                
                is SyncStatus.Discovering -> {
                    SyncStatusDiscovering()
                }
                
                is SyncStatus.Connecting -> {
                    SyncStatusConnecting(syncStatus)
                }
                
                is SyncStatus.Syncing -> {
                    SyncStatusSyncing(syncStatus)
                }
                
                is SyncStatus.Completed -> {
                    SyncStatusCompleted(syncStatus)
                }
                
                is SyncStatus.Failed -> {
                    SyncStatusFailed(syncStatus)
                }
            }
        }
    }
}

@Composable
private fun SyncStatusIdle() {
    Column {
        Text(
            text = localize(Res.string.ready_to_sync),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = localize(Res.string.start_discovery_to_find_nearby_devices_and_begin),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SyncStatusDiscovering() {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(24.dp)
        )
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Text(
            text = localize(Res.string.discovering_devices),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SyncStatusConnecting(status: SyncStatus.Connecting) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(24.dp)
        )
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column {
            Text(
                text = localize(Res.string.connecting_2),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Text(
                text = status.deviceName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SyncStatusSyncing(status: SyncStatus.Syncing) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Syncing with ${status.deviceName}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Text(
                text = "${(status.progress * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        LinearProgressIndicator(
            progress = { status.progress },
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = status.currentItem,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SyncStatusCompleted(status: SyncStatus.Completed) {
    Column {
        Text(
            text = localize(Res.string.sync_completed),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Synced ${status.syncedItems} items with ${status.deviceName} in ${formatDuration(status.duration)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun SyncStatusFailed(status: SyncStatus.Failed) {
    val errorInfo = SyncErrorMapper.mapError(status.error, status.deviceName)
    
    Column {
        Text(
            text = localize(Res.string.sync_failed),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onErrorContainer
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = if (status.deviceName != null) {
                "Failed to sync with ${status.deviceName}: ${errorInfo.message}"
            } else {
                "Sync failed: ${errorInfo.message}"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer
        )
        
        if (errorInfo.suggestion != null) {
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = errorInfo.suggestion,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
            )
        }
    }
}

/**
 * Formats duration in milliseconds to a human-readable string.
 */
private fun formatDuration(durationMs: Long): String {
    val seconds = durationMs / 1000
    return when {
        seconds < 60 -> "${seconds}s"
        seconds < 3600 -> "${seconds / 60}m ${seconds % 60}s"
        else -> "${seconds / 3600}h ${(seconds % 3600) / 60}m"
    }
}
