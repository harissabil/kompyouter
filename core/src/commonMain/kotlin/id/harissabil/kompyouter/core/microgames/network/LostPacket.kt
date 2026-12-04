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

data class NumberButton(
    val number: Int,
    val center: ScenePoint,
)

data class LostPacketRound(
    val total: Int,
    val missing: List<Int>,
    val buttons: List<NumberButton>,
    val resent: List<Int>,
    val wrongTap: Int?,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed

object LostPacket : Microgame<LostPacketRound> {
    const val BUTTON_Y = 505f
    const val BUTTON_HALF_WIDTH = 60f
    const val BUTTON_HALF_HEIGHT = 48f
    private const val BUTTON_SPACING = 160f

    override val id = MicrogameId.LostPacket
    override val district = District.NetworkDocks

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): LostPacketRound {
        val random = Random(seed)
        val (total, missingCount, buttonCount) =
            when (level) {
                Level.One -> Triple(5, 1, 3)
                Level.Two -> Triple(6, 1, 3)
                Level.Three -> Triple(7, 2, 4)
            }
        val missing = (1..total).shuffled(random).take(missingCount).sorted()
        val decoys = ((1..total + 1) - missing.toSet()).shuffled(random).take(buttonCount - missingCount)
        val numbers = (missing + decoys).shuffled(random)
        val left = 640f - BUTTON_SPACING * (buttonCount - 1) / 2
        return LostPacketRound(
            total = total,
            missing = missing,
            buttons =
                numbers.mapIndexed { index, number ->
                    NumberButton(
                        number,
                        ScenePoint(left + index * BUTTON_SPACING, BUTTON_Y),
                    )
                },
            resent = emptyList(),
            wrongTap = null,
            durationMillis = tempo.microgameMillis,
            elapsedMillis = 0,
        )
    }

    override fun tick(
        round: LostPacketRound,
        elapsedMillis: Long,
    ): LostPacketRound = round.copy(elapsedMillis = elapsedMillis)

    override fun handle(
        round: LostPacketRound,
        gesture: Gesture,
    ): LostPacketRound {
        if (gesture !is Gesture.Tap || outcome(round) != null) return round
        val button =
            round.buttons.firstOrNull { button ->
                abs(button.center.x - gesture.at.x) < BUTTON_HALF_WIDTH &&
                    abs(button.center.y - gesture.at.y) < BUTTON_HALF_HEIGHT
            } ?: return round
        return when (button.number) {
            in round.resent -> round
            in round.missing -> round.copy(resent = round.resent + button.number)
            else -> round.copy(wrongTap = button.number)
        }
    }

    override fun outcome(round: LostPacketRound): Outcome? =
        when {
            round.wrongTap != null -> Outcome.Lost
            round.resent.size == round.missing.size -> Outcome.Won
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
}
