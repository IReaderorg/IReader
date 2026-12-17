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

@Composable
fun ChapterRangeDownloadDialog(
    actions: BookDetailChapterActionsDelegate,
    totalChapters: Int,
    modifier: Modifier = Modifier
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    
    if (actions.showChapterRangeDownloadDialog) {
        IAlertDialog(
            modifier = modifier,
            onDismissRequest = { actions.hideChapterRangeDownloadDialog() },
            title = {
                Text(text = localize(Res.string.download_chapter_range))
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Enter the chapter numbers you want to download (1 to $totalChapters)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    OutlinedTextField(
                        value = actions.chapterRangeStart,
                        onValueChange = { actions.updateChapterRangeStart(it) },
                        label = { Text(localize(Res.string.start_chapter)) },
                        placeholder = { Text("1") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    OutlinedTextField(
                        value = actions.chapterRangeEnd,
                        onValueChange = { actions.updateChapterRangeEnd(it) },
                        label = { Text(localize(Res.string.end_chapter)) },
                        placeholder = { Text(totalChapters.toString()) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { actions.downloadChapterRange() }
                ) {
                    Text(localizeHelper.localize(Res.string.download))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { actions.hideChapterRangeDownloadDialog() }
                ) {
                    Text(localizeHelper.localize(Res.string.cancel))
                }
            }
        )
    }
}
