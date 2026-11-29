package id.harissabil.kompyouter.theme

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.util.lerp

private const val SLANT = 220f
private const val STRIPE_GAP = 46f
private const val STRIPE_WIDTH = 26f

fun DrawScope.drawStripeWipe(
    screen: Rect,
    progress: Float,
    color: Color,
    reduceMotion: Boolean,
) {
    if (progress <= 0f || progress >= 2f) return
    if (reduceMotion) {
        drawRect(color, screen.topLeft, screen.size, alpha = if (progress < 1f) progress else 2f - progress)
        return
    }
    val travel = screen.width + SLANT * 2 + STRIPE_GAP * 3
    val covering = progress < 1f
    val edge = screen.left - SLANT + travel * (if (covering) progress else progress - 1f)
    val from = if (covering) screen.left - SLANT - travel else edge
    val to = if (covering) edge else screen.right + SLANT + travel
    drawPath(slanted(from, to, screen), color)
    val leading = if (covering) to else from
    repeat(3) { index ->
        val offset = (index + 1) * STRIPE_GAP * if (covering) 1f else -1f
        val stripeStart = leading + offset - STRIPE_WIDTH / 2
        drawPath(slanted(stripeStart, stripeStart + STRIPE_WIDTH * lerp(1f, 0.4f, index / 2f), screen), color)
    }
    drawPath(slanted(leading - 4f, leading + 4f, screen), Palette.Ink)
}

private fun slanted(
    left: Float,
    right: Float,
    screen: Rect,
): Path =
    Path().apply {
        moveTo(left, screen.bottom)
        lineTo(right, screen.bottom)
        lineTo(right + SLANT, screen.top)
        lineTo(left + SLANT, screen.top)
        close()
    }
