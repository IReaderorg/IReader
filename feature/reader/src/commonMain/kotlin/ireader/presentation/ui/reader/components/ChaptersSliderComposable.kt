package ireader.presentation.ui.reader.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.ArrowBack
import ireader.core.icons.automirrored.filled.ArrowForward
import ireader.domain.models.entities.Chapter
import ireader.i18n.resources.Res
import ireader.i18n.resources.chapter
import ireader.i18n.resources.next_chapter_1
import ireader.i18n.resources.previous_chapter_1
import ireader.presentation.ui.component.components.IReaderSlider
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import kotlin.math.roundToInt

@Composable
fun ChaptersSliderComposable(
    currentChapter: Chapter?,
    currentChapterIndex: Int,
    chapters: List<Chapter>,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onChapterSelected: (Chapter) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = requireNotNull(LocalLocalizeHelper.current)
    val chapterLabel = strings.localize(Res.string.chapter)
    val index = remember(currentChapter?.id, currentChapterIndex, chapters) {
        if (currentChapter != null && chapters.getOrNull(currentChapterIndex)?.id != currentChapter.id) {
            chapters.indexOfFirst { it.id == currentChapter.id }
        } else {
            currentChapterIndex.takeIf { it in chapters.indices } ?: -1
        }
    }
    // Keep drag updates local. Only a completed change should load a chapter.
    var drag by remember(index, currentChapter?.id, chapters.size) { mutableFloatStateOf(Float.NaN) }
    val target = if (drag.isNaN()) index else drag.roundToInt()
    val title = chapters.getOrNull(target)?.name ?: currentChapter?.name.orEmpty()
    val ordinal = if (target >= 0) "${target + 1} / ${chapters.size}" else ""
    Column(modifier.fillMaxWidth()) {
        ChapterSliderHeading(title, ordinal)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            AppIconButton(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = strings.localize(Res.string.previous_chapter_1),
                onClick = onPrev
            )
            IReaderSlider(
                modifier = Modifier.weight(1f).semantics {
                    contentDescription = chapterLabel
                    stateDescription = "$title $ordinal"
                },
                value = if (drag.isNaN()) index.coerceAtLeast(0).toFloat() else drag,
                enabled = chapters.size > 1,
                valueRange = 0f..chapters.lastIndex.coerceAtLeast(1).toFloat(),
                // Avoid generating one tick per chapter for large novels.
                steps = if (chapters.size in 3..32) chapters.size - 2 else 0,
                onValueChange = { drag = it },
                onValueChangeFinished = {
                    val requested = if (drag.isNaN()) index else drag.roundToInt()
                    drag = Float.NaN
                    if (requested != index) chapters.getOrNull(requested)?.let(onChapterSelected)
                }
            )
            AppIconButton(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = strings.localize(Res.string.next_chapter_1),
                onClick = onNext
            )
        }
    }
}

@Composable
private fun ChapterSliderHeading(title: String, ordinal: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = ordinal,
            modifier = Modifier.padding(start = 8.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1
        )
    }
}
