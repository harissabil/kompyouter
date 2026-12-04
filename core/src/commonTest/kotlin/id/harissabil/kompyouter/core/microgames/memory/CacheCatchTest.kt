package id.harissabil.kompyouter.core.microgames.memory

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

class CacheCatchTest {
    private val slowest = Tempo.forCleared(0)
    private val seeds = 0L until 40L

    private fun CacheCatchRound.tapItem(item: Int) = CacheCatch.handle(this, Gesture.Tap(itemCenter(item)))

    private fun CacheCatchRound.playOut(): CacheCatchRound =
        CacheCatch.tick(
            this,
            elapsedMillis + requests.size * requestMillis,
        )

    private fun CacheCatchRound.byDemand(): List<Int> =
        requests
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key }

    @Test
    fun keepingTheMostAskedItemsWinsWithinTheActionBudget() {
        Level.entries.forEach { level ->
            seeds.forEach { seed ->
                val round = CacheCatch.start(seed, slowest, level)
                val best = round.byDemand().take(round.slots)
                val filled = best.fold(round) { current, item -> current.tapItem(item) }
                assertNull(CacheCatch.outcome(filled))
                assertEquals(Outcome.Won, CacheCatch.outcome(filled.playOut()), "$level $seed")
                ActionBudget.checkMicrogame(best.size, level, "Cache Catch")
            }
        }
    }

    @Test
    fun keepingTheLeastAskedItemsLoses() {
        Level.entries.forEach { level ->
            val round = CacheCatch.start(4, slowest, level)
            val worst =
                round.items.indices
                    .sortedBy { item -> round.requests.count { it == item } }
                    .take(round.slots)
            val filled = worst.fold(round) { current, item -> current.tapItem(item) }
            assertEquals(Outcome.Lost, CacheCatch.outcome(filled.playOut()))
        }
        val idle = CacheCatch.start(4, slowest, Level.One)
        assertEquals(Outcome.Lost, CacheCatch.outcome(CacheCatch.tick(idle, idle.durationMillis)))
    }

    @Test
    fun tappingACachedItemGivesItsSlotBack() {
        val round = CacheCatch.start(2, slowest, Level.Two).tapItem(0)
        assertEquals(listOf(0), round.cached)
        assertEquals(emptyList(), CacheCatch.handle(round, Gesture.Tap(round.slotCenter(0))).cached)
    }

    @Test
    fun levelsSetSlotsItemsAndTheDecoy() {
        val shapes =
            Level.entries.map {
                CacheCatch.start(1, slowest, it).let { round ->
                    round.slots to round.items.size
                }
            }
        assertEquals(listOf(2 to 4, 3 to 5, 3 to 6), shapes)
        seeds.forEach { seed ->
            val round = CacheCatch.start(seed, slowest, Level.Three)
            val decoy = round.requests.first()
            assertEquals(1, round.requests.count { it == decoy })
            assertTrue(decoy !in round.byDemand().take(round.slots))
        }
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(CacheCatch.start(9, slowest, Level.Three), CacheCatch.start(9, slowest, Level.Three))
        assertNotEquals(CacheCatch.start(9, slowest, Level.Three), CacheCatch.start(12, slowest, Level.Three))
    }
}
