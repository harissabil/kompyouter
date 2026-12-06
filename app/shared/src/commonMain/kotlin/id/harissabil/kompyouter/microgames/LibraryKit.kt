package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.art.InterMood
import id.harissabil.kompyouter.art.drawInterAt
import id.harissabil.kompyouter.core.lang.CodeCard
import id.harissabil.kompyouter.core.lang.CodeLine
import id.harissabil.kompyouter.core.lang.Icon
import id.harissabil.kompyouter.core.lang.Item
import id.harissabil.kompyouter.core.lang.Token
import id.harissabil.kompyouter.core.lang.TokenBox
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.inkStroke
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.svgPath

private const val SHELF_TOP = 150f
private const val SHELF_GAP = 190f
private const val SHELF_HEIGHT = 14f
private const val NUMBER_COLUMN = 56f
private const val TEXT_PAD = 18f
private const val CARD_BORDER = 8f
private const val CARD_TOP_PAD = 55f
private const val CARD_BOTTOM_PAD = 18f
private const val CHIP_PAD = 8f
private const val CHIP_HALF_HEIGHT = 24f
private const val CODE_SIZE = 44f
private const val ICON_SIZE = 38f
private const val ITEM_STEP = 48f
private val starShape = svgPath("M0 -23 L7 -5 L26 -7 L11 5 L20 23 L0 12 L-20 23 L-11 5 L-26 -7 L-7 -5 Z")
private val bananaShape = svgPath("M-16 -14 Q-20 10 0 16 Q18 20 22 6 Q6 10 -2 2 Q-8 -6 -8 -16 Z")
private val appleStem = svgPath("M0 -12 Q2 -20 6 -22")
private val appleLeaf = svgPath("M2 -16 Q12 -24 16 -14 Q8 -10 2 -16 Z")
private val grapeStem = svgPath("M0 -12 Q2 -20 8 -22")
private val grapes = listOf(-8f to -6f, 6f to -6f, -1f to -4f, -8f to 6f, 6f to 6f, -1f to 8f, -1f to 18f)
private val leftBooks =
    listOf(
        Rect(30f, 490f, 64f, 640f) to Palette.InterTeal,
        Rect(68f, 467f, 109f, 640f) to Palette.SchedOrange,
        Rect(113f, 484f, 161f, 640f) to Palette.GaryPurple,
        Rect(165f, 461f, 204f, 640f) to Palette.BitsyYellow,
    )
private val rightBooks =
    listOf(
        Rect(1070f, 490f, 1104f, 640f) to Palette.PaxBlue,
        Rect(1108f, 467f, 1149f, 640f) to Palette.GlitchPink,
        Rect(1153f, 484f, 1201f, 640f) to Palette.KompyLime,
    )

fun DrawScope.drawLibraryBackdrop(
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
    mood: InterMood,
    interFeet: Offset = Offset(1165f, 640f),
    books: Boolean = true,
) {
    drawRect(Palette.LibraryDoor, screen.topLeft, screen.size)
    var y = SHELF_TOP - SHELF_GAP * 2
    while (y < screen.bottom) {
        drawRect(Palette.LibraryShelf, Offset(screen.left, y), Size(screen.width, SHELF_HEIGHT))
        y += SHELF_GAP
    }
    if (books) {
        (leftBooks + rightBooks).forEach { (book, color) ->
            inkRect(book.left, book.top, book.width, book.height, color, 5f, radius = 4f)
        }
    }
    drawInterAt(interFeet, 0.5f, mood, blink = false, arms = false, measurer = measurer, type = type)
}

