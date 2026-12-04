package id.harissabil.kompyouter.scenes

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.translate
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.StickerTile
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath

private const val CHIP_WIDTH = 76f
private const val CHIP_HEIGHT = 52f
private val arrow = svgPath("M14 0 L0 13 L14 26 M0 13 H30")

fun backChipBounds(viewport: Viewport): Rect {
    val left = viewport.safe.left + 20f
    val top = viewport.safe.top + 10f
    return Rect(left, top, left + CHIP_WIDTH, top + CHIP_HEIGHT)
}

@Composable
fun BackChip(
    bounds: Rect,
    viewport: Viewport,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StickerTile(bounds, bounds.height / 2, viewport, onBack, modifier) {
        inkRect(bounds.left, bounds.top, bounds.width, bounds.height, Palette.Cream, Ink.REGULAR, bounds.height / 2)
        translate(bounds.center.x - 15f, bounds.center.y - 13f) { inkLine(arrow, Ink.REGULAR) }
    }
}
