package ireader.presentation.ui.reader

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.KeyboardArrowDown
import ireader.core.icons.filled.KeyboardArrowUp
import ireader.domain.models.entities.Chapter
import ireader.domain.preferences.prefs.ReadingMode
import ireader.domain.utils.extensions.currentTimeToLong
import ireader.presentation.core.theme.LocalEInkMode
import ireader.presentation.ui.component.animations.animateFloat
import ireader.presentation.ui.component.animations.infiniteRepeatable
import ireader.presentation.ui.component.animations.tween
import ireader.presentation.ui.core.modifier.supportDesktopScroll
import ireader.presentation.ui.reader.reverse_swip_refresh.ISwipeRefreshIndicator
import ireader.presentation.ui.reader.reverse_swip_refresh.MultiSwipeRefresh
import ireader.presentation.ui.reader.reverse_swip_refresh.SwipeRefreshState
import ireader.presentation.ui.reader.viewmodel.ReaderPreloadPolicy
import ireader.presentation.ui.reader.viewmodel.ReaderScreenViewModel
import ireader.presentation.ui.reader.viewmodel.ReaderState
import kotlinx.coroutines.launch

/**
 * Enum representing tap zones for page mode navigation.
 * LEFT: 30% of screen width - previous page
 * CENTER: 40% of screen width - toggle reader mode
 * RIGHT: 30% of screen width - next page
 */
private enum class TapZone {
    LEFT, CENTER, RIGHT
}

/**
 * The pager owns all taps in page mode: left/right change pages and the centre
 * toggles the controls. The outer tap handler must stay disabled there or it
 * opens the bottom bar on every page turn, covering the footer and last lines.
 */
internal fun shouldToggleReaderModeOnParentTap(readingMode: ReadingMode): Boolean =
    readingMode != ReadingMode.Page

/**
 * Determine the tap zone based on x-coordinate and screen width.
 * LEFT: 30% of screen width - previous page
 * CENTER: 40% of screen width - toggle reader mode
 * RIGHT: 30% of screen width - next page
 */
private fun getTapZone(x: Float, screenWidth: Float): TapZone {
    return when {
        x < screenWidth * 0.3f -> TapZone.LEFT
        x > screenWidth * 0.7f -> TapZone.RIGHT
        else -> TapZone.CENTER
    }
}

// The pager already includes the user's margins in both pagination and page rendering.
internal fun readerViewportPadding(mode: ReadingMode, margins: PaddingValues): PaddingValues =
    if (mode == ReadingMode.Page) PaddingValues(0.dp) else margins

