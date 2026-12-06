package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.microgames.os.InterruptRound
import id.harissabil.kompyouter.microgames.drawDevice
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkOval
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.hypot

private const val TOUCH_RADIUS = 92f
private val ring = listOf(Offset(110f, 250f), Offset(330f, 250f), Offset(330f, 650f), Offset(110f, 650f))
private val frown = svgPath("M-14 16 Q0 4 14 16")
private val panArm = svgPath("M56 0 L100 50")
private val steam = svgPath("M-40 -96 q10 -16 0 -30 M0 -100 q10 -16 0 -30 M40 -96 q10 -16 0 -30")

fun DrawScope.drawDailyInterrupt(
    round: InterruptRound,
    screen: Rect,
    idleMillis: Long,
) {
    val now = round.elapsedMillis
    drawRect(Palette.DinerMint, screen.topLeft, screen.size)
    drawDots(screen, 26f, 3f, Palette.DinerMintDot, Offset.Zero)
    inkRect(110f, 520f, 220f, 90f, Palette.RailGrey, 8f, radius = 12f)
    inkOval(220f, 520f, 90f, 18f, Palette.Pot, 7f)
    translate(220f, 420f) {
        drawPath(steam, Palette.White, alpha = 0.9f, style = Stroke(6f, cap = StrokeCap.Round))
        inkRect(-56f, -70f, 112f, 140f, Palette.SchedOrange, 8f, radius = 40f)
        inkOval(-18f, -20f, 8f, 12f, Palette.Ink)
        inkOval(18f, -20f, 8f, 12f, Palette.Ink)
        inkLine(frown, 6f)
        inkLine(panArm, 10f)
        inkOval(106f, 62f, 34f, 10f, Palette.Pot, 6f)
    }
    round.spots.forEachIndexed { index, spot ->
        val ringing = round.rings.firstOrNull { it.spot == index && it.ringing(now) }
        drawDevice(spot.device, ring[index], ringing?.left(now), idleMillis)
    }
}

fun dailyInterruptTap(
    round: InterruptRound,
    at: Offset,
): Gesture? =
    round.spots.indices
        .filter { hypot(ring[it].x - at.x, ring[it].y - at.y) < TOUCH_RADIUS }
        .minByOrNull { hypot(ring[it].x - at.x, ring[it].y - at.y) }
        ?.let { Gesture.Tap(round.spots[it].center) }
