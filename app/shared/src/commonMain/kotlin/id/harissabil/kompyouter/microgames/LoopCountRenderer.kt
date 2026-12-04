package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.lang.Icon
import id.harissabil.kompyouter.core.microgames.library.LoopCount
import id.harissabil.kompyouter.core.microgames.library.LoopCountRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkRect

private val outputBar = Rect(140f, 500f, 740f, 560f)
private const val STAR_STEP = 44f

fun DrawScope.drawLoopCount(
    round: LoopCountRound,
    screen: Rect,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    val outcome = LoopCount.outcome(round)
    drawLibraryBackdrop(screen, measurer, type, interMood(outcome))
    drawCodeCard(LoopCount.card, round.lines, cardRect(LoopCount.card, round.lines, 600f, rows = 3), measurer, type)
    drawRoundRect(Palette.Ink, outputBar.topLeft, outputBar.size, CornerRadius(14f))
    val prompt = Sticker(type.terminal, 36f, Palette.KompyLime, 0f, 0f)
    drawSticker(measurer, Labels.Code.OUTPUT, prompt, Offset(outputBar.left + 76f, outputBar.center.y))
    if (outcome == null) {
        drawSticker(
            measurer,
            Labels.Code.CURSOR,
            prompt.copy(fill = Palette.Cream),
            Offset(outputBar.left + 152f, outputBar.center.y),
        )
    } else {
        val printed = ((idle - round.elapsedMillis) / Motion.STAR_PRINT_MILLIS + 1).toInt().coerceIn(0, round.answer)
        repeat(printed) { star ->
            drawCodeIcon(Icon.Star, Offset(outputBar.left + 168f + star * STAR_STEP, outputBar.center.y), 34f)
        }
    }
    round.options.forEachIndexed { index, number ->
        val center = round.optionCenter(index).let { Offset(it.x, it.y) }
        val half = LoopCount.OPTION_HALF
        val fill =
            when {
                round.chosen == index && outcome == Outcome.Lost -> Palette.GlitchPink
                round.chosen == index -> Palette.BitsyYellow
                outcome == Outcome.Lost && number == round.answer -> Palette.KompyLime
                else -> Palette.Cream
            }
        drawRoundRect(
            Palette.Ink,
            Offset(center.x - half, center.y - half + 10f),
            Size(half * 2, half * 2),
            CornerRadius(18f),
        )
        inkRect(center.x - half, center.y - half, half * 2, half * 2, fill, 8f, radius = 18f)
        drawSticker(
            measurer,
            number.toString(),
            Sticker(type.display, 56f, Palette.Ink, 0f, 0f),
            center + Offset(0f, 4f),
        )
    }
}
