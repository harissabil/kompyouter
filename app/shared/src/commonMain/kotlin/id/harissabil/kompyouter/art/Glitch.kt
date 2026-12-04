package id.harissabil.kompyouter.art

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.inkCircle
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

private val laughEyes = svgPath("M84 146 Q98 132 112 146 M156 146 Q170 132 184 146")
private val laughMouth = svgPath("M74 176 Q134 252 194 176 Z")
private val laughTeeth = svgPath("M86 182 L98 196 L110 184 L122 200 L134 184 L146 200 L158 184 L170 196 L182 182")
private val djBrows = svgPath("M78 128 L112 142 M190 128 L156 142")
private val djEyes = svgPath("M86 150 L110 148 L106 164 Z M182 150 L158 148 L162 164 Z")
private val djMouth = svgPath("M78 186 Q134 236 190 186 Z")
private val djTeeth = svgPath("M90 192 L102 206 L114 194 L126 210 L138 194 L150 210 L162 194 L174 206 L184 194")
private val djArms = svgPath("M226 170 Q262 150 270 110 M36 180 Q6 186 -6 216")
private val heldYou = svgPath("M0 0 L0 220 L54 172 L92 254 L136 234 L98 154 L170 154 Z")
private val heldYouSmile = svgPath("M58 80 q8 12 16 0")

fun DrawScope.drawGlitchLaughing(echoShift: Offset) {
    rotate(-10f, Offset(130f, 160f)) {
        drawGlitchStanding(echoShift)
        inkLine(laughEyes, 8f)
        inkPath(laughMouth, Palette.Ink, 7f)
        inkPath(laughTeeth, Palette.Cream, 4f)
    }
}

fun DrawScope.drawGlitchSmug(echoShift: Offset) {
    drawGlitchStanding(echoShift)
    drawGlitchPostmanFace()
}

fun DrawScope.drawGlitchDj(echoShift: Offset) {
    drawGlitchStanding(echoShift)
    inkLine(djArms, 10f)
    translate(250f, 30f) {
        rotate(18f, Offset.Zero) {
            scale(0.36f, Offset.Zero) {
                inkPath(heldYou, Palette.White, 20f)
                drawOval(Palette.Ink, Offset(18f, 76f), Size(28f, 40f))
                inkLine(heldYouSmile, 10f)
            }
        }
    }
    inkLine(djBrows, 9f)
    inkPath(djEyes, Palette.Cream, 6f)
    inkPath(djMouth, Palette.Ink, 7f)
    inkPath(djTeeth, Palette.Cream, 4f)
}

const val BOOMBOX_WIDTH = 400f
const val BOOMBOX_HEIGHT = 130f

fun DrawScope.drawBoombox(topLeft: Offset) {
    translate(topLeft.x, topLeft.y) {
        drawRoundRect(Palette.Ink, Offset(0f, 10f), Size(BOOMBOX_WIDTH, BOOMBOX_HEIGHT), CornerRadius(18f))
        inkRect(0f, 0f, BOOMBOX_WIDTH, BOOMBOX_HEIGHT, Palette.InkSoft, 8f, radius = 18f)
        listOf(90f, 310f).forEach { x ->
            inkCircle(x, 50f, 40f, Palette.Ink, 6f, strokeColor = Palette.GlitchCyan)
            drawCircle(Palette.GlitchPink, 8f, Offset(x, 50f))
        }
        inkRect(166f, 24f, 68f, 40f, Palette.GlitchPink, 5f, radius = 6f)
    }
}
