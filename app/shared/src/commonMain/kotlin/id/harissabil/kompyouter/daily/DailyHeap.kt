package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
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
private const val PAIR_OFFSET = 9f
private const val CROSSING_COST = 10_000f
private val slotX = listOf(85f, 220f, 355f)
private val layerY = listOf(340f, 500f, 660f)
private val rootSeat = ScenePoint(PortraitStage.width / 2f, 200f)

private fun arrangements(count: Int): List<List<Float>> =
    if (count == 0) {
        listOf(emptyList())
    } else {
        arrangements(count - 1).flatMap { picked -> slotX.filter { it !in picked }.map { picked + it } }
    }

fun portraitSeats(
    heap: Heap,
    columns: List<Float>,
): List<ScenePoint> {
    val depth =
        heap.boxes.mapIndexed { index, box ->
            if (index == Heap.ROOT) -1 else columns.indices.minBy { abs(columns[it] - box.center.x) }
        }
    val layouts =
        columns.indices.fold(listOf(mapOf(Heap.ROOT to rootSeat.x))) { partial, layer ->
            val members = heap.boxes.indices.filter { depth[it] == layer }
            partial.flatMap { seats -> arrangements(members.size).map { slots -> seats + members.zip(slots) } }
        }
    val edges = heap.pointers.map { if (depth[it.from] < depth[it.to]) it.from to it.to else it.to to it.from }
    val best =
        layouts.minBy { x ->
            edges.sumOf { (upper, lower) ->
                edges.count { (otherUpper, otherLower) ->
                    depth[upper] == depth[otherUpper] &&
                        depth[lower] == depth[otherLower] &&
                        (x.getValue(upper) - x.getValue(otherUpper)) * (x.getValue(lower) - x.getValue(otherLower)) < 0f
                }
            } * CROSSING_COST +
                edges.sumOf { (upper, lower) -> abs(x.getValue(upper) - x.getValue(lower)).toDouble() }.toFloat()
        }
    return heap.boxes.indices.map { index ->
        if (index == Heap.ROOT) rootSeat else ScenePoint(best.getValue(index), layerY[depth[index]])
    }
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

private fun edgeDistance(unit: Offset): Float =
    minOf(
        HEAP_BOX_HALF_WIDTH / abs(unit.x),
        HEAP_BOX_HALF_HEIGHT / abs(unit.y),
    )

private fun DrawScope.drawPortraitArrow(
    from: Offset,
    to: Offset,
    paired: Boolean,
    alpha: Float,
) {
    val along = to - from
    val unit = along / along.getDistance()
    val side = if (paired) Offset(-unit.y, unit.x) * PAIR_OFFSET else Offset.Zero
    val start = from + unit * edgeDistance(unit) + side
    val end = to - unit * (edgeDistance(unit) + GAP) + side
    drawLine(Palette.White, start, end, strokeWidth = 5f, cap = StrokeCap.Round, alpha = alpha)
    val angle = atan2(unit.y, unit.x)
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
