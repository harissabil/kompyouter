package id.harissabil.kompyouter.core.microgames.os

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.ActionBudget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LockItTest {
    private val slowest = Tempo.forCleared(0)
    private val tap = Gesture.Tap(LockIt.padlock)

    private fun LockItRound.tapAt(millis: Long) = LockIt.handle(LockIt.tick(this, millis), tap)

    @Test
    fun lockingWhenTheFirstThreadArrivesWins() {
        Level.entries.forEach { level ->
            val round = LockIt.start(4, slowest, level)
            assertEquals(Outcome.Won, LockIt.outcome(round.tapAt(round.firstArrives)))
            ActionBudget.checkMicrogame(1, "Lock It $level")
            assertEquals(Outcome.Won, LockIt.outcome(round.tapAt(round.secondArrives - 1)))
        }
    }

    @Test
    fun lockingTooEarlyOrTooLateLoses() {
        val round = LockIt.start(4, slowest, Level.Two)
        assertEquals(Outcome.Lost, LockIt.outcome(round.tapAt(round.firstArrives - LockIt.GRACE_MILLIS - 200)))
        assertNull(LockIt.outcome(LockIt.tick(round, round.secondArrives - 1)))
        assertEquals(Outcome.Lost, LockIt.outcome(LockIt.tick(round, round.secondArrives)))
    }

    @Test
    fun aTapAwayFromTheLockDoesNothing() {
        val round = LockIt.tick(LockIt.start(4, slowest, Level.One), 0)
        val inWindow = LockIt.tick(round, round.firstArrives)
        assertEquals(inWindow, LockIt.handle(inWindow, Gesture.Tap(ScenePoint(200f, 600f))))
        assertEquals(Outcome.Won, LockIt.outcome(LockIt.handle(inWindow, Gesture.Tap(ScenePoint(LockIt.BOX_X, 400f)))))
    }

    @Test
    fun theWindowOpensWhenTheFirstThreadArrivesAndClosesWithTheSecond() {
        val round = LockIt.start(4, slowest, Level.Two)
        assertEquals(false, LockIt.tick(round, round.firstArrives - LockIt.GRACE_MILLIS - 1).windowOpen)
        assertEquals(true, LockIt.tick(round, round.firstArrives).windowOpen)
        assertEquals(1f, LockIt.tick(round, round.firstArrives).windowLeft())
        assertEquals(false, LockIt.tick(round, round.secondArrives).windowOpen)
    }

    @Test
    fun threadsStopBesideTheBoxWhenTheyArrive() {
        val round = LockIt.start(4, slowest, Level.One)
        val arrived = LockIt.tick(round, round.secondArrives)
        assertEquals(LockIt.BOX_X - LockIt.STOP_OFFSET, arrived.threadX(Side.Left))
        assertEquals(LockIt.BOX_X + LockIt.STOP_OFFSET, arrived.threadX(Side.Right))
        assertTrue(round.threadX(Side.Left) < LockIt.BOX_X - LockIt.STOP_OFFSET)
    }

    @Test
    fun theWindowShrinksWithLevelAndStaysOpenAtTheFastestTempo() {
        val gaps =
            Level.entries.map {
                LockIt.start(4, slowest, it).let { round ->
                    round.secondArrives -
                        round.firstArrives
                }
            }
        assertEquals(gaps.sortedDescending(), gaps)
        val fastest = LockIt.start(4, Tempo.forCleared(16), Level.Three)
        assertTrue(fastest.secondArrives - fastest.firstArrives > LockIt.GRACE_MILLIS)
        assertTrue(fastest.secondArrives < fastest.durationMillis)
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(LockIt.start(9, slowest, Level.Three), LockIt.start(9, slowest, Level.Three))
        assertNotEquals(LockIt.start(9, slowest, Level.Three), LockIt.start(12, slowest, Level.Three))
    }
}
