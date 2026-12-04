package id.harissabil.kompyouter.theme

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate

private const val TAIL_BOW = 0.24f

data class BubbleTail(
    val baseStart: Offset,
    val baseEnd: Offset,
    val tip: Offset,
)

fun bubbleShape(
    body: Rect,
    radius: Float,
    tail: BubbleTail?,
): Path {
    val box = Path().apply { addRoundRect(RoundRect(body, CornerRadius(radius))) }
    return tail?.let { Path.combine(PathOperation.Union, box, tailShape(it)) } ?: box
}

private fun tailShape(tail: BubbleTail): Path {
    val middle = (tail.baseStart + tail.baseEnd) / 2f
    val reach = tail.tip - middle
    val bow = Offset(-reach.y, reach.x) * TAIL_BOW
    val start = tail.baseStart + (tail.tip - tail.baseStart) * 0.5f + bow
    val end = tail.baseEnd + (tail.tip - tail.baseEnd) * 0.5f + bow
    return Path().apply {
        moveTo(tail.baseStart.x, tail.baseStart.y)
        quadraticTo(start.x, start.y, tail.tip.x, tail.tip.y)
        quadraticTo(end.x, end.y, tail.baseEnd.x, tail.baseEnd.y)
        close()
    }
}

fun DrawScope.drawBubble(
    shape: Path,
    fill: Color,
    border: Float,
    shadow: Float,
) {
    if (shadow > 0f) translate(0f, shadow) { inkPath(shape, Palette.Ink, border) }
    inkPath(shape, fill, border)
}
