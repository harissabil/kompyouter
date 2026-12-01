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
import kotlin.math.hypot
import kotlin.random.Random

enum class Tool { Fork, Spoon, Knife }

data class Diner(
    val label: Int,
    val center: ScenePoint,
    val tool: Tool,
    val waitsFor: Int,
    val inLoop: Boolean,
)

data class UntangleRound(
    val diners: List<Diner>,
    val released: Diner?,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed

object Untangle : Microgame<UntangleRound> {
    const val DINER_RADIUS = 56f
    private const val HIT_MARGIN = 20f
    private val rings =
        mapOf(
            3 to listOf(ScenePoint(380f, 470f), ScenePoint(640f, 300f), ScenePoint(900f, 470f)),
            4 to listOf(ScenePoint(180f, 300f), ScenePoint(640f, 300f), ScenePoint(900f, 470f), ScenePoint(380f, 470f)),
            5 to
                listOf(
                    ScenePoint(180f, 300f),
                    ScenePoint(640f, 290f),
                    ScenePoint(1080f, 310f),
                    ScenePoint(900f, 470f),
                    ScenePoint(380f, 470f),
                ),
        )
    private const val TOP_SEAT = 1

    override val id = MicrogameId.Untangle
    override val district = District.OsDiner

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): UntangleRound {
        val random = Random(seed)
        val (loopSize, chainSize) =
            when (level) {
                Level.One -> 2 to 1
                Level.Two -> 2 to 2
                Level.Three -> 3 to 2
            }
        val count = loopSize + chainSize
        val ring = rings.getValue(count)
        val walks =
            (0 until count).flatMap { first ->
                listOf(1, -1).map { step -> List(count) { (first + step * it).mod(count) } }
            }
        val chosenSeats = walks.filter { it[count - 2] != TOP_SEAT || loopSize < 3 }.random(random).map { ring[it] }
        val labels = (1..count).shuffled(random)
        val tools = List(count) { Tool.entries.random(random) }
        val waitsFor = List(count) { index -> if (index == count - 1) chainSize else index + 1 }
        val diners =
            List(count) { Diner(labels[it], chosenSeats[it], tools[it], waitsFor[it], inLoop = it >= chainSize) }
        return UntangleRound(diners, released = null, tempo.microgameMillis, 0)
    }

    override fun tick(
        round: UntangleRound,
        elapsedMillis: Long,
    ): UntangleRound = round.copy(elapsedMillis = elapsedMillis)

    override fun handle(
        round: UntangleRound,
        gesture: Gesture,
    ): UntangleRound {
        if (gesture !is Gesture.Tap || outcome(round) != null) return round
        val diner =
            round.diners.firstOrNull {
                hypot(it.center.x - gesture.at.x, it.center.y - gesture.at.y) <
                    DINER_RADIUS + HIT_MARGIN
            }
                ?: return round
        return round.copy(released = diner)
    }

    override fun outcome(round: UntangleRound): Outcome? =
        when {
            round.released != null -> if (round.released.inLoop) Outcome.Won else Outcome.Lost
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
}
