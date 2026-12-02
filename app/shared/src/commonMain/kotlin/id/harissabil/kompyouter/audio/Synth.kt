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
): MusicLoop {
    val length = (lengthMillis * SAMPLE_RATE / 1000).toInt()
    val intro = (introMillis * SAMPLE_RATE / 1000).toInt()
    val body = length - intro
    val end = frames(tones.maxOf { it.startMillis + it.durationMillis }) + 1
    val scratch = FloatArray(maxOf(length, end))
    tones.forEachIndexed { index, tone -> renderTone(tone, 1f, scratch, Random(index * 7919 + 13)) }
    val loop = FloatArray(length)
    scratch.forEachIndexed { index, value ->
        loop[if (index < length) index else intro + (index - intro) % body] +=
            value
    }
    val peak = loop.maxOf { abs(it) }
    if (peak > LOOP_PEAK) loop.forEachIndexed { index, value -> loop[index] = value * LOOP_PEAK / peak }
    return MusicLoop(loop, intro)
}

private fun renderTone(
    tone: Tone,
    pitch: Float,
    output: FloatArray,
    noise: Random,
) {
    val start = frames(tone.startMillis)
    val length = frames(tone.durationMillis)
    val attack = (tone.attackMillis * SAMPLE_RATE / 1000).coerceAtLeast(1)
    val release = (tone.releaseMillis * SAMPLE_RATE / 1000).coerceAtLeast(1)
    var phase = 0.0
    var held = 0f
    val glide = ln(tone.toHz / tone.fromHz)
    for (step in 0 until length) {
        val at = start + step
        if (at >= output.size) return
        val progress = step.toFloat() / length
        val seconds = step.toFloat() / SAMPLE_RATE
        val depth = ((seconds - VIBRATO_DELAY) / VIBRATO_FADE_IN).coerceIn(0f, 1f) * tone.vibrato
        val wobble = if (tone.vibrato == 0f) 1f else 1f + depth * sin(2.0 * PI * VIBRATO_HZ * seconds).toFloat()
        val frequency = tone.fromHz * exp(glide * progress) * pitch * wobble
        phase += frequency / SAMPLE_RATE
        val cycle = (phase % 1.0).toFloat()
        val sample =
            when (tone.wave) {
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
        val envelope =
            when {
                step < attack -> step.toFloat() / attack
                step > length - release -> ((length - step).toFloat() / release).coerceAtLeast(0f)
                else -> 1f
            }
        output[at] += sample * envelope * tone.volume
    }
}

private fun frames(millis: Int): Int = (millis.toLong() * SAMPLE_RATE / 1000).toInt()

fun semitone(
    baseHz: Float,
    steps: Int,
): Float = baseHz * exp(steps * ln(2f) / 12f)
