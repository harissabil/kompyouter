package id.harissabil.kompyouter.core.microgames.os

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.game.Tempo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class DinnerRushTest {
    private val slowest = Tempo.forCleared(0)
    private val fastest = Tempo.forCleared(16)

    private fun play(
        round: DinnerRushRound,
        answerPhone: Boolean,
    ): DinnerRushRound {
        var current = round
        var now = 0L
        while (DinnerRush.outcome(current) == null) {
            now += 50
            current = DinnerRush.tick(current, now)
            current = current.copy(kitchen = current.kitchen.serveOldest(now))
            if (answerPhone &&
                current.rings.any { it.ringing(now) }
            ) {
                current =
                    DinnerRush.handle(current, Gesture.Tap(current.phone.center))
            }
            if (current.locks.any { it.open(now) }) {
                current =
                    DinnerRush.handle(current, Gesture.Tap(DinnerRush.lockPad))
            }
        }
        return current
    }

    @Test
    fun keepingUpWithOrdersCallsAndLocksSurvivesTheRush() {
        listOf(slowest, fastest).forEach { tempo ->
            Level.entries.forEach { level ->
                (0L until 6L).forEach { seed ->
                    assertEquals(
                        Outcome.Won,
                        DinnerRush.outcome(play(DinnerRush.start(seed, tempo, level), answerPhone = true)),
                        "$level $seed",
                    )
                }
            }
        }
    }

    @Test
    fun anUnansweredPhoneLoses() {
        assertEquals(
            Outcome.Lost,
            DinnerRush.outcome(play(DinnerRush.start(1, slowest, Level.One), answerPhone = false)),
        )
    }

    @Test
    fun aMissedLockLoses() {
        val round = DinnerRush.start(1, slowest, Level.One)
        val lock = round.locks.first()
        assertEquals(
            Outcome.Lost,
            DinnerRush.outcome(
                DinnerRush.tick(
                    round.copy(kitchen = round.kitchen.copy(orders = emptyList()), rings = emptyList()),
                    lock.closesAt,
                ),
            ),
        )
    }

    @Test
    fun tappingThePadlockAboveThePadLocksAndATapOutsideTheWindowDoesNot() {
        val start = DinnerRush.start(1, slowest, Level.One)
        val round = start.copy(kitchen = start.kitchen.copy(orders = emptyList()), rings = emptyList())
        val lock = round.locks.first()
        val padlock = ScenePoint(DinnerRush.lockPad.x, DinnerRush.lockPad.y - 80f)
        val early = DinnerRush.handle(DinnerRush.tick(round, lock.opensAt - 1), Gesture.Tap(padlock))
        assertEquals(null, early.locks.first().lockedAt)
        val open = DinnerRush.handle(DinnerRush.tick(round, lock.opensAt), Gesture.Tap(padlock))
        assertEquals(lock.opensAt, open.locks.first().lockedAt)
    }

    @Test
    fun ringsAndLocksScaleWithTempoAndNeverOverlap() {
        val counts =
            listOf(Tempo.forCleared(0), Tempo.forCleared(8), Tempo.forCleared(16)).map { tempo ->
                val round = DinnerRush.start(3, tempo, Level.Two)
                val spans =
                    round.rings.map { it.startsAt to it.endsAt } + round.locks.map { it.approachAt to it.closesAt }
                spans.sortedBy { it.first }.zipWithNext().forEach { (earlier, later) ->
                    assertTrue(earlier.second <= later.first)
                }
                assertTrue(spans.all { it.second < round.durationMillis })
                round.rings.size to round.locks.size
            }
        assertEquals(listOf(1 to 1, 2 to 2, 3 to 3), counts)
    }

    @Test
    fun theRushShortensWithTempo() {
        assertEquals(24_000, DinnerRush.start(1, slowest, Level.One).durationMillis)
        assertEquals(15_000, DinnerRush.start(1, fastest, Level.One).durationMillis)
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(DinnerRush.start(9, slowest, Level.Three), DinnerRush.start(9, slowest, Level.Three))
        assertNotEquals(DinnerRush.start(9, slowest, Level.Three), DinnerRush.start(12, slowest, Level.Three))
    }
}
