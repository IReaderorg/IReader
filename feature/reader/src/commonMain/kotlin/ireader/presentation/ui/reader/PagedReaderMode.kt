package ireader.presentation.ui.reader

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.toUri
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.ArrowBack
import ireader.core.icons.automirrored.filled.ArrowForward
import ireader.core.icons.filled.Battery0Bar
import ireader.core.icons.filled.Battery1Bar
import ireader.core.icons.filled.Battery2Bar
import ireader.core.icons.filled.Battery3Bar
import ireader.core.icons.filled.Battery4Bar
import ireader.core.icons.filled.Battery5Bar
import ireader.core.icons.filled.Battery6Bar
import ireader.core.icons.filled.BatteryFull
import ireader.core.icons.filled.CheckCircle
import ireader.core.icons.filled.RateReview
import ireader.core.icons.filled.Replay
import ireader.core.source.model.ImageUrl
import ireader.core.source.model.Page
import ireader.core.source.model.Text
import ireader.domain.models.entities.Chapter
import ireader.domain.models.prefs.mapTextAlign
import ireader.domain.utils.extensions.currentTimeToLong
import ireader.i18n.resources.Res
import ireader.i18n.resources.chapter_complete
import ireader.i18n.resources.continue_reading
import ireader.i18n.resources.image
import ireader.i18n.resources.loading_1
import ireader.i18n.resources.next_chapter
import ireader.i18n.resources.next_chapter_1
import ireader.i18n.resources.next_chapter_2
import ireader.i18n.resources.the_end
import ireader.i18n.resources.view_comments
import ireader.presentation.core.theme.formatSystemTime
import ireader.presentation.core.toComposeTextAlign
import ireader.presentation.core.util.batteryBarLevel
import ireader.presentation.core.util.currentBatteryLevel
import ireader.presentation.core.util.formatBatteryLevel
import ireader.presentation.core.util.formatPageProgress
import ireader.presentation.imageloader.IImageLoader
import ireader.presentation.ui.component.animations.animateFloat
import ireader.presentation.ui.component.animations.infiniteRepeatable
import ireader.presentation.ui.component.animations.scrollToPageRespectingPolicy
import ireader.presentation.ui.component.animations.tween
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.reader.components.BilingualMode
import ireader.presentation.ui.reader.components.BilingualText
import ireader.presentation.ui.reader.components.SelectableTranslatableText
import ireader.presentation.ui.reader.viewmodel.ReaderScreenViewModel
import ireader.presentation.ui.reader.viewmodel.ReaderState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** System-bar insets used for paged text layout. */
internal data class PagedLayoutInsets(val top: Dp, val bottom: Dp)

/**
 * Immersive reading uses the whole screen: no space is reserved for system
 * bars above the text or below the footer. Non-immersive readers keep the live
 * insets because their bars are permanently visible.
 */
internal fun pagedLayoutInsets(
    immersiveMode: Boolean,
    liveTop: Dp,
    liveBottom: Dp,
): PagedLayoutInsets = if (immersiveMode) {
    PagedLayoutInsets(0.dp, 0.dp)
} else {
    PagedLayoutInsets(liveTop, liveBottom)
}

/**
 * Height available for text on one paged-reader page, in pixels.
 *
 * The reader is edge-to-edge, so system bars must be removed from the page
 * budget together with the reader margins and the footer. The same inset values
 * are applied to [ContentPageView] padding so measurement and painting agree.
 */
internal fun pagedContentUsableHeightPx(
    screenHeightPx: Int,
    topMarginDp: Int,
    bottomMarginDp: Int,
    topInsetDp: Dp,
    bottomInsetDp: Dp,
    density: Float,
): Int {
    val topMarginPx = (topMarginDp * density).toInt()
    val bottomMarginPx = (bottomMarginDp * density).toInt()
    val topInsetPx = (topInsetDp.value * density).toInt()
    val bottomInsetPx = (bottomInsetDp.value * density).toInt()
    val bottomIndicatorPx = (24f * density).toInt()
    val indicatorPaddingPx = (6f * density).toInt()
    val safetyPaddingPx = (24f * density).toInt()

    return (screenHeightPx - topMarginPx - bottomMarginPx - topInsetPx - bottomInsetPx
        - bottomIndicatorPx - indicatorPaddingPx - safetyPaddingPx).coerceAtLeast(200)
}

/**
 * A real [Text] measures with fallback metrics until an async font (the default
 * reader font is a Google Font) has loaded. The resolved font can change line
 * width even when the height stays the same.
 */
internal fun fontMetricsKeyChanged(previous: IntSize, current: IntSize): Boolean =
    previous != current

/** Y offset that keeps the footer glued to the bottom of the page slot. */
internal fun pagedFooterTop(viewportHeightPx: Int, footerHeightPx: Int): Int =
    (viewportHeightPx - footerHeightPx).coerceAtLeast(0)

/**
 * Model representing an indexed paragraph on a page with clean pre-formatted display text.
 */
