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
import id.harissabil.kompyouter.theme.inkRect

private val panel = Rect(140f, 190f, 1140f, 630f)

fun DrawScope.drawFullAdder(
    round: FullAdderRound,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    hud: Boolean,
) {
    drawSiliconBackdrop(viewport.screen)
    drawLedPanel(panel)
    val firstX = round.columnX(0)
    drawSticker(
        measurer,
        Labels.Art.PLUS,
        Sticker(type.display, 56f, Palette.Cream, outline = 0f, shadow = 0f),
        Offset(firstX - 128f, FullAdder.BOTTOM_Y),
    )
    (0 until round.bits).forEach { column ->
        val x = round.columnX(column)
        drawBitCell(Offset(x, FullAdder.TOP_Y), round.bitOf(round.top, column), measurer, type)
        drawBitCell(Offset(x, FullAdder.BOTTOM_Y), round.bitOf(round.bottom, column), measurer, type)
        drawAnswerCell(Offset(x, FullAdder.ANSWER_Y), round.answer[column], measurer, type)
        if (round.carryInto(column)) {
            drawLedText(measurer, Labels.Art.BIT_ONE, 40f, Palette.BitsyYellow, Offset(x + 38f, 208f), type)
        }
    }
    drawLine(
        Palette.WallCap,
        Offset(firstX - 70f, 448f),
        Offset(930f, 448f),
        strokeWidth = 8f,
        cap = StrokeCap.Round,
    )
    val won = FullAdder.outcome(round) == Outcome.Won
    drawPanelFace(Offset(1010f, 260f), 0.83f, if (won) PanelFace.Calm else PanelFace.Alarm)
    if (hud) drawBossTag(viewport, measurer, type, Labels.microgame(MicrogameId.FullAdder))
}

private fun DrawScope.drawBitCell(
    center: Offset,
    on: Boolean,
    measurer: TextMeasurer,
    type: GameType,
) {
    val topLeft = Offset(center.x - 50f, center.y - 50f)
    drawRoundRect(Palette.ClockFace, topLeft, Size(100f, 100f), CornerRadius(16f))
    drawRoundRect(Palette.Screw, topLeft, Size(100f, 100f), CornerRadius(16f), style = Stroke(5f))
    drawLedText(
        measurer,
        if (on) Labels.Art.BIT_ONE else Labels.Art.BIT_ZERO,
        96f,
        if (on) Palette.KompyLime else Palette.LampOff,
        center,
        type,
    )
}

private fun DrawScope.drawAnswerCell(
    center: Offset,
    bit: Boolean?,
    measurer: TextMeasurer,
    type: GameType,
) {
    inkRect(
        center.x - 52f,
        center.y - 55f,
        104f,
        110f,
        if (bit ==
            null
        ) {
            Palette.SiliconBack
        } else {
            Palette.Case
        },
        7f,
        radius = 18f,
    )
    val text =
        when (bit) {
            null -> Labels.Art.QUESTION
            true -> Labels.Art.BIT_ONE
            false -> Labels.Art.BIT_ZERO
        }
    drawLedText(measurer, text, 92f, if (bit == null) Palette.WallCap else Palette.Ink, center, type)
}
