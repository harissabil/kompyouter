package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.microgames.silicon.ClockTick
import id.harissabil.kompyouter.core.microgames.silicon.ClockTickRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.microgames.drawLedPanel
import id.harissabil.kompyouter.microgames.drawSiliconBackdrop
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkRect

private const val WIRE_X = 220f
private const val WIRE_TOP = 180f
private const val WIRE_BOTTOM = 700f
private const val GATE_Y = 600f
private const val GATE_HALF = 60f

private fun ClockTickRound.pulseY(arrival: Long): Float =
    GATE_Y - (arrival - elapsedMillis).toFloat() / travelMillis * (GATE_Y - WIRE_TOP)

fun DrawScope.drawDailyClockTick(
    round: ClockTickRound,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawSiliconBackdrop(screen)
    drawLedPanel(Rect(24f, 160f, PortraitStage.width - 24f, 800f))
    drawLine(
        Palette.Screw,
        Offset(WIRE_X, WIRE_TOP),
        Offset(WIRE_X, WIRE_BOTTOM),
        strokeWidth = 12f,
        cap = StrokeCap.Round,
    )
    val gate = Offset(WIRE_X - GATE_HALF, GATE_Y - GATE_HALF)
    drawRoundRect(Palette.ClockFace, gate, Size(GATE_HALF * 2, GATE_HALF * 2), CornerRadius(18f))
    drawRoundRect(
        if (round.mistimed) Palette.GlitchPink else Palette.BitsyYellow,
        gate,
        Size(GATE_HALF * 2, GATE_HALF * 2),
        CornerRadius(18f),
        style = Stroke(7f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f))),
    )
    inkRect(WIRE_X - 34f, GATE_Y - 28f, 68f, 56f, Palette.Case, 6f, radius = 8f)
    drawLine(
        Palette.Ink,
        Offset(WIRE_X - 26f, GATE_Y),
        Offset(WIRE_X + 26f, GATE_Y),
        strokeWidth = 6f,
        cap = StrokeCap.Round,
    )
    round.arrivals.forEachIndexed { index, arrival ->
        val y = round.pulseY(arrival)
        if (index >= round.hits && y in WIRE_TOP..WIRE_BOTTOM) drawPulse(y)
    }
    val hint = Sticker(type.terminal, 28f, Palette.WallCap, outline = 0f, shadow = 0f)
    val words = Labels.Art.TAP_ON_THE_GATE.split(' ')
    val half = (words.size + 1) / 2
    drawSticker(measurer, words.take(half).joinToString(" "), hint, Offset(WIRE_X, 732f))
    drawSticker(measurer, words.drop(half).joinToString(" "), hint, Offset(WIRE_X, 762f))
    drawSticker(
        measurer,
        Labels.Art.BEATS,
        Sticker(type.terminal, 28f, Palette.WallCap, outline = 0f, shadow = 0f),
        Offset(345f, 210f),
    )
    repeat(ClockTick.PULSES) { index ->
        inkCircle(
            345f + (index - 1) * 38f,
            250f,
            14f,
            if (index <
                round.hits
            ) {
                Palette.KompyLime
            } else {
                Palette.SiliconBack
            },
            5f,
            strokeColor = Palette.ClockFace,
        )
    }
}

private fun DrawScope.drawPulse(y: Float) {
    val trail = Palette.BitsyYellow.copy(alpha = 0.7f)
    drawLine(trail, Offset(WIRE_X, y - 90f), Offset(WIRE_X, y - 50f), strokeWidth = 8f, cap = StrokeCap.Round)
    drawLine(trail, Offset(WIRE_X, y - 120f), Offset(WIRE_X, y - 108f), strokeWidth = 8f, cap = StrokeCap.Round)
    drawCircle(Palette.BitsyYellow, 44f, Offset(WIRE_X, y), alpha = 0.25f)
    inkCircle(WIRE_X, y, 26f, Palette.BitsyYellow, 6f)
}

fun dailyClockTickTap(): Gesture = Gesture.Tap(ScenePoint(ClockTick.GATE_X, ClockTick.WIRE_Y))
