package id.harissabil.kompyouter.core.game

import id.harissabil.kompyouter.core.microgames.Microgames
import kotlin.random.Random

enum class GlitchEffect {
    Mirror,
    UpsideDown,
    Blink,
    DoubleTime,
    ColourSwap,
    FakeButtons,
    Junk,
    ;

    fun fairOn(game: MicrogameId): Boolean =
        when (this) {
            Mirror -> game !in readsInOrder && game != MicrogameId.Defrag
            UpsideDown -> game !in readsInOrder
            Blink -> game in blinkFair
            DoubleTime -> game !in Microgames.bosses
            ColourSwap -> game in Microgames.plans.getValue(District.NetworkDocks).games
            FakeButtons -> game in Microgames.plans.getValue(District.MemoryLane).games
            Junk -> true
        }

    fun fairOn(district: District): Boolean =
        Microgames.plans
            .getValue(district)
            .games
            .all(::fairOn)

    companion object {
        const val BLINK_MIN_SHOW_MILLIS = 1_200L

        fun blinkShowMillis(durationMillis: Long): Long = maxOf(BLINK_MIN_SHOW_MILLIS, (durationMillis * 4L) / 10L)

        private val readsInOrder =
            setOf(
                MicrogameId.BitFlip,
                MicrogameId.PixelMix,
                MicrogameId.FullAdder,
                MicrogameId.LostPacket,
                MicrogameId.NameLookup,
                MicrogameId.Sweep,
                MicrogameId.CacheCatch,
                MicrogameId.StackTower,
                MicrogameId.MemoryLeak,
            ) + Microgames.plans.getValue(District.CodeLibrary).games

        private val blinkFair =
            setOf(
                MicrogameId.BitFlip,
                MicrogameId.GateKeeper,
                MicrogameId.PixelMix,
                MicrogameId.Untangle,
                MicrogameId.LostPacket,
                MicrogameId.NameLookup,
                MicrogameId.Sweep,
                MicrogameId.CacheCatch,
                MicrogameId.Defrag,
                MicrogameId.StackTower,
            )
    }
}

sealed interface KernelPhase {
    val effect: GlitchEffect?

    data class Home(
        val district: District,
        override val effect: GlitchEffect?,
    ) : KernelPhase

    data object Core : KernelPhase {
        override val effect: GlitchEffect? = null
    }
}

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
    val failures: Int,
    val patched: Boolean,
    val lives: Int,
    val phaseLives: Int,
    val games: List<MicrogameId>,
    val played: Int,
    val finaleTries: Int,
    val beat: KernelBeat<P>,
) {
    val isFinale: Boolean
        get() = KernelPanic.phases[phase] == KernelPhase.Core && played == games.lastIndex

    val tempo: Tempo
        get() = Tempo.forKernel(phase, replay, patched, boss = isFinale)

    val level: Level
        get() = if (phase < KernelPanic.FIRST_L2_PHASE) Level.One else Level.Two

    val patchOffered: Boolean
        get() = failures >= KernelPanic.PATCH_AFTER_FAILURES && !patched

    val effect: GlitchEffect?
        get() =
            when (val current = KernelPanic.phases[phase]) {
                is KernelPhase.Home -> current.effect?.takeIf { it.fairOn(current.district) }
                KernelPhase.Core -> null
            }
}

