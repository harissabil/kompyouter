package id.harissabil.kompyouter.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import kotlin.concurrent.thread

private const val CHUNK = 512
private const val CROSSFADE_MILLIS = 400
private const val PHASE_FADE_MILLIS = 120

@Composable
actual fun rememberAudioOut(): AudioOut {
    val out = remember { TrackAudioOut() }
    DisposableEffect(out) { onDispose { out.stop() } }
    return out
}

private class TrackAudioOut : AudioOut {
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
        val format =
            AudioFormat
                .Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
        val attributes =
            AudioAttributes
                .Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        val minimum =
            AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_FLOAT,
            )
        val track =
            AudioTrack
                .Builder()
                .setAudioAttributes(attributes)
                .setAudioFormat(format)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(maxOf(minimum, CHUNK * 4 * 2))
                .build()
        val chunk = FloatArray(CHUNK)
        track.play()
        while (running) {
            if (mixer.idle) {
                Thread.sleep(4)
            } else {
                mixer.mix(chunk)
                track.write(chunk, 0, chunk.size, AudioTrack.WRITE_BLOCKING)
            }
        }
        track.release()
    }
}
