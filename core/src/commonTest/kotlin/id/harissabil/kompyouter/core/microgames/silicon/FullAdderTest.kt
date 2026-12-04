package id.harissabil.kompyouter.core.microgames.silicon

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.ActionBudget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FullAdderTest {
    private val slowest = Tempo.forCleared(0)

    private fun FullAdderRound.press(column: Int) =
        FullAdder.handle(this, Gesture.Tap(ScenePoint(columnX(column), FullAdder.ANSWER_Y)))

    private fun FullAdderRound.set(
        column: Int,
        bit: Boolean,
    ): FullAdderRound = generateSequence(press(column)) { it.press(column) }.first { it.answer[column] == bit }

    private fun FullAdderRound.solved(): FullAdderRound =
        (0 until bits).fold(this) { current, column -> current.set(column, bitOf(sum, column)) }

    @Test
    fun writingTheSumWins() {
        assertEquals(Outcome.Won, FullAdder.outcome(FullAdder.start(4, slowest, Level.One).solved()))
    }

    @Test
    fun aWrongBitDoesNotWin() {
        val round = FullAdder.start(4, slowest, Level.One)
        val wrong =
            (0 until round.bits).fold(round) { current, column ->
                current.set(column, round.bitOf(round.sum, column) != (column == 0))
            }
        assertNull(FullAdder.outcome(wrong))
    }

    @Test
    fun aCarryShowsOnceTheColumnBelowIsRight() {
        val round =
            FullAdderRound(
                top = 0b0110,
                bottom = 0b0011,
                bits = 4,
                answer =
                    List(4) {
                        null
                    },
                durationMillis = 1,
                elapsedMillis = 0,
            )
        assertFalse(round.carryInto(1))
        val low = round.set(3, true).set(2, false)
        assertTrue(low.carryInto(1))
        assertFalse(low.carryInto(2))
    }

    @Test
    fun everySumFitsAndCarriesAtLeastOnce() {
        Level.entries.forEach { level ->
            (0L until 30L).forEach { seed ->
                val round = FullAdder.start(seed, slowest, level)
                assertTrue(round.sum < 1 shl round.bits)
                assertTrue(round.top and round.bottom != 0)
            }
        }
    }

    @Test
    fun runningOutOfTimeLosesAndTheFuseShrinksWithTempo() {
        val round = FullAdder.start(4, slowest, Level.One)
        assertEquals(Outcome.Lost, FullAdder.outcome(FullAdder.tick(round, round.durationMillis)))
        assertEquals(24_000, round.durationMillis)
        assertEquals(15_000, FullAdder.start(4, Tempo.forCleared(16), Level.One).durationMillis)
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(FullAdder.start(9, slowest, Level.Three), FullAdder.start(9, slowest, Level.Three))
        assertNotEquals(FullAdder.start(9, slowest, Level.Three), FullAdder.start(12, slowest, Level.Three))
    }

    @Test
    fun perfectPlayWinsAtEveryBossTempoWithinTheBossActionBudget() {
        val bossTempos =
            (0..16 step Tempo.CLEARS_PER_SPEED_UP).map { Tempo.forEndlessBoss(Tempo.forEndless(it)) } + slowest
        bossTempos.distinct().forEach { tempo ->
            Level.entries.forEach { level ->
                (0L until 25L).forEach { seed ->
                    val round = FullAdder.start(seed, tempo, level)
                    var taps = 0
                    val solved =
                        (0 until round.bits).fold(round) { current, column ->
                            generateSequence(current) { it.press(column).also { taps += 1 } }
                                .drop(1)
                                .first {
                                    it.answer[column] == round.bitOf(round.sum, column) ||
                                        FullAdder.outcome(it) != null
                                }
                        }
                    val what = "Full Adder ${tempo.speed} $level seed $seed"
                    assertEquals(Outcome.Won, FullAdder.outcome(solved), what)
                    ActionBudget.checkBoss(taps, round.durationMillis, what)
                }
            }
        }
    }
}
