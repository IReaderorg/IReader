package ireader.presentation.ui.reader

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ireader.domain.models.entities.Chapter
import ireader.domain.preferences.prefs.ReadingMode
import ireader.presentation.ui.component.IBackHandler
import ireader.presentation.ui.component.animations.AnimatedVisibility
import ireader.presentation.ui.component.animations.Crossfade
import ireader.presentation.ui.component.animations.fadeIn
import ireader.presentation.ui.component.animations.fadeOut
import ireader.presentation.ui.component.animations.tween
import ireader.presentation.ui.core.theme.CustomSystemColor
import ireader.presentation.ui.reader.components.AutoScrollSpeedControl
import ireader.presentation.ui.reader.components.ChapterArtErrorDialog
import ireader.presentation.ui.reader.components.ChapterArtFocusDialog
import ireader.presentation.ui.reader.components.ChapterArtGeneratingDialog
import ireader.presentation.ui.reader.components.ChapterArtPromptResultDialog
import ireader.presentation.ui.reader.components.ChapterRepairBanner
import ireader.presentation.ui.reader.components.ChapterRepairSuccessBanner
import ireader.presentation.ui.reader.components.FindInChapterBar
import ireader.presentation.ui.reader.components.FindInChapterState
import ireader.presentation.ui.reader.components.GlossaryDialogWithFilePickers
import ireader.presentation.ui.reader.components.MainBottomSettingComposable
import ireader.presentation.ui.reader.components.PreloadIndicator
import ireader.presentation.ui.reader.components.ReadingTimeEstimator
import ireader.presentation.ui.reader.components.ReadingTimeIndicator
import ireader.presentation.ui.reader.components.ReportBrokenChapterDialog
import ireader.presentation.ui.reader.components.TranslationProgressIndicator
import ireader.presentation.ui.reader.components.TranslationToggleButton
import ireader.presentation.ui.reader.viewmodel.ReaderScreenViewModel
import ireader.presentation.ui.reader.viewmodel.ReaderState
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch

private val ReaderState.Success.controlsVisible: Boolean
    get() = !isReaderModeEnabled && !showSettingsBottomSheet && !showFindInChapter

/** The route supplies the reading mode and overlays. Loading and find share one viewport. */
@Composable
fun ReadingScreen(
    vm: ReaderScreenViewModel,
    readerState: ReaderState,
    chapter: Chapter?,
    scrollState: ScrollState,
    lazyListState: LazyListState,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    text: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    overlays: @Composable BoxScope.() -> Unit,
) {
    val scope = rememberCoroutineScope()
    val background = vm.readerBackground
    val state = readerState as? ReaderState.Success
    val loading = readerState is ReaderState.Loading || (state?.isLoadingContent == true &&
        (vm.readingMode.value != ReadingMode.Continues || state.chapterShell.isEmpty()))

    LaunchedEffect(chapter?.id, state?.isLoadingContent) {
        if (chapter != null && state?.isLoadingContent == false) vm.updateReadingTimeEstimation(0f)
    }

    fun handleVolumeAction(isVolumeUp: Boolean) {
        val action = determineVolumeKeyAction(
            isVolumeUp = isVolumeUp,
            volumeKeyInverted = vm.volumeKeyInverted.value,
            readingMode = vm.readingMode.value,
            canScrollForward = lazyListState.canScrollForward,
            canScrollBackward = lazyListState.canScrollBackward,
        )
        when (action) {
            VolumeKeyAction.PAGE_NEXT -> vm.navigatePageNext()
            VolumeKeyAction.PAGE_PREV -> vm.navigatePagePrev()
            VolumeKeyAction.NEXT_CHAPTER -> onNext()
            VolumeKeyAction.PREV_CHAPTER -> onPrev()
            VolumeKeyAction.SCROLL_FORWARD, VolumeKeyAction.SCROLL_BACKWARD -> scope.launch {
                scrollReader(action, vm.verticalScrolling.value, scrollState, lazyListState)
            }
            VolumeKeyAction.NONE -> Unit
        }
    }

    ReadingViewport(
        loading = loading,
        background = background,
        modifier = modifier.volumeKeyHandler(
            enabled = vm.volumeKeyNavigation.value,
            onVolumeUp = { handleVolumeAction(true) },
            onVolumeDown = { handleVolumeAction(false) },
        ),
        overlays = overlays,
    ) {
        if (state?.showFindInChapter == true) {
            IBackHandler(enabled = true) { vm.toggleFindInChapter() }
            FindInChapterBar(
                state = FindInChapterState(state.findQuery, state.findMatches.size, state.currentFindMatchIndex),
                onQueryChange = { vm.updateFindQuery(it) },
                onNext = { vm.findNext() },
                onPrevious = { vm.findPrevious() },
                onClose = { vm.toggleFindInChapter() },
                pageColor = background,
            )
        }
        text()
    }
}

