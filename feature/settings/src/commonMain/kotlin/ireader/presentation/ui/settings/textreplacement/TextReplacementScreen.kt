package ireader.presentation.ui.settings.textreplacement

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import ireader.core.icons.Icons
import ireader.core.icons.filled.Add
import ireader.core.icons.filled.ArrowBack
import ireader.core.icons.filled.Delete
import ireader.core.icons.filled.Edit
import ireader.core.icons.filled.FileDownload
import ireader.core.icons.filled.FileUpload
import ireader.core.icons.filled.TextFields
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ireader.domain.models.entities.TextReplacement
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.add
import ireader.i18n.resources.cancel
import ireader.i18n.resources.save
import ireader.presentation.core.LocalNavigator
import ireader.presentation.core.safePopBackStack
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.component.reusable_composable.TopAppBarBackButton
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.i18n.resources.close
import ireader.i18n.resources.import_action
import ireader.i18n.resources.name
import ireader.i18n.resources.paste_json_here
import ireader.i18n.resources.retry
import ireader.i18n.resources.system_default
import ireader.i18n.resources.case_sensitive
import ireader.i18n.resources.case_sensitive_2
import ireader.i18n.resources.copy_this_json_data_to_share_or_backup_your_text
import ireader.i18n.resources.e_g_fix_khan
import ireader.i18n.resources.e_g_khaaan
import ireader.i18n.resources.e_g_khan_or_regex_pattern
import ireader.i18n.resources.export_text_replacements
import ireader.i18n.resources.find_text
import ireader.i18n.resources.import_text_replacements
import ireader.i18n.resources.leave_empty_to_remove_the_matched_text
import ireader.i18n.resources.match_exact_letter_case
import ireader.i18n.resources.no_text_replacements_yet
import ireader.i18n.resources.paste_json_data_to_import_text_replacements
import ireader.i18n.resources.regex_pattern_help
import ireader.i18n.resources.replace_with
import ireader.i18n.resources.tap_to_add_a_replacement_rule
import ireader.i18n.resources.text_replacement
import ireader.i18n.resources.text_to_search_for_supports_regex_patterns

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextReplacementScreen(
    vm: TextReplacementViewModel,
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    val navController = LocalNavigator.current
    val state by vm.state.collectAsState()
    
    var showAddDialog by remember { mutableStateOf(false) }
    var editingReplacement by remember { mutableStateOf<TextReplacement?>(null) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var exportedJson by remember { mutableStateOf("") }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(localize(Res.string.text_replacement)) },
                navigationIcon = {
                    TopAppBarBackButton(onClick = { navController?.safePopBackStack() })
                },
                actions = {
                    // Import button
                    IconButton(onClick = { showImportDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.FileDownload,
                            contentDescription = "Import"
                        )
                    }
                    // Export button
                    IconButton(onClick = {
                        vm.exportToJson { json ->
                            exportedJson = json
                            showExportDialog = true
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.FileUpload,
                            contentDescription = "Export"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = localizeHelper.localize(Res.string.add))
            }
        }
    ) { padding ->
        when (val currentState = state) {
            is TextReplacementState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            
            is TextReplacementState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = currentState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Button(onClick = { vm.loadReplacements() }) {
                            Text(localize(Res.string.retry))
                        }
                    }
                }
            }
            
            is TextReplacementState.Success -> {
                if (currentState.replacements.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                localize(Res.string.no_text_replacements_yet),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                localize(Res.string.tap_to_add_a_replacement_rule),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Header with count
                        item {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "${currentState.replacements.size} Replacement${if (currentState.replacements.size != 1) "s" else ""}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        val enabledCount = currentState.replacements.count { it.enabled }
                                        Text(
                                            text = "$enabledCount enabled",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }
                        
                        items(currentState.replacements) { replacement ->
                            TextReplacementItem(
                                replacement = replacement,
                                onToggle = { vm.toggleReplacement(replacement.id) },
                                onEdit = { editingReplacement = replacement },
                                onDelete = { vm.deleteReplacement(replacement.id) }
                            )
                        }
                    }
                }
            }
        }
    }
    
    // Add/Edit Dialog
    if (showAddDialog || editingReplacement != null) {
        TextReplacementDialog(
            replacement = editingReplacement,
            onDismiss = {
                showAddDialog = false
                editingReplacement = null
            },
            onSave = { name, findText, replaceText, caseSensitive ->
                val currentEditing = editingReplacement
                if (currentEditing != null) {
                    vm.updateReplacement(
                        currentEditing.copy(
                            name = name,
                            findText = findText,
                            replaceText = replaceText,
                            caseSensitive = caseSensitive
                        )
                    )
                } else {
                    vm.addReplacement(
                        name = name,
                        findText = findText,
                        replaceText = replaceText,
                        caseSensitive = caseSensitive
                    )
                }
                showAddDialog = false
                editingReplacement = null
            },
            validatePattern = { pattern -> vm.validateRegexPattern(pattern) },
            isRegexPattern = { pattern -> vm.isRegexPattern(pattern) },
            escapePattern = { pattern -> vm.escapeRegexPattern(pattern) }
        )
    }
    
    // Import Dialog
    if (showImportDialog) {
        ImportDialog(
            onDismiss = { showImportDialog = false },
            onImport = { json ->
                vm.importFromJson(json)
                showImportDialog = false
            }
        )
    }
    
    // Export Dialog
    if (showExportDialog) {
        ExportDialog(
            json = exportedJson,
            onDismiss = { showExportDialog = false }
        )
    }
}

