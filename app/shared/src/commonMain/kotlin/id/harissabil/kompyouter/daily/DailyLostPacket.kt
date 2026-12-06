package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.microgames.network.LostPacketRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.microgames.drawGap
import id.harissabil.kompyouter.microgames.drawNumberButton
import id.harissabil.kompyouter.microgames.drawNumberedLetter
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkRect
import kotlin.math.abs

private const val COLUMN_X = 200f
private const val FIRST_Y = 220f
private const val LAST_Y = 610f
private const val LETTER_SCALE = 0.8f
private const val BUTTON_Y = 725f
private const val BUTTON_STEP = 104f
private const val BUTTON_SCALE = 0.8f
private const val TOUCH_HALF_WIDTH = 50f
private const val TOUCH_HALF_HEIGHT = 48f
private val tilts = listOf(-6f, 4f, -3f, 5f, -4f, 3f, -5f)

private fun buttonX(
    index: Int,
    count: Int,
): Float = PortraitStage.width / 2f + (index - (count - 1) / 2f) * BUTTON_STEP

fun DrawScope.drawDailyLostPacket(
    round: LostPacketRound,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(Palette.DocksNight, screen.topLeft, screen.size)
    drawDots(screen, 34f, 2f, Palette.DocksNightDot, Offset.Zero)
    drawRect(Palette.DocksDeep, Offset(screen.left, 660f), Size(screen.width, screen.bottom - 660f))
    inkRect(COLUMN_X + 70f, FIRST_Y - 40f, 22f, LAST_Y - FIRST_Y + 80f, Palette.Pier, 6f, radius = 8f)
    drawSticker(
        measurer,
        Labels.Stage.message(round.total),
        Sticker(type.body, 24f, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        Offset(PortraitStage.width / 2f, 170f),
    )
    val step = (LAST_Y - FIRST_Y) / (round.total - 1)
    (1..round.total).forEach { number ->
        val center = Offset(COLUMN_X, FIRST_Y + (number - 1) * step)
        scale(LETTER_SCALE, center) {
            if (number !in round.missing || number in round.resent) {
                drawNumberedLetter(number, center, tilts[(number - 1) % tilts.size], measurer, type)
            } else {
                drawGap(center, measurer, type)
            }
        }
    }
    round.buttons.forEachIndexed { index, button ->
        val target = Offset(buttonX(index, round.buttons.size), BUTTON_Y)
        translate(target.x - button.center.x, target.y - button.center.y) {
            scale(BUTTON_SCALE, Offset(button.center.x, button.center.y)) {
                drawNumberButton(round, button, tilts[index % tilts.size], measurer, type)
            }
        }
    }
}

fun dailyLostPacketTap(
    round: LostPacketRound,
    at: Offset,
): Gesture? =
    round.buttons.indices
        .firstOrNull {
            abs(buttonX(it, round.buttons.size) - at.x) < TOUCH_HALF_WIDTH &&
                abs(BUTTON_Y - at.y) < TOUCH_HALF_HEIGHT
        }?.let { Gesture.Tap(round.buttons[it].center) }