private data class IndexedParagraph(
    val originalIndex: Int,
    val page: Page,
    val displayText: String = if (page is Text) page.text else "",
    val sourceStart: Int = 0
) {
    fun highlight(match: ChapterMatch?) = match?.inFragment(originalIndex, sourceStart, displayText.length)
}

/**
 * Modern Horizontal Paged Reader Mode.
 *
 * Features:
 * - Real HorizontalPager with 60/120fps hardware-accelerated swipe physics.
 * - TextMeasurer pixel-perfect chunking matching exact viewport dimensions with NO vertical scrolling.
 * - Reliable Chapter Navigation: Resumes the saved page when a chapter is opened, and lands on the last page on backwards navigation.
 * - Start Boundary Page: Pull/tap to Previous Chapter with live title.
 * - End Boundary Page: Chapter Completion, View Comments/Reviews modal button, and Next Chapter action.
 * - 3-Zone Tap Navigation (Left: Prev, Center: Toggle UI, Right: Next).
 * - Race-condition-free navigation debouncing.
 */
@Composable
internal fun PagedReaderContent(
    vm: ReaderScreenViewModel,
    modifier: Modifier = Modifier,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onShowComments: (chapter: Chapter) -> Unit,
) {
    val readerState by vm.state.collectAsState()
    val successState = readerState as? ReaderState.Success
    val content = successState?.currentContent ?: emptyList()
    val chapter = successState?.currentChapter
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    // Size of a real Text measured with the resolved font. Async fonts (the
    // default reader font is a Google Font) make TextMeasurer use fallback
    // metrics on cold start; this key forces re-pagination once they change.
    var fontMetricsKey by remember { mutableStateOf(IntSize.Zero) }

    val currentIndex = vm.currentChapterIndex
    val chapters = vm.stateChapters
    val hasPrevChapter = currentIndex > 0
    val hasNextChapter = currentIndex < chapters.lastIndex
    val prevChapter = if (hasPrevChapter) chapters.getOrNull(currentIndex - 1) else null
    val nextChapter = if (hasNextChapter) chapters.getOrNull(currentIndex + 1) else null

    val preferences = rememberReaderTextPreferencesState(vm)

    val showCurrentTime by vm.showCurrentTime
    val platformContext = LocalPlatformContext.current
    val currentTimeText by produceState(
        initialValue = "",
        key1 = showCurrentTime,
        key2 = platformContext
    ) {
        if (!showCurrentTime) {
            value = ""
            return@produceState
        }
        while (true) {
            value = formatSystemTime(currentTimeToLong(), platformContext)
            delay(30_000L)
        }
    }
    val batteryLevel by produceState<Int?>(
        initialValue = null,
        key1 = platformContext
    ) {
        while (true) {
            value = currentBatteryLevel(platformContext)
            delay(60_000L)
        }
    }

    val topMarginVal = vm.topMargin.lazyValue
    val bottomMarginVal = vm.bottomMargin.lazyValue
    val leftMarginVal = vm.leftMargin.lazyValue
    val rightMarginVal = vm.rightMargin.lazyValue

    // Immersive reading has no system-bar padding on either end of the page,
    // and the same zero insets drive pagination, so cold and warm resumes agree.
    // Non-immersive readers still use the live system-bar insets.
    val systemBarPadding = WindowInsets.systemBars.asPaddingValues()
    val topInsetDp = systemBarPadding.calculateTopPadding()
    val bottomInsetDp = systemBarPadding.calculateBottomPadding()
    val layoutInsets = pagedLayoutInsets(
        immersiveMode = vm.immersiveMode.value,
        liveTop = topInsetDp,
        liveBottom = bottomInsetDp,
    )
    val layoutTopInsetDp = layoutInsets.top
    val layoutBottomInsetDp = layoutInsets.bottom
    val pagePadding = PaddingValues(
        top = topMarginVal.dp + layoutTopInsetDp,
        bottom = bottomMarginVal.dp + layoutBottomInsetDp,
        start = leftMarginVal.dp,
        end = rightMarginVal.dp,
    )

    // Navigation guard to prevent race conditions during rapid tapping/swiping
    var isNavigatingChapter by remember { mutableStateOf(false) }
    var lastNavTime by remember { mutableStateOf(0L) }
    val navDebounceMs = 400L

    fun safeNavigatePrev() {
        val now = currentTimeToLong()
        if (!isNavigatingChapter && (now - lastNavTime) > navDebounceMs && hasPrevChapter) {
            isNavigatingChapter = true
            lastNavTime = now
            onPrev()
        }
    }

    fun safeNavigateNext() {
        val now = currentTimeToLong()
        if (!isNavigatingChapter && (now - lastNavTime) > navDebounceMs && hasNextChapter) {
            isNavigatingChapter = true
            lastNavTime = now
            onNext()
        }
    }

    // Reset navigation flag when chapter changes
    LaunchedEffect(chapter?.id) {
        isNavigatingChapter = false
    }

    val styleParams = remember(
        preferences.fontSize,
        preferences.lineHeight,
        preferences.letterSpacing,
        preferences.fontWeight,
        preferences.paragraphIndent,
        preferences.textAlignment,
        preferences.textColor,
        preferences.fontFamily
    ) {
        TextStyleParams(
            fontSize = preferences.fontSize,
            lineHeight = preferences.lineHeight,
            letterSpacing = preferences.letterSpacing,
            fontWeight = preferences.fontWeight,
            paragraphIndent = preferences.paragraphIndent,
            textAlignment = preferences.textAlignment,
            textColor = preferences.textColor,
            fontFamily = preferences.fontFamily
        )
    }

    // Measure once with a real Text so the async font is resolved. Without this,
    // cold-start pagination uses fallback metrics and the rendered text overflows
    // once the real font arrives; warm resume is fine because the font is cached.
    Layout(
        content = {
            Text(
                text = "Ag",
                style = styleParams.textStyle,
                onTextLayout = { layoutResult ->
                    val measuredSize = layoutResult.size
                    if (fontMetricsKeyChanged(fontMetricsKey, measuredSize)) {
                        fontMetricsKey = measuredSize
                    }
                }
            )
        }
    ) { measurables, constraints ->
        measurables.first().measure(constraints.copy(minWidth = 0, minHeight = 0))
        layout(0, 0) {}
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val screenWidthPx = constraints.maxWidth
        val screenHeightPx = constraints.maxHeight

        // Partition content into pages using TextMeasurer for exact pixel fitting
        val contentPages: List<List<IndexedParagraph>> = remember(
            content,
            styleParams.textStyle,
            preferences.fontSize,
            preferences.paragraphIndent,
            preferences.distanceBetweenParagraphs,
            topMarginVal,
            bottomMarginVal,
            leftMarginVal,
            rightMarginVal,
            layoutTopInsetDp,
            layoutBottomInsetDp,
            screenHeightPx,
            screenWidthPx,
            fontMetricsKey,
            density.density
        ) {
            partitionContentWithMeasurer(
                content = content,
                textMeasurer = textMeasurer,
                textStyle = styleParams.textStyle,
                fontSize = preferences.fontSize,
                paragraphIndent = preferences.paragraphIndent,
                distanceBetweenParagraphsDp = preferences.distanceBetweenParagraphs,
                topMarginDp = topMarginVal,
                bottomMarginDp = bottomMarginVal,
                leftMarginDp = leftMarginVal,
                rightMarginDp = rightMarginVal,
                topInsetDp = layoutTopInsetDp,
                bottomInsetDp = layoutBottomInsetDp,
                viewportHeightPx = screenHeightPx,
                viewportWidthPx = screenWidthPx,
                densityDpi = density.density
            )
        }

        val totalContentPages = contentPages.size.coerceAtLeast(1)
        val hasStartPage = hasPrevChapter
        val startPageOffset = if (hasStartPage) 1 else 0
        // Total pager items = (1 if prev chapter exists) + contentPages + (1 for end/comments page)
        val totalPagerCount = startPageOffset + totalContentPages + 1

        val initialPagerPage = resolvePagedInitialPage(
            savedPage = scrollPositionToPagedPage(chapter?.lastPageRead ?: 0L),
            startPageOffset = startPageOffset,
            totalContentPages = totalContentPages,
            scrollToEnd = vm.scrollToEndOnChapterChange,
        ).coerceIn(0, totalPagerCount - 1)

        val pagerState = rememberPagerState(initialPage = initialPagerPage) { totalPagerCount }

        // Restore the persisted page index once per chapter. Page mode stores the
        // 1-based content page in Chapter.lastPageRead, just like continuous mode
        // stores a paragraph index there.
        val currentChapterId = chapter?.id
        var restoredChapterId by remember { mutableStateOf<Long?>(null) }

        LaunchedEffect(currentChapterId, chapter?.lastPageRead, content.size) {
            val chapterId = currentChapterId ?: return@LaunchedEffect
            if (restoredChapterId == chapterId || contentPages.isEmpty()) return@LaunchedEffect

            val isGoingBack = vm.scrollToEndOnChapterChange
            // Read the persisted position from the database so a stale cached ViewModel
            // state cannot make the reader restart at page 1.
            val savedPosition = vm.getChapterUseCase.findChapterById(chapterId)?.lastPageRead
                ?: chapter?.lastPageRead ?: 0L
            val targetPage = resolvePagedInitialPage(
                savedPage = scrollPositionToPagedPage(savedPosition),
                startPageOffset = startPageOffset,
                totalContentPages = totalContentPages,
                scrollToEnd = isGoingBack,
            ).coerceIn(0, totalPagerCount - 1)

            pagerState.scrollToPage(targetPage)
            if (isGoingBack) vm.scrollToEndOnChapterChange = false
            restoredChapterId = chapterId
        }

        val activeMatch = successState?.activeMatch
        LaunchedEffect(activeMatch, contentPages, restoredChapterId, startPageOffset) {
            if (activeMatch == null || restoredChapterId != currentChapterId) return@LaunchedEffect
            val page = contentPages.indexOfFirst { items -> items.any { it.highlight(activeMatch) != null } }
            if (page >= 0) pagerState.scrollToPage(page + startPageOffset)
        }

        // Collect volume key / external page navigation events
        LaunchedEffect(pagerState, totalPagerCount, hasPrevChapter, hasNextChapter) {
            vm.pageNavigationEvents.collect { event ->
                val targetPage = pagerState.targetPage
                when (event) {
                    is PageNavigationEvent.Next -> {
                        if (targetPage < totalPagerCount - 1) {
                            pagerState.scrollToPageRespectingPolicy(targetPage + 1)
                        } else if (hasNextChapter) {
                            safeNavigateNext()
                        }
                    }
                    is PageNavigationEvent.Prev -> {
                        if (targetPage > 0) {
                            pagerState.scrollToPageRespectingPolicy(targetPage - 1)
                        } else if (hasPrevChapter) {
                            safeNavigatePrev()
                        }
                    }
                }
            }
        }

        // Track current page & reading time
        val currentContentPageIndex by remember(pagerState, hasStartPage, startPageOffset, totalContentPages) {
            derivedStateOf {
                val rawPage = pagerState.currentPage
                if (hasStartPage && rawPage == 0) {
                    1
                } else if (rawPage >= startPageOffset + totalContentPages) {
                    totalContentPages
                } else {
                    (rawPage - startPageOffset + 1).coerceIn(1, totalContentPages)
                }
            }
        }

        LaunchedEffect(currentContentPageIndex, totalContentPages, restoredChapterId, currentChapterId) {
            vm.updatePagedPageInfo(currentContentPageIndex, totalContentPages)
            if (totalContentPages > 0 && !vm.isLoading) {
                val progress = (currentContentPageIndex - 1).toFloat() / totalContentPages.toFloat()
                vm.updateReadingTimeEstimation(progress)
            }
            // Persist the page so leaving and reopening the chapter resumes here.
            // Wait until restoration for this chapter completed, otherwise the transient
            // pager position would overwrite the saved page.
            if (restoredChapterId == currentChapterId && !isNavigatingChapter && contentPages.isNotEmpty()) {
                vm.saveScrollPosition(pagedPageToScrollPosition(currentContentPageIndex))
            }
        }

        // Debounced toggle reader mode for center tap
        var lastToggleTime by remember { mutableStateOf(0L) }
        fun debouncedToggle() {
            val now = currentTimeToLong()
            if (now - lastToggleTime > 250L) {
                lastToggleTime = now
                vm.toggleReaderMode()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(totalPagerCount, hasPrevChapter, hasNextChapter) {
                    detectTapGestures(
                        onTap = { offset ->
                            val xRatio = offset.x / size.width
                            when {
                                xRatio < 0.25f -> {
                                    // Tap Left: Previous page
                                    if (pagerState.currentPage > 0) {
                                        scope.launch {
                                            pagerState.scrollToPageRespectingPolicy(pagerState.currentPage - 1)
                                        }
                                    } else if (hasPrevChapter) {
                                        safeNavigatePrev()
                                    }
                                }
                                xRatio > 0.75f -> {
                                    // Tap Right: Next page
                                    if (pagerState.currentPage < totalPagerCount - 1) {
                                        scope.launch {
                                            pagerState.scrollToPageRespectingPolicy(pagerState.currentPage + 1)
                                        }
                                    } else if (hasNextChapter) {
                                        safeNavigateNext()
                                    }
                                }
                                else -> {
                                    // Tap Center (25% - 75%): Toggle reader controls
                                    debouncedToggle()
                                }
                            }
                        }
                    )
                }
        ) {
            HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    beyondViewportPageCount = 1
                ) { pageIndex ->
                    when {
                        hasStartPage && pageIndex == 0 -> {
                            // Previous Chapter Transition Page
                            StartChapterTransitionPage(
                                prevChapter = prevChapter,
                                currentChapter = chapter,
                                textColor = vm.readerForeground,
                                backgroundColor = vm.readerBackground,
                                onNavigatePrev = { safeNavigatePrev() }
                            )
                        }
                        pageIndex >= (startPageOffset + totalContentPages) -> {
                            // End of Chapter & Comments Void Page
                            EndChapterCompletionPage(
                                chapter = chapter,
                                nextChapter = nextChapter,
                                hasNextChapter = hasNextChapter,
                                textColor = vm.readerForeground,
                                backgroundColor = vm.readerBackground,
                                isLoading = vm.isLoading,
                                onShowComments = { chapter?.let { onShowComments(it) } },
                                onNextChapter = { safeNavigateNext() },
                                onReRead = {
                                    scope.launch {
                                        pagerState.scrollToPageRespectingPolicy(startPageOffset)
                                    }
                                }
                            )
                        }
                        else -> {
                            // Content Page
                            val contentIndex = pageIndex - startPageOffset
                            val pageParagraphs = contentPages.getOrNull(contentIndex) ?: emptyList()

                            ContentPageView(
                                paragraphs = pageParagraphs,
                                activeMatch = activeMatch,
                                contentPadding = pagePadding,
                                translationForParagraph = vm::getTranslationForParagraph,
                                onTranslate = vm::showParagraphTranslation,
                                preferences = preferences,
                                styleParams = styleParams,
                                currentPage = contentIndex + 1,
                                totalPages = totalContentPages,
                                currentTime = currentTimeText,
                                batteryLevel = batteryLevel,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
        }
    }
}

/**
 * Renders the content paragraphs for a single page with pure zero-scroll layout.
 */
@Composable
private fun ContentPageView(
    paragraphs: List<IndexedParagraph>,
    activeMatch: ChapterMatch?,
    contentPadding: PaddingValues,
    translationForParagraph: (Int) -> String?,
    onTranslate: (String) -> Unit,
    preferences: ReaderTextPreferencesState,
    styleParams: TextStyleParams,
    currentPage: Int,
    totalPages: Int,
    currentTime: String,
    batteryLevel: Int?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        // Measure text at its natural height and pin the footer separately.
        // Capping the text block clipped glyph tails (e.g. "p" became "D")
        // even when there was still a gap above the footer.
        Layout(
            content = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    paragraphs.forEachIndexed { idx, item ->
                        if (idx > 0 && preferences.distanceBetweenParagraphs > 0) {
                            Spacer(modifier = Modifier.height(preferences.distanceBetweenParagraphs.dp))
                        }
                        PagedParagraphView(
                            item = item,
                            highlight = item.highlight(activeMatch),
                            translationForParagraph = translationForParagraph,
                            onTranslate = onTranslate,
                            preferences = preferences,
                            styleParams = styleParams,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Bottom Page Indicator: page / total (percent), optional clock, battery
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val footerColor = styleParams.textColor.copy(alpha = 0.5f)
                    val footerStyle = TextStyle(
                        color = footerColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = formatPageProgress(currentPage, totalPages),
                        style = footerStyle,
                        modifier = Modifier.weight(1f)
                    )
                    if (currentTime.isNotEmpty()) {
                        Text(
                            text = currentTime,
                            style = footerStyle,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    if (batteryLevel != null) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = batteryLevelIcon(batteryLevel),
                                contentDescription = null,
                                tint = footerColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = formatBatteryLevel(batteryLevel),
                                style = footerStyle
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        ) { measurables, constraints ->
            val footerPlaceable = measurables[1].measure(constraints.copy(minHeight = 0))
            val textPlaceable = measurables[0].measure(
                constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity)
            )
            val width = if (constraints.maxWidth != Constraints.Infinity) {
                constraints.maxWidth
            } else {
                maxOf(textPlaceable.width, footerPlaceable.width)
            }
            val height = if (constraints.maxHeight != Constraints.Infinity) {
                constraints.maxHeight
            } else {
                textPlaceable.height + footerPlaceable.height
            }
            layout(width, height) {
                textPlaceable.place(0, 0)
                footerPlaceable.place(0, pagedFooterTop(height, footerPlaceable.height))
            }
        }
    }
}

/**
 * Renders an individual paragraph on a paged view without extra unpredictable newlines.
 */
@Composable
private fun PagedParagraphView(
    item: IndexedParagraph,
    highlight: IntRange?,
    translationForParagraph: (Int) -> String?,
    onTranslate: (String) -> Unit,
    preferences: ReaderTextPreferencesState,
    styleParams: TextStyleParams,
    modifier: Modifier = Modifier
) {
    when (val page = item.page) {
        is ImageUrl -> {
            val localizeHelper = LocalLocalizeHelper.current
            val context = LocalPlatformContext.current
            val isLoading = remember { mutableStateOf(false) }
            Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxWidth()) {
                IImageLoader(
                    modifier = Modifier
                        .fillMaxWidth()
                        .requiredHeight(400.dp),
                    model = ImageRequest.Builder(context = context).data(page.url.toUri()).diskCachePolicy(CachePolicy.DISABLED).build(),
                    contentDescription = localizeHelper?.localize(Res.string.image),
                    contentScale = ContentScale.Fit,
                    onLoading = { isLoading.value = true },
                    onError = { isLoading.value = false },
                    onSuccess = { isLoading.value = false },
                )
                if (isLoading.value) {
                    CircularProgressIndicator()
                }
            }
        }
        is Text -> {
            val textToDisplay = item.displayText
            val translatedText = if (preferences.bilingualModeEnabled) {
                translationForParagraph(item.originalIndex)
            } else null

            if (preferences.bilingualModeEnabled && translatedText != null) {
                val bilingualMode = if (preferences.bilingualModeLayout == 0) {
                    BilingualMode.SIDE_BY_SIDE
                } else {
                    BilingualMode.PARAGRAPH_BY_PARAGRAPH
                }
                BilingualText(
                    originalText = textToDisplay,
                    highlight = highlight,
                    translatedText = translatedText,
                    mode = bilingualMode,
                    modifier = modifier.fillMaxWidth(),
                    fontSize = styleParams.fontSize.sp,
                    fontFamily = styleParams.fontFamily,
                    textAlign = mapTextAlign(styleParams.textAlignment).toComposeTextAlign(),
                    originalColor = styleParams.textColor,
                    translatedColor = styleParams.textColor.copy(alpha = 0.9f),
                    lineHeight = styleParams.lineHeight.sp,
                    letterSpacing = styleParams.letterSpacing.sp,
                    fontWeight = FontWeight(styleParams.fontWeight)
                )
            } else if (preferences.bionicReadingMode) {
                val bionicText = remember(textToDisplay, styleParams.fontWeight) {
                    buildAnnotatedString {
                        textToDisplay.split(" ").forEach { s ->
                            s.forEachIndexed { charIndex, c ->
                                if (charIndex <= (s.length / 2)) {
                                    withStyle(style = SpanStyle(fontWeight = FontWeight.SemiBold)) {
                                        append(c)
                                    }
                                } else {
                                    withStyle(style = SpanStyle(fontWeight = FontWeight.Light)) {
                                        append(c)
                                    }
                                }
                            }
                            append(" ")
                        }
                    }
                }
                Text(
                    text = bionicText.withMatch(highlight),
                    modifier = modifier.fillMaxWidth().readerShadow(preferences),
                    fontSize = styleParams.fontSize.sp,
                    fontFamily = styleParams.fontFamily,
                    textAlign = mapTextAlign(styleParams.textAlignment).toComposeTextAlign(),
                    color = styleParams.textColor,
                    lineHeight = styleParams.lineHeight.sp,
                    letterSpacing = styleParams.letterSpacing.sp,
                    fontWeight = FontWeight(styleParams.fontWeight),
                )
            } else {
                SelectableTranslatableText(
                    text = textToDisplay,
                    highlight = highlight,
                    modifier = modifier.fillMaxWidth().readerShadow(preferences),
                    fontSize = styleParams.fontSize.sp,
                    fontFamily = styleParams.fontFamily,
                    textAlign = mapTextAlign(styleParams.textAlignment).toComposeTextAlign(),
                    color = styleParams.textColor,
                    lineHeight = styleParams.lineHeight.sp,
                    letterSpacing = styleParams.letterSpacing.sp,
                    fontWeight = FontWeight(styleParams.fontWeight),
                    selectable = preferences.selectable,
                    paragraphTranslationEnabled = preferences.paragraphTranslationEnabled,
                    onTranslateRequest = onTranslate
                )
            }
        }
        else -> {}
    }
}

/**
 * Start Transition Page: Drag or tap to go to Previous Chapter.
 */
@Composable
private fun StartChapterTransitionPage(
    prevChapter: Chapter?,
    currentChapter: Chapter?,
    textColor: Color,
    backgroundColor: Color,
    onNavigatePrev: () -> Unit
) {
    val localizeHelper = LocalLocalizeHelper.current
    val infiniteTransition = rememberInfiniteTransition(label = "prevTransition")
    val arrowOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arrowFloat"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .clickable { onNavigatePrev() }
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = textColor.copy(alpha = 0.08f),
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Previous Chapter",
                        tint = textColor.copy(alpha = 0.8f),
                        modifier = Modifier
                            .size(28.dp)
                            .graphicsLayer { translationX = arrowOffset }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "PREVIOUS CHAPTER",
                color = textColor.copy(alpha = 0.5f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            val prevChapterTitle = previousChapterTitle(prevChapter?.name)
            Text(
                text = prevChapterTitle.text,
                color = textColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = prevChapterTitle.maxLines
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = localizeHelper?.localize(Res.string.next_chapter_2) ?: "NEXT CHAPTER",
                color = textColor.copy(alpha = 0.5f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            val currentChapterTitle = nextChapterTitle(
                currentChapter?.name,
                localizeHelper?.localize(Res.string.next_chapter_1) ?: "Next Chapter",
            )
            Text(
                text = currentChapterTitle.text,
                color = textColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = currentChapterTitle.maxLines
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Tap or swipe left to read",
                color = textColor.copy(alpha = 0.4f),
                fontSize = 12.sp
            )
        }
    }
}

/**
 * End Completion Page: Shows completion badge, comments/reviews button, and next chapter action.
 */
@Composable
private fun EndChapterCompletionPage(
    chapter: Chapter?,
    nextChapter: Chapter?,
    hasNextChapter: Boolean,
    textColor: Color,
    backgroundColor: Color,
    isLoading: Boolean,
    onShowComments: () -> Unit,
    onNextChapter: () -> Unit,
    onReRead: () -> Unit
) {
    val localizeHelper = LocalLocalizeHelper.current
    val infiniteTransition = rememberInfiniteTransition(label = "nextPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            // Chapter complete icon
            Surface(
                shape = CircleShape,
                color = textColor.copy(alpha = 0.08f),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = textColor.copy(alpha = 0.7f),
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = localizeHelper?.localize(Res.string.chapter_complete) ?: "Chapter Complete",
                color = textColor.copy(alpha = 0.5f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            val chapterTitle = chapterNameForDisplay(chapter?.name.orEmpty())
            Text(
                text = chapterTitle.text,
                color = textColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = chapterTitle.maxLines
            )

            Spacer(modifier = Modifier.height(24.dp))

            // View Comments & Reviews Button
            OutlinedButton(
                onClick = onShowComments,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor),
                border = BorderStroke(1.dp, textColor.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .height(44.dp)
                    .widthIn(min = 160.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.RateReview,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = textColor.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = localizeHelper?.localize(Res.string.view_comments) ?: "Comments & Reviews",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = textColor.copy(alpha = 0.9f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = localizeHelper?.localize(Res.string.loading_1) ?: "Loading...",
                    color = textColor.copy(alpha = 0.5f),
                    fontSize = 12.sp
                )
            } else if (hasNextChapter) {
                // Next Chapter CTA
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onNextChapter() }
                        .graphicsLayer {
                            scaleX = pulseScale
                            scaleY = pulseScale
                        }
                        .padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = localizeHelper?.localize(Res.string.next_chapter) ?: "Next Chapter",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    val nextTitleDisplay = chapterNameForDisplay(nextChapter?.name.orEmpty())
                    Text(
                        text = nextTitleDisplay.text,
                        color = textColor.copy(alpha = 0.6f),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        maxLines = nextTitleDisplay.maxLines
                    )
                }
            } else {
                // End of Book / Caught up
                Text(
                    text = localizeHelper?.localize(Res.string.the_end) ?: "The End",
                    color = textColor.copy(alpha = 0.5f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Re-read Button
            OutlinedButton(
                onClick = onReRead,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor),
                border = BorderStroke(0.5.dp, textColor.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Replay,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = textColor.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "First Page",
                    fontSize = 12.sp,
                    color = textColor.copy(alpha = 0.7f)
                )
            }
        }
    }
}

/**
 * Splits chapter content into pages using exact TextMeasurer layout calculations.
 * Measures text using the exact font, size, line height, and pixel constraints,
 * cleanly breaking paragraphs at word/sentence boundaries so that every page
 * fits 100% within the viewport without requiring vertical scrolling or cutting text.
 */
private fun partitionContentWithMeasurer(
    content: List<Page>,
    textMeasurer: TextMeasurer,
    textStyle: TextStyle,
    fontSize: Int,
    paragraphIndent: Int,
    distanceBetweenParagraphsDp: Int,
    topMarginDp: Int,
    bottomMarginDp: Int,
    leftMarginDp: Int,
    rightMarginDp: Int,
    topInsetDp: Dp,
    bottomInsetDp: Dp,
    viewportHeightPx: Int,
    viewportWidthPx: Int,
    densityDpi: Float
): List<List<IndexedParagraph>> {
    if (content.isEmpty()) return emptyList()

    val effectiveWidth = if (viewportWidthPx > 0) viewportWidthPx else 1080
    val effectiveHeight = if (viewportHeightPx > 0) viewportHeightPx else 1920

    val leftMarginPx = (leftMarginDp * densityDpi).toInt()
    val rightMarginPx = (rightMarginDp * densityDpi).toInt()

    val usableWidthPx = (effectiveWidth - leftMarginPx - rightMarginPx).coerceAtLeast(200)
    val usableHeightPx = pagedContentUsableHeightPx(
        screenHeightPx = effectiveHeight,
        topMarginDp = topMarginDp,
        bottomMarginDp = bottomMarginDp,
        topInsetDp = topInsetDp,
        bottomInsetDp = bottomInsetDp,
        density = densityDpi,
    )
    val constraints = Constraints(maxWidth = usableWidthPx)
    val paragraphSpacingPx = (distanceBetweenParagraphsDp * densityDpi).coerceAtLeast(0f)

    val pages = mutableListOf<List<IndexedParagraph>>()
    var currentPageItems = mutableListOf<IndexedParagraph>()
    var currentHeightOnPage = 0f

    fun flushPage() {
        if (currentPageItems.isNotEmpty()) {
            pages.add(currentPageItems)
            currentPageItems = mutableListOf()
            currentHeightOnPage = 0f
        }
    }

    content.forEachIndexed { originalIndex, page ->
        when (page) {
            is ImageUrl -> {
                flushPage()
                pages.add(listOf(IndexedParagraph(originalIndex, page)))
            }
            is Text -> {
                var remainingText = page.text
                var isFirstChunkOfParagraph = true

                while (remainingText.isNotEmpty()) {
                    val spacingBefore = if (currentPageItems.isNotEmpty()) paragraphSpacingPx else 0f
                    val availableHeight = usableHeightPx - currentHeightOnPage - spacingBefore

                    val indentStr = if (isFirstChunkOfParagraph && paragraphIndent > 0) {
                        " ".repeat((paragraphIndent / 2).coerceAtLeast(0))
                    } else ""
                    val textToMeasure = indentStr + remainingText

                    val measureResult = textMeasurer.measure(
                        text = AnnotatedString(textToMeasure),
                        style = textStyle,
                        constraints = constraints
                    )

                    val singleLineHeight = if (measureResult.lineCount > 0) {
                        measureResult.getLineBottom(0)
                    } else {
                        (fontSize * 1.5f * densityDpi)
                    }

                    // If remaining space cannot fit even one single line, flush to a fresh page
                    if (currentPageItems.isNotEmpty() && availableHeight < singleLineHeight) {
                        flushPage()
                        continue
                    }

                    val currentAvailableHeight = usableHeightPx - currentHeightOnPage - (if (currentPageItems.isNotEmpty()) paragraphSpacingPx else 0f)

                    if (measureResult.size.height <= currentAvailableHeight) {
                        // Entire remaining text fits completely on current page!
                        currentPageItems.add(
                            IndexedParagraph(
                                originalIndex = originalIndex,
                                page = page,
                                displayText = textToMeasure,
                                sourceStart = page.text.length - remainingText.length - indentStr.length
                            )
                        )
                        currentHeightOnPage += (if (currentPageItems.size > 1) paragraphSpacingPx else 0f) + measureResult.size.height
                        remainingText = ""
                    } else {
                        // Overflow: find the exact line that fits within currentAvailableHeight
                        var lastFittingLine = -1
                        for (lineIdx in 0 until measureResult.lineCount) {
                            if (measureResult.getLineBottom(lineIdx) <= currentAvailableHeight) {
                                lastFittingLine = lineIdx
                            } else {
                                break
                            }
                        }

                        if (lastFittingLine < 0) {
                            if (currentPageItems.isNotEmpty()) {
                                flushPage()
                                continue
                            } else {
                                // If even 1 line exceeds on empty page, allow at least 1 line
                                lastFittingLine = 0
                            }
                        }

                        // Measure character offset at end of lastFittingLine
                        val rawCutInMeasured = measureResult.getLineEnd(lastFittingLine, visibleEnd = true)
                        val rawCutInRemaining = (rawCutInMeasured - indentStr.length).coerceIn(1, remainingText.length)
                        val cleanCut = findCleanBreak(remainingText, rawCutInRemaining)

                        val chunkText = remainingText.substring(0, cleanCut).trimEnd()
                        val nextRemaining = remainingText.substring(cleanCut).trimStart()

                        if (chunkText.isNotEmpty()) {
                            val chunkDisplay = indentStr + chunkText
                            val chunkMeasure = textMeasurer.measure(
                                text = AnnotatedString(chunkDisplay),
                                style = textStyle,
                                constraints = constraints
                            )
                            currentPageItems.add(
                                IndexedParagraph(
                                    originalIndex = originalIndex,
                                    page = page,
                                    displayText = chunkDisplay,
                                    sourceStart = page.text.length - remainingText.length - indentStr.length
                                )
                            )
                            currentHeightOnPage += (if (currentPageItems.size > 1) paragraphSpacingPx else 0f) + chunkMeasure.size.height
                        }

                        remainingText = nextRemaining
                        isFirstChunkOfParagraph = false
                        flushPage()
                    }
                }
            }
            else -> {
                currentPageItems.add(IndexedParagraph(originalIndex, page))
            }
        }
    }

    flushPage()

    return pages.ifEmpty { listOf(emptyList()) }
}

/**
 * Finds a natural break point (sentence, punctuation, or space) near rawCutOffset
 * so words are not cut in half across pages.
 */
private fun findCleanBreak(text: String, rawCutOffset: Int): Int {
    if (rawCutOffset >= text.length) return text.length
    if (rawCutOffset <= 0) return text.length.coerceAtMost(1)

    val targetLimit = rawCutOffset.coerceIn(1, text.length)
    val minLimit = (targetLimit * 0.7f).toInt().coerceAtLeast(1)

    // 1. Sentence ending (. ! ? 。 ！？) followed by space/quote/newline
    val sentenceRegex = Regex("[.!?。！？][\\s\"'”’)\n]")
    val sentenceMatch = sentenceRegex.findAll(text.substring(0, targetLimit))
        .lastOrNull { it.range.first >= minLimit }
    if (sentenceMatch != null) {
        return sentenceMatch.range.last + 1
    }

    // 2. Newline '\n'
    val newlineIdx = text.lastIndexOf('\n', targetLimit - 1)
    if (newlineIdx >= minLimit) {
        return newlineIdx + 1
    }

    // 3. Space ' '
    val spaceIdx = text.lastIndexOf(' ', targetLimit - 1)
    if (spaceIdx >= minLimit) {
        return spaceIdx + 1
    }

    // 4. Punctuation mark (, ; : ， ； ：)
    val punctIdx = text.lastIndexOfAny(charArrayOf(',', ';', ':', '，', '；', '：'), targetLimit - 1)
    if (punctIdx >= minLimit) {
        return punctIdx + 1
    }

    // 5. Fallback to targetLimit
    return targetLimit
}

private fun batteryLevelIcon(level: Int?): ImageVector = when (batteryBarLevel(level)) {
    0 -> Icons.Filled.Battery0Bar
    1 -> Icons.Filled.Battery1Bar
    2 -> Icons.Filled.Battery2Bar
    3 -> Icons.Filled.Battery3Bar
    4 -> Icons.Filled.Battery4Bar
    5 -> Icons.Filled.Battery5Bar
    6 -> Icons.Filled.Battery6Bar
    else -> Icons.Filled.BatteryFull
}

