package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker

fun DrawScope.drawDailyEnding(
    ending: DailyEnding,
    score: Int,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(Palette.Ink, screen.topLeft, screen.size, alpha = 0.82f)
    val center = PortraitStage.width / 2
    drawSticker(
        measurer,
        score.toString(),
        Sticker(type.display, 96f, Palette.BitsyYellow, outline = 16f, shadow = 9f),
        Offset(center, 360f),
        rotationDegrees = -4f,
    )
    val line =
        when (ending) {
            DailyEnding.Sending -> null
            DailyEnding.Practice -> Labels.Daily.PRACTICE_RUN
            is DailyEnding.Counted -> Labels.Daily.rank(ending.receipt.rank, ending.receipt.players)
        }
    line?.let {
        drawSticker(
            measurer,
            it,
            Sticker(type.body, 28f, Palette.Cream, outline = 0f, shadow = 0f),
            Offset(center, 450f),
        )
    }
    if (ending != DailyEnding.Sending) {
        drawSticker(
            measurer,
            Labels.Daily.PRACTICE,
            Sticker(type.display, 30f, Palette.KompyLime, outline = 8f, shadow = 5f),
            Offset(center, 640f),
        )
    }
}
