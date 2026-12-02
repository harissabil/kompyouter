package id.harissabil.kompyouter.core.game

import kotlin.random.Random

enum class GlitchEffect {
    UpsideDown,
    ColourSwap,
    FakeButtons,
    Junk,
    ;

    fun fairOn(district: District): Boolean =
        when (this) {
            UpsideDown -> district != District.CodeLibrary
            ColourSwap -> district == District.NetworkDocks
            FakeButtons -> district == District.MemoryLane
            Junk -> district == District.CodeLibrary
        }
}

data class KernelPhase(
    val district: District,
    val effect: GlitchEffect?,
)

sealed interface KernelBeat<out P> {
    val startedAtMillis: Long

    data class Break(
        override val startedAtMillis: Long,
        val phase: Int,
    ) : KernelBeat<Nothing>

    data class Between(
        override val startedAtMillis: Long,
        val reaction: Reaction,
    ) : KernelBeat<Nothing>

    data class Play<P>(
        override val startedAtMillis: Long,
        val id: MicrogameId,
        val play: P,
    ) : KernelBeat<P>

    data class Result<P>(
        override val startedAtMillis: Long,
        val id: MicrogameId,
        val play: P,
        val outcome: Outcome,
    ) : KernelBeat<P>

    data class Defeated(
        override val startedAtMillis: Long,
    ) : KernelBeat<Nothing>

    data class GameOver(
        override val startedAtMillis: Long,
    ) : KernelBeat<Nothing>
}

data class KernelRun<P>(
    val seed: Long,
    val replay: Boolean,
    val phase: Int,
    val attempt: Int,
    val lives: Int,
    val games: List<MicrogameId>,
    val played: Int,
    val beat: KernelBeat<P>,
) {
    val tempo: Tempo
        get() = Tempo.forKernel(phase, replay)

    val level: Level
        get() = if (phase < KernelPanic.FIRST_L2_PHASE) Level.One else Level.Two

    val effect: GlitchEffect?
        get() = KernelPanic.phases[phase].let { phase -> phase.effect?.takeIf { it.fairOn(phase.district) } }
}

class KernelPanic<P>(
    private val rules: Rules<P>,
    private val pools: Map<District, List<MicrogameId>>,
) {
    fun start(
        seed: Long,
        replay: Boolean,
        nowMillis: Long,
    ): KernelRun<P> = phaseStart(seed, replay, phase = 0, attempt = 0, nowMillis)

    fun startAt(
        seed: Long,
        phase: Int,
        nowMillis: Long,
    ): KernelRun<P> = phaseStart(seed, replay = false, phase = phase, attempt = 0, nowMillis)

    fun retry(
        run: KernelRun<P>,
        nowMillis: Long,
    ): KernelRun<P> = phaseStart(run.seed, run.replay, run.phase, run.attempt + 1, nowMillis)

    private fun phaseStart(
        seed: Long,
        replay: Boolean,
        phase: Int,
        attempt: Int,
        nowMillis: Long,
    ): KernelRun<P> {
        val pool = pools.getValue(phases[phase].district)
        val games = pool.shuffled(Random(seed + phase * PHASE_SEED + attempt)).take(GAMES_PER_PHASE)
        return KernelRun(
            seed,
            replay,
            phase,
            attempt,
            STARTING_LIVES,
            games,
            played = 0,
            beat = KernelBeat.Break(nowMillis, phase),
        )
    }

    fun tick(
        run: KernelRun<P>,
        nowMillis: Long,
    ): KernelRun<P> {
        val beat = run.beat
        val beatMillis = nowMillis - beat.startedAtMillis
        return when (beat) {
            is KernelBeat.Break -> {
                if (beatMillis < breakMillis(beat.phase)) run else run.copy(beat = startPlay(run, nowMillis))
            }

            is KernelBeat.Between -> {
                if (beatMillis < BETWEEN_MILLIS) run else run.copy(beat = startPlay(run, nowMillis))
            }

            is KernelBeat.Play -> {
                play(run, beat, nowMillis)
            }

            is KernelBeat.Result -> {
                when {
                    beatMillis < RESULT_MILLIS -> {
                        run
                    }

                    run.lives == 0 -> {
                        run.copy(beat = KernelBeat.GameOver(nowMillis))
                    }

                    run.played < GAMES_PER_PHASE -> {
                        run.copy(
                            beat = KernelBeat.Between(nowMillis, reaction(beat.outcome)),
                        )
                    }

                    run.phase == phases.lastIndex -> {
                        run.copy(beat = KernelBeat.Defeated(nowMillis))
                    }

                    else -> {
                        nextPhase(run, nowMillis)
                    }
                }
            }

            is KernelBeat.Defeated, is KernelBeat.GameOver -> {
                run
            }
        }
    }

    fun handle(
        run: KernelRun<P>,
        gesture: Gesture,
    ): KernelRun<P> {
        val beat = run.beat
        return when (beat) {
            is KernelBeat.Play -> {
                run.copy(beat = beat.copy(play = rules.handle(beat.play, gesture)))
            }

            is KernelBeat.Break, is KernelBeat.Between, is KernelBeat.Result, is KernelBeat.Defeated,
            is KernelBeat.GameOver,
            -> {
                run
            }
        }
    }

    private fun nextPhase(
        run: KernelRun<P>,
        nowMillis: Long,
    ): KernelRun<P> {
        val next = phaseStart(run.seed, run.replay, run.phase + 1, attempt = 0, nowMillis)
        return next.copy(lives = run.lives)
    }

    private fun startPlay(
        run: KernelRun<P>,
        nowMillis: Long,
    ): KernelBeat.Play<P> {
        val id = run.games[run.played]
        val roundSeed = Random(run.seed + run.phase * PHASE_SEED + run.attempt * ATTEMPT_SEED + run.played).nextLong()
        return KernelBeat.Play(nowMillis, id, rules.start(id, roundSeed, run.tempo, run.level))
    }

    private fun play(
        run: KernelRun<P>,
        beat: KernelBeat.Play<P>,
        nowMillis: Long,
    ): KernelRun<P> {
        val play = rules.tick(beat.play, nowMillis - beat.startedAtMillis)
        val outcome = rules.outcome(play) ?: return run.copy(beat = beat.copy(play = play))
        return run.copy(
            lives = if (outcome == Outcome.Lost) run.lives - 1 else run.lives,
            played = run.played + 1,
            beat = KernelBeat.Result(nowMillis, beat.id, play, outcome),
        )
    }

    private fun reaction(outcome: Outcome): Reaction = if (outcome == Outcome.Won) Reaction.Happy else Reaction.Panicked

    companion object {
        const val STARTING_LIVES = 4
        const val GAMES_PER_PHASE = 3
        const val FIRST_L2_PHASE = 2
        const val RESULT_MILLIS = 500L
        const val BETWEEN_MILLIS = 1_800L
        const val READY_MILLIS = 2_000L
        const val BREAK_MILLIS = 3_000L
        private const val PHASE_SEED = 7_919L
        private const val ATTEMPT_SEED = 104_729L

        val phases =
            listOf(
                KernelPhase(District.SiliconStreet, null),
                KernelPhase(District.OsDiner, GlitchEffect.UpsideDown),
                KernelPhase(District.NetworkDocks, GlitchEffect.ColourSwap),
                KernelPhase(District.MemoryLane, GlitchEffect.FakeButtons),
                KernelPhase(District.CodeLibrary, GlitchEffect.Junk),
            )

        fun breakMillis(phase: Int): Long = if (phase == 0) READY_MILLIS else BREAK_MILLIS
    }
}
