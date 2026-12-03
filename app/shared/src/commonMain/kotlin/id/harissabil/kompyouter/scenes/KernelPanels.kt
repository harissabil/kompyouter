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
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.art.KompyFace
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
import kotlin.math.sin

private val youAnchor = Offset(56.5f, 292f)
private val dust =
    listOf(Offset(80f, 80f), Offset(300f, 180f), Offset(1000f, 120f), Offset(1200f, 260f), Offset(540f, 60f))
private val mound = svgPath("M260 640 Q640 120 1020 640 Z")
private val ticketLines = svgPath("M-20 -20 H20 M-20 -4 H14 M-20 12 H8")
private val envelopeFlap = svgPath("M-42 -28 L0 4 L42 -28")
private val risingRightArm = svgPath("M226 170 Q262 150 270 110")
private val risingLeftArm = svgPath("M36 180 Q6 186 -6 216")
private val risingBrows = svgPath("M78 128 L112 142 M190 128 L156 142")
private val risingEyes = svgPath("M86 150 L110 148 L106 164 Z M182 150 L158 148 L162 164 Z")
private val risingGrin = svgPath("M78 186 Q134 236 190 186 Z")
private val risingTeeth = svgPath("M90 192 L102 206 L114 194 L126 210 L138 194 L150 210 L162 194 L174 206 L184 194")
private val fadingBody =
    svgPath("M40 270 L30 150 L60 166 L72 96 L102 128 L130 70 L152 120 L192 90 L198 160 L232 140 L222 270 Z")
private val fadingEyes = svgPath("M88 170 Q100 162 112 172 M156 172 Q168 162 180 170")
private val fadingMouth = svgPath("M108 214 Q134 200 160 214")
private val jarShards = svgPath("M-80 -20 L-60 -80 L-20 -60 Z M60 -30 L90 -90 L30 -70 Z")
private val jarSparks = svgPath("M520 160 l-30 -30 M760 160 l30 -30 M640 100 V60")
private val speedLines = svgPath("M810 420 H880 M820 450 H900 M810 480 H870")
private val systemPointer = svgPath("M0 0 L0 64 L16 49 L28 75 L40 70 L28 44 L50 44 Z")

private fun DrawScope.drawKernelDark(screen: Rect) {
    drawRect(Palette.KernelDark, screen.topLeft, screen.size)
    drawCircle(Palette.GlitchPink, 520f, Offset(640f, 900f), alpha = 0.18f)
    drawCircle(Palette.GlitchPink, 320f, Offset(640f, 900f), alpha = 0.2f)
    dust.forEach { drawRect(Palette.KernelDust, it, Size(8f, 8f)) }
}

private fun DrawScope.drawSmallYou(
    at: Offset,
    rotation: Float,
    size: Float,
) = posed(at, rotation, size, size, youAnchor) { drawYouStanding(blink = false) }

private fun DrawScope.drawKompyAt(
    at: Offset,
    size: Float,
    anchor: Offset,
    face: KompyFace,
) = posed(at, 0f, size, size, anchor) { drawKompyFront(face) }

internal fun DrawScope.drawKernelStairs(
    screen: Rect,
    bounce: Float,
) {
    drawKernelDark(screen)
    repeat(7) { step ->
        inkRect(300f + step * 80f, 180f + step * 70f, 460f, 34f, Palette.LampPost, 6f, radius = 6f)
        drawLine(
            Palette.Copper,
            Offset(330f + step * 80f, 214f + step * 70f),
            Offset(
                330f + step * 80f,
                250f + step * 70f,
            ),
            strokeWidth = 6f,
        )
    }
    drawSmallYou(Offset(560f, 250f + bounce), 0f, 0.377f)
}

private fun DrawScope.drawTicket(
    at: Offset,
    rotation: Float,
) {
    translate(at.x, at.y) {
        rotate(rotation, Offset.Zero) {
            scale(0.8f, Offset.Zero) {
                inkRect(-34f, -44f, 68f, 88f, Palette.White, 6f, radius = 8f)
                inkLine(ticketLines, 5f)
            }
        }
    }
}

private fun DrawScope.drawEnvelope(
    at: Offset,
    rotation: Float,
    fill: Color,
    mark: Int,
) {
    translate(at.x, at.y) {
        rotate(rotation, Offset.Zero) {
            scale(0.7f, Offset.Zero) {
                drawRoundRect(Palette.Ink, Offset(-46f, -26f), Size(92f, 64f), CornerRadius(8f))
                inkRect(-46f, -32f, 92f, 64f, fill, 6f, radius = 8f)
                inkLine(envelopeFlap, 6f)
                when (mark) {
                    0 -> drawCircle(Palette.Ink, 9f, Offset(0f, 10f))
                    1 -> drawRect(Palette.Ink, Offset(-9f, 2f), Size(18f, 18f))
                }
            }
        }
    }
}

