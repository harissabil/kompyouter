@file:OptIn(ExperimentalWasmJsInterop::class)

package id.harissabil.kompyouter.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import org.khronos.webgl.Float32Array
import org.khronos.webgl.set

@Composable
actual fun rememberAudioOut(): AudioOut = remember { WebAudioOut() }

private class WebAudioOut : AudioOut {
    private var context: AudioContext? = null

    override fun play(
        samples: FloatArray,
        volume: Float,
    ) {
        val audio = context ?: AudioContext().also { context = it }
        if (audio.state == "suspended") audio.resume()
        val data = Float32Array(samples.size)
        samples.forEachIndexed { index, sample -> data[index] = sample * volume }
        val buffer = audio.createBuffer(1, samples.size, SAMPLE_RATE.toFloat())
        buffer.copyToChannel(data, 0)
        val source = audio.createBufferSource()
        source.buffer = buffer
        source.connect(audio.destination)
        source.start()
    }
}

private external class AudioContext : JsAny {
    val state: String
    val destination: AudioNode

    fun resume(): JsAny

    fun createBuffer(
        channels: Int,
        length: Int,
        sampleRate: Float,
    ): AudioBuffer

    fun createBufferSource(): AudioBufferSourceNode
}

private external interface AudioNode : JsAny

private external class AudioBuffer : JsAny {
    fun copyToChannel(
        source: Float32Array,
        channel: Int,
    )
}

private external class AudioBufferSourceNode : AudioNode {
    var buffer: AudioBuffer?

    fun connect(destination: AudioNode): AudioNode

    fun start()
}
