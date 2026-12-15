package ireader.presentation.core.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

internal val LocalEInkMode = staticCompositionLocalOf { false }

internal val eInkColorScheme by lazy {
    val paper = Color.White
    val ink = Color.Black
    val lightGray = Color(0xFFEEEEEE)
    val gray = Color(0xFFCCCCCC)
    lightColorScheme(
        primary = ink,
        onPrimary = paper,
        primaryContainer = gray,
        onPrimaryContainer = ink,
        inversePrimary = paper,
        secondary = ink,
        onSecondary = paper,
        secondaryContainer = gray,
        onSecondaryContainer = ink,
        tertiary = ink,
        onTertiary = paper,
        tertiaryContainer = gray,
        onTertiaryContainer = ink,
        background = paper,
        onBackground = ink,
        surface = paper,
        onSurface = ink,
        surfaceVariant = lightGray,
        onSurfaceVariant = ink,
        surfaceTint = Color.Transparent,
        inverseSurface = ink,
        inverseOnSurface = paper,
        error = ink,
        onError = paper,
        errorContainer = gray,
        onErrorContainer = ink,
        outline = ink,
        outlineVariant = Color.DarkGray,
        scrim = ink,
        surfaceBright = paper,
        surfaceDim = gray,
        surfaceContainer = lightGray,
        surfaceContainerLow = paper,
        surfaceContainerLowest = paper,
        surfaceContainerHigh = lightGray,
        surfaceContainerHighest = gray,
        primaryFixed = lightGray,
        primaryFixedDim = gray,
        onPrimaryFixed = ink,
        onPrimaryFixedVariant = ink,
        secondaryFixed = lightGray,
        secondaryFixedDim = gray,
        onSecondaryFixed = ink,
        onSecondaryFixedVariant = ink,
        tertiaryFixed = lightGray,
        tertiaryFixedDim = gray,
        onTertiaryFixed = ink,
        onTertiaryFixedVariant = ink,
    )
}
