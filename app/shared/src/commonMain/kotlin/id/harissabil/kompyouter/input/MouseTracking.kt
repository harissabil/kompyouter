package id.harissabil.kompyouter.input

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import id.harissabil.kompyouter.theme.Viewport

fun Modifier.mouseTracking(
    viewport: Viewport,
    onMove: (Offset?) -> Unit,
): Modifier =
    pointerInput(viewport, onMove) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.first()
                when {
                    change.type != PointerType.Mouse -> onMove(null)
                    event.type == PointerEventType.Exit -> onMove(null)
                    else -> onMove((change.position - viewport.offset) / viewport.scale)
                }
            }
        }
    }
