@file:OptIn(ExperimentalWasmJsInterop::class)

package id.harissabil.kompyouter.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import org.khronos.webgl.Float32Array
import org.khronos.webgl.set

private const val CROSSFADE_SECONDS = 0.4
private const val PHASE_FADE_SECONDS = 0.12
private const val DUCKED = 0.5
private const val DUCK_RELEASE_SECONDS = 0.15

@Composable
actual fun rememberAudioOut(): AudioOut = remember { WebAudioOut() }

private class Music(
    val buffer: AudioBuffer,
    val source: AudioBufferSourceNode,
    val gain: GainNode,
    val startedAt: Double,
    val offset: Double,
)

private class WebAudioOut : AudioOut {
    private var context: AudioContext? = null
    private var duckBus: GainNode? = null
    private var musicBus: GainNode? = null
    private var music: Music? = null
    private var pausedAt: Double? = null
    private var volume = 1f

    private fun audio(): AudioContext {
        context?.let { return it }
        val created = AudioContext()
        val duck = created.createGain().also { it.connect(created.destination) }
        musicBus = created.createGain().also { it.connect(duck) }
        duckBus = duck
        context = created
        return created
    }

    override fun play(
        samples: FloatArray,
        volume: Float,
    ) {
        val audio = audio()
        if (audio.state == "suspended") audio.resume()
        val source = audio.createBufferSource()
        source.buffer = buffer(audio, samples, volume)
        source.connect(audio.destination)
        source.start()
        duckBus?.gain?.let { gain ->
            gain.setTargetAtTime(DUCKED, audio.currentTime, 0.02)
            gain.setTargetAtTime(1.0, audio.currentTime + samples.size.toDouble() / SAMPLE_RATE, DUCK_RELEASE_SECONDS)
        }
    }

    override fun loop(
        samples: FloatArray?,
        keepPhase: Boolean,
    ) {
        val audio = audio()
        val fade = if (keepPhase) PHASE_FADE_SECONDS else CROSSFADE_SECONDS
        val phase = if (keepPhase) phaseOf(music, audio) else 0.0
        music?.let { old ->
            old.gain.gain.setTargetAtTime(0.0, audio.currentTime, fade / 3)
            old.source.stop(audio.currentTime + fade)
        }
        music = samples?.let { start(audio, buffer(audio, it, 1f), phase, fade) }
        pausedAt = null
    }

    override fun musicVolume(volume: Float) {
        this.volume = volume
        musicBus?.gain?.value = volume.toDouble()
    }

    override fun pauseMusic(paused: Boolean) {
        val audio = context ?: return
        val playing = music ?: return
        if (paused && pausedAt == null) {
            pausedAt = phaseOf(playing, audio)
            playing.source.stop(audio.currentTime)
        } else if (!paused) {
            pausedAt?.let { phase -> music = start(audio, playing.buffer, phase, PHASE_FADE_SECONDS) }
            pausedAt = null
        }
    }

    private fun start(
        audio: AudioContext,
        buffer: AudioBuffer,
        phase: Double,
        fade: Double,
    ): Music {
        val gain = audio.createGain()
        gain.gain.value = 0.0
        gain.connect(musicBus ?: audio.destination)
        gain.gain.setTargetAtTime(1.0, audio.currentTime, fade / 3)
        musicBus?.gain?.value = volume.toDouble()
        val source = audio.createBufferSource()
        source.buffer = buffer
        source.loop = true
        source.connect(gain)
        val offset = phase * buffer.duration
        source.start(audio.currentTime, offset)
        return Music(buffer, source, gain, audio.currentTime, offset)
    }

    private fun phaseOf(
        playing: Music?,
        audio: AudioContext,
    ): Double {
        val current = playing ?: return 0.0
        pausedAt?.let { return it }
        val played = audio.currentTime - current.startedAt + current.offset
        return (played % current.buffer.duration) / current.buffer.duration
    }

    private fun buffer(
        audio: AudioContext,
        samples: FloatArray,
        volume: Float,
    ): AudioBuffer {
        val data = Float32Array(samples.size)
        samples.forEachIndexed { index, sample -> data[index] = sample * volume }
        val buffer = audio.createBuffer(1, samples.size, SAMPLE_RATE.toFloat())
        buffer.copyToChannel(data, 0)
        return buffer
    }
}

private external class AudioContext : JsAny {
    val state: String
    val destination: AudioNode
    val currentTime: Double

    fun resume(): JsAny

    fun createBuffer(
        channels: Int,
        length: Int,
        sampleRate: Float,
    ): AudioBuffer

    fun createBufferSource(): AudioBufferSourceNode

    fun createGain(): GainNode
}

private external interface AudioNode : JsAny

private external class AudioParam : JsAny {
    var value: Double

    fun setTargetAtTime(
        target: Double,
        startTime: Double,
        timeConstant: Double,
    ): AudioParam
}

private external class GainNode : AudioNode {
    val gain: AudioParam

    fun connect(destination: AudioNode): AudioNode
}

private external class AudioBuffer : JsAny {
    val duration: Double

    fun copyToChannel(
        source: Float32Array,
        channel: Int,
    )
}

private external class AudioBufferSourceNode : AudioNode {
    var buffer: AudioBuffer?
    var loop: Boolean

    fun connect(destination: AudioNode): AudioNode

    fun start()

    fun start(
        whenTime: Double,
        offset: Double,
    )

    fun stop(whenTime: Double)
}
