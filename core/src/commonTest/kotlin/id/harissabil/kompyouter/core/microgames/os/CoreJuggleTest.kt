package id.harissabil.kompyouter.core.microgames.os

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.game.Tempo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class CoreJuggleTest {
    private val slowest = Tempo.forCleared(0)
    private val fastest = Tempo.forCleared(16)

    private fun play(
        round: CoreJuggleRound,
        serve: Boolean,
    ): CoreJuggleRound {
        var current = round
        var now = 0L
        while (CoreJuggle.outcome(current) == null) {
            now += 50
            current = CoreJuggle.tick(current, now)
            if (serve) current = current.copy(kitchen = current.kitchen.serveOldest(now))
        }
        return current
    }

    @Test
    fun servingTheOldestTicketKeepsEveryoneFedAtEveryLevelAndTempo() {
        listOf(slowest, fastest).forEach { tempo ->
            Level.entries.forEach { level ->
                (0L until 10L).forEach { seed ->
                    assertEquals(
                        Outcome.Won,
                        CoreJuggle.outcome(play(CoreJuggle.start(seed, tempo, level), serve = true)),
                        "$level $seed",
                    )
                }
            }
        }
    }

    @Test
    fun aTicketLeftOnTheRailStarves() {
        val round = play(CoreJuggle.start(3, slowest, Level.One), serve = false)
        assertEquals(Outcome.Lost, CoreJuggle.outcome(round))
    }

    @Test
    fun draggingATicketOntoAFreeStoveCooksItAndABusyStoveRefusesIt() {
        val round = CoreJuggle.start(3, slowest, Level.One)
        val layout = round.kitchen.layout
        val stove = ScenePoint(layout.stoveXs[0], layout.stoveY)
        val first = CoreJuggle.handle(round, Gesture.Swipe(layout.slot(0), stove))
        assertIs<Order.Cooking>(first.kitchen.orders.first { it.ticket.id == 0 })
        assertEquals(first, CoreJuggle.handle(first, Gesture.Swipe(layout.slot(0), stove)))
        assertNull(CoreJuggle.outcome(first))
    }

    @Test
    fun theTicketIsJudgedWhereItLandsNotWhereTheFingerIs() {
        val round = CoreJuggle.start(3, slowest, Level.One)
        val layout = round.kitchen.layout
        val grab = ScenePoint(layout.slot(0).x + 40f, layout.slot(0).y)
        val stove = layout.stoveXs[1]
        val finger = ScenePoint(stove + 40f + 130f, layout.stoveY)
        val dropped = CoreJuggle.handle(round, Gesture.Swipe(grab, finger))
        assertEquals(1, (dropped.kitchen.orders.first { it.ticket.id == 0 } as Order.Cooking).core)
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(CoreJuggle.start(9, slowest, Level.Three), CoreJuggle.start(9, slowest, Level.Three))
        assertNotEquals(CoreJuggle.start(9, slowest, Level.Three), CoreJuggle.start(12, slowest, Level.Three))
    }
}
