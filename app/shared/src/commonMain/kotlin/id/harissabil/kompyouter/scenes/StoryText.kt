package id.harissabil.kompyouter.scenes

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.sp
import id.harissabil.kompyouter.art.KompyFace
import id.harissabil.kompyouter.art.drawKompyFront
import id.harissabil.kompyouter.core.story.Line
import id.harissabil.kompyouter.core.story.Script
import id.harissabil.kompyouter.core.story.Speaker
import id.harissabil.kompyouter.theme.BubbleTail
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.bubbleShape
import id.harissabil.kompyouter.theme.drawBubble
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.svgPath

private const val BORDER = 7f
private const val RADIUS = 28f
private const val PAD_X = 28f
private const val PAD_TOP = 20f
private const val PAD_BOTTOM = 16f
private const val SHADOW = 8f
private const val TAIL_SPAN = 66f

fun speakerColor(speaker: Speaker): Color =
    when (speaker) {
        Speaker.Kompy -> Palette.KompyLime
        Speaker.Bitsy -> Palette.BitsyYellow
        Speaker.Sched -> Palette.SchedOrange
        Speaker.Pax -> Palette.PaxBlue
        Speaker.Gary -> Palette.GaryPurple
        Speaker.Inter -> Palette.InterTeal
        Speaker.Glitch -> Palette.GlitchPink
    }

private fun DrawScope.typedLayout(
    measurer: TextMeasurer,
    text: String,
    typed: Int,
    family: FontFamily,
    weight: FontWeight,
    size: Float,
    lineHeight: Float,
    color: Color,
    width: Float,
): TextLayoutResult {
    val shown =
        buildAnnotatedString {
            append(text.take(typed))
            withStyle(SpanStyle(color = Color.Transparent)) { append(text.drop(typed)) }
        }
    val style =
        TextStyle(
            fontFamily = family,
            fontWeight = weight,
            fontSize = (size / density / fontScale).sp,
            lineHeight = (size * lineHeight / density / fontScale).sp,
            color = color,
        )
    return measurer.measure(shown, style, constraints = Constraints(maxWidth = width.toInt()))
}

fun DrawScope.drawStoryBubble(
    line: Line,
    typed: Int,
    spot: BubbleSpot,
    measurer: TextMeasurer,
    type: GameType,
) {
    val textWidth = spot.width - BORDER * 2 - PAD_X * 2
    val layout =
        typedLayout(
            measurer,
            line.text,
            typed,
            type.body,
            FontWeight.ExtraBold,
            spot.fontSize,
            1.15f,
            Palette.Ink,
            textWidth,
        )
    val height = layout.size.height + PAD_TOP + PAD_BOTTOM + BORDER * 2
    val outer = Rect(spot.topLeft, Size(spot.width, height))
    val inner = outer.deflate(BORDER)
    val body = outer.deflate(BORDER / 2)
    val tail =
        when (val spotTail = spot.tail) {
            is TailSpot.Down -> {
                val x = inner.left + spotTail.x
                BubbleTail(
                    Offset(x + 4f, body.bottom - 14f),
                    Offset(x + 58f, body.bottom - 14f),
                    Offset(
                        x + 10f,
                        body.bottom + 46f,
                    ),
                )
            }

            is TailSpot.Right -> {
                val y = inner.top + spotTail.y.coerceIn(0f, maxOf(0f, inner.height - TAIL_SPAN))
                BubbleTail(
                    Offset(body.right - 14f, y + 6f),
                    Offset(body.right - 14f, y + 60f),
                    Offset(
                        body.right + 40f,
                        y + 50f,
                    ),
                )
            }

            is TailSpot.Left -> {
                val y = inner.top + spotTail.y.coerceIn(0f, maxOf(0f, inner.height - TAIL_SPAN))
                BubbleTail(
                    Offset(body.left + 14f, y + 6f),
                    Offset(body.left + 14f, y + 60f),
                    Offset(
                        body.left - 40f,
                        y + 50f,
                    ),
                )
            }

            TailSpot.None -> {
                null
            }
        }
    drawBubble(bubbleShape(body, RADIUS - BORDER / 2, tail), Palette.Cream, BORDER, SHADOW)
    drawText(layout, topLeft = Offset(inner.left + PAD_X, inner.top + PAD_TOP))
    drawNameChip(
        Script.name(line.speaker),
        speakerColor(line.speaker),
        Offset(inner.left + 20f, inner.top - 24f),
        measurer,
        type,
    )
}

