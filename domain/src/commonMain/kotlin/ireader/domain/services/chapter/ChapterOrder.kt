package ireader.domain.services.chapter

import ireader.domain.models.entities.Chapter

/** Progress writes replace rows without changing ChapterSorting.ByNumber's keys. */
internal fun reuseNumberOrder(previous: List<Chapter>, visible: List<Chapter>) =
    reuseOrder(previous, visible) { old, fresh -> old.name == fresh.name && old.number == fresh.number }

internal fun reuseSourceOrder(previous: List<Chapter>, visible: List<Chapter>) =
    reuseOrder(previous, visible) { old, fresh ->
        old.sourceOrder == fresh.sourceOrder && old.number == fresh.number
    }

private inline fun reuseOrder(
    previous: List<Chapter>,
    visible: List<Chapter>,
    sameKeys: (Chapter, Chapter) -> Boolean,
): List<Chapter>? {
    if (previous.size != visible.size) return null
    val byId = visible.associateBy { it.id }
    if (byId.size != visible.size) return null
    return previous.map { old ->
        val fresh = byId[old.id] ?: return null
        if (!sameKeys(old, fresh)) return null
        fresh
    }
}
