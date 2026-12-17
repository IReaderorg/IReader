package ireader.presentation.core.ui

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ireader.domain.models.BookCover
import ireader.domain.models.entities.Chapter
import ireader.domain.preferences.prefs.ReadingMode
import ireader.domain.services.processstate.ProcessStateManager
import ireader.domain.services.processstate.ReaderProcessState
import ireader.domain.utils.extensions.currentTimeToLong
import ireader.i18n.LAST_CHAPTER
import ireader.i18n.NO_VALUE
import ireader.i18n.NULL_VALUE
import ireader.i18n.UiText
import ireader.i18n.resources.Res
import ireader.i18n.resources.copied_to_clipboard
import ireader.i18n.resources.this_is_first_chapter
import ireader.i18n.resources.this_is_last_chapter
import ireader.presentation.core.IModalDrawer
import ireader.presentation.core.LocalNavigator
import ireader.presentation.core.ModalBottomSheet
import ireader.presentation.core.NavigationRoutes
import ireader.presentation.core.ensureAbsoluteUrlForWebView
import ireader.presentation.core.navigateTo
import ireader.presentation.core.safePopBackStack
import ireader.presentation.core.theme.AppThemeViewModel
import ireader.presentation.ui.component.animations.AnimatedVisibility
import ireader.presentation.ui.component.animations.slideInVertically
import ireader.presentation.ui.component.animations.slideOutVertically
import ireader.presentation.ui.component.getContextWrapper
import ireader.presentation.ui.core.ui.SnackBarListener
import ireader.presentation.ui.plugins.integration.FeaturePluginIntegration
import ireader.presentation.ui.plugins.integration.IncompatiblePluginHandler
import ireader.presentation.ui.reader.ReaderChapterArtDialogs
import ireader.presentation.ui.reader.ReaderDialogs
import ireader.presentation.ui.reader.ReaderDock
import ireader.presentation.ui.reader.ReaderListPositionEffect
import ireader.presentation.ui.reader.ReaderScreenDrawer
import ireader.presentation.ui.reader.ReaderScreenTopBar
import ireader.presentation.ui.reader.ReaderStatus
import ireader.presentation.ui.reader.ReaderText
import ireader.presentation.ui.reader.ReadingScreen
import ireader.presentation.ui.reader.components.ChapterReviewsFullSheet
import ireader.presentation.ui.reader.components.ColorScreenTab
import ireader.presentation.ui.reader.components.FontPickerTab
import ireader.presentation.ui.reader.components.GeneralScreenTab
import ireader.presentation.ui.reader.components.ReaderScreenTab
import ireader.presentation.ui.reader.components.ReaderSettingsBottomSheet
import ireader.presentation.ui.reader.components.ReaderSettingsPanel
import ireader.presentation.ui.reader.reverse_swip_refresh.rememberSwipeRefreshState
import ireader.presentation.ui.reader.viewmodel.PlatformReaderSettingReader
import ireader.presentation.ui.reader.viewmodel.ReaderScreenViewModel
import ireader.presentation.ui.reader.viewmodel.ReaderState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.compose.getKoin
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * Resolves the initial chapter ID to load in the reader.
 *
 * If the user explicitly tapped a specific chapter (e.g., chapter 74 in the chapter list),
 * that explicit chapter ID MUST take precedence over any previously restored reading state.
 * Restored process state is only used for resume operations (LAST_CHAPTER / NO_VALUE / NULL_VALUE).
 */
fun resolveInitialReaderChapterId(
    requestedChapterId: Long,
    bookId: Long,
    restoredState: ReaderProcessState?
): Long {
    val isExplicitChapter = requestedChapterId > 0 &&
        requestedChapterId != LAST_CHAPTER &&
        requestedChapterId != NO_VALUE &&
        requestedChapterId != NULL_VALUE

    return if (isExplicitChapter) {
        requestedChapterId
    } else if (restoredState != null && restoredState.bookId == bookId && restoredState.chapterId > 0) {
        restoredState.chapterId
    } else {
        requestedChapterId
    }
}

