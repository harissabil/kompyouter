package id.harissabil.kompyouter.theme

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

fun progress(
    millis: Long,
    durationMillis: Int,
): Float = (millis.toFloat() / durationMillis).coerceIn(0f, 1f)

fun overshoot(t: Float): Float {
    val tension = 1.70158f
    val shifted = t - 1f
    return 1f + (tension + 1f) * shifted * shifted * shifted + tension * shifted * shifted
}

fun easeOut(t: Float): Float = 1f - (1f - t) * (1f - t)

fun easeIn(t: Float): Float = t * t

fun spring(
    millis: Long,
    damping: Float,
    stiffness: Float,
): Float {
    if (millis <= 0) return 0f
    val seconds = millis / 1000f
    val natural = sqrt(stiffness)
    val damped = natural * sqrt(1f - damping * damping)
    val decay = exp(-damping * natural * seconds)
    return 1f - decay * (cos(damped * seconds) + damping * natural / damped * sin(damped * seconds))
}

fun shake(
    millis: Long,
    amplitude: Float,
    durationMillis: Int,
): Float {
    if (millis < 0 || millis >= durationMillis) return 0f
    val left = 1f - millis.toFloat() / durationMillis
    return amplitude * left * sin(millis / 1000f * 2f * PI.toFloat() * 28f)
}

fun bob(
    timeMillis: Long,
    amplitude: Float,
    periodMillis: Int,
): Float = amplitude * sin(timeMillis.toFloat() / periodMillis * 2f * PI.toFloat())

fun blinking(
    timeMillis: Long,
    seed: Int,
): Boolean {
    val cycleMillis = 3500L
    val cycle = timeMillis / cycleMillis
    val start = ((cycle * 7919 + seed * 104729) % 2000 + 2000) % 2000
    val phase = timeMillis % cycleMillis
    return phase >= start && phase < start + Motion.BLINK_MILLIS
}
