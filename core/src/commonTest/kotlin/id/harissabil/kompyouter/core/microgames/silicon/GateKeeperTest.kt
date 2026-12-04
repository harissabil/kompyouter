package id.harissabil.kompyouter.core.microgames.silicon

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GateKeeperTest {
    private val slowest = Tempo.forCleared(0)

    private fun GateKeeperRound.toggle(index: Int) = GateKeeper.handle(this, Gesture.Tap(inputCenter(index)))

    private fun GateKeeperRound.setTo(wanted: List<Boolean>): GateKeeperRound =
        wanted.indices.fold(this) { round, index ->
            if (round.inputs[index] ==
                wanted[index]
            ) {
                round
            } else {
                round.toggle(index)
            }
        }

    private fun allInputs(count: Int) = (0 until (1 shl count)).map { bits -> List(count) { bits and (1 shl it) != 0 } }

    @Test
    fun gatesFollowTheirTruthTables() {
        val a = Circuit.Input(0)
        val b = Circuit.Input(1)
        assertTrue(Circuit.Gate(Logic.And, a, b).value(listOf(true, true)))
        assertFalse(Circuit.Gate(Logic.And, a, b).value(listOf(true, false)))
        assertTrue(Circuit.Gate(Logic.Or, a, b).value(listOf(false, true)))
        assertFalse(Circuit.Gate(Logic.Or, a, b).value(listOf(false, false)))
        assertTrue(Circuit.Not(a).value(listOf(false)))
    }

    @Test
    fun lightingTheLampWins() {
        Level.entries.forEach { level ->
            (0L until 20L).forEach { seed ->
                val round = GateKeeper.start(seed, slowest, level)
                assertFalse(round.lit)
                assertNull(GateKeeper.outcome(round))
                val answer = allInputs(round.inputs.size).first { round.circuit.value(it) }
                assertEquals(Outcome.Won, GateKeeper.outcome(round.setTo(answer)))
            }
        }
    }

    @Test
    fun levelsGrowTheCircuit() {
        assertEquals(2, GateKeeper.start(1, slowest, Level.One).inputs.size)
        assertEquals(3, GateKeeper.start(1, slowest, Level.Two).inputs.size)
        val three = GateKeeper.start(1, slowest, Level.Three).circuit as Circuit.Gate
        assertEquals(Circuit.Not(Circuit.Input(2)), three.right)
    }

    @Test
    fun runningOutOfTimeLoses() {
        val round = GateKeeper.start(5, slowest, Level.One)
        assertEquals(Outcome.Lost, GateKeeper.outcome(GateKeeper.tick(round, slowest.microgameMillis)))
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(GateKeeper.start(9, slowest, Level.Three), GateKeeper.start(9, slowest, Level.Three))
        assertTrue((0L until 10L).map { GateKeeper.start(it, slowest, Level.Three) }.toSet().size > 1)
    }
}
