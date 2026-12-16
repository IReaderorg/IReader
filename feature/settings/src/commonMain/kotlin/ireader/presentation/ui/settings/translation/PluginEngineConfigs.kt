package ireader.presentation.ui.settings.translation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ireader.domain.usecases.translate.TranslationEnginesManager

/**
 * Configuration UI for plugin-based translation engines.
 */
@Composable
internal fun PluginEngineConfig(
    pluginEngine: PluginTranslateEngineWrapper,
    @Suppress("UnusedParameter")
    translationEnginesManager: TranslationEnginesManager?,
    modifier: Modifier = Modifier,
) {
    DynamicPluginConfigRenderer(
        pluginEngine = pluginEngine,
        modifier = modifier,
    )
}
