package id.harissabil.kompyouter.scenes

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import id.harissabil.kompyouter.art.SchedMood
import id.harissabil.kompyouter.art.drawGlitchPostmanFace
import id.harissabil.kompyouter.art.drawGlitchStanding
import id.harissabil.kompyouter.art.drawSched
import id.harissabil.kompyouter.art.drawYouStanding
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkOval
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sin

private const val CHECK = 45f
private val ticketLines = svgPath("M-20 -20 H20 M-20 -4 H14 M-20 12 H8")
private val swampTilts = listOf(-7f, 0f, 7f, -1f, 6f, -2f, 5f, -3f, 4f, -4f, 3f, -5f, 2f, -6f, 1f, -7f, 0f, 7f)
private val swampRows = listOf(200f, 210f, 220f)
private val scatteredTickets =
    listOf(Triple(240f, 470f, 20f), Triple(560f, 470f, -30f), Triple(300f, 470f, -60f), Triple(640f, 470f, 50f))
private val drumming = svgPath("M990 450 l-10 12 M1050 452 l10 12 M1110 452 l-10 12 M1170 450 l10 12")
private val flatMouth = svgPath("M-10 16 H10")
private val smileMouth = svgPath("M-12 12 Q0 24 12 12")
private val jamBlob = svgPath("M380 150 Q430 120 470 160 Q520 200 480 240 Q430 270 400 230 Q360 200 380 150 Z")
private val jamDrips = svgPath("M410 240 q0 30 -10 50 M460 236 q6 24 2 40")
private val spinArcs = svgPath("M180 500 q-40 -60 0 -120 M660 500 q40 -60 0 -120")
private val shakeGlass = svgPath("M-50 -110 L50 -110 L36 40 Q34 54 20 54 H-20 Q-34 54 -36 40 Z")
private val shakeRim = svgPath("M-44 -70 H44")
private val straw = svgPath("M20 -110 L60 -200")
private val steam = svgPath("M-30 -40 q10 -16 0 -30 M0 -44 q10 -16 0 -30 M30 -40 q10 -16 0 -30")
private val sitMarks = svgPath("M440 560 V600 M680 560 V600")
private val napkin = svgPath("M-70 -50 L70 -60 L80 50 L-80 60 Z")
private val napkinFold = svgPath("M-70 -50 L0 10 L70 -60")
private val shard = svgPath("M-34 -44 L30 -52 L48 6 L14 50 L-40 30 Z")
private val shardLines = svgPath("M-18 -28 L22 -34 M-20 -6 H30 M-24 16 L10 26")
private val shardSparkles = svgPath("M-60 -60 l14 14 M62 -60 l-14 14 M70 40 l-16 -6")
private val heroAnchor = Offset(139.9f, 319f)
private val swampAnchor = Offset(126.5f, 319f)
private val busyAnchor = Offset(133f, 319f)
private val youAnchor = Offset(56.5f, 292f)

private fun DrawScope.drawDinerRoom(screen: Rect) {
    drawRect(Palette.DinerMint, screen.topLeft, screen.size)
    drawDots(screen, 26f, 3f, Palette.DinerMintDot, Offset.Zero)
    drawRect(Palette.SchedOrange, Offset(screen.left, 0f), Size(screen.width, 22f))
    drawRect(Palette.White, Offset(screen.left, 560f), Size(screen.width, screen.bottom - 560f))
    var row = 0
    var y = 560f
    while (y < screen.bottom) {
        var column = floor(screen.left / CHECK).toInt()
        while (column * CHECK < screen.right) {
            if ((column + row) % 2 == 0) drawRect(Palette.Ink, Offset(column * CHECK, y), Size(CHECK, CHECK))
            column += 1
        }
        y += CHECK
        row += 1
    }
}

private fun DrawScope.drawPanelTicket(
    center: Offset,
    tilt: Float,
    scale: Float,
    fill: Color,
    alpha: Float = 1f,
) {
    translate(center.x, center.y) {
        rotate(tilt, Offset.Zero) {
            scale(scale, Offset.Zero) {
                drawRoundRect(fill.copy(alpha = alpha), Offset(-34f, -44f), Size(68f, 88f), CornerRadius(8f))
                drawRoundRect(Palette.Ink, Offset(-34f, -44f), Size(68f, 88f), CornerRadius(8f), style = Stroke(6f))
                inkLine(ticketLines, 5f)
            }
        }
    }
}

