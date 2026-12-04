package id.harissabil.kompyouter.core.microgames.silicon

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.game.Tempo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ClockTickTest {
    private val slowest = Tempo.forCleared(0)
    private val tap = Gesture.Tap(ScenePoint(640f, 360f))

    private fun ClockTickRound.tapAt(millis: Long) = ClockTick.handle(ClockTick.tick(this, millis), tap)

    @Test
    fun threeTapsOnTheBeatWin() {
        Level.entries.forEach { level ->
            val round = ClockTick.start(2, slowest, level)
            val played = round.arrivals.fold(round) { current, arrival -> current.tapAt(arrival + 40) }
            assertEquals(Outcome.Won, ClockTick.outcome(played))
        }
    }

    @Test
    fun aTapOffTheBeatLoses() {
        val round = ClockTick.start(2, slowest, Level.One)
        assertEquals(Outcome.Lost, ClockTick.outcome(round.tapAt(round.arrivals[0] - 500)))
    }

    @Test
    fun aMissedPulseLoses() {
        val round = ClockTick.start(2, slowest, Level.One)
        val hit = round.tapAt(round.arrivals[0])
        assertNull(ClockTick.outcome(ClockTick.tick(hit, round.arrivals[1])))
        val late = ClockTick.tick(hit, round.arrivals[1] + ClockTick.WINDOW_MILLIS + 1)
        assertEquals(Outcome.Lost, ClockTick.outcome(late))
    }

    @Test
    fun thePulseReachesTheGateOnItsArrival() {
        val round = ClockTick.start(2, slowest, Level.One)
        assertEquals(ClockTick.GATE_X, ClockTick.tick(round, round.arrivals[0]).pulseX(round.arrivals[0]))
    }

    @Test
    fun everyPulseArrivesBeforeTheFuseBurnsOut() {
        listOf(Tempo.forCleared(0), Tempo.forCleared(16)).forEach { tempo ->
            Level.entries.forEach { level ->
                (0L until 20L).forEach { seed ->
                    val round = ClockTick.start(seed, tempo, level)
                    assertTrue(round.arrivals.last() + ClockTick.WINDOW_MILLIS < round.durationMillis)
                }
            }
        }
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(ClockTick.start(9, slowest, Level.Three), ClockTick.start(9, slowest, Level.Three))
        assertNotEquals(ClockTick.start(9, slowest, Level.Three), ClockTick.start(12, slowest, Level.Three))
    }
}
