package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.art.InterMood
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.microgames.library.SameList
import id.harissabil.kompyouter.core.microgames.library.SameListRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.inkStroke

private const val ICON_STEP = 50f

fun interMood(outcome: Outcome?): InterMood =
    when (outcome) {
        null -> InterMood.Reading
        Outcome.Won -> InterMood.Eureka
        Outcome.Lost -> InterMood.Confused
    }

fun DrawScope.drawSameList(
    round: SameListRound,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    val outcome = SameList.outcome(round)
    drawLibraryBackdrop(screen, measurer, type, interMood(outcome))
    drawCodeCard(SameList.card, round.lines, cardRect(SameList.card, round.lines, 600f), measurer, type)
    drawSticker(
        measurer,
        Labels.Code.ASKED,
        Sticker(type.display, 56f, Palette.Cream, outline = 8f, shadow = 4f),
        Offset(855f, round.optionCenter(0).y - SameList.OPTION_HALF_HEIGHT - 62f),
    )
    round.options.forEachIndexed { index, option ->
        val center = round.optionCenter(index).let { Offset(it.x, it.y) }
        val half = Size(SameList.OPTION_HALF_WIDTH, SameList.OPTION_HALF_HEIGHT)
        val ring =
            when {
                round.chosen == index -> Palette.GlitchPink
                outcome == Outcome.Lost && round.answer == index -> Palette.KompyLime
                else -> null
            }
        if (ring != null) {
            drawRoundRect(
                ring,
                Offset(center.x - half.width - 12f, center.y - half.height - 12f),
                Size(half.width * 2 + 24f, half.height * 2 + 24f),
                CornerRadius(24f),
                style = inkStroke(6f),
            )
        }
        drawRoundRect(
            Palette.Ink,
            Offset(center.x - half.width, center.y - half.height + 8f),
            Size(
                half.width * 2,
                half.height * 2,
            ),
            CornerRadius(18f),
        )
        inkRect(
            center.x - half.width,
            center.y - half.height,
            half.width * 2,
            half.height * 2,
            Palette.Cream,
            8f,
            radius = 18f,
        )
        inkRect(center.x - half.width + 22f, center.y - half.height - 16f, 34f, 30f, Palette.Ink, 4f, radius = 8f)
        drawSticker(
            measurer,
            Labels.Code.optionLetters[index],
            Sticker(type.display, 22f, Palette.Cream, 0f, 0f),
            Offset(center.x - half.width + 39f, center.y - half.height - 1f),
        )
        val width = option.size * ICON_STEP
        val bracket = Sticker(type.terminal, 56f, Palette.Ink, 0f, 0f)
        drawSticker(measurer, Labels.Code.LIST_OPEN, bracket, Offset(center.x - width / 2f - 22f, center.y))
        drawSticker(measurer, Labels.Code.LIST_CLOSE, bracket, Offset(center.x + width / 2f + 22f, center.y))
        option.forEachIndexed { at, icon ->
            drawCodeIcon(icon, Offset(center.x - width / 2f + (at + 0.5f) * ICON_STEP, center.y), 44f)
        }
    }
}
