package id.harissabil.kompyouter.core.microgames.network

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

data class PhonebookRow(
    val name: String,
    val address: String,
    val centerY: Float,
)

data class NameLookupRound(
    val target: String,
    val rows: List<PhonebookRow>,
    val chosen: PhonebookRow?,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed

object NameLookup : Microgame<NameLookupRound> {
    val CARD_CENTER = ScenePoint(250f, 380f)
    const val CARD_HALF_WIDTH = 150f
    const val CARD_HALF_HEIGHT = 70f
    const val ROW_LEFT = 610f
    const val ROW_RIGHT = 1118f
    const val ROW_HEIGHT = 64f
    private const val FIRST_ROW_Y = 320f
    private const val GRAB_MARGIN = 30f

    private val lookalikes =
        listOf(
            listOf("pizza.town", "pizza.tower", "piza.town", "pizza.toon"),
            listOf("pixel.city", "pixel.cite", "pixle.city", "pixel.cty"),
            listOf("mail.docks", "mail.dock", "mall.docks", "mail.ducks"),
            listOf("moon.park", "moon.bark", "mon.park", "moon.parks"),
        )
    private val names =
        listOf(
            "pizza.town",
            "pasta.town",
            "pixel.city",
            "mail.docks",
            "moon.park",
            "cat.cafe",
            "robot.zoo",
            "comic.shop",
        )

    override val id = MicrogameId.NameLookup
    override val district = District.NetworkDocks

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): NameLookupRound {
        val random = Random(seed)
        val entries =
            when (level) {
                Level.One -> names.shuffled(random).take(3)
                Level.Two -> names.shuffled(random).take(4)
                Level.Three -> lookalikes.random(random).shuffled(random)
            }
        val addresses = (1..9).shuffled(random).take(entries.size).map { "10.0.$it.${random.nextInt(1, 10)}" }
        return NameLookupRound(
            target = entries.random(random),
            rows =
                entries.mapIndexed { index, name ->
                    PhonebookRow(
                        name,
                        addresses[index],
                        FIRST_ROW_Y + index * ROW_HEIGHT,
                    )
                },
            chosen = null,
            durationMillis = tempo.microgameMillis,
            elapsedMillis = 0,
        )
    }

    override fun tick(
        round: NameLookupRound,
        elapsedMillis: Long,
    ): NameLookupRound = round.copy(elapsedMillis = elapsedMillis)

    override fun handle(
        round: NameLookupRound,
        gesture: Gesture,
    ): NameLookupRound {
        if (gesture !is Gesture.Swipe || outcome(round) != null || !onCard(gesture.from)) return round
        val row =
            round.rows.firstOrNull { row ->
                gesture.to.x in ROW_LEFT..ROW_RIGHT && abs(gesture.to.y - row.centerY) < ROW_HEIGHT / 2
            } ?: return round
        return round.copy(chosen = row)
    }

    override fun outcome(round: NameLookupRound): Outcome? {
        val chosen = round.chosen
        return when {
            chosen != null && chosen.name == round.target -> Outcome.Won
            chosen != null -> Outcome.Lost
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
    }

    fun onCard(at: ScenePoint): Boolean =
        abs(at.x - CARD_CENTER.x) < CARD_HALF_WIDTH + GRAB_MARGIN &&
            abs(at.y - CARD_CENTER.y) < CARD_HALF_HEIGHT + GRAB_MARGIN
}
