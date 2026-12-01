package id.harissabil.kompyouter.core.microgames.silicon

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.game.Tempo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FullAdderTest {
    private val slowest = Tempo.forCleared(0)
    private val middle = Tempo.forCleared(8)
    private val fastest = Tempo.forCleared(16)

    private fun FullAdderRound.flip(column: Int) =
        FullAdder.handle(this, Gesture.Tap(ScenePoint(columnX(column), FullAdder.SWITCH_Y)))

    private fun FullAdderRound.solveCurrent(): FullAdderRound =
        (0 until bits).fold(this) { round, column -> if (round.correct(column)) round else round.flip(column) }

    @Test
    fun flippingTheSwitchesToTheSumWins() {
        val round = FullAdder.start(4, slowest, Level.One)
        assertNull(FullAdder.outcome(round))
        val solved = round.solveCurrent()
        assertEquals(Outcome.Won, FullAdder.outcome(solved))
        assertTrue((0 until solved.bits).all { solved.correct(it) })
    }

    @Test
    fun atTheFastestTempoTwoSumsMustBeSolvedInARow() {
        val round = FullAdder.start(4, fastest, Level.One)
        assertEquals(2, round.sums.size)
        val first = round.solveCurrent()
        assertNull(FullAdder.outcome(first))
        assertEquals(1, first.solved)
        assertEquals(List(first.bits) { false }, first.switches)
        assertEquals(Outcome.Won, FullAdder.outcome(first.solveCurrent()))
    }

    @Test
    fun sizeAndCountGrowWithTempo() {
        val shapes =
            listOf(slowest, middle, fastest).map { tempo ->
                FullAdder.start(4, tempo, Level.One).let { it.bits to it.sums.size }
            }
        assertEquals(listOf(3 to 1, 4 to 1, 4 to 2), shapes)
    }

    @Test
    fun runningOutOfTimeLosesAndTheFuseShrinksWithTempo() {
        val round = FullAdder.start(4, slowest, Level.One)
        assertEquals(Outcome.Lost, FullAdder.outcome(FullAdder.tick(round, round.durationMillis)))
        assertEquals(24_000, round.durationMillis)
        assertEquals(15_000, FullAdder.start(4, fastest, Level.One).durationMillis)
    }

    @Test
    fun carryLampsFollowTheAdditionFromRightToLeft() {
        val round =
            FullAdderRound(
                sums = listOf(Addition(0b011, 0b011)),
                bits = 3,
                solved = 0,
                switches = List(3) { false },
                durationMillis = 1,
                elapsedMillis = 0,
            )
        assertTrue(round.carryOutOf(2))
        assertTrue(round.carryOutOf(1))
        assertFalse(round.carryOutOf(0))
        val ripple = round.copy(sums = listOf(Addition(0b001, 0b011)))
        assertTrue(ripple.carryOutOf(1))
    }

    @Test
    fun everySumFitsAndCarriesAtLeastOnce() {
        listOf(slowest, middle, fastest).forEach { tempo ->
            (0L until 30L).forEach { seed ->
                val round = FullAdder.start(seed, tempo, Level.One)
                round.sums.forEach { addition ->
                    assertTrue(addition.sum < 1 shl round.bits)
                    assertTrue(addition.top and addition.bottom != 0)
                }
            }
        }
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(FullAdder.start(9, fastest, Level.One), FullAdder.start(9, fastest, Level.One))
        assertNotEquals(FullAdder.start(9, fastest, Level.One), FullAdder.start(12, fastest, Level.One))
    }
}
