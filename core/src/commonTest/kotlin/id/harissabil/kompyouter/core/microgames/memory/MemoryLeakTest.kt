package id.harissabil.kompyouter.core.microgames.memory

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.ActionBudget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class MemoryLeakTest {
    private val bossTempos =
        listOf(Tempo.Slowest, Tempo.forEndlessBoss(Tempo.forEndless(0)), Tempo.forEndlessBoss(Tempo.forEndless(16)))

    private data class Played(
        val round: MemoryLeakRound,
        val actions: Int,
        val cuts: Int,
        val spared: Int,
    )

    private fun play(
        round: MemoryLeakRound,
        sweep: Boolean,
    ): Played {
        var current = round
        var now = 0L
        var actions = 0
        var cuts = 0
        var spared = 0
        while (MemoryLeak.outcome(current) == null) {
            now += 50
            val before = current
            current = MemoryLeak.tick(current, now)
            if (current.lastErasure != before.lastErasure) {
                if (current.heap.garbage().size == before.heap.garbage().size) spared += 1 else cuts += 1
            }
            val garbage = current.heap.garbage().firstOrNull()
            if (sweep && garbage != null && MemoryLeak.outcome(current) == null) {
                current = MemoryLeak.handle(current, Gesture.Tap(current.heap.boxes[garbage].center))
                actions += 1
            }
        }
        return Played(current, actions, cuts, spared)
    }

    @Test
    fun sweepingEveryCutBoxSurvivesEveryBossTempoWithinTheActionBudget() {
        bossTempos.forEach { tempo ->
            (0L until 20L).forEach { seed ->
                val played = play(MemoryLeak.start(seed, tempo, Level.Two), sweep = true)
                assertEquals(Outcome.Won, MemoryLeak.outcome(played.round), "${tempo.speed} $seed")
                ActionBudget.checkBoss(played.actions, played.round.durationMillis, "Memory Leak ${tempo.speed} $seed")
            }
        }
    }

    @Test
    fun theEraserCutsSixArrowsAtOnePointZeroAndUpToNineFaster() {
        assertEquals(6, MemoryLeak.erases(Tempo.Slowest.speed))
        assertEquals(9, MemoryLeak.erases(bossTempos.last().speed))
        (0L until 20L).forEach { seed ->
            val slow = play(MemoryLeak.start(seed, Tempo.Slowest, Level.Two), sweep = true)
            assertEquals(6, slow.cuts, "slow $seed")
            assertEquals(0, slow.spared)
        }
        val fast = (0L until 20L).map { play(MemoryLeak.start(it, bossTempos.last(), Level.Two), sweep = true) }
        assertTrue(fast.all { it.cuts >= 6 })
        assertTrue(fast.any { it.spared > 0 }, "some cut boxes stay reachable another way")
    }

    @Test
    fun garbageLeftOnTheBoardOverflowsMemory() {
        val played = play(MemoryLeak.start(1, Tempo.Slowest, Level.Two), sweep = false)
        assertEquals(Outcome.Lost, MemoryLeak.outcome(played.round))
        assertTrue(played.round.overflowed)
    }

    @Test
    fun sweepingALiveBoxCrashes() {
        val round = MemoryLeak.start(1, Tempo.Slowest, Level.Two)
        val live = round.heap.reachable().first { it != Heap.ROOT }
        assertEquals(
            Outcome.Lost,
            MemoryLeak.outcome(MemoryLeak.handle(round, Gesture.Tap(round.heap.boxes[live].center))),
        )
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(MemoryLeak.start(9, Tempo.Slowest, Level.Two), MemoryLeak.start(9, Tempo.Slowest, Level.Two))
        assertNotEquals(MemoryLeak.start(9, Tempo.Slowest, Level.Two), MemoryLeak.start(12, Tempo.Slowest, Level.Two))
    }
}
