package ireader.presentation.ui.home.library.ui

import androidx.compose.runtime.Immutable

@Immutable
data class LibraryDisplayOptions(
    val showCountInCategory: Boolean = false,
    val showCategoryTabs: Boolean = true,
    val showUnreadBadge: Boolean = false,
    val showReadBadge: Boolean = false,
    val showGoToLastChapterBadge: Boolean = false,
    val showDownloadedChaptersBadge: Boolean = false,
    val showUnreadChaptersBadge: Boolean = false,
    val showLocalMangaBadge: Boolean = false,
    val showLanguageBadge: Boolean = false,
)