internal fun DrawScope.drawGlitchNest(
    screen: Rect,
    bounce: Float,
) {
    drawKernelDark(screen)
    inkPath(mound, Palette.KernelMound, 8f)
    listOf(
        Offset(420f, 540f) to -10f,
        Offset(520f, 470f) to 14f,
        Offset(760f, 500f) to -16f,
        Offset(860f, 560f) to 8f,
        Offset(640f, 420f) to 4f,
    ).forEach { (at, tilt) -> drawTicket(at, tilt) }
    drawEnvelope(Offset(360f, 600f), -8f, Palette.PaxBlueLight, 0)
    drawEnvelope(Offset(920f, 610f), 10f, Palette.GlitchPink, 1)
    drawEnvelope(Offset(700f, 560f), -4f, Palette.BitsyYellow, 2)
    listOf(
        Triple(Offset(560f, 590f), -8f, Offset(55f, 35f)),
        Triple(Offset(800f, 450f), 12f, Offset(50f, 32f)),
    ).forEach { (at, tilt, half) ->
        rotate(tilt, at) {
            drawRoundRect(Palette.LampOff, at - half, Size(half.x * 2, half.y * 2), CornerRadius(8f))
            drawRoundRect(
                Palette.GlitchPink,
                at - half,
                Size(half.x * 2, half.y * 2),
                CornerRadius(8f),
                style = Stroke(5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))),
            )
        }
    }
    translate(640f, 250f + bounce) {
        drawSmallYou(Offset(0f, 64f), 0f, 0.445f)
        drawRoundRect(Palette.JarGlass, Offset(-70f, -110f), Size(140f, 190f), CornerRadius(30f), alpha = 0.55f)
        drawRoundRect(
            Palette.Ink,
            Offset(-70f, -110f),
            Size(140f, 190f),
            CornerRadius(30f),
            style = Stroke(8f),
        )
        inkRect(-56f, -130f, 112f, 26f, Palette.RailGrey, 7f, radius = 8f)
    }
}

private fun DrawScope.drawRisingGlitch() {
    drawGlitchStanding(Offset.Zero)
    inkLine(risingRightArm, 10f)
    translate(250f, 30f) {
        rotate(18f, Offset.Zero) { scale(0.36f, Offset.Zero) { drawYouStanding(blink = false) } }
    }
    inkLine(risingLeftArm, 10f)
    inkLine(risingBrows, 9f)
    inkPath(risingEyes, Palette.Cream, 6f)
    inkPath(risingGrin, Palette.Ink, 7f)
    inkPath(risingTeeth, Palette.Cream, 4f)
}

internal fun DrawScope.drawGlitchRising(
    screen: Rect,
    idle: Long,
) {
    drawKernelDark(screen)
    val surge = if (idle == 0L) 0f else sin(idle / 200.0).toFloat() * 6f
    translate(-60f + surge, 20f) {
        posed(Offset(520f, 760f), 0f, 2.319f, 2.319f, Offset(151.1f, 304f)) {
            drawPath(fadingBody, Palette.GlitchCyan, alpha = 0.55f)
        }
    }
    posed(Offset(520f, 760f), 0f, 2.319f, 2.319f, Offset(151.1f, 304f)) { drawRisingGlitch() }
}

internal fun DrawScope.drawGlitchPatched(
    screen: Rect,
    idle: Long,
) {
    drawKernelDark(screen)
    posed(Offset(560f, 680f), 0f, 1.76f, 1.76f, Offset(131f, 270f)) {
        inkPath(fadingBody, Palette.GlitchPink, 10f)
        inkRect(80f, 40f, 22f, 22f, Palette.GlitchPink, 5f)
        inkRect(150f, 20f, 18f, 18f, Palette.GlitchCyan, 5f)
        inkRect(196f, 56f, 14f, 14f, Palette.GlitchPink, 5f)
        inkRect(40f, 70f, 14f, 14f, Palette.GlitchCyan, 5f)
        inkLine(fadingEyes, 7f)
        inkLine(fadingMouth, 7f)
    }
    val drift = if (idle == 0L) 0f else (idle / 30 % 40).toFloat()
    listOf(
        Offset(820f, 200f) to Palette.GlitchPink,
        Offset(870f, 300f) to Palette.GlitchCyan,
        Offset(780f, 380f) to Palette.GlitchPink,
        Offset(900f, 160f) to Palette.GlitchCyan,
        Offset(300f, 260f) to Palette.GlitchPink,
        Offset(260f, 380f) to Palette.GlitchCyan,
    ).forEach { (at, color) -> inkRect(at.x, at.y - drift, 22f, 22f, color, 4f) }
}

