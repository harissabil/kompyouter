package id.harissabil.kompyouter.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import kotlin.math.roundToInt

fun Modifier.stageBounds(
    viewport: Viewport,
    bounds: Rect,
): Modifier =
    layout { measurable, _ ->
        val width = (bounds.width * viewport.scale).roundToInt().coerceAtLeast(0)
        val height = (bounds.height * viewport.scale).roundToInt().coerceAtLeast(0)
        val placeable = measurable.measure(Constraints.fixed(width, height))
        layout(width, height) {
            placeable.place(
                (viewport.offset.x + bounds.left * viewport.scale).roundToInt(),
                (viewport.offset.y + bounds.top * viewport.scale).roundToInt(),
            )
        }
    }
