package id.harissabil.kompyouter.core.microgames.os

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.ActionBudget
import kotlin.math.roundToLong
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class DinnerRushTest {
    private val slowest = Tempo.forCleared(0)
    private val fastest = Tempo.forCleared(16)
    private val tempos = (0..16 step Tempo.CLEARS_PER_SPEED_UP).map(Tempo::forCleared)

    private data class Played(
        val round: DinnerRushRound,
        val actions: Int,
        val busiestWaitAtEventStart: Int,
    )

    private fun play(
        round: DinnerRushRound,
        answer: Boolean,
    ): Played {
        var current = round
        var now = 0L
        var actions = 0
        var busiest = 0
        while (DinnerRush.outcome(current) == null) {
            now += 50
            val before = current.running
            current = DinnerRush.tick(current, now)
            val running = current.running
            if (running != null && running != before) busiest = maxOf(busiest, current.kitchen.waiting.size)
            if (DinnerRush.outcome(current) != null) break
            val target =
                if (answer && running != null && now - running.startedAt >= 300) {
                    when (running.kind) {
                        RushEventKind.Phone -> DinnerRush.phone
                        RushEventKind.Thread -> DinnerRush.padlock
                    }
                } else {
                    current.kitchen.hungriestSeat(now)
                }
            if (target != null) {
                current = DinnerRush.handle(current, Gesture.Tap(target))
                actions += 1
            }
        }
        return Played(current, actions, busiest)
    }

    @Test
    fun perfectPlaySurvivesEveryTempoWithinTheBossActionBudget() {
        tempos.forEach { tempo ->
            (0L until 20L).forEach { seed ->
                val played = play(DinnerRush.start(seed, tempo, Level.Two), answer = true)
                assertEquals(Outcome.Won, DinnerRush.outcome(played.round), "${tempo.speed} $seed")
                assertTrue(played.round.events.all { it is RushEvent.Handled }, "every event happened, seed $seed")
            }
        }
        (0L until 20L).forEach { seed ->
            val played = play(DinnerRush.start(seed, slowest, Level.Two), answer = true)
            ActionBudget.checkBoss(played.actions, played.round.durationMillis, "Dinner Rush seed $seed")
        }
    }

    @Test
    fun withPerfectPlayAStoveIsFreeTwoSecondsBeforeAnyRingEmpties() {
        tempos.forEach { tempo ->
            (0L until 20L).forEach { seed ->
                val kitchen = play(DinnerRush.start(seed, tempo, Level.Two), answer = true).round.kitchen
                val margin = (CoreJuggle.FAIR_MARGIN_MILLIS / tempo.speed).roundToLong()
                kitchen.served.forEach { serving ->
                    val waited = serving.startedAt - serving.customer.arrivesAt
                    assertTrue(waited <= kitchen.hungerMillis - margin, "${tempo.speed} $seed waited $waited")
                }
            }
        }
    }

    @Test
    fun theRushEndsOnceEveryCustomerIsFedAndEveryEventIsHandled() {
        tempos.forEach { tempo ->
            (0L until 20L).forEach { seed ->
                val round = play(DinnerRush.start(seed, tempo, Level.Two), answer = true).round
                assertTrue(round.elapsedMillis < round.durationMillis, "${tempo.speed} $seed")
                assertTrue(round.kitchen.emptied(round.elapsedMillis))
            }
        }
    }

    @Test
    fun anEmptyKitchenKeepsGoingWhileAnEventIsStillToCome() {
        val round = DinnerRush.start(1, slowest, Level.Two)
        val empty = round.copy(kitchen = round.kitchen.copy(arriving = emptyList()))
        assertEquals(null, DinnerRush.outcome(DinnerRush.tick(empty, 100)))
    }

    @Test
    fun aPhoneOrLockNeverStartsWhileTwoCustomersAreWaiting() {
        (0L until 10L).forEach { seed ->
            assertTrue(play(DinnerRush.start(seed, slowest, Level.Two), answer = true).busiestWaitAtEventStart < 2)
        }
    }

    @Test
    fun anUnansweredPhoneOrAnUnlockedRegisterLoses() {
        val played = play(DinnerRush.start(1, slowest, Level.Two), answer = false)
        assertEquals(Outcome.Lost, DinnerRush.outcome(played.round))
        assertTrue(played.round.missed(played.round.elapsedMillis))
    }

    @Test
    fun countsFollowTheDesignAtEachTempo() {
        val slow = DinnerRush.start(1, slowest, Level.Two)
        assertEquals(20_000, slow.durationMillis)
        assertEquals(9, DinnerRush.customers(slowest.speed))
        assertEquals(listOf(RushEventKind.Phone, RushEventKind.Thread), slow.events.map { it.kind })
        assertEquals(12, DinnerRush.customers(fastest.speed))
        assertEquals(4, DinnerRush.start(1, fastest, Level.Two).events.size)
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(DinnerRush.start(9, slowest, Level.Two), DinnerRush.start(9, slowest, Level.Two))
        assertNotEquals(DinnerRush.start(9, slowest, Level.Two), DinnerRush.start(12, slowest, Level.Two))
    }

    @Test
    fun customersSpreadAcrossEverySeat() {
        val start = DinnerRush.start(5, slowest, Level.One).kitchen
        val empty = start.copy(arriving = start.waiting.map { it.customer } + start.arriving, waiting = emptyList())
        val seats = empty.layout.seats.size
        val together = empty.copy(arriving = empty.arriving.take(seats).map { it.copy(arrivesAt = 0) }).seatArrivals(0)
        assertEquals(
            empty.layout.seats.indices
                .toSet(),
            together.waiting.map { it.seat }.toSet(),
        )
        val oneAtATime =
            empty.arriving.take(3).map { customer ->
                empty
                    .copy(arriving = listOf(customer))
                    .seatArrivals(customer.arrivesAt)
                    .waiting
                    .single()
                    .seat
            }
        assertEquals(3, oneAtATime.toSet().size)
    }
}
