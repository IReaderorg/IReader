package ireader.presentation.ui.reader

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ireader.domain.models.entities.Chapter
import ireader.presentation.ui.reader.viewmodel.ReaderScreenViewModel
import ireader.presentation.ui.reader.viewmodel.ReaderChapterStream
import ireader.presentation.ui.reader.viewmodel.ReaderState
import kotlinx.coroutines.flow.first
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.end_of_all_loaded_chapters

/**
 * Append chapter blocks to a single lazy list. Only visible paragraphs need keys or UI.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfiniteScrollReaderContent(
    vm: ReaderScreenViewModel,
    modifier: Modifier = Modifier,
    lazyListState: LazyListState,
    onNext: () -> Unit,
    onShowComments: (chapter: Chapter) -> Unit,
) {
    val readerState by vm.state.collectAsState()
    val state = readerState as? ReaderState.Success ?: return
    val pages = state.currentContent
    val stream = remember(state.currentChapter.id, pages) {
        ReaderChapterStream(state.currentChapter, state.currentChapterIndex, pages)
    }
    DisposableEffect(stream) {
        onDispose { vm.contentVM.updateVisibleSection(null) }
    }
    LaunchedEffect(stream, lazyListState) {
        snapshotFlow { stream.sectionAt(lazyListState.firstVisibleItemIndex) }
            .collect(vm.contentVM::updateVisibleSection)
    }

    // One producer for both initial and subsequent loads. Wait for the new batch to
    // reach layout before testing the threshold again, even on very short chapters.
    LaunchedEffect(stream, state.chapters, lazyListState) {
        if (pages.isEmpty() || state.chapters.isEmpty()) return@LaunchedEffect
        val fetch = vm.contentVM::fetchChapterContentForInfiniteScroll
        if (stream.sections.size == 1) stream.append(state.chapters, 2, fetch)
        while (stream.hasMore) {
            val last = stream.sections.last()
            val threshold = last.footer - maxOf(5, last.pages.size / 4)
            snapshotFlow {
                val layout = lazyListState.layoutInfo
                layout.totalItemsCount >= last.footer + 1 &&
                    (layout.visibleItemsInfo.lastOrNull()?.index ?: -1) >= threshold
            }.first { it }
            stream.append(state.chapters, 3, fetch)
        }
    }

    val preferences = rememberReaderTextPreferencesState(vm)
    val activeMatch = state.activeMatch
    ReaderMatchEffect(lazyListState, activeMatch)
    LazyColumn(
        state = lazyListState,
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        stream.sections.forEach { section ->
            val chapter = section.chapter
            val content = section.pages
            items(
                count = content.size,
                key = { "page-${chapter.id}-$it" },
                contentType = { "paragraph" }
            ) { index ->
                val translation = if (preferences.bilingualModeEnabled) vm.getTranslationForParagraph(index) else null
                MainText(
                    modifier = Modifier,
                    index = index,
                    page = content[index],
                    activeMatch = activeMatch?.takeIf { it.paragraph == section.start + index }
                        ?.copy(paragraph = index),
                    isLastIndex = index == content.lastIndex,
                    preferences = preferences,
                    translatedText = translation,
                    onTranslateRequest = vm::showParagraphTranslation
                )
            }
            if (content.isNotEmpty()) {
                item(key = "void-${chapter.id}", contentType = "void_space") {
                    val last = section === stream.sections.last()
                    ChapterVoidSpace(
                        chapter = chapter,
                        isLast = last && !stream.hasMore,
                        textColor = vm.readerForeground,
                        backgroundColor = vm.readerBackground,
                        onShowComments = { onShowComments(chapter) },
                        onNextChapter = onNext,
                        isLoading = last && stream.loading,
                        modifier = Modifier.fillMaxWidth().height(200.dp)
                    )
                }
            }
        }

        if (stream.loading) {
            item(key = "loading") {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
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
        }

        if (!stream.hasMore && stream.sections.size > 1) {
            item(key = "end") {
                Text(
                    text = localize(Res.string.end_of_all_loaded_chapters),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
