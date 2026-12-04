package id.harissabil.kompyouter.audio

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

const val SAMPLE_RATE = 44_100
private const val PULSE_DUTY = 0.25f
private const val THIN_PULSE_DUTY = 0.125f
private const val VIBRATO_HZ = 6.0
private const val VIBRATO_DELAY = 0.12f
private const val VIBRATO_FADE_IN = 0.15f
private const val LOOP_PEAK = 0.95f
private const val SLICE_SAMPLES = 8_192
private const val PASS_SAMPLES = 32_768

enum class Wave { Square, Pulse, ThinPulse, Triangle, Noise }

data class Tone(
    val wave: Wave,
    val startMillis: Int,
    val durationMillis: Int,
    val fromHz: Float,
    val toHz: Float = fromHz,
    val volume: Float = 0.3f,
    val attackMillis: Int = 4,
    val releaseMillis: Int = durationMillis / 2,
    val vibrato: Float = 0f,
)

class MusicLoop(
    val samples: FloatArray,
    val loopStart: Int,
)

data class SoundDesign(
    val tones: List<Tone>,
)

fun render(
    design: SoundDesign,
    pitch: Float,
): FloatArray {
    val endMillis = design.tones.maxOf { it.startMillis + it.durationMillis }
    val output = FloatArray(frames(endMillis) + 1)
    design.tones.forEachIndexed { index, tone -> renderTone(tone, pitch, output, Random(index * 7919 + 13)) }
    val peak = output.maxOf { abs(it) }
    if (peak > 1f) output.forEachIndexed { index, value -> output[index] = value / peak }
    return output
}

fun renderLoop(
    tones: List<Tone>,
    lengthMillis: Float,
    introMillis: Float = 0f,
): MusicLoop = LoopRender(tones, lengthMillis, introMillis).finish()

class LoopRender(
    private val tones: List<Tone>,
    lengthMillis: Float,
    introMillis: Float,
) {
    private val length = (lengthMillis * SAMPLE_RATE / 1000).toInt()
    private val intro = (introMillis * SAMPLE_RATE / 1000).toInt()
    private val scratch = FloatArray(maxOf(length, frames(tones.maxOf { it.startMillis + it.durationMillis }) + 1))
    private val folded = FloatArray(length)
    private var nextTone = 0
    private var tone: ToneRender? = null
    private var folding = 0
    private var scanning = 0
    private var peak = 0f
    private var scaling = 0
    private var finished: MusicLoop? = null

    fun finish(): MusicLoop {
        while (true) step()?.let { return it }
    }

    fun step(): MusicLoop? {
        finished?.let { return it }
        when {
            nextTone < tones.size -> renderNextSlice()
            folding < scratch.size -> fold()
            scanning < length -> scan()
            peak > LOOP_PEAK && scaling < length -> scale()
            else -> finished = MusicLoop(folded, intro)
        }
        return finished
    }

    private fun renderNextSlice() {
        val current = tone ?: ToneRender(tones[nextTone], 1f, scratch, Random(nextTone * 7919 + 13)).also { tone = it }
        if (current.advance(SLICE_SAMPLES)) {
            tone = null
            nextTone += 1
        }
    }

    private fun fold() {
        val body = length - intro
        val stop = minOf(scratch.size, folding + PASS_SAMPLES)
        for (index in folding until stop) {
            folded[if (index < length) index else intro + (index - intro) % body] += scratch[index]
        }
        folding = stop
    }

    private fun scan() {
        val stop = minOf(length, scanning + PASS_SAMPLES)
        for (index in scanning until stop) peak = maxOf(peak, abs(folded[index]))
        scanning = stop
    }

    private fun scale() {
        val stop = minOf(length, scaling + PASS_SAMPLES)
        for (index in scaling until stop) folded[index] = folded[index] * LOOP_PEAK / peak
        scaling = stop
    }
}

private fun renderTone(
    tone: Tone,
    pitch: Float,
    output: FloatArray,
    noise: Random,
) {
    ToneRender(tone, pitch, output, noise).advance(Int.MAX_VALUE)
}

private class ToneRender(
    private val tone: Tone,
    private val pitch: Float,
    private val output: FloatArray,
    private val noise: Random,
) {
    private val start = frames(tone.startMillis)
    private val length = frames(tone.durationMillis)
    private val attack = (tone.attackMillis * SAMPLE_RATE / 1000).coerceAtLeast(1)
    private val release = (tone.releaseMillis * SAMPLE_RATE / 1000).coerceAtLeast(1)
    private val glide = ln(tone.toHz / tone.fromHz)
    private var step = 0
    private var phase = 0.0
    private var held = 0f

    fun advance(maxSamples: Int): Boolean {
        val stop = if (maxSamples >= length - step) length else step + maxSamples
        while (step < stop) {
            val at = start + step
            if (at >= output.size) {
                step = length
                return true
            }
            output[at] += sample() * envelope() * tone.volume
            step += 1
        }
        return step >= length
    }

    private fun sample(): Float {
        val progress = step.toFloat() / length
        val seconds = step.toFloat() / SAMPLE_RATE
        val depth = ((seconds - VIBRATO_DELAY) / VIBRATO_FADE_IN).coerceIn(0f, 1f) * tone.vibrato
        val wobble = if (tone.vibrato == 0f) 1f else 1f + depth * sin(2.0 * PI * VIBRATO_HZ * seconds).toFloat()
        val frequency = tone.fromHz * exp(glide * progress) * pitch * wobble
        phase += frequency / SAMPLE_RATE
        val cycle = (phase % 1.0).toFloat()
        return when (tone.wave) {
            Wave.Square -> {
                if (cycle < 0.5f) 1f else -1f
            }

            Wave.Pulse -> {
                if (cycle < PULSE_DUTY) 1f else -1f
            }

            Wave.ThinPulse -> {
                if (cycle < THIN_PULSE_DUTY) 1f else -1f
            }

            Wave.Triangle -> {
                4f * abs(cycle - 0.5f) - 1f
            }

            Wave.Noise -> {
                if (step % (SAMPLE_RATE / (frequency * 2).coerceAtLeast(1f)).roundToInt().coerceAtLeast(1) == 0) {
                    held = noise.nextFloat() * 2f - 1f
                }
                held
            }
        }
    }

    private fun envelope(): Float =
        when {
            step < attack -> step.toFloat() / attack
            step > length - release -> ((length - step).toFloat() / release).coerceAtLeast(0f)
            else -> 1f
        }
}

private fun frames(millis: Int): Int = (millis.toLong() * SAMPLE_RATE / 1000).toInt()

fun semitone(
    baseHz: Float,
    steps: Int,
): Float = baseHz * exp(steps * ln(2f) / 12f)
