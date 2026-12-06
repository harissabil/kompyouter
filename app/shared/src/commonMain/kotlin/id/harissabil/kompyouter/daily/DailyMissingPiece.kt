package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.microgames.library.MissingPiece
import id.harissabil.kompyouter.core.microgames.library.MissingPieceRound
import id.harissabil.kompyouter.microgames.cardRect
import id.harissabil.kompyouter.microgames.drawCodeCard
import id.harissabil.kompyouter.microgames.drawLibraryBackdrop
import id.harissabil.kompyouter.microgames.drawPieceGap
import id.harissabil.kompyouter.microgames.interMood
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.inkStroke
import kotlin.math.abs

private const val CARD_TOP = 200f
private val shelfBooks =
    listOf(
        Rect(318f, 446f, 346f, 530f) to Palette.InterTeal,
        Rect(350f, 430f, 382f, 530f) to Palette.SchedOrange,
        Rect(386f, 452f, 414f, 530f) to Palette.GaryPurple,
    )
private const val CARD_MAX_WIDTH = 408f
private const val TRAY_Y = 600f
private const val TRAY_STEP = 130f
private const val TRAY_HALF = 54f
private const val TOUCH_HALF = 64f

private fun trayCenter(
    slot: Int,
    slots: Int,
): Offset = Offset(PortraitStage.width / 2f + (slot - (slots - 1) / 2f) * TRAY_STEP, TRAY_Y)

fun DrawScope.drawDailyMissingPiece(
    round: MissingPieceRound,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawLibraryBackdrop(
        screen,
        measurer,
        type,
        interMood(MissingPiece.outcome(round)),
        interFeet = Offset(380f, 812f),
        books = false,
    )
    shelfBooks.forEach { (book, color) ->
        inkRect(book.left, book.top, book.width, book.height, color, 5f, radius = 4f)
    }
    val open = round.gaps.drop(round.filled)
    val card = MissingPiece.card
    val rect = cardRect(card, round.lines, 0f)
    val fit = minOf(1f, CARD_MAX_WIDTH / rect.width)
    translate(PortraitStage.width / 2f - rect.center.x, CARD_TOP - rect.top) {
        scale(fit, Offset(rect.center.x, rect.top)) {
            drawCodeCard(
                card,
                round.lines,
                rect,
                measurer,
                type,
                hidden = open.map { it.line to it.token }.toSet(),
                padded = round.gapCells,
            )
            val boxes = card.boxes(round.lines, round.gapCells)
            open.forEach { gap ->
                val box = boxes.first { it.line == gap.line && it.token == gap.token }
                drawPieceGap(Offset(box.center.x, box.center.y))
            }
        }
    }
    round.tray.forEachIndexed { slot, piece ->
        if (slot in round.used) return@forEachIndexed
        val center = trayCenter(slot, round.tray.size)
        if (round.wrong == slot) {
            drawRoundRect(
                Palette.GlitchPink,
                Offset(center.x - TRAY_HALF - 12f, center.y - TRAY_HALF - 12f),
                Size(TRAY_HALF * 2 + 24f, TRAY_HALF * 2 + 24f),
                CornerRadius(22f),
                style = inkStroke(6f),
            )
        }
        drawRoundRect(
            Palette.Ink,
            Offset(center.x - TRAY_HALF, center.y - TRAY_HALF + 10f),
            Size(
                TRAY_HALF * 2,
                TRAY_HALF * 2,
            ),
            CornerRadius(16f),
        )
        inkRect(
            center.x - TRAY_HALF,
            center.y - TRAY_HALF,
            TRAY_HALF * 2,
            TRAY_HALF * 2,
            Palette.RowHighlight,
            8f,
            radius = 16f,
        )
        drawSticker(measurer, piece, Sticker(type.terminal, 72f, Palette.Ink, 0f, 0f), center)
    }
}

fun dailyMissingPieceTap(
    round: MissingPieceRound,
    at: Offset,
): Gesture? =
    round.tray.indices
        .firstOrNull { slot ->
            val center = trayCenter(slot, round.tray.size)
            slot !in round.used && abs(center.x - at.x) < TOUCH_HALF && abs(center.y - at.y) < TOUCH_HALF
        }?.let { Gesture.Tap(round.trayCenter(it)) }