class KernelPanic<P : Timed>(
    private val rules: Rules<P>,
    private val plans: Map<District, DistrictPlan>,
) {
    fun start(
        seed: Long,
        replay: Boolean,
        nowMillis: Long,
    ): KernelRun<P> =
        phaseStart(
            seed = seed,
            replay = replay,
            phase = 0,
            attempt = 0,
            failures = 0,
            patched = false,
            lives = STARTING_LIVES,
            phaseLives = STARTING_LIVES,
            nowMillis = nowMillis,
        )

    fun startAt(
        seed: Long,
        phase: Int,
        nowMillis: Long,
        replay: Boolean = false,
        patched: Boolean = false,
    ): KernelRun<P> =
        phaseStart(
            seed = seed,
            replay = replay,
            phase = phase,
            attempt = 0,
            failures = 0,
            patched = patched,
            lives = STARTING_LIVES,
            phaseLives = STARTING_LIVES,
            nowMillis = nowMillis,
        )

    fun retry(
        run: KernelRun<P>,
        nowMillis: Long,
        patch: Boolean = false,
    ): KernelRun<P> =
        phaseStart(
            seed = run.seed,
            replay = run.replay,
            phase = run.phase,
            attempt = run.attempt + 1,
            failures = run.failures,
            patched = run.patched || patch,
            lives = maxOf(MIN_RETRY_LIVES, run.phaseLives),
            phaseLives = run.phaseLives,
            nowMillis = nowMillis,
        )

    private fun phaseStart(
        seed: Long,
        replay: Boolean,
        phase: Int,
        attempt: Int,
        failures: Int,
        patched: Boolean,
        lives: Int,
        phaseLives: Int,
        nowMillis: Long,
    ): KernelRun<P> {
        val random = Random(seed + phase * PHASE_SEED + attempt)
        val games =
            when (val current = phases[phase]) {
                is KernelPhase.Home -> {
                    plans
                        .getValue(current.district)
                        .pool
                        .shuffled(random)
                        .take(GAMES_PER_PHASE)
                }

                KernelPhase.Core -> {
                    coreGames(random)
                }
            }
        return KernelRun(
            seed = seed,
            replay = replay,
            phase = phase,
            attempt = attempt,
            failures = failures,
            patched = patched,
            lives = lives,
            phaseLives = phaseLives,
            games = games,
            played = 0,
            finaleTries = 0,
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
                        run.copy(
                            failures = run.failures + 1,
                            beat = KernelBeat.GameOver(nowMillis),
                        )
                    }

                    run.played < run.games.size -> {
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
    ): KernelRun<P> =
        phaseStart(
            seed = run.seed,
            replay = run.replay,
            phase = run.phase + 1,
            attempt = 0,
            failures = 0,
            patched = false,
            lives = run.lives,
            phaseLives = run.lives,
            nowMillis = nowMillis,
        )

    private fun startPlay(
        run: KernelRun<P>,
        nowMillis: Long,
    ): KernelBeat.Play<P> {
        val id = run.games[run.played]
        val roundSeed =
            Random(
                run.seed +
                    run.phase * PHASE_SEED +
                    run.attempt * ATTEMPT_SEED +
                    run.played +
                    run.finaleTries * FINALE_SEED,
            ).nextLong()
        return KernelBeat.Play(nowMillis, id, rules.start(id, roundSeed, run.tempo, run.level))
    }

    private fun play(
        run: KernelRun<P>,
        beat: KernelBeat.Play<P>,
        nowMillis: Long,
    ): KernelRun<P> {
        val play = rules.tick(beat.play, nowMillis - beat.startedAtMillis)
        val outcome = rules.outcome(play) ?: return run.copy(beat = beat.copy(play = play))
        val lostFinale = run.isFinale && outcome == Outcome.Lost
        return run.copy(
            lives = if (outcome == Outcome.Lost) run.lives - 1 else run.lives,
            played = if (lostFinale) run.played else run.played + 1,
            finaleTries = if (lostFinale) run.finaleTries + 1 else run.finaleTries,
            beat = KernelBeat.Result(nowMillis, beat.id, play, outcome),
        )
    }

    private fun coreGames(random: Random): List<MicrogameId> {
        val districts = District.entries.shuffled(random)
        val picks = districts.map { plans.getValue(it).pool.random(random) }
        val finale = District.entries.map { plans.getValue(it).boss }.random(random)
        return picks + finale
    }

    private fun reaction(outcome: Outcome): Reaction = if (outcome == Outcome.Won) Reaction.Happy else Reaction.Panicked

    companion object {
        const val STARTING_LIVES = 4
        const val MIN_RETRY_LIVES = 2
        const val PATCH_AFTER_FAILURES = 3
        const val GAMES_PER_PHASE = 3
        const val FIRST_L2_PHASE = 1
        const val RESULT_MILLIS = 500L
        const val BETWEEN_MILLIS = 1_800L
        const val READY_MILLIS = 2_000L
        const val BREAK_MILLIS = 3_000L
        private const val PHASE_SEED = 7_919L
        private const val ATTEMPT_SEED = 104_729L
        private const val FINALE_SEED = 1_000_003L

        val phases =
            listOf(
                KernelPhase.Home(District.SiliconStreet, null),
                KernelPhase.Home(District.OsDiner, GlitchEffect.UpsideDown),
                KernelPhase.Home(District.NetworkDocks, GlitchEffect.ColourSwap),
                KernelPhase.Home(District.MemoryLane, GlitchEffect.FakeButtons),
                KernelPhase.Home(District.CodeLibrary, GlitchEffect.Junk),
                KernelPhase.Core,
            )

        fun breakMillis(phase: Int): Long = if (phase == 0) READY_MILLIS else BREAK_MILLIS
    }
}
