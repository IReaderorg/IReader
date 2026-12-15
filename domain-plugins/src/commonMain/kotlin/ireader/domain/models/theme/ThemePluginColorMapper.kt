package ireader.domain.models.theme

import ireader.domain.models.common.DomainColor
import ireader.domain.plugins.ThemeColorScheme

/**
 * Convert plugin ThemeColorScheme to DomainColorScheme.
 */
fun ThemeColorScheme.toDomainColorScheme(): DomainColorScheme {
    return DomainColorScheme(
        primary = DomainColor.fromArgb(this.primary.toInt()),
        onPrimary = DomainColor.fromArgb(this.onPrimary.toInt()),
        primaryContainer = DomainColor.fromArgb(this.primaryContainer.toInt()),
        onPrimaryContainer = DomainColor.fromArgb(this.onPrimaryContainer.toInt()),
        inversePrimary = DomainColor.fromArgb(this.inversePrimary.toInt()),
        secondary = DomainColor.fromArgb(this.secondary.toInt()),
        onSecondary = DomainColor.fromArgb(this.onSecondary.toInt()),
        secondaryContainer = DomainColor.fromArgb(this.secondaryContainer.toInt()),
        onSecondaryContainer = DomainColor.fromArgb(this.onSecondaryContainer.toInt()),
        tertiary = DomainColor.fromArgb(this.tertiary.toInt()),
        onTertiary = DomainColor.fromArgb(this.onTertiary.toInt()),
        tertiaryContainer = DomainColor.fromArgb(this.tertiaryContainer.toInt()),
        onTertiaryContainer = DomainColor.fromArgb(this.onTertiaryContainer.toInt()),
        background = DomainColor.fromArgb(this.background.toInt()),
        onBackground = DomainColor.fromArgb(this.onBackground.toInt()),
        surface = DomainColor.fromArgb(this.surface.toInt()),
        onSurface = DomainColor.fromArgb(this.onSurface.toInt()),
        surfaceVariant = DomainColor.fromArgb(this.surfaceVariant.toInt()),
        onSurfaceVariant = DomainColor.fromArgb(this.onSurfaceVariant.toInt()),
        surfaceTint = DomainColor.fromArgb(this.surfaceVariant.toInt()),
        inverseSurface = DomainColor.fromArgb(this.inverseSurface.toInt()),
        inverseOnSurface = DomainColor.fromArgb(this.inverseOnSurface.toInt()),
        error = DomainColor.fromArgb(this.error.toInt()),
        onError = DomainColor.fromArgb(this.onError.toInt()),
        errorContainer = DomainColor.fromArgb(this.errorContainer.toInt()),
        onErrorContainer = DomainColor.fromArgb(this.onErrorContainer.toInt()),
        outline = DomainColor.fromArgb(this.outline.toInt()),
        outlineVariant = DomainColor.fromArgb(this.outlineVariant.toInt()),
        scrim = DomainColor.fromArgb(this.scrim.toInt())
    )
}
