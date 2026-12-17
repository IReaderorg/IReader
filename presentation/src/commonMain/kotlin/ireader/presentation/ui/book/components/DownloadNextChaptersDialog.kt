package ireader.presentation.ui.book.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ireader.i18n.localize
import ireader.i18n.resources.*
import ireader.i18n.resources.Res
import ireader.presentation.ui.book.viewmodel.BookDetailChapterActionsDelegate
import ireader.presentation.ui.component.components.IAlertDialog
import ireader.presentation.ui.core.theme.LocalLocalizeHelper

/**
 * Dialog for downloading next N chapters from a selected starting point.
 * 
 * Allows users to:
 * - Select a starting chapter
 * - Specify how many chapters to download
 * - Download all remaining chapters from the starting point
 */
@Composable
fun DownloadNextChaptersDialog(
    actions: BookDetailChapterActionsDelegate,
    totalChapters: Int,
    modifier: Modifier = Modifier,
    currentChapterIndex: Int = 0
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    
    if (actions.showDownloadNextChaptersDialog) {
        IAlertDialog(
            modifier = modifier,
            onDismissRequest = { actions.hideDownloadNextChaptersDialog() },
            title = {
                Text(text = localize(Res.string.download_next_chapters))
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = localize(Res.string.download_chapters_starting_from_a_specific_point) +
                               "Total available: $totalChapters chapters",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    // Start chapter input
                    OutlinedTextField(
                        value = actions.downloadNextStartChapter,
                        onValueChange = { actions.updateDownloadNextStartChapter(it) },
                        label = { Text(localize(Res.string.start_from_chapter)) },
                        placeholder = { Text((currentChapterIndex + 1).toString()) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        supportingText = { 
                            Text("Chapter number to start downloading from (1-$totalChapters)")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    // Number of chapters input
                    OutlinedTextField(
                        value = actions.downloadNextChapterCount,
                        onValueChange = { actions.updateDownloadNextChapterCount(it) },
                        label = { Text(localize(Res.string.number_of_chapters)) },
                        placeholder = { Text("10") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        supportingText = { 
                            Text(localize(Res.string.how_many_chapters_to_download_or_leave_empty_for))
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    // Quick action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Download next 5 chapters
                        OutlinedButton(
                            onClick = {
                                actions.updateDownloadNextStartChapter((currentChapterIndex + 1).toString())
                                actions.updateDownloadNextChapterCount("5")
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(localize(Res.string.next_5), style = MaterialTheme.typography.labelMedium)
                        }
                        
                        // Download next 10 chapters
                        OutlinedButton(
                            onClick = {
                                actions.updateDownloadNextStartChapter((currentChapterIndex + 1).toString())
                                actions.updateDownloadNextChapterCount("10")
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(localize(Res.string.next_10), style = MaterialTheme.typography.labelMedium)
                        }
                        
                        // Download next 20 chapters
                        OutlinedButton(
                            onClick = {
                                actions.updateDownloadNextStartChapter((currentChapterIndex + 1).toString())
                                actions.updateDownloadNextChapterCount("20")
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(localize(Res.string.next_20), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    
                    // All remaining option
                    OutlinedButton(
                        onClick = {
                            actions.updateDownloadNextStartChapter((currentChapterIndex + 1).toString())
                            actions.updateDownloadNextChapterCount("")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(localize(Res.string.all_remaining_chapters))
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { actions.downloadNextChapters() }
                ) {
                    Text(localizeHelper.localize(Res.string.download))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { actions.hideDownloadNextChaptersDialog() }
                ) {
                    Text(localizeHelper.localize(Res.string.cancel))
                }
            }
        )
    }
}
