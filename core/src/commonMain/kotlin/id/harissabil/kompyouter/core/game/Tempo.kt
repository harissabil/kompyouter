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

        private const val ENDLESS_FIRST_STEP = 2
        private const val ENDLESS_TOP_STEP = 4
        private const val ENDLESS_BOSS_TOP_STEP = 3

        val Slowest = Tempo(1)

        fun forCleared(cleared: Int): Tempo = Tempo(1 + cleared / CLEARS_PER_SPEED_UP)

        fun forEndless(cleared: Int): Tempo =
            Tempo(
                minOf(
                    ENDLESS_TOP_STEP,
                    ENDLESS_FIRST_STEP + cleared / CLEARS_PER_SPEED_UP,
                ),
            )

        fun forEndlessBoss(runTempo: Tempo): Tempo = Tempo(minOf(ENDLESS_BOSS_TOP_STEP, runTempo.step))

        fun forDoubleTime(runTempo: Tempo): Tempo = Tempo(minOf(KERNEL_TOP_STEP, runTempo.step + 1))

        fun forParty(step: Int): Tempo = Tempo(step)

        private const val ARCADE_TOP_STEP = 4
        private const val ARCADE_BOSS_TOP_STEP = 3

        fun forArcade(
            cleared: Int,
            boss: Boolean,
        ): Tempo = Tempo(minOf(if (boss) ARCADE_BOSS_TOP_STEP else ARCADE_TOP_STEP, 1 + cleared / CLEARS_PER_SPEED_UP))

        private const val KERNEL_TOP_STEP = 5
        private const val KERNEL_BOSS_STEP = 3
        private val kernelSteps = listOf(2, 3, 3, 4, 4, 5)

        fun forKernel(
            phase: Int,
            replay: Boolean,
            patched: Boolean = false,
            boss: Boolean = false,
        ): Tempo {
            val base =
                if (boss) {
                    KERNEL_BOSS_STEP
                } else {
                    minOf(KERNEL_TOP_STEP, kernelSteps[phase] + if (replay) 1 else 0)
                }
            return Tempo(maxOf(1, base - if (patched) 1 else 0))
        }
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
