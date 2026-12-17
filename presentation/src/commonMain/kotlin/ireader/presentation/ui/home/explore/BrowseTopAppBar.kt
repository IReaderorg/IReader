package ireader.presentation.ui.home.explore

import ireader.presentation.ui.component.animations.AnimatedContent
import ireader.presentation.ui.component.animations.AnimatedVisibility
import ireader.presentation.core.navigationFadeIn
import ireader.presentation.core.navigationFadeOut
import ireader.presentation.ui.component.components.ReaderSearchField
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.ArrowBack
import ireader.core.icons.filled.FolderOpen
import ireader.core.icons.filled.GridView
import ireader.core.icons.filled.Public
import ireader.core.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import ireader.core.source.HttpSource
import ireader.core.source.LocalSource
import ireader.core.source.model.Filter
import ireader.domain.models.DisplayMode
import ireader.domain.models.getLayoutName
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.*
import ireader.presentation.ui.component.components.*
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.component.reusable_composable.BigSizeTextComposable
import ireader.presentation.ui.component.reusable_composable.TopAppBarBackButton
import ireader.presentation.ui.component.text_related.RadioButton
import ireader.presentation.ui.core.theme.LocalLocalizeHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseTopAppBar(
        source: ireader.core.source.CatalogSource?,
        onValueChange: (String) -> Unit,
        onSearch: () -> Unit,
        onSearchDisable: () -> Unit,
        onSearchEnable: () -> Unit,
        onWebView: () -> Unit,
        onPop: () -> Unit,
        onLayoutTypeSelect: (DisplayMode) -> Unit,
        currentLayout: DisplayMode,
        scrollBehavior: TopAppBarScrollBehavior?,
        searchQuery: String,
        isSearchMode: Boolean,
        onOpenLocalFolder: (() -> Unit)? = null,
        onFilterClick: (() -> Unit)? = null,
        activeFilterCount: Int = 0,
        onClearSearch: (() -> Unit)? = null
) {
    var topMenu by remember {
        mutableStateOf(false)
    }
    val layouts = remember {
        listOf(DisplayMode.ComfortableGrid, DisplayMode.CompactGrid, DisplayMode.List, DisplayMode.OnlyCover)
    }
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    
    AnimatedContent(
        targetState = isSearchMode,
        transitionSpec = { (navigationFadeIn() togetherWith navigationFadeOut()) using null },
        label = localizeHelper.localize(Res.string.searchmodetransition)
    ) { inSearchMode ->
        if (inSearchMode) {
            // Full-width search toolbar
            FullWidthSearchToolbar(
                scrollBehavior = scrollBehavior,
                searchQuery = searchQuery,
                onValueChange = onValueChange,
                onSearch = onSearch,
                onClose = onSearchDisable,
                onClearSearch = onClearSearch
            )
        } else {
            // Normal toolbar
            NormalBrowseToolbar(
                scrollBehavior = scrollBehavior,
                source = source,
                onSearchEnable = onSearchEnable,
                onWebView = onWebView,
                onPop = onPop,
                onLayoutTypeSelect = onLayoutTypeSelect,
                currentLayout = currentLayout,
                onOpenLocalFolder = onOpenLocalFolder,
                topMenu = topMenu,
                onTopMenuChange = { topMenu = it },
                layouts = layouts,
                localizeHelper = localizeHelper,
                onFilterClick = onFilterClick,
                activeFilterCount = activeFilterCount
            )
        }
    }
}

