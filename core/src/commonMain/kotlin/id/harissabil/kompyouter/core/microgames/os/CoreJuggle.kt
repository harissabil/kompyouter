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
import kotlin.math.roundToLong
import kotlin.random.Random

data class CoreJuggleRound(
    val kitchen: Kitchen,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed

object CoreJuggle : Microgame<CoreJuggleRound> {
    private val seats = listOf(260f, 520f, 780f, 1040f).map { ScenePoint(it, Kitchen.SEAT_Y) }
    private val twoStoves = listOf(480f, 800f).map { ScenePoint(it, Kitchen.STOVE_Y) }
    private val threeStoves = listOf(320f, 640f, 960f).map { ScenePoint(it, Kitchen.STOVE_Y) }
    private val arrivals = listOf(0f, 300f, 900f, 1_500f)
    const val HUNGER_MILLIS = 4_500f
    const val SMALL_COOK_MILLIS = 1_500f
    const val BIG_COOK_MILLIS = 2_500f
    const val FAIR_MARGIN_MILLIS = 2_000f

    override val id = MicrogameId.CoreJuggle
    override val district = District.OsDiner

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): CoreJuggleRound {
        val random = Random(seed)
        val speed = tempo.speed

        fun scaled(millis: Float) = (millis / speed).roundToLong()
        val (stoves, count) =
            when (level) {
                Level.One -> twoStoves to 3
                Level.Two, Level.Three -> threeStoves to 4
            }
        val dishes =
            when (level) {
                Level.One, Level.Two -> {
                    List(count) { Dish.Small }
                }

                Level.Three -> {
                    (
                        listOf(Dish.Big) +
                            List(count - 1) { if (random.nextBoolean()) Dish.Big else Dish.Small }
                    ).shuffled(random)
                }
            }
        val customers = arrivals.take(count).mapIndexed { id, at -> Customer(id, scaled(at), dishes[id]) }
        val kitchen =
            Kitchen(
                layout = KitchenLayout(seats.shuffled(random), stoves),
                hungerMillis = scaled(HUNGER_MILLIS),
                smallCookMillis = scaled(SMALL_COOK_MILLIS),
                bigCookMillis = scaled(BIG_COOK_MILLIS),
                arriving = customers,
                waiting = emptyList(),
                served = emptyList(),
                refusedAt = null,
            )
        val fair = kitchen.fairlySpaced(scaled(FAIR_MARGIN_MILLIS))
        return CoreJuggleRound(fair.seatArrivals(0), tempo.microgameMillis, 0)
    }

    override fun tick(
        round: CoreJuggleRound,
        elapsedMillis: Long,
    ): CoreJuggleRound = round.copy(kitchen = round.kitchen.seatArrivals(elapsedMillis), elapsedMillis = elapsedMillis)

    override fun handle(
        round: CoreJuggleRound,
        gesture: Gesture,
    ): CoreJuggleRound {
        if (gesture !is Gesture.Tap || outcome(round) != null) return round
        return round.copy(kitchen = round.kitchen.tap(gesture.at, round.elapsedMillis))
    }

    override fun outcome(round: CoreJuggleRound): Outcome? =
        when {
            round.kitchen.stormedOff(round.elapsedMillis) -> Outcome.Lost
            round.elapsedMillis >= round.durationMillis -> Outcome.Won
            round.kitchen.emptied(round.elapsedMillis) -> Outcome.Won
            else -> null
        }
}
