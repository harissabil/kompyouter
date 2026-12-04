package id.harissabil.kompyouter.core.microgames.memory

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
import kotlin.random.Random

data class Call(
    val name: String,
    val center: ScenePoint,
    val caller: Int?,
)

data class StackTowerRound(
    val calls: List<Call>,
    val returned: List<Int>,
    val wrong: Int?,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed {
    fun callees(call: Int): List<Int> = calls.indices.filter { calls[it].caller == call }

    val returnOrder: List<Int>
        get() {
            fun finish(call: Int): List<Int> = callees(call).flatMap { finish(it) } + call
            return finish(StackTower.MAIN)
        }

    val stack: List<Int>
        get() {
            val waiting = returnOrder.drop(returned.size).firstOrNull() ?: return emptyList()
            return generateSequence(waiting) { calls[it].caller }.toList().reversed()
        }
}

object StackTower : Microgame<StackTowerRound> {
    const val MAIN = 0
    const val MAIN_NAME = "main()"
    const val CALL_HALF_WIDTH = 110f
    const val CALL_HALF_HEIGHT = 35f
    private const val HIT_MARGIN = 10f
    private val mainSeat = ScenePoint(200f, 300f)
    private val firstSeat = ScenePoint(520f, 232f)
    private val deepSeat = ScenePoint(840f, 232f)
    private val secondSeat = ScenePoint(520f, 432f)
    private val names = listOf("load()", "read()", "draw()", "parse()")

    override val id = MicrogameId.StackTower
    override val district = District.MemoryLane

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): StackTowerRound {
        val random = Random(seed)
        val (first, second, third) = names.shuffled(random)
        val main = Call(MAIN_NAME, mainSeat, caller = null)
        val calls =
            when (level) {
                Level.One -> {
                    listOf(main, Call(first, firstSeat, MAIN), Call(second, deepSeat, 1))
                }

                Level.Two -> {
                    listOf(main, Call(first, firstSeat, MAIN), Call(second, secondSeat, MAIN))
                }

                Level.Three -> {
                    listOf(main, Call(first, firstSeat, MAIN), Call(second, secondSeat, MAIN), Call(third, deepSeat, 1))
                }
            }
        return StackTowerRound(calls, emptyList(), null, tempo.microgameMillis, 0)
    }

    override fun tick(
        round: StackTowerRound,
        elapsedMillis: Long,
    ): StackTowerRound = round.copy(elapsedMillis = elapsedMillis)

    override fun handle(
        round: StackTowerRound,
        gesture: Gesture,
    ): StackTowerRound {
        if (gesture !is Gesture.Tap || outcome(round) != null) return round
        val call =
            round.calls.indices.firstOrNull {
                it !in round.returned &&
                    abs(round.calls[it].center.x - gesture.at.x) < CALL_HALF_WIDTH + HIT_MARGIN &&
                    abs(round.calls[it].center.y - gesture.at.y) < CALL_HALF_HEIGHT + HIT_MARGIN
            } ?: return round
        val next = round.returnOrder[round.returned.size]
        return if (call == next) round.copy(returned = round.returned + call) else round.copy(wrong = call)
    }

    override fun outcome(round: StackTowerRound): Outcome? =
        when {
            round.wrong != null -> Outcome.Lost
            round.returned.size == round.calls.size -> Outcome.Won
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
}
