package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.microgames.library.MissingPiece
import id.harissabil.kompyouter.core.microgames.library.MissingPieceRound
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.inkStroke

fun DrawScope.drawMissingPiece(
    round: MissingPieceRound,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    val outcome = MissingPiece.outcome(round)
    drawLibraryBackdrop(screen, measurer, type, interMood(outcome))
    val open = round.gaps.drop(round.filled)
    val hidden = open.map { it.line to it.token }.toSet()
    val padded = round.gapCells
    drawCodeCard(
        MissingPiece.card,
        round.lines,
        cardRect(MissingPiece.card, round.lines, 720f),
        measurer,
        type,
        hidden = hidden,
        padded = padded,
    )
    val boxes = MissingPiece.card.boxes(round.lines, padded)
    open.forEach { gap ->
        val box = boxes.first { it.line == gap.line && it.token == gap.token }
        drawPieceGap(Offset(box.center.x, box.center.y))
    }
    round.tray.forEachIndexed { slot, piece ->
        if (slot in round.used) return@forEachIndexed
        val center = round.trayCenter(slot).let { Offset(it.x, it.y) }
        val half = MissingPiece.TRAY_HALF
        if (round.wrong == slot) {
            drawRoundRect(
                Palette.GlitchPink,
                Offset(center.x - half - 12f, center.y - half - 12f),
                Size(half * 2 + 24f, half * 2 + 24f),
                CornerRadius(22f),
                style = inkStroke(6f),
            )
        }
        drawRoundRect(
            Palette.Ink,
            Offset(center.x - half, center.y - half + 10f),
            Size(half * 2, half * 2),
            CornerRadius(16f),
        )
        inkRect(center.x - half, center.y - half, half * 2, half * 2, Palette.RowHighlight, 8f, radius = 16f)
        drawSticker(measurer, piece, Sticker(type.terminal, 72f, Palette.Ink, 0f, 0f), center)
    }
}
