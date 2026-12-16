package ireader.presentation.ui.characterart

import androidx.compose.animation.core.RepeatMode
import ireader.presentation.ui.component.animations.animateFloat
import ireader.presentation.ui.component.animations.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import ireader.presentation.ui.component.animations.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.ArrowBack
import ireader.core.icons.filled.ArrowDropDown
import ireader.core.icons.filled.AutoAwesome
import ireader.core.icons.filled.Check
import ireader.core.icons.filled.CheckCircle
import ireader.core.icons.filled.CloudUpload
import ireader.core.icons.filled.Error
import ireader.core.icons.filled.Key
import ireader.core.icons.filled.Refresh
import ireader.core.icons.filled.Visibility
import ireader.core.icons.filled.VisibilityOff
import ireader.core.icons.filled.Warning
import ireader.core.icons.outlined.AddPhotoAlternate
import ireader.core.icons.outlined.AutoAwesome
import ireader.core.icons.outlined.Image
import ireader.core.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import androidx.compose.ui.layout.ContentScale
import ireader.domain.models.characterart.ArtStyleFilter
import ireader.presentation.ui.component.isTableUi
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.i18n.resources.*
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import ireader.i18n.localize
import ireader.i18n.resources.Res

/**
 * Image source mode for upload
 */
enum class ImageSourceMode {
    PICK_FILE,      // Pick from device
    GENERATE_AI     // Generate with Gemini
}

/**
 * Default Gemini models for image generation (only image generation models)
 */
internal val defaultModels = listOf(
    GeminiModelInfo("imagen-4.0-generate-001", "Imagen 4", "Latest high quality image generation"),
    GeminiModelInfo("imagen-3.0-generate-002", "Imagen 3", "High quality image generation"),
    GeminiModelInfo("imagen-3.0-fast-generate-001", "Imagen 3 Fast", "Faster generation, slightly lower quality"),
    GeminiModelInfo("gemini-2.0-flash-preview-image-generation", "Gemini 2.0 Flash", "Multimodal image generation")
)

