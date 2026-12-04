package id.harissabil.kompyouter.scenes

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.art.BitsyMood
import id.harissabil.kompyouter.art.KompyFace
import id.harissabil.kompyouter.art.drawBitsy
import id.harissabil.kompyouter.art.drawGlitchStanding
import id.harissabil.kompyouter.art.drawKompyFront
import id.harissabil.kompyouter.art.drawYouStanding
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.abs
import kotlin.math.sin

private data class StreetBuilding(
    val bounds: Rect,
    val columns: Int,
)

private val streetBuildings =
    listOf(
        StreetBuilding(Rect(-300f, 270f, -80f, 600f), 3),
        StreetBuilding(Rect(-60f, 180f, 140f, 600f), 3),
        StreetBuilding(Rect(160f, 300f, 400f, 600f), 3),
        StreetBuilding(Rect(430f, 220f, 630f, 600f), 3),
        StreetBuilding(Rect(660f, 260f, 920f, 600f), 4),
        StreetBuilding(Rect(950f, 180f, 1170f, 600f), 3),
        StreetBuilding(Rect(1190f, 280f, 1430f, 600f), 3),
        StreetBuilding(Rect(1450f, 220f, 1670f, 600f), 3),
    )
private val litRows =
    setOf(
        -270f to 450f,
        -30f to 290f,
        -30f to 500f,
        190f to 480f,
        460f to 260f,
        460f to 470f,
        690f to 440f,
        980f to 290f,
        980f to 500f,
        1220f to 460f,
        1480f to 400f,
    )
private val hopArcs = svgPath("M560 610 q-20 18 -46 18 M720 610 q20 18 46 18")
private val earArcs = svgPath("M150 300 q-30 30 0 60 M570 300 q30 30 0 60")
private val grabStreaks = svgPath("M920 250 l40 -10 M930 290 l44 6")
private val glitchHappyEyes = svgPath("M84 146 Q98 132 112 146 M156 146 Q170 132 184 146")
private val glitchGrin = svgPath("M74 176 Q134 252 194 176 Z")
private val glitchTeeth = svgPath("M86 182 L98 196 L110 184 L122 200 L134 184 L146 200 L158 184 L170 196 L182 182")
private val shard = svgPath("M-34 -44 L30 -52 L48 6 L14 50 L-40 30 Z")
private val shardLines = svgPath("M-18 -28 L22 -34 M-20 -6 H30 M-24 16 L10 26")
private val shardSparkles = svgPath("M-60 -60 l14 14 M62 -60 l-14 14 M70 40 l-16 -6")
private val lampPole = svgPath("M0 0 V-420 Q0 -470 -60 -470 H-130")
private val lampHead = svgPath("M-180 -470 H-90 L-110 -420 H-160 Z")
private val lampFlicker = svgPath("M-150 -410 L-170 -360 M-130 -410 L-120 -350")
private val lampSparks = svgPath("M-200 -500 l-20 -20 M-80 -500 l20 -20")

private fun DrawScope.drawStreet(screen: Rect) {
    drawRect(Palette.Street, screen.topLeft, screen.size)
    streetBuildings.forEach { building ->
        val box = building.bounds
        inkRect(box.left, box.top, box.width, box.height, Palette.Tower, 7f)
        var y = box.top + 40f
        while (y <= 550f) {
            val lit = (box.left + 30f to y) in litRows
            repeat(building.columns) { column ->
                val x = box.left + 30f + column * 60f
                inkRect(x, y, 26f, 30f, if (lit) Palette.BitsyYellow else Palette.StreetWindow, 3f, radius = 4f)
            }
            y += 70f
        }
    }
    inkRect(screen.left - 10f, 596f, screen.width + 20f, screen.bottom - 586f, Palette.StreetGround, 7f)
    drawLine(
        Palette.Copper,
        Offset(screen.left, 660f),
        Offset(screen.right, 660f),
        strokeWidth = 8f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(40f, 30f), -screen.left % 70f),
    )
}