fun DrawScope.drawCodeIcon(
    icon: Icon,
    center: Offset,
    size: Float = ICON_SIZE,
) {
    translate(center.x, center.y) {
        scale(size / ICON_SIZE, Offset.Zero) {
            when (icon) {
                Icon.Apple -> {
                    inkLine(appleStem, 4f)
                    inkCircle(0f, 2f, 15f, Palette.PixelRed, 4f)
                    inkPath(appleLeaf, Palette.KompyLime, 3f)
                }

                Icon.Banana -> {
                    inkPath(bananaShape, Palette.BitsyYellow, 4f)
                }

                Icon.Grapes -> {
                    inkLine(grapeStem, 4f, Palette.Board)
                    grapes.forEach { (x, y) -> inkCircle(x, y, 7f, Palette.GaryPurple, 3f) }
                }

                Icon.Star -> {
                    scale(0.8f, Offset.Zero) { inkPath(starShape, Palette.BitsyYellow, 5f) }
                }
            }
        }
    }
}

data class ChipLook(
    val fill: Color,
    val text: Color,
)

val plainChip = ChipLook(Palette.RowHighlight, Palette.Ink)
val pickedChip = ChipLook(Palette.GlitchPink, Palette.Cream)
val fixedChip = ChipLook(Palette.KompyLime, Palette.Ink)

fun cardRect(
    card: CodeCard,
    lines: List<CodeLine>,
    minWidth: Float,
    rows: Int = lines.size,
): Rect {
    val left = card.textLeft - TEXT_PAD - NUMBER_COLUMN - CARD_BORDER
    val top = card.firstLineY - CARD_TOP_PAD
    val width = maxOf(minWidth, card.cellsWide(lines) * CodeCard.CELL + TEXT_PAD + NUMBER_COLUMN + CARD_BORDER + 40f)
    return Rect(
        left,
        top,
        left + width,
        card.lineY(maxOf(rows, lines.size) - 1) + CodeCard.LINE_STEP / 2f + CARD_BOTTOM_PAD,
    )
}

fun DrawScope.drawCodeCard(
    card: CodeCard,
    lines: List<CodeLine>,
    rect: Rect,
    measurer: TextMeasurer,
    type: GameType,
    chipLook: (Int) -> ChipLook = { plainChip },
    hidden: Set<Pair<Int, Int>> = emptySet(),
    padded: Set<Pair<Int, Int>> = emptySet(),
) {
    drawRoundRect(Palette.Ink, rect.topLeft + Offset(0f, 10f), rect.size, CornerRadius(16f))
    inkRect(rect.left, rect.top, rect.width, rect.height, Palette.Paper, CARD_BORDER, radius = 16f)
    val margin = rect.left + CARD_BORDER + NUMBER_COLUMN + 6f
    drawLine(
        Palette.PaperMargin,
        Offset(margin, rect.top + CARD_BORDER),
        Offset(margin, rect.bottom - CARD_BORDER),
        strokeWidth = 3f,
    )
    val rows = ((rect.bottom - card.firstLineY) / CodeCard.LINE_STEP).toInt() + 1
    val numbers = Sticker(type.terminal, 32f, Palette.RailGrey, 0f, 0f)
    repeat(rows) { row ->
        val y = card.lineY(row)
        if (y + CodeCard.LINE_STEP / 2f < rect.bottom) {
            drawLine(
                Palette.PaperRule,
                Offset(rect.left + CARD_BORDER, y + CodeCard.LINE_STEP / 2f),
                Offset(rect.right - CARD_BORDER, y + CodeCard.LINE_STEP / 2f),
                strokeWidth = 3f,
            )
            drawSticker(
                measurer,
                (row + 1).toString(),
                numbers,
                Offset(rect.left + CARD_BORDER + NUMBER_COLUMN / 2f, y),
            )
        }
    }
    card.boxes(lines, padded).forEach { box ->
        if (box.line to box.token !in
            hidden
        ) {
            drawToken(lines[box.line].tokens[box.token], box, measurer, type, chipLook)
        }
    }
}

