package id.harissabil.kompyouter.core.game

import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.core.party.Party
import kotlin.random.Random

enum class Reaction { Ready, Happy, Panicked }

enum class Announcement { None, SpeedUp, Boss }

enum class GambleChoice { Safe, Glitchy }

data class GambleStreak(
    val choice: GambleChoice,
    val gamesLeft: Int,
)

sealed interface Beat<out P> {
    val startedAtMillis: Long

    data class Between(
        override val startedAtMillis: Long,
        val reaction: Reaction,
        val announcement: Announcement,
        val modifier: GlitchEffect? = null,
        val gambleChoice: GambleChoice? = null,
        val boss: MicrogameId? = null,
    ) : Beat<Nothing> {
        val durationMillis: Long
            get() =
                when {
                    boss != null -> Stage.REMIX_BOSS_MILLIS
                    modifier != null -> Stage.SPEED_UP_MILLIS
                    announcement == Announcement.None -> Stage.BETWEEN_MILLIS
                    else -> Stage.SPEED_UP_MILLIS
                }
    }

    data class Gamble(
        override val startedAtMillis: Long,
    ) : Beat<Nothing>

    data class BossIntro(
        override val startedAtMillis: Long,
        val boss: MicrogameId,
    ) : Beat<Nothing>

    data class Play<P>(
        override val startedAtMillis: Long,
        val id: MicrogameId,
        val play: P,
        val boss: Boolean,
        val effect: GlitchEffect? = null,
    ) : Beat<P>

    data class Result<P>(
        override val startedAtMillis: Long,
        val id: MicrogameId,
        val play: P,
        val outcome: Outcome,
        val boss: Boolean,
        val effect: GlitchEffect? = null,
    ) : Beat<P>

    data class StageClear(
        override val startedAtMillis: Long,
    ) : Beat<Nothing>

    data class GameOver(
        override val startedAtMillis: Long,
    ) : Beat<Nothing>
}

data class Run<P>(
    val seed: Long,
    val mode: RunMode,
    val lives: Int,
    val cleared: Int,
    val played: List<MicrogameId>,
    val wins: List<MicrogameId>,
    val beat: Beat<P>,
    val score: Int = 0,
    val combo: Int = 0,
    val longestCombo: Int = 0,
    val gamble: GambleStreak? = null,
) {
    val tempo: Tempo
        get() = tempoAt(cleared)

    val level: Level
        get() = Level.forCleared(cleared)

    val comboMultiplier: Int
        get() = Stage.comboMultiplier(combo)

    val glitchyActive: Boolean
        get() = gamble?.choice == GambleChoice.Glitchy

    fun tempoAt(cleared: Int): Tempo =
        when (mode) {
            RunMode.Story -> Tempo.forCleared(cleared)
            RunMode.Endless, RunMode.Remix -> Tempo.forEndless(cleared)
            is RunMode.Arcade -> Tempo.forArcade(cleared, boss = mode.game in Microgames.bosses)
        }

    fun bossDue(bosses: List<MicrogameId>): Boolean {
        if (mode is RunMode.Arcade) return false
        val bossWins = wins.count { it in bosses }
        return cleared - bossWins >= Stage.CLEARS_BEFORE_BOSS * (bossWins + 1)
    }

    val ended: Boolean
        get() = beat is Beat.StageClear || beat is Beat.GameOver
}

sealed interface Lineup {
    val pool: List<MicrogameId>
    val bosses: List<MicrogameId>

    data class Home(
        val plan: DistrictPlan,
    ) : Lineup {
        override val pool: List<MicrogameId>
            get() = plan.pool

        override val bosses: List<MicrogameId>
            get() = listOf(plan.boss)
    }

    data object Remix : Lineup {
        override val pool: List<MicrogameId> = Microgames.plans.values.flatMap { it.pool }
        override val bosses: List<MicrogameId> = Microgames.plans.values.map { it.boss }
    }
}

