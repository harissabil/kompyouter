package id.harissabil.kompyouter.core.microgames.memory

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.ActionBudget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class StackTowerTest {
    private val slowest = Tempo.forCleared(0)

    private fun StackTowerRound.tap(call: Int) = StackTower.handle(this, Gesture.Tap(calls[call].center))

    private fun StackTowerRound.names(order: List<Int>) = order.map { calls[it].name }

    @Test
    fun returningInTheRightOrderWinsWithinTheActionBudget() {
        Level.entries.forEach { level ->
            (0L until 20L).forEach { seed ->
                val round = StackTower.start(seed, slowest, level)
                val done = round.returnOrder.fold(round) { current, call -> current.tap(call) }
                assertEquals(Outcome.Won, StackTower.outcome(done), "$level $seed")
                ActionBudget.checkMicrogame(round.calls.size, level, "Stack Tower")
            }
        }
    }

    @Test
    fun theReturnOrderFollowsTheDesign() {
        val one = StackTower.start(1, slowest, Level.One)
        assertEquals(listOf(one.calls[2].name, one.calls[1].name, StackTower.MAIN_NAME), one.names(one.returnOrder))
        val two = StackTower.start(1, slowest, Level.Two)
        assertEquals(listOf(two.calls[1].name, two.calls[2].name, StackTower.MAIN_NAME), two.names(two.returnOrder))
        val three = StackTower.start(1, slowest, Level.Three)
        assertEquals(
            listOf(three.calls[3].name, three.calls[1].name, three.calls[2].name, StackTower.MAIN_NAME),
            three.names(three.returnOrder),
        )
    }

    @Test
    fun theStackShowsTheCallsStillWaiting() {
        val round = StackTower.start(1, slowest, Level.Three)
        assertEquals(listOf(0, 1, 3), round.stack)
        assertEquals(listOf(0, 1), round.tap(3).stack)
    }

    @Test
    fun tappingACallBeforeTheOneItWaitsOnLoses() {
        val round = StackTower.start(1, slowest, Level.Three)
        assertEquals(Outcome.Lost, StackTower.outcome(round.tap(1)))
        assertEquals(Outcome.Lost, StackTower.outcome(round.tap(StackTower.MAIN)))
        assertEquals(Outcome.Lost, StackTower.outcome(StackTower.tick(round, round.durationMillis)))
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(StackTower.start(9, slowest, Level.Three), StackTower.start(9, slowest, Level.Three))
        assertNotEquals(StackTower.start(9, slowest, Level.Three), StackTower.start(12, slowest, Level.Three))
    }
}