private fun DrawScope.drawCountertop(
    left: Float,
    top: Float,
    right: Float,
    height: Float,
    lip: Boolean,
) {
    inkRect(left, top, right - left, height, Palette.Counter, 8f)
    if (lip) inkRect(left, top, right - left, 24f, Palette.SchedOrange, 8f)
}

private fun DrawScope.drawPanStove(
    x: Float,
    sizzling: Boolean,
) {
    inkOval(x, 396f, 100f, 22f, Palette.Pot, 7f)
    if (sizzling) {
        inkOval(x, 382f, 64f, 14f, Palette.RailGrey, 6f)
        drawRoundRect(Palette.Ink, Offset(x + 56f, 374f), Size(60f, 12f), CornerRadius(6f))
        translate(x, 396f) { drawPath(steam, Palette.White, style = Stroke(6f, cap = StrokeCap.Round)) }
    } else {
        drawOval(Palette.RailGrey.copy(alpha = 0.6f), Offset(x - 64f, 368f), Size(128f, 28f))
        drawOval(Palette.Ink, Offset(x - 64f, 368f), Size(128f, 28f), style = Stroke(6f))
    }
}

private fun DrawScope.drawCustomerTable(
    left: Float,
    width: Float,
    seats: List<Pair<Float, Color>>,
    happy: Boolean,
) {
    inkRect(left, 470f, width, 22f, Palette.Counter, 6f, radius = 8f)
    inkRect(left + width / 2 - 8f, 492f, 16f, 60f, Palette.RailGrey, 5f)
    seats.forEach { (x, fill) ->
        translate(x, 420f) {
            inkCircle(0f, 0f, 38f, fill, 7f)
            inkOval(-12f, -6f, 5f, 8f, Palette.Ink)
            inkOval(12f, -6f, 5f, 8f, Palette.Ink)
            inkLine(if (happy) smileMouth else flatMouth, 5f)
        }
    }
}

private fun DrawScope.drawSchedAt(
    at: Offset,
    rotation: Float,
    scale: Float,
    anchor: Offset,
    mood: SchedMood,
    blink: Boolean,
) {
    posed(at, rotation, scale, scale, anchor) { drawSched(mood, blink) }
}

internal fun DrawScope.drawDinerSwamped(
    screen: Rect,
    idle: Long,
) {
    drawDinerRoom(screen)
    drawLine(Palette.RailGrey, Offset(screen.left, 150f), Offset(screen.right, 150f), strokeWidth = 8f)
    swampTilts.forEachIndexed { index, tilt ->
        val sway = if (idle == 0L) 0f else sin((idle + index * 90) / 300.0).toFloat() * 2f
        drawPanelTicket(
            Offset(-20f + index * 76f, swampRows[index % 3]),
            tilt + sway,
            0.9f,
            if (index % 4 ==
                0
            ) {
                Palette.TicketWorried
            } else {
                Palette.White
            },
        )
    }
    drawCountertop(-400f, 400f, 900f, 160f, lip = true)
    listOf(120f, 420f, 720f).forEach { drawPanStove(it, sizzling = false) }
    scatteredTickets.forEach { (x, y, tilt) -> drawPanelTicket(Offset(x, y), tilt, 0.8f, Palette.White) }
    drawCustomerTable(980f, 200f, listOf(1020f to Palette.DecoyPeach, 1140f to Palette.CustomerMint), happy = false)
    val drum = if (idle > 0 && (idle / 120) % 2 == 0L) 3f else 0f
    translate(0f, drum) { drawPath(drumming, Palette.Ink, style = Stroke(6f, cap = StrokeCap.Round)) }
    drawSchedAt(Offset(860f, 650f), 0f, 0.739f, swampAnchor, SchedMood.Swamped, false)
}

