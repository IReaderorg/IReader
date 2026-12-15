package ireader.domain.usecases.reader

import ireader.core.io.FakeFileSystem
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReaderBackdropTest {
    @Test
    fun privateCopyCanBeLoadedAgainReplacedAndRemoved() = runTest {
        val fs = FakeFileSystem()
        val backdrop = ReaderBackdrop(fs)
        val first = backdrop.save(byteArrayOf(1, 2))
        assertContentEquals(byteArrayOf(1, 2), ReaderBackdrop(fs).file(first)?.readBytes())
        val next = backdrop.save(byteArrayOf(3, 4))
        backdrop.remove(first)
        assertFalse(backdrop.file(first)!!.exists())
        assertTrue(backdrop.file(next)!!.exists())
        assertFailsWith<IllegalArgumentException> { backdrop.save(byteArrayOf()) }
        assertNull(backdrop.file("../library.db"))
        backdrop.remove(next)
        assertFalse(backdrop.file(next)!!.exists())
    }
}
