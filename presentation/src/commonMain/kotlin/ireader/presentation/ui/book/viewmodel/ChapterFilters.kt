package ireader.presentation.ui.book.viewmodel

import ireader.domain.models.entities.Chapter
import ireader.domain.models.entities.ChapterSorting
import ireader.domain.models.entities.isLockedChapter

/** Index the whole book once, before other filters narrow the visible chapters. */
internal fun duplicateChapterFilter(chapters: List<Chapter>): (Chapter) -> Boolean {
    // Match equals(ignoreCase = true) without expanding characters to multiple letters.
    fun nameKey(chapter: Chapter) = buildString {
        for (char in chapter.name.trim()) append(char.uppercaseChar().lowercaseChar())
    }

    val firstIds = mutableMapOf<String, Long>()
    val duplicates = mutableSetOf<String>()
    for (chapter in chapters) {
        val name = nameKey(chapter)
        if (firstIds.getOrPut(name) { chapter.id } != chapter.id) duplicates.add(name)
    }
    return { nameKey(it) in duplicates }
}

/** Prepare the ordered chapter list once. Typing a query only narrows this result. */
internal fun prepareChapters(
    chapters: List<Chapter>,
    filters: List<ChaptersFilters>,
    sort: ChapterSort
): List<Chapter> {
    val active = filters.filter { it.value != ChaptersFilters.Value.Missing }
    val duplicate = if (active.any { it.type == ChaptersFilters.Type.Duplicate }) {
        duplicateChapterFilter(chapters)
    } else null
    val visible = if (active.isEmpty()) chapters else chapters.filter { chapter ->
        active.all { filter ->
            val matches = when (filter.type) {
                ChaptersFilters.Type.Unread -> !chapter.read
                ChaptersFilters.Type.Read -> chapter.read
                ChaptersFilters.Type.Bookmarked -> chapter.bookmark
                // Light chapter queries carry a marker instead of the book text.
                ChaptersFilters.Type.Downloaded -> chapter.content.isNotEmpty()
                ChaptersFilters.Type.Duplicate -> duplicate?.invoke(chapter) == true
                ChaptersFilters.Type.Locked -> chapter.isLockedChapter()
            }
            matches == (filter.value == ChaptersFilters.Value.Included)
        }
    }
    return sortChapters(visible, sort)
}

internal fun List<Chapter>.matchingChapters(query: String?): List<Chapter> =
    if (query.isNullOrBlank()) this else filter { it.name.contains(query, ignoreCase = true) }

data class ChaptersFilters(val type: Type, val value: Value) {

    enum class Type {
        Unread,
        Downloaded,
        Bookmarked,
        Read,
        Duplicate,
        Locked;
    }

    enum class Value {
        Included,
        Excluded,
        Missing;
    }

    companion object {
        val types = Type.values()

        fun getDefault(includeAll: Boolean): List<ChaptersFilters> {
            return if (includeAll) {
                types.map { ChaptersFilters(it, Value.Missing) }
            } else {
                emptyList()
            }
        }
    }
}

private fun ChaptersFilters.serialize(): String? {
    val value = when (value) {
        ChaptersFilters.Value.Included -> "i"
        ChaptersFilters.Value.Excluded -> "e"
        ChaptersFilters.Value.Missing -> return null // Missing filters are not saved
    }
    val type = type.name
    return "$type,$value"
}

private fun ChaptersFilters.Companion.deserialize(serialized: String): ChaptersFilters? {
    return try {
        val parts = serialized.split(",")
        val type = enumValueOf<ChaptersFilters.Type>(parts[0])
        val state = when (parts[1]) {
            "i" -> ChaptersFilters.Value.Included
            "e" -> ChaptersFilters.Value.Excluded
            else -> return null
        }
        ChaptersFilters(type, state)
    } catch (e: Exception) {
        null
    }
}

fun List<ChaptersFilters>.serialize(): String {
    return mapNotNull { it.serialize() }.joinToString(";")
}

fun ChaptersFilters.Companion.deserializeList(
    serialized: String,
    includeAll: Boolean
): List<ChaptersFilters> {
    val savedFilters = serialized.split(";").mapNotNull { ChaptersFilters.deserialize(it) }
    return if (!includeAll) {
        savedFilters
    } else {
        types.map { type ->
            savedFilters.find { it.type == type } ?: ChaptersFilters(
                type,
                ChaptersFilters.Value.Missing
            )
        }
    }
}

private fun sortChapters(visible: List<Chapter>, sort: ChapterSort): List<Chapter> {
    val comparator: Comparator<Chapter> = when (sort.type) {
        ChapterSort.Type.Default -> return if (sort.isAscending) visible else visible.asReversed()
        ChapterSort.Type.ByName -> ChapterSorting.ByName
        ChapterSort.Type.BySource -> ChapterSorting.BySource
        ChapterSort.Type.ByChapterNumber -> ChapterSorting.ByNumber
        ChapterSort.Type.DateFetched -> compareBy { it.dateFetch }
        ChapterSort.Type.DateUpload -> compareBy { it.dateUpload }
        ChapterSort.Type.Bookmark -> compareByDescending { it.bookmark }
        ChapterSort.Type.Read -> compareByDescending { it.read }
    }
    return visible.sortedWith(if (sort.isAscending) comparator else comparator.reversed())
}