private suspend fun scrollReader(
    action: VolumeKeyAction,
    vertical: Boolean,
    scroll: ScrollState,
    list: LazyListState,
) {
    val direction = if (action == VolumeKeyAction.SCROLL_FORWARD) 1f else -1f
    if (!vertical && scroll.maxValue > 0) {
        val distance = (scroll.maxValue * 0.85f).coerceAtLeast(300f)
        scroll.animateScrollBy(direction * distance)
    } else {
        val height = list.layoutInfo.viewportSize.height
        val distance = if (height > 0) height * 0.85f else 600f
        list.animateScrollBy(direction * distance)
    }
}

@Composable
fun ReadingViewport(
    loading: Boolean,
    background: Color,
    overlays: @Composable BoxScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    CustomSystemColor(enable = true, statusBar = background, navigationBar = background) {
        Crossfade(
            targetState = loading,
            modifier = modifier.fillMaxSize().background(background),
            animationSpec = tween(durationMillis = 120),
        ) { busy ->
            Box(Modifier.fillMaxSize()) {
                if (busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center).size(48.dp),
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 3.dp,
                    )
                } else {
                    Column(Modifier.fillMaxSize()) { content() }
                    overlays()
                }
            }
        }
    }
}

@Composable
fun ReaderStatus(
    vm: ReaderScreenViewModel,
    state: ReaderState.Success,
    modifier: Modifier = Modifier,
) {
    val translator = vm.translationViewModel
    Box(modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = state.controlsVisible && !vm.expandTopMenu,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 76.dp, end = 16.dp),
        ) {
            TranslationToggleButton(
                isTranslated = vm.showTranslatedContent.value,
                hasTranslation = translator.translationState.hasTranslation,
                onToggle = { vm.toggleTranslation() },
            )
        }
        TranslationProgressIndicator(
            isVisible = translator.isTranslating,
            progress = { translator.translationProgress },
            engineName = vm::getCurrentEngineName,
            onCancel = { vm.scope.launch { translator.cancelTranslation() } },
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 16.dp),
        )
        ChapterRepairBanner(
            visible = state.showRepairBanner,
            message = state.chapterBreakReason ?: "This chapter appears to be broken",
            isRepairing = state.isRepairing,
            onRepairClick = { vm.repairChapter() },
            onDismiss = { vm.dismissRepairBanner() },
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp),
        )
        ChapterRepairSuccessBanner(
            visible = state.showRepairSuccess,
            sourceName = state.repairSuccessSourceName ?: "alternative source",
            onDismiss = { vm.dismissRepairSuccessBanner() },
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp),
        )
        ReadingTimeIndicator(
            sessionStartTime = vm.statisticsViewModel.currentSessionStartTime,
            isVisible = vm.showReadingTimeIndicator.value && !state.isLoadingContent,
            textColor = vm.readerForeground,
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = 12.dp),
        )
    }
}

@Composable
fun ReaderDialogs(
    vm: ReaderScreenViewModel,
    state: ReaderState.Success,
    chapter: Chapter,
    onNavigateToTranslationSettings: () -> Unit,
) {
    if (vm.translationViewModel.translationState.showGlossaryDialog) {
        GlossaryDialogWithFilePickers(
            glossaryEntries = vm.translationViewModel.glossaryEntries.toImmutableList(),
            bookTitle = state.book.title,
            onDismiss = { vm.translationViewModel.translationState.showGlossaryDialog = false },
            onAddEntry = { source, target, type, notes -> vm.addGlossaryEntry(source, target, type, notes) },
            onEditEntry = { vm.updateGlossaryEntry(it) },
            onDeleteEntry = { vm.deleteGlossaryEntry(it) },
            onExportGlossary = { vm.exportGlossary(it) },
            onImportGlossary = { vm.importGlossary(it) },
            onShowSnackBar = { vm.showSnackBar(it) },
        )
    }
    // Report broken chapter dialog
    if (state.showReportDialog) {
        ReportBrokenChapterDialog(
            chapterName = chapter.name,
            onDismiss = { vm.toggleReportDialog() },
            onReport = { category, description ->
                vm.reportBrokenChapter(category, description)
            }
        )
    }
    // Paragraph translation dialog
    if (state.showParagraphTranslationDialog) {
        ireader.presentation.ui.reader.components.TranslationResultDialog(
            originalText = state.paragraphToTranslate,
            translatedText = state.translatedParagraph,
            isLoading = state.isParagraphTranslating,
            error = state.paragraphTranslationError,
            onDismiss = { vm.hideParagraphTranslation() },
            onRetry = { vm.retryParagraphTranslation() }
        )
    }

    // Translation API key prompt dialog
    if (state.showTranslationApiKeyPrompt) {
        ireader.presentation.ui.reader.components.TranslationApiKeyPromptDialog(
            engineName = vm.getCurrentEngineName(),
            onDismiss = { vm.dismissTranslationApiKeyPrompt() },
            onGoToSettings = {
                vm.navigateToTranslationSettings()
                onNavigateToTranslationSettings()
            }
        )
    }

    // Reading break reminder dialog
    if (state.showReadingBreakDialog) {
        ireader.presentation.ui.reader.components.ReadingBreakReminderDialog(
            intervalMinutes = vm.readingBreakInterval.value,
            onTakeBreak = { vm.onTakeBreak() },
            onContinueReading = { vm.onContinueReading() },
            onSnooze = { minutes -> vm.onSnoozeReadingBreak(minutes) },
            onDismiss = { vm.dismissReadingBreakDialog() }
        )
    }
}

