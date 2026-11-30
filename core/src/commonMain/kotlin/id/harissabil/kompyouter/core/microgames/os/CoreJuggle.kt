package id.harissabil.kompyouter.core.microgames.os

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Microgame
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.game.Timed
import kotlin.math.roundToLong
import kotlin.random.Random

data class CoreJuggleRound(
    val kitchen: Kitchen,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed

data class TicketPlan(
    val opening: Int,
    val everyMillis: Float,
    val lastArrivalMillis: Float,
    val dots: IntRange,
    val millisPerDot: Float,
)

fun scheduleTickets(
    plan: TicketPlan,
    random: Random,
    speed: Float,
): List<Order> {
    val arrivals =
        List(plan.opening) { 0f } +
            generateSequence(plan.everyMillis) { it + plan.everyMillis }.takeWhile { it <= plan.lastArrivalMillis }
    return arrivals.mapIndexed { id, at ->
        val dots = plan.dots.random(random)
        Order.Waiting(Ticket(id, dots, (at / speed).roundToLong(), (dots * plan.millisPerDot / speed).roundToLong()))
    }
}

object CoreJuggle : Microgame<CoreJuggleRound> {
    val twoCores = KitchenLayout(listOf(420f, 860f), 430f, 225f, 120f, 285f)
    val threeCores = KitchenLayout(listOf(300f, 640f, 980f), 430f, 225f, 120f, 285f)
    private const val STARVE_MILLIS = 3_200f

    override val id = MicrogameId.CoreJuggle
    override val district = District.OsDiner

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): CoreJuggleRound {
        val random = Random(seed)
        val (layout, plan) =
            when (level) {
                Level.One -> twoCores to TicketPlan(2, 1_300f, 5_600f, 2..2, 600f)
                Level.Two -> threeCores to TicketPlan(3, 1_000f, 5_800f, 2..2, 600f)
                Level.Three -> threeCores to TicketPlan(3, 950f, 5_800f, 1..3, 600f)
            }
        return CoreJuggleRound(
            kitchen =
                Kitchen(
                    layout,
                    (STARVE_MILLIS / tempo.speed).roundToLong(),
                    scheduleTickets(plan, random, tempo.speed),
                ),
            durationMillis = tempo.microgameMillis,
            elapsedMillis = 0,
        )
    }

    override fun tick(
        round: CoreJuggleRound,
        elapsedMillis: Long,
    ): CoreJuggleRound = round.copy(elapsedMillis = elapsedMillis)

    override fun handle(
        round: CoreJuggleRound,
        gesture: Gesture,
    ): CoreJuggleRound {
        if (gesture !is Gesture.Swipe || outcome(round) != null) return round
        return round.copy(kitchen = round.kitchen.drop(gesture.from, gesture.to, round.elapsedMillis))
    }

    override fun outcome(round: CoreJuggleRound): Outcome? =
        when {
            round.kitchen.starved(round.elapsedMillis) -> Outcome.Lost
            round.elapsedMillis >= round.durationMillis -> Outcome.Won
            else -> null
        }
}
