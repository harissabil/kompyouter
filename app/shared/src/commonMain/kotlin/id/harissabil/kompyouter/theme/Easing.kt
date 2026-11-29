package id.harissabil.kompyouter.theme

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
