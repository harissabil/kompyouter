package id.harissabil.kompyouter.core.microgames.os

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.ActionBudget
import kotlin.math.hypot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UntangleTest {
    private val slowest = Tempo.forCleared(0)

    private fun UntangleRound.tap(diner: Diner) = Untangle.handle(this, Gesture.Tap(diner.center))

    private fun UntangleRound.loopFrom(start: Int): Set<Int> {
        var at = start
        val seen = mutableListOf<Int>()
        while (at !in seen) {
            seen += at
            at = diners[at].waitsFor
        }
        return seen.drop(seen.indexOf(at)).toSet()
    }

    @Test
    fun releasingAnyoneInTheLoopWinsInOneAction() {
        Level.entries.forEach { level ->
            val round = Untangle.start(2, slowest, level)
            round.diners.filter { it.inLoop }.forEach { assertEquals(Outcome.Won, Untangle.outcome(round.tap(it))) }
            ActionBudget.checkMicrogame(1, level, "Untangle")
        }
    }

    @Test
    fun releasingAChainDinerOrWaitingLoses() {
        Level.entries.forEach { level ->
            val round = Untangle.start(2, slowest, level)
            round.diners.filter { !it.inLoop }.forEach { assertEquals(Outcome.Lost, Untangle.outcome(round.tap(it))) }
        }
        val round = Untangle.start(2, slowest, Level.One)
        assertEquals(Outcome.Lost, Untangle.outcome(Untangle.tick(round, slowest.microgameMillis)))
    }

    @Test
    fun theArrowsFormExactlyTheMarkedLoopAndEveryChainLeadsIntoIt() {
        Level.entries.forEach { level ->
            (0L until 20L).forEach { seed ->
                val round = Untangle.start(seed, slowest, level)
                val marked =
                    round.diners.indices
                        .filter { round.diners[it].inLoop }
                        .toSet()
                round.diners.indices.forEach { assertEquals(marked, round.loopFrom(it), "$level $seed") }
            }
        }
    }

    @Test
    fun noArrowPassesThroughAnotherDiner() {
        Level.entries.forEach { level ->
            (0L until 20L).forEach { seed ->
                val round = Untangle.start(seed, slowest, level)
                round.diners.forEach { from ->
                    val to = round.diners[from.waitsFor]
                    round.diners.filter { it != from && it != to }.forEach { other ->
                        val dx = to.center.x - from.center.x
                        val dy = to.center.y - from.center.y
                        val along =
                            (
                                ((other.center.x - from.center.x) * dx + (other.center.y - from.center.y) * dy) /
                                    (dx * dx + dy * dy)
                            ).coerceIn(0f, 1f)
                        val gap =
                            hypot(
                                from.center.x + dx * along - other.center.x,
                                from.center.y + dy * along - other.center.y,
                            )
                        assertTrue(
                            gap > Untangle.DINER_RADIUS * 1.5f,
                            "$level $seed: ${from.label} to ${to.label} crosses ${other.label}",
                        )
                    }
                }
            }
        }
    }

    @Test
    fun levelsSetLoopAndChainSizes() {
        val shapes =
            Level.entries.map { level ->
                Untangle.start(2, slowest, level).let { round ->
                    round.diners.count { it.inLoop } to
                        round.diners.count { !it.inLoop }
                }
            }
        assertEquals(listOf(2 to 1, 2 to 2, 3 to 2), shapes)
    }

    @Test
    fun everyDinerHasItsOwnLabelAndSeat() {
        Level.entries.forEach { level ->
            val round = Untangle.start(5, slowest, level)
            assertEquals(
                round.diners.size,
                round.diners
                    .map { it.label }
                    .toSet()
                    .size,
            )
            assertEquals(
                round.diners.size,
                round.diners
                    .map { it.center }
                    .toSet()
                    .size,
            )
        }
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(Untangle.start(9, slowest, Level.Three), Untangle.start(9, slowest, Level.Three))
        assertTrue((0L until 10L).map { Untangle.start(it, slowest, Level.Three) }.toSet().size > 1)
    }
}
