package id.harissabil.kompyouter.input

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import id.harissabil.kompyouter.theme.Viewport

fun Modifier.touchPoints(
    viewport: Viewport,
    onTouch: (Offset) -> Unit,
): Modifier =
    pointerInput(viewport, onTouch) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.first()
                if (event.type == PointerEventType.Press && change.type == PointerType.Touch) {
                    onTouch((change.position - viewport.offset) / viewport.scale)
                }
            }
        }
    }
