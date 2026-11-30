package id.harissabil.kompyouter.audio

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.random.Random

const val SAMPLE_RATE = 44_100
private const val PULSE_DUTY = 0.25f
private const val LOOP_PEAK = 0.95f

enum class Wave { Square, Pulse, Triangle, Noise }

data class Tone(
    val wave: Wave,
    val startMillis: Int,
    val durationMillis: Int,
    val fromHz: Float,
    val toHz: Float = fromHz,
    val volume: Float = 0.3f,
    val attackMillis: Int = 4,
    val releaseMillis: Int = durationMillis / 2,
)

data class SoundDesign(
    val tones: List<Tone>,
)

fun render(
    design: SoundDesign,
    pitch: Float,
): FloatArray {
    val endMillis = design.tones.maxOf { it.startMillis + it.durationMillis }
    val output = FloatArray(endMillis * SAMPLE_RATE / 1000 + 1)
    design.tones.forEachIndexed { index, tone -> renderTone(tone, pitch, output, Random(index * 7919 + 13)) }
    val peak = output.maxOf { abs(it) }
    if (peak > 1f) output.forEachIndexed { index, value -> output[index] = value / peak }
    return output
}

fun renderLoop(
    tones: List<Tone>,
    lengthMillis: Float,
): FloatArray {
    val length = (lengthMillis * SAMPLE_RATE / 1000).toInt()
    val end = tones.maxOf { it.startMillis + it.durationMillis } * SAMPLE_RATE / 1000 + 1
    val scratch = FloatArray(maxOf(length, end))
    tones.forEachIndexed { index, tone -> renderTone(tone, 1f, scratch, Random(index * 7919 + 13)) }
    val loop = FloatArray(length)
    scratch.forEachIndexed { index, value -> loop[index % length] += value }
    val peak = loop.maxOf { abs(it) }
    if (peak > LOOP_PEAK) loop.forEachIndexed { index, value -> loop[index] = value * LOOP_PEAK / peak }
    return loop
}

private fun renderTone(
    tone: Tone,
    pitch: Float,
    output: FloatArray,
    noise: Random,
) {
    val start = tone.startMillis * SAMPLE_RATE / 1000
    val length = tone.durationMillis * SAMPLE_RATE / 1000
    val attack = (tone.attackMillis * SAMPLE_RATE / 1000).coerceAtLeast(1)
    val release = (tone.releaseMillis * SAMPLE_RATE / 1000).coerceAtLeast(1)
    var phase = 0.0
    var held = 0f
    val glide = ln(tone.toHz / tone.fromHz)
    for (step in 0 until length) {
        val at = start + step
        if (at >= output.size) return
        val progress = step.toFloat() / length
        val frequency = tone.fromHz * exp(glide * progress) * pitch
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

fun semitone(
    baseHz: Float,
    steps: Int,
): Float = baseHz * exp(steps * ln(2f) / 12f)
