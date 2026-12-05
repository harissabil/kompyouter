package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.microgames.network.Firewall
import id.harissabil.kompyouter.core.microgames.network.FirewallRound
import id.harissabil.kompyouter.core.microgames.network.Flight
import id.harissabil.kompyouter.core.microgames.network.Incoming
import id.harissabil.kompyouter.core.microgames.network.Visitor
import id.harissabil.kompyouter.microgames.drawIncoming
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.shake
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.hypot

private const val FALL_TOP = 150f
private const val FALL_BOTTOM = 570f
private const val FIRST_LANE = 250f
private const val LANE_STEP = 80f
private const val FIRST_COLUMN = 70f
private const val COLUMN_STEP = 100f
private const val PACKET_SCALE = 0.85f
private const val TOUCH_RADIUS = 72f
private const val WALL_TOP = 602f
private val stars =
    listOf(Offset(40f, 160f), Offset(300f, 230f), Offset(120f, 330f), Offset(400f, 120f), Offset(220f, 560f))
private val roof = svgPath("M-62 0 L0 -54 L62 0 Z")
private val mortar = svgPath("M0 35 H48 M24 0 V35")

private fun FirewallRound.place(packet: Incoming): Offset {
    val travelled = (xOf(packet) - Firewall.SPAWN_X) / (Firewall.WALL_X - Firewall.SPAWN_X)
    val column = (packet.laneY - FIRST_LANE) / LANE_STEP
    return Offset(FIRST_COLUMN + column * COLUMN_STEP, FALL_TOP + travelled * (FALL_BOTTOM - FALL_TOP))
}

fun DrawScope.drawDailyFirewall(
    round: FirewallRound,
    screen: Rect,
    effectsMillis: Long,
    reduceMotion: Boolean,
) {
    drawRect(Palette.DocksNight, screen.topLeft, screen.size)
    drawDots(screen, 34f, 2f, Palette.DocksNightDot, Offset.Zero)
    stars.forEach { drawCircle(Palette.Cream, 2.5f, it) }
    drawRect(Palette.DocksDeep, Offset(screen.left, 690f), Size(screen.width, screen.bottom - 690f))
    val breach =
        round.incoming.firstNotNullOfOrNull { packet ->
            (packet.flight as? Flight.Arrived)?.takeIf { packet.visitor is Visitor.Spiky }
        }
    val sinceBreach = breach?.let { effectsMillis - it.atMillis }
    val quake = if (sinceBreach != null && !reduceMotion) shake(sinceBreach, 8f, Motion.WRONG_SHAKE_MILLIS) else 0f
    val brick =
        if (sinceBreach != null &&
            sinceBreach < Motion.WRONG_SHAKE_MILLIS
        ) {
            Palette.GlitchPink
        } else {
            Palette.Brick
        }
    translate(quake, 0f) {
        repeat(8) { column ->
            val left = 10f + column * 54f
            inkRect(left, WALL_TOP, 48f, 70f, brick, 5f)
            translate(left, WALL_TOP) { inkLine(mortar, 3f) }
        }
        inkRect(screen.left - 10f, 672f, screen.width + 20f, 22f, Palette.InkSoft, Ink.REGULAR)
    }
    drawHouse(Offset(120f, 780f), Palette.PaxBlue)
    drawHouse(Offset(320f, 780f), Palette.GlitchPink)
    round.incoming.forEachIndexed { index, packet ->
        val center = round.place(packet)
        scale(PACKET_SCALE, center) { drawIncoming(packet, center, index, effectsMillis, reduceMotion) }
    }
}

private fun DrawScope.drawHouse(
    at: Offset,
    door: Color,
) {
    translate(at.x, at.y) {
        scale(0.6f, Offset.Zero) {
            inkPath(roof, Palette.Copper, 7f)
            inkRect(-52f, 0f, 104f, 84f, Palette.Cream, 7f)
            inkRect(-22f, 20f, 44f, 64f, door, Ink.REGULAR, radius = 4f)
        }
    }
}

fun dailyFirewallTap(
    round: FirewallRound,
    at: Offset,
): Gesture? =
    round.incoming
        .filter { it.flight == Flight.Flying }
        .map { it to round.place(it) }
        .filter { (_, place) -> hypot(place.x - at.x, place.y - at.y) < TOUCH_RADIUS }
        .minByOrNull { (_, place) -> hypot(place.x - at.x, place.y - at.y) }
        ?.let { (packet, _) -> Gesture.Tap(ScenePoint(round.xOf(packet), packet.laneY)) }
