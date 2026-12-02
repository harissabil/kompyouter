package id.harissabil.kompyouter.core.microgames.memory

import id.harissabil.kompyouter.core.game.ScenePoint
import kotlin.math.abs

data class HeapBox(
    val name: String,
    val center: ScenePoint,
)

data class Pointer(
    val from: Int,
    val to: Int,
)

data class Heap(
    val boxes: List<HeapBox>,
    val pointers: List<Pointer>,
) {
    fun reachable(): Set<Int> {
        val seen = mutableSetOf(ROOT)
        var frontier = listOf(ROOT)
        while (frontier.isNotEmpty()) {
            frontier =
                pointers
                    .filter { it.from in frontier && it.to !in seen }
                    .map { it.to }
                    .distinct()
            seen += frontier
        }
        return seen
    }

    fun garbage(): Set<Int> = boxes.indices.toSet() - reachable()

    fun without(box: Int): Heap {
        fun shifted(index: Int) = if (index > box) index - 1 else index
        return Heap(
            boxes.filterIndexed { index, _ -> index != box },
            pointers.filter { it.from != box && it.to != box }.map { Pointer(shifted(it.from), shifted(it.to)) },
        )
    }

    fun boxAt(point: ScenePoint): Int? =
        boxes.indices.firstOrNull {
            it != ROOT &&
                abs(boxes[it].center.x - point.x) < BOX_HALF_WIDTH + HIT_MARGIN &&
                abs(boxes[it].center.y - point.y) < BOX_HALF_HEIGHT + HIT_MARGIN
        }

    companion object {
        const val ROOT = 0
        const val ROOT_NAME = "main"
        const val BOX_HALF_WIDTH = 75f
        const val BOX_HALF_HEIGHT = 35f
        private const val HIT_MARGIN = 12f
        val names = listOf("user", "cart", "items", "log", "old", "temp", "photo", "thumb", "cache")
    }
}
