package ireader.presentation.ui.book.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ireader.domain.models.BookCover
import ireader.domain.models.entities.Book
import ireader.presentation.core.theme.LocalEInkMode
import ireader.presentation.imageloader.IImageLoader
import ireader.presentation.ui.component.LocalPerformanceConfig

@Composable
fun ModernBookBackdrop(
    book: Book,
    hideBackdrop: Boolean,
    modifier: Modifier = Modifier
) {
    if (hideBackdrop || LocalEInkMode.current) return
    val colors = MaterialTheme.colorScheme
    val config = LocalPerformanceConfig.current
    val cover = remember(book) { BookCover.from(book) }
    // Keep the cover color behind the header. The lower edge fades to the page at any density.
    Box(
        modifier.fillMaxWidth().height(320.dp).drawWithCache {
            val wash = Brush.horizontalGradient(
                listOf(colors.primary.copy(alpha = 0.13f), colors.tertiary.copy(alpha = 0.17f))
            )
            val x = if (layoutDirection == LayoutDirection.Ltr) 0.18f else 0.82f
            val glow = Brush.radialGradient(
                colors = listOf(colors.primary.copy(alpha = 0.14f), colors.primary.copy(alpha = 0f)),
                center = Offset(size.width * x, 0f),
                radius = size.height.coerceAtLeast(1f)
            )
            val fade = Brush.verticalGradient(
                0f to colors.background.copy(alpha = 0f),
                0.58f to colors.background.copy(alpha = 0.34f),
                1f to colors.background
            )
            onDrawWithContent {
                drawRect(wash)
                drawRect(glow)
                drawContent()
                drawRect(fade)
            }
        }
    ) {
        if (!cover.cover.isNullOrBlank()) {
            IImageLoader(
                model = cover,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
                    .then(if (config.enableBlurEffects) Modifier.blur(18.dp) else Modifier),
                alpha = if (config.enableBlurEffects) 0.45f else 0.21f,
                onLoading = null,
                onError = null
            )
        }
    }
}
