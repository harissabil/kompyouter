package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.util.lerp
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.microgames.network.House
import id.harissabil.kompyouter.core.microgames.network.Mark
import id.harissabil.kompyouter.core.microgames.network.Packet
import id.harissabil.kompyouter.core.microgames.network.PacketRush
import id.harissabil.kompyouter.core.microgames.network.PacketRushRound
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.easeOut
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.progress
import id.harissabil.kompyouter.theme.shake
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sign
import kotlin.math.sin

private const val BELT_TOP = 372f
private const val PACKET_WIDTH = 100f
private const val PACKET_HEIGHT = 70f
private val packetCenterY = BELT_TOP - PACKET_HEIGHT / 2 - 2f
private const val PARTICLE_COUNT = 5
private val packetTilts = listOf(-6f, 5f, -10f, 4f, -3f, 7f)

private val stars =
    listOf(Offset(120f, 70f) to 3f, Offset(300f, 40f) to 2f, Offset(520f, 90f) to 3f) +
        listOf(Offset(760f, 50f) to 2f, Offset(980f, 80f) to 3f, Offset(1180f, 40f) to 2f)
private val junctionSlot = svgPath("M630 310 V430")
private val roof = svgPath("M0 60 L70 0 L140 60 Z")
private val packetFlap = svgPath("M4 6 L50 40 L96 6")

private const val WAVE_LENGTH = 640f
private const val SHORE_Y = 560f
private const val WATER_Y = 520f

fun DrawScope.drawPacketRush(
    round: PacketRushRound,
    screen: Rect,
    effectsMillis: Long,
    reduceMotion: Boolean,
) {
    drawNightDocks(screen)
    round.houses.forEach { drawRoute(it) }
    round.houses.forEach { house ->
        val arrival =
            round.packets
                .filterIsInstance<Packet.Delivered>()
                .filter {
                    it.house == house
                }.maxByOrNull { it.deliveredAtMillis }
        drawHouse(house, arrival, effectsMillis, reduceMotion)
    }
    round.packets.forEachIndexed { index, packet ->
        drawPacket(packet, packetTilts[index % packetTilts.size], round, screen)
    }
}

private fun DrawScope.drawNightDocks(screen: Rect) {
    drawRect(Palette.DocksSky, screen.topLeft, screen.size)
    stars.forEach { (center, radius) -> drawCircle(Palette.Cream, radius, center) }
    inkCircle(1110f, 110f, 46f, Palette.Cream, 7f)
    drawCircle(Palette.Case, 9f, Offset(1094f, 98f))
    drawCircle(Palette.Case, 6f, Offset(1124f, 126f))
    drawRect(Palette.DocksWater, Offset(screen.left, WATER_Y), Size(screen.width, screen.bottom - WATER_Y))
    inkPath(shore(screen), Palette.DocksShore, Ink.REGULAR)
    val beltStart = minOf(0f, screen.left - 20f)
    inkRect(beltStart, BELT_TOP, 620f - beltStart, 54f, Palette.DocksBelt, Ink.BOLD, radius = 12f)
    var wheelX = 40f - floor((40f - beltStart) / 80f) * 80f
    while (wheelX <= 600f) {
        inkCircle(wheelX, 399f, 14f, Palette.Copper, Ink.BOLD)
        wheelX += 80f
    }
    inkRect(590f, 300f, 80f, 140f, Palette.Case, Ink.BOLD, radius = 14f)
    inkLine(junctionSlot, Ink.REGULAR, dashes = floatArrayOf(4f, 16f))
}

private fun shore(screen: Rect): Path {
    val start = floor(screen.left / WAVE_LENGTH) * WAVE_LENGTH - WAVE_LENGTH
    return Path().apply {
        moveTo(start, SHORE_Y)
        var x = start
        while (x <= screen.right) {
            quadraticTo(x + 160f, SHORE_Y - 20f, x + 320f, SHORE_Y)
            quadraticTo(x + 480f, SHORE_Y + 20f, x + WAVE_LENGTH, SHORE_Y)
            x += WAVE_LENGTH
        }
        lineTo(x, screen.bottom + Ink.HEAVY)
        lineTo(start, screen.bottom + Ink.HEAVY)
        close()
    }
}

private fun DrawScope.drawRoute(house: House) {
    val rise = (house.center.y - PacketRush.JUNCTION.y).sign * 20f
    val start = Offset(680f, PacketRush.JUNCTION.y + rise)
    val end = Offset(house.center.x - 80f, house.center.y + 6f)
    val control = Offset(lerp(start.x, end.x, 0.45f), lerp(start.y, end.y, 0.55f))
    val route =
        Path().apply {
            moveTo(start.x, start.y)
            quadraticTo(control.x, control.y, end.x, end.y)
        }
    inkLine(route, Ink.HEAVY, Palette.Cream, dashes = floatArrayOf(4f, 22f))
}

