package id.harissabil.kompyouter.core.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class StageTest {
    private data class CoinRound(
        val seed: Long,
        val tempo: Tempo,
        val level: Level,
        val outcome: Outcome?,
    )

    private object Coin : Microgame<CoinRound, Outcome> {
        override val id = MicrogameId.PacketRush
        override val district = District.NetworkDocks

        override fun start(
            seed: Long,
            tempo: Tempo,
            level: Level,
        ) = CoinRound(seed, tempo, level, outcome = null)

        override fun tick(
            round: CoinRound,
            elapsedMillis: Long,
        ) = round

        override fun handle(
            round: CoinRound,
            input: Outcome,
        ) = round.copy(outcome = input)

        override fun outcome(round: CoinRound) = round.outcome
    }

    private val stage = Stage(Coin)

    private fun Run<CoinRound>.playRound(outcome: Outcome): Run<CoinRound> {
        val between = beat as Beat.Between
        val playStart = between.startedAtMillis + between.durationMillis
        val playing = stage.tick(this, playStart)
        assertIs<Beat.Play<CoinRound>>(playing.beat)
        val finished = stage.tick(stage.handle(playing, outcome), playStart + 100)
        assertIs<Beat.Result<CoinRound>>(finished.beat)
        return stage.tick(finished, playStart + 100 + Stage.RESULT_MILLIS)
    }

    @Test
    fun runStartsWithFourLivesAndAReadyBeat() {
        val run = stage.start(seed = 1, nowMillis = 0)
        assertEquals(4, run.lives)
        assertEquals(Beat.Between(0, Reaction.Ready, speedUp = false), run.beat)
        assertEquals(run, stage.tick(run, Stage.BETWEEN_MILLIS - 1))
    }

    @Test
    fun winningClearsAGameAndMakesTheHostHappy() {
        val run = stage.start(seed = 1, nowMillis = 0).playRound(Outcome.Won)
        assertEquals(1, run.cleared)
        assertEquals(4, run.lives)
        assertEquals(Reaction.Happy, (run.beat as Beat.Between).reaction)
    }

    @Test
    fun losingCostsALifeAndMakesTheHostPanic() {
        val run = stage.start(seed = 1, nowMillis = 0).playRound(Outcome.Lost)
        assertEquals(0, run.cleared)
        assertEquals(3, run.lives)
        assertEquals(Reaction.Panicked, (run.beat as Beat.Between).reaction)
    }

    @Test
    fun fourthClearAnnouncesSpeedUpAndNextRoundIsFaster() {
        var run = stage.start(seed = 1, nowMillis = 0)
        repeat(3) {
            run = run.playRound(Outcome.Won)
            assertEquals(false, (run.beat as Beat.Between).speedUp)
        }
        run = run.playRound(Outcome.Won)
        val between = run.beat as Beat.Between
        assertTrue(between.speedUp)
        val next = stage.tick(run, between.startedAtMillis + Stage.SPEED_UP_MILLIS).beat as Beat.Play
        assertEquals(2, next.round.tempo.step)
    }

    @Test
    fun losingTheLastLifeEndsTheRun() {
        var run = stage.start(seed = 1, nowMillis = 0)
        repeat(3) { run = run.playRound(Outcome.Lost) }
        run = run.playRound(Outcome.Lost)
        assertEquals(0, run.lives)
        assertIs<Beat.GameOver>(run.beat)
        assertEquals(run, stage.handle(run, Outcome.Won))
    }

    @Test
    fun sameSeedGivesTheSameRoundSeedsAndEachRoundDiffers() {
        fun seeds(runSeed: Long): List<Long> {
            var run = stage.start(seed = runSeed, nowMillis = 0)
            return List(3) {
                val between = run.beat as Beat.Between
                val playing = stage.tick(run, between.startedAtMillis + between.durationMillis)
                val seed = (playing.beat as Beat.Play).round.seed
                run = run.playRound(Outcome.Won)
                seed
            }
        }
        assertEquals(seeds(42), seeds(42))
        assertEquals(3, seeds(42).toSet().size)
    }
}
