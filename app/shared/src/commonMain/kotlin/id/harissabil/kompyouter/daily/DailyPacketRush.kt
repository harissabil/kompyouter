package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.util.lerp
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.microgames.network.Belt
import id.harissabil.kompyouter.core.microgames.network.House
import id.harissabil.kompyouter.core.microgames.network.Packet
import id.harissabil.kompyouter.core.microgames.network.PacketRushRound
import id.harissabil.kompyouter.microgames.drawCargo
import id.harissabil.kompyouter.microgames.drawHouse
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.abs
import kotlin.math.atan2

private const val BELT_X = 220f
private const val BELT_TOP = 150f
private const val JUNCTION_Y = 530f
private const val HOUSE_SCALE = 0.62f
private const val PACKET_SIZE = 0.8f
private val threeSpots = listOf(Offset(80f, 690f), Offset(220f, 740f), Offset(360f, 690f))
private val fourSpots = listOf(Offset(62f, 650f), Offset(160f, 745f), Offset(280f, 745f), Offset(378f, 650f))
private val tilts = listOf(-6f, 5f, -10f, 4f, -3f, 7f)

private fun PacketRushRound.spots(): List<Offset> = if (houses.size == 3) threeSpots else fourSpots

private fun beltY(x: Float): Float =
    BELT_TOP + (x - Belt.SPAWN_X) / (Belt.STOP_X - Belt.SPAWN_X) * (JUNCTION_Y - BELT_TOP)

fun DrawScope.drawDailyPacketRush(
    round: PacketRushRound,
    screen: Rect,
    effectsMillis: Long,
    reduceMotion: Boolean,
) {
    drawRect(Palette.DocksNight, screen.topLeft, screen.size)
    drawDots(screen, 34f, 2f, Palette.DocksNightDot, Offset.Zero)
    drawRect(Palette.DocksDeep, Offset(screen.left, 600f), Size(screen.width, screen.bottom - 600f))
    inkRect(
        BELT_X - 30f,
        screen.top - 20f,
        60f,
        JUNCTION_Y - screen.top + 20f,
        Palette.DocksBelt,
        Ink.BOLD,
        radius = 12f,
    )
    var wheel = 180f
    while (wheel < JUNCTION_Y) {
        inkCircle(BELT_X, wheel, 12f, Palette.Copper, Ink.BOLD)
        wheel += 80f
    }
    inkRect(BELT_X - 70f, JUNCTION_Y - 30f, 140f, 70f, Palette.Case, Ink.BOLD, radius = 14f)
    val spots = round.spots()
    spots.forEach { spot ->
        inkLine(
            svgPath("M$BELT_X ${JUNCTION_Y + 40f} L${spot.x} ${spot.y - 60f}"),
            Ink.HEAVY,
            Palette.Cream,
            dashes = floatArrayOf(4f, 22f),
        )
    }
    round.houses.forEachIndexed { index, house ->
        val arrival =
            round.packets
                .filterIsInstance<Packet.Delivered>()
                .filter {
                    it.house == house
                }.maxByOrNull { it.deliveredAtMillis }
        val spot = spots[index]
        scale(HOUSE_SCALE, spot) {
            drawHouse(House(house.mark, ScenePoint(spot.x, spot.y)), arrival, effectsMillis, reduceMotion)
        }
    }
    round.packets.forEachIndexed { index, packet ->
        val tilt = tilts[index % tilts.size]
        val at =
            when (packet) {
                is Packet.Riding -> {
                    Offset(BELT_X, beltY(packet.x))
                }

                is Packet.Flying -> {
                    val target = spots[round.houses.indexOf(packet.house)]
                    val t =
                        ((round.elapsedMillis - packet.launchedAtMillis).toFloat() / Belt.FLIGHT_MILLIS).coerceIn(
                            0f,
                            1f,
                        )
                    Offset(lerp(BELT_X, target.x, t), lerp(beltY(packet.fromX), target.y - 40f, t))
                }

                is Packet.Waiting, is Packet.Delivered, is Packet.Dropped, is Packet.Blocked -> {
                    null
                }
            }
        at?.let { drawCargo(packet.cargo, it, tilt, PACKET_SIZE) }
    }
}

fun dailyPacketRushSwipe(
    round: PacketRushRound,
    from: Offset,
    to: Offset,
): Gesture? {
    if (to.y < from.y) return null
    val angle = atan2(to.y - from.y, to.x - from.x)
    val junction = Offset(BELT_X, JUNCTION_Y)
    val index =
        round.spots().indices.minBy { index ->
            val spot = round.spots()[index]
            abs(angle - atan2(spot.y - junction.y, spot.x - junction.x))
        }
    val house = round.houses[index].center
    return Gesture.Swipe(Belt.JUNCTION, ScenePoint(house.x, house.y))
}
