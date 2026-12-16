package ireader.domain.usecases.reader

import ireader.core.io.FileSystem
import ireader.core.io.VirtualFile
import kotlin.random.Random

/** Store an app-owned copy so the gallery URI can expire after a restart. */
class ReaderBackdrop(private val files: FileSystem) {
    fun file(id: String): VirtualFile? {
        if (id.toLongOrNull() == null) return null
        return files.getDataDirectory().resolve("reader-background-$id.img")
    }

    suspend fun save(bytes: ByteArray): String {
        require(bytes.size in 1..MAX_BYTES)
        val id = Random.nextLong().toString()
        val target = requireNotNull(file(id))
        try {
            target.writeBytes(bytes)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            target.delete()
            throw e
        }
        return id
    }

    suspend fun remove(id: String) {
        file(id)?.delete()
    }

    companion object {
        const val MAX_BYTES = 16 * 1024 * 1024
    }
}