@Composable
fun TextReplacementItem(
    replacement: TextReplacement,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (replacement.enabled) 
                MaterialTheme.colorScheme.surfaceVariant 
            else 
                MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = replacement.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (replacement.id < 0) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = localize(Res.string.system_default),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "\"${replacement.findText}\" → \"${replacement.replaceText}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (replacement.caseSensitive) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = localize(Res.string.case_sensitive),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                replacement.description?.let { desc ->
                    if (desc.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Switch(
                    checked = replacement.enabled,
                    onCheckedChange = { onToggle() }
                )
                if (replacement.id >= 0) { // Only allow editing/deleting user-created replacements
                    AppIconButton(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        onClick = onEdit
                    )
                    AppIconButton(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        onClick = onDelete,
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun TextReplacementDialog(
    replacement: TextReplacement?,
    onDismiss: () -> Unit,
    onSave: (name: String, findText: String, replaceText: String, caseSensitive: Boolean) -> Unit,
    validatePattern: ((String) -> String?)? = null,
    isRegexPattern: ((String) -> Boolean)? = null,
    escapePattern: ((String) -> String)? = null
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    var name by remember { mutableStateOf(replacement?.name ?: "") }
    var findText by remember { mutableStateOf(replacement?.findText ?: "") }
    var replaceText by remember { mutableStateOf(replacement?.replaceText ?: "") }
    var caseSensitive by remember { mutableStateOf(replacement?.caseSensitive ?: false) }
    
    // Real-time validation state
    var findTextError by remember { mutableStateOf<String?>(null) }
    var isRegex by remember { mutableStateOf(false) }
    
    // Validate pattern in real-time as user types
    LaunchedEffect(findText) {
        if (findText.isNotBlank() && validatePattern != null) {
            findTextError = validatePattern(findText)
            isRegex = isRegexPattern?.invoke(findText) ?: false
        } else {
            findTextError = null
            isRegex = false
        }
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (replacement == null) "Add Text Replacement" else "Edit Text Replacement")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(localize(Res.string.name)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text(localize(Res.string.e_g_fix_khan)) }
                )
                
                OutlinedTextField(
                    value = findText,
                    onValueChange = { findText = it },
                    label = { Text(localize(Res.string.find_text)) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(localize(Res.string.e_g_khan_or_regex_pattern)) },
                    isError = findTextError != null,
                    supportingText = {
                        Column {
                            val currentError = findTextError
                            if (currentError != null) {
                                Text(
                                    text = currentError,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            } else if (isRegex && findText.isNotBlank()) {
                                Text(
                                    text = "✓ Valid regex pattern",
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            } else {
                                Text(localize(Res.string.text_to_search_for_supports_regex_patterns))
                            }
                        }
                    },
                    trailingIcon = {
                        if (isRegex && findText.isNotBlank() && escapePattern != null) {
                            IconButton(
                                onClick = { findText = escapePattern(findText) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TextFields,
                                    contentDescription = "Escape special characters",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                )
                
                OutlinedTextField(
                    value = replaceText,
                    onValueChange = { replaceText = it },
                    label = { Text(localize(Res.string.replace_with)) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(localize(Res.string.e_g_khaaan)) },
                    supportingText = { Text(localize(Res.string.leave_empty_to_remove_the_matched_text)) }
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(localize(Res.string.case_sensitive_2), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            localize(Res.string.match_exact_letter_case),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = caseSensitive,
                        onCheckedChange = { caseSensitive = it }
                    )
                }
                
                // Help text for regex patterns
                if (isRegex || findText.contains("[") || findText.contains("{") || findText.contains("(")) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = localize(Res.string.regex_pattern_help),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "• Use \\{ for literal braces, \\( for literal parentheses",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "• Use \\[ for literal brackets",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "• Common patterns: .* (any chars), \\d+ (digits), \\w+ (words)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank() && findText.isNotBlank() && findTextError == null) {
                        onSave(name, findText, replaceText, caseSensitive)
                    }
                },
                enabled = name.isNotBlank() && findText.isNotBlank() && findTextError == null
            ) {
                Text(localizeHelper.localize(Res.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(localizeHelper.localize(Res.string.cancel))
            }
        }
    )
}


@Composable
fun ImportDialog(
    onDismiss: () -> Unit,
    onImport: (String) -> Unit
) {
    var jsonInput by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(localize(Res.string.import_text_replacements)) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    localize(Res.string.paste_json_data_to_import_text_replacements),
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = jsonInput,
                    onValueChange = { jsonInput = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    placeholder = { Text(localize(Res.string.paste_json_here)) },
                    maxLines = 10
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onImport(jsonInput) },
                enabled = jsonInput.isNotBlank()
            ) {
                Text(localize(Res.string.import_action))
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
fun ExportDialog(
    json: String,
    onDismiss: () -> Unit
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(localize(Res.string.export_text_replacements)) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    localize(Res.string.copy_this_json_data_to_share_or_backup_your_text),
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = json,
                    onValueChange = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    readOnly = true,
                    maxLines = 10
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(localize(Res.string.close))
            }
        }
    )
}
