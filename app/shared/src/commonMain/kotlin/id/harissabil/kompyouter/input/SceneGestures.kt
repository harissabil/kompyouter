package id.harissabil.kompyouter.input

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.theme.Viewport

private const val SWIPE_DISTANCE = 40f

fun Modifier.sceneGestures(
    viewport: Viewport,
    onGesture: (Gesture) -> Unit,
    onDrag: (from: Offset, at: Offset?) -> Unit,
): Modifier =
    pointerInput(viewport, onGesture, onDrag) {
        fun stage(position: Offset) = (position - viewport.offset) / viewport.scale
        awaitEachGesture {
            val down = awaitFirstDown()
            val from = stage(down.position)
            var at = from
            do {
                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                at = stage(change.position)
                onDrag(from, at)
            } while (change.pressed)
            onDrag(from, null)
            val start = ScenePoint(from.x, from.y)
            val tapped = (at - from).getDistance() < SWIPE_DISTANCE
            val gesture = if (tapped) Gesture.Tap(start) else Gesture.Swipe(start, ScenePoint(at.x, at.y))
            onGesture(gesture)
        }
    }
