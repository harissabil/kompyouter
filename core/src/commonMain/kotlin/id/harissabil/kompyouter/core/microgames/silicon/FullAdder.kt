package id.harissabil.kompyouter.core.microgames.silicon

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
import kotlin.math.roundToLong
import kotlin.random.Random

data class Addition(
    val top: Int,
    val bottom: Int,
) {
    val sum: Int
        get() = top + bottom
}

data class FullAdderRound(
    val sums: List<Addition>,
    val bits: Int,
    val solved: Int,
    val switches: List<Boolean>,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed {
    val current: Addition
        get() = sums[solved.coerceAtMost(sums.lastIndex)]

    fun bitOf(
        number: Int,
        column: Int,
    ): Boolean = number and (1 shl (bits - 1 - column)) != 0

    fun correct(column: Int): Boolean = switches[column] == bitOf(current.sum, column)

    fun carryOutOf(column: Int): Boolean {
        val mask = (1 shl (bits - column)) - 1
        return (current.top and mask) + (current.bottom and mask) > mask
    }

    fun columnX(column: Int): Float = FullAdder.FIRST_COLUMN_X + column * FullAdder.COLUMN_STEP
}

object FullAdder : Microgame<FullAdderRound> {
    const val FIRST_COLUMN_X = 360f
    const val COLUMN_STEP = 140f
    const val TOP_Y = 250f
    const val BOTTOM_Y = 360f
    const val SWITCH_Y = 539f
    const val SWITCH_HALF_WIDTH = 56f
    const val SWITCH_HALF_HEIGHT = 80f
    private const val BASE_DURATION_MILLIS = 24_000f
    private const val DURATION_DROP_PER_SPEED = 9_000f

    override val id = MicrogameId.FullAdder
    override val district = District.SiliconStreet

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): FullAdderRound {
        val random = Random(seed)
        val bits = if (tempo.speed > 1f) 4 else 3
        val count = if (tempo.speed >= 1.75f) 2 else 1
        val limit = 1 shl bits
        val pairs =
            (1 until limit)
                .flatMap { top -> (1 until limit - top).map { Addition(top, it) } }
                .filter { it.top and it.bottom != 0 }
        return FullAdderRound(
            sums = pairs.shuffled(random).take(count),
            bits = bits,
            solved = 0,
            switches = List(bits) { false },
            durationMillis = (BASE_DURATION_MILLIS - (tempo.speed - 1f) * DURATION_DROP_PER_SPEED).roundToLong(),
            elapsedMillis = 0,
        )
    }

    override fun tick(
        round: FullAdderRound,
        elapsedMillis: Long,
    ): FullAdderRound = round.copy(elapsedMillis = elapsedMillis)

    override fun handle(
        round: FullAdderRound,
        gesture: Gesture,
    ): FullAdderRound {
        if (gesture !is Gesture.Tap || outcome(round) != null) return round
        val column = (0 until round.bits).firstOrNull { hits(round, it, gesture.at) } ?: return round
        val flipped = round.copy(switches = round.switches.mapIndexed { at, on -> if (at == column) !on else on })
        if (!(0 until flipped.bits).all { flipped.correct(it) }) return flipped
        val solved = flipped.solved + 1
        return if (solved == flipped.sums.size) {
            flipped.copy(solved = solved)
        } else {
            flipped.copy(solved = solved, switches = List(flipped.bits) { false })
        }
    }

    private fun hits(
        round: FullAdderRound,
        column: Int,
        at: ScenePoint,
    ): Boolean = abs(round.columnX(column) - at.x) < SWITCH_HALF_WIDTH && abs(SWITCH_Y - at.y) < SWITCH_HALF_HEIGHT

    override fun outcome(round: FullAdderRound): Outcome? =
        when {
            round.solved == round.sums.size -> Outcome.Won
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
}