private fun DrawScope.drawSign(
    center: Offset,
    rotation: Float,
    width: Float,
    text: String,
    color: Color,
    measurer: TextMeasurer,
    type: GameType,
) {
    rotate(rotation, center) {
        translate(center.x, center.y) {
            val hang = width / 2 - 30f
            drawLine(Palette.Ink, Offset(-hang, -60f), Offset(-hang, -110f), strokeWidth = 7f)
            drawLine(Palette.Ink, Offset(hang, -60f), Offset(hang, -110f), strokeWidth = 7f)
            inkRect(-width / 2, -60f, width, 96f, Palette.ClockFace, 8f, radius = 14f)
            drawSticker(measurer, text, Sticker(type.terminal, 72f, color, outline = 0f, shadow = 0f), Offset(0f, -12f))
        }
    }
}

private fun DrawScope.drawBitsyAt(
    at: Offset,
    scale: Float,
    mood: BitsyMood,
    measurer: TextMeasurer,
    type: GameType,
    anchorX: Float = 120f,
) {
    posed(at, 0f, scale, scale, Offset(anchorX, 251f)) { drawBitsy(mood, false, measurer, type) }
}

internal fun DrawScope.drawSiliconNight(
    screen: Rect,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawStreet(screen)
    val flicker = idle > 0 && (idle / 180) % 3 == 0L
    drawSign(
        Offset(260f, 300f),
        -6f,
        230f,
        Labels.Art.SIGN_OPEN_FLIPPED,
        if (flicker) Palette.GlitchCyan else Palette.GlitchPink,
        measurer,
        type,
    )
    drawSign(Offset(1010f, 250f), 5f, 260f, Labels.Art.SIGN_CLOSED_FLIPPED, Palette.GlitchCyan, measurer, type)
    drawSign(
        Offset(640f, 190f),
        2f,
        200f,
        Labels.Art.SIGN_SALE,
        if (flicker) Palette.Screw else Palette.KompyLime,
        measurer,
        type,
    )
    val hop = if (idle == 0L) 0f else -abs(sin(idle / 140.0).toFloat()) * 22f
    drawBitsyAt(Offset(640f, 590f + hop), 1.038f, BitsyMood.Overflow, measurer, type, anchorX = 113f)
    drawPath(hopArcs, Palette.Cream, style = Stroke(6f, cap = StrokeCap.Round))
}

internal fun DrawScope.drawCoveredEars(
    screen: Rect,
    bounce: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawStreet(screen)
    posed(Offset(360f, 620f + bounce), 0f, 1.402f, 1.402f, Offset(150f, 282f)) { drawKompyFront(KompyFace.Shocked) }
    drawPath(earArcs, Palette.Cream, style = Stroke(7f, cap = StrokeCap.Round))
    drawBitsyAt(Offset(930f, 620f), 0.909f, BitsyMood.Asleep, measurer, type)
}

internal fun DrawScope.drawGlitchedSign(
    screen: Rect,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawBurst(screen, Offset(640f, 380f), Palette.StreetGround, Palette.Street)
    rotate(-4f, Offset(560f, 400f)) {
        translate(560f, 400f) {
            drawLine(Palette.Ink, Offset(-260f, -190f), Offset(-260f, -260f), strokeWidth = 12f)
            drawLine(Palette.Ink, Offset(260f, -190f), Offset(260f, -260f), strokeWidth = 12f)
            inkRect(-380f, -190f, 760f, 380f, Palette.ClockFace, 14f, radius = 34f)
            val glitched = idle == 0L || (idle / 400) % 2 == 0L
            val big = Sticker(type.terminal, 250f, Palette.GlitchCyan, outline = 0f, shadow = 0f)
            drawSticker(measurer, Labels.Art.SIGN_OPEN_FLIPPED, big, Offset(-6f, -10f), alpha = 0.35f)
            drawSticker(
                measurer,
                if (glitched) Labels.Art.SIGN_OPEN_GLITCHED else Labels.Art.SIGN_OPEN_FLIPPED,
                big.copy(fill = Palette.GlitchPink),
                Offset(0f, -14f),
            )
        }
    }
    val giggle = if (idle == 0L) 0f else sin(idle / 90.0).toFloat() * 3f
    posed(Offset(760f, 560f + giggle), 10f, 0.736f, 0.736f, Offset(132.9f, 321.6f)) {
        rotate(-10f, Offset(130f, 160f)) {
            drawGlitchStanding(Offset.Zero)
            inkLine(glitchHappyEyes, 8f)
            inkPath(glitchGrin, Palette.Ink, 7f)
            inkPath(glitchTeeth, Palette.Cream, 4f)
        }
        val laugh = Sticker(type.display, 34f, Palette.GlitchCyan, outline = 5f, shadow = 0f)
        drawSticker(measurer, Labels.Art.LAUGH, laugh, Offset(240f, 28f))
        drawSticker(measurer, Labels.Art.LAUGH, laugh, Offset(256f, 78f))
    }
}

