package ireader.domain.services.tts_service.kokoro

import java.io.ByteArrayOutputStream
import java.io.SequenceInputStream
import java.util.Collections
import javax.sound.sampled.AudioFileFormat
import javax.sound.sampled.AudioInputStream
import javax.sound.sampled.AudioSystem

internal fun mergeKokoroWaveChunks(chunks: List<ByteArray>): ByteArray {
    require(chunks.isNotEmpty()) { "No Kokoro audio chunks to merge" }
    if (chunks.size == 1) return chunks.first()

    val streams = chunks.map { AudioSystem.getAudioInputStream(it.inputStream()) }
    return SequenceInputStream(Collections.enumeration(streams)).use { pcm ->
        val format = streams.first().format
        require(streams.all { it.format.matches(format) && it.frameLength >= 0 }) {
            "Kokoro audio chunks have incompatible WAV formats"
        }
        val frames = streams.sumOf { it.frameLength }
        val output = ByteArrayOutputStream()
        AudioSystem.write(AudioInputStream(pcm, format, frames), AudioFileFormat.Type.WAVE, output)
        output.toByteArray()
    }
}
