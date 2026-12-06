package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.util.lerp
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.microgames.MicrogamePlay
import id.harissabil.kompyouter.core.microgames.PacketRushPlay
import id.harissabil.kompyouter.core.microgames.network.Belt
import id.harissabil.kompyouter.core.microgames.network.Cargo
import id.harissabil.kompyouter.core.microgames.network.House
import id.harissabil.kompyouter.core.microgames.network.Packet
import id.harissabil.kompyouter.core.microgames.network.PacketRush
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

private const val BELT_X = 220f
private const val BELT_TOP = 150f
private const val JUNCTION_Y = 530f
private const val HOUSE_SCALE = 0.62f
private const val PACKET_SIZE = 0.8f
private val spots = listOf(Offset(72f, 640f), Offset(220f, 750f), Offset(368f, 640f))
private val tilts = listOf(-6f, 5f, -10f, 4f, -3f, 7f)

fun portraitStart(play: MicrogamePlay<*>): MicrogamePlay<*> =
    if (play is PacketRushPlay) PacketRushPlay(threeHouses(play.round)) else play

private fun threeHouses(round: PacketRushRound): PacketRushRound {
    val marks = round.houses.take(spots.size).map(House::mark)
    return round.copy(
        houses = marks.zip(PacketRush.threeHouses, ::House),
        packets =
            round.packets.filterIsInstance<Packet.Waiting>().mapIndexed { index, packet ->
                val cargo = packet.cargo
                if (cargo is Cargo.Letter &&
                    cargo.mark !in marks
                ) {
                    packet.copy(cargo = Cargo.Letter(marks[index % marks.size]))
                } else {
                    packet
                }
            },
    )
}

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
    val dx = to.x - from.x
    val dy = to.y - from.y
    val index =
        when {
            abs(dx) > abs(dy) && dx < 0f -> 0
            abs(dx) > abs(dy) -> 2
            dy > 0f -> 1
            else -> return null
        }
    val house = round.houses[index].center
    return Gesture.Swipe(Belt.JUNCTION, ScenePoint(house.x, house.y))
}
