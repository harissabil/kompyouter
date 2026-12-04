package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.microgames.memory.Heap
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkStroke
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sign
import kotlin.math.sin

private const val CHALK_LINE_GAP = 48f
private const val CHALK_LINE_WIDTH = 2f
private const val CHALK_STROKE = 5f
private const val ARROW_GAP = 6f
private const val PAIR_OFFSET = 14f
private const val PAIR_BEND = 34f
private const val HEAD_LENGTH = 16f
private const val HEAD_ANGLE = 0.62f
private const val ROOT_HALF_WIDTH = 80f
private val binBody = svgPath("M-40 0 H40 L32 70 Q30 80 20 80 H-20 Q-30 80 -32 70 Z")
private val binLid = svgPath("M-50 2 Q-46 -20 0 -22 Q46 -20 50 2 Z")
private val binMouth = svgPath("M-12 58 H14")
private val eraserSparks = svgPath("M-50 -50 l-12 -14 M10 -60 l0 -18 M60 -50 l12 -14")

fun DrawScope.drawChalkboard(screen: Rect) {
    drawRect(Palette.Chalkboard, screen.topLeft, screen.size)
    var y = 0f
    while (y < screen.bottom) {
        if (y >= screen.top) drawRect(Palette.ChalkLine, Offset(screen.left, y), Size(screen.width, CHALK_LINE_WIDTH))
        y += CHALK_LINE_GAP
    }
}

fun halfWidthOf(box: Int): Float = if (box == Heap.ROOT) ROOT_HALF_WIDTH else Heap.BOX_HALF_WIDTH

fun DrawScope.drawChalkBox(
    name: String,
    center: Offset,
    halfWidth: Float,
    halfHeight: Float,
    measurer: TextMeasurer,
    type: GameType,
    stroke: Color = Palette.White,
    fill: Color = Palette.Chalkboard,
    alpha: Float = 1f,
    dashes: FloatArray? = null,
) {
    val topLeft = Offset(center.x - halfWidth, center.y - halfHeight)
    val size = Size(halfWidth * 2, halfHeight * 2)
    drawRoundRect(fill, topLeft, size, CornerRadius(10f), alpha = alpha)
    drawRoundRect(stroke, topLeft, size, CornerRadius(10f), alpha = alpha, style = inkStroke(CHALK_STROKE, dashes))
    drawSticker(
        measurer,
        name,
        Sticker(type.body, 30f, stroke, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        center + Offset(0f, 2f),
        alpha = alpha,
    )
}

fun DrawScope.drawChalkArrow(
    from: ScenePoint,
    fromHalfWidth: Float,
    to: ScenePoint,
    toHalfWidth: Float,
    paired: Boolean,
    color: Color = Palette.White,
    alpha: Float = 1f,
    dashes: FloatArray? = null,
) {
    val direction = sign(to.x - from.x)
    val offset = if (paired) -direction * PAIR_OFFSET else 0f
    val start = Offset(from.x + direction * fromHalfWidth, from.y + offset)
    val end = Offset(to.x - direction * (toHalfWidth + ARROW_GAP), to.y + offset)
    val control = Offset((start.x + end.x) / 2f, end.y - if (paired) direction * PAIR_BEND else 0f)
    val path =
        Path().apply {
            moveTo(start.x, start.y)
            quadraticTo(control.x, control.y, end.x, end.y)
        }
    drawPath(path, color, alpha = alpha, style = inkStroke(CHALK_STROKE, dashes))
    val angle = atan2(end.y - control.y, end.x - control.x)
    val head =
        Path().apply {
            moveTo(end.x - HEAD_LENGTH * cos(angle - HEAD_ANGLE), end.y - HEAD_LENGTH * sin(angle - HEAD_ANGLE))
            lineTo(end.x, end.y)
            lineTo(end.x - HEAD_LENGTH * cos(angle + HEAD_ANGLE), end.y - HEAD_LENGTH * sin(angle + HEAD_ANGLE))
        }
    drawPath(head, color, alpha = alpha, style = inkStroke(CHALK_STROKE))
}

fun DrawScope.drawHeap(
    heap: Heap,
    measurer: TextMeasurer,
    type: GameType,
    boxLook: (Int) -> BoxLook,
) {
    heap.pointers.forEach { pointer ->
        val paired = heap.pointers.any { it.from == pointer.to && it.to == pointer.from }
        val look = boxLook(pointer.from)
        drawChalkArrow(
            heap.boxes[pointer.from].center,
            halfWidthOf(pointer.from),
            heap.boxes[pointer.to].center,
            halfWidthOf(pointer.to),
            paired,
            alpha = look.alpha,
        )
    }
    heap.boxes.forEachIndexed { index, box ->
        val look = boxLook(index)
        drawChalkBox(
            box.name,
            Offset(box.center.x + look.shake, box.center.y + look.drop),
            halfWidthOf(index),
            Heap.BOX_HALF_HEIGHT,
            measurer,
            type,
            stroke = look.stroke,
            fill = look.fill,
            alpha = look.alpha,
            dashes = look.dashes,
        )
    }
}

data class BoxLook(
    val stroke: Color = Palette.White,
    val fill: Color = Palette.Chalkboard,
    val alpha: Float = 1f,
    val shake: Float = 0f,
    val drop: Float = 0f,
    val dashes: FloatArray? = null,
)

val sweptLook = BoxLook(stroke = Palette.ChalkDash, alpha = 0.5f, dashes = floatArrayOf(10f, 8f))

fun crashShake(idle: Long): Float = ((idle / 40) % 3 - 1) * 5f

fun DrawScope.drawGaryBin(
    center: Offset,
    size: Float,
) {
    translate(center.x, center.y) {
        scale(size, Offset.Zero) {
            inkPath(binBody, Palette.GaryPurple, 6f)
            inkPath(binLid, Palette.GaryLid, 6f)
            drawOval(Palette.Ink, Offset(-18f, 25f), Size(12f, 18f))
            drawOval(Palette.Ink, Offset(8f, 25f), Size(12f, 18f))
            inkLine(binMouth, 5f)
        }
    }
}

fun DrawScope.drawEraser(
    center: Offset,
    rotation: Float,
) {
    translate(center.x, center.y) {
        rotate(rotation, Offset.Zero) {
            drawRoundRect(Palette.GlitchPink, Offset(-46f, -26f), Size(92f, 52f), CornerRadius(10f))
            drawRoundRect(Palette.Ink, Offset(-46f, -26f), Size(92f, 52f), CornerRadius(10f), style = inkStroke(6f))
            drawRoundRect(Palette.White, Offset(-46f, 10f), Size(92f, 16f), CornerRadius(6f))
            drawRoundRect(Palette.Ink, Offset(-46f, 10f), Size(92f, 16f), CornerRadius(6f), style = inkStroke(5f))
        }
        inkLine(eraserSparks, 5f, Palette.White)
    }
}
