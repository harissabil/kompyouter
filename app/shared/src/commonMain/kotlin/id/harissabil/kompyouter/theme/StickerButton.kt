package id.harissabil.kompyouter.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.rememberTextMeasurer

@Composable
fun StickerButton(
    label: String,
    labelSticker: Sticker,
    fill: Color,
    bounds: Rect,
    viewport: Viewport,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tiltDegrees: Float = 0f,
    primary: Boolean = false,
    focusRequester: FocusRequester = remember { FocusRequester() },
) {
    val measurer = rememberTextMeasurer()
    val radius = bounds.height / 2
    StickerTile(
        bounds = bounds,
        radius = radius,
        viewport = viewport,
        onClick = onClick,
        modifier = modifier,
        tiltDegrees = tiltDegrees,
        primary = primary,
        focusRequester = focusRequester,
    ) {
        inkRect(bounds.left, bounds.top, bounds.width, bounds.height, fill, Ink.BOLD, radius)
        drawSticker(measurer, label, labelSticker, bounds.center)
    }
}