@Composable
fun ReaderText(
    vm: ReaderScreenViewModel,
    successState: ReaderState.Success?,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    swipeState: SwipeRefreshState,
    scrollState: ScrollState,
    lazyListState: LazyListState,
    toggleReaderMode: () -> Unit,
    onShowComments: (chapter: Chapter) -> Unit,
    modifier: Modifier = Modifier,
    onCopyModeDone: ((ireader.domain.models.quote.QuoteCreationParams) -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scope = rememberCoroutineScope()

    var isTransitioning by remember { mutableStateOf(false) }
    val mode = vm.readingMode.value
    LaunchedEffect(successState?.currentChapter?.id, mode) {
        if (successState != null &&
            ReaderPreloadPolicy.shouldShowTransitionSpinner(mode, successState.isInstantTransition)
        ) {
            ReaderPreloadPolicy.awaitTransition { isTransitioning = it }
        }
    }

    // Add debounce mechanism for toggleReaderMode
    var lastToggleTime by remember { mutableStateOf(0L) }
    val debounceInterval = 500L // 500ms debounce

    val debouncedToggleReaderMode = remember {
        {
            val currentTime = currentTimeToLong()
            if (currentTime - lastToggleTime > debounceInterval) {
                lastToggleTime = currentTime
                toggleReaderMode()
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .clickable(
                enabled = shouldToggleReaderModeOnParentTap(vm.readingMode.value),
                interactionSource = interactionSource,
                indication = null
            ) {
                debouncedToggleReaderMode()
            }
            .supportDesktopScroll(
                scrollState,
                scope,
                enable = false // Disabled — paged mode uses HorizontalPager only
            )
            .supportDesktopScroll(
                lazyListState,
                scope,
                enable = vm.readingMode.value == ReadingMode.Continues
            )
            .fillMaxSize()
            .background(vm.readerBackground),
    ) {
        if (!LocalEInkMode.current) {
            ReaderBackdropImage(vm.readerBackgroundId.value)
        }

        // Check if at boundaries for swipe refresh
        // Both Page and Continues modes now use LazyColumn
        val isAtTop by remember { derivedStateOf {
            val firstIndex = lazyListState.firstVisibleItemIndex
            val firstOffset = lazyListState.firstVisibleItemScrollOffset
            // At top if first item is visible and scroll offset is minimal
            firstIndex == 0 && firstOffset <= 20
        }}

        val isAtBottom by remember { derivedStateOf {
            val layoutInfo = lazyListState.layoutInfo
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()
            val totalItems = layoutInfo.totalItemsCount
            if (totalItems == 0) {
                // When there's no content, consider it at bottom to enable navigation
                true
            } else {
                // At bottom if last item is fully visible
                val isLastItemVisible = lastVisibleItem?.index == totalItems - 1
                val viewportEnd = layoutInfo.viewportEndOffset
                val isLastItemFullyVisible = if (lastVisibleItem != null) {
                    lastVisibleItem.offset + lastVisibleItem.size <= viewportEnd + 20
                } else false
                isLastItemVisible && isLastItemFullyVisible
            }
        }}

        // Check if content doesn't fill the screen (both at top and bottom)
        // This means nested scroll won't work, so we need direct drag handling
        val contentDoesNotFillScreen by remember { derivedStateOf {
            val layoutInfo = lazyListState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            if (totalItems == 0) {
                true // No content at all
            } else {
                // Check if all items fit within viewport
                val firstItem = layoutInfo.visibleItemsInfo.firstOrNull()
                val lastItem = layoutInfo.visibleItemsInfo.lastOrNull()
                val isFirstVisible = firstItem?.index == 0
                val isLastVisible = lastItem?.index == totalItems - 1
                val viewportHeight = layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset
                isFirstVisible && isLastVisible && layoutInfo.visibleItemsInfo.sumOf { it.size } <= viewportHeight
            }
        }}

        // Get chapter names for indicators
        val currentIndex = vm.currentChapterIndex
        val chapters = vm.stateChapters
        val hasPrevChapter = currentIndex > 0
        val hasNextChapter = currentIndex < chapters.lastIndex
        val prevChapterName = if (hasPrevChapter) chapters.getOrNull(currentIndex - 1)?.name else null
        val nextChapterName = if (hasNextChapter) chapters.getOrNull(currentIndex + 1)?.name else null

        // Use lazyValue for immediate UI updates during slider drag
        val refreshTriggerPx = with(androidx.compose.ui.platform.LocalDensity.current) { 80.dp.toPx() }

        val margins = PaddingValues(
            top = vm.topMargin.lazyValue.dp,
            bottom = vm.bottomMargin.lazyValue.dp,
            start = vm.leftMargin.lazyValue.dp,
            end = vm.rightMargin.lazyValue.dp,
        )
        Box(modifier = Modifier.padding(readerViewportPadding(mode, margins))) {
            MultiSwipeRefresh(
                modifier = Modifier.fillMaxSize(),
                state = swipeState,
                indicators = listOf(
                    ISwipeRefreshIndicator(
                        enable = vm.readingMode.value == ReadingMode.Continues && isAtTop && hasPrevChapter,
                        alignment = Alignment.TopCenter,
                        indicator = { state, _ ->
                            // Only render indicator when there's actual drag activity
                            if (state.isSwipeInProgress || state.indicatorOffset > 0f) {
                                ArrowIndicator(
                                    icon = Icons.Default.KeyboardArrowUp,
                                    swipeRefreshState = state,
                                    refreshTriggerDistance = 80.dp,
                                    color = vm.readerForeground,
                                    chapterName = prevChapterName,
                                    isTop = true
                                )
                            }
                        },
                        onRefresh = {
                            onPrev()
                        }
                    ),
                    ISwipeRefreshIndicator(
                        enable = vm.readingMode.value == ReadingMode.Continues && isAtBottom && hasNextChapter,
                        alignment = Alignment.BottomCenter,
                        onRefresh = {
                            onNext()
                        },
                        indicator = { state, _ ->
                            // Only render indicator when there's actual drag activity
                            if (state.isSwipeInProgress || state.indicatorOffset > 0f) {
                                ArrowIndicator(
                                    icon = Icons.Default.KeyboardArrowDown,
                                    swipeRefreshState = state,
                                    refreshTriggerDistance = 80.dp,
                                    color = vm.readerForeground,
                                    chapterName = nextChapterName,
                                    isTop = false
                                )
                            }
                        }
                    ),
                ),
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            // Translate content based on swipe state for drag effect
                            if (vm.readingMode.value == ReadingMode.Continues) {
                                translationY = swipeState.indicatorOffset * 0.3f
                            }
                        }
                ) {
                    // Capture constraints for use in tap zone detection
                    val screenWidth = constraints.maxWidth.toFloat()

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (vm.readingMode.value != ReadingMode.Page) {
                                    Modifier.pointerInput(contentDoesNotFillScreen, hasPrevChapter, hasNextChapter) {
                                        // Combined gesture handling
                                        if (contentDoesNotFillScreen && (hasPrevChapter || hasNextChapter)) {
                                            // When content doesn't fill screen, handle both tap and drag
                                            // But allow horizontal gestures to pass through for drawer
                                            awaitEachGesture {
                                                val down = awaitFirstDown(requireUnconsumed = false)

                                                var dragAmount = 0f
                                                var isDragging = false
                                                var isHorizontalGesture = false // Track if this is a horizontal gesture (drawer)
                                                val touchSlop = viewConfiguration.touchSlop

                                                // Track pointer movement
                                                var currentPosition = down.position
                                                var pointer = down

                                                while (true) {
                                                    val event = awaitPointerEvent()
                                                    val change = event.changes.firstOrNull { it.id == pointer.id }

                                                    if (change == null || !change.pressed) {
                                                        // Pointer released
                                                        if (isDragging && !isHorizontalGesture) {
                                                            if (dragAmount > refreshTriggerPx && hasPrevChapter) {
                                                                onPrev()
                                                            } else if (dragAmount < -refreshTriggerPx && hasNextChapter) {
                                                                onNext()
                                                            }
                                                            swipeState.isSwipeInProgress = false
                                                            scope.launch {
                                                                swipeState.animateOffsetTo(0f)
                                                            }
                                                        } else if (!isDragging && !isHorizontalGesture) {
                                                            // It was a tap — just toggle reader mode
                                                            debouncedToggleReaderMode()
                                                        }
                                                        break
                                                    }

                                                    // If already determined to be horizontal gesture, don't process further
                                                    if (isHorizontalGesture) {
                                                        continue
                                                    }

                                                    val deltaY = change.position.y - currentPosition.y
                                                    val deltaX = change.position.x - currentPosition.x
                                                    currentPosition = change.position

                                                    val totalDeltaY = change.position.y - down.position.y
                                                    val totalDeltaX = change.position.x - down.position.x

                                                    if (!isDragging) {
                                                        // Check if movement exceeds touch slop
                                                        val absX = kotlin.math.abs(totalDeltaX)
                                                        val absY = kotlin.math.abs(totalDeltaY)

                                                        if (absX > touchSlop || absY > touchSlop) {
                                                            // Determine gesture direction - if horizontal movement is dominant, let it pass through for drawer
                                                            if (absX > absY * 1.5f) {
                                                                // Horizontal gesture - likely drawer swipe, don't consume
                                                                isHorizontalGesture = true
                                                                continue
                                                            } else if (absY > touchSlop) {
                                                                // Vertical gesture - handle chapter navigation
                                                                isDragging = true
                                                                swipeState.isSwipeInProgress = true
                                                            }
                                                        }
                                                    }

                                                    if (isDragging) {
                                                        dragAmount += deltaY
                                                        val dragMultiplier = 0.5f
                                                        scope.launch {
                                                            swipeState.dispatchScrollDelta(deltaY * dragMultiplier)
                                                        }
                                                        change.consume()
                                                    }
                                                }
                                            }
                                        } else {
                                            // Normal case - tap detection
                                            detectTapGestures(
                                                onTap = {
                                                    debouncedToggleReaderMode()
                                                }
                                            )
                                        }
                                    }
                                } else {
                                    Modifier
                                }
                            )
                    ) {
                    // Use copy mode OR selectable mode for text selection
                    TextSelectionContainer(selectable = vm.copyModeActive || vm.selectableMode.value) {
                        when (vm.readingMode.value) {
                            ReadingMode.Page -> {
                                PagedReaderContent(
                                    vm = vm,
                                    onPrev = onPrev,
                                    onNext = onNext,
                                    onShowComments = onShowComments
                                )
                            }

                            ReadingMode.Continues -> {
                                ContinuousReaderContent(
                                    vm = vm,
                                    modifier = Modifier,
                                    lazyListState = lazyListState,
                                    onNext = onNext,
                                    onShowComments = onShowComments
                                )
                            }

                            ReadingMode.InfiniteScroll -> {
                                InfiniteScrollReaderContent(
                                    vm = vm,
                                    modifier = Modifier,
                                    lazyListState = lazyListState,
                                    onNext = onNext,
                                    onShowComments = onShowComments
                                )
                            }
                        }
                    }
                }
            }

        }

        // Loading indicator during chapter transitions — shown at center
        if (isTransitioning) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(vm.readerBackground),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.size(40.dp),
                    color = vm.readerForeground,
                    trackColor = vm.readerForeground.copy(alpha = 0.15f),
                    strokeWidth = 3.dp,
                )
            }
        }

        // Copy Mode Overlay
        ireader.presentation.ui.reader.components.CopyModeOverlay(
            isActive = vm.copyModeActive,
            onDone = {
                val params = vm.finishCopyMode()
                if (params != null && onCopyModeDone != null) {
                    onCopyModeDone(params)
                }
            },
            onCancel = { vm.exitCopyMode() }
        )

    }

}
}

