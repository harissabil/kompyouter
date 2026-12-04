package id.harissabil.kompyouter.audio

import kotlin.concurrent.Volatile
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi

private const val DUCKED = 0.5f
private const val DUCK_FRAMES = SAMPLE_RATE / 20

@OptIn(ExperimentalAtomicApi::class)
class Mixer {
    private class Voice(
        val samples: FloatArray,
        val volume: Float,
    ) {
        var position = 0
    }

    private class Loop(
        val samples: FloatArray,
        val loopStart: Int,
        var position: Int,
        val fadeFrames: Int,
    ) {
        var gain = 0f
        var target = 1f
    }

    private val voices = AtomicReference<List<Voice>>(emptyList())
    private val loops = AtomicReference<List<Loop>>(emptyList())
    private var duck = 1f

    @Volatile
    var musicVolume = 1f

    @Volatile
    var musicPaused = false

    val idle: Boolean
        get() = voices.load().isEmpty() && (musicPaused || loops.load().isEmpty())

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

    fun loop(
        samples: FloatArray?,
        keepPhase: Boolean,
        fadeMillis: Int,
        loopStart: Int = 0,
    ) {
        val fadeFrames = (fadeMillis * SAMPLE_RATE / 1000).coerceAtLeast(1)
        while (true) {
            val current = loops.load()
            val playing = current.lastOrNull { it.target > 0f }
            val phase = if (keepPhase && playing != null) playing.position.toFloat() / playing.samples.size else 0f
            current.forEach { it.target = 0f }
            val next = samples?.let { Loop(it, loopStart, (phase * it.size).toInt() % it.size, fadeFrames) }
            if (loops.compareAndSet(current, current + listOfNotNull(next))) return
        }
    }

    fun skipMusic(toFrame: Int) {
        loops.load().lastOrNull { it.target > 0f }?.let { if (it.position < toFrame) it.position = toFrame }
    }

    fun mix(into: FloatArray) {
        into.fill(0f)
        val playing = voices.load()
        playing.forEach { voice ->
            val count = minOf(into.size, voice.samples.size - voice.position)
            for (index in 0 until count) into[index] += voice.samples[voice.position + index] * voice.volume
            voice.position += count
        }
        if (!musicPaused) mixLoops(into, ducking = playing.isNotEmpty())
        for (index in into.indices) into[index] = into[index].coerceIn(-1f, 1f)
        while (true) {
            val current = voices.load()
            val remaining = current.filter { it.position < it.samples.size }
            if (remaining.size == current.size || voices.compareAndSet(current, remaining)) break
        }
        while (true) {
            val current = loops.load()
            val remaining = current.filter { it.target > 0f || it.gain > 0f }
            if (remaining.size == current.size || loops.compareAndSet(current, remaining)) return
        }
    }

    private fun mixLoops(
        into: FloatArray,
        ducking: Boolean,
    ) {
        val duckTarget = if (ducking) DUCKED else 1f
        loops.load().forEach { loop ->
            val step = 1f / loop.fadeFrames
            for (index in into.indices) {
                loop.gain =
                    when {
                        loop.gain < loop.target -> minOf(loop.target, loop.gain + step)
                        loop.gain > loop.target -> maxOf(loop.target, loop.gain - step)
                        else -> loop.gain
                    }
                into[index] += loop.samples[loop.position] * loop.gain * duck * musicVolume
                loop.position = if (loop.position + 1 < loop.samples.size) loop.position + 1 else loop.loopStart
            }
        }
        duck += (duckTarget - duck) * into.size / DUCK_FRAMES.toFloat().coerceAtLeast(into.size.toFloat())
    }
}