internal fun DrawScope.drawJammedRail(
    screen: Rect,
    idle: Long,
) {
    drawBurst(screen, Offset(420f, 420f), Palette.TicketWorried, Palette.JamRay)
    drawLine(Palette.RailGrey, Offset(screen.left, 140f), Offset(screen.right, 140f), strokeWidth = 10f)
    listOf(80f to 4f, 200f to -2f, 320f to 1f).forEach { (x, tilt) ->
        drawPanelTicket(Offset(x, 196f), tilt, 1f, Palette.White)
    }
    inkPath(jamBlob, Palette.GlitchPink, 7f)
    drawPath(jamDrips, Palette.GlitchPink, style = Stroke(10f, cap = StrokeCap.Round))
    listOf(560f, 680f, 800f).forEach { drawPanelTicket(Offset(it, 196f), 0f, 1f, Palette.White, alpha = 0.5f) }
    val spin = if (idle == 0L) -6f else -6f + sin(idle / 160.0).toFloat() * 4f
    drawSchedAt(Offset(420f, 720f), spin, 1.062f, swampAnchor, SchedMood.Swamped, false)
    drawPath(spinArcs, Palette.SchedOrange, style = Stroke(8f, cap = StrokeCap.Round))
}

internal fun DrawScope.drawMilkshakeBooth(
    screen: Rect,
    idle: Long,
) {
    drawBurst(screen, Offset(470f, 420f), Palette.GlitchPink, Palette.GlitchBurstRay)
    inkRect(120f, 300f, 700f, 440f, Palette.Brick, 9f, radius = 60f)
    inkRect(160f, 340f, 620f, 120f, Palette.BoothCushion, 7f, radius = 40f)
    val jitter = if (idle == 0L) Offset.Zero else Offset(((idle / 160) % 3 - 1).toFloat(), 0f)
    posed(Offset(470f, 640f), 0f, 1.449f, 1.449f, Offset(124f, 304f)) {
        drawGlitchStanding(jitter)
        drawGlitchPostmanFace()
    }
    translate(640f, 520f) {
        inkPath(shakeGlass, Palette.White, 7f)
        inkLine(shakeRim, 5f)
        drawPanelTicket(Offset(-14f, -40f), -12f, 0.42f, Palette.TicketWorried)
        drawPanelTicket(Offset(16f, -10f), 14f, 0.42f, Palette.White)
        drawPanelTicket(Offset(-8f, 20f), 4f, 0.42f, Palette.GlitchPink)
        drawPath(straw, Palette.GlitchPink, style = Stroke(12f, cap = StrokeCap.Round))
    }
    inkRect(60f, 640f, 820f, 60f, Palette.Counter, 8f, radius = 14f)
}

internal fun DrawScope.drawNameTagTicket(
    screen: Rect,
    idle: Long,
    bounce: Float,
) {
    drawDinerRoom(screen)
    inkRect(screen.left - 10f, 430f, screen.width + 20f, 130f, Palette.Counter, 8f)
    drawSchedAt(
        Offset(420f, 620f + bounce),
        0f,
        1.159f,
        heroAnchor,
        SchedMood.Happy,
        idle > 0 && (idle / 2400) % 3 == 1L,
    )
    posed(Offset(860f, 620f), 0f, 0.788f, 0.788f, youAnchor) { drawYouStanding(blink = false) }
    translate(858f, 470f) {
        rotate(8f, Offset.Zero) {
            drawPanelTicket(Offset.Zero, 0f, 0.7f, Palette.BitsyYellow)
            inkCircle(0f, -30f, 7f, Palette.GlitchPink, 4f)
        }
    }
}

