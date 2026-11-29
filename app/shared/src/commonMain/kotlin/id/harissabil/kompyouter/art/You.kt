package id.harissabil.kompyouter.art

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.inkOval
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.svgPath

const val YOU_WIDTH = 96f
const val YOU_HEIGHT = 120f

private const val ARROW_TIP_X = 14f
private const val ARROW_TIP_Y = 8f
const val YOU_CURSOR_HEIGHT = 72f

private val arrow = svgPath("M14 8 L14 96 L36 76 L52 110 L70 102 L54 70 L84 70 Z")

fun DrawScope.drawYouCursor(tip: Offset) {
    val scale = YOU_CURSOR_HEIGHT / YOU_HEIGHT
    drawYouArrow(Offset(tip.x - ARROW_TIP_X * scale, tip.y - ARROW_TIP_Y * scale), YOU_CURSOR_HEIGHT, tiltDegrees = 0f)
}

fun DrawScope.drawYouArrow(
    topLeft: Offset,
    size: Float,
    tiltDegrees: Float,
) {
    translate(topLeft.x, topLeft.y) {
        scale(size / YOU_HEIGHT, Offset.Zero) {
            rotate(tiltDegrees, Offset(YOU_WIDTH / 2, YOU_HEIGHT / 2)) {
                inkPath(arrow, Palette.White, Ink.BOLD)
                inkOval(30f, 46f, 5f, 8f, Palette.Ink)
                inkOval(46f, 52f, 5f, 8f, Palette.Ink)
            }
        }
    }
}
