package id.harissabil.kompyouter.core.microgames.silicon

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.ActionBudget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BitFlipTest {
    private val slowest = Tempo.forCleared(0)

    private fun BitFlipRound.flip(index: Int) = BitFlip.handle(this, Gesture.Tap(switchCenter(index)))

    private fun BitFlipRound.solve(): BitFlipRound =
        generateSequence(this) { round ->
            round.hint?.let {
                round.flip(it)
            }
        }.last()

    @Test
    fun flippingTheRightSwitchesWins() {
        Level.entries.forEach { level ->
            val round = BitFlip.start(3, slowest, level)
            assertNull(BitFlip.outcome(round))
            val solved = round.solve()
            assertEquals(round.target, solved.total)
            assertEquals(Outcome.Won, BitFlip.outcome(solved))
        }
    }

    @Test
    fun everyRoundFitsTheActionBudget() {
        Level.entries.forEach { level ->
            (0L until 50L).forEach { seed ->
                val round = BitFlip.start(seed, slowest, level)
                ActionBudget.checkMicrogame(
                    generateSequence(round) { current ->
                        current.hint?.let {
                            current.flip(it)
                        }
                    }.count() - 1,
                    level,
                    "Bit Flip",
                )
            }
        }
    }

    @Test
    fun switchesAreWeightedAsBinary() {
        val round = BitFlip.start(3, slowest, Level.One)
        assertEquals(listOf(8, 4, 2, 1), round.weights)
        assertEquals(10, round.flip(0).flip(2).total)
        assertEquals(6, BitFlip.start(3, slowest, Level.Three).switches.size)
    }

    @Test
    fun runningOutOfTimeLoses() {
        val round = BitFlip.start(3, slowest, Level.Two)
        assertEquals(Outcome.Lost, BitFlip.outcome(BitFlip.tick(round, slowest.microgameMillis)))
    }

    @Test
    fun theGuidedRoundNeverLosesAndHintsEachSwitch() {
        val guided = BitFlip.tick(BitFlip.guided(), 600_000)
        assertNull(BitFlip.outcome(guided))
        assertEquals(1, guided.hint)
        val solved = guided.solve()
        assertEquals(Outcome.Won, BitFlip.outcome(solved))
        assertNull(solved.hint)
    }

    @Test
    fun theTargetIsNeverWhereTheSwitchesStart() {
        (0L until 50L).forEach { seed ->
            Level.entries.forEach { level ->
                val round = BitFlip.start(seed, slowest, level)
                assertTrue(round.total != round.target)
            }
        }
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(BitFlip.start(9, slowest, Level.Three), BitFlip.start(9, slowest, Level.Three))
        assertNotEquals(BitFlip.start(9, slowest, Level.Three), BitFlip.start(12, slowest, Level.Three))
    }
}
