package id.harissabil.kompyouter.core.game

import id.harissabil.kompyouter.core.microgames.Microgames
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class StageTest {
    private data class Coin(
        val id: MicrogameId,
        val seed: Long,
        val tempo: Tempo,
        val outcome: Outcome?,
    )

    private object CoinRules : Rules<Coin> {
        override fun start(
            id: MicrogameId,
            seed: Long,
            tempo: Tempo,
            level: Level,
        ) = Coin(id, seed, tempo, outcome = null)

        override fun tick(
            play: Coin,
            elapsedMillis: Long,
        ) = play

        override fun handle(
            play: Coin,
            gesture: Gesture,
        ) = play.copy(outcome = if (gesture is Gesture.Tap) Outcome.Won else Outcome.Lost)

        override fun outcome(play: Coin) = play.outcome
    }

    private val plan =
        DistrictPlan(
            District.NetworkDocks,
            pool = listOf(MicrogameId.PacketRush, MicrogameId.Firewall, MicrogameId.LostPacket, MicrogameId.NameLookup),
            boss = MicrogameId.TrafficJam,
        )
    private val stage = Stage(Lineup.Home(plan), CoinRules)
    private val win = Gesture.Tap(ScenePoint(0f, 0f))
    private val lose = Gesture.Swipe(ScenePoint(0f, 0f), ScenePoint(1f, 0f))

    private fun Run<Coin>.toPlay(): Run<Coin> {
        var run = this
        repeat(3) {
            val beat = run.beat
            if (beat is Beat.Play) return run
            run = stage.tick(run, beat.startedAtMillis + Stage.BOSS_INTRO_MILLIS)
        }
        return run
    }

    private fun Run<Coin>.playRound(gesture: Gesture): Run<Coin> {
        val playing = toPlay()
        val start = playing.beat.startedAtMillis
        val finished = stage.tick(stage.handle(playing, gesture), start + 100)
        assertIs<Beat.Result<Coin>>(finished.beat)
        return stage.tick(finished, start + 100 + Stage.RESULT_MILLIS)
    }

    private fun Run<Coin>.playing(): Beat.Play<Coin> = toPlay().beat as Beat.Play<Coin>

    @Test
    fun runStartsWithFourLivesAndAReadyBeat() {
        val run = stage.start(seed = 1, mode = RunMode.Story, nowMillis = 0)
        assertEquals(4, run.lives)
        assertEquals(Beat.Between(0, Reaction.Ready, Announcement.None), run.beat)
        assertEquals(run, stage.tick(run, Stage.BETWEEN_MILLIS - 1))
    }

    @Test
    fun winningClearsAGameAndLosingCostsALife() {
        val won = stage.start(seed = 1, mode = RunMode.Story, nowMillis = 0).playRound(win)
        assertEquals(1, won.cleared)
        assertEquals(Reaction.Happy, (won.beat as Beat.Between).reaction)
        val lost = won.playRound(lose)
        assertEquals(3, lost.lives)
        assertEquals(Reaction.Panicked, (lost.beat as Beat.Between).reaction)
        assertEquals(2, lost.played.size)
        assertEquals(lost.played.take(1), lost.wins)
    }

    @Test
    fun microgamesComeFromThePoolAndNeverRepeatTwiceInARow() {
        var run = stage.start(seed = 5, mode = RunMode.Story, nowMillis = 0)
        repeat(11) { run = run.playRound(win) }
        assertTrue(run.played.all { it in plan.pool })
        run.played.zipWithNext { previous, next -> assertNotEquals(previous, next) }
        assertTrue(run.played.toSet().size > 1)
    }

    @Test
    fun fourthClearAnnouncesSpeedUpAndNextRoundIsFaster() {
        var run = stage.start(seed = 1, mode = RunMode.Story, nowMillis = 0)
        repeat(3) {
            run = run.playRound(win)
            assertEquals(Announcement.None, (run.beat as Beat.Between).announcement)
        }
        run = run.playRound(win)
        assertEquals(Announcement.SpeedUp, (run.beat as Beat.Between).announcement)
        assertEquals(
            2,
            run
                .playing()
                .play.tempo.step,
        )
    }

    @Test
    fun twelveClearsBringTheBossAndBeatingItClearsTheStage() {
        var run = stage.start(seed = 1, mode = RunMode.Story, nowMillis = 0)
        repeat(12) { run = run.playRound(win) }
        val between = run.beat as Beat.Between
        assertEquals(Announcement.Boss, between.announcement)
        val intro = stage.tick(run, between.startedAtMillis + between.durationMillis)
        assertIs<Beat.BossIntro>(intro.beat)
        val boss = intro.playing()
        assertTrue(boss.boss)
        assertEquals(MicrogameId.TrafficJam, boss.id)
        assertIs<Beat.StageClear>(run.playRound(win).beat)
    }

    @Test
    fun aStoryBossPlaysAtTheSlowestTempoWhateverTheRunsSpeed() {
        var run = stage.start(seed = 1, mode = RunMode.Story, nowMillis = 0)
        repeat(12) { run = run.playRound(win) }
        assertTrue(run.tempo.speed > 1f)
        val boss = run.playing()
        assertTrue(boss.boss)
        assertEquals(1f, boss.play.tempo.speed)
    }

    @Test
    fun losingToTheBossBringsItBackUntilLivesRunOut() {
        var run = stage.start(seed = 1, mode = RunMode.Story, nowMillis = 0)
        repeat(12) { run = run.playRound(win) }
        run = run.playRound(lose)
        assertEquals(Announcement.Boss, (run.beat as Beat.Between).announcement)
        repeat(3) { run = run.playRound(lose) }
        assertIs<Beat.GameOver>(run.beat)
        assertTrue(run.ended)
    }

    @Test
    fun endlessStartsAtOnePointTwoFiveAndNeverGoesAboveOnePointSevenFive() {
        var run = stage.start(seed = 1, mode = RunMode.Endless, nowMillis = 0)
        assertEquals(
            1.25f,
            run
                .playing()
                .play.tempo.speed,
        )
        repeat(40) {
            run = run.playRound(win)
            assertTrue(
                run
                    .playing()
                    .play.tempo.speed <= 1.75f,
            )
        }
        assertEquals(1.75f, run.tempo.speed)
    }

    @Test
    fun theEndlessBossReturnsAfterEveryTwelveWinsAndGivesBackALife() {
        var run = stage.start(seed = 1, mode = RunMode.Endless, nowMillis = 0)
        run = run.playRound(lose)
        repeat(12) { run = run.playRound(win) }
        assertEquals(Announcement.Boss, (run.beat as Beat.Between).announcement)
        val boss = run.playing()
        assertTrue(boss.boss)
        assertEquals(1.5f, boss.play.tempo.speed)
        run = run.playRound(win)
        assertEquals(4, run.lives)
        assertNotEquals(Announcement.Boss, (run.beat as Beat.Between).announcement)
        assertTrue(!run.ended)
        repeat(11) {
            run = run.playRound(win)
            assertFalse(run.playing().boss)
        }
        run = run.playRound(win)
        assertEquals(Announcement.Boss, (run.beat as Beat.Between).announcement)
        assertEquals(2, run.played.count { it == MicrogameId.TrafficJam } + 1)
    }

    @Test
    fun theEndlessBossNeverGivesMoreThanFourLives() {
        var run = stage.start(seed = 1, mode = RunMode.Endless, nowMillis = 0)
        repeat(13) { run = run.playRound(win) }
        assertEquals(4, run.lives)
    }

    @Test
    fun losingTheLastLifeEndsTheRunAndInputIsIgnored() {
        var run = stage.start(seed = 1, mode = RunMode.Story, nowMillis = 0)
        repeat(4) { run = run.playRound(lose) }
        assertEquals(0, run.lives)
        assertIs<Beat.GameOver>(run.beat)
        assertEquals(run, stage.handle(run, win))
    }

    @Test
    fun sameSeedGivesTheSameRunAndEachRoundSeedDiffers() {
        fun seeds(runSeed: Long): List<Pair<MicrogameId, Long>> {
            var run = stage.start(seed = runSeed, mode = RunMode.Story, nowMillis = 0)
            return List(5) {
                val play = run.playing()
                run = run.playRound(win)
                play.id to play.play.seed
            }
        }
        assertEquals(seeds(42), seeds(42))
        assertEquals(5, seeds(42).map { it.second }.toSet().size)
    }

    @Test
    fun startingAtTheBossCheckpointGoesStraightToTheBoss() {
        val run = stage.startAt(seed = 3, checkpoint = Checkpoint.Boss, nowMillis = 0)
        assertEquals(Stage.CLEARS_BEFORE_BOSS, run.cleared)
        assertEquals(4, run.lives)
        val boss = run.playing()
        assertTrue(boss.boss)
        assertEquals(MicrogameId.TrafficJam, boss.id)
    }

    @Test
    fun anArcadeRunRepeatsOneGameSpeedsUpEveryFourWinsAndNeverBringsTheBoss() {
        var run = stage.start(5, RunMode.Arcade(MicrogameId.Firewall), 0)
        val tempos = mutableListOf<Float>()
        repeat(24) {
            val playing = run.playing()
            assertEquals(MicrogameId.Firewall, playing.id)
            assertEquals(false, playing.boss)
            tempos += playing.play.tempo.speed
            run = run.playRound(win)
        }
        assertEquals(listOf(1f, 1.25f, 1.5f, 1.75f, 1.75f, 1.75f), tempos.chunked(4).map { it.first() })
        assertEquals(24, run.cleared)
        assertEquals(Stage.STARTING_LIVES, run.lives)
    }

    @Test
    fun anArcadeBossTileCapsAtOnePointFiveAndLivesNeverRefill() {
        var run = stage.start(5, RunMode.Arcade(MicrogameId.TrafficJam), 0)
        run = run.playRound(lose)
        repeat(16) { run = run.playRound(win) }
        assertEquals(
            1.5f,
            run
                .playing()
                .play.tempo.speed,
        )
        assertEquals(Stage.STARTING_LIVES - 1, run.lives)
        repeat(3) { run = run.playRound(lose) }
        assertIs<Beat.GameOver>(run.beat)
    }

    private val remix = Stage(Lineup.Remix, CoinRules)

    private fun Run<Coin>.remixPlaying(): Beat.Play<Coin> {
        var run = this
        repeat(3) {
            val beat = run.beat
            if (beat is Beat.Play) return beat
            run = remix.tick(run, beat.startedAtMillis + Stage.BOSS_INTRO_MILLIS)
        }
        return run.beat as Beat.Play<Coin>
    }

    private fun Run<Coin>.remixRound(gesture: Gesture): Run<Coin> {
        var run = this
        repeat(3) {
            val beat = run.beat
            if (beat is Beat.Play) return@repeat
            run = remix.tick(run, beat.startedAtMillis + Stage.BOSS_INTRO_MILLIS)
        }
        val start = run.beat.startedAtMillis
        val finished = remix.tick(remix.handle(run, gesture), start + 100)
        return remix.tick(finished, start + 100 + Stage.RESULT_MILLIS)
    }

    @Test
    fun aRemixRunMixesDistrictsAtEndlessPaceAndBringsARandomBossEveryTwelveWins() {
        var run = remix.start(3, RunMode.Remix, 0)
        val games = mutableListOf<Beat.Play<Coin>>()
        repeat(40) {
            games += run.remixPlaying()
            run = run.remixRound(win)
        }
        val districts =
            games.filterNot { it.boss }.map { game ->
                Microgames.plans.values
                    .first { game.id in it.pool }
                    .district
            }
        assertTrue(districts.toSet().size >= 4, "$districts")
        assertEquals(
            1.25f,
            games
                .first()
                .play.tempo.speed,
        )
        assertEquals(
            1.75f,
            games
                .last { !it.boss }
                .play.tempo.speed,
        )
        val bosses = games.filter { it.boss }
        assertTrue(bosses.isNotEmpty() && bosses.all { it.id in Microgames.bosses }, "${bosses.map { it.id }}")
        assertTrue(bosses.all { it.play.tempo.speed <= 1.5f })
        assertEquals(13, games.indexOfFirst { it.boss } + 1)
    }

    @Test
    fun aRemixBossWinGivesALifeBack() {
        var run = remix.start(3, RunMode.Remix, 0).remixRound(lose)
        repeat(12) { run = run.remixRound(win) }
        assertTrue(run.remixPlaying().boss)
        assertEquals(Stage.STARTING_LIVES - 1, run.lives)
        run = run.remixRound(win)
        assertEquals(Stage.STARTING_LIVES, run.lives)
    }

    @Test
    fun remixModifiersStartAtTheFifthGameComeEveryOtherGameAndAreAlwaysFair() {
        repeat(60) { seed ->
            var run = remix.start(seed.toLong(), RunMode.Remix, 0)
            repeat(30) { index ->
                val between = run.beat as? Beat.Between
                val playing = run.remixPlaying()
                assertEquals(between?.modifier, playing.effect, "seed $seed game ${index + 1}")
                val number = index + 1
                if (number < Stage.FIRST_MODIFIED_GAME || (number - Stage.FIRST_MODIFIED_GAME) % 2 != 0 ||
                    playing.boss
                ) {
                    assertEquals(null, playing.effect, "seed $seed game $number")
                }
                playing.effect?.let { assertTrue(it.fairOn(playing.id), "$it on ${playing.id}") }
                run = run.remixRound(if (index % 7 == 6) lose else win)
                if (run.ended) return@repeat
            }
        }
    }

    @Test
    fun aRemixRunUsesEveryModifier() {
        val used = mutableSetOf<GlitchEffect>()
        repeat(40) { seed ->
            var run = remix.start(seed.toLong(), RunMode.Remix, 0)
            repeat(12) {
                run.remixPlaying().effect?.let(used::add)
                run = run.remixRound(win)
            }
        }
        assertEquals(Stage.REMIX_EFFECTS.toSet(), used)
    }
}