internal fun DrawScope.drawJarCracks(
    screen: Rect,
    bounce: Float,
) {
    drawKernelDark(screen)
    drawCircle(Palette.Cream, 180f, Offset(640f, 300f), alpha = 0.25f)
    drawSmallYou(Offset(640f, 390f + bounce), 0f, 0.616f)
    translate(640f, 600f) {
        drawPath(jarShards, Palette.JarGlass, alpha = 0.8f)
        drawPath(jarShards, Palette.Ink, style = Stroke(6f))
        drawRoundRect(Palette.JarGlass, Offset(-70f, -10f), Size(140f, 40f), CornerRadius(10f), alpha = 0.6f)
        drawRoundRect(
            Palette.Ink,
            Offset(-70f, -10f),
            Size(140f, 40f),
            CornerRadius(10f),
            style = Stroke(7f),
        )
    }
    drawPath(jarSparks, Palette.BitsyYellow, style = Stroke(8f, cap = StrokeCap.Round))
}

internal fun DrawScope.drawYouFliesHome(
    screen: Rect,
    bounce: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawCity(screen, lightsOn = true)
    drawClock(measurer, type)
    drawKompyAt(Offset(360f, 660f), 1.585f, Offset(141f, 282f), KompyFace.Cheer)
    drawCircle(Palette.Cream, 80f, Offset(720f, 440f + bounce), alpha = 0.35f)
    posed(Offset(720f, 500f + bounce), 20f, -0.445f, 0.445f, youAnchor) { drawYouStanding(blink = false) }
    drawPath(speedLines, Palette.Cream, style = Stroke(6f, cap = StrokeCap.Round))
}

internal fun DrawScope.drawYouStill(
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawCity(screen, lightsOn = true)
    drawClock(measurer, type)
    drawRect(Palette.TerminalShadow, screen.topLeft, screen.size, alpha = 0.25f)
    drawKompyAt(Offset(520f, 680f), 2.222f, Offset(152f, 282f), KompyFace.Unsure)
    drawSmallYou(Offset(610f, 470f), -8f, 0.342f)
    drawSticker(
        measurer,
        Labels.Art.DOTS,
        Sticker(type.display, 48f, Palette.Cream, outline = 8f, shadow = 0f),
        Offset(604f, 334f),
    )
}

internal fun DrawScope.drawKompyLooksOut(
    screen: Rect,
    idle: Long,
) {
    drawBurst(screen, Offset(640f, 380f), Palette.White, Palette.Cream)
    val shiver = if (idle == 0L) 0f else sin(idle / 70.0).toFloat() * 2f
    drawKompyAt(Offset(640f + shiver, 760f), 2.362f, Offset(150f, 282f), KompyFace.Shocked)
    translate(1040f, 520f) {
        rotate(-8f, Offset.Zero) {
            scale(1.6f, Offset.Zero) {
                drawPath(systemPointer, Palette.White)
                drawPath(systemPointer, Color.Black, style = Stroke(5f))
            }
        }
    }
}

internal fun DrawScope.drawKompyComplete(
    screen: Rect,
    bounce: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawKompyHome(screen, bounce)
    drawClock(measurer, type)
    drawSticker(
        measurer,
        Labels.Kernel.COMPLETE,
        Sticker(type.display, 84f, Palette.KompyLime, outline = 18f, shadow = 10f),
        Offset(640f, 112f),
    )
}

internal fun DrawScope.drawKompyHome(
    screen: Rect,
    bounce: Float,
) {
    drawCity(screen, lightsOn = true)
    drawRect(Palette.BitsyYellow, screen.topLeft, screen.size, alpha = 0.12f)
    translate(0f, bounce) {
        drawKompyAt(Offset(640f, 690f), 1.509f, Offset(141f, 282f), KompyFace.Cheer)
        drawSmallYou(Offset(590f, 318f), -6f, 0.308f)
        posed(Offset(700f, 318f), 6f, -0.308f, 0.308f, youAnchor) { drawYouStanding(blink = false) }
    }
}

internal fun DrawScope.drawGlitchPixel(idle: Long) {
    if (idle == 0L || (idle / 500) % 2 == 0L) {
        drawRect(Palette.GlitchCyan, Offset(1076f, 564f), Size(22f, 22f), alpha = 0.6f)
        inkRect(1080f, 560f, 22f, 22f, Palette.GlitchPink, 3f)
    }
}

internal fun DrawScope.drawPinkPixel(
    screen: Rect,
    idle: Long,
) {
    drawRect(Palette.TerminalShadow, screen.topLeft, screen.size)
    drawGlitchPixel(idle)
}
