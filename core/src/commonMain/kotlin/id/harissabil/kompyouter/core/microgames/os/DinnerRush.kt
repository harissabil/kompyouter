package id.harissabil.kompyouter.core.microgames.os

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Microgame
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.game.Timed
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.random.Random

enum class RushEventKind { Phone, Thread }

sealed interface RushEvent {
    val kind: RushEventKind
    val earliestAt: Long

    data class Pending(
        override val kind: RushEventKind,
        override val earliestAt: Long,
    ) : RushEvent

    data class Running(
        override val kind: RushEventKind,
        override val earliestAt: Long,
        val startedAt: Long,
        val endsAt: Long,
    ) : RushEvent {
        fun left(nowMillis: Long): Float = ((endsAt - nowMillis).toFloat() / (endsAt - startedAt)).coerceIn(0f, 1f)

        fun handledAt(nowMillis: Long): Handled = Handled(kind, earliestAt, nowMillis)
    }

    data class Handled(
        override val kind: RushEventKind,
        override val earliestAt: Long,
        val handledAt: Long,
    ) : RushEvent
}

data class DinnerRushRound(
    val kitchen: Kitchen,
    val speed: Float,
    val events: List<RushEvent>,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed {
    val running: RushEvent.Running?
        get() = events.filterIsInstance<RushEvent.Running>().firstOrNull()

    fun missed(nowMillis: Long): Boolean = events.any { it is RushEvent.Running && nowMillis >= it.endsAt }
}

object DinnerRush : Microgame<DinnerRushRound> {
    val phone = ScenePoint(140f, 210f)
    val padlock = ScenePoint(1140f, 128f)
    const val THREAD_FROM_X = 820f
    const val THREAD_TO_X = 1050f
    private const val PHONE_RADIUS = 90f
    private const val PADLOCK_HALF = 70f
    private const val DURATION_MILLIS = 20_000L
    private const val LAST_ARRIVAL_MILLIS = 17_000f
    private const val RING_MILLIS = 2_000f
    private const val WALK_MILLIS = 2_600f
    private const val CALM_WAITING = 2
    private val seats = listOf(200f, 400f, 600f, 800f, 1000f).map { ScenePoint(it, Kitchen.SEAT_Y) }
    private val stoves = listOf(320f, 640f, 960f).map { ScenePoint(it, Kitchen.STOVE_Y) }

    override val id = MicrogameId.DinnerRush
    override val district = District.OsDiner

    fun customers(speed: Float): Int = 9 + ((speed - 1f) * 3f).roundToInt()

    private fun eventsEach(speed: Float): Int = if (speed < 1.5f) 1 else 2

    private fun spanMillis(
        kind: RushEventKind,
        speed: Float,
    ): Long =
        when (kind) {
            RushEventKind.Phone -> (RING_MILLIS / speed).roundToLong()
            RushEventKind.Thread -> (WALK_MILLIS / speed).roundToLong()
        }

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): DinnerRushRound {
        val random = Random(seed)
        val speed = tempo.speed

        fun scaled(millis: Float) = (millis / speed).roundToLong()
        val count = customers(speed)
        val gap = LAST_ARRIVAL_MILLIS / (count - 1)
        val customers =
            List(count) { id ->
                val jitter = if (id == 0) 0 else random.nextInt(-250, 251)
                Customer(id, (id * gap + jitter).roundToLong().coerceAtLeast(0), Dish.Small)
            }
        val slots = eventsEach(speed) * 2
        val events =
            List(slots) { index ->
                val kind = if (index % 2 == 0) RushEventKind.Phone else RushEventKind.Thread
                RushEvent.Pending(kind, DURATION_MILLIS * (index + 1) / (slots + 1))
            }
        val kitchen =
            Kitchen(
                layout = KitchenLayout(seats, stoves),
                hungerMillis = scaled(CoreJuggle.HUNGER_MILLIS),
                smallCookMillis = scaled(CoreJuggle.SMALL_COOK_MILLIS),
                bigCookMillis = scaled(CoreJuggle.BIG_COOK_MILLIS),
                arriving = customers,
                waiting = emptyList(),
                served = emptyList(),
                refusedAt = null,
            )
        val fair = kitchen.fairlySpaced(scaled(CoreJuggle.FAIR_MARGIN_MILLIS))
        return DinnerRushRound(fair.seatArrivals(0), speed, events, DURATION_MILLIS, 0)
    }

    override fun tick(
        round: DinnerRushRound,
        elapsedMillis: Long,
    ): DinnerRushRound {
        val kitchen = round.kitchen.seatArrivals(elapsedMillis)
        val calm = round.running == null && kitchen.waiting.size < CALM_WAITING
        val next = round.events.firstOrNull { it is RushEvent.Pending && it.earliestAt <= elapsedMillis }
        val fits = next != null && elapsedMillis + spanMillis(next.kind, round.speed) < round.durationMillis
        val events =
            if (calm && next != null && fits) {
                round.events.map {
                    if (it == next) {
                        RushEvent.Running(
                            it.kind,
                            it.earliestAt,
                            elapsedMillis,
                            elapsedMillis + spanMillis(it.kind, round.speed),
                        )
                    } else {
                        it
                    }
                }
            } else {
                round.events
            }
        return round.copy(kitchen = kitchen, events = events, elapsedMillis = elapsedMillis)
    }

    override fun handle(
        round: DinnerRushRound,
        gesture: Gesture,
    ): DinnerRushRound {
        if (gesture !is Gesture.Tap || outcome(round) != null) return round
        val now = round.elapsedMillis
        val answered =
            round.running?.takeIf {
                when (it.kind) {
                    RushEventKind.Phone -> {
                        hypot(gesture.at.x - phone.x, gesture.at.y - phone.y) < PHONE_RADIUS
                    }

                    RushEventKind.Thread -> {
                        abs(gesture.at.x - padlock.x) < PADLOCK_HALF &&
                            abs(gesture.at.y - padlock.y) < PADLOCK_HALF
                    }
                }
            }
        if (answered != null) {
            return round.copy(events = round.events.map { if (it == answered) answered.handledAt(now) else it })
        }
        return round.copy(kitchen = round.kitchen.tap(gesture.at, now))
    }

    override fun outcome(round: DinnerRushRound): Outcome? {
        val now = round.elapsedMillis
        return when {
            round.kitchen.stormedOff(now) -> Outcome.Lost
            round.missed(now) -> Outcome.Lost
            now >= round.durationMillis -> Outcome.Won
            round.kitchen.emptied(now) && round.events.all { it is RushEvent.Handled } -> Outcome.Won
            else -> null
        }
    }
}
