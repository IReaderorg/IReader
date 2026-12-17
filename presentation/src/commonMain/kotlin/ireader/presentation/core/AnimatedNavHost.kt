package ireader.presentation.core

import androidx.compose.animation.core.LinearEasing
import ireader.presentation.ui.component.animations.tween
import ireader.presentation.ui.component.animations.fadeIn
import ireader.presentation.ui.component.animations.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost

internal const val NAVIGATION_FADE_MILLIS = 120

internal fun navigationFadeIn() = fadeIn(tween(NAVIGATION_FADE_MILLIS, easing = LinearEasing))
internal fun navigationFadeOut() = fadeOut(tween(NAVIGATION_FADE_MILLIS, easing = LinearEasing))

@Composable
fun AnimatedNavHost(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    builder: NavGraphBuilder.() -> Unit
) {
    // Persistent background to prevent white flashes
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.fillMaxSize(),
            enterTransition = { navigationFadeIn() },
            exitTransition = { navigationFadeOut() },
            popEnterTransition = { navigationFadeIn() },
            popExitTransition = { navigationFadeOut() },
            predictivePopEnterTransition = { navigationFadeIn() },
            predictivePopExitTransition = { navigationFadeOut() },
            sizeTransform = null,
            builder = builder
        )
    }
}
