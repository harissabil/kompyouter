package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.microgames.network.NameLookup
import id.harissabil.kompyouter.core.microgames.network.NameLookupRound
import id.harissabil.kompyouter.core.microgames.network.PhonebookRow
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.abs

data class Drag(
    val from: Offset,
    val at: Offset,
)

private val hintPath = svgPath("M410 380 Q520 330 610 360")
private const val CARD_TILT = -6f

fun DrawScope.drawNameLookup(
    round: NameLookupRound,
    screen: Rect,
    drag: Drag?,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawDocksNight(screen)
    val dragging = drag?.takeIf { round.chosen == null && NameLookup.onCard(ScenePoint(it.from.x, it.from.y)) }
    val hovered = dragging?.let { rowAt(round, it.at) }
    if (dragging == null) inkLine(hintPath, 6f, Palette.Cream, dashes = floatArrayOf(4f, 14f))
    drawPhonebook(round, hovered, measurer, type)
    val chosen = round.chosen
    val cardCenter =
        when {
            dragging != null -> {
                Offset(NameLookup.CARD_CENTER.x, NameLookup.CARD_CENTER.y) +
                    (dragging.at - dragging.from)
            }

            chosen != null -> {
                Offset((NameLookup.ROW_LEFT + NameLookup.ROW_RIGHT) / 2, chosen.centerY - 70f)
            }

            else -> {
                Offset(NameLookup.CARD_CENTER.x, NameLookup.CARD_CENTER.y)
            }
        }
    val shrink = if (chosen != null) 0.7f else 1f
    drawCard(
        round.target,
        cardCenter,
        shrink,
        lifted = dragging != null,
        measurer,
        type,
        Sticker(type.terminal, 56f, Palette.Ink, outline = 0f, shadow = 0f),
    )
}

private fun rowAt(
    round: NameLookupRound,
    at: Offset,
): PhonebookRow? =
    round.rows.firstOrNull { row ->
        at.x in NameLookup.ROW_LEFT..NameLookup.ROW_RIGHT && abs(at.y - row.centerY) < NameLookup.ROW_HEIGHT / 2
    }

private fun DrawScope.drawPhonebook(
    round: NameLookupRound,
    hovered: PhonebookRow?,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRoundRect(Palette.Ink, Offset(580f, 220f), Size(560f, 380f), CornerRadius(20f))
    inkRect(580f, 210f, 560f, 380f, Palette.Brick, 8f, radius = 20f)
    inkRect(604f, 230f, 250f, 340f, Palette.Cream, 5f, radius = 8f)
    inkRect(866f, 230f, 250f, 340f, Palette.Cream, 5f, radius = 8f)
    val header = Sticker(type.display, 30f, Palette.Ink, outline = 0f, shadow = 0f)
    drawSticker(measurer, Labels.Stage.NAME, header, Offset(729f, 260f))
    drawSticker(measurer, Labels.Stage.ADDRESS, header, Offset(991f, 260f))
    val entry = Sticker(type.terminal, 36f, Palette.Ink, outline = 0f, shadow = 0f)
    round.rows.forEach { row ->
        val chosen = round.chosen == row
        val highlight =
            when {
                chosen && row.name == round.target -> Palette.RowHighlight
                chosen -> Palette.GlitchPink
                row == hovered -> Palette.RowHighlight
                else -> null
            }
        if (highlight != null) {
            val top = row.centerY - NameLookup.ROW_HEIGHT / 2 + 4f
            drawRoundRect(
                highlight,
                Offset(NameLookup.ROW_LEFT, top),
                Size(NameLookup.ROW_RIGHT - NameLookup.ROW_LEFT, 56f),
                CornerRadius(8f),
            )
            drawRoundRect(
                Palette.InterTeal,
                Offset(NameLookup.ROW_LEFT, top),
                Size(NameLookup.ROW_RIGHT - NameLookup.ROW_LEFT, 56f),
                CornerRadius(8f),
                style = Stroke(4f),
            )
        }
        val nameWidth = measureSticker(measurer, row.name, entry).width
        drawSticker(measurer, row.name, entry, Offset(624f + nameWidth / 2, row.centerY))
        val addressWidth = measureSticker(measurer, row.address, entry).width
        drawSticker(measurer, row.address, entry, Offset(1104f - addressWidth / 2, row.centerY))
    }
    drawRect(Palette.Ink, Offset(864f, 230f), Size(4f, 340f))
}

fun DrawScope.drawCard(
    target: String,
    center: Offset,
    size: Float,
    lifted: Boolean,
    measurer: TextMeasurer,
    type: GameType,
    nameFont: Sticker,
) {
    val width = NameLookup.CARD_HALF_WIDTH * 2 * size
    val height = NameLookup.CARD_HALF_HEIGHT * 2 * size
    val lift = if (lifted) 8f else 0f
    rotate(CARD_TILT, center) {
        drawRoundRect(
            Palette.Ink,
            Offset(center.x - width / 2, center.y - height / 2 + 8f + lift),
            Size(width, height),
            CornerRadius(18f),
        )
        inkRect(center.x - width / 2, center.y - height / 2 - lift, width, height, Palette.Cream, 7f, radius = 18f)
        drawSticker(
            measurer,
            Labels.Stage.DELIVER_TO,
            Sticker(type.body, 22f * size, Palette.Deck, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
            Offset(center.x, center.y - 30f * size - lift),
        )
        drawSticker(
            measurer,
            target,
            nameFont.copy(fontSize = nameFont.fontSize * size),
            Offset(center.x, center.y + 14f * size - lift),
        )
    }
}