/**
 * Full-width search toolbar that takes over the entire app bar
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FullWidthSearchToolbar(
    scrollBehavior: TopAppBarScrollBehavior?,
    searchQuery: String,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClose: () -> Unit,
    onClearSearch: (() -> Unit)?
) {
    Toolbar(
        scrollBehavior = scrollBehavior,
        title = {
            ReaderSearchField(
                query = searchQuery,
                onValueChange = onValueChange,
                onConfirm = onSearch,
                onClear = {
                    onValueChange("")
                    onClearSearch?.invoke()
                }
            )
        },
        navigationIcon = {
            IconButton(
                modifier = Modifier.size(48.dp).testTag("close_search"),
                onClick = onClose
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = localize(Res.string.close))
            }
        }
    )
}

/**
 * Normal browse toolbar with all action buttons
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NormalBrowseToolbar(
    scrollBehavior: TopAppBarScrollBehavior?,
    source: ireader.core.source.CatalogSource?,
    onSearchEnable: () -> Unit,
    onWebView: () -> Unit,
    onPop: () -> Unit,
    onLayoutTypeSelect: (DisplayMode) -> Unit,
    currentLayout: DisplayMode,
    onOpenLocalFolder: (() -> Unit)?,
    topMenu: Boolean,
    onTopMenuChange: (Boolean) -> Unit,
    layouts: List<DisplayMode>,
    localizeHelper: ireader.i18n.LocalizeHelper,
    onFilterClick: (() -> Unit)? = null,
    activeFilterCount: Int = 0
) {
    Toolbar(
        scrollBehavior = scrollBehavior,
        title = {
            BigSizeTextComposable(text = source?.name ?: "")
        },
        actions = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 4.dp)
            ) {
                // Search button
                AnimatedVisibility(
                    visible = source?.getFilters()?.find { it is Filter.Title } != null,
                    enter = navigationFadeIn(),
                    exit = navigationFadeOut()
                ) {
                    Surface(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .testTag("search_icon"),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        AppIconButton(
                            imageVector = Icons.Default.Search,
                            contentDescription = localize(Res.string.search),
                            onClick = onSearchEnable,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                
                // WebView button
                if (source is HttpSource) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Surface(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        AppIconButton(
                            imageVector = Icons.Default.Public,
                            contentDescription = localize(Res.string.webView),
                            onClick = onWebView,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
                
                // Local Source - Open Folder Button
                if (source?.id == LocalSource.SOURCE_ID && onOpenLocalFolder != null) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Surface(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        AppIconButton(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = localizeHelper.localize(Res.string.open_local_folder),
                            onClick = onOpenLocalFolder,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
                
                // Layout selector
                Spacer(modifier = Modifier.width(4.dp))
                Box {
                    Surface(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        color = if (topMenu) 
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        else 
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        AppIconButton(
                            imageVector = Icons.Default.GridView,
                            contentDescription = localize(Res.string.layout),
                            onClick = { onTopMenuChange(true) },
                            tint = if (topMenu) 
                                MaterialTheme.colorScheme.primary 
                            else 
                                MaterialTheme.colorScheme.onSurface
                        )
                    }
                    
                    IDropdownMenu(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surface)
                            .clip(RoundedCornerShape(12.dp)),
                        expanded = topMenu,
                        onDismissRequest = { onTopMenuChange(false) }
                    ) {
                        layouts.forEach { layout ->
                            IDropdownMenuItem(onClick = {
                                onLayoutTypeSelect(layout)
                                onTopMenuChange(false)
                            }, text = {
                                val layoutName = layout.getLayoutName(localizeHelper)
                                val description = when (layout) {
                                    DisplayMode.ComfortableGrid -> localize(Res.string.comfortable_grid_layout_description)
                                    DisplayMode.CompactGrid -> localize(Res.string.compact_grid_layout_description)
                                    DisplayMode.List -> localize(Res.string.list_layout_description) 
                                    DisplayMode.OnlyCover -> localize(Res.string.cover_only_layout_description)
                                }
                                
                                RadioButton(
                                    text = layoutName,
                                    description = description,
                                    selected = currentLayout == layout,
                                    textColor = MaterialTheme.colorScheme.onSurface,
                                    selectedColor = MaterialTheme.colorScheme.primary,
                                    onClick = {
                                        onLayoutTypeSelect(layout)
                                        onTopMenuChange(false)
                                    }
                                )
                            })
                        }
                    }
                }
            }
        },
        navigationIcon = {
            TopAppBarBackButton { onPop() }
        }
    )
}
