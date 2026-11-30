package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.inkCircle
import kotlin.math.floor

private const val WATER_TOP = 560f
private const val WAVE_Y = 572f
private val nightStars = listOf(Offset(80f, 90f), Offset(300f, 200f), Offset(980f, 230f), Offset(1240f, 300f))

fun DrawScope.drawDocksNight(screen: Rect) {
    drawRect(Palette.DocksNight, screen.topLeft, screen.size)
    drawDots(screen, 34f, 2f, Palette.DocksNightDot, Offset.Zero)
    drawRect(Palette.DocksDeep, Offset(screen.left, WATER_TOP), Size(screen.width, screen.bottom - WATER_TOP))
    val start = floor(screen.left / 160f) * 160f
    val wave =
        Path().apply {
            moveTo(start, WAVE_Y)
            var x = start
            while (x < screen.right) {
                quadraticTo(x + 40f, WAVE_Y - 12f, x + 80f, WAVE_Y)
                quadraticTo(x + 120f, WAVE_Y + 12f, x + 160f, WAVE_Y)
                x += 160f
            }
        }
    drawPath(wave, Palette.CrashBlue, style = Stroke(5f))
    inkCircle(1150f, 150f, 44f, Palette.Cream, 7f)
    nightStars.forEach { drawCircle(Palette.Cream, 3f, it) }
}
