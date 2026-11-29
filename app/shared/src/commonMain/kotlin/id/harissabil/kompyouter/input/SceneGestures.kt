package id.harissabil.kompyouter.input

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import id.harissabil.kompyouter.core.game.Swipe
import id.harissabil.kompyouter.theme.Viewport

private const val SWIPE_DISTANCE = 40f

fun Modifier.sceneGestures(
    viewport: Viewport,
    onTap: (Offset) -> Unit,
    onSwipe: (Swipe) -> Unit,
): Modifier =
    pointerInput(viewport, onTap, onSwipe) {
        awaitEachGesture {
            val down = awaitFirstDown()
            var swiped = false
            do {
                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                val travel = (change.position - down.position) / viewport.scale
                if (!swiped && travel.getDistance() >= SWIPE_DISTANCE) {
                    swiped = true
                    onSwipe(Swipe(travel.x, travel.y))
                }
            } while (change.pressed)
            if (!swiped) onTap((down.position - viewport.offset) / viewport.scale)
        }
    }
