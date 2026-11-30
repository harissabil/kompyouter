package id.harissabil.kompyouter.input

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import id.harissabil.kompyouter.art.drawYouCursor
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.withStage

@Composable
fun Modifier.youCursor(
    viewport: Viewport,
    resting: DrawScope.() -> Unit = {},
): Modifier {
    var mouse by remember { mutableStateOf<Offset?>(null) }
    val onMouse = remember { { at: Offset? -> mouse = at } }
    return hiddenSystemCursor()
        .mouseTracking(viewport, onMouse)
        .drawWithContent {
            drawContent()
            withStage(viewport) {
                val at = mouse
                if (at == null) resting() else drawYouCursor(at)
            }
        }
}