/**
 * Screen for uploading new character art with multi-provider AI generation support
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadCharacterArtScreen(
    onBack: () -> Unit,
    onPickImage: () -> Unit,
    onGenerateImage: (provider: AIProviderOption, apiKey: String, prompt: String, characterName: String, bookTitle: String, style: String, modelId: String?) -> Unit,
    onSubmit: (
        characterName: String,
        bookTitle: String,
        bookAuthor: String,
        description: String,
        aiModel: String,
        prompt: String,
        tags: List<String>
    ) -> Unit,
    selectedImagePath: String?,
    generatedImagePreview: ByteArray?,
    isUploading: Boolean,
    isGenerating: Boolean,
    uploadProgress: Float,
    generationError: String?,
    // Provider selection
    selectedProvider: AIProviderOption = AIProviderOption.QWEN_FAST,
    onProviderSelect: (AIProviderOption) -> Unit = {},
    // Model selection parameters
    availableModels: List<GeminiModelInfo> = defaultModels,
    selectedModel: GeminiModelInfo? = defaultModels.firstOrNull(),
    isLoadingModels: Boolean = false,
    onModelSelect: (GeminiModelInfo) -> Unit = {},
    onFetchModels: (AIProviderOption, String) -> Unit = { _, _ -> },
    // API keys for different providers
    onGeminiApiKeyChanged: (String) -> Unit = {},
    onPollinationsApiKeyChanged: (String) -> Unit = {},
    initialGeminiApiKey: String = "",
    initialPollinationsApiKey: String = "",
    // Prefilled values from chapter art generation
    prefilledBookTitle: String = "",
    prefilledChapterTitle: String = "",
    prefilledPrompt: String = "",
    modifier: Modifier = Modifier,
    paddingValues: PaddingValues = PaddingValues()
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    val isWideScreen = isTableUi()
    val scrollState = rememberScrollState()
    
    // Initialize with prefilled values if provided
    var characterName by remember { mutableStateOf("") }
    var bookTitle by remember { mutableStateOf(prefilledBookTitle) }
    var bookAuthor by remember { mutableStateOf("") }
    var description by remember { mutableStateOf(if (prefilledChapterTitle.isNotBlank()) "From chapter: $prefilledChapterTitle" else "") }
    var aiModel by remember { mutableStateOf("") }
    var prompt by remember { mutableStateOf(prefilledPrompt) }
    var selectedTags by remember { mutableStateOf<List<ArtStyleFilter>>(emptyList()) }
    
    // AI generation state - supports multiple providers
    var imageSourceMode by remember { mutableStateOf(ImageSourceMode.PICK_FILE) }
    var currentProvider by remember(selectedProvider) { mutableStateOf(selectedProvider) }
    var geminiApiKey by remember(initialGeminiApiKey) { mutableStateOf(initialGeminiApiKey) }
    var pollinationsApiKey by remember(initialPollinationsApiKey) { mutableStateOf(initialPollinationsApiKey) }
    var generationPrompt by remember { mutableStateOf("") }
    var selectedStyle by remember { mutableStateOf("digital art") }
    var showApiKeyDialog by remember { mutableStateOf(false) }
    var showProviderSelector by remember { mutableStateOf(false) }
    
    val hasImage = selectedImagePath != null || generatedImagePreview != null
    val isFormValid = characterName.isNotBlank() && 
                      bookTitle.isNotBlank() && 
                      hasImage
    
    // Get platform context for save-to-gallery
    val platformContext = coil3.compose.LocalPlatformContext.current
    val saveScope = rememberCoroutineScope()
    
    // Get current API key based on provider
    val currentApiKey = when (currentProvider) {
        AIProviderOption.GEMINI -> geminiApiKey
        AIProviderOption.POLLINATIONS -> pollinationsApiKey
        AIProviderOption.QWEN_FAST -> "" // No API key needed
    }
    
    // API Key dialog - supports multiple providers
    if (showApiKeyDialog) {
        MultiProviderApiKeyDialog(
            provider = currentProvider,
            currentKey = currentApiKey,
            onDismiss = { showApiKeyDialog = false },
            onSave = { key ->
                when (currentProvider) {
                    AIProviderOption.GEMINI -> {
                        geminiApiKey = key
                        onGeminiApiKeyChanged(key)
                    }
                    AIProviderOption.POLLINATIONS -> {
                        pollinationsApiKey = key
                        onPollinationsApiKeyChanged(key)
                    }
                    AIProviderOption.QWEN_FAST -> {
                        // No API key needed for Qwen Fast
                    }
                }
                // Fetch models when API key is set
                if (key.isNotBlank()) {
                    onFetchModels(currentProvider, key)
                }
                showApiKeyDialog = false
            }
        )
    }
    Scaffold { paddingValues ->
        Scaffold(
            modifier = modifier.padding(paddingValues),
            topBar = {
                UploadTopBar(onBack = onBack)
            }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(scrollState)
                        .padding(horizontal = if (isWideScreen) 48.dp else 16.dp)
                        .padding(bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Spacer(Modifier.height(8.dp))

                    // Image source toggle
                    ImageSourceToggle(
                        selectedMode = imageSourceMode,
                        onModeChange = { imageSourceMode = it }
                    )

                    Spacer(Modifier.height(12.dp))

                    // Image section based on mode
                    when (imageSourceMode) {
                        ImageSourceMode.PICK_FILE -> {
                            ImagePickerSection(
                                selectedImagePath = selectedImagePath,
                                onPickImage = onPickImage,
                                isWideScreen = isWideScreen
                            )
                        }

                        ImageSourceMode.GENERATE_AI -> {
                            AIGeneratorSection(
                                provider = currentProvider,
                                apiKey = currentApiKey,
                                prompt = generationPrompt,
                                characterName = characterName,
                                bookTitle = bookTitle,
                                selectedStyle = selectedStyle,
                                selectedModel = selectedModel,
                                availableModels = availableModels,
                                isLoadingModels = isLoadingModels,
                                generatedPreview = generatedImagePreview,
                                isGenerating = isGenerating,
                                error = generationError,
                                onProviderClick = { showProviderSelector = true },
                                onApiKeyClick = { showApiKeyDialog = true },
                                onPromptChange = { generationPrompt = it },
                                onStyleChange = { selectedStyle = it },
                                onModelSelect = onModelSelect,
                                onFetchModels = { onFetchModels(currentProvider, currentApiKey) },
                                onGenerate = {
                                    val canGenerate = !currentProvider.requiresApiKey || currentApiKey.isNotBlank()
                                    if (canGenerate && generationPrompt.isNotBlank()) {
                                        onGenerateImage(
                                            currentProvider,
                                            currentApiKey,
                                            generationPrompt,
                                            characterName,
                                            bookTitle,
                                            selectedStyle,
                                            selectedModel?.id
                                        )
                                        // Auto-fill AI model with provider and model name
                                        aiModel = "${currentProvider.displayName} - ${selectedModel?.displayName ?: "Default"}"
                                        prompt = generationPrompt
                                    }
                                },
                                onSaveToGallery = if (generatedImagePreview != null) {
                                    {
                                        saveScope.launch {
                                            saveImageToGallery(platformContext, generatedImagePreview)
                                        }
                                    }
                                } else null,
                                isWideScreen = isWideScreen
                            )
                            
                            // Provider selector dropdown
                            if (showProviderSelector) {
                                ProviderSelectorDialog(
                                    currentProvider = currentProvider,
                                    onProviderSelect = { provider ->
                                        currentProvider = provider
                                        onProviderSelect(provider)
                                        onFetchModels(provider, when (provider) {
                                            AIProviderOption.GEMINI -> geminiApiKey
                                            AIProviderOption.POLLINATIONS -> pollinationsApiKey
                                            AIProviderOption.QWEN_FAST -> ""
                                        })
                                        showProviderSelector = false
                                    },
                                    onDismiss = { showProviderSelector = false }
                                )
                            }
                        }
                    }

                    // Character info section
                    SectionCard(title = localizeHelper.localize(Res.string.character_info), icon = "👤") {
                        OutlinedTextField(
                            value = characterName,
                            onValueChange = { characterName = it },
                            label = { Text(localizeHelper.localize(Res.string.character_name)) },
                            placeholder = { Text(localizeHelper.localize(Res.string.eg_harry_potter)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text(localizeHelper.localize(Res.string.description)) },
                            placeholder = { Text(localizeHelper.localize(Res.string.brief_description_of_the_character)) },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Book info section
                    SectionCard(title = localizeHelper.localize(Res.string.book_info), icon = "📚") {
                        OutlinedTextField(
                            value = bookTitle,
                            onValueChange = { bookTitle = it },
                            label = { Text(localizeHelper.localize(Res.string.book_title_1)) },
                            placeholder = { Text(localizeHelper.localize(Res.string.eg_harry_potter_and_the_sorcerers_stone)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = bookAuthor,
                            onValueChange = { bookAuthor = it },
                            label = { Text(localizeHelper.localize(Res.string.author)) },
                            placeholder = { Text(localizeHelper.localize(Res.string.eg_jk_rowling)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // AI info section
                    SectionCard(title = localizeHelper.localize(Res.string.ai_generation_info), icon = "🤖") {
                        OutlinedTextField(
                            value = aiModel,
                            onValueChange = { aiModel = it },
                            label = { Text(localizeHelper.localize(Res.string.ai_model_used)) },
                            placeholder = { Text(localizeHelper.localize(Res.string.eg_midjourney_dall_e_stable_diffusion)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = prompt,
                            onValueChange = { prompt = it },
                            label = { Text(localizeHelper.localize(Res.string.prompt_used)) },
                            placeholder = { Text(localizeHelper.localize(Res.string.share_the_prompt_you_used_optional)) },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Style tags section
                    // Cache filtered styles to avoid filtering on every recomposition
                    val availableStyles = remember { ArtStyleFilter.entries.filter { it != ArtStyleFilter.ALL } }
                    
                    SectionCard(title = localizeHelper.localize(Res.string.art_style), icon = "🎨") {
                        Text(
                            text = localizeHelper.localize(Res.string.select_applicable_styles),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(Modifier.height(8.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(availableStyles, key = { it.name }) { style ->
                                val isSelected = style in selectedTags
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedTags = if (isSelected) {
                                            selectedTags - style
                                        } else {
                                            selectedTags + style
                                        }
                                    },
                                    label = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(style.icon, fontSize = 14.sp)
                                            Text(style.displayName)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // Guidelines
                    GuidelinesCard()
                }

                // Bottom submit button
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        if (isUploading) {
                            LinearProgressIndicator(
                                progress = { uploadProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Uploading... ${(uploadProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        } else {
                            Button(
                                onClick = {
                                    onSubmit(
                                        characterName,
                                        bookTitle,
                                        bookAuthor,
                                        description,
                                        aiModel,
                                        prompt,
                                        selectedTags.map { it.name }
                                    )
                                },
                                enabled = isFormValid,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Default.CloudUpload, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    localize(Res.string.submit_for_review),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UploadTopBar(onBack: () -> Unit) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = localizeHelper.localize(Res.string.back))
            }
            
            Spacer(Modifier.width(8.dp))
            
            Text("✨", fontSize = 28.sp)
            
            Spacer(Modifier.width(12.dp))
            
            Column {
                Text(
                    text = localizeHelper.localize(Res.string.upload_character_art),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = localizeHelper.localize(Res.string.share_your_ai_generated_art),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ImagePickerSection(
    selectedImagePath: String?,
    onPickImage: () -> Unit,
    isWideScreen: Boolean
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    val hasImage = selectedImagePath != null
    val height = if (isWideScreen) 300.dp else 220.dp
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clickable(onClick = onPickImage),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (hasImage)
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            else
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (!hasImage) {
                        Modifier.border(
                            width = 2.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(20.dp)
                        )
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            if (hasImage) {
                // Show selected image preview
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = localizeHelper.localize(Res.string.image_selected),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    TextButton(onClick = onPickImage) {
                        Text(localizeHelper.localize(Res.string.change_image))
                    }
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(24.dp)
                ) {
                    val infiniteTransition = rememberInfiniteTransition(label = localizeHelper.localize(Res.string.pulse))
                    val scale by infiniteTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = 1.1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1000),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = localizeHelper.localize(Res.string.iconpulse)
                    )
                    
                    Icon(
                        Icons.Outlined.AddPhotoAlternate,
                        contentDescription = null,
                        modifier = Modifier
                            .size(64.dp)
                            .graphicsLayer { scaleX = scale; scaleY = scale },
                        tint = MaterialTheme.colorScheme.primary
                    )
                    
                    Spacer(Modifier.height(16.dp))
                    
                    Text(
                        text = localizeHelper.localize(Res.string.tap_to_select_image),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    
                    Spacer(Modifier.height(8.dp))
                    
                    Text(
                        text = localizeHelper.localize(Res.string.png_jpg_up_to_10mbnrecommended_1024x1024_or_higher),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
internal fun SectionCard(
    title: String,
    icon: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Text(icon, fontSize = 20.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            content()
        }
    }
}

@Composable
private fun GuidelinesCard() {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("📋", fontSize = 20.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = localizeHelper.localize(Res.string.submission_guidelines),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            Spacer(Modifier.height(12.dp))
            
            val guidelines = listOf(
                "✓ Only AI-generated art is allowed",
                "✓ Character must be from a book/novel",
                "✓ No NSFW or inappropriate content",
                "✓ You must have rights to share the image",
                "✓ Art will be reviewed before publishing"
            )
            
            guidelines.forEach { guideline ->
                Text(
                    text = guideline,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}

// Extension for dashed border (simplified)
internal fun Modifier.dashedBorder(
    width: Dp,
    color: Color,
    shape: RoundedCornerShape
) = this.border(width, color, shape)

/**
 * Toggle between file picker and AI generation
 */
