package ireader.presentation.core.ui

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.remember
import ireader.core.icons.Icons
import ireader.core.icons.filled.MoreHoriz
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalUriHandler
import ireader.i18n.discord
import ireader.i18n.localize
import ireader.i18n.resources.*
import ireader.i18n.resources.more
import ireader.presentation.core.LocalNavigator
import ireader.presentation.core.NavigationRoutes
import ireader.presentation.ui.settings.MainSettingScreenViewModel
import ireader.presentation.ui.settings.MoreScreen

/**
 * More screen specification - provides tab metadata and content
 */
object MoreScreenSpec {

    @Composable
    fun getTitle(): String = localize(Res.string.more)

    @Composable
    fun getIcon(): Painter = rememberVectorPainter(Icons.Filled.MoreHoriz)

    @Composable
    fun TabContent() {
        val uriHandler = LocalUriHandler.current
        val vm: MainSettingScreenViewModel = getIViewModel()
        val navController = requireNotNull(LocalNavigator.current) { "LocalNavigator not provided" }

        val initialPosition = remember(vm) { vm.savedScrollIndex to vm.savedScrollOffset }
        val listState = rememberLazyListState(initialPosition.first, initialPosition.second)

        fun savePosition() {
            vm.saveScrollPosition(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset)
        }

        LaunchedEffect(listState) {
            snapshotFlow { listState.isScrollInProgress }.collect { scrolling ->
                if (!scrolling) savePosition()
            }
        }
        DisposableEffect(listState) {
            onDispose { savePosition() }
        }

        MoreScreen(
            incognitoEnabled = vm.incognitoMode.value,
            cloudEnabled = vm.supabaseEnabled.value,
            onIncognitoChange = { vm.incognitoMode.value = it },
            listState = listState,
            onAbout = {
                navController.navigate(NavigationRoutes.about)
            },
            onSettings = {
                navController.navigate(NavigationRoutes.settings)
            },
            onBackupScreen = {
                navController.navigate(NavigationRoutes.backupRestore)
            },
            onDownloadScreen = {
                navController.navigate(NavigationRoutes.downloader)
            },
            onHelp = {
                uriHandler.openUri(discord)
            },
            onCategory = {
                navController.navigate(NavigationRoutes.category)
            },
            onDonation = {
                navController.navigate(NavigationRoutes.donation)
            },
            onWeb3Profile = {
                navController.navigate(NavigationRoutes.profile)
            },
            onCommunityHub = {
                navController.navigate(NavigationRoutes.communityHub)
            },
            onReadingBuddy = {
                navController.navigate(NavigationRoutes.readingHub)
            },
            onSpiritStoneShop = {
                navController.navigate(NavigationRoutes.spiritStones)
            },
            onLibraryUpdateErrors = {
                navController.navigate(NavigationRoutes.libraryUpdateErrors)
            },
        )
    }
}
