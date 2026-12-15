package ireader.presentation.core

import androidx.navigation.NavHostController
import io.ktor.http.encodeURLPathPart
import ireader.presentation.core.NavigationRoutes.repositoryAdd
import ireader.presentation.core.ui.BookDetailScreenSpec
import ireader.presentation.core.ui.ChatGptLoginScreenSpec
import ireader.presentation.core.ui.DeepSeekLoginScreenSpec
import ireader.presentation.core.ui.ExploreScreenSpec
import ireader.presentation.core.ui.GlobalSearchScreenSpec
import ireader.presentation.core.ui.ReaderScreenSpec
import ireader.presentation.core.ui.RepositoryAddScreenSpec

/**
 * Navigation wrapper functions that convert screen spec objects to string routes.
 * Use navigateTo() instead of navigate() to avoid serialization issues.
 */

/**
 * Optimized navigation with launchSingleTop and popUpTo to prevent duplicate destinations,
 * reduce recomposition overhead, and manage back stack efficiently.
 * 
 * Uses pre-built NavOptions where possible to reduce lambda allocations.
 */
fun NavHostController.navigateTo(spec: BookDetailScreenSpec) {
    val route = NavigationRoutes.bookDetail(spec.bookId)
    // Skip if already viewing this book
    if (isCurrentRoute(route)) return
    navigate(route, NavOptions.singleTop)
}

fun NavHostController.navigateTo(spec: ReaderScreenSpec) {
    val route = NavigationRoutes.reader(spec.bookId, spec.chapterId)
    // Skip if already reading this chapter
    if (isCurrentRoute(route)) return
    navigate(route) {
        launchSingleTop = true
        // Clear any existing reader screens to prevent deep reader stack
        // Use base route name for popUpTo (parameterized routes don't match)
        popUpTo(NavigationRoutes.READER_BASE) { inclusive = true }
    }
}

fun NavHostController.navigateTo(spec: ExploreScreenSpec) {
    val route = NavigationRoutes.explore(spec.sourceId)
    if (isCurrentRoute(route)) return
    navigate(route) {
        launchSingleTop = true
        popUpTo(NavigationRoutes.EXPLORE_BASE) { inclusive = true }
    }
}

fun NavHostController.navigateTo(spec: RepositoryAddScreenSpec) {
    if (isCurrentRoute(repositoryAdd)) return
    navigate(repositoryAdd, NavOptions.singleTop)
}

fun NavHostController.navigateTo(spec: GlobalSearchScreenSpec) {
    val query = spec.query?.let { "?query=${it.encodeURLPathPart()}" } ?: ""
    val route = "${NavigationRoutes.GLOBAL_SEARCH}$query"
    navigate(route) {
        launchSingleTop = true
        popUpTo(NavigationRoutes.GLOBAL_SEARCH) { inclusive = true }
    }
}

fun NavHostController.navigateTo(spec: ChatGptLoginScreenSpec) {
    if (isCurrentRoute("chatGptLogin")) return
    navigate("chatGptLogin") {
        launchSingleTop = true
        popUpTo("chatGptLogin") { inclusive = true }
    }
}

fun NavHostController.navigateTo(spec: DeepSeekLoginScreenSpec) {
    if (isCurrentRoute("deepSeekLogin")) return
    navigate("deepSeekLogin") {
        launchSingleTop = true
        popUpTo("deepSeekLogin") { inclusive = true }
    }
}

fun NavHostController.navigateTo(spec: ireader.presentation.ui.home.sources.extension.SourceDetailScreen) {
    val route = NavigationRoutes.sourceDetail(spec.catalog.sourceId)
    if (isCurrentRoute(route)) return
    navigate(route) {
        launchSingleTop = true
        // Use base route name for popUpTo (parameterized routes don't match)
        popUpTo(NavigationRoutes.SOURCE_DETAIL_BASE) { inclusive = true }
    }
}

fun NavHostController.navigateTo(spec: ireader.presentation.core.ui.SourceMigrationScreenSpec) {
    val route = "sourceMigration/${spec.sourceId}"
    if (isCurrentRoute(route)) return
    navigate(route) {
        launchSingleTop = true
        // Use base route name for popUpTo (parameterized routes don't match)
        popUpTo(NavigationRoutes.SOURCE_MIGRATION_BASE) { inclusive = true }
    }
}

fun NavHostController.navigateTo(spec: ireader.presentation.core.ui.BrowseSettingsScreenSpec) {
    if (isCurrentRoute(NavigationRoutes.browseSettings)) return
    navigate(NavigationRoutes.browseSettings, NavOptions.singleTop)
}

fun NavHostController.navigateTo(spec: ireader.presentation.core.ui.PluginDetailsScreenSpec) {
    val route = NavigationRoutes.pluginDetails(spec.pluginId)
    if (isCurrentRoute(route)) return
    navigate(route) {
        launchSingleTop = true
        popUpTo(NavigationRoutes.PLUGIN_DETAILS_BASE) { inclusive = true }
    }
}

fun NavHostController.navigateTo(spec: ireader.presentation.core.ui.UserSourcesListScreenSpec) {
    if (isCurrentRoute(NavigationRoutes.userSources)) return
    navigate(NavigationRoutes.userSources, NavOptions.singleTop)
}

// Expect functions for platform-specific screen specs
expect fun NavHostController.navigateTo(spec: ireader.presentation.core.ui.WebViewScreenSpec)

// TTSV2ScreenSpec navigation
fun NavHostController.navigateTo(spec: ireader.presentation.core.ui.TTSV2ScreenSpec) {
    val route = NavigationRoutes.ttsV2(spec.bookId, spec.chapterId, spec.sourceId, spec.readingParagraph)
    if (isCurrentRoute(route)) return
    navigate(route) {
        launchSingleTop = true
        // Use base route name for popUpTo (parameterized routes don't match)
        popUpTo(NavigationRoutes.TTS_V2_BASE) { inclusive = true }
    }
}

/**
 * Navigation convenience functions for common patterns.
 * Uses pre-built NavOptions to minimize allocations.
 */

/** Navigate and clear entire back stack. Use for logout/reset. */
fun NavHostController.navigateAndClearAll(route: String) {
    navigate(route, NavOptions.clearAll)
}

/** Navigate to main screen, clearing intermediate screens. */
fun NavHostController.navigateToMain() {
    if (isCurrentRoute(NavigationRoutes.MAIN)) return
    navigate(NavigationRoutes.MAIN, NavOptions.toMain)
}

/** Navigate to reader, clearing other reader sessions. */
fun NavHostController.navigateToReaderAndClearOthers(bookId: Long, chapterId: Long) {
    val route = NavigationRoutes.reader(bookId, chapterId)
    if (isCurrentRoute(route)) return
    navigate(route) {
        // Use base route name for popUpTo (parameterized routes don't match)
        popUpTo(NavigationRoutes.READER_BASE) { inclusive = true }
        launchSingleTop = true
    }
}

/** Navigate to settings screen. */
fun NavHostController.navigateToSettings(settingsRoute: String) {
    if (isCurrentRoute(settingsRoute)) return
    navigate(settingsRoute, NavOptions.singleTop)
}

/**
 * Batch navigation helper - navigate to multiple screens efficiently.
 * Useful for deep linking scenarios.
 */
fun NavHostController.navigateDeepLink(vararg routes: String) {
    routes.forEachIndexed { index, route ->
        navigate(route) {
            if (index == routes.lastIndex) {
                launchSingleTop = true
            }
        }
    }
}
