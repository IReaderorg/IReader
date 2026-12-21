@file:Suppress("PackageNaming")
package ireader.domain.models.updates

import kotlinx.serialization.Serializable

@Serializable
data class LibraryUpdateErrorRecord(
    val bookId: Long,
    val bookTitle: String,
    val message: String,
    val timestamp: Long,
)