@OptIn(ExperimentalMaterial3Api::class)
data class ReaderScreenSpec(
    val bookId: Long,
    val chapterId: Long
) {


    @OptIn(
        ExperimentalAnimationApi::class,
        ExperimentalMaterial3Api::class
    )
    @Composable
    fun Content() {
        val scope = rememberCoroutineScope()

        val platformReader: PlatformReaderSettingReader = koinInject()
        val processStateManager: ProcessStateManager = koinInject()

        // Check for process death / orientation state restoration
        val restoredState = remember { processStateManager.getReaderState() }

        // Track active chapter ID with rememberSaveable so orientation change retains the current chapter
        var activeChapterId by rememberSaveable(bookId, chapterId) {
            mutableStateOf(
                resolveInitialReaderChapterId(
                    requestedChapterId = chapterId,
                    bookId = bookId,
                    restoredState = restoredState
                )
            )
        }

        // One VM per back-stack entry: survives forward navigation, handles chapter
        // switches internally via contentVM (no VM recreation per chapter).
        val vm: ReaderScreenViewModel =
            koinViewModel(parameters = {
                parametersOf(
                    ReaderScreenViewModel.Param(
                        activeChapterId,
                        bookId
                    )
                )
            })
        val readerState by vm.state.collectAsState()

        // Cover-based dynamic color theme: feed the current book cover to the
        // AppThemeViewModel; the root AppTheme applies the resulting scheme globally.
        val appThemeViewModel: AppThemeViewModel = koinInject()
        val coverOwner = remember { Any() }  // composition-scoped claim token
        val successStateForCover = readerState as? ReaderState.Success
        val bookForCover = successStateForCover?.book
        val rawCoverUrl = bookForCover?.let { BookCover.from(it).cover }
        val effectiveCoverUrl = remember(bookForCover?.id, rawCoverUrl) {
            rawCoverUrl?.takeIf { it.isNotBlank() }
        }
        val isSystemDark = isSystemInDarkTheme()
        DisposableEffect(effectiveCoverUrl, isSystemDark) {
            appThemeViewModel.setCurrentCoverUrl(effectiveCoverUrl, bookForCover?.sourceId, isSystemDark, coverOwner)
            onDispose {
                // Fires both on pop-away and on back-nav resume of the detail screen;
                // owner check + grace delay keep the handoff flash-free.
                appThemeViewModel.setCurrentCoverUrl(null, null, false, coverOwner)
            }
        }

        // Plugin integration for reader menu items
        val koin = getKoin()
        val featurePluginIntegration: FeaturePluginIntegration? = remember {
            koin.getOrNull<FeaturePluginIntegration>()
        }
        val pluginMenuItems = remember(featurePluginIntegration) {
            featurePluginIntegration?.getPluginMenuItems() ?: emptyList()
        }

        // Get FeaturePlugin instances that implement PluginUIProvider for declarative UI rendering
        val featurePlugins = remember(featurePluginIntegration) {
            featurePluginIntegration?.getFeaturePlugins() ?: emptyList()
        }

        var showPluginMenu by rememberSaveable { mutableStateOf(false) }
        var selectedPluginId by rememberSaveable { mutableStateOf<String?>(null) }

        // Extract values from state
        val successState = readerState as? ReaderState.Success
        val mode = vm.readingMode.value
        val section by vm.contentVM.visibleSection.collectAsState()
        val visible = section.takeIf { mode == ReadingMode.InfiniteScroll }
        val chapters = successState?.chapters ?: emptyList()
        val currentIndex = visible?.chapterIndex ?: successState?.currentChapterIndex ?: 0
        val chapter = visible?.chapter ?: successState?.currentChapter

        LaunchedEffect(chapter?.id) {
            chapter?.id?.let { id ->
                if (id > 0 && id != activeChapterId) {
                    activeChapterId = id
                }
            }
        }

        val context = getContextWrapper()
        val scrollState = rememberScrollState()
        val lazyListState = rememberLazyListState()
        val navController = requireNotNull(LocalNavigator.current) { "LocalNavigator not provided" }

        // Show dialog for incompatible plugins that need update
        IncompatiblePluginHandler(
            featurePluginIntegration = featurePluginIntegration,
            onNavigateToFeatureStore = {
                navController.navigate(NavigationRoutes.featureStore)
            }
        )

        val swipeState = rememberSwipeRefreshState(isRefreshing = false)

        var firstChapter by remember(bookId) { mutableStateOf(true) }
        if (successState != null && successState.isChapterLoaded) {
            val anchor = successState.currentChapter
            fun savePosition(id: Long, index: Int, offset: Int) {
                processStateManager.saveReaderState(
                    ReaderProcessState(
                        bookId = bookId,
                        chapterId = id,
                        scrollPosition = index,
                        scrollOffset = offset,
                        isReaderModeEnabled = successState.isReaderModeEnabled,
                        timestamp = currentTimeToLong()
                    )
                )
            }
            if (mode == ReadingMode.Page) {
                // The pager owns its encoded page number. Only track chapter identity here.
                LaunchedEffect(anchor.id) {
                    savePosition(anchor.id, 0, 0)
                    firstChapter = false
                }
            } else {
                val resume = restoredState?.takeIf {
                    firstChapter && it.bookId == bookId && it.chapterId == anchor.id &&
                        (it.scrollPosition > 0 || it.scrollOffset > 0)
                }
                val continuous = mode == ReadingMode.Continues
                val previous = continuous && successState.scrollToEndOnChapterChange
                androidx.compose.runtime.key(mode) {
                    ReaderListPositionEffect(
                        list = lazyListState,
                        chapterId = anchor.id,
                        initialIndex = resume?.scrollPosition
                            ?: if (firstChapter && continuous) anchor.lastPageRead.toInt() else 0,
                        initialOffset = resume?.scrollOffset ?: 0,
                        startAtEnd = previous,
                        onRestore = {
                            firstChapter = false
                            if (previous) vm.scrollToEndOnChapterChange = false
                        },
                        onSave = { id, index, offset ->
                            if (continuous) vm.scrollVM.saveChapterPosition(id, index.toLong())
                            val sectionIndex = visible?.relativePosition(index) ?: index
                            savePosition(visible?.chapter?.id ?: id, sectionIndex, offset)
                        }
                    )
                }
            }
        }

        DisposableEffect(key1 = true) {
            onDispose {
                platformReader.apply {
                    if (context != null) {
                        vm.restoreSetting(context, scrollState, lazyListState)
                    }
                }
            }
        }


        val statistics = vm.statisticsViewModel
        androidx.lifecycle.compose.LifecycleResumeEffect(statistics) {
            statistics.resumeReading()
            onPauseOrDispose { statistics.pauseReading() }
        }
        ReadingTimeEffect(vm.readerPreferences, vm.trackReadingProgressUseCase)

        // Sync with TTS chapter when screen becomes active
        // Observe the back stack to detect when we return from TTS screen
        val backStackEntry by navController.currentBackStackEntryFlow.collectAsState(initial = null)
        LaunchedEffect(backStackEntry) {
            // When back stack changes and we're on this screen, sync with TTS
            val route = backStackEntry?.destination?.route
            if (route?.contains("reader") == true) {
                vm.syncWithTTSChapter()
            }
        }
        LaunchedEffect(key1 = vm.autoBrightnessMode.value) {
            platformReader.apply {
                if (context != null) {
                    vm.readBrightness(context)
                }
            }
        }
        LaunchedEffect(key1 = vm.orientation.value) {
            platformReader.apply {
                if (context != null) {
                    vm.readOrientation(context)
                }
            }
        }

        LaunchedEffect(key1 = vm.screenAlwaysOn.value) {
            vm.screenAlwaysOnUseCase(vm.screenAlwaysOn.value)
        }
        val hideSystemBar = remember { mutableStateOf(false) }
        val hideNavBar = remember { mutableStateOf(false) }

        val isInitialized = successState != null
        LaunchedEffect(key1 = isInitialized) {
            platformReader.apply {
                if (context != null && isInitialized) {
                    vm.prepareReaderSetting(
                        context = context,
                        scrollState,
                        onHideNav = {
                            hideNavBar.value = it
                        },
                        onHideStatus = {
                            hideSystemBar.value = it
                        }
                    )
                }
            }
        }

        LaunchedEffect(key1 = vm.immersiveMode.value, key2 = vm.isReaderModeEnable) {
            platformReader.apply {
                if (context != null) {
                    vm.readImmersiveMode(
                        context = context,
                        onHideNav = {
                            hideNavBar.value = it
                        },
                        onHideStatus = {
                            hideSystemBar.value = it
                        }
                    )
                }
            }
        }
        SnackBarListener(vm)

        val drawerState =
            androidx.compose.material3.rememberDrawerState(androidx.compose.material3.DrawerValue.Closed)

        // Handle back button to close drawer instead of closing screen
        // BackHandler removed - Android-specific, implement in androidMain if needed

        var reviewChapter by remember(bookId) { mutableStateOf<Chapter?>(null) }
        // Long-lived gestures must use the current chapter after a page or mode change.
        val navigateChapter by rememberUpdatedState<(Boolean, Boolean) -> Unit> { forward, reset ->
            val available = if (forward) currentIndex < chapters.lastIndex else currentIndex > 0
            if (available) {
                if (forward) vm.dispatchNextChapter() else vm.dispatchPrevChapter()
                scope.launch {
                    if (reset) vm.clearChapterShell(scrollState)
                    if (vm.readingMode.value == ReadingMode.Page) {
                        if (!forward) delay(100)
                        scrollState.scrollTo(if (forward) 0 else scrollState.maxValue)
                    }
                }
            } else {
                val message = if (forward) Res.string.this_is_last_chapter else Res.string.this_is_first_chapter
                scope.launch { vm.showSnackBar(UiText.MStringResource(message)) }
            }
        }
        val next = remember { { navigateChapter(true, true) } }
        val previous = remember { { navigateChapter(false, true) } }
        IModalDrawer(
            state = drawerState,
            sheetContent = {
                val drawerScrollState = rememberLazyListState()
                // Scroll to current chapter when drawer opens
                LaunchedEffect(key1 = drawerState.targetValue) {
                    if (chapter != null && drawerState.targetValue == androidx.compose.material3.DrawerValue.Open) {
                        val drawerChapters = successState?.drawerChapters ?: emptyList()
                        if (drawerChapters.isNotEmpty()) {
                            val index = drawerChapters.indexOfFirst { it.id == chapter.id }
                            if (index != -1) {
                                scope.launch {
                                    drawerScrollState.scrollToItem(
                                        index,
                                        -drawerScrollState.layoutInfo.viewportEndOffset / 2
                                    )
                                }
                            }
                        }
                    }
                }
                AnimatedVisibility(
                    visible = true,
                    enter = slideInVertically(initialOffsetY = { -it }),
                    exit = slideOutVertically(targetOffsetY = { -it })
                ) {
                    ReaderScreenDrawer(
                        onReverseIcon = {
                            vm.toggleDrawerAsc()
                        },
                        onChapter = { ch ->
                            val index = chapters.indexOfFirst { it.id == ch.id }
                            if (index != -1) {
                                scope.launch {
                                    vm.clearChapterShell(scrollState)
                                    vm.getLocalChapter(ch.id)
                                }
                                scope.launch {
                                    scrollState.scrollTo(0)
                                }
                            }
                        },
                        chapter = chapter,
                        chapters = successState?.drawerChapters ?: emptyList(),
                        drawerScrollState = drawerScrollState,
                        onMap = { drawer ->
                            scope.launch {
                                try {
                                    val drawerChapters = successState?.drawerChapters ?: emptyList()
                                    val index = drawerChapters.indexOfFirst { it.id == chapter?.id }
                                    if (index != -1) {
                                        drawer.scrollToItem(
                                            index,
                                            -drawer.layoutInfo.viewportEndOffset / 2
                                        )
                                    }
                                } catch (e: Throwable) {
                                }
                            }
                        },
                    )
                }
            }
        ) {
            Box(Modifier.fillMaxSize()) {
                ReadingScreen(
                    readerState = readerState,
                    chapter = chapter,
                    vm = vm,
                    scrollState = scrollState,
                    lazyListState = lazyListState,
                    onNext = next,
                    onPrev = previous,
                    text = {
                        ReaderText(
                            vm = vm,
                            successState = successState,
                            swipeState = swipeState,
                            scrollState = scrollState,
                            lazyListState = lazyListState,
                            toggleReaderMode = { vm.toggleReaderMode() },
                            onNext = { navigateChapter(true, false) },
                            onPrev = { navigateChapter(false, false) },
                            onShowComments = { reviewChapter = it },
                            onCopyModeDone = { navController.navigate(NavigationRoutes.quoteCreation(it)) },
                        )
                    }
                ) {
                    if (successState == null || chapter == null) return@ReadingScreen
                    ReaderStatus(vm, successState)
                    ReaderDialogs(vm, successState, chapter) {
                        navController.navigate(NavigationRoutes.translationSettings)
                    }
                    ReaderChapterArtDialogs(
                        vm = vm,
                        state = successState,
                        chapter = chapter,
                        onNavigateToCharacterArtUpload = { title, chapterTitle, prompt ->
                            navController.navigate(
                                NavigationRoutes.characterArtUploadWithData(title, chapterTitle, prompt)
                            )
                        },
                        onCopyPrompt = {
                            scope.launch { vm.showSnackBar(UiText.MStringResource(Res.string.copied_to_clipboard)) }
                        },
                    )
                    ReaderDock(
                        modifier = Modifier.align(Alignment.BottomCenter),
                        vm = vm,
                        state = successState,
                        chapter = chapter,
                        currentChapterIndex = currentIndex,
                        drawerState = drawerState,
                        onNext = next,
                        onPrev = previous,
                        onSelectChapter = { selected ->
                            scope.launch {
                                vm.clearChapterShell(scrollState)
                                vm.navigateToChapter(selected.id)
                                vm.showSnackBar(UiText.DynamicString(selected.name))
                            }
                        },
                        onReviews = { reviewChapter = chapter },
                        onPlay = {
                            navController.navigateTo(
                                TTSV2ScreenSpec(
                                    bookId = successState.book.id,
                                    sourceId = successState.book.sourceId,
                                    chapterId = chapter.id,
                                    readingParagraph = 0,
                                )
                            )
                        },
                    )
                }

                val catalog = successState?.catalog
                val book = successState?.book

                ReaderScreenTopBar(
                    modifier = Modifier.align(Alignment.TopCenter),
                    isReaderModeEnable = successState?.isReaderModeEnabled ?: false,
                    finding = successState?.showFindInChapter == true,
                    isLoaded = successState?.isChapterLoaded ?: false,
                    onRefresh = {
                        scope.launch {
                            vm.loadChapterFromLocal(chapter?.id)
                        }
                    },
                    onRefreshFromRemote = {
                        scope.launch {
                            vm.fetchChapterFromRemote(chapter?.id)
                        }
                    },
                    chapter = chapter,
                    onWebView = {
                        try {
                            catalog?.let { catalog ->
                                val absoluteUrl = chapter?.key?.let { url ->
                                    ensureAbsoluteUrlForWebView(url, catalog.source)
                                }
                                navController.navigateTo(
                                    WebViewScreenSpec(
                                        url = absoluteUrl,
                                        sourceId = catalog.sourceId,
                                        chapterId = chapter?.id,
                                        bookId = book?.id,
                                        enableChapterFetch = true,
                                        enableChaptersFetch = false,
                                        enableBookFetch = false
                                    )
                                )
                            }
                        } catch (e: Throwable) {
                            scope.launch {
                                vm.showSnackBar(
                                    UiText.ExceptionString(
                                        e
                                    )
                                )
                            }
                        }
                    },
                    vm = vm,
                    onBookMark = {
                        vm.bookmarkChapter()
                    },
                    onPopBackStack = {
                        navController.safePopBackStack()
                    },
                    onChapterArt = {
                        vm.showChapterArtDialog()
                    },
                    hasPluginMenuItems = featurePlugins.isNotEmpty(),
                    onPluginMenu = {
                        showPluginMenu = true
                    }
                )

                // Plugin panel bottom sheet - uses ReaderPluginPanel for declarative UI
                if (showPluginMenu && featurePlugins.isNotEmpty()) {
                    ModalBottomSheet(
                        onDismissRequest = { showPluginMenu = false },
                        sheetState = rememberModalBottomSheetState()
                    ) {
                        ireader.presentation.ui.reader.plugins.ReaderPluginPanel(
                            plugins = featurePlugins,
                            context = ireader.plugin.api.PluginScreenContext(
                                bookId = bookId,
                                chapterId = chapterId,
                                bookTitle = successState?.book?.title,
                                chapterTitle = chapter?.name,
                                selectedText = null,
                                chapterContent = null
                            ),
                            onDismiss = { showPluginMenu = false },
                            initialPluginId = selectedPluginId
                        )
                    }
                }

                reviewChapter?.let { selected ->
                    val close = { reviewChapter = null }
                    ModalBottomSheet(onDismissRequest = close) {
                        ChapterReviewsFullSheet(
                            bookTitle = successState?.book?.title.orEmpty(),
                            chapterName = selected.name,
                            onDismiss = close,
                        )
                    }
                }

                if (successState?.showSettingsBottomSheet == true) {
                    ReaderSettingsBottomSheet(onDismiss = { vm.showSettingsBottomSheet = false }) { modifier ->
                        val reduced = remember(vm) { vm.readerPreferences.reducedAnimations().get() }
                        val picker: @Composable (() -> Unit) -> Unit = { close ->
                            FontPickerTab(vm, onSelect = close)
                        }
                        ReaderSettingsPanel(reducedMotion = reduced, modifier = modifier) { page ->
                            when (page) {
                                0 -> ReaderScreenTab(vm, onTextAlign = vm::saveTextAlignment, fontPicker = picker)
                                1 -> GeneralScreenTab(vm, onNavigate = { navController.navigate(it) })
                                2 -> ColorScreenTab(
                                    vm = vm,
                                    onBackgroundChange = vm::changeBackgroundColor,
                                    onChangeBrightness = { brightness ->
                                        if (context != null) {
                                            with(platformReader) { vm.saveBrightness(context, brightness) }
                                        }
                                    },
                                )
                                3 -> picker {}
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun LazyListState.getId(): Long? = kotlin.runCatching {
    layoutInfo.visibleItemsInfo.firstOrNull()?.key.toString()
        .substringAfter("-").toLong()
}.getOrNull()

