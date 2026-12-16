package ireader.presentation.ui.settings.sync

import ireader.presentation.core.LocalNavigator

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.ArrowBack
import ireader.core.icons.automirrored.filled.TrendingUp
import ireader.core.icons.filled.Book
import ireader.core.icons.filled.Check
import ireader.core.icons.filled.Cloud
import ireader.core.icons.filled.CloudSync
import ireader.core.icons.filled.ContentCopy
import ireader.core.icons.filled.Delete
import ireader.core.icons.filled.Download
import ireader.core.icons.filled.ExpandLess
import ireader.core.icons.filled.ExpandMore
import ireader.core.icons.filled.Info
import ireader.core.icons.filled.Key
import ireader.core.icons.filled.Link
import ireader.core.icons.filled.People
import ireader.core.icons.filled.Save
import ireader.core.icons.filled.Share
import ireader.core.icons.filled.Star
import ireader.core.icons.filled.Sync
import ireader.core.icons.filled.TrendingUp
import ireader.core.icons.filled.Visibility
import ireader.core.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.component.components.Toolbar
import org.koin.compose.koinInject
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.i18n.resources.*
import ireader.i18n.resources.Res
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import kotlinx.coroutines.launch
import ireader.domain.utils.extensions.currentTimeToLong
import ireader.presentation.core.safePopBackStack
import ireader.i18n.localize


@Composable
internal fun DatabaseSchemaCard() {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    var expanded by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = localizeHelper.localize(Res.string.database_schema),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Collapse" else "Expand"
                    )
                }
            }
            
            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = localizeHelper.localize(Res.string.required_tables),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                SchemaTable(
                    tableName = "sync_manifest (Document Store)",
                    columns = listOf(
                        "user_id (text, primary key)",
                        "manifest (jsonb, lossless sync data)",
                        "updated_at (bigint, timestamp)"
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                SchemaTable(
                    tableName = "synced_books (Relational View)",
                    columns = listOf(
                        "user_id (text)",
                        "book_id (text)",
                        "source_id (bigint)",
                        "title (text)",
                        "book_url (text)",
                        "author (text)",
                        "description (text)",
                        "genres (text)",
                        "status (bigint)",
                        "cover_url (text)",
                        "favorite (boolean)",
                        "last_read (bigint)",
                        "updated_at (timestamp)",
                        "PRIMARY KEY (user_id, book_id)"
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                SchemaTable(
                    tableName = "reading_progress (Relational View)",
                    columns = listOf(
                        "user_id (text)",
                        "book_id (text)",
                        "last_chapter_slug (text)",
                        "last_scroll_position (float)",
                        "updated_at (bigint)",
                        "PRIMARY KEY (user_id, book_id)"
                    )
                )
            }
        }
    }
}

@Composable
internal fun SchemaTable(tableName: String, columns: List<String>) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = tableName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            columns.forEach { column ->
                Text(
                    text = "� $column",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 8.dp, top = 2.dp)
                )
            }
        }
    }
}