internal fun DrawScope.drawTuesdayTrays(
    screen: Rect,
    bounce: Float,
) {
    drawBurst(screen, Offset(460f, 420f), Palette.DinerMint, Palette.MintRay)
    drawSchedAt(Offset(460f, 740f), 0f, 1.674f, busyAnchor, SchedMood.OnIt, false)
    listOf(
        Triple(Offset(700f, 220f), Palette.PaxBlue, Palette.BitsyYellow),
        Triple(Offset(760f, 330f), Palette.KompyLime, Palette.SchedOrange),
        Triple(Offset(690f, 440f), Palette.GlitchPink, Palette.InterTeal),
    ).forEachIndexed { index, (tray, first, second) ->
        val lift = bounce * if (index % 2 == 0) 1f else -1f
        translate(0f, lift) {
            inkRect(tray.x - 40f, tray.y - 40f, 26f, 30f, first, 4f, radius = 4f)
            inkRect(tray.x + 6f, tray.y - 46f, 26f, 36f, second, 4f, radius = 4f)
            inkOval(tray.x, tray.y, 80f, 16f, Palette.Case, 6f)
        }
    }
}

internal fun DrawScope.drawStovesSizzling(
    screen: Rect,
    idle: Long,
    bounce: Float,
) {
    drawDinerRoom(screen)
    drawLine(Palette.RailGrey, Offset(screen.left, 150f), Offset(screen.right, 150f), strokeWidth = 8f)
    val flow = if (idle == 0L) 0f else (idle / 12 % 200).toFloat()
    (0..6).forEach { index ->
        val x = 100f + index * 200f + flow - 200f
        drawPanelTicket(Offset(x, 200f), 0f, 0.85f, Palette.White)
        drawLine(
            Palette.KompyLime,
            Offset(x + 50f, 200f),
            Offset(x + 110f, 200f),
            strokeWidth = 6f,
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 12f)),
        )
    }
    drawCountertop(-400f, 400f, 700f, 160f, lip = true)
    listOf(100f, 360f, 620f).forEach { drawPanStove(it, sizzling = true) }
    drawCustomerTable(950f, 220f, listOf(990f to Palette.DecoyPeach, 1130f to Palette.CustomerMint), happy = true)
    drawSchedAt(Offset(840f, 660f + bounce), 0f, 1.03f, heroAnchor, SchedMood.Happy, false)
}

internal fun DrawScope.drawAlmostSat(
    screen: Rect,
    idle: Long,
) {
    drawBurst(screen, Offset(560f, 440f), Palette.DinerMint, Palette.MintRay)
    translate(560f, 720f) {
        inkRect(-110f, -200f, 220f, 30f, Palette.Brick, 8f, radius = 10f)
        inkRect(-100f, -170f, 20f, 170f, Palette.RailGrey, 6f)
        inkRect(80f, -170f, 20f, 170f, Palette.RailGrey, 6f)
        inkRect(-110f, -380f, 30f, 190f, Palette.Brick, 8f, radius = 10f)
    }
    val hover = if (idle == 0L) 0f else -abs(sin(idle / 420.0).toFloat()) * 14f
    drawSchedAt(Offset(560f, 520f + hover), 0f, 1.159f, busyAnchor, SchedMood.OnIt, false)
    drawPath(sitMarks, Palette.Cream, style = Stroke(6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 8f))))
}

internal fun DrawScope.drawNapkinFragment(
    screen: Rect,
    idle: Long,
    bounce: Float,
) {
    drawDinerRoom(screen)
    inkRect(screen.left - 10f, 430f, screen.width + 20f, 130f, Palette.Counter, 8f)
    drawSchedAt(Offset(430f, 620f), 0f, 1.159f, heroAnchor, SchedMood.Happy, false)
    translate(720f, 360f + bounce) {
        inkPath(napkin, Palette.White, 7f)
        inkLine(napkinFold, 5f)
    }
    translate(720f, 330f + bounce) {
        scale(0.8f, Offset.Zero) {
            drawCircle(Palette.SchedOrange, 74f, Offset.Zero, alpha = 0.22f)
            inkPath(shard, Palette.SchedOrange, 8f)
            inkLine(shardLines, 5f)
            if (idle == 0L ||
                (idle / 300) % 2 == 0L
            ) {
                drawPath(shardSparkles, Palette.Cream, style = Stroke(6f, cap = StrokeCap.Round))
            }
        }
    }
    posed(Offset(940f, 620f), -6f, 0.753f, 0.753f, youAnchor) { drawYouStanding(blink = false) }
}
