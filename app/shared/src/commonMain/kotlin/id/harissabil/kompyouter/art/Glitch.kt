package id.harissabil.kompyouter.art

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath

const val GLITCH_PEEK_WIDTH = 200f
const val GLITCH_PEEK_HEIGHT = 170f

private val spikes = svgPath("M18 170 L30 70 L56 92 L70 40 L96 74 L118 22 L132 78 L162 52 L170 110 L196 96 L188 170 Z")
private val leftBrow = svgPath("M68 112 l24 8")
private val rightBrow = svgPath("M140 112 l-24 8")
private val grin = svgPath("M70 140 L84 152 L98 138 L112 152 L126 138 L140 150")

fun DrawScope.drawGlitchPeeking(
    topLeft: Offset,
    echoShift: Offset,
) {
    translate(topLeft.x, topLeft.y) {
        translate(-10f + echoShift.x, 4f + echoShift.y) { drawPath(spikes, Palette.GlitchCyan) }
        inkPath(spikes, Palette.GlitchPink, Ink.BOLD)
        inkLine(leftBrow, Ink.BOLD)
        inkLine(rightBrow, Ink.BOLD)
        inkLine(grin, 7f)
        inkRect(152f, 18f, 14f, 14f, Palette.GlitchPink, Ink.THIN)
        inkRect(176f, 44f, 10f, 10f, Palette.GlitchCyan, Ink.THIN)
    }
}

private val standingBody =
    svgPath("M40 270 L30 140 L60 160 L72 70 L102 110 L130 28 L152 100 L192 60 L198 150 L232 128 L222 270 Z")
private val sternBrows = svgPath("M80 130 L112 142 M188 130 L156 142")
private val sternEyes = svgPath("M88 150 L110 148 L106 162 Z M180 150 L158 148 L162 162 Z")
private val sternMouth = svgPath("M92 190 Q134 206 176 184")
private val fang = svgPath("M150 196 L156 206 L162 194")
private val fakeMustache =
    svgPath("M0 0 Q-24 -18 -52 -4 Q-60 10 -44 12 Q-26 4 0 10 Q26 4 44 12 Q60 10 52 -4 Q24 -18 0 0 Z")

fun DrawScope.drawGlitchStanding(echoShift: Offset) {
    translate(-14f + echoShift.x, 6f + echoShift.y) { drawPath(standingBody, Palette.GlitchCyan) }
    inkPath(standingBody, Palette.GlitchPink, Ink.HEAVY)
    inkRect(70f, 276f, 18f, 18f, Palette.GlitchPink, 5f)
    inkRect(118f, 290f, 14f, 14f, Palette.GlitchCyan, 5f)
    inkRect(170f, 280f, 18f, 18f, Palette.GlitchPink, 5f)
    drawRect(Palette.Ink, Offset(84f, 200f), Size(96f, 10f), alpha = 0.25f)
}

fun DrawScope.drawGlitchPostmanFace() {
    inkLine(sternBrows, 9f)
    inkPath(sternEyes, Palette.Cream, Ink.REGULAR)
    inkLine(sternMouth, Ink.BOLD)
    inkPath(fang, Palette.Cream, Ink.THIN)
}

fun DrawScope.drawFakeMustache(
    center: Offset,
    size: Float,
) {
    translate(center.x, center.y) { scale(size, Offset.Zero) { drawPath(fakeMustache, Palette.Ink) } }
}
