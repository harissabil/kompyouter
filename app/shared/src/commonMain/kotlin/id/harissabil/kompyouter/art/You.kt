package id.harissabil.kompyouter.art

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkOval
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.svgPath

const val YOU_WIDTH = 96f
const val YOU_HEIGHT = 120f

private const val ARROW_TIP_X = 14f
private const val ARROW_TIP_Y = 8f
const val YOU_CURSOR_HEIGHT = 72f

private val arrow = svgPath("M14 8 L14 96 L36 76 L52 110 L70 102 L54 70 L84 70 Z")

fun DrawScope.drawYouCursor(tip: Offset) {
    val scale = YOU_CURSOR_HEIGHT / YOU_HEIGHT
    drawYouArrow(Offset(tip.x - ARROW_TIP_X * scale, tip.y - ARROW_TIP_Y * scale), YOU_CURSOR_HEIGHT, tiltDegrees = 0f)
}

fun DrawScope.drawYouArrow(
    topLeft: Offset,
    size: Float,
    tiltDegrees: Float,
) {
    translate(topLeft.x, topLeft.y) {
        scale(size / YOU_HEIGHT, Offset.Zero) {
            rotate(tiltDegrees, Offset(YOU_WIDTH / 2, YOU_HEIGHT / 2)) {
                inkPath(arrow, Palette.White, Ink.BOLD)
                inkOval(30f, 46f, 5f, 8f, Palette.Ink)
                inkOval(46f, 52f, 5f, 8f, Palette.Ink)
            }
        }
    }
}

private val youLegs = svgPath("M28 200 L10 252 M118 240 L132 286")
private val youFeet = svgPath("M-6 262 H22 M122 292 H150")
private val youArm = svgPath("M6 120 Q-34 104 -42 64")
private val youBody = svgPath("M0 0 L0 220 L54 172 L92 254 L136 234 L98 154 L170 154 Z")
private val youBrows = svgPath("M22 70 l18 -6 M66 86 l-18 -10")
private val youSmile = svgPath("M34 130 Q50 142 66 132")
private val youClosedEyes = svgPath("M24 98 H40 M54 106 H70")

fun DrawScope.drawYouStanding(blink: Boolean) {
    inkLine(youLegs, Ink.HEAVY)
    inkLine(youFeet, 12f)
    inkLine(youArm, 9f)
    inkCircle(-44f, 56f, 13f, Palette.White, Ink.REGULAR)
    inkPath(youBody, Palette.White, 11f)
    inkLine(youBrows, Ink.REGULAR)
    if (blink) {
        inkLine(youClosedEyes, 5f)
    } else {
        inkOval(32f, 96f, 9f, 13f, Palette.Ink)
        inkOval(62f, 104f, 9f, 13f, Palette.Ink)
        drawCircle(Palette.White, 3.5f, Offset(35f, 91f))
        drawCircle(Palette.White, 3.5f, Offset(65f, 99f))
    }
    inkLine(youSmile, Ink.REGULAR)
}
