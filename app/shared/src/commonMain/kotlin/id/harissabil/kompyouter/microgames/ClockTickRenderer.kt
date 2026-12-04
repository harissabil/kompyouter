package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.microgames.silicon.ClockTick
import id.harissabil.kompyouter.core.microgames.silicon.ClockTickRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawStickerFrom
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath

private val panel = Rect(80f, 220f, 1200f, 620f)
private val clockWave = svgPath("M0 330 H90 V270 H190 V330 H290 V270 H390 V330 H400")
private val gateSlot = svgPath("M650 444 V496")
private const val WAVE_PERIOD = 200f
private const val GATE_HALF = 60f

fun DrawScope.drawClockTick(
    round: ClockTickRound,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawSiliconBackdrop(screen)
    drawLedPanel(panel)
    drawLine(
        Palette.Screw,
        Offset(ClockTick.WIRE_START_X + 6f, ClockTick.WIRE_Y),
        Offset(ClockTick.WIRE_END_X - 6f, ClockTick.WIRE_Y),
        strokeWidth = 12f,
        cap = StrokeCap.Round,
    )
    val scroll =
        round.elapsedMillis.toFloat() / round.travelMillis * (ClockTick.GATE_X - ClockTick.WIRE_START_X) % WAVE_PERIOD
    clipRect(140f, 250f, 1140f, 350f) {
        var x = 140f - WAVE_PERIOD * 2 + scroll
        while (x < 1140f) {
            translate(x, 0f) {
                drawPath(clockWave, Palette.CrashBlue, style = Stroke(6f, join = StrokeJoin.Round))
            }
            x += WAVE_PERIOD * 2
        }
    }
    val gateColor = if (round.mistimed) Palette.GlitchPink else Palette.BitsyYellow
    drawRoundRect(Palette.ClockFace, Offset(ClockTick.GATE_X - GATE_HALF, 410f), Size(120f, 120f), CornerRadius(18f))
    drawRoundRect(
        gateColor,
        Offset(ClockTick.GATE_X - GATE_HALF, 410f),
        Size(120f, 120f),
        CornerRadius(18f),
        style = Stroke(7f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f))),
    )
    inkRect(622f, 436f, 56f, 68f, Palette.Case, 6f, radius = 8f)
    inkLine(gateSlot, 6f)
    round.arrivals.forEachIndexed { index, arrival ->
        val x = round.pulseX(arrival)
        val hit = index < round.hits
        if (!hit && x in ClockTick.WIRE_START_X..ClockTick.WIRE_END_X) drawPulse(x)
    }
    drawStickerFrom(
        measurer,
        Labels.Art.TAP_ON_THE_GATE,
        Sticker(type.terminal, 32f, Palette.WallCap, outline = 0f, shadow = 0f),
        Offset(650f - 210f, 552f),
    )
    drawStickerFrom(
        measurer,
        Labels.Art.BEATS,
        Sticker(type.terminal, 30f, Palette.WallCap, outline = 0f, shadow = 0f),
        Offset(980f, 366f),
    )
    repeat(ClockTick.PULSES) { index ->
        inkCircle(
            994f + index * 46f,
            424f,
            16f,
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

private fun DrawScope.drawPulse(x: Float) {
    val y = ClockTick.WIRE_Y
    drawLine(
        Palette.BitsyYellow.copy(alpha = 0.7f),
        Offset(x - 90f, y),
        Offset(x - 50f, y),
        strokeWidth = 8f,
        cap = StrokeCap.Round,
    )
    drawLine(
        Palette.BitsyYellow.copy(alpha = 0.7f),
        Offset(x - 120f, y),
        Offset(x - 108f, y),
        strokeWidth = 8f,
        cap = StrokeCap.Round,
    )
    drawCircle(Palette.BitsyYellow, 44f, Offset(x, y), alpha = 0.25f)
    inkCircle(x, y, 26f, Palette.BitsyYellow, 6f)
}
