package id.harissabil.kompyouter.scenes

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.art.drawGlitchLaughing
import id.harissabil.kompyouter.art.drawGlitchSmug
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val glitchLaughAnchor = Offset(132.9f, 321.6f)
private val glitchStandAnchor = Offset(124f, 304f)
private val envelopeFlap = svgPath("M-42 -28 L0 4 L42 -28")
private val envelopeArrow = svgPath("M0 0 L10 18 L-10 18 Z")
private const val RAY_COUNT = 24
private const val RAY_LENGTH = 1_600f

private val beams =
    listOf(
        Triple(Offset(200f, -40f), Offset(500f, 560f), Palette.GlitchPink),
        Triple(Offset(460f, -40f), Offset(620f, 560f), Palette.GlitchCyan),
        Triple(Offset(720f, -40f), Offset(740f, 560f), Palette.BitsyYellow),
        Triple(Offset(980f, -40f), Offset(860f, 560f), Palette.KompyLime),
    )

fun echoShift(idle: Long): Offset = if (idle == 0L) Offset.Zero else Offset(sin(idle / 180.0).toFloat() * 3f, 0f)

internal fun DrawScope.drawLaughs(
    at: Offset,
    measurer: TextMeasurer,
    type: GameType,
) {
    val laugh = Sticker(type.display, 34f, Palette.GlitchCyan, outline = 5f, shadow = 0f)
    drawSticker(measurer, Labels.Kernel.LAUGH, laugh, at)
    drawSticker(measurer, Labels.Kernel.LAUGH, laugh, at + Offset(16f, 50f))
}

internal fun DrawScope.drawRemixBooth(
    screen: Rect,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(Palette.Ink, screen.topLeft, screen.size)
    beams.forEach { (from, to, color) -> drawLine(color, from, to, strokeWidth = 60f, alpha = 0.12f) }
    drawRoundRect(Palette.TerminalShadow, Offset(440f, 90f), Size(400f, 120f), CornerRadius(24f))
    drawRoundRect(Palette.GlitchPink, Offset(440f, 90f), Size(400f, 120f), CornerRadius(24f), style = Stroke(10f))
    drawSticker(
        measurer,
        Labels.Remix.BOOTH,
        Sticker(type.display, 88f, Palette.GlitchPink, outline = 0f, shadow = 0f),
        Offset(640f, 152f),
    )
    posed(Offset(640f, 520f), 0f, 0.8957f, 0.8957f, glitchLaughAnchor) {
        drawGlitchLaughing(echoShift(idle))
        drawLaughs(Offset(240f, 28f), measurer, type)
    }
    inkRect(360f, 460f, 560f, 200f, Palette.InkSoft, 8f, radius = 20f)
    listOf(480f, 800f).forEach { inkCircle(it, 540f, 54f, Palette.Ink, 6f, strokeColor = Palette.Cream) }
    inkRect(590f, 510f, 100f, 60f, Palette.GlitchCyan, 5f, radius = 8f)
}

internal fun DrawScope.drawRemixUpsideDown(
    screen: Rect,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(Palette.KernelMound, screen.topLeft, screen.size)
    val center = Offset(460f, 420f)
    repeat(RAY_COUNT) { ray ->
        val start = ray * 2 * PI / RAY_COUNT
        val end = start + PI / RAY_COUNT
        val path =
            Path().apply {
                moveTo(center.x, center.y)
                lineTo(center.x + (cos(start) * RAY_LENGTH).toFloat(), center.y + (sin(start) * RAY_LENGTH).toFloat())
                lineTo(center.x + (cos(end) * RAY_LENGTH).toFloat(), center.y + (sin(end) * RAY_LENGTH).toFloat())
                close()
            }
        drawPath(path, Palette.KernelDark)
    }
    posed(Offset(500f, 740f), 0f, 1.5942f, 1.5942f, glitchStandAnchor) { drawGlitchSmug(echoShift(idle)) }
    translate(820f, 300f) {
        rotate(180f, Offset.Zero) {
            drawRoundRect(Palette.DocksNight, Offset(-170f, -100f), Size(340f, 200f), CornerRadius(18f))
            drawRoundRect(Palette.Cream, Offset(-170f, -100f), Size(340f, 200f), CornerRadius(18f), style = Stroke(8f))
            inkRect(-140f, -10f, 200f, 30f, Palette.LampOff, 5f, radius = 8f)
            translate(-60f, -50f) { scale(0.5f, Offset.Zero) { drawFlatEnvelope() } }
            drawSticker(
                measurer,
                Labels.Remix.FLIPPED_COMMAND,
                Sticker(type.display, 34f, Palette.Cream, outline = 0f, shadow = 0f),
                Offset(0f, 68f),
            )
        }
    }
}

private fun DrawScope.drawFlatEnvelope() {
    drawRoundRect(Palette.Ink, Offset(-46f, -20f), Size(92f, 64f), CornerRadius(8f))
    inkRect(-46f, -32f, 92f, 64f, Palette.BitsyYellow, 6f, radius = 8f)
    inkLine(envelopeFlap, 6f)
    drawPath(envelopeArrow, Palette.Ink)
}

internal fun DrawScope.drawRemixNight(screen: Rect) {
    drawRect(Palette.RemixNight, screen.topLeft, screen.size)
    drawDots(screen, 26f, 3f, Palette.RemixDot, Offset.Zero)
}
