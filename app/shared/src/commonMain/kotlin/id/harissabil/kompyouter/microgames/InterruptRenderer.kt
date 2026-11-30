package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import id.harissabil.kompyouter.core.microgames.os.InterruptRound
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkOval
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath

private val frown = svgPath("M-14 16 Q0 4 14 16")
private val panArm = svgPath("M56 0 L120 60")
private val steam = svgPath("M-40 -96 q10 -16 0 -30 M0 -100 q10 -16 0 -30 M40 -96 q10 -16 0 -30")

fun DrawScope.drawInterrupt(
    round: InterruptRound,
    screen: Rect,
    idle: Long,
) {
    val now = round.elapsedMillis
    drawDinerBackdrop(screen)
    inkRect(460f, 440f, 360f, 120f, Palette.RailGrey, 8f, radius = 12f)
    inkOval(640f, 440f, 120f, 22f, Palette.Pot, 7f)
    translate(640f, 330f) {
        drawPath(steam, Palette.White, alpha = 0.9f, style = Stroke(6f, cap = StrokeCap.Round))
        inkRect(-56f, -70f, 112f, 140f, Palette.SchedOrange, 8f, radius = 40f)
        inkOval(-18f, -20f, 8f, 12f, Palette.Ink)
        inkOval(18f, -20f, 8f, 12f, Palette.Ink)
        inkLine(frown, 6f)
        inkLine(panArm, 10f)
        inkOval(130f, 76f, 40f, 12f, Palette.Pot, 6f)
    }
    round.spots.forEachIndexed { index, spot ->
        val ringing = round.rings.firstOrNull { it.spot == index && it.ringing(now) }
        drawDevice(spot.device, Offset(spot.center.x, spot.center.y), ringing?.left(now), idle)
    }
}
