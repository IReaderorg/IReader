package ireader.presentation.ui.component.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import ireader.domain.models.BookCover
import ireader.domain.models.entities.BaseBook
import ireader.domain.models.entities.Book
import ireader.presentation.imageloader.IImageLoader

@Composable
fun IBookImageComposable(
    book: BaseBook,
    modifier: Modifier = Modifier,
    headers: ((url: String) -> Map<String, String>?)? = null,
    crossfadeDurationMs: Int = 200,
    missingCoverLabel: (@Composable BoxScope.() -> Unit)? = null
) {
    val image = remember(book) { BookCover.from(book) }
    // Before import, every catalog book has ID zero and no local artwork to look up.
    if (image.bookId == 0L && image.cover.isNullOrBlank()) {
        val key = (book as? Book)?.key?.takeIf { it.isNotBlank() } ?: book.title
        MissingBookCover(key.hashCode().toLong(), missingCoverLabel, modifier)
    } else {
        IBookImageComposable(
            image = image,
            modifier = modifier,
            headers = headers,
            crossfadeDurationMs = crossfadeDurationMs,
            missingCoverLabel = missingCoverLabel
        )
    }
}

@Composable
fun IBookImageComposable(
    image: BookCover,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.Center,
    contentScale: ContentScale = ContentScale.Crop,
    headers: ((url: String) -> Map<String, String>?)? = null,
    crossfadeDurationMs: Int = 200,
    missingCoverLabel: (@Composable BoxScope.() -> Unit)? = null
) {
    // The row or grid cell announces the title and owns the book actions.
    IImageLoader(
        modifier = modifier,
        contentScale = contentScale,
        model = image,
        contentDescription = null,
        alignment = alignment,
        crossfadeDurationMs = crossfadeDurationMs,
        onError = {
            val seed = image.bookId.takeUnless { it == 0L } ?: image.cover.hashCode().toLong()
            MissingBookCover(seed, missingCoverLabel)
        },
    )
}

@Composable
private fun MissingBookCover(
    seed: Long,
    label: (@Composable BoxScope.() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val sky = when (seed.mod(5)) {
        0 -> colors.primaryContainer
        1 -> colors.tertiaryContainer
        2 -> colors.secondaryContainer
        3 -> lerp(colors.primary, colors.tertiaryContainer, 0.55f)
        else -> lerp(colors.secondary, colors.primaryContainer, 0.65f)
    }
    // Static, theme-aware artwork for missing covers. Keep the horizon clear of the title.
    Box(
        modifier.fillMaxSize().background(sky).drawWithCache {
            val w = size.width
            val h = size.height
            val variant = seed.mod(7) / 6f
            val glow = Brush.verticalGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.34f)))
            val sun = Offset(w * (0.24f + 0.52f * variant), h * (0.34f + 0.1f * seed.mod(2)))
            val distance = Path().apply {
                moveTo(0f, h * 0.52f)
                cubicTo(w * 0.33f, h * (0.54f - 0.4f * variant), w * 0.64f, h * 0.68f, w, h * 0.4f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            val ridge = Path().apply {
                moveTo(0f, h * (0.41f + 0.22f * variant))
                cubicTo(w * 0.26f, h * 0.62f, w * 0.54f, h * 0.44f, w, h * (0.72f - 0.24f * variant))
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            onDrawBehind {
                drawRect(glow)
                drawCircle(Color.White, radius = size.minDimension * 0.13f, center = sun, alpha = 0.8f)
                drawPath(distance, sky)
                drawPath(distance, Color.Black, alpha = 0.17f)
                drawPath(ridge, lerp(sky, Color.Black, 0.52f))
            }
        }
    ) {
        label?.invoke(this)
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
