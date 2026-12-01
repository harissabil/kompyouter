package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.microgames.silicon.FullAdder
import id.harissabil.kompyouter.core.microgames.silicon.FullAdderRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.drawStickerFrom
import id.harissabil.kompyouter.theme.inkCircle

private val panel = Rect(140f, 170f, 1140f, 640f)
private const val CELL = 92f
private const val LAMP_Y = 200f
private const val LED_Y = 458f
private const val TRACK_TOP = 484f

fun DrawScope.drawFullAdder(
    round: FullAdderRound,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawSiliconBackdrop(viewport.screen)
    drawLedPanel(panel)
    val addition = round.current
    drawStickerFrom(
        measurer,
        Labels.Art.CARRY,
        Sticker(type.terminal, 28f, Palette.BitsyYellow, outline = 0f, shadow = 0f),
        Offset(215f, 188f),
    )
    drawSticker(
        measurer,
        Labels.Art.PLUS,
        Sticker(type.display, 56f, Palette.Cream, outline = 0f, shadow = 0f),
        Offset(round.columnX(0) - 134f, FullAdder.BOTTOM_Y - 10f),
    )
    (0 until round.bits).forEach { column ->
        val x = round.columnX(column)
        drawBitCell(Offset(x, FullAdder.TOP_Y), round.bitOf(addition.top, column), measurer, type)
        drawBitCell(Offset(x, FullAdder.BOTTOM_Y), round.bitOf(addition.bottom, column), measurer, type)
        drawAnswerSwitch(x, round.switches[column])
        if (column > 0) drawCarryLamp(Offset(x - FullAdder.COLUMN_STEP / 2, LAMP_Y), round.carryOutOf(column))
    }
    drawLine(
        Palette.WallCap,
        Offset(round.columnX(0) - 70f, 420f),
        Offset(round.columnX(round.bits - 1) + 150f, 420f),
        strokeWidth = 8f,
        cap = StrokeCap.Round,
    )
    val won = FullAdder.outcome(round) == Outcome.Won
    drawPanelFace(Offset(984f, 300f), 0.83f, if (won) PanelFace.Calm else PanelFace.Alarm)
    drawBossTag(viewport, measurer, type, Labels.microgame(MicrogameId.FullAdder))
}

private fun DrawScope.drawBitCell(
    center: Offset,
    on: Boolean,
    measurer: TextMeasurer,
    type: GameType,
) {
    val topLeft = Offset(center.x - CELL / 2, center.y - CELL / 2)
    drawRoundRect(Palette.ClockFace, topLeft, Size(CELL, CELL), CornerRadius(16f))
    drawRoundRect(Palette.Screw, topLeft, Size(CELL, CELL), CornerRadius(16f), style = Stroke(5f))
    drawLedText(
        measurer,
        if (on) Labels.Art.BIT_ONE else Labels.Art.BIT_ZERO,
        88f,
        if (on) Palette.KompyLime else Palette.LampOff,
        center,
        type,
    )
}

private fun DrawScope.drawAnswerSwitch(
    x: Float,
    on: Boolean,
) {
    inkCircle(x, LED_Y, 14f, if (on) Palette.KompyLime else Palette.SiliconBack, 5f, strokeColor = Palette.ClockFace)
    drawRoundRect(Palette.ClockFace, Offset(x - 38f, TRACK_TOP), Size(76f, 110f), CornerRadius(38f))
    inkCircle(x, if (on) TRACK_TOP + 30f else TRACK_TOP + 80f, 30f, if (on) Palette.Case else Palette.WallCap, 6f)
}

private fun DrawScope.drawCarryLamp(
    center: Offset,
    lit: Boolean,
) {
    if (lit) drawCircle(Palette.BitsyYellow, 24f, center, alpha = 0.25f)
    inkCircle(
        center.x,
        center.y,
        15f,
        if (lit) Palette.BitsyYellow else Palette.SiliconBack,
        5f,
        strokeColor = Palette.ClockFace,
    )
}