@Composable
internal fun MultiEndpointCard(
    useMultiEndpoint: Boolean,
    booksUrl: String,
    booksApiKey: String,
    progressUrl: String,
    progressApiKey: String,
    reviewsUrl: String,
    reviewsApiKey: String,
    communityUrl: String,
    communityApiKey: String,
    onUseMultiEndpointChanged: (Boolean) -> Unit,
    onBooksUrlChanged: (String) -> Unit,
    onBooksApiKeyChanged: (String) -> Unit,
    onProgressUrlChanged: (String) -> Unit,
    onProgressApiKeyChanged: (String) -> Unit,
    onReviewsUrlChanged: (String) -> Unit,
    onReviewsApiKeyChanged: (String) -> Unit,
    onCommunityUrlChanged: (String) -> Unit,
    onCommunityApiKeyChanged: (String) -> Unit,
    onSave: () -> Unit
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = localizeHelper.localize(Res.string.multi_endpoint_configuration),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = localizeHelper.localize(Res.string.use_separate_supabase_projects_for),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Switch(
                    checked = useMultiEndpoint,
                    onCheckedChange = onUseMultiEndpointChanged
                )
            }
            
            if (useMultiEndpoint) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(16.dp))
                
                // Books Endpoint
                EndpointSection(
                    title = localizeHelper.localize(Res.string.books_endpoint),
                    description = "Separate project for book sync data",
                    icon = Icons.Default.Book,
                    url = booksUrl,
                    apiKey = booksApiKey,
                    onUrlChanged = onBooksUrlChanged,
                    onApiKeyChanged = onBooksApiKeyChanged
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Progress Endpoint
                EndpointSection(
                    title = localizeHelper.localize(Res.string.progress_endpoint),
                    description = "Separate project for reading progress",
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    url = progressUrl,
                    apiKey = progressApiKey,

                    onUrlChanged = onProgressUrlChanged,
                    onApiKeyChanged = onProgressApiKeyChanged
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Reviews Endpoint (Future)
                EndpointSection(
                    title = localizeHelper.localize(Res.string.reviews_endpoint),
                    description = "Coming soon - Reviews and ratings",
                    icon = Icons.Default.Star,
                    url = reviewsUrl,
                    apiKey = reviewsApiKey,
                    onUrlChanged = onReviewsUrlChanged,
                    onApiKeyChanged = onReviewsApiKeyChanged,
                    enabled = false,
                    badge = "Coming Soon"
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Community Endpoint (Future)
                EndpointSection(
                    title = localizeHelper.localize(Res.string.community_endpoint),
                    description = "Coming soon - Social features",
                    icon = Icons.Default.People,
                    url = communityUrl,
                    apiKey = communityApiKey,
                    onUrlChanged = onCommunityUrlChanged,
                    onApiKeyChanged = onCommunityApiKeyChanged,
                    enabled = false,
                    badge = "Coming Soon"
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = onSave,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(localizeHelper.localize(Res.string.save_multi_endpoint_configuration))
                }
            }
        }
    }
}

@Composable
internal fun EndpointSection(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    url: String,
    apiKey: String,
    onUrlChanged: (String) -> Unit,
    onApiKeyChanged: (String) -> Unit,
    enabled: Boolean = true,
    badge: String? = null
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    var showApiKey by remember { mutableStateOf(false) }
    
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            badge?.let {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.tertiary
                ) {
                    Text(
                        text = it,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiary
                    )
                }
            }
        }
        
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 28.dp)
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = url,
            onValueChange = onUrlChanged,
            label = { Text(localizeHelper.localize(Res.string.url_1)) },
            placeholder = { Text("https://$title-project.supabase.co") },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                disabledTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            )
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = apiKey,
            onValueChange = onApiKeyChanged,
            label = { Text(localizeHelper.localize(Res.string.api_key)) },
            placeholder = { Text(localizeHelper.localize(Res.string.eyjhbgcioijiuzi1niisinr5cci6ikpxvcj9)) },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            trailingIcon = {
                IconButton(onClick = { showApiKey = !showApiKey }) {
                    Icon(
                        imageVector = if (showApiKey) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = if (showApiKey) "Hide" else "Show"
                    )
                }
            },
            visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                disabledTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            )
        )
    }
}

