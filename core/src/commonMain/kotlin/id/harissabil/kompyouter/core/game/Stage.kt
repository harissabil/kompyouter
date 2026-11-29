package id.harissabil.kompyouter.core.game

import kotlin.random.Random

enum class Reaction { Ready, Happy, Panicked }

sealed interface Beat<out Round> {
    val startedAtMillis: Long

    data class Between(
        override val startedAtMillis: Long,
        val reaction: Reaction,
        val speedUp: Boolean,
    ) : Beat<Nothing> {
        val durationMillis: Long
            get() = if (speedUp) Stage.SPEED_UP_MILLIS else Stage.BETWEEN_MILLIS
    }

    data class Play<Round>(
        override val startedAtMillis: Long,
        val round: Round,
    ) : Beat<Round>

    data class Result<Round>(
        override val startedAtMillis: Long,
        val round: Round,
        val outcome: Outcome,
    ) : Beat<Round>

    data class GameOver(
        override val startedAtMillis: Long,
    ) : Beat<Nothing>
}

data class Run<Round>(
    val seed: Long,
    val lives: Int,
    val cleared: Int,
    val played: Int,
    val beat: Beat<Round>,
) {
    val tempo: Tempo
        get() = Tempo.forCleared(cleared)

    val level: Level
        get() = Level.forCleared(cleared)
}

class Stage<Round, Input>(
    private val microgame: Microgame<Round, Input>,
) {
    fun start(
        seed: Long,
        nowMillis: Long,
    ): Run<Round> =
        Run(
            seed = seed,
            lives = STARTING_LIVES,
            cleared = 0,
            played = 0,
            beat = Beat.Between(nowMillis, Reaction.Ready, speedUp = false),
        )

    fun tick(
        run: Run<Round>,
        nowMillis: Long,
    ): Run<Round> {
        val beat = run.beat
        val beatMillis = nowMillis - beat.startedAtMillis
        return when (beat) {
            is Beat.Between -> {
                if (beatMillis < beat.durationMillis) {
                    run
                } else {
                    run.copy(beat = Beat.Play(nowMillis, microgame.start(roundSeed(run), run.tempo, run.level)))
                }
            }

            is Beat.Play -> {
                play(run, beat, nowMillis)
            }

            is Beat.Result -> {
                when {
                    beatMillis < RESULT_MILLIS -> run
                    run.lives == 0 -> run.copy(beat = Beat.GameOver(nowMillis))
                    else -> run.copy(beat = between(run, beat.outcome, nowMillis))
                }
            }

            is Beat.GameOver -> {
                run
            }
        }
    }

    fun handle(
        run: Run<Round>,
        input: Input,
    ): Run<Round> {
        val beat = run.beat
        return when (beat) {
            is Beat.Play -> run.copy(beat = beat.copy(round = microgame.handle(beat.round, input)))
            is Beat.Between, is Beat.Result, is Beat.GameOver -> run
        }
    }

    private fun play(
        run: Run<Round>,
        beat: Beat.Play<Round>,
        nowMillis: Long,
    ): Run<Round> {
        val round = microgame.tick(beat.round, nowMillis - beat.startedAtMillis)
        val outcome = microgame.outcome(round) ?: return run.copy(beat = beat.copy(round = round))
        return run.copy(
            lives = if (outcome == Outcome.Lost) run.lives - 1 else run.lives,
            cleared = if (outcome == Outcome.Won) run.cleared + 1 else run.cleared,
            played = run.played + 1,
            beat = Beat.Result(nowMillis, round, outcome),
        )
    }

    private fun between(
        run: Run<Round>,
        outcome: Outcome,
        nowMillis: Long,
    ): Beat.Between =
        when (outcome) {
            Outcome.Won -> {
                Beat.Between(
                    startedAtMillis = nowMillis,
                    reaction = Reaction.Happy,
                    speedUp = run.cleared % Tempo.CLEARS_PER_SPEED_UP == 0,
                )
            }

            Outcome.Lost -> {
                Beat.Between(nowMillis, Reaction.Panicked, speedUp = false)
            }
        }

    private fun roundSeed(run: Run<Round>): Long = Random(run.seed + run.played).nextLong()

    companion object {
        const val STARTING_LIVES = 4
        const val COMMAND_MILLIS = 600L
        const val RESULT_MILLIS = 500L
        const val BETWEEN_MILLIS = 1_800L
        const val SPEED_UP_MILLIS = 2_600L
    }
}
