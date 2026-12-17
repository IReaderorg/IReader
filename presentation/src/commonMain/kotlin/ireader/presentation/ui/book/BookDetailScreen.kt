package ireader.presentation.ui.book

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import ireader.presentation.ui.component.animations.spring
import ireader.presentation.ui.component.animations.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ireader.core.source.Source
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.Chapter
import ireader.domain.models.BookCover
import ireader.domain.models.entities.Recommendation
import ireader.presentation.core.theme.AppThemeViewModel
import ireader.domain.preferences.prefs.ChapterDisplayMode
import ireader.domain.preferences.prefs.UiPreferences
import ireader.presentation.core.ui.TwoPanelBoxStandalone
import ireader.presentation.ui.book.components.BookReviewsIntegration
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.no_results_found
import ireader.presentation.ui.book.components.ChapterSearchField
import ireader.presentation.ui.book.components.ChapterBar
import ireader.presentation.ui.book.components.ChapterDetailBottomBar
import ireader.presentation.ui.book.components.ChapterListFilterBar
import ireader.presentation.ui.book.components.EditInfoAlertDialog
import ireader.presentation.ui.book.components.EpubExportDialog
import ireader.presentation.ui.book.components.EpubExportProgressDialog
import ireader.presentation.ui.book.components.MigrationSourceDialog
import ireader.presentation.ui.book.components.ModernActionButtons
import ireader.presentation.ui.book.components.ModernBookBackdrop
import ireader.presentation.ui.book.components.ModernBookHeader
import ireader.presentation.ui.book.components.ModernBookSummary
import ireader.presentation.ui.book.components.RecommendationsSection
import ireader.presentation.ui.book.components.NovelInfoFab
import ireader.presentation.ui.book.components.TranslationWarningDialog
import ireader.presentation.ui.book.components.ChapterRangeDownloadDialog
import ireader.presentation.ui.book.components.DownloadNextChaptersDialog
import ireader.presentation.ui.book.components.CharacterArtSection
import ireader.presentation.ui.book.viewmodel.BookDetailViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import ireader.presentation.ui.component.components.ChapterRow
import ireader.presentation.ui.component.isTableUi
import ireader.presentation.ui.component.list.scrollbars.IVerticalFastScroller
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private val ChapterItemPlacementSpec = spring<IntOffset>(
    stiffness = Spring.StiffnessMedium,
    dampingRatio = Spring.DampingRatioNoBouncy
)
private val ChapterItemFadeOutSpec = tween<Float>(durationMillis = 180, easing = FastOutSlowInEasing)

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalComposeUiApi::class,
)
@Composable
fun BookDetailScreen(
    vm: BookDetailViewModel,
    onSummaryExpand: () -> Unit,
    book: Book,
    onTitle: (String) -> Unit,
    source: Source?,
    isSummaryExpanded: Boolean,
    appbarPadding: Dp,
    bottomPadding: Dp = 0.dp,
    onItemClick: (Chapter) -> Unit,
    onLongItemClick: (Chapter) -> Unit,
    onSortClick: () -> Unit,
    chapters: State<List<Chapter>>,
    chapterCount: Int,
    readCount: Int,
    scrollState: LazyListState,
    onMap: () -> Unit,
    onFavorite: () -> Unit,
    onWebView: () -> Unit,
    onCopyTitle: (bookTitle: String) -> Unit,
    onEditInfo: () -> Unit = {},
    onPickLocalCover: () -> Unit = {},
    onShowCoverPreview: () -> Unit = {},
    onCharacterArtGallery: () -> Unit = {},
    onCharacterArtDetail: (String) -> Unit = {},
    onTracking: (() -> Unit)? = null,
    isTracked: Boolean = false,
    recommendations: List<ireader.domain.models.entities.Recommendation> = emptyList(),
    isLoadingRecommendations: Boolean = false,
    isSimilarTitlesVisible: Boolean = true,
    onRecommendationClick: (ireader.domain.models.entities.Recommendation) -> Unit = {},
    onViewMore: () -> Unit = {},
    uiPreferences: UiPreferences = koinInject(),
) {
    
    // Collect appearance preferences with stable initial values
    val hideBackdrop by uiPreferences.hideNovelBackdrop().changes().collectAsState(initial = false)
    val useFab by uiPreferences.useFabInNovelInfo().changes().collectAsState(initial = false)
    
    // Cover-based dynamic color theme: feed the current book cover to the
    // AppThemeViewModel; the root AppTheme applies the resulting scheme globally.
    val appThemeViewModel: AppThemeViewModel = koinInject()
    val coverOwner = remember { Any() }  // composition-scoped claim token
    val rawCoverUrl = BookCover.from(book).cover
    val effectiveCoverUrl = remember(book.id, rawCoverUrl) {
        rawCoverUrl?.takeIf { it.isNotBlank() }
    }
    val isSystemDark = isSystemInDarkTheme()
    DisposableEffect(effectiveCoverUrl, isSystemDark) {
        // Re-runs on every resume of this back-stack entry, so returning from the
        // reader re-claims the theme immediately (fixes "color lost on back").
        appThemeViewModel.setCurrentCoverUrl(effectiveCoverUrl, book.sourceId, isSystemDark, coverOwner)
        onDispose {
            appThemeViewModel.setCurrentCoverUrl(null, null, false, coverOwner)
        }
    }

    // Cache tablet check - computed once per composition
    val isTablet = isTableUi()
    
    val selectedIds by remember(vm) { derivedStateOf { vm.selection.toSet() } }
    val lastRead = vm.lastRead
    val showNumber = vm.layout == ChapterDisplayMode.ChapterNumber || vm.layout == ChapterDisplayMode.Default
    val chapterContent: LazyListScope.() -> Unit = {
        bookChapterItems(
            vm = vm,
            chapters = chapters.value,
            selectedIds = selectedIds,
            lastReadId = lastRead,
            showNumber = showNumber,
            onItemClick = onItemClick,
            onLongItemClick = onLongItemClick,
            onMap = onMap,
            onSortClick = onSortClick
        )
    }

    // All dialogs
    if (vm.showDialog) {
        EditInfoAlertDialog(
            onStateChange = { vm.showDialog = it },
            book = book,
            onConfirm = {
                vm.scope.launch {
                    vm.insertUseCases.insertBook(it)
                }
            }
        )
    }
    
    if (vm.showMigrationDialog) {
        MigrationSourceDialog(
            sources = vm.availableMigrationSources,
            onSourceSelected = { targetSource, flags ->
                vm.showMigrationDialog = false
                vm.startMigration(targetSource.sourceId, flags)
            },
            onDismiss = { vm.showMigrationDialog = false }
        )
    }
    
    if (vm.sourceSwitchingState.showMigrationDialog) {
        vm.sourceSwitchingState.migrationProgress?.let { progress ->
            ireader.presentation.ui.component.MigrationProgressDialog(
                currentStep = progress.currentStep,
                progress = progress.progress,
                onDismiss = {
                    vm.sourceSwitchingState.showMigrationDialog = false
                },
                error = progress.error,
                errorType = progress.errorType,
                canRetry = progress.canRetry,
                onRetry = if (progress.canRetry) {
                    { vm.retryMigration() }
                } else null,
                detailedInfo = progress.detailedInfo
            )
        }
    }
    
    if (vm.showEpubExportDialog) {
        EpubExportDialog(
            book = book,
            chapters = chapters.value,
            hasTranslations = vm.hasTranslationsForExport,
            translationTargetLanguage = vm.translationExportTargetLanguage,
            onExport = { options ->
                vm.showEpubExportDialog = false
                vm.exportAsEpub(options)
            },
            onDismiss = { vm.showEpubExportDialog = false }
        )
    }
    
    // EPUB Export Progress Dialog
    val epubExportProgress by vm.epubExportProgress.collectAsState()
    EpubExportProgressDialog(
        progress = epubExportProgress,
        onDismiss = { vm.dismissEpubExportProgress() }
    )
    
    // Translation rate limit warning dialog
    if (vm.showTranslationWarningDialog) {
        TranslationWarningDialog(
            chapterCount = vm.translationWarningChapterCount,
            estimatedMinutes = vm.translationWarningEstimatedTime,
            onConfirm = { vm.confirmMassTranslation() },
            onDismiss = { vm.showTranslationWarningDialog = false }
        )
    }
    
    // Chapter range download dialog
    ChapterRangeDownloadDialog(
        vm = vm,
        totalChapters = chapters.value.size
    )
    
    // Download next chapters dialog
    DownloadNextChaptersDialog(
        vm = vm,
        totalChapters = chapters.value.size,
        currentChapterIndex = vm.currentChapterIndex
    )

    // Responsive layout: tablet uses two-panel, phone uses single column
    if (isTablet) {
        TwoPanelBoxStandalone(
            modifier = Modifier.fillMaxSize(),
            isExpandedWidth = true,
            startContent = {
                // Left panel: Book info with modern UI
                BookInfoPanel(
                    topPadding = appbarPadding,
                    book = book,
                    source = source,
                    isSummaryExpanded = isSummaryExpanded,
                    onSummaryExpand = onSummaryExpand,
                    onFavorite = onFavorite,
                    onWebView = onWebView,
                    onCopyTitle = onCopyTitle,
                    onMigrate = { vm.loadMigrationSources() },
                    onShowCoverPreview = onShowCoverPreview,
                    hideBackdrop = hideBackdrop,
                    chapterCount = chapterCount,
                    readCount = readCount,
                    uiPreferences = uiPreferences,
                    onCharacterArtGallery = onCharacterArtGallery,
                    onCharacterArtDetail = onCharacterArtDetail,
                    onTracking = onTracking,
                    isTracked = isTracked,
                    recommendations = recommendations,
                    isLoadingRecommendations = isLoadingRecommendations,
                    isSimilarTitlesVisible = isSimilarTitlesVisible,
                    onRecommendationClick = onRecommendationClick,
                    onViewMore = onViewMore
                )
            },
            endContent = {
                // Right panel: Chapters with bottom bar overlay
                Box(modifier = Modifier.fillMaxSize()) {
                    ChapterListPanel(
                        topPadding = appbarPadding,
                        bottomPadding = bottomPadding,
                        scrollState = scrollState,
                        content = chapterContent
                    )

                    // Bottom bar for chapter selection actions (desktop/tablet)
                    ChapterDetailBottomBar(
                        vm,
                        onDownload = {},
                        onBookmark = {},
                        onMarkAsRead = {},
                        onTranslate = { 
                            vm.quickTranslateSelectedChapters()
                        },
                        onTranslateLongPress = {
                            vm.showMassTranslationDialog()
                        },
                        visible = vm.hasSelection,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        )
    } else {
        // Phone layout: single scrollable column with modern UI
        Box(modifier = Modifier.fillMaxSize()) {
            // Backdrop behind everything
            ModernBookBackdrop(
                book = book,
                hideBackdrop = hideBackdrop,
                modifier = Modifier.align(Alignment.TopCenter)
            )
            
            IVerticalFastScroller(
                listState = scrollState,
                endContentPadding = 16.dp // Add padding to prevent scrollbar overlap with toolbar actions
            ) {
                LazyColumn(
                    modifier = Modifier,
                    verticalArrangement = Arrangement.Top,
                    state = scrollState,
                    contentPadding = PaddingValues(bottom = bottomPadding + 80.dp) // Scaffold bottom padding + extra space for bottom bar
                ) {
                    item(key = "spacer_top") {
                        Spacer(modifier = Modifier.height(appbarPadding))
                    }
                    item(key = "book_header") {
                        ModernBookHeader(
                            book = book,
                            source = source,
                            onTitle = onTitle,
                            onCopyTitle = onCopyTitle,
                            onCoverClick = onShowCoverPreview,
                            chapterCount = chapterCount,
                            readCount = readCount,
                            onTracking = onTracking,
                            isTracked = isTracked
                        )
                    }
                    item(key = "action_buttons") {
                        if (!useFab) {
                            ModernActionButtons(
                                favorite = book.favorite,
                                source = source,
                                onFavorite = onFavorite,
                                onWebView = onWebView,
                                onMigrate = { vm.loadMigrationSources() }
                            )
                        } else {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                    item(key = "book_summary") {
                        ModernBookSummary(
                            book = book,
                            isSummaryExpanded = isSummaryExpanded,
                            onSummaryExpand = onSummaryExpand,
                            onCopy = onCopyTitle
                        )
                    }
                    item(key = "book_reviews") {
                        BookReviewsIntegration(
                            bookTitle = book.title,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                        )
                    }
                    // Character Art Section (if enabled)
                    item(key = "character_art") {
                        CharacterArtSectionWrapper(
                            bookTitle = book.title,
                            uiPreferences = uiPreferences,
                            onViewAllClick = onCharacterArtGallery,
                            onArtClick = { art -> onCharacterArtDetail(art.id) }
                        )
                    }
                    // Recommendations Section
                    if (isSimilarTitlesVisible && (recommendations.isNotEmpty() || isLoadingRecommendations)) {
                        item(key = "recommendations") {
                            RecommendationsSection(
                                recommendations = recommendations,
                                isLoading = isLoadingRecommendations,
                                onRecommendationClick = onRecommendationClick,
                                onViewMore = onViewMore,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                            )
                        }
                    }
                    chapterContent()
                }
            }
            
            // Bottom bar and FAB overlay
            Box(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
                ChapterDetailBottomBar(
                    vm,
                    onDownload = {},
                    onBookmark = {},
                    onMarkAsRead = {},
                    onTranslate = { 
                        // Quick translate with default settings
                        vm.quickTranslateSelectedChapters()
                    },
                    onTranslateLongPress = {
                        // Open translation options dialog
                        vm.showMassTranslationDialog()
                    },
                    visible = vm.hasSelection,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
                
                // Show FAB when enabled and no selection is active
                if (useFab && !vm.hasSelection) {
                    NovelInfoFab(
                        favorite = book.favorite,
                        source = source,
                        onFavorite = onFavorite,
                        onWebView = onWebView,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * Book info panel for tablet layout - shows book details on the left side
 * Redesigned with modern UI inspired by Webnovel app
 */
@Composable
private fun BookInfoPanel(
    topPadding: Dp,
    book: Book,
    source: Source?,
    isSummaryExpanded: Boolean,
    onSummaryExpand: () -> Unit,
    onFavorite: () -> Unit,
    onWebView: () -> Unit,
    onCopyTitle: (String) -> Unit,
    onMigrate: () -> Unit,
    onShowCoverPreview: () -> Unit,
    hideBackdrop: Boolean,
    chapterCount: Int,
    readCount: Int,
    uiPreferences: UiPreferences,
    onCharacterArtGallery: () -> Unit,
    onCharacterArtDetail: (String) -> Unit,
    onTracking: (() -> Unit)? = null,
    isTracked: Boolean = false,
    recommendations: List<ireader.domain.models.entities.Recommendation> = emptyList(),
    isLoadingRecommendations: Boolean = false,
    isSimilarTitlesVisible: Boolean = true,
    onRecommendationClick: (ireader.domain.models.entities.Recommendation) -> Unit = {},
    onViewMore: () -> Unit = {},
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Backdrop behind everything
        ModernBookBackdrop(
            book = book,
            hideBackdrop = hideBackdrop,
            modifier = Modifier.align(Alignment.TopCenter)
        )
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = topPadding, bottom = 16.dp)
        ) {
            
            item {
                ModernBookHeader(
                    book = book,
                    source = source,
                    onTitle = onCopyTitle,
                    onCopyTitle = onCopyTitle,
                    onCoverClick = onShowCoverPreview,
                    chapterCount = chapterCount,
                    readCount = readCount,
                    onTracking = onTracking,
                    isTracked = isTracked
                )
            }
            
            item {
                ModernActionButtons(
                    favorite = book.favorite,
                    source = source,
                    onFavorite = onFavorite,
                    onWebView = onWebView,
                    onMigrate = onMigrate
                )
            }
            
            item {
                ModernBookSummary(
                    book = book,
                    isSummaryExpanded = isSummaryExpanded,
                    onSummaryExpand = onSummaryExpand,
                    onCopy = onCopyTitle
                )
            }
            
            item {
                BookReviewsIntegration(
                    bookTitle = book.title,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
            
            // Character Art Section (if enabled)
            item {
                CharacterArtSectionWrapper(
                    bookTitle = book.title,
                    uiPreferences = uiPreferences,
                    onViewAllClick = onCharacterArtGallery,
                    onArtClick = { art -> onCharacterArtDetail(art.id) }
                )
            }
            
            // Recommendations Section
            if (isSimilarTitlesVisible && (recommendations.isNotEmpty() || isLoadingRecommendations)) {
                item {
                    RecommendationsSection(
                        recommendations = recommendations,
                        isLoading = isLoadingRecommendations,
                        onRecommendationClick = onRecommendationClick,
                        onViewMore = onViewMore,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChapterListPanel(
    topPadding: Dp,
    bottomPadding: Dp,
    scrollState: LazyListState,
    content: LazyListScope.() -> Unit
) {
    IVerticalFastScroller(listState = scrollState, endContentPadding = 16.dp) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = scrollState,
            contentPadding = PaddingValues(top = topPadding, bottom = bottomPadding + 80.dp),
            content = content
        )
    }
}

private fun LazyListScope.bookChapterItems(
    vm: BookDetailViewModel,
    chapters: List<Chapter>,
    selectedIds: Set<Long>,
    lastReadId: Long?,
    showNumber: Boolean,
    onItemClick: (Chapter) -> Unit,
    onLongItemClick: (Chapter) -> Unit,
    onMap: () -> Unit,
    onSortClick: () -> Unit
) {
    item(key = "chapter_bar") {
        ChapterBar(vm, chapters, onMap, onSortClick)
    }
    chapterListOptions(vm)
    if (chapters.isEmpty() && (!vm.query.isNullOrBlank() || vm.filters.value.any {
        it.value != ireader.presentation.ui.book.viewmodel.ChaptersFilters.Value.Missing
    })) {
        item(key = "no_matching_chapters") {
            Box(Modifier.fillParentMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                androidx.compose.material3.Text(
                    localize(Res.string.no_results_found),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
    items(chapters, key = { it.id }, contentType = { "chapter_item" }) { chapter ->
        ChapterRow(
            modifier = Modifier.animateItem(
                fadeInSpec = null,
                placementSpec = ChapterItemPlacementSpec,
                fadeOutSpec = ChapterItemFadeOutSpec
            ),
            chapter = chapter,
            onItemClick = { onItemClick(chapter) },
            onLongClick = { onLongItemClick(chapter) },
            isLastRead = chapter.id == lastReadId,
            isSelected = chapter.id in selectedIds,
            showNumber = showNumber,
            hasTranslation = vm.chapterTranslationsMap[chapter.id] == true
        )
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 20.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
            thickness = 0.5.dp
        )
    }
}

/**
 * Wrapper composable for Character Art Section that handles preference checking
 * and data loading. Only shows when the preference is enabled AND there is at least
 * one image available for the book.
 */
@Composable
private fun CharacterArtSectionWrapper(
    bookTitle: String,
    uiPreferences: UiPreferences,
    onViewAllClick: () -> Unit,
    onArtClick: (ireader.domain.models.characterart.CharacterArt) -> Unit
) {
    val showCharacterArt by uiPreferences.showCharacterArtInDetails().changes().collectAsState(initial = false)
    
    if (!showCharacterArt) {
        return
    }
    
    // State for character art
    var characterArtList by remember { mutableStateOf<List<ireader.domain.models.characterart.CharacterArt>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    
    // Get the repository from Koin - will be null if not available
    val repository: ireader.domain.data.repository.CharacterArtRepository? = org.koin.compose.getKoin().getOrNull()
    
    // Load character art for this book
    LaunchedEffect(bookTitle, repository) {
        if (repository != null) {
            isLoading = true
            repository.getApprovedArt(
                searchQuery = bookTitle,
                limit = 10,
                offset = 0
            ).onSuccess { art ->
                characterArtList = art
                isLoading = false
            }.onFailure {
                isLoading = false
            }
        } else {
            isLoading = false
        }
    }
    
    // Only show section when we have at least one image (not during loading, not when empty)
    if (characterArtList.isNotEmpty()) {
        CharacterArtSection(
            bookTitle = bookTitle,
            characterArtList = characterArtList,
            isLoading = false, // Never show loading state since we only render when we have data
            onViewAll = onViewAllClick,
            onArtClick = onArtClick
        )
    }
}

private fun LazyListScope.chapterListOptions(vm: BookDetailViewModel) {
    val switching = vm.sourceSwitchingState
    val sourceName = switching.betterSourceName
    val comparison = switching.sourceComparison
    if (switching.showBanner && sourceName != null && comparison != null) {
        item(key = "source_banner") {
            ireader.presentation.ui.component.SourceSwitchingBanner(
                sourceName = sourceName,
                chapterDifference = comparison.chapterDifference,
                onSwitch = { vm.migrateToSource() },
                onDismiss = { vm.dismissSourceSwitchingBanner() }
            )
        }
    }
    item(key = "filter_bar") {
        ChapterListFilterBar(
            filters = vm.filters.value,
            onToggleFilter = vm::toggleFilter,
            onRemoveFilter = vm::removeFilter
        )
    }
    if (vm.searchMode) {
        item(key = "search_field") {
            ChapterSearchField(
                query = vm.query.orEmpty(),
                onQueryChange = { vm.query = it },
                onClose = {
                    vm.query = null
                    vm.searchMode = false
                }
            )
        }
    }
}
