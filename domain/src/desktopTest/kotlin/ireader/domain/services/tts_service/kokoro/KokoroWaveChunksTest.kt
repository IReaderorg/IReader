package ireader.domain.services.tts_service.kokoro

import java.io.ByteArrayOutputStream
import javax.sound.sampled.AudioFileFormat
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioInputStream
import javax.sound.sampled.AudioSystem
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class KokoroWaveChunksTest {
    @Test
    fun `joined WAV decodes all chunks in order`() {
        val firstPcm = byteArrayOf(1, 0, 2, 0)
        val secondPcm = byteArrayOf(3, 0, 4, 0, 5, 0)

        val merged = mergeKokoroWaveChunks(listOf(wave(firstPcm), wave(secondPcm)))

        AudioSystem.getAudioInputStream(merged.inputStream()).use { audio ->
            assertEquals(5L, audio.frameLength)
            assertContentEquals(firstPcm + secondPcm, audio.readBytes())
        }
    }

    private fun wave(pcm: ByteArray): ByteArray {
        val format = AudioFormat(24_000f, 16, 1, true, false)
        return AudioInputStream(pcm.inputStream(), format, pcm.size.toLong() / format.frameSize).use { audio ->
            ByteArrayOutputStream().use { output ->
                AudioSystem.write(audio, AudioFileFormat.Type.WAVE, output)
                output.toByteArray()
            }
        }
    }
}
