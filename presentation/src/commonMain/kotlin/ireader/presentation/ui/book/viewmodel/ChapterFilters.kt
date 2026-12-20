package ireader.presentation.ui.book.viewmodel

import ireader.domain.models.entities.Chapter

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
