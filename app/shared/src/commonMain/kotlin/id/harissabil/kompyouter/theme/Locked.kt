package id.harissabil.kompyouter.theme

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate

private const val TINT_ALPHA = 0.4f
private const val BADGE_RADIUS = 24f
private val shackle = svgPath("M-9 0 V-8 A9 9 0 0 1 9 -8 V0")

fun DrawScope.drawLockedLook(
    bounds: Rect,
    radius: Float,
) {
    drawRoundRect(Palette.InkSoft, bounds.topLeft, bounds.size, CornerRadius(radius), alpha = TINT_ALPHA)
    val badge = Offset(bounds.right - BADGE_RADIUS / 2, bounds.top + BADGE_RADIUS / 2)
    inkCircle(badge.x, badge.y, BADGE_RADIUS, Palette.Cream, Ink.REGULAR)
    translate(badge.x, badge.y + 2f) {
        inkLine(shackle, Ink.THIN)
        inkRect(-12f, -2f, 24f, 16f, Palette.Ink, Ink.HAIRLINE, radius = 3f)
    }
}
