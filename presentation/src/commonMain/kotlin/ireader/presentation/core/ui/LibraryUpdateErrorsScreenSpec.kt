package ireader.presentation.core.ui

import androidx.compose.runtime.Composable
import ireader.presentation.core.LocalNavigator
import ireader.presentation.core.NavigationRoutes
import ireader.presentation.core.safePopBackStack
import ireader.presentation.ui.home.library.updateerrors.LibraryUpdateErrorsScreen
import ireader.presentation.ui.home.library.updateerrors.LibraryUpdateErrorsViewModel

/**
 * Screen specification for the library update errors list.
 */
class LibraryUpdateErrorsScreenSpec {

    @Composable
    fun Content() {
        val vm: LibraryUpdateErrorsViewModel = getIViewModel()
        val navController = requireNotNull(LocalNavigator.current) { "LocalNavigator not provided" }
        LibraryUpdateErrorsScreen(
            vm = vm,
            onBack = { navController.safePopBackStack() },
            onBookClick = { bookId ->
                navController.navigate(NavigationRoutes.bookDetail(bookId))
            }
        )
    }
}