@Composable
private fun TextSelectionContainer(
    modifier: Modifier = Modifier,
    selectable: Boolean,
    content: @Composable () -> Unit,
) {
    when (selectable) {
        true -> SelectionContainer {
            content()
        }

        else -> {
            content()
        }
    }
}


@Composable
private fun ReaderHorizontalScreen(
    modifier: Modifier = Modifier,
    interactionSource: MutableInteractionSource,
    scrollState: ScrollState,
    vm: ReaderScreenViewModel,
    maxHeight: Float,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    toggleReaderMode: () -> Unit
) {
    val scope = rememberCoroutineScope()
    // RTL support: In RTL layouts, swap left/right tap zones for natural reading direction
    val layoutDirection = androidx.compose.ui.platform.LocalLayoutDirection.current
    val isRtl = layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl

    if (!vm.verticalScrolling.value) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Left zone: Previous in LTR, Next in RTL
            Box(
                Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) {
                        scope.launch {
                            if (isRtl) {
                                // RTL: Left tap goes to next page/chapter
                                if (scrollState.value != scrollState.maxValue) {
                                    scrollState.scrollBy(maxHeight)
                                } else {
                                    onNext()
                                }
                            } else {
                                // LTR: Left tap goes to previous page/chapter
                                if (scrollState.value != 0) {
                                    scrollState.scrollBy(-maxHeight)
                                } else {
                                    onPrev()
                                }
                            }
                        }
                    }
            ) {
            }
            // Center zone: Toggle reader mode (same for both directions)
            Box(
                Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) {
                        toggleReaderMode()
                    }
            ) {
            }
            // Right zone: Next in LTR, Previous in RTL
            Box(
                Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) {
                        scope.launch {
                            if (isRtl) {
                                // RTL: Right tap goes to previous page/chapter
                                if (scrollState.value != 0) {
                                    scrollState.scrollBy(-maxHeight)
                                } else {
                                    onPrev()
                                }
                            } else {
                                // LTR: Right tap goes to next page/chapter
                                if (scrollState.value != scrollState.maxValue) {
                                    scrollState.scrollBy(maxHeight)
                                } else {
                                    onNext()
                                }
                            }
                        }
                    }
            ) {
            }
        }
    }
}




