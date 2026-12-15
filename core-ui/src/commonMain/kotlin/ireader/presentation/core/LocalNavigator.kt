package ireader.presentation.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.navigation.NavHostController
import androidx.navigation.NavOptionsBuilder

@Stable
object NavOptions {
    val singleTop: NavOptionsBuilder.() -> Unit = {
        launchSingleTop = true
    }

    val clearAll: NavOptionsBuilder.() -> Unit = {
        popUpTo(0) { inclusive = true }
        launchSingleTop = true
    }

    val toMain: NavOptionsBuilder.() -> Unit = {
        popUpTo(NavigationRoutes.MAIN) { inclusive = false }
        launchSingleTop = true
    }
}

val LocalNavigator: ProvidableCompositionLocal<NavHostController?> = compositionLocalOf {
    null
}

val ProvidableCompositionLocal<NavHostController?>.currentOrThrow: NavHostController
    @Composable
    get() = this.current ?: error("No NavController provided. Make sure to wrap your content with ProvideNavigator.")

@Composable
fun ProvideNavigator(
    navController: NavHostController,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalNavigator provides navController) {
        content()
    }
}

fun NavHostController.popUntilRoot() {
    graph.startDestinationRoute?.let { startRoute ->
        popBackStack(startRoute, inclusive = false)
    }
}

fun NavHostController.isCurrentRoute(route: String): Boolean {
    return currentBackStackEntry?.destination?.route == route
}

inline fun NavHostController.navigateIfNotCurrent(
    route: String,
    noinline builder: NavOptionsBuilder.() -> Unit = NavOptions.singleTop
): Boolean {
    if (isCurrentRoute(route)) return false
    navigate(route, builder)
    return true
}

private object BackNavigationGuard {
    @kotlin.concurrent.Volatile
    private var lastBackNavigationTime: Long = 0L

    private const val DEBOUNCE_MS = 300L

    @OptIn(kotlin.time.ExperimentalTime::class)
    fun canNavigateBack(): Boolean {
        val now = kotlin.time.Clock.System.now().toEpochMilliseconds()
        val timeSinceLastNav = now - lastBackNavigationTime

        return if (timeSinceLastNav >= DEBOUNCE_MS) {
            lastBackNavigationTime = now
            true
        } else {
            false
        }
    }
}

fun NavHostController.safePopBackStack(): Boolean {
    if (!BackNavigationGuard.canNavigateBack()) {
        return false
    }

    return if (previousBackStackEntry != null) {
        popBackStack()
    } else {
        false
    }
}

fun NavHostController.navigateBack(): Boolean {
    return if (previousBackStackEntry != null) {
        safePopBackStack()
    } else {
        false
    }
}

fun NavHostController.navigateBackTo(route: String, inclusive: Boolean = false): Boolean {
    return popBackStack(route, inclusive)
}

fun NavHostController.hasExploreInBackStack(): Boolean {
    val prevRoute = previousBackStackEntry?.destination?.route
    if (prevRoute != null && (prevRoute.startsWith("explore") || prevRoute.contains("explore") || prevRoute.contains("globalSearch") || prevRoute.contains("sourceDetail"))) {
        return true
    }
    return currentBackStack.value.any { entry ->
        val route = entry.destination.route
        route != null && (route.startsWith("explore") || route.contains("explore") || route.contains("globalSearch") || route.contains("sourceDetail"))
    }
}
