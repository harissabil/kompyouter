package id.harissabil.kompyouter.audio

import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi

@OptIn(ExperimentalAtomicApi::class)
class Mixer {
    private class Voice(
        val samples: FloatArray,
        val volume: Float,
    ) {
        var position = 0
    }

    private val voices = AtomicReference<List<Voice>>(emptyList())

    val idle: Boolean
        get() = voices.load().isEmpty()

    fun add(
        samples: FloatArray,
        volume: Float,
    ) {
        val voice = Voice(samples, volume)
        while (true) {
            val current = voices.load()
            if (voices.compareAndSet(current, current + voice)) return
        }
    }

    fun mix(into: FloatArray) {
        into.fill(0f)
        val playing = voices.load()
        playing.forEach { voice ->
            val count = minOf(into.size, voice.samples.size - voice.position)
            for (index in 0 until count) into[index] += voice.samples[voice.position + index] * voice.volume
            voice.position += count
        }
        for (index in into.indices) into[index] = into[index].coerceIn(-1f, 1f)
        while (true) {
            val current = voices.load()
            val remaining = current.filter { it.position < it.samples.size }
            if (remaining.size == current.size || voices.compareAndSet(current, remaining)) return
        }
    }
}