@Composable
fun ReaderChapterArtDialogs(
    vm: ReaderScreenViewModel,
    state: ReaderState.Success,
    chapter: Chapter,
    onNavigateToCharacterArtUpload: (bookTitle: String, chapterTitle: String, prompt: String) -> Unit,
    onCopyPrompt: () -> Unit,
) {
    if (state.showChapterArtDialog) {
        ChapterArtFocusDialog(
            bookTitle = state.book.title,
            chapterTitle = chapter.name,
            onDismiss = { vm.dismissChapterArtDialog() },
            onGenerate = { vm.generateChapterArtPrompt(it) }
        )
    }
    if (state.isGeneratingArtPrompt) {
        ChapterArtGeneratingDialog(onDismiss = { vm.dismissChapterArtDialog() })
    }
    state.generatedArtPrompt?.let { prompt ->
        ChapterArtPromptResultDialog(
            prompt = prompt,
            bookTitle = state.book.title,
            chapterTitle = chapter.name,
            onDismiss = { vm.clearGeneratedArtPrompt() },
            onProceedToUpload = {
                vm.clearGeneratedArtPrompt()
                onNavigateToCharacterArtUpload(state.book.title, chapter.name, prompt)
            },
            onCopyPrompt = onCopyPrompt,
        )
    }
    state.chapterArtError?.let { error ->
        ChapterArtErrorDialog(
            error = error,
            onDismiss = { vm.clearGeneratedArtPrompt() },
            onRetry = { vm.showChapterArtDialog() },
        )
    }
}

@Composable
fun ReaderDock(
    vm: ReaderScreenViewModel,
    state: ReaderState.Success,
    drawerState: DrawerState,
    chapter: Chapter,
    currentChapterIndex: Int,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSelectChapter: (Chapter) -> Unit,
    onPlay: () -> Unit,
    onReviews: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PreloadIndicator(
            isVisible = state.isPreloading,
            modifier = Modifier.padding(bottom = 12.dp),
        )
        ReadingTimeEstimator(
            visible = vm.showReadingTime && !state.isLoadingContent,
            estimatedMinutes = vm.estimatedReadingMinutes,
            wordsRemaining = vm.wordsRemaining,
            modifier = Modifier.padding(bottom = 12.dp),
        )
        AutoScrollSpeedControl(
            visible = vm.autoScrollMode,
            isScrolling = vm.autoScrollMode,
            scrollSpeed = vm.autoScrollOffset.value,
            onSpeedIncrease = { vm.increaseAutoScrollSpeed() },
            onSpeedDecrease = { vm.decreaseAutoScrollSpeed() },
            onToggleScroll = { vm.toggleAutoScroll() }
        )
        AnimatedVisibility(
            visible = state.controlsVisible,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(90))
        ) {
            val mode = vm.readingMode.value
            val currentPage by vm.pagedCurrentPage.collectAsState()
            val totalPages by vm.pagedTotalPages.collectAsState()
            MainBottomSettingComposable(
                scope = scope,
                drawerState = drawerState,
                chapter = chapter,
                chapters = state.chapters,
                currentChapterIndex = currentChapterIndex,
                onSetting = { vm.showSettingsBottomSheet = true },
                onNext = onNext,
                onPrev = onPrev,
                onSelectChapter = onSelectChapter,
                onPlay = onPlay,
                onAutoScrollToggle =
                    if (mode == ReadingMode.Continues) vm::toggleAutoScroll else null,
                autoScrolling = vm.autoScrollMode,
                pageColor = vm.readerBackground,
                onReviews = onReviews,
                currentPage = if (mode == ReadingMode.Page) currentPage else 0,
                totalPages = if (mode == ReadingMode.Page) totalPages else 0
            )
        }
    }
}
