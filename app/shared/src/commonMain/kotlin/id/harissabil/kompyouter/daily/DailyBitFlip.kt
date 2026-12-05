package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.art.BitsyMood
import id.harissabil.kompyouter.art.drawBitsy
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.microgames.silicon.BitFlip
import id.harissabil.kompyouter.core.microgames.silicon.BitFlipRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.microgames.drawPointingHand
import id.harissabil.kompyouter.microgames.drawSiliconBackdrop
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import kotlin.math.abs

private val panel = Rect(26f, 190f, 414f, 710f)
private val numberBox = Rect(70f, 228f, 370f, 378f)
private const val SWITCH_STEP = 92f
private const val SWITCH_SPAN = 300f
private const val LED_Y = 516f
private const val SLOT_TOP = 546f
private const val SLOT_WIDTH = 64f
private const val SLOT_HEIGHT = 88f
private const val KNOB_ON_Y = 570f
private const val KNOB_OFF_Y = 610f
private const val WEIGHT_Y = 660f
private const val TOUCH_TOP = 496f
private const val TOUCH_BOTTOM = 696f

private fun switchStep(count: Int): Float = minOf(SWITCH_STEP, SWITCH_SPAN / (count - 1).coerceAtLeast(1))

private fun switchX(
    index: Int,
    count: Int,
): Float = PortraitStage.width / 2 + (index - (count - 1) / 2f) * switchStep(count)

fun DrawScope.drawDailyBitFlip(
    round: BitFlipRound,
    screen: Rect,
    idleMillis: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawSiliconBackdrop(screen)
    drawRoundRect(Palette.LedPanel, panel.topLeft, panel.size, CornerRadius(28f))
    drawRoundRect(Palette.ClockFace, panel.topLeft, panel.size, CornerRadius(28f), style = Stroke(8f))
    listOf(Offset(52f, 216f), Offset(388f, 216f), Offset(52f, 684f), Offset(388f, 684f)).forEach {
        drawCircle(Palette.Screw, 7f, it)
    }
    drawRoundRect(Palette.ClockFace, numberBox.topLeft, numberBox.size, CornerRadius(14f))
    drawSticker(
        measurer,
        round.target.toString(),
        Sticker(type.terminal, 150f, Palette.SchedOrange, outline = 0f, shadow = 0f),
        numberBox.center,
    )
    drawSticker(
        measurer,
        Labels.Art.NOW_SHOWING,
        Sticker(type.terminal, 30f, Palette.WallCap, outline = 0f, shadow = 0f),
        Offset(PortraitStage.width / 2, 411f),
    )
    drawSticker(
        measurer,
        round.total.toString(),
        Sticker(type.terminal, 54f, Palette.KompyLime, outline = 0f, shadow = 0f),
        Offset(PortraitStage.width / 2, 450f),
    )
    round.switches.forEachIndexed { index, on ->
        val x = switchX(index, round.switches.size)
        inkCircle(
            x,
            LED_Y,
            12f,
            if (on) Palette.KompyLime else Palette.SiliconBack,
            5f,
            strokeColor = Palette.ClockFace,
        )
        drawRoundRect(
            Palette.ClockFace,
            Offset(x - SLOT_WIDTH / 2, SLOT_TOP),
            Size(SLOT_WIDTH, SLOT_HEIGHT),
            CornerRadius(SLOT_WIDTH / 2),
        )
        inkCircle(x, if (on) KNOB_ON_Y else KNOB_OFF_Y, 25f, if (on) Palette.Case else Palette.WallCap, 6f)
        drawSticker(
            measurer,
            round.weights[index].toString(),
            Sticker(type.display, 34f, Palette.Cream, outline = 0f, shadow = 0f),
            Offset(x, WEIGHT_Y),
        )
    }
    val won = BitFlip.outcome(round) == Outcome.Won
    translate(372f, 806f) {
        rotate(8f, Offset.Zero) {
            scale(0.3636f, Offset.Zero) {
                translate(-120f, -251f) { drawBitsy(if (won) BitsyMood.Cheer else BitsyMood.On, false, measurer, type) }
            }
        }
    }
    round.hint.takeIf { !round.fused }?.let { index ->
        val x = switchX(index, round.switches.size)
        drawPointingHand(Offset(x + 14f, 600f + bob(idleMillis, 6f, 700)), -20f, 0.5f)
    }
}

fun dailyBitFlipTap(
    round: BitFlipRound,
    at: Offset,
): Gesture? {
    if (at.y !in TOUCH_TOP..TOUCH_BOTTOM) return null
    val count = round.switches.size
    val index = round.switches.indices.firstOrNull { abs(at.x - switchX(it, count)) <= switchStep(count) / 2 }
    return index?.let { Gesture.Tap(round.switchCenter(it)) }
}
