package ireader.presentation.ui.home.library.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ireader.core.http.HttpClients
import ireader.core.io.FileSystem
import ireader.domain.usecases.opds.OpdsAction
import ireader.domain.usecases.opds.OpdsEntry
import ireader.domain.usecases.opds.OpdsLibrary
import ireader.domain.usecases.opds.OpdsPage
import ireader.i18n.localize
import ireader.i18n.resources.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
internal fun OpdsDialog(
    onImport: suspend (OpdsLibrary, OpdsEntry) -> Unit,
    onDismiss: () -> Unit,
) {
    val clients = koinInject<HttpClients>()
    val files = koinInject<FileSystem>()
    val library = remember(clients, files) { OpdsLibrary(clients.default, files) }
    val scope = rememberCoroutineScope()
    var address by rememberSaveable { mutableStateOf("") }
    var current by remember { mutableStateOf<OpdsPage?>(null) }
    val history = remember { mutableStateListOf<String>() }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val added = remember { mutableStateListOf<String>() }
    val loadError = localize(Res.string.opds_load_failed)
    val importError = localize(Res.string.opds_import_failed)
    val success = localize(Res.string.opds_imported)

    fun open(url: String, book: OpdsEntry? = null, back: Boolean = false) {
        if (busy) return
        busy = true
        message = null
        scope.launch {
            try {
                if (book == null) {
                    val result = library.browse(url.trim())
                    if (back) history.removeAt(history.lastIndex)
                    else if (current != null) history.add(address)
                    address = url.trim()
                    current = result
                } else {
                    onImport(library, book)
                    added.add(book.url)
                    message = success
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                message = if (book == null) loadError else importError
            } finally {
                busy = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(current?.title?.takeIf { it.isNotBlank() } ?: localize(Res.string.opds_catalog),
                maxLines = 2, overflow = TextOverflow.Ellipsis)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                message?.let { Text(it, color = if (it == success) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error) }
                val page = current
                if (page == null) {
                    Text(localize(Res.string.opds_url_hint))
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        enabled = !busy,
                        singleLine = true,
                        label = { Text(localize(Res.string.opds_catalog_url)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(enabled = !busy && address.isNotBlank(), onClick = { open(address) }) {
                        Text(localize(Res.string.opds_open_catalog))
                    }
                } else {
                    LazyColumn(Modifier.heightIn(max = 410.dp)) {
                        if (page.entries.isEmpty()) item { Text(localize(Res.string.opds_empty)) }
                        items(page.entries) { entry ->
                            val browse = entry.action == OpdsAction.BROWSE
                            val imported = entry.url in added
                            ListItem(
                                headlineContent = { Text(entry.title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                                supportingContent = if (browse) null else ({
                                    Text(if (imported) success else listOf(entry.author, entry.action.name)
                                        .filter(String::isNotBlank).joinToString(" · "))
                                }),
                                trailingContent = {
                                    if (browse) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
                                    else if (!imported) Icon(Icons.Outlined.Download, localize(Res.string.download))
                                },
                                modifier = Modifier.clickable(enabled = !busy && !imported) {
                                    open(entry.url, if (browse) null else entry)
                                }
                            )
                        }
                        page.next?.let { next ->
                            item {
                                TextButton(enabled = !busy, onClick = { open(next) }) { Text(localize(Res.string.opds_next_page)) }
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            if (current != null) TextButton(enabled = !busy, onClick = {
                message = null
                if (history.isEmpty()) current = null else open(history.last(), back = true)
            }) { Text(localize(Res.string.opds_previous)) }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(localize(Res.string.close)) } }
    )
}
