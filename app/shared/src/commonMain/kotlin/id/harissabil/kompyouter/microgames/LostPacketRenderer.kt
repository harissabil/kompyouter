package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.core.microgames.network.LostPacket
import id.harissabil.kompyouter.core.microgames.network.LostPacketRound
import id.harissabil.kompyouter.core.microgames.network.NumberButton
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkRect

private const val PACKET_Y = 330f
private const val PIER_LEFT = 200f
private const val PIER_SPAN = 800f
private val packetTilts = listOf(-6f, 4f, -3f, 5f, -4f, 3f, -5f)
private val buttonTilts = listOf(-4f, 3f, -2f, 4f)

fun DrawScope.drawLostPacket(
    round: LostPacketRound,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawDocksNight(screen)
    drawPier()
    drawSticker(
        measurer,
        Labels.Stage.message(round.total),
        Sticker(type.body, 28f, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        Offset(640f, 240f),
    )
    val spacing = PIER_SPAN / (round.total - 1)
    (1..round.total).forEach { number ->
        val center = Offset(PIER_LEFT + (number - 1) * spacing, PACKET_Y)
        val tilt = packetTilts[(number - 1) % packetTilts.size]
        when {
            number !in round.missing || number in round.resent -> {
                drawNumberedLetter(number, center, tilt, measurer, type)
            }

            else -> {
                drawGap(center, measurer, type)
            }
        }
    }
    round.buttons.forEachIndexed { index, button ->
        drawNumberButton(round, button, buttonTilts[index % buttonTilts.size], measurer, type)
    }
}

private fun DrawScope.drawPier() {
    var leg = 120f
    while (leg < 1200f) {
        inkRect(leg, 420f, 18f, 150f, Palette.PierLeg, 5f)
        leg += 80f
    }
    inkRect(80f, 380f, 1120f, 40f, Palette.Pier, 7f, radius = 8f)
}

private fun DrawScope.drawNumberedLetter(
    number: Int,
    center: Offset,
    tilt: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawEnvelope(Palette.Cream, center, tilt, 1f) {}
    inkCircle(center.x + 44f, center.y - 32f, 24f, Palette.BitsyYellow, 6f)
    drawSticker(
        measurer,
        number.toString(),
        Sticker(type.display, 34f, Palette.Ink, outline = 0f, shadow = 0f),
        Offset(center.x + 44f, center.y - 30f),
    )
}

private fun DrawScope.drawGap(
    center: Offset,
    measurer: TextMeasurer,
    type: GameType,
) {
    val dashes = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
    drawRoundRect(
        Palette.Cream,
        Offset(center.x - 46f, center.y - 32f),
        Size(92f, 64f),
        CornerRadius(8f),
        style = Stroke(6f, pathEffect = dashes),
    )
    drawCircle(
        Palette.Cream,
        24f,
        Offset(center.x + 44f, center.y - 32f),
        style = Stroke(5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))),
    )
    drawSticker(
        measurer,
        Labels.Stage.MISSING_MARK,
        Sticker(type.display, 48f, Palette.Cream, outline = 0f, shadow = 0f),
        Offset(center.x, center.y + 2f),
    )
}

private fun DrawScope.drawNumberButton(
    round: LostPacketRound,
    button: NumberButton,
    tilt: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    val center = Offset(button.center.x, button.center.y)
    val fill =
        when (button.number) {
            in round.resent -> Palette.BitsyYellow
            round.wrongTap -> Palette.GlitchPink
            else -> Palette.Cream
        }
    val pressed = button.number in round.resent || button.number == round.wrongTap
    val width = LostPacket.BUTTON_HALF_WIDTH * 2
    val height = LostPacket.BUTTON_HALF_HEIGHT * 2
    val sink = if (pressed) 6f else 0f
    rotate(tilt, center) {
        drawRoundRect(
            Palette.Ink,
            Offset(center.x - width / 2, center.y - height / 2 + 8f),
            Size(width, height),
            CornerRadius(18f),
        )
        inkRect(center.x - width / 2, center.y - height / 2 + sink, width, height, fill, 7f, radius = 18f)
        drawSticker(
            measurer,
            button.number.toString(),
            Sticker(type.display, 56f, Palette.Ink, outline = 0f, shadow = 0f),
            Offset(center.x, center.y + sink),
        )
    }
}
