package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.microgames.network.NameLookup
import id.harissabil.kompyouter.core.microgames.network.NameLookupRound
import id.harissabil.kompyouter.core.microgames.network.PhonebookRow
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.microgames.Drag
import id.harissabil.kompyouter.microgames.drawCard
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.abs

private val cardCenter = Offset(220f, 210f)
private const val CARD_SIZE = 0.85f
private const val BOOK_LEFT = 24f
private const val BOOK_RIGHT = 416f
private const val BOOK_TOP = 340f
private const val FIRST_ROW_Y = 428f
private const val ROW_STEP = 92f
private const val ROW_HALF = 42f
private const val NAME_SIZE = 38f
private const val ADDRESS_SIZE = 28f
private const val CARD_NAME_SIZE = 52f
private val hint = svgPath("M220 292 V330")

private fun nameSticker(
    type: GameType,
    size: Float,
): Sticker = Sticker(type.body, size, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)

private fun rowY(index: Int): Float = FIRST_ROW_Y + index * ROW_STEP

private fun onCard(at: Offset): Boolean =
    abs(at.x - cardCenter.x) < NameLookup.CARD_HALF_WIDTH * CARD_SIZE + 30f &&
        abs(at.y - cardCenter.y) < NameLookup.CARD_HALF_HEIGHT * CARD_SIZE + 30f

private fun NameLookupRound.rowAt(at: Offset): Int? =
    rows.indices.firstOrNull { at.x in BOOK_LEFT..BOOK_RIGHT && abs(at.y - rowY(it)) < ROW_HALF }

fun DrawScope.drawDailyNameLookup(
    round: NameLookupRound,
    screen: Rect,
    drag: Drag?,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(Palette.DocksNight, screen.topLeft, screen.size)
    drawDots(screen, 34f, 2f, Palette.DocksNightDot, Offset.Zero)
    val dragging = drag?.takeIf { round.chosen == null && onCard(it.from) }
    val hovered = dragging?.let { round.rowAt(it.at) }
    if (dragging == null) inkLine(hint, 6f, Palette.Cream, dashes = floatArrayOf(4f, 14f))
    val bottom = rowY(round.rows.size - 1) + ROW_HALF + 16f
    drawRoundRect(
        Palette.Ink,
        Offset(BOOK_LEFT - 12f, BOOK_TOP + 8f),
        Size(BOOK_RIGHT - BOOK_LEFT + 24f, bottom - BOOK_TOP),
        CornerRadius(20f),
    )
    inkRect(BOOK_LEFT - 12f, BOOK_TOP, BOOK_RIGHT - BOOK_LEFT + 24f, bottom - BOOK_TOP, Palette.Brick, 8f, radius = 20f)
    inkRect(BOOK_LEFT, BOOK_TOP + 12f, BOOK_RIGHT - BOOK_LEFT, bottom - BOOK_TOP - 24f, Palette.Cream, 5f, radius = 8f)
    val header = Sticker(type.display, 24f, Palette.Ink, outline = 0f, shadow = 0f)
    drawSticker(measurer, Labels.Stage.NAME, header, Offset(BOOK_LEFT + 70f, BOOK_TOP + 32f))
    drawSticker(measurer, Labels.Stage.ADDRESS, header, Offset(BOOK_RIGHT - 70f, BOOK_TOP + 32f))
    val entry = nameSticker(type, NAME_SIZE)
    val address = Sticker(type.body, ADDRESS_SIZE, Palette.Deck, outline = 0f, shadow = 0f, weight = FontWeight.Bold)
    round.rows.forEachIndexed { index, row ->
        drawRow(round, row, rowY(index), index == hovered)
        val nameWidth = measureSticker(measurer, row.name, entry).width
        drawSticker(measurer, row.name, entry, Offset(BOOK_LEFT + 14f + nameWidth / 2, rowY(index)))
        val addressWidth = measureSticker(measurer, row.address, address).width
        drawSticker(measurer, row.address, address, Offset(BOOK_RIGHT - 14f - addressWidth / 2, rowY(index)))
    }
    val chosen = round.chosen?.let { round.rows.indexOf(it) }
    val center =
        when {
            dragging != null -> cardCenter + (dragging.at - dragging.from)
            chosen != null -> Offset(PortraitStage.width / 2f, rowY(chosen) - 60f)
            else -> cardCenter
        }
    drawCard(
        round.target,
        center,
        if (chosen != null) 0.6f else CARD_SIZE,
        lifted = dragging != null,
        measurer,
        type,
        nameSticker(type, CARD_NAME_SIZE),
    )
}

private fun DrawScope.drawRow(
    round: NameLookupRound,
    row: PhonebookRow,
    y: Float,
    hovered: Boolean,
) {
    val chosen = round.chosen == row
    val highlight =
        when {
            chosen && row.name == round.target -> Palette.RowHighlight
            chosen -> Palette.GlitchPink
            hovered -> Palette.RowHighlight
            else -> null
        } ?: return
    val topLeft = Offset(BOOK_LEFT + 4f, y - ROW_HALF + 8f)
    val size = Size(BOOK_RIGHT - BOOK_LEFT - 8f, ROW_HALF * 2 - 8f)
    drawRoundRect(highlight, topLeft, size, CornerRadius(8f))
    drawRoundRect(Palette.InterTeal, topLeft, size, CornerRadius(8f), style = Stroke(4f))
}

fun dailyNameLookupSwipe(
    round: NameLookupRound,
    from: Offset,
    to: Offset,
): Gesture? {
    if (!onCard(from)) return null
    val row = round.rowAt(to)?.let { round.rows[it] } ?: return null
    return Gesture.Swipe(
        NameLookup.CARD_CENTER,
        ScenePoint((NameLookup.ROW_LEFT + NameLookup.ROW_RIGHT) / 2f, row.centerY),
    )
}
