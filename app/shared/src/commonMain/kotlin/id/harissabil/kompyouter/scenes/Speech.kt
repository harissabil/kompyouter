package id.harissabil.kompyouter.scenes

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.core.story.Line
import id.harissabil.kompyouter.core.story.Speaker
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawParagraph
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.measureParagraph

enum class Tail { Left, Right, Down, None }

private const val PADDING_X = 22f
private const val PADDING_Y = 14f
private const val TAIL = 22f
private const val RADIUS = 22f

fun DrawScope.drawSpeech(
    line: Line,
    topLeft: Offset,
    maxWidth: Float,
    tail: Tail,
    measurer: TextMeasurer,
    type: GameType,
    fontSize: Float = 26f,
): Size {
    val glitch = line.speaker == Speaker.Glitch
    val text = speechSticker(glitch, type, fontSize)
    val textWidth = maxWidth - PADDING_X * 2
    val size = measureSpeech(line, maxWidth, measurer, type, fontSize)
    val fill = if (glitch) Palette.Ink else Palette.Cream
    val tailPath =
        when (tail) {
            Tail.Left -> {
                triangle(topLeft + Offset(4f, size.height * 0.55f), Offset(-TAIL, 10f), Offset(0f, 26f))
            }

            Tail.Right -> {
                triangle(
                    topLeft + Offset(size.width - 4f, size.height * 0.55f),
                    Offset(TAIL, 10f),
                    Offset(0f, 26f),
                )
            }

            Tail.Down -> {
                triangle(
                    topLeft + Offset(size.width * 0.3f, size.height - 4f),
                    Offset(6f, TAIL),
                    Offset(28f, 0f),
                )
            }

            Tail.None -> {
                null
            }
        }
    val box = Path().apply { addRoundRect(RoundRect(Rect(topLeft, size), CornerRadius(RADIUS))) }
    inkPath(tailPath?.let { Path.combine(PathOperation.Union, box, it) } ?: box, fill, Ink.REGULAR)
    val textAt = topLeft + Offset(PADDING_X, PADDING_Y)
    if (glitch) {
        drawParagraph(
            measurer,
            line.text,
            text.copy(fill = Palette.GlitchCyan),
            textAt + Offset(-3f, 2f),
            textWidth,
            1.2f,
        )
    }
    drawParagraph(measurer, line.text, text, textAt, textWidth, 1.2f)
    return size
}

private fun triangle(
    base: Offset,
    tip: Offset,
    other: Offset,
): Path =
    Path().apply {
        moveTo(base.x, base.y)
        lineTo(base.x + tip.x, base.y + tip.y)
        lineTo(base.x + other.x, base.y + other.y)
        close()
    }

fun DrawScope.measureSpeech(
    line: Line,
    maxWidth: Float,
    measurer: TextMeasurer,
    type: GameType,
    fontSize: Float = 26f,
): Size {
    val text = speechSticker(line.speaker == Speaker.Glitch, type, fontSize)
    val textSize = measureParagraph(measurer, line.text, text, maxWidth - PADDING_X * 2, lineHeight = 1.2f)
    return Size(textSize.width + PADDING_X * 2, textSize.height + PADDING_Y * 2)
}

private fun speechSticker(
    glitch: Boolean,
    type: GameType,
    fontSize: Float,
): Sticker =
    if (glitch) {
        Sticker(type.terminal, fontSize * 1.3f, Palette.Cream, outline = 0f, shadow = 0f)
    } else {
        Sticker(type.body, fontSize, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    }
