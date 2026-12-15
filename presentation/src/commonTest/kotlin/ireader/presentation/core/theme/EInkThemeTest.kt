package ireader.presentation.core.theme

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class EInkThemeTest {
    @Test
    fun eInkUsesBlackTextOnWhiteAndMonochromeControls() {
        val palette = eInkColorScheme
        assertEquals(Color.White, palette.surface)
        assertEquals(Color.Black, palette.onSurface)
        assertEquals(Color.Black, palette.primary)
        assertEquals(Color.White, palette.onPrimary)
        assertEquals(Color.White, palette.surfaceContainerLowest)
        assertEquals(Color.Black, palette.onSurfaceVariant)
        listOf(
            palette.secondary, palette.tertiary, palette.error, palette.primaryContainer,
            palette.secondaryContainer, palette.tertiaryContainer, palette.surfaceContainer,
            palette.surfaceTint, palette.outline, palette.inverseSurface, palette.inversePrimary,
        ).forEach { color ->
            assertEquals(color.red, color.green)
            assertEquals(color.green, color.blue)
        }
    }
}
