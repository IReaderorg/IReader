package ireader.presentation.ui.quote

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import ireader.core.icons.Icons
import ireader.core.icons.filled.Book
import ireader.core.icons.filled.FormatQuote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ireader.domain.models.quote.QuoteCardConstants
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.author_optional
import ireader.i18n.resources.book_title
import ireader.i18n.resources.cancel
import ireader.i18n.resources.create_quote
import ireader.i18n.resources.enter_author_name_2
import ireader.i18n.resources.enter_book_title_2
import ireader.i18n.resources.enter_your_favorite_quote
import ireader.i18n.resources.minimum_10_characters_required
import ireader.i18n.resources.quote_text_2
import ireader.i18n.resources.save_quote

/**
 * Dialog for creating a new quote manually (without book context)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuoteCreationDialog(
    onDismiss: () -> Unit,
    onSave: (text: String, bookTitle: String, author: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var quoteText by remember { mutableStateOf("") }
    var bookTitle by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Default.FormatQuote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(localize(Res.string.create_quote), style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Quote text input
                OutlinedTextField(
                    value = quoteText,
                    onValueChange = { quoteText = it },
                    label = { Text(localize(Res.string.quote_text_2)) },
                    placeholder = { Text(localize(Res.string.enter_your_favorite_quote)) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(12.dp),
                    supportingText = {
                        Text(
                            "${quoteText.length} characters",
                            color = if (quoteText.length < 10 && quoteText.isNotEmpty()) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                )
                
                // Book title input
                OutlinedTextField(
                    value = bookTitle,
                    onValueChange = { bookTitle = it },
                    label = { Text(localize(Res.string.book_title)) },
                    placeholder = { Text(localize(Res.string.enter_book_title_2)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = {
                        Icon(Icons.Default.Book, contentDescription = null)
                    }
                )
                
                // Author input (optional)
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text(localize(Res.string.author_optional)) },
                    placeholder = { Text(localize(Res.string.enter_author_name_2)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                
                // Info text
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("💡", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            localize(Res.string.minimum_10_characters_required),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(quoteText, bookTitle, author)
                    onDismiss()
                },
                enabled = quoteText.length >= QuoteCardConstants.MIN_QUOTE_LENGTH && bookTitle.isNotBlank(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(localize(Res.string.save_quote), fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(localize(Res.string.cancel))
            }
        }
    )
}
