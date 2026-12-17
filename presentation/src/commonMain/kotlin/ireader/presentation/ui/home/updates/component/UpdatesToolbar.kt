

package ireader.presentation.ui.home.updates.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import ireader.core.icons.Icons
import ireader.core.icons.filled.*
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import ireader.domain.models.entities.Category
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.*
import ireader.presentation.ui.component.components.Toolbar
import ireader.presentation.ui.component.reusable_composable.AppIcon
import ireader.presentation.ui.component.reusable_composable.BigSizeTextComposable
import ireader.presentation.ui.home.HomeTitle
import ireader.presentation.ui.home.updates.viewmodel.UpdatesViewModel
import ireader.presentation.ui.core.theme.LocalLocalizeHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatesToolbar(
        state: UpdatesViewModel,
        onClickCancelSelection: () -> Unit,
        onClickSelectAll: () -> Unit,
        onClickFlipSelection: () -> Unit,
        onClickRefresh: () -> Unit,
        onClickDelete: () -> Unit,
        onClickUpdateAll: (() -> Unit)? = null,
        onClickUpdateSelected: (() -> Unit)? = null,
        categories: List<Category> = emptyList(),
        onCategorySelected: (Long?) -> Unit = {},
        scrollBehavior: TopAppBarScrollBehavior? = null
) {
    // Collect state reactively
    val screenState by state.state.collectAsState()
    val hasSelection = screenState.hasSelection
    val selectionSize = screenState.selectedChapterIds.size
    val selectedCategoryId = screenState.selectedCategoryId
    
    Box(modifier = Modifier.fillMaxWidth()) {
        when {
            hasSelection -> {
                UpdatesSelectionToolbar(
                    selectionSize = selectionSize,
                    onClickCancelSelection = onClickCancelSelection,
                    onClickSelectAll = onClickSelectAll,
                    onClickInvertSelection = onClickFlipSelection,
                    onClickUpdateSelected = onClickUpdateSelected,
                    scrollBehavior = scrollBehavior
                )
            }
            else -> {
                UpdatesRegularToolbar(
                    onClickRefresh = onClickRefresh,
                    onClickDelete = onClickDelete,
                    onClickUpdateAll = onClickUpdateAll,
                    categories = categories,
                    selectedCategoryId = selectedCategoryId,
                    onCategorySelected = onCategorySelected,
                    scrollBehavior = scrollBehavior
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UpdatesSelectionToolbar(
    selectionSize: Int,
    onClickCancelSelection: () -> Unit,
    onClickSelectAll: () -> Unit,
    onClickInvertSelection: () -> Unit,
    onClickUpdateSelected: (() -> Unit)? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null
) {
    Toolbar(
        title = { BigSizeTextComposable(text = "$selectionSize") },
        navigationIcon = {
            IconButton(onClick = onClickCancelSelection) {
                Icon(Icons.Default.Close, contentDescription = localize(Res.string.close))
            }
        },
        actions = {
            if (onClickUpdateSelected != null) {
                IconButton(onClick = onClickUpdateSelected) {
                    AppIcon(imageVector = Icons.Default.GetApp, contentDescription = localize(Res.string.update_selected))
                }
            }
            IconButton(onClick = onClickSelectAll) {
                AppIcon(imageVector = Icons.Default.SelectAll, contentDescription = localize(Res.string.select_all))
            }
            IconButton(onClick = onClickInvertSelection) {
                AppIcon(
                    imageVector = Icons.Default.FlipToBack,
                    contentDescription = localize(Res.string.invert_selection),
                )
            }
        },
        scrollBehavior = scrollBehavior
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatesRegularToolbar(
    onClickRefresh: () -> Unit,
    onClickDelete: () -> Unit,
    onClickUpdateAll: (() -> Unit)? = null,
    categories: List<Category> = emptyList(),
    selectedCategoryId: Long? = null,
    onCategorySelected: (Long?) -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    var showCategoryMenu by remember { mutableStateOf(false) }
    
    Toolbar(
        title = { HomeTitle(localize(Res.string.updates_screen_label)) },
        actions = {
            if (categories.isNotEmpty()) {
                Box {
                    IconButton(onClick = { showCategoryMenu = true }) {
                        AppIcon(imageVector = Icons.Default.FilterList, contentDescription = localizeHelper.localize(Res.string.filter_by_category))
                    }
                    DropdownMenu(
                        expanded = showCategoryMenu,
                        onDismissRequest = { showCategoryMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(localizeHelper.localize(Res.string.all_categories)) },
                            onClick = {
                                onCategorySelected(null)
                                showCategoryMenu = false
                            },
                            leadingIcon = {
                                if (selectedCategoryId == null) {
                                    Icon(Icons.Default.Check, contentDescription = null)
                                }
                            }
                        )
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    onCategorySelected(category.id)
                                    showCategoryMenu = false
                                },
                                leadingIcon = {
                                    if (selectedCategoryId == category.id) {
                                        Icon(Icons.Default.Check, contentDescription = null)
                                    }
                                }
                            )
                        }
                    }
                }
            }
            if (onClickUpdateAll != null) {
                IconButton(onClick = onClickUpdateAll) {
                    AppIcon(imageVector = Icons.Default.GetApp, contentDescription = localize(Res.string.update_all))
                }
            }
            IconButton(onClick = onClickRefresh) {
                AppIcon(imageVector = Icons.Default.Refresh, contentDescription = localize(Res.string.refresh))
            }
            IconButton(onClick = onClickDelete) {
                AppIcon(imageVector = Icons.Default.DeleteForever, contentDescription = localize(Res.string.delete))
            }
        },
        scrollBehavior = scrollBehavior
    )
}
