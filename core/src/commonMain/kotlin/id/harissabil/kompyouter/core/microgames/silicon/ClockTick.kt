package id.harissabil.kompyouter.core.microgames.silicon

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Microgame
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.game.Timed
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.random.Random

data class ClockTickRound(
    val arrivals: List<Long>,
    val travelMillis: Long,
    val hits: Int,
    val mistimed: Boolean,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed {
    fun pulseX(arrival: Long): Float =
        ClockTick.GATE_X -
            (arrival - elapsedMillis).toFloat() / travelMillis * (ClockTick.GATE_X - ClockTick.WIRE_START_X)

    val missed: Boolean
        get() = hits < arrivals.size && elapsedMillis > arrivals[hits] + ClockTick.WINDOW_MILLIS
}

object ClockTick : Microgame<ClockTickRound> {
    const val WIRE_START_X = 124f
    const val WIRE_END_X = 1156f
    const val GATE_X = 650f
    const val WIRE_Y = 470f
    const val PULSES = 3
    const val WINDOW_MILLIS = 160L
    private const val FIRST_ARRIVAL_MILLIS = 2_000f
    private const val TRAVEL_MILLIS = 1_400f

    override val id = MicrogameId.ClockTick
    override val district = District.SiliconStreet

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): ClockTickRound {
        val random = Random(seed)
        val gaps =
            List(PULSES - 1) {
                when (level) {
                    Level.One -> 1_500f
                    Level.Two -> 1_150f
                    Level.Three -> 800f + random.nextInt(701)
                }
            }
        val arrivals =
            gaps
                .runningFold(
                    FIRST_ARRIVAL_MILLIS,
                ) { at, gap -> at + gap }
                .map { (it / tempo.speed).roundToLong() }
        return ClockTickRound(
            arrivals = arrivals,
            travelMillis = (TRAVEL_MILLIS / tempo.speed).roundToLong(),
            hits = 0,
            mistimed = false,
            durationMillis = tempo.microgameMillis,
            elapsedMillis = 0,
        )
    }

    override fun tick(
        round: ClockTickRound,
        elapsedMillis: Long,
    ): ClockTickRound = round.copy(elapsedMillis = elapsedMillis)

    override fun handle(
        round: ClockTickRound,
        gesture: Gesture,
    ): ClockTickRound {
        if (gesture !is Gesture.Tap || outcome(round) != null) return round
        val onBeat = abs(round.elapsedMillis - round.arrivals[round.hits]) <= WINDOW_MILLIS
        return if (onBeat) round.copy(hits = round.hits + 1) else round.copy(mistimed = true)
    }

    override fun outcome(round: ClockTickRound): Outcome? =
        when {
            round.hits == PULSES -> Outcome.Won
            round.mistimed || round.missed -> Outcome.Lost
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
}
