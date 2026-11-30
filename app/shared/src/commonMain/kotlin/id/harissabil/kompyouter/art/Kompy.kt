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
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath

const val KOMPY_SIZE = 330f

private val leftArm = svgPath("M52 170 Q14 150 22 104")
private val rightArm = svgPath("M278 186 Q316 210 300 250")
private val leftBrow = svgPath("M112 104 l26 -10")
private val rightBrow = svgPath("M218 104 l-26 -10")
private val grin = svgPath("M126 164 Q165 210 204 164 Z")
private val closedEyes = svgPath("M114 132 H146 M184 132 H216")
private val tongue = svgPath("M146 184 Q165 196 184 184 Q176 176 165 176 Q154 176 146 184 Z")

fun DrawScope.drawKompyWaving(
    topLeft: Offset,
    size: Float,
    tiltDegrees: Float,
    blink: Boolean,
) {
    translate(topLeft.x, topLeft.y) {
        scale(size / KOMPY_SIZE, Offset.Zero) {
            rotate(tiltDegrees, Offset(KOMPY_SIZE / 2, KOMPY_SIZE / 2)) {
                inkLine(leftArm, 12f)
                inkCircle(22f, 96f, 22f, Palette.White, Ink.BOLD)
                inkLine(rightArm, 12f)
                inkCircle(300f, 256f, 22f, Palette.White, Ink.BOLD)
                inkRect(128f, 250f, 74f, 40f, Palette.Case, Ink.BOLD)
                inkRect(96f, 282f, 138f, 26f, Palette.Case, Ink.BOLD, radius = 13f)
                inkRect(42f, 38f, 246f, 220f, Palette.Case, 9f, radius = 36f)
                inkRect(66f, 60f, 198f, 152f, Palette.KompyLime, 9f, radius = 24f)
                inkLine(leftBrow, Ink.BOLD)
                inkLine(rightBrow, Ink.BOLD)
                if (blink) {
                    inkLine(closedEyes, Ink.BOLD)
                } else {
                    inkOval(130f, 130f, 16f, 21f, Palette.Ink)
                    inkOval(200f, 130f, 16f, 21f, Palette.Ink)
                    drawCircle(Palette.White, 6f, Offset(136f, 122f))
                    drawCircle(Palette.White, 6f, Offset(206f, 122f))
                }
                inkPath(grin, Palette.Ink, Ink.BOLD)
                drawPath(tongue, Palette.KompyTongue)
                inkRect(232f, 228f, 20f, 12f, Palette.KompyLime, 5f, radius = 4f)
            }
        }
    }
}

const val KOMPY_ICON_WIDTH = 84f
const val KOMPY_ICON_HEIGHT = 76f

private val iconSmile = svgPath("M34 42 Q42 48 50 42")
private val iconClosedEyes = svgPath("M28 30 H36 M48 30 H56")

fun DrawScope.drawKompyIcon(
    topLeft: Offset,
    blink: Boolean,
) {
    translate(topLeft.x, topLeft.y) {
        inkRect(4f, 4f, 76f, 62f, Palette.Case, Ink.REGULAR, radius = 14f)
        inkRect(14f, 12f, 56f, 40f, Palette.KompyLime, 5f, radius = 8f)
        if (blink) {
            inkLine(iconClosedEyes, Ink.THIN)
        } else {
            inkOval(32f, 30f, 4f, 6f, Palette.Ink)
            inkOval(52f, 30f, 4f, 6f, Palette.Ink)
        }
        inkLine(iconSmile, Ink.THIN)
    }
}
