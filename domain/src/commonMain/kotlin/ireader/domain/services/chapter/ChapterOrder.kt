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
    val byId = visible.associateBy { it.id }
    if (previous.size != visible.size || byId.size != visible.size) return null
    val ordered = ArrayList<Chapter>(previous.size)
    for (old in previous) {
        val fresh = byId[old.id]
        if (fresh == null || !sameKeys(old, fresh)) break
        ordered.add(fresh)
    }
    return ordered.takeIf { it.size == previous.size }
}
