package ireader.presentation.ui.sourcecreator

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ireader.domain.usersource.importer.ChapterRange
import ireader.domain.usersource.importer.ImportChapterRange
import ireader.domain.usersource.importer.ImportChapterRange.Result
import ireader.i18n.resources.*
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import ireader.i18n.localize
import ireader.i18n.resources.Res

@Composable
internal fun ChapterRangeDialog(onDismiss: () -> Unit, onSaved: () -> Unit) {
    val strings = requireNotNull(LocalLocalizeHelper.current)
    val importer = koinInject<ImportChapterRange>()
    val scope = rememberCoroutineScope()
    var title by rememberSaveable { mutableStateOf("") }
    var pattern by rememberSaveable { mutableStateOf("") }
    var first by rememberSaveable { mutableStateOf("1") }
    var last by rememberSaveable { mutableStateOf("") }
    var selector by rememberSaveable { mutableStateOf("") }
    var chapter by remember { mutableStateOf<Int?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val range = remember(pattern, first, last) {
        ChapterRange.parse(pattern, first.toIntOrNull() ?: -1, last.toIntOrNull() ?: -1)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.localize(Res.string.chapter_range_import)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (chapter == null) {
                    Text(
                        strings.localize(Res.string.chapter_range_tip, ChapterRange.MAX_CHAPTERS),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    OutlinedTextField(
                        value = title, onValueChange = { title = it }, singleLine = true,
                        label = { Text(strings.localize(Res.string.book_title)) },
                    )
                    OutlinedTextField(
                        value = pattern, onValueChange = { pattern = it }, maxLines = 3,
                        label = { Text(strings.localize(Res.string.chapter_range_pattern)) },
                        placeholder = { Text(strings.localize(Res.string.chapter_range_example)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = first, onValueChange = { first = it }, singleLine = true,
                            modifier = Modifier.weight(1f),
                            label = { Text(strings.localize(Res.string.chapter_range_first)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        )
                        OutlinedTextField(
                            value = last, onValueChange = { last = it }, singleLine = true,
                            modifier = Modifier.weight(1f),
                            label = { Text(strings.localize(Res.string.chapter_range_last)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        )
                    }
                    OutlinedTextField(
                        value = selector, onValueChange = { selector = it }, singleLine = true,
                        label = { Text(strings.localize(Res.string.chapter_range_css)) },
                        placeholder = { Text(localize(Res.string.article_p)) },
                    )
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                } else {
                    Text("${strings.localize(Res.string.chapter)} $chapter / $last")
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && range != null && chapter == null,
                onClick = {
                    val input = range ?: return@TextButton
                    chapter = input.numbers.first
                    scope.launch {
                        val result = try {
                            importer(title, input, selector, strings.localize(Res.string.chapter)) { chapter = it }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            Result.REQUEST_FAILED
                        }
                        when (result) {
                            Result.SAVED -> onSaved()
                            Result.DUPLICATE -> error = strings.localize(Res.string.chapter_range_duplicate)
                            Result.NO_CONTENT -> error = strings.localize(Res.string.chapter_range_empty, requireNotNull(chapter))
                            Result.TOO_LARGE -> error = strings.localize(Res.string.chapter_range_large)
                            Result.REQUEST_FAILED -> error = strings.localize(Res.string.chapter_range_failed, requireNotNull(chapter))
                        }
                        chapter = null
                    }
                },
            ) { Text(strings.localize(Res.string.import_action)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.localize(Res.string.cancel)) }
        },
    )
}
