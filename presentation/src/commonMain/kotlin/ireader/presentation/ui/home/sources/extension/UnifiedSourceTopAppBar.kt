package ireader.presentation.ui.home.sources.extension

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.ArrowBack
import ireader.core.icons.filled.Add
import ireader.core.icons.filled.MoreVert
import ireader.core.icons.filled.Refresh
import ireader.core.icons.filled.Search
import ireader.core.icons.filled.SwapHoriz
import ireader.core.icons.filled.TravelExplore
import ireader.core.icons.filled.Tune
import ireader.i18n.localize
import ireader.i18n.resources.*
import ireader.i18n.resources.add_repository
import ireader.i18n.resources.browse_settings
import ireader.i18n.resources.migrate_from_source
import ireader.i18n.resources.refresh
import ireader.i18n.resources.search
import ireader.i18n.resources.toggle_search_mode_off
import ireader.presentation.ui.component.components.AppIconMenu
import ireader.presentation.ui.component.components.IDropdownMenuItem
import ireader.presentation.ui.component.components.ReaderSearchField
import ireader.presentation.ui.component.components.Toolbar
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.home.HomeTitle

/**
 * Unified top app bar for the merged Sources screen
 * Clean design with overflow menu for less common actions
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnifiedSourceTopAppBar(
    searchMode: Boolean,
    query: String,
    onValueChange: (query: String) -> Unit,
    onConfirm: () -> Unit,
    onSearchDisable: () -> Unit,
    onSearchEnable: () -> Unit,
    onRefresh: () -> Unit,
    onSearchNavigate: () -> Unit,
    onMigrate: (() -> Unit)? = null,
    onAddRepository: (() -> Unit)? = null,
    onBrowseSettings: (() -> Unit)? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null
) {

    Toolbar(
        scrollBehavior = scrollBehavior,
        title = {
            if (!searchMode) {
                HomeTitle(localize(Res.string.explore_screen_label))
            } else {
                ReaderSearchField(
                    query = query,
                    onClose = onSearchDisable,
                    onValueChange = onValueChange,
                    onConfirm = onConfirm,
                )
            }
        },
        actions = {
            if (!searchMode) {
                AppIconButton(
                    imageVector = Icons.Default.Search,
                    contentDescription = localize(Res.string.search),
                    onClick = onSearchEnable
                )
                AppIconButton(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = localize(Res.string.refresh),
                    onClick = onRefresh
                )
                AppIconMenu(Icons.Default.MoreVert, localize(Res.string.more_options_1)) { dismiss ->
                    IDropdownMenuItem(
                        localize(Res.string.global_search), dismiss, onSearchNavigate,
                        icon = Icons.Default.TravelExplore
                    )
                    if (onAddRepository != null) {
                        IDropdownMenuItem(
                            localize(Res.string.add_repository), dismiss, onAddRepository,
                            icon = Icons.Default.Add
                        )
                    }
                    if (onBrowseSettings != null) {
                        IDropdownMenuItem(
                            localize(Res.string.browse_settings), dismiss, onBrowseSettings,
                            icon = Icons.Default.Tune
                        )
                    }
                    if (onMigrate != null) {
                        IDropdownMenuItem(
                            localize(Res.string.migrate_from_source), dismiss, onMigrate,
                            icon = Icons.Default.SwapHoriz
                        )
                    }
                }
            }
        },
        navigationIcon = {
            if (searchMode) {
                AppIconButton(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = localize(Res.string.toggle_search_mode_off),
                    onClick = onSearchDisable
                )
            }
        },
    )
}
