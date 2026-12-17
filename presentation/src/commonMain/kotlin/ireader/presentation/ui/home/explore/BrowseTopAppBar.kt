package ireader.presentation.ui.home.explore

import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.ArrowBack
import ireader.core.icons.filled.FolderOpen
import ireader.core.icons.filled.Public
import ireader.core.icons.filled.Search
import ireader.domain.models.DisplayMode
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.close
import ireader.i18n.resources.layout
import ireader.i18n.resources.open_local_folder
import ireader.i18n.resources.search
import ireader.i18n.resources.webView
import ireader.presentation.core.navigationFadeIn
import ireader.presentation.core.navigationFadeOut
import ireader.presentation.ui.component.animations.AnimatedContent
import ireader.presentation.ui.component.components.AppIconMenu
import ireader.presentation.ui.component.components.ReaderSearchField
import ireader.presentation.ui.component.components.Toolbar
import ireader.presentation.ui.component.list.BookLayoutPicker
import ireader.presentation.ui.component.list.icon
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.component.reusable_composable.TopAppBarBackButton
import ireader.presentation.ui.home.HomeTitle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseTopAppBar(
    title: String,
    canSearch: Boolean,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit,
    onSearchDisable: () -> Unit,
    onSearchEnable: () -> Unit,
    onWebView: (() -> Unit)?,
    onPop: () -> Unit,
    onLayoutTypeSelect: (DisplayMode) -> Unit,
    currentLayout: DisplayMode,
    scrollBehavior: TopAppBarScrollBehavior?,
    searchQuery: String,
    isSearchMode: Boolean,
    modifier: Modifier = Modifier,
    onOpenLocalFolder: (() -> Unit)? = null,
    onClearSearch: (() -> Unit)? = null
) {
    AnimatedContent(
        targetState = isSearchMode,
        modifier = modifier,
        transitionSpec = { (navigationFadeIn() togetherWith navigationFadeOut()) using null },
        label = "Browse search"
    ) { searching ->
        Toolbar(
            scrollBehavior = scrollBehavior,
            navigationIcon = {
                if (searching) {
                    AppIconButton(
                        modifier = Modifier.testTag("close_search"),
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = localize(Res.string.close),
                        onClick = onSearchDisable
                    )
                } else {
                    TopAppBarBackButton { onPop() }
                }
            },
            title = {
                if (searching) {
                    ReaderSearchField(
                        query = searchQuery,
                        onValueChange = onValueChange,
                        onConfirm = onSearch,
                        onClear = {
                            onValueChange("")
                            onClearSearch?.invoke()
                        }
                    )
                } else {
                    HomeTitle(title)
                }
            },
            actions = {
                if (!searching) {
                    if (canSearch) {
                        AppIconButton(
                            imageVector = Icons.Default.Search,
                            contentDescription = localize(Res.string.search),
                            onClick = onSearchEnable
                        )
                    }
                    if (onWebView != null) {
                        AppIconButton(
                            imageVector = Icons.Default.Public,
                            contentDescription = localize(Res.string.webView),
                            onClick = onWebView
                        )
                    }
                    if (onOpenLocalFolder != null) {
                        AppIconButton(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = localize(Res.string.open_local_folder),
                            onClick = onOpenLocalFolder
                        )
                    }
                    AppIconMenu(currentLayout.icon, localize(Res.string.layout)) { dismiss ->
                        BookLayoutPicker(
                            selected = currentLayout,
                            onSelect = { layout ->
                                dismiss()
                                if (layout != currentLayout) onLayoutTypeSelect(layout)
                            },
                            modifier = Modifier.width(300.dp),
                            showDescriptions = true
                        )
                    }
                }
            }
        )
    }
}