class Stage<P : Timed>(
    val lineup: Lineup,
    private val rules: Rules<P>,
) {
    fun start(
        seed: Long,
        mode: RunMode,
        nowMillis: Long,
    ): Run<P> =
        Run(
            seed = seed,
            mode = mode,
            lives = STARTING_LIVES,
            cleared = 0,
            played = emptyList(),
            wins = emptyList(),
            beat = Beat.Between(nowMillis, Reaction.Ready, Announcement.None),
        )

    fun startAt(
        seed: Long,
        checkpoint: Checkpoint,
        nowMillis: Long,
    ): Run<P> =
        when (checkpoint) {
            Checkpoint.Boss -> {
                start(seed, RunMode.Story, nowMillis).copy(
                    cleared = CLEARS_BEFORE_BOSS,
                    beat = Beat.Between(nowMillis, Reaction.Ready, Announcement.Boss),
                )
            }
        }

    fun chooseGamble(
        run: Run<P>,
        choice: GambleChoice,
        nowMillis: Long,
    ): Run<P> {
        if (run.beat !is Beat.Gamble) return run
        val updated = run.copy(gamble = GambleStreak(choice, GAMBLE_GAMES))
        return updated.copy(beat = between(updated, Outcome.Won, nowMillis, gambleChoice = choice))
    }

    fun tick(
        run: Run<P>,
        nowMillis: Long,
    ): Run<P> {
        val beat = run.beat
        val beatMillis = nowMillis - beat.startedAtMillis
        return when (beat) {
            is Beat.Between -> {
                when {
                    beatMillis < beat.durationMillis -> {
                        run
                    }

                    beat.boss != null -> {
                        run.copy(beat = startPlay(run, beat.boss, boss = true, nowMillis, effect = null))
                    }

                    beat.announcement == Announcement.Boss -> {
                        run.copy(beat = Beat.BossIntro(nowMillis, nextBoss(run)))
                    }

                    else -> {
                        run.copy(beat = startPlay(run, nextMicrogame(run), boss = false, nowMillis, beat.modifier))
                    }
                }
            }

            is Beat.Gamble -> {
                if (beatMillis < GAMBLE_MILLIS) run else chooseGamble(run, GambleChoice.Safe, nowMillis)
            }

            is Beat.BossIntro -> {
                if (beatMillis <
                    BOSS_INTRO_MILLIS
                ) {
                    run
                } else {
                    run.copy(beat = startPlay(run, beat.boss, boss = true, nowMillis, effect = null))
                }
            }

            is Beat.Play -> {
                play(run, beat, nowMillis)
            }

            is Beat.Result -> {
                when {
                    beatMillis < RESULT_MILLIS -> {
                        run
                    }

                    run.lives == 0 -> {
                        run.copy(beat = Beat.GameOver(nowMillis))
                    }

                    beat.boss && beat.outcome == Outcome.Won && run.mode == RunMode.Story -> {
                        run.copy(beat = Beat.StageClear(nowMillis))
                    }

                    run.mode == RunMode.Remix &&
                        beat.outcome == Outcome.Won &&
                        run.cleared > 0 &&
                        run.cleared % GAMBLE_EVERY_WINS == 0 -> {
                        run.copy(beat = Beat.Gamble(nowMillis))
                    }

                    else -> {
                        run.copy(beat = between(run, beat.outcome, nowMillis))
                    }
                }
            }

            is Beat.StageClear, is Beat.GameOver -> {
                run
            }
        }
    }

    fun handle(
        run: Run<P>,
        gesture: Gesture,
    ): Run<P> {
        val beat = run.beat
        return when (beat) {
            is Beat.Play -> {
                run.copy(beat = beat.copy(play = rules.handle(beat.play, gesture)))
            }

            is Beat.Between, is Beat.Gamble, is Beat.BossIntro,
            is Beat.Result, is Beat.StageClear, is Beat.GameOver,
            -> {
                run
            }
        }
    }

    private fun startPlay(
        run: Run<P>,
        id: MicrogameId,
        boss: Boolean,
        nowMillis: Long,
        effect: GlitchEffect?,
    ): Beat.Play<P> {
        val tempo =
            when {
                !boss && effect == GlitchEffect.DoubleTime -> Tempo.forDoubleTime(run.tempo)
                !boss -> run.tempo
                run.mode == RunMode.Story -> Tempo.Slowest
                else -> Tempo.forEndlessBoss(run.tempo)
            }
        return Beat.Play(nowMillis, id, rules.start(id, roundSeed(run), tempo, run.level), boss, effect)
    }

    private fun nextBoss(run: Run<P>): MicrogameId =
        lineup.bosses.singleOrNull() ?: lineup.bosses[Random(roundSeed(run) + BOSS_SEED).nextInt(lineup.bosses.size)]

    private fun modifier(run: Run<P>): GlitchEffect? {
        if (run.mode != RunMode.Remix) return null
        val streak = run.gamble
        if (streak?.choice == GambleChoice.Safe) return null
        val forced = streak?.choice == GambleChoice.Glitchy
        val gameNumber = run.played.size + 1
        if (!forced && (gameNumber < FIRST_MODIFIED_GAME || (gameNumber - FIRST_MODIFIED_GAME) % 2 != 0)) {
            return null
        }
        val fair = REMIX_EFFECTS.filter { it.fairOn(nextMicrogame(run)) }
        return fair.takeIf { it.isNotEmpty() }?.let { it[Random(roundSeed(run) + MODIFIER_SEED).nextInt(it.size)] }
    }

    private fun nextMicrogame(run: Run<P>): MicrogameId {
        val mode = run.mode
        if (mode is RunMode.Arcade) return mode.game
        val choices = lineup.pool.filter { it != run.played.lastOrNull() }
        return choices[Random(roundSeed(run)).nextInt(choices.size)]
    }

    private fun play(
        run: Run<P>,
        beat: Beat.Play<P>,
        nowMillis: Long,
    ): Run<P> {
        val play = rules.tick(beat.play, nowMillis - beat.startedAtMillis)
        val outcome = rules.outcome(play) ?: return run.copy(beat = beat.copy(play = play))
        val nextCombo = if (outcome == Outcome.Won) run.combo + 1 else 0
        val points =
            if (run.mode == RunMode.Remix && outcome == Outcome.Won) {
                val multiplier = comboMultiplier(nextCombo)
                if (beat.boss) {
                    BOSS_POINTS * multiplier
                } else {
                    val base = Party.score(Outcome.Won, play.durationMillis - play.elapsedMillis, play.durationMillis)
                    base * multiplier * if (run.glitchyActive) 2 else 1
                }
            } else {
                0
            }
        val nextGamble =
            if (beat.boss) {
                run.gamble
            } else {
                run.gamble?.let { streak ->
                    if (streak.gamesLeft <= 1) null else streak.copy(gamesLeft = streak.gamesLeft - 1)
                }
            }
        return run.copy(
            lives =
                when {
                    outcome == Outcome.Lost -> run.lives - 1
                    beat.boss -> minOf(run.lives + 1, STARTING_LIVES)
                    else -> run.lives
                },
            cleared = if (outcome == Outcome.Won) run.cleared + 1 else run.cleared,
            played = run.played + beat.id,
            wins = if (outcome == Outcome.Won) run.wins + beat.id else run.wins,
            score = run.score + points,
            combo = nextCombo,
            longestCombo = maxOf(run.longestCombo, nextCombo),
            gamble = nextGamble,
            beat = Beat.Result(nowMillis, beat.id, play, outcome, beat.boss, beat.effect),
        )
    }

    private fun between(
        run: Run<P>,
        outcome: Outcome,
        nowMillis: Long,
        gambleChoice: GambleChoice? = null,
    ): Beat.Between {
        val announcement =
            when {
                run.bossDue(lineup.bosses) -> Announcement.Boss
                outcome == Outcome.Won && run.tempo != run.tempoAt(run.cleared - 1) -> Announcement.SpeedUp
                else -> Announcement.None
            }
        val reaction = if (outcome == Outcome.Won) Reaction.Happy else Reaction.Panicked
        val boss = if (run.mode == RunMode.Remix && announcement == Announcement.Boss) nextBoss(run) else null
        val modifier = if (announcement == Announcement.Boss) null else modifier(run)
        return Beat.Between(nowMillis, reaction, announcement, modifier, gambleChoice, boss)
    }

    private fun roundSeed(run: Run<P>): Long = Random(run.seed + run.played.size).nextLong()

    companion object {
        const val STARTING_LIVES = 4
        const val CLEARS_BEFORE_BOSS = 12
        const val COMMAND_MILLIS = 600L
        const val RESULT_MILLIS = 500L
        const val BETWEEN_MILLIS = 1_800L
        const val SPEED_UP_MILLIS = 2_600L
        const val REMIX_BOSS_MILLIS = 2_200L
        const val BOSS_INTRO_MILLIS = 3_200L
        const val GAMBLE_MILLIS = 5_000L
        const val GAMBLE_EVERY_WINS = 10
        const val GAMBLE_GAMES = 3
        const val BOSS_POINTS = 1_000
        const val COMBO_X2_AT = 5
        const val COMBO_X3_AT = 10
        const val FIRST_MODIFIED_GAME = 5
        val REMIX_EFFECTS =
            listOf(
                GlitchEffect.Mirror,
                GlitchEffect.UpsideDown,
                GlitchEffect.Blink,
                GlitchEffect.DoubleTime,
            )
        private const val BOSS_SEED = 7_919L
        private const val MODIFIER_SEED = 104_729L

        fun comboMultiplier(combo: Int): Int =
            when {
                combo >= COMBO_X3_AT -> 3
                combo >= COMBO_X2_AT -> 2
                else -> 1
            }
    }
}