private fun DrawScope.drawHouse(
    house: House,
    arrival: Packet.Delivered?,
    effectsMillis: Long,
    reduceMotion: Boolean,
) {
    val since = arrival?.let { effectsMillis - it.deliveredAtMillis } ?: Long.MAX_VALUE
    val wrong = arrival != null && arrival.mark != house.mark
    val pop =
        if (arrival == null || wrong || reduceMotion) {
            1f
        } else {
            1f + 0.15f * sin(PI.toFloat() * progress(since, Motion.ACTION_POP_MILLIS))
        }
    val nudge = if (wrong && !reduceMotion) shake(since, 6f, Motion.WRONG_SHAKE_MILLIS) else 0f
    val flashing = wrong && since < Motion.WRONG_SHAKE_MILLIS
    val pivot = Offset(house.center.x, house.center.y + 78f)
    translate(nudge, 0f) {
        scale(pop, pivot) {
            translate(house.center.x - 70f, house.center.y - 78f) {
                inkPath(roof, Palette.Copper, Ink.BOLD)
                inkRect(10f, 60f, 120f, 96f, if (flashing) Palette.GlitchPink else Palette.Cream, Ink.BOLD)
                inkRect(48f, 96f, 44f, 60f, markColor(house.mark), Ink.BOLD, radius = 6f)
                drawMark(house.mark, Offset(70f, 122f), 12f)
            }
        }
    }
    if (!wrong && !reduceMotion && since < Motion.PARTICLE_MILLIS) drawParticles(doorOf(house.center), since)
}

private fun DrawScope.drawParticles(
    origin: Offset,
    since: Long,
) {
    val t = progress(since, Motion.PARTICLE_MILLIS)
    repeat(PARTICLE_COUNT) { index ->
        val angle = -PI.toFloat() / 2 + (index - (PARTICLE_COUNT - 1) / 2f) * 0.55f
        val distance = 70f * easeOut(t)
        val center = origin + Offset(cos(angle) * distance, sin(angle) * distance + 60f * t * t)
        val half = 7f * (1f - t)
        drawRect(Palette.PaxBlue, center - Offset(half, half), Size(half * 2, half * 2))
    }
}

private fun DrawScope.drawPacket(
    packet: Packet,
    tilt: Float,
    round: PacketRushRound,
    screen: Rect,
) {
    when (packet) {
        is Packet.Waiting, is Packet.Delivered -> {}

        is Packet.Riding -> {
            drawEnvelope(packet.mark, Offset(packet.x, packetCenterY), tilt, 1f, screen)
        }

        is Packet.Flying -> {
            val progress = ((round.elapsedMillis - packet.launchedAtMillis) / PacketRush.FLIGHT_MILLIS.toFloat())
            val door = doorOf(packet.house.center)
            val center = Offset(lerp(packet.fromX, door.x, progress), lerp(packetCenterY, door.y, progress))
            drawEnvelope(packet.mark, center, tilt * (1 - progress), lerp(1f, 0.45f, progress), screen)
        }
    }
}

private fun doorOf(houseCenter: ScenePoint) = Offset(houseCenter.x, houseCenter.y + 44f)

private fun DrawScope.drawEnvelope(
    mark: Mark,
    center: Offset,
    tilt: Float,
    size: Float,
    screen: Rect,
) {
    if (center.x < screen.left - PACKET_WIDTH || center.x > screen.right + PACKET_WIDTH) return
    rotate(tilt, center) {
        scale(size, center) {
            translate(center.x - PACKET_WIDTH / 2, center.y - PACKET_HEIGHT / 2) {
                inkRect(0f, 0f, PACKET_WIDTH, PACKET_HEIGHT, markColor(mark), 7f, radius = 10f)
                inkLine(packetFlap, 7f)
                drawMark(mark, Offset(50f, 56f), 9f)
            }
        }
    }
}

private fun DrawScope.drawMark(
    mark: Mark,
    center: Offset,
    half: Float,
) {
    val (x, y) = center
    when (mark) {
        Mark.Circle -> {
            inkCircle(x, y, half, Palette.Ink, Ink.THIN)
        }

        Mark.Square -> {
            inkRect(x - half, y - half, half * 2, half * 2, Palette.Ink, Ink.THIN)
        }

        Mark.Triangle -> {
            inkPath(
                Path().apply {
                    moveTo(x, y - half)
                    lineTo(x + half * 1.2f, y + half * 0.9f)
                    lineTo(x - half * 1.2f, y + half * 0.9f)
                    close()
                },
                Palette.Ink,
                Ink.THIN,
            )
        }

        Mark.Diamond -> {
            inkPath(
                Path().apply {
                    moveTo(x, y - half * 1.2f)
                    lineTo(x + half * 1.1f, y)
                    lineTo(x, y + half * 1.2f)
                    lineTo(x - half * 1.1f, y)
                    close()
                },
                Palette.Ink,
                Ink.THIN,
            )
        }
    }
}

private fun markColor(mark: Mark): Color =
    when (mark) {
        Mark.Triangle -> Palette.BitsyYellow
        Mark.Circle -> Palette.GlitchPink
        Mark.Square -> Palette.GlitchCyan
        Mark.Diamond -> Palette.KompyLime
    }