@Composable
private fun ImageSourceToggle(
    selectedMode: ImageSourceMode,
    onModeChange: (ImageSourceMode) -> Unit
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Pick from device
            ToggleOption(
                icon = Icons.Outlined.Image,
                label = localizeHelper.localize(Res.string.pick_image),
                emoji = "📁",
                isSelected = selectedMode == ImageSourceMode.PICK_FILE,
                onClick = { onModeChange(ImageSourceMode.PICK_FILE) },
                modifier = Modifier.weight(1f)
            )
            
            // Generate with AI
            ToggleOption(
                icon = Icons.Outlined.AutoAwesome,
                label = localizeHelper.localize(Res.string.generate_ai),
                emoji = "✨",
                isSelected = selectedMode == ImageSourceMode.GENERATE_AI,
                onClick = { onModeChange(ImageSourceMode.GENERATE_AI) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ToggleOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    emoji: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected)
            MaterialTheme.colorScheme.primaryContainer
        else
            Color.Transparent,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(emoji, fontSize = 18.sp)
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected)
                    MaterialTheme.colorScheme.onPrimaryContainer
                else
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Overload for backward compatibility (without AI generation features)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadCharacterArtScreen(
    onBack: () -> Unit,
    onPickImage: () -> Unit,
    onSubmit: (
        characterName: String,
        bookTitle: String,
        bookAuthor: String,
        description: String,
        aiModel: String,
        prompt: String,
        tags: List<String>
    ) -> Unit,
    selectedImagePath: String?,
    isUploading: Boolean,
    uploadProgress: Float,
    modifier: Modifier = Modifier,
    paddingValues: PaddingValues = PaddingValues()
) {
    UploadCharacterArtScreen(
        onBack = onBack,
        onPickImage = onPickImage,
        onGenerateImage = { _, _, _, _, _, _, _ -> },
        onSubmit = onSubmit,
        selectedImagePath = selectedImagePath,
        generatedImagePreview = null,
        isUploading = isUploading,
        isGenerating = false,
        uploadProgress = uploadProgress,
        generationError = null,
        selectedProvider = AIProviderOption.QWEN_FAST,
        onProviderSelect = {},
        availableModels = defaultModels,
        selectedModel = defaultModels.firstOrNull(),
        isLoadingModels = false,
        onModelSelect = {},
        onFetchModels = { _, _ -> },
        onGeminiApiKeyChanged = {},
        onPollinationsApiKeyChanged = {},
        initialGeminiApiKey = "",
        initialPollinationsApiKey = "",
        modifier = modifier,
        paddingValues = paddingValues
    )
}
