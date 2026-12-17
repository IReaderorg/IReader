package ireader.presentation.ui.home.sources.extension

import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.ArrowBack
import ireader.core.icons.filled.Add
import ireader.core.icons.filled.Close
import ireader.core.icons.filled.MoreVert
import ireader.core.icons.filled.Refresh
import ireader.core.icons.filled.Search
import ireader.core.icons.filled.SwapHoriz
import ireader.core.icons.filled.TravelExplore
import ireader.core.icons.filled.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ireader.i18n.localize
import ireader.i18n.resources.*
import ireader.i18n.resources.add_repository
import ireader.i18n.resources.browse_settings
import ireader.i18n.resources.close
import ireader.i18n.resources.migrate_from_source
import ireader.i18n.resources.refresh
import ireader.i18n.resources.search
import ireader.i18n.resources.toggle_search_mode_off
import ireader.presentation.ui.component.components.Toolbar
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.home.HomeTitle
import ireader.presentation.ui.home.HomeSearchField
import ireader.presentation.ui.core.theme.LocalLocalizeHelper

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
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    var showOverflowMenu by remember { mutableStateOf(false) }
    
    Toolbar(
        scrollBehavior = scrollBehavior,
        title = {
            if (!searchMode) {
                HomeTitle(localize(Res.string.explore_screen_label))
            } else {
                HomeSearchField(
                    query = query,
                    onValueChange = onValueChange,
                    onConfirm = onConfirm,
                )
            }
        },
        actions = {
            if (searchMode) {
                AppIconButton(
                    imageVector = Icons.Default.Close,
                    contentDescription = localize(if (query.isEmpty()) Res.string.close else Res.string.clear_search),
                    onClick = { if (query.isEmpty()) onSearchDisable() else onValueChange("") },
                )
            } else {
                // Search - primary action
                AppIconButton(
                    imageVector = Icons.Default.Search,
                    contentDescription = localize(Res.string.search),
                    onClick = onSearchEnable,
                )
                
                // Refresh - primary action
                AppIconButton(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = localize(Res.string.refresh),
                    onClick = onRefresh,
                )
                
                // Overflow menu for less common actions
                AppIconButton(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = localizeHelper.localize(Res.string.more_options_1),
                    onClick = { showOverflowMenu = true },
                )
                
                DropdownMenu(
                    expanded = showOverflowMenu,
                    onDismissRequest = { showOverflowMenu = false }
                ) {
                    // Global Search
                    DropdownMenuItem(
                        text = { Text(localizeHelper.localize(Res.string.global_search)) },
                        onClick = {
                            showOverflowMenu = false
                            onSearchNavigate()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.TravelExplore,
                                contentDescription = null
                            )
                        }
                    )
                    
                    // Add Repository
                    if (onAddRepository != null) {
                        DropdownMenuItem(
                            text = { Text(localizeHelper.localize(Res.string.add_repository)) },
                            onClick = {
                                showOverflowMenu = false
                                onAddRepository()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null
                                )
                            }
                        )
                    }
                    
                    // Browse Settings
                    if (onBrowseSettings != null) {
                        DropdownMenuItem(
                            text = { Text(localizeHelper.localize(Res.string.browse_settings)) },
                            onClick = {
                                showOverflowMenu = false
                                onBrowseSettings()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null
                                )
                            }
                        )
                    }
                    
                    // Migrate
                    if (onMigrate != null) {
                        DropdownMenuItem(
                            text = { Text(localizeHelper.localize(Res.string.migrate_from_source)) },
                            onClick = {
                                showOverflowMenu = false
                                onMigrate()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.SwapHoriz,
                                    contentDescription = null
                                )
                            }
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
            } else null
        },
    )
}