private fun DrawScope.drawToken(
    token: Token,
    box: TokenBox,
    measurer: TextMeasurer,
    type: GameType,
    chipLook: (Int) -> ChipLook,
) {
    val center = Offset(box.center.x, box.center.y)
    val slot = token.slot
    val look = if (token.chip && slot != null) chipLook(slot) else null
    if (look != null) {
        val topLeft = Offset(center.x - box.halfWidth - CHIP_PAD, center.y - CHIP_HALF_HEIGHT)
        val size = Size((box.halfWidth + CHIP_PAD) * 2, CHIP_HALF_HEIGHT * 2)
        drawRoundRect(Palette.Ink, topLeft + Offset(0f, 4f), size, CornerRadius(10f))
        drawRoundRect(look.fill, topLeft, size, CornerRadius(10f))
        drawRoundRect(Palette.Ink, topLeft, size, CornerRadius(10f), style = inkStroke(4f))
    }
    when (token) {
        is Token.Text -> drawCodeText(token.text, center, box.halfWidth, look?.text ?: Palette.Ink, measurer, type)
        is Token.Picture -> drawCodeIcon(token.icon, center)
    }
}

fun DrawScope.drawCodeText(
    text: String,
    center: Offset,
    halfWidth: Float,
    color: Color,
    measurer: TextMeasurer,
    type: GameType,
    size: Float = CODE_SIZE,
) {
    val style = Sticker(type.terminal, size, color, 0f, 0f)
    val left = center.x - halfWidth
    text.forEachIndexed { index, char ->
        if (char != ' ') {
            drawSticker(measurer, char.toString(), style, Offset(left + (index + 0.5f) * CodeCard.CELL, center.y))
        }
    }
}

fun DrawScope.drawPieceGap(center: Offset) {
    drawRoundRect(
        Palette.Ink,
        Offset(center.x - 19f, center.y - 25f),
        Size(38f, 50f),
        CornerRadius(8f),
        style = inkStroke(4f, floatArrayOf(8f, 6f)),
    )
}

fun DrawScope.drawItems(
    items: List<Item>,
    left: Float,
    centerY: Float,
    color: Color,
    room: Float,
    measurer: TextMeasurer,
    type: GameType,
): Float {
    val step = minOf(ITEM_STEP, room / maxOf(items.size, 1))
    items.forEachIndexed { index, item ->
        val center = Offset(left + (index + 0.5f) * step, centerY)
        when (item) {
            is Item.Number -> {
                drawSticker(
                    measurer,
                    item.value.toString(),
                    Sticker(type.terminal, 52f, color, 0f, 0f),
                    center,
                )
            }

            is Item.Picture -> {
                drawCodeIcon(item.icon, center, minOf(34f, step - 4f))
            }
        }
    }
    return left + items.size * step
}

fun DrawScope.drawWantGot(
    panel: Rect,
    want: List<Item>,
    got: List<Item>,
    word: String?,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRoundRect(Palette.TerminalShadow, panel.topLeft + Offset(0f, 8f), panel.size, CornerRadius(18f))
    drawRoundRect(Palette.Ink, panel.topLeft, panel.size, CornerRadius(18f))
    val label = Sticker(type.body, 22f, Palette.PanelLabel, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val left = panel.left + 22f
    drawSticker(measurer, Labels.Code.WANT, label, Offset(left + 22f, panel.top + 34f))
    drawItems(want, left, panel.top + 80f, Palette.KompyLime, panel.width - 44f, measurer, type)
    drawSticker(measurer, Labels.Code.GOT, label, Offset(left + 14f, panel.top + 128f))
    val wordColor = if (word == Labels.Code.DONE) Palette.KompyLime else Palette.GlitchPink
    val wordStyle = Sticker(type.terminal, 40f, wordColor, 0f, 0f)
    val wordWidth = word?.let { measureSticker(measurer, it, wordStyle).width + 12f } ?: 0f
    val end = drawItems(got, left, panel.top + 174f, Palette.GlitchPink, panel.width - 44f - wordWidth, measurer, type)
    if (word != null) drawSticker(measurer, word, wordStyle, Offset(end + wordWidth / 2f, panel.top + 174f))
}
