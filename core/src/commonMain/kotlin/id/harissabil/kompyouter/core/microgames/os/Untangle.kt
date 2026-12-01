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
    val inLoop: Boolean,
)

data class UntangleRound(
    val diners: List<Diner>,
    val released: Diner?,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed {
    val loop: List<Diner>
        get() = diners.filter { it.inLoop }
}

object Untangle : Microgame<UntangleRound> {
    const val DINER_RADIUS = 56f
    private const val HIT_MARGIN = 20f
    private val pairSeats = listOf(ScenePoint(420f, 400f), ScenePoint(700f, 400f))
    private val trioSeats = listOf(ScenePoint(560f, 290f), ScenePoint(760f, 470f), ScenePoint(360f, 470f))
    private val farDecoy = ScenePoint(1020f, 380f)
    private val closeDecoy = ScenePoint(910f, 245f)

    override val id = MicrogameId.Untangle
    override val district = District.OsDiner

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): UntangleRound {
        val random = Random(seed)
        val (seats, decoySeat) =
            when (level) {
                Level.One -> pairSeats to farDecoy
                Level.Two -> pairSeats to closeDecoy
                Level.Three -> trioSeats to farDecoy
            }
        val count = seats.size + 1
        val labels = (1..count).shuffled(random)
        val tools = Tool.entries.shuffled(random)
        val loop =
            seats.mapIndexed {
                index,
                seat,
                ->
                Diner(labels[index], seat, tools[index % tools.size], inLoop = true)
            }
        val outside = listOf(Diner(labels.last(), decoySeat, tools.last(), inLoop = false))
        return UntangleRound(loop + outside, released = null, tempo.microgameMillis, 0)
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
