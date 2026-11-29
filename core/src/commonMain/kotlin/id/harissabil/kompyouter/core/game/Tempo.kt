package id.harissabil.kompyouter.core.game

import kotlin.jvm.JvmInline
import kotlin.math.roundToLong

@JvmInline
value class Tempo private constructor(
    val step: Int,
) {
    val speed: Float
        get() =
            when (step) {
                1 -> 1f
                2 -> 1.25f
                3 -> 1.5f
                4 -> 1.75f
                else -> 2f
            }

    val microgameMillis: Long
        get() = (BASE_MICROGAME_MILLIS / speed).roundToLong()

    companion object {
        const val BASE_MICROGAME_MILLIS = 8_000L
        const val CLEARS_PER_SPEED_UP = 4

        fun forCleared(cleared: Int): Tempo = Tempo(1 + cleared / CLEARS_PER_SPEED_UP)
    }
}

enum class Level {
    One,
    Two,
    Three,
    ;

    companion object {
        fun forCleared(cleared: Int): Level =
            when {
                cleared >= 16 -> Three
                cleared >= 8 -> Two
                else -> One
            }
    }
}
