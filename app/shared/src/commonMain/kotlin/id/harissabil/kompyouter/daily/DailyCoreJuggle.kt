package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.microgames.os.CoreJuggleRound
import id.harissabil.kompyouter.core.microgames.os.Kitchen
import id.harissabil.kompyouter.core.microgames.os.KitchenLayout
import id.harissabil.kompyouter.microgames.drawKitchen
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.inkRect
import kotlin.math.hypot

private const val FIT = 0.75f
private const val STOVE_Y = 270f
private const val TOUCH_RADIUS = 62f
private val grid = listOf(Offset(125f, 460f), Offset(315f, 460f), Offset(125f, 660f), Offset(315f, 660f))
private val twoStoves = listOf(130f, 310f)
private val threeStoves = listOf(80f, 220f, 360f)

private fun unscaled(point: Offset): ScenePoint = ScenePoint(point.x / FIT, point.y / FIT)

private fun Kitchen.portrait(): Kitchen {
    val stoves = if (layout.stoves.size == 2) twoStoves else threeStoves
    return copy(
        layout =
            KitchenLayout(
                seats = layout.seats.indices.map { unscaled(grid[it]) },
                stoves = stoves.map { unscaled(Offset(it, STOVE_Y)) },
            ),
    )
}

fun DrawScope.drawDailyCoreJuggle(
    round: CoreJuggleRound,
    screen: Rect,
    idleMillis: Long,
) {
    drawRect(Palette.DinerMint, screen.topLeft, screen.size)
    drawDots(screen, 26f, 3f, Palette.DinerMintDot, Offset.Zero)
    inkRect(screen.left - 10f, STOVE_Y + 30f, screen.width + 20f, 60f, Palette.Counter, 8f)
    inkRect(screen.left - 10f, STOVE_Y + 30f, screen.width + 20f, 18f, Palette.SchedOrange, 8f)
    scale(FIT, Offset.Zero) { drawKitchen(round.kitchen.portrait(), round.elapsedMillis, idleMillis) }
}

fun dailyCoreJuggleTap(
    round: CoreJuggleRound,
    at: Offset,
): Gesture? {
    val kitchen = round.kitchen
    return kitchen.waiting
        .map { it.seat }
        .filter { hypot(grid[it].x - at.x, grid[it].y - at.y) < TOUCH_RADIUS }
        .minByOrNull { hypot(grid[it].x - at.x, grid[it].y - at.y) }
        ?.let { Gesture.Tap(kitchen.layout.seats[it]) }
}
