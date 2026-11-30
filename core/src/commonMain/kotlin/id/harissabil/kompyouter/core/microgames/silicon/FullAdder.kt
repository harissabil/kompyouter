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

data class FullAdderRound(
    val top: Int,
    val bottom: Int,
    val bits: Int,
    val answer: List<Boolean?>,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed {
    val sum: Int
        get() = top + bottom

    fun bitOf(
        number: Int,
        column: Int,
    ): Boolean = number and (1 shl (bits - 1 - column)) != 0

    fun correct(column: Int): Boolean = answer[column] == bitOf(sum, column)

    fun carryInto(column: Int): Boolean {
        val below = column + 1
        if (below >= bits || !correct(below)) return false
        val mask = (1 shl (bits - below)) - 1
        return (top and mask) + (bottom and mask) > mask
    }

    fun columnX(column: Int): Float = FullAdder.LAST_COLUMN_X - (bits - 1 - column) * FullAdder.COLUMNS_SPAN / bits
}

object FullAdder : Microgame<FullAdderRound> {
    const val LAST_COLUMN_X = 780f
    const val COLUMNS_SPAN = 560f
    const val TOP_Y = 260f
    const val BOTTOM_Y = 380f
    const val ANSWER_Y = 533f
    const val CELL_HALF_WIDTH = 50f
    const val CELL_HALF_HEIGHT = 54f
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
        val bits = if (level == Level.Three) 5 else 4
        val limit = 1 shl bits
        val pairs =
            (1 until limit).flatMap { top -> (1 until limit - top).map { top to it } }.filter { (top, bottom) ->
                top and bottom != 0
            }
        val (top, bottom) = pairs.random(random)
        return FullAdderRound(
            top = top,
            bottom = bottom,
            bits = bits,
            answer = List(bits) { null },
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
        return round.copy(
            answer = round.answer.mapIndexed { at, bit -> if (at == column) bit != true else bit },
        )
    }

    private fun hits(
        round: FullAdderRound,
        column: Int,
        at: ScenePoint,
    ): Boolean = abs(round.columnX(column) - at.x) < CELL_HALF_WIDTH && abs(ANSWER_Y - at.y) < CELL_HALF_HEIGHT

    override fun outcome(round: FullAdderRound): Outcome? =
        when {
            (0 until round.bits).all { round.correct(it) } -> Outcome.Won
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
}
