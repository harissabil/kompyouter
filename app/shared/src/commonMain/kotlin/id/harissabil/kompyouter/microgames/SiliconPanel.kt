package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkOval
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.floor

private const val STRIPE = 6f
private val pointingHand =
    svgPath(
        "M0 0 V-62 a12 12 0 0 1 24 0 V-24 M24 -46 a12 12 0 0 1 24 0 V-22 M48 -40 a12 12 0 0 1 24 0 V-18 " +
            "M72 -30 a12 12 0 0 1 24 0 V10 Q96 56 56 60 H36 Q8 58 -2 26 L-12 -4 a12 12 0 0 1 20 -10 Z",
    )
private val panelGrin = svgPath("M64 140 Q80 156 96 140 Z")

enum class PanelFace { Calm, Alarm }

fun DrawScope.drawSiliconBackdrop(screen: Rect) {
    drawRect(Palette.SiliconBack, screen.topLeft, screen.size)
    var x = floor(screen.left / (STRIPE * 2)) * STRIPE * 2 + STRIPE
    while (x < screen.right) {
        drawRect(Palette.SiliconStripe, Offset(x, screen.top), Size(STRIPE, screen.height))
        x += STRIPE * 2
    }
}

fun DrawScope.drawLedPanel(bounds: Rect) {
    drawRoundRect(Palette.LedPanel, bounds.topLeft, bounds.size, CornerRadius(30f))
    drawRoundRect(Palette.ClockFace, bounds.topLeft, bounds.size, CornerRadius(30f), style = Stroke(8f))
    listOf(
        Offset(bounds.left + 30f, bounds.top + 30f),
        Offset(bounds.right - 30f, bounds.top + 30f),
        Offset(bounds.left + 30f, bounds.bottom - 30f),
        Offset(bounds.right - 30f, bounds.bottom - 30f),
    ).forEach { drawCircle(Palette.Screw, 8f, it) }
}

fun DrawScope.drawLedText(
    measurer: TextMeasurer,
    text: String,
    size: Float,
    color: Color,
    center: Offset,
    type: GameType,
) {
    drawSticker(measurer, text, Sticker(type.terminal, size, color, outline = 0f, shadow = 0f), center)
}

fun DrawScope.drawPanelFace(
    origin: Offset,
    scale: Float,
    face: PanelFace,
) {
    translate(origin.x, origin.y) {
        scale(scale, Offset.Zero) {
            inkCircle(80f, 120f, 70f, Palette.BitsyYellow, 8f)
            drawLine(Palette.Ink, Offset(80f, 50f), Offset(80f, 30f), strokeWidth = 7f)
            inkCircle(80f, 22f, 12f, if (face == PanelFace.Calm) Palette.KompyLime else Palette.GlitchPink, 6f)
            inkOval(62f, 108f, 11f, 16f, Palette.Ink)
            inkOval(98f, 108f, 11f, 16f, Palette.Ink)
            when (face) {
                PanelFace.Calm -> inkPath(panelGrin, Palette.Ink, 0f)
                PanelFace.Alarm -> inkOval(80f, 142f, 14f, 12f, Palette.Ink)
            }
        }
    }
}

fun DrawScope.drawPointingHand(
    tip: Offset,
    rotationDegrees: Float,
    scale: Float,
) {
    translate(tip.x, tip.y) {
        rotate(rotationDegrees, Offset.Zero) {
            scale(scale, Offset.Zero) { inkPath(pointingHand, Palette.White, 7f) }
        }
    }
}
