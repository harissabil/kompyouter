package id.harissabil.kompyouter.input

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.toSize
import id.harissabil.kompyouter.core.game.Swipe
import id.harissabil.kompyouter.theme.stageScale

private const val SWIPE_DISTANCE = 40f

fun Modifier.sceneGestures(
    onTap: () -> Unit,
    onSwipe: (Swipe) -> Unit,
): Modifier =
    pointerInput(onTap, onSwipe) {
        awaitEachGesture {
            val down = awaitFirstDown()
            val scale = stageScale(size.toSize())
            var swiped = false
            do {
                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                val travel = (change.position - down.position) / scale
                if (!swiped && travel.getDistance() >= SWIPE_DISTANCE) {
                    swiped = true
                    onSwipe(Swipe(travel.x, travel.y))
                }
            } while (change.pressed)
            if (!swiped) onTap()
        }
    }
