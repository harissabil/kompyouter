package id.harissabil.kompyouter.core.microgames.os

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.ActionBudget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class CoreJuggleTest {
    private val slowest = Tempo.forCleared(0)
    private val fastest = Tempo.forCleared(16)

    private data class Played(
        val round: CoreJuggleRound,
        val actions: Int,
    )

    private fun play(
        round: CoreJuggleRound,
        serve: Boolean,
    ): Played {
        var current = round
        var now = 0L
        var actions = 0
        while (CoreJuggle.outcome(current) == null) {
            now += 50
            current = CoreJuggle.tick(current, now)
            val seat = current.kitchen.hungriestSeat(now)
            if (serve && seat != null && CoreJuggle.outcome(current) == null) {
                current = CoreJuggle.handle(current, Gesture.Tap(seat))
                actions += 1
            }
        }
        return Played(current, actions)
    }

    @Test
    fun servingTheHungriestFirstKeepsEveryoneFedWithinTheActionBudget() {
        listOf(slowest, fastest).forEach { tempo ->
            Level.entries.forEach { level ->
                (0L until 10L).forEach { seed ->
                    val played = play(CoreJuggle.start(seed, tempo, level), serve = true)
                    assertEquals(Outcome.Won, CoreJuggle.outcome(played.round), "$level $seed")
                    ActionBudget.checkMicrogame(played.actions, "Core Juggle $level")
                }
            }
        }
    }

    @Test
    fun aCustomerNobodyServesStormsOff() {
        assertEquals(
            Outcome.Lost,
            CoreJuggle.outcome(play(CoreJuggle.start(3, slowest, Level.One), serve = false).round),
        )
    }

    @Test
    fun tappingACustomerCooksTheirDishAndBusyStovesRefuse() {
        var round = CoreJuggle.start(3, slowest, Level.One)
        round = CoreJuggle.tick(round, 1_000)
        assertEquals(3, round.kitchen.waiting.size)
        repeat(2) {
            round =
                CoreJuggle.handle(
                    round,
                    Gesture.Tap(
                        round.kitchen.layout.seats[
                            round.kitchen.waiting
                                .first()
                                .seat,
                        ],
                    ),
                )
        }
        assertEquals(2, round.kitchen.served.size)
        val refused =
            CoreJuggle.handle(
                round,
                Gesture.Tap(
                    round.kitchen.layout.seats[
                        round.kitchen.waiting
                            .first()
                            .seat,
                    ],
                ),
            )
        assertEquals(1, refused.kitchen.waiting.size)
        assertNotNull(refused.kitchen.refusedAt)
    }

    @Test
    fun levelsSetStovesCustomersAndDishSizes() {
        val shapes =
            Level.entries.map { level ->
                val round = CoreJuggle.start(5, slowest, level)
                val customers = round.kitchen.arriving + round.kitchen.waiting.map { it.customer }
                Triple(round.kitchen.layout.stoves.size, customers.size, customers.any { it.dish == Dish.Big })
            }
        assertEquals(listOf(Triple(2, 3, false), Triple(3, 4, false), Triple(3, 4, true)), shapes)
        assertEquals(4_000, CoreJuggle.start(5, slowest, Level.One).kitchen.hungerMillis)
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(CoreJuggle.start(9, slowest, Level.Three), CoreJuggle.start(9, slowest, Level.Three))
        assertTrue((0L until 10L).map { CoreJuggle.start(it, slowest, Level.Three) }.toSet().size > 1)
        assertNotEquals(CoreJuggle.start(9, slowest, Level.Three), CoreJuggle.start(12, slowest, Level.Three))
    }
}
