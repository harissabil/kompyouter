package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.microgames.memory.Heap
import id.harissabil.kompyouter.microgames.BoxLook
import id.harissabil.kompyouter.microgames.drawChalkBox
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

const val HEAP_BOX_HALF_WIDTH = 58f
const val HEAP_BOX_HALF_HEIGHT = 28f
private const val GAP = 8f
private const val HEAD = 14f

fun portraitSeat(
    landscape: ScenePoint,
    root: ScenePoint,
    columns: List<Float>,
    rows: List<Float>,
): ScenePoint {
    if (landscape == root) return ScenePoint(PortraitStage.width / 2f, 200f)
    val column = columns.indices.minBy { abs(columns[it] - landscape.x) }
    val row = rows.indices.minBy { abs(rows[it] - landscape.y) }
    return ScenePoint(listOf(85f, 220f, 355f)[row], listOf(340f, 500f, 660f)[column])
}

fun DrawScope.drawPortraitHeap(
    heap: Heap,
    measurer: TextMeasurer,
    type: GameType,
    boxLook: (Int) -> BoxLook,
) {
    heap.pointers.forEach { pointer ->
        val paired = heap.pointers.any { it.from == pointer.to && it.to == pointer.from }
        val from = heap.boxes[pointer.from].center
        val to = heap.boxes[pointer.to].center
        drawPortraitArrow(Offset(from.x, from.y), Offset(to.x, to.y), paired, boxLook(pointer.from).alpha)
    }
    heap.boxes.forEachIndexed { index, box ->
        val look = boxLook(index)
        drawChalkBox(
            box.name,
            Offset(box.center.x + look.shake, box.center.y + look.drop),
            HEAP_BOX_HALF_WIDTH,
            HEAP_BOX_HALF_HEIGHT,
            measurer,
            type,
            stroke = look.stroke,
            fill = look.fill,
            alpha = look.alpha,
            dashes = look.dashes,
        )
    }
}

private fun DrawScope.drawPortraitArrow(
    from: Offset,
    to: Offset,
    paired: Boolean,
    alpha: Float,
) {
    val sameRow = abs(to.y - from.y) < HEAP_BOX_HALF_HEIGHT
    val bend = if (paired) 18f else 0f
    val start: Offset
    val end: Offset
    if (sameRow) {
        val direction = if (to.x > from.x) 1f else -1f
        start = Offset(from.x + direction * HEAP_BOX_HALF_WIDTH, from.y - bend)
        end = Offset(to.x - direction * (HEAP_BOX_HALF_WIDTH + GAP), to.y - bend)
    } else {
        val direction = if (to.y > from.y) 1f else -1f
        start = Offset(from.x + bend, from.y + direction * HEAP_BOX_HALF_HEIGHT)
        end = Offset(to.x + bend, to.y - direction * (HEAP_BOX_HALF_HEIGHT + GAP))
    }
    val control = Offset((start.x + end.x) / 2f + bend, (start.y + end.y) / 2f)
    val path =
        Path().apply {
            moveTo(start.x, start.y)
            quadraticTo(control.x, control.y, end.x, end.y)
        }
    drawPath(path, Palette.White, alpha = alpha, style = Stroke(5f, cap = StrokeCap.Round))
    val angle = atan2(end.y - control.y, end.x - control.x)
    listOf(angle - 0.5f, angle + 0.5f).forEach {
        drawLine(
            Palette.White,
            end,
            end - Offset(HEAD * cos(it), HEAD * sin(it)),
            strokeWidth = 5f,
            cap = StrokeCap.Round,
            alpha = alpha,
        )
    }
}
