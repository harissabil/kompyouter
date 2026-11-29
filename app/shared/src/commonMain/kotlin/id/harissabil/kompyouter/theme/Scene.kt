package id.harissabil.kompyouter.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntSize

const val SCENE_WIDTH = 1280f
const val SCENE_HEIGHT = 720f

data class SceneFit(
    val scale: Float,
    val offset: Offset,
)

fun sceneFit(size: Size): SceneFit {
    val scale = minOf(size.width / SCENE_WIDTH, size.height / SCENE_HEIGHT)
    return SceneFit(scale, Offset((size.width - SCENE_WIDTH * scale) / 2, (size.height - SCENE_HEIGHT * scale) / 2))
}

fun sceneFit(size: IntSize): SceneFit = sceneFit(Size(size.width.toFloat(), size.height.toFloat()))

fun DrawScope.inScene(draw: DrawScope.() -> Unit) {
    val fit = sceneFit(size)
    drawRect(Palette.Ink)
    withTransform({
        translate(fit.offset.x, fit.offset.y)
        scale(fit.scale, fit.scale, Offset.Zero)
    }) {
        clipRect(0f, 0f, SCENE_WIDTH, SCENE_HEIGHT) { draw() }
    }
}
