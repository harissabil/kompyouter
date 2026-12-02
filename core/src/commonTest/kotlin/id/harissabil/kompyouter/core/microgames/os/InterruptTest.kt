package id.harissabil.kompyouter.core.microgames.os

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.ActionBudget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class InterruptTest {
    private val slowest = Tempo.forCleared(0)

    private fun InterruptRound.answerAll(): InterruptRound =
        rings.sortedBy { it.startsAt }.fold(this) { round, ring ->
            Interrupt.handle(Interrupt.tick(round, ring.startsAt + 100), Gesture.Tap(round.spots[ring.spot].center))
        }

    @Test
    fun answeringEveryRingWins() {
        listOf(slowest, Tempo.forCleared(16)).forEach { tempo ->
            Level.entries.forEach { level ->
                val round = Interrupt.start(6, tempo, level)
                assertEquals(Outcome.Won, Interrupt.outcome(round.answerAll()), "$level")
                ActionBudget.checkMicrogame(round.rings.size, level, "Interrupt!")
            }
        }
    }

    @Test
    fun aRingThatRunsOutLoses() {
        val round = Interrupt.start(6, slowest, Level.One)
        val first = round.rings.minBy { it.startsAt }
        assertEquals(Outcome.Lost, Interrupt.outcome(Interrupt.tick(round, first.endsAt)))
    }

    @Test
    fun tappingASilentDeviceDoesNothing() {
        val round = Interrupt.tick(Interrupt.start(6, slowest, Level.Two), 10)
        assertEquals(round, Interrupt.handle(round, Gesture.Tap(round.spots[0].center)))
    }

    @Test
    fun aDeviceNeverRingsTwiceAtOnceAndEveryBellEndsBeforeTheFuse() {
        Level.entries.forEach { level ->
            (0L until 20L).forEach { seed ->
                val round = Interrupt.start(seed, slowest, level)
                round.rings.forEach { ring ->
                    assertTrue(
                        round.rings.none {
                            it != ring && it.spot == ring.spot && it.startsAt < ring.endsAt &&
                                ring.startsAt < it.endsAt
                        },
                    )
                    assertTrue(ring.endsAt < round.durationMillis)
                }
            }
        }
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(Interrupt.start(9, slowest, Level.Three), Interrupt.start(9, slowest, Level.Three))
        assertNotEquals(
            (0L until 10L).map { Interrupt.start(it, slowest, Level.Three) }.toSet().size,
            1,
        )
    }
}
