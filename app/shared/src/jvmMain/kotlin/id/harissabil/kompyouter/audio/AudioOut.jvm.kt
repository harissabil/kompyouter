package id.harissabil.kompyouter.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import kotlin.concurrent.thread

private const val CHUNK = 512
private const val CROSSFADE_MILLIS = 400
private const val PHASE_FADE_MILLIS = 120

@Composable
actual fun rememberAudioOut(): AudioOut {
    val out = remember { LineAudioOut() }
    DisposableEffect(out) { onDispose { out.stop() } }
    return out
}

private class LineAudioOut : AudioOut {
    private val mixer = Mixer()

    @Volatile
    private var running = true

    init {
        thread(isDaemon = true, name = "kompyouter-audio") { stream() }
    }

    override fun play(
        samples: FloatArray,
        volume: Float,
    ) = mixer.add(samples, volume)

    override fun loop(
        music: MusicLoop?,
        keepPhase: Boolean,
    ) = mixer.loop(
        music?.samples,
        keepPhase,
        if (keepPhase) PHASE_FADE_MILLIS else CROSSFADE_MILLIS,
        music?.loopStart ?: 0,
    )

    override fun skipMusic(toFrame: Int) = mixer.skipMusic(toFrame)

    override fun musicVolume(volume: Float) {
        mixer.musicVolume = volume
    }

    override fun pauseMusic(paused: Boolean) {
        mixer.musicPaused = paused
    }

    fun stop() {
        running = false
    }

    private fun stream() {
        val format = AudioFormat(SAMPLE_RATE.toFloat(), 16, 1, true, false)
        val line = AudioSystem.getSourceDataLine(format)
        line.open(format, CHUNK * 2 * 4)
        line.start()
        val chunk = FloatArray(CHUNK)
        val bytes = ByteArray(CHUNK * 2)
        while (running) {
            if (mixer.idle) {
                Thread.sleep(4)
            } else {
                mixer.mix(chunk)
                chunk.forEachIndexed { index, sample ->
                    val value = (sample * Short.MAX_VALUE).toInt()
                    bytes[index * 2] = value.toByte()
                    bytes[index * 2 + 1] = (value shr 8).toByte()
                }
                line.write(bytes, 0, bytes.size)
            }
        }
        line.drain()
        line.close()
    }
}