private fun DrawScope.drawNameChip(
    name: String,
    fill: Color,
    topLeft: Offset,
    measurer: TextMeasurer,
    type: GameType,
) {
    val label = Sticker(type.display, 24f, Palette.Ink, outline = 0f, shadow = 0f)
    val size = measureSticker(measurer, name, label)
    val chip = Size(size.width + 24f + 10f, 44f)
    inkRect(topLeft.x + 2.5f, topLeft.y + 2.5f, chip.width - 5f, chip.height - 5f, fill, 5f, radius = 10f)
    drawSticker(measurer, name, label, topLeft + Offset(chip.width / 2, chip.height / 2 + 1f))
}

fun DrawScope.drawTerminalLine(
    line: Line,
    typed: Int,
    spot: BubbleSpot,
    measurer: TextMeasurer,
    type: GameType,
) {
    val border = 6f
    val textWidth = spot.width - border * 2 - 44f
    val echo =
        typedLayout(
            measurer,
            line.text,
            typed,
            type.terminal,
            FontWeight.Normal,
            spot.fontSize,
            1.05f,
            Palette.GlitchCyan,
            textWidth,
        )
    val text =
        typedLayout(
            measurer,
            line.text,
            typed,
            type.terminal,
            FontWeight.Normal,
            spot.fontSize,
            1.05f,
            Palette.GlitchPink,
            textWidth,
        )
    val outer = Rect(spot.topLeft, Size(spot.width, text.size.height + 26f + border * 2))
    drawRoundRect(Palette.TerminalShadow, outer.topLeft + Offset(0f, SHADOW), outer.size, CornerRadius(14f))
    drawRoundRect(Palette.Ink, outer.topLeft, outer.size, CornerRadius(14f))
    drawRoundRect(
        Palette.GlitchPink,
        outer.topLeft + Offset(border / 2, border / 2),
        Size(outer.width - border, outer.height - border),
        CornerRadius(11f),
        style = Stroke(border),
    )
    val at = Offset(outer.left + border + 22f, outer.top + border + 14f)
    drawText(echo, topLeft = at + Offset(-3f, 2f))
    drawText(text, topLeft = at)
}

fun DrawScope.drawCaptionBox(
    caption: String,
    index: Int,
    measurer: TextMeasurer,
    type: GameType,
) {
    val text = Sticker(type.terminal, 34f, Palette.KompyLime, outline = 0f, shadow = 0f)
    val size = measureSticker(measurer, caption, text)
    val box =
        Rect(
            Offset(CAPTION_LEFT, CAPTION_TOP + index * CAPTION_STEP),
            Size(
                size.width + 40f + 10f,
                size.height + 18f + 10f,
            ),
        )
    drawRoundRect(Palette.Ink, box.topLeft, box.size, CornerRadius(12f))
    drawRoundRect(
        Palette.KompyLime,
        box.topLeft + Offset(2.5f, 2.5f),
        Size(box.width - 5f, box.height - 5f),
        CornerRadius(10f),
        style = Stroke(5f),
    )
    drawSticker(measurer, caption, text, box.center + Offset(0f, 1f))
}

fun DrawScope.drawKompyInset(
    face: KompyFace,
    box: Rect = insetSpot,
) {
    drawRoundRect(Palette.Ink, box.topLeft + Offset(0f, SHADOW), box.size, CornerRadius(24f))
    inkRect(
        box.left + BORDER / 2,
        box.top + BORDER / 2,
        box.width - BORDER,
        box.height - BORDER,
        Palette.Board,
        BORDER,
        radius = 20f,
    )
    val inner = box.deflate(BORDER)
    clipPath(Path().apply { addRoundRect(RoundRect(inner, CornerRadius(17f))) }) {
        translate(inner.left + 85f - BORDER, inner.top + 160f - BORDER) {
            scale(0.5556f, Offset.Zero) { translate(-152f, -282f) { drawKompyFront(face) } }
        }
    }
    inkCircle(inner.left + 14f, inner.top + 12f, 6f, Palette.GlitchPink, 3f)
}
