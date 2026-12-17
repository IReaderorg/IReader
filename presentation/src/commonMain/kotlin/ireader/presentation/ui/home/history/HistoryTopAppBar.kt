package ireader.presentation.ui.home.history

import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.ArrowBack
import ireader.core.icons.filled.Delete
import ireader.core.icons.filled.FilterList
import ireader.core.icons.filled.MoreVert
import ireader.core.icons.outlined.Search
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.all_time
import ireader.i18n.resources.close
import ireader.i18n.resources.delete_all_histories
import ireader.i18n.resources.filter
import ireader.i18n.resources.group_by_novel
import ireader.i18n.resources.history
import ireader.i18n.resources.more_options_1
import ireader.i18n.resources.past_7_days
import ireader.i18n.resources.relative_time_today
import ireader.i18n.resources.search
import ireader.i18n.resources.search_history
import ireader.i18n.resources.yesterday
import ireader.presentation.ui.component.components.ReaderSearchField
import ireader.presentation.ui.home.HomeMenuItem
import ireader.presentation.ui.home.HomeTitle
import ireader.presentation.ui.home.HomeToolbarAction
import ireader.presentation.ui.home.HomeToolbarActions
import ireader.presentation.ui.home.HomeToolbarMenu
import ireader.presentation.ui.home.history.viewmodel.DateFilter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryTopAppBar(
    searchMode: Boolean,
    searchQuery: String,
    onSearchModeChange: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    focusRequester: FocusRequester,
    onClearClick: () -> Unit,
    groupByNovel: Boolean,
    onToggleGroupByNovel: () -> Unit,
    dateFilter: DateFilter?,
    onDateFilterChange: (DateFilter?) -> Unit,
    onClearAll: () -> Unit,
    hasHistory: Boolean,
    scrollBehavior: TopAppBarScrollBehavior? = null
) {

    if (searchMode) {
        val focusManager = LocalFocusManager.current
        TopAppBar(
            scrollBehavior = scrollBehavior,
            title = {
                ReaderSearchField(
                    query = searchQuery,
                    onValueChange = onSearchQueryChange,
                    onConfirm = { focusManager.clearFocus() },
                    hint = localize(Res.string.search_history),
                    onClear = onClearClick,
                    focusRequester = focusRequester
                )
            },
            navigationIcon = {
                IconButton(onClick = onSearchModeChange) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = localize(Res.string.close))
                }
            }
        )
    } else {
        TopAppBar(
            title = { HomeTitle(localize(Res.string.history)) },
            scrollBehavior = scrollBehavior,
            actions = {
                HomeToolbarActions {
                    HomeToolbarAction(Icons.Outlined.Search, localize(Res.string.search), onSearchModeChange)
                    HomeToolbarMenu(
                        icon = Icons.Default.FilterList,
                        contentDescription = localize(Res.string.filter),
                        active = dateFilter != null
                    ) { dismiss ->
                        @Composable
                        fun Option(value: DateFilter?, label: String) {
                            HomeMenuItem(label, dismiss, { onDateFilterChange(value) }, checked = dateFilter == value)
                        }
                        Option(null, localize(Res.string.all_time))
                        Option(DateFilter.TODAY, localize(Res.string.relative_time_today))
                        Option(DateFilter.YESTERDAY, localize(Res.string.yesterday))
                        Option(DateFilter.PAST_7_DAYS, localize(Res.string.past_7_days))
                    }
                    HomeToolbarMenu(Icons.Default.MoreVert, localize(Res.string.more_options_1)) { dismiss ->
                        HomeMenuItem(
                            label = localize(Res.string.group_by_novel),
                            onDismiss = dismiss,
                            onClick = onToggleGroupByNovel,
                            checked = groupByNovel
                        )
                        if (hasHistory) {
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text(localize(Res.string.delete_all_histories)) },
                                onClick = {
                                    dismiss()
                                    onClearAll()
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                },
                                colors = MenuDefaults.itemColors(textColor = MaterialTheme.colorScheme.error)
                            )
                        }
                    }
                }
            }
        )
    }
}
