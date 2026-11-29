package id.harissabil.kompyouter.art

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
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
