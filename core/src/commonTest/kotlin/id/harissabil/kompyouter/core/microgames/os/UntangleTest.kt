package id.harissabil.kompyouter.core.microgames.os

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class UntangleTest {
    private val slowest = Tempo.forCleared(0)

    private fun UntangleRound.tap(diner: Diner) = Untangle.handle(this, Gesture.Tap(diner.center))

    @Test
    fun releasingAnyoneInTheLoopWins() {
        Level.entries.forEach { level ->
            val round = Untangle.start(2, slowest, level)
            round.loop.forEach { assertEquals(Outcome.Won, Untangle.outcome(round.tap(it))) }
        }
    }

    @Test
    fun releasingTheDecoyOrWaitingLoses() {
        val round = Untangle.start(2, slowest, Level.Three)
        assertEquals(Outcome.Lost, Untangle.outcome(round.tap(round.diners.first { !it.inLoop })))
        assertEquals(Outcome.Lost, Untangle.outcome(Untangle.tick(round, slowest.microgameMillis)))
    }

    @Test
    fun levelsGrowTheLoopAndAddADecoy() {
        val shapes =
            Level.entries.map { level ->
                Untangle.start(2, slowest, level).let { round -> round.loop.size to round.diners.count { !it.inLoop } }
            }
        assertEquals(listOf(2 to 0, 2 to 1, 3 to 1), shapes)
    }

    @Test
    fun everyDinerHasItsOwnLabel() {
        Level.entries.forEach { level ->
            val round = Untangle.start(5, slowest, level)
            assertEquals(
                round.diners.size,
                round.diners
                    .map { it.label }
                    .toSet()
                    .size,
            )
        }
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(Untangle.start(9, slowest, Level.Three), Untangle.start(9, slowest, Level.Three))
        assertNotEquals(
            (0L until 10L).map { Untangle.start(it, slowest, Level.Three) }.toSet().size,
            1,
        )
    }
}
