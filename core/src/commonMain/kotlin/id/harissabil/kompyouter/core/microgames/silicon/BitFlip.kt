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
import kotlin.math.hypot
import kotlin.random.Random

data class BitFlipRound(
    val target: Int,
    val switches: List<Boolean>,
    val fused: Boolean,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed {
    val weights: List<Int>
        get() = switches.indices.map { 1 shl (switches.lastIndex - it) }

    val total: Int
        get() = switches.indices.sumOf { if (switches[it]) weights[it] else 0 }

    val hint: Int?
        get() = switches.indices.firstOrNull { switches[it] != (target and weights[it] != 0) }

    fun switchCenter(index: Int): ScenePoint =
        ScenePoint(BitFlip.FIRST_SWITCH_X + index * BitFlip.SWITCHES_SPAN / switches.size, BitFlip.SWITCH_Y)
}

object BitFlip : Microgame<BitFlipRound> {
    const val FIRST_SWITCH_X = 250f
    const val SWITCHES_SPAN = 720f
    const val SWITCH_Y = 560f
    const val SWITCH_RADIUS = 64f
    private const val GUIDED_TARGET = 5

    override val id = MicrogameId.BitFlip
    override val district = District.SiliconStreet

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): BitFlipRound {
        val random = Random(seed)
        val (bits, maxFlips) =
            when (level) {
                Level.One -> 4 to 3
                Level.Two -> 5 to 4
                Level.Three -> 6 to 6
            }
        val start = if (level == Level.Three) List(bits) { random.nextBoolean() } else List(bits) { false }
        val startTotal = start.indices.sumOf { if (start[it]) 1 shl (bits - 1 - it) else 0 }
        val target =
            (1 until (1 shl bits))
                .filter { it != startTotal && (it xor startTotal).countOneBits() <= maxFlips }
                .random(random)
        return BitFlipRound(target, start, fused = true, durationMillis = tempo.microgameMillis, elapsedMillis = 0)
    }

    fun guided(): BitFlipRound =
        BitFlipRound(GUIDED_TARGET, List(4) { false }, fused = false, durationMillis = 0, elapsedMillis = 0)

    override fun tick(
        round: BitFlipRound,
        elapsedMillis: Long,
    ): BitFlipRound = round.copy(elapsedMillis = elapsedMillis)

    override fun handle(
        round: BitFlipRound,
        gesture: Gesture,
    ): BitFlipRound {
        if (gesture !is Gesture.Tap || outcome(round) != null) return round
        val index =
            round.switches.indices.firstOrNull {
                val center = round.switchCenter(it)
                hypot(center.x - gesture.at.x, center.y - gesture.at.y) < SWITCH_RADIUS
            } ?: return round
        return round.copy(switches = round.switches.mapIndexed { at, on -> if (at == index) !on else on })
    }

    override fun outcome(round: BitFlipRound): Outcome? =
        when {
            round.total == round.target -> Outcome.Won
            round.fused && round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
}