@Composable
internal fun MultiProjectCard(
    authUrl: String,
    authApiKey: String,
    readingUrl: String,
    readingApiKey: String,
    libraryUrl: String,
    libraryApiKey: String,
    bookReviewsUrl: String,
    bookReviewsApiKey: String,
    chapterReviewsUrl: String,
    chapterReviewsApiKey: String,
    badgesUrl: String,
    badgesApiKey: String,
    analyticsUrl: String,
    analyticsApiKey: String,
    onAuthUrlChanged: (String) -> Unit,
    onAuthApiKeyChanged: (String) -> Unit,
    onReadingUrlChanged: (String) -> Unit,
    onReadingApiKeyChanged: (String) -> Unit,
    onLibraryUrlChanged: (String) -> Unit,
    onLibraryApiKeyChanged: (String) -> Unit,
    onBookReviewsUrlChanged: (String) -> Unit,
    onBookReviewsApiKeyChanged: (String) -> Unit,
    onChapterReviewsUrlChanged: (String) -> Unit,
    onChapterReviewsApiKeyChanged: (String) -> Unit,
    onBadgesUrlChanged: (String) -> Unit,
    onBadgesApiKeyChanged: (String) -> Unit,
    onAnalyticsUrlChanged: (String) -> Unit,
    onAnalyticsApiKeyChanged: (String) -> Unit,
    onFillAllWithSame: (String, String) -> Unit,
    onSave: () -> Unit,
    onTest: () -> Unit,
    isTesting: Boolean,
    testResult: String?
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    var quickFillUrl by remember { mutableStateOf("") }
    var quickFillKey by remember { mutableStateOf("") }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column {
                Text(
                    text = localizeHelper.localize(Res.string.supabase_configuration),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = localizeHelper.localize(Res.string.gb_total_storage_7_500mb),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Quick Fill Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Text(
                        text = localizeHelper.localize(Res.string.quick_fill_same_url_for_all_projects),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    OutlinedTextField(
                        value = quickFillUrl,
                        onValueChange = { quickFillUrl = it },
                        label = { Text(localizeHelper.localize(Res.string.supabase_url)) },
                        placeholder = { Text("https://xxx.supabase.co") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    OutlinedTextField(
                        value = quickFillKey,
                        onValueChange = { quickFillKey = it },
                        label = { Text(localizeHelper.localize(Res.string.api_key)) },
                        placeholder = { Text(localizeHelper.localize(Res.string.eyjhbgcioijiuzi1niisinr5cci6ikpxvcj9)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Button(
                        onClick = { onFillAllWithSame(quickFillUrl, quickFillKey) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = quickFillUrl.isNotEmpty() && quickFillKey.isNotEmpty()
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(localizeHelper.localize(Res.string.fill_all_projects))
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(16.dp))
                
                // Project 1 - Auth
                EndpointSection(
                    title = localizeHelper.localize(Res.string.project_1_auth),
                    description = "User authentication and profiles (500MB)",
                    icon = Icons.Default.People,
                    url = authUrl,
                    apiKey = authApiKey,
                    onUrlChanged = onAuthUrlChanged,
                    onApiKeyChanged = onAuthApiKeyChanged
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Project 2 - Reading
                EndpointSection(
                    title = localizeHelper.localize(Res.string.project_2_reading),
                    description = "Reading progress tracking (500MB)",
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    url = readingUrl,
                    apiKey = readingApiKey,

                    onUrlChanged = onReadingUrlChanged,
                    onApiKeyChanged = onReadingApiKeyChanged
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Project 3 - Library
                EndpointSection(
                    title = localizeHelper.localize(Res.string.project_3_library),
                    description = "Synced books library (500MB)",
                    icon = Icons.Default.Book,
                    url = libraryUrl,
                    apiKey = libraryApiKey,
                    onUrlChanged = onLibraryUrlChanged,
                    onApiKeyChanged = onLibraryApiKeyChanged
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Project 4 - Book Reviews
                EndpointSection(
                    title = localizeHelper.localize(Res.string.project_4_book_reviews),
                    description = "Book reviews and ratings (500MB)",
                    icon = Icons.Default.Star,
                    url = bookReviewsUrl,
                    apiKey = bookReviewsApiKey,
                    onUrlChanged = onBookReviewsUrlChanged,
                    onApiKeyChanged = onBookReviewsApiKeyChanged
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Project 5 - Chapter Reviews
                EndpointSection(
                    title = localizeHelper.localize(Res.string.project_5_chapter_reviews),
                    description = "Chapter reviews and ratings (500MB)",
                    icon = Icons.Default.Star,
                    url = chapterReviewsUrl,
                    apiKey = chapterReviewsApiKey,
                    onUrlChanged = onChapterReviewsUrlChanged,
                    onApiKeyChanged = onChapterReviewsApiKeyChanged
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Project 6 - Badges
                EndpointSection(
                    title = localizeHelper.localize(Res.string.project_6_badges),
                    description = "Badge system and payment proofs (500MB)",
                    icon = Icons.Default.Star,
                    url = badgesUrl,
                    apiKey = badgesApiKey,
                    onUrlChanged = onBadgesUrlChanged,
                    onApiKeyChanged = onBadgesApiKeyChanged
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Project 7 - Analytics
                EndpointSection(
                    title = localizeHelper.localize(Res.string.project_7_analytics),
                    description = "Leaderboard and statistics (500MB)",
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    url = analyticsUrl,
                    apiKey = analyticsApiKey,

                    onUrlChanged = onAnalyticsUrlChanged,
                    onApiKeyChanged = onAnalyticsApiKeyChanged
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                testResult?.let { result ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (result.contains("?")) 
                                MaterialTheme.colorScheme.primaryContainer 
                            else 
                                MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            text = result,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onTest,
                        modifier = Modifier.weight(1f),
                        enabled = !isTesting && authUrl.isNotBlank() && authApiKey.isNotBlank()
                    ) {
                        if (isTesting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.CloudSync, contentDescription = null)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(localizeHelper.localize(Res.string.test))
                    }
                    
                    Button(
                        onClick = onSave,
                        modifier = Modifier.weight(1f),
                        enabled = authUrl.isNotBlank() && authApiKey.isNotBlank()
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(localizeHelper.localize(Res.string.save_configuration))
                    }
                }
        }
    }
}

internal fun formatTime(timestamp: Long): String {
    val now = currentTimeToLong()
    val diff = now - timestamp
    
    return when {
        diff < 60_000 -> "Just now"
        diff < 3600_000 -> "${diff / 60_000} minutes ago"
        diff < 86400_000 -> "${diff / 3600_000} hours ago"
        else -> "${diff / 86400_000} days ago"
    }
}

@Composable
internal fun ContentSyncSelectionCard(
    syncBooks: Boolean,
    syncChapters: Boolean,
    syncChapterContent: Boolean,
    syncProgress: Boolean,
    onToggleBooks: (Boolean) -> Unit,
    onToggleChapters: (Boolean) -> Unit,
    onToggleChapterContent: (Boolean) -> Unit,
    onToggleProgress: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = localize(Res.string.sync_content_selection),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = localize(Res.string.customize_what_data_gets_uploaded_to_your_self_h),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleBooks(!syncBooks) },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        localize(Res.string.sync_books),
                        style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    Text(
                        localize(Res.string.sync_library_novels_and_book_metadata_optional),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = syncBooks, onCheckedChange = onToggleBooks)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleChapters(!syncChapters) },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        localize(Res.string.sync_chapters),
                        style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    Text(
                        localize(Res.string.sync_chapter_list_bookmarks_and_read_states),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = syncChapters, onCheckedChange = onToggleChapters)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleChapterContent(!syncChapterContent) },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        localize(Res.string.sync_chapter_content_full_text),
                        style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    Text(
                        localize(Res.string.upload_full_downloaded_chapter_bodies_default_of),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = syncChapterContent, onCheckedChange = onToggleChapterContent)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleProgress(!syncProgress) },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        localize(Res.string.sync_reading_progress),
                        style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    Text(
                        localize(Res.string.sync_active_reading_positions_and_last_read_time),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = syncProgress, onCheckedChange = onToggleProgress)
            }
        }
    }
}

@Composable
internal fun CommunityServerCard(
    useCustom: Boolean,
    customUrl: String,
    customApiKey: String,
    defaultUrl: String,
    isTesting: Boolean,
    onToggleCustom: (Boolean) -> Unit,
    onUrlChanged: (String) -> Unit,
    onApiKeyChanged: (String) -> Unit,
    onSave: () -> Unit,
    onReset: () -> Unit,
    onTest: () -> Unit
) {
    var showApiKey by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = localize(Res.string.community_leaderboard_backend),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = localize(Res.string.used_for_community_sources_translations_leaderbo),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (!useCustom) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = if (!useCustom) "Default Env" else "Custom Server",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (!useCustom) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleCustom(!useCustom) },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        localize(Res.string.use_custom_community_server),
                        style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (!useCustom) "Currently using default community server (built into app)" else "Custom community backend active",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = useCustom, onCheckedChange = onToggleCustom)
            }

            if (useCustom) {
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = customUrl,
                    onValueChange = onUrlChanged,
                    label = { Text(localize(Res.string.community_server_url)) },
                    placeholder = { Text("https://your-community-supabase.co") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = customApiKey,
                    onValueChange = onApiKeyChanged,
                    label = { Text(localize(Res.string.community_api_key_anon)) },
                    placeholder = { Text("eyJhbGciOi...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showApiKey = !showApiKey }) {
                            Icon(
                                imageVector = if (showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showApiKey) "Hide" else "Show"
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSave,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(localize(Res.string.save_server))
                    }

                    OutlinedButton(
                        onClick = onTest,
                        enabled = !isTesting,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (isTesting) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Text(localize(Res.string.test))
                        }
                    }

                    OutlinedButton(
                        onClick = onReset,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(localize(Res.string.reset))
                    }
                }
            } else if (defaultUrl.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Cloud,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Connected to app environment: ${defaultUrl.take(35)}...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
