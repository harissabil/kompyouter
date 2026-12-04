package id.harissabil.kompyouter.core.microgames.memory

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.ActionBudget
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SweepTest {
    private val slowest = Tempo.forCleared(0)
    private val seeds = 0L until 40L

    private fun SweepRound.tap(box: Int) = Sweep.handle(this, Gesture.Tap(heap.boxes[box].center))

    private fun SweepRound.hasCycle(): Boolean =
        heap.pointers.any { pointer -> heap.pointers.any { it.from == pointer.to && it.to == pointer.from } }

    @Test
    fun sweepingEveryGarbageBoxWinsWithinTheActionBudget() {
        Level.entries.forEach { level ->
            seeds.forEach { seed ->
                val round = Sweep.start(seed, slowest, level)
                val garbage = round.heap.garbage()
                val swept = garbage.fold(round) { current, box -> current.tap(box) }
                assertEquals(Outcome.Won, Sweep.outcome(swept), "$level $seed")
                ActionBudget.checkMicrogame(garbage.size, level, "Sweep")
                assertTrue(garbage.size <= 3)
            }
        }
    }

    @Test
    fun sweepingALiveBoxCrashesAndTimeRunningOutLoses() {
        val round = Sweep.start(3, slowest, Level.Two)
        val live = round.heap.reachable().first { it != Heap.ROOT }
        assertEquals(Outcome.Lost, Sweep.outcome(round.tap(live)))
        assertEquals(Outcome.Lost, Sweep.outcome(Sweep.tick(round, round.durationMillis)))
        assertNull(Sweep.outcome(round.tap(Heap.ROOT)))
    }

    @Test
    fun levelsAddLoneBoxesThenAChainThenACycle() {
        seeds.forEach { seed ->
            val one = Sweep.start(seed, slowest, Level.One)
            assertTrue(one.heap.garbage().all { box -> one.heap.pointers.none { it.to == box } }, "lone $seed")
            assertTrue(one.heap.garbage().size in 1..2)
            val two = Sweep.start(seed, slowest, Level.Two)
            assertTrue(two.heap.garbage().any { box -> two.heap.pointers.any { it.to == box } }, "chain $seed")
            assertTrue(!two.hasCycle())
            assertTrue(Sweep.start(seed, slowest, Level.Three).hasCycle(), "cycle $seed")
        }
    }

    @Test
    fun arrowsOnlyJoinNeighbouringColumnsAndNoTwoBoxesShareASeat() {
        Level.entries.forEach { level ->
            seeds.forEach { seed ->
                val heap = Sweep.start(seed, slowest, level).heap
                assertEquals(
                    heap.boxes.size,
                    heap.boxes
                        .map { it.center }
                        .toSet()
                        .size,
                )
                assertEquals(
                    heap.boxes.size,
                    heap.boxes
                        .map { it.name }
                        .toSet()
                        .size,
                )
                val columns = (heap.boxes.map { it.center.x }.toSet() - Sweep.root.x).sorted()
                heap.pointers.forEach { pointer ->
                    val from = columns.indexOf(heap.boxes[pointer.from].center.x)
                    val to = columns.indexOf(heap.boxes[pointer.to].center.x)
                    assertTrue(abs(to - from) == 1 || (pointer.from == Heap.ROOT && to == 0), "$level $seed $pointer")
                }
            }
        }
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(Sweep.start(9, slowest, Level.Three), Sweep.start(9, slowest, Level.Three))
        assertNotEquals(Sweep.start(9, slowest, Level.Three), Sweep.start(12, slowest, Level.Three))
    }
}