internal fun DrawScope.drawBitsyGrabsYou(
    screen: Rect,
    idle: Long,
    bounce: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawStreet(screen)
    drawSign(Offset(980f, 260f), 4f, 230f, Labels.Art.SIGN_OPEN_FLIPPED, Palette.GlitchPink, measurer, type)
    drawBitsyAt(Offset(680f, 620f + bounce), 1.142f, BitsyMood.Cheer, measurer, type)
    posed(Offset(860f, 330f + bounce), -30f, 0.582f, 0.582f, Offset(56.5f, 292f)) {
        drawYouStanding(blink = idle > 0 && (idle / 2600) % 3 == 2L)
    }
    drawPath(grabStreaks, Palette.Cream, style = Stroke(7f, cap = StrokeCap.Round))
}

internal fun DrawScope.drawSignsFixed(
    screen: Rect,
    bounce: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawStreet(screen)
    drawSign(Offset(260f, 300f), 0f, 230f, Labels.Art.SIGN_OPEN, Palette.KompyLime, measurer, type)
    drawSign(Offset(1010f, 250f), 0f, 260f, Labels.Art.SIGN_CLOSED, Palette.KompyLime, measurer, type)
    drawSign(Offset(640f, 190f), 0f, 200f, Labels.Art.SIGN_SALE, Palette.KompyLime, measurer, type)
    drawBitsyAt(Offset(640f, 590f + bounce), 1.136f, BitsyMood.Grin, measurer, type)
}

internal fun DrawScope.drawChipShard(
    screen: Rect,
    idle: Long,
    bounce: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawStreet(screen)
    drawBitsyAt(Offset(600f, 620f), 1.061f, BitsyMood.Grin, measurer, type)
    translate(880f, 420f + bounce) {
        scale(1.5f, Offset.Zero) {
            drawCircle(Palette.BitsyYellow, 74f, Offset.Zero, alpha = 0.22f)
            inkPath(shard, Palette.BitsyYellow, 8f)
            inkLine(shardLines, 5f)
            if (idle == 0L ||
                (idle / 300) % 2 == 0L
            ) {
                drawPath(shardSparkles, Palette.Cream, style = Stroke(6f, cap = StrokeCap.Round))
            }
        }
    }
    posed(Offset(1040f, 620f), -6f, 0.651f, 0.651f, Offset(56.5f, 292f)) {
        drawYouStanding(blink = idle > 0 && (idle / 2600) % 3 == 2L)
    }
}

internal fun DrawScope.drawBuzzingStreetlight(
    screen: Rect,
    idle: Long,
) {
    drawStreet(screen)
    translate(860f, 600f) {
        drawPath(lampPole, Palette.Streetlight, style = Stroke(18f, cap = StrokeCap.Round))
        inkPath(lampHead, Palette.LampOff, 7f)
        val on = idle == 0L || (idle / 110) % 5 != 0L
        if (on) drawPath(lampFlicker, Palette.BitsyYellow.copy(alpha = 0.7f), style = Stroke(6f, cap = StrokeCap.Round))
        drawPath(lampSparks, Palette.GlitchPink, style = Stroke(6f, cap = StrokeCap.Round))
    }
    inkRect(736f, 96f, 16f, 16f, Palette.GlitchPink, 4f)
    inkRect(770f, 70f, 10f, 10f, Palette.GlitchCyan, 3f)
}
