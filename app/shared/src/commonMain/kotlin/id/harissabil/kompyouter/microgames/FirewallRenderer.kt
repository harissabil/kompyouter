package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import id.harissabil.kompyouter.core.microgames.network.Disguise
import id.harissabil.kompyouter.core.microgames.network.FirewallRound
import id.harissabil.kompyouter.core.microgames.network.Flight
import id.harissabil.kompyouter.core.microgames.network.Incoming
import id.harissabil.kompyouter.core.microgames.network.Visitor
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.easeOut
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.progress
import id.harissabil.kompyouter.theme.shake
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val houseRoof = svgPath("M-62 0 L0 -54 L62 0 Z")
private val speedLines = svgPath("M130 300 H190 M110 410 H180 M160 490 H220")
private val tilts = listOf(-8f, 10f, 6f, -4f, 7f, -6f, 4f)

fun DrawScope.drawFirewall(
    round: FirewallRound,
    screen: Rect,
    effectsMillis: Long,
    reduceMotion: Boolean,
) {
    drawDocksNight(screen)
    drawRect(Palette.Deck, Offset(screen.left, 530f), Size(screen.width, 34f))
    drawRect(Palette.Ink, Offset(screen.left, 527f), Size(screen.width, Ink.REGULAR))
    drawRect(Palette.Ink, Offset(screen.left, 561f), Size(screen.width, Ink.REGULAR))
    translate(1130f, 440f) {
        scale(0.8f, Offset.Zero) {
            inkPath(houseRoof, Palette.Copper, 7f)
            inkRect(-52f, 0f, 104f, 84f, Palette.Cream, 7f)
            inkRect(-22f, 20f, 44f, 64f, Palette.PaxBlue, Ink.REGULAR, radius = 4f)
            drawCircle(Palette.Ink, 10f, Offset(0f, 42f))
        }
    }
    val breach = round.incoming.firstOrNull { it.visitor is Visitor.Spiky && it.flight is Flight.Arrived }
    val breachMillis = (breach?.flight as? Flight.Arrived)?.atMillis
    val quake =
        if (breachMillis != null &&
            !reduceMotion
        ) {
            shake(effectsMillis - breachMillis, 8f, Motion.WRONG_SHAKE_MILLIS)
        } else {
            0f
        }
    translate(quake, 0f) {
        drawWall(
            flashing =
                breachMillis != null && effectsMillis - breachMillis < Motion.WRONG_SHAKE_MILLIS,
        )
    }
    drawPath(speedLines, Palette.Cream, alpha = 0.4f, style = Stroke(6f, cap = StrokeCap.Round))
    round.incoming.forEachIndexed { index, packet ->
        drawIncoming(packet, Offset(round.xOf(packet), packet.laneY), index, effectsMillis, reduceMotion)
    }
}

private fun DrawScope.drawWall(flashing: Boolean) {
    val brick = if (flashing) Palette.GlitchPink else Palette.Brick
    repeat(7) { row ->
        repeat(3) { column ->
            inkRect(880f + column * 72f, 230f + row * 44f, 70f, 42f, brick, 5f, radius = 4f)
        }
    }
    inkRect(866f, 214f, 236f, 20f, Palette.WallCap, 5f, radius = 6f)
}

fun DrawScope.drawIncoming(
    packet: Incoming,
    center: Offset,
    index: Int,
    effectsMillis: Long,
    reduceMotion: Boolean,
) {
    val tilt = tilts[index % tilts.size]
    val x = center.x
    val y =
        center.y +
            if (reduceMotion) 0f else bob(effectsMillis + packet.spawnAtMillis, 4f, Motion.BOB_PERIOD_MILLIS / 2)
    when (val flight = packet.flight) {
        Flight.Waiting, is Flight.Arrived -> {
            Unit
        }

        Flight.Flying -> {
            drawVisitor(packet.visitor, Offset(x, y), tilt, 1f)
        }

        is Flight.Blocked -> {
            val since = effectsMillis - flight.atMillis
            val t = progress(since, Motion.PARTICLE_MILLIS)
            if (t < 1f) {
                drawVisitor(packet.visitor, Offset(x, y), tilt, 1f - easeOut(t))
                drawCircle(Palette.Cream, 78f * (0.6f + 0.4f * t), Offset(x, y), alpha = 1f - t, style = Stroke(6f))
                if (!reduceMotion) {
                    repeat(6) { spark ->
                        val angle = spark * PI.toFloat() / 3f
                        val distance = 90f * easeOut(t)
                        val half = 7f * (1f - t)
                        val center = Offset(x + cos(angle) * distance, y + sin(angle) * distance)
                        drawRect(Palette.GlitchPink, center - Offset(half, half), Size(half * 2, half * 2))
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawVisitor(
    visitor: Visitor,
    center: Offset,
    tilt: Float,
    size: Float,
) {
    if (size <= 0f) return
    when (visitor) {
        is Visitor.Friend -> {
            drawLetter(visitor.mark, center, tilt, size)
        }

        is Visitor.Spiky -> {
            when (visitor.disguise) {
                Disguise.None -> drawSpikyPacket(center, tilt, size * 0.95f)
                Disguise.Envelope -> scale(size, center) { drawDisguisedPacket(center, tilt) }
            }
        }
    }
}
