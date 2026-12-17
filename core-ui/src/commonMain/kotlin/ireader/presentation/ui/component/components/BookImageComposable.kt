package ireader.presentation.ui.component.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.AutoStories
import ireader.domain.models.BookCover
import ireader.presentation.imageloader.IImageLoader

@Composable
fun IBookImageComposable(
    image: BookCover,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.Center,
    contentScale: ContentScale = ContentScale.Crop,
    headers: ((url: String) -> Map<String, String>?)? = null,
    crossfadeDurationMs: Int = 200
) {
    // The row or grid cell announces the title and owns the book actions.
    IImageLoader(
        modifier = modifier,
        contentScale = contentScale,
        model = image,
        contentDescription = null,
        alignment = alignment,
        crossfadeDurationMs = crossfadeDurationMs,
        onError = { MissingBookCover(image.bookId) },
    )
}

@Composable
private fun MissingBookCover(bookId: Long) {
    val colors = MaterialTheme.colorScheme
    val (paper, ink) = when (bookId.mod(3)) {
        0 -> colors.primaryContainer to colors.onPrimaryContainer
        1 -> colors.secondaryContainer to colors.onSecondaryContainer
        else -> colors.tertiaryContainer to colors.onTertiaryContainer
    }
    Box(Modifier.fillMaxSize().background(paper), contentAlignment = Alignment.Center) {
        Icon(
            imageVector = Icons.Default.AutoStories,
            contentDescription = null,
            tint = ink,
            modifier = Modifier.size(30.dp)
        )
    }
}

enum class BookImageCover(val ratio: Float) {
    Square(1f / 1f),
    Book(2f / 3f);

    @Composable
    operator fun invoke(
            modifier: Modifier = Modifier,
            data: Any?,
            contentDescription: String? = null,
            shape: Shape? = null,
            onClick: (() -> Unit)? = null,
    ) {
        IImageLoader(
                model = data,
                placeholder = ColorPainter(CoverPlaceholderColor),
                contentDescription = contentDescription,
                modifier = modifier
                        .aspectRatio(ratio)
                        .clip(shape ?: RoundedCornerShape(4.dp))
                        .then(
                                if (onClick != null) {
                                    Modifier.clickable(
                                            role = Role.Button,
                                            onClick = onClick,
                                    )
                                } else Modifier,
                        ),
                contentScale = ContentScale.Crop,
        )
    }
}

private val CoverPlaceholderColor = Color(0x1F888888)
