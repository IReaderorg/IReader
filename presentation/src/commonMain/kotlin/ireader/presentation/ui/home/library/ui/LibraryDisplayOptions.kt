package ireader.presentation.ui.home.library.ui

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentMapOf

@Immutable
data class LibraryDisplayOptions(
    val showCountInCategory: Boolean = false,
    val showCategoryTabs: Boolean = true,
    val showUnreadBadge: Boolean = false,
    val showReadBadge: Boolean = false,
    val showGoToLastChapterBadge: Boolean = false,
    val downloadCounts: ImmutableMap<Long, Int> = persistentMapOf(),
    val showDownloadedChaptersBadge: Boolean = false,
    val showUnreadChaptersBadge: Boolean = false,
    val showLocalMangaBadge: Boolean = false,
    val showLanguageBadge: Boolean = false,
)
