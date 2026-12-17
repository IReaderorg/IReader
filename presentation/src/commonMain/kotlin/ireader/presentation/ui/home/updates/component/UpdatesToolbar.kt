package ireader.presentation.ui.home.updates.component

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import ireader.core.icons.Icons
import ireader.core.icons.filled.*
import ireader.domain.models.entities.Category
import ireader.i18n.localize
import ireader.i18n.resources.*
import ireader.i18n.resources.Res
import ireader.presentation.ui.component.components.AppIconMenu
import ireader.presentation.ui.component.components.IDropdownMenuItem
import ireader.presentation.ui.component.components.Toolbar
import ireader.presentation.ui.component.reusable_composable.AppIcon
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.component.reusable_composable.BigSizeTextComposable
import ireader.presentation.ui.home.HomeTitle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatesToolbar(
    selectionSize: Int,
    selectedCategoryId: Long?,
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
    if (selectionSize > 0) {
        UpdatesSelectionToolbar(
            selectionSize = selectionSize,
            onClickCancelSelection = onClickCancelSelection,
            onClickSelectAll = onClickSelectAll,
            onClickInvertSelection = onClickFlipSelection,
            onClickUpdateSelected = onClickUpdateSelected,
            scrollBehavior = scrollBehavior
        )
    } else {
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
            AppIconButton(onClick = onClickCancelSelection) {
                Icon(Icons.Default.Close, contentDescription = localize(Res.string.close))
            }
        },
        actions = {
            if (onClickUpdateSelected != null) {
                AppIconButton(onClick = onClickUpdateSelected) {
                    AppIcon(
                        imageVector = Icons.Default.GetApp,
                        contentDescription = localize(Res.string.update_selected)
                    )
                }
            }
            AppIconButton(onClick = onClickSelectAll) {
                AppIcon(imageVector = Icons.Default.SelectAll, contentDescription = localize(Res.string.select_all))
            }
            AppIconButton(onClick = onClickInvertSelection) {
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

    Toolbar(
        title = { HomeTitle(localize(Res.string.updates_screen_label)) },
        actions = {
            if (categories.isNotEmpty()) {
                AppIconMenu(
                    icon = Icons.Default.FilterList,
                    contentDescription = localize(Res.string.filter_by_category),
                    active = selectedCategoryId != null
                ) { dismiss ->
                    IDropdownMenuItem(
                        label = localize(Res.string.all_categories),
                        onDismiss = dismiss,
                        onClick = { onCategorySelected(null) },
                        checked = selectedCategoryId == null
                    )
                    categories.forEach { category ->
                        IDropdownMenuItem(
                            label = category.name,
                            onDismiss = dismiss,
                            onClick = { onCategorySelected(category.id) },
                            checked = selectedCategoryId == category.id
                        )
                    }
                }
            }
            if (onClickUpdateAll != null) {
                AppIconButton(
                    imageVector = Icons.Default.GetApp,
                    contentDescription = localize(Res.string.update_all),
                    onClick = onClickUpdateAll
                )
            }
            AppIconButton(
                imageVector = Icons.Default.Refresh,
                contentDescription = localize(Res.string.refresh),
                onClick = onClickRefresh
            )
            AppIconButton(
                imageVector = Icons.Default.DeleteForever,
                contentDescription = localize(Res.string.delete),
                onClick = onClickDelete
            )
        },
        scrollBehavior = scrollBehavior
    )
}
