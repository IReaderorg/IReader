@file:Suppress("PackageNaming")
package ireader.presentation.ui.home.library.updateerrors

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import ireader.core.icons.Icons
import ireader.core.icons.outlined.Delete
import ireader.core.icons.outlined.DeleteSweep
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.library_update_errors
import ireader.i18n.resources.library_update_errors_count
import ireader.i18n.resources.no_library_update_errors
import ireader.presentation.ui.component.IScaffold
import ireader.presentation.ui.component.reusable_composable.TopAppBarBackButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryUpdateErrorsScreen(
    vm: LibraryUpdateErrorsViewModel,
    onBack: () -> Unit,
    onBookClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val errors by vm.errors.collectAsState()
    val grouped = errors.groupBy { it.message }

    IScaffold(
        modifier = modifier,
        topBar = { scrollBehavior ->
            TopAppBar(
                scrollBehavior = scrollBehavior,
                title = {
                    Text(text = localize(Res.string.library_update_errors_count, errors.size))
                },
                navigationIcon = { TopAppBarBackButton(onClick = onBack) },
                actions = {
                    if (errors.isNotEmpty()) {
                        IconButton(onClick = { vm.clearAll() }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteSweep,
                                contentDescription = localize(Res.string.library_update_errors)
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (errors.isEmpty()) {
            EmptyUpdateErrors(Modifier.padding(padding).fillMaxSize())
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                grouped.forEach { (message, itemsForMessage) ->
                    item(key = "h:$message") {
                        ErrorGroupHeader(message = message, count = itemsForMessage.size)
                    }
                    items(itemsForMessage, key = { "e:${it.bookId}:${it.timestamp}" }) { record ->
                        ErrorRow(
                            title = record.bookTitle,
                            onClick = { onBookClick(record.bookId) },
                            onDelete = { vm.remove(listOf(record.bookId)) },
                        )
                    }
                    item(key = "d:$message") {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyUpdateErrors(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = localize(Res.string.no_library_update_errors),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
private fun ErrorGroupHeader(message: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun ErrorRow(
    title: String,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
        }
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Outlined.Delete,
                contentDescription = null
            )
        }
    }
}
