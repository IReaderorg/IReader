package ireader.presentation.ui.core.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import ireader.i18n.LocalizeHelper

/**
 * Shared localization CompositionLocal exposed from `:core-ui` so vertical `:feature:*`
 * modules can access localized strings without depending on monolithic `:presentation`.
 */
val LocalLocalizeHelper: ProvidableCompositionLocal<LocalizeHelper?> = staticCompositionLocalOf { null }

@get:Composable
val ProvidableCompositionLocal<LocalizeHelper?>.currentOrThrow: LocalizeHelper
    get() = this.current ?: error("LocalLocalizeHelper not provided")
