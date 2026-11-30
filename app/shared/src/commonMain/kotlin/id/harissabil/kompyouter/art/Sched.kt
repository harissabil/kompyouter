package id.harissabil.kompyouter.art

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkOval
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath

const val SCHED_WIDTH = 240f
const val SCHED_FOOT_Y = 318f
val schedAnchor = Offset(120f, SCHED_FOOT_Y)

enum class SchedMood { Happy, OnIt, Swamped, Starving }

private val pencilTip = svgPath("M194 72 L204 92 L214 72 Z")
private val apron = svgPath("M48 172 H192 V246 Q192 266 172 266 H68 Q48 266 48 246 Z")
private val apronPocket = svgPath("M98 214 H142")
private val bowTie = svgPath("M98 150 L120 160 L98 170 Z M142 150 L120 160 L142 170 Z")
private val trayArm = svgPath("M206 170 Q244 150 252 110")
private val noteArm = svgPath("M34 186 Q-6 196 -14 236")
private val cheeks = svgPath("M78 120 Q92 128 106 120 M134 120 Q148 128 162 120")
private val smile = svgPath("M100 134 Q120 148 140 134")
private val wideSmile = svgPath("M98 132 Q120 152 142 132")
private val speedLines = svgPath("M200 120 l26 -14 M206 136 l30 0")
private val sweat = svgPath("M24 60 Q30 44 36 60 A7 7 0 0 1 24 60 Z")
private val wobble = svgPath("M100 138 q5 -6 10 0 t10 0 t10 0 t10 0")
private val angryBrows = svgPath("M70 72 L106 82 M170 72 L134 82")
private val ticketLines = svgPath("M208 22 H232 M208 34 H226")

fun DrawScope.drawSchedBody() {
    inkRect(80f, 268f, 22f, 36f, Palette.SchedOrange, 8f, radius = 8f)
    inkRect(138f, 268f, 22f, 36f, Palette.SchedOrange, 8f, radius = 8f)
    inkOval(86f, 308f, 24f, 11f, Palette.Ink)
    inkOval(154f, 308f, 24f, 11f, Palette.Ink)
    rotate(28f, Offset(206f, 44f)) {
        inkRect(194f, 10f, 20f, 62f, Palette.BitsyYellow, 6f, radius = 4f)
        inkPath(pencilTip, Palette.Sand, 6f)
    }
    inkRect(30f, 30f, 180f, 250f, Palette.SchedOrange, 10f, radius = 46f)
    inkPath(apron, Palette.Cream, 8f)
    inkLine(apronPocket, 6f)
    inkPath(bowTie, Palette.Ink, 4f)
    drawCircle(Palette.Ink, 7f, Offset(120f, 160f))
}

fun DrawScope.drawSchedTray(
    at: Offset,
    width: Float,
) {
    inkOval(at.x, at.y, width / 2, 11f, Palette.CaseShade, 7f)
}

fun DrawScope.drawSched(
    mood: SchedMood,
    blink: Boolean,
) {
    when (mood) {
        SchedMood.Happy -> {
            inkLine(noteArm, 10f)
            rotate(-10f, Offset(-14f, 256f)) { inkRect(-34f, 230f, 40f, 52f, Palette.White, 6f, radius = 6f) }
            inkLine(trayArm, 10f)
            inkCircle(252f, 104f, 12f, Palette.White, 6f)
            drawSchedTray(Offset(252f, 90f), 132f)
            inkRect(206f, 46f, 28f, 40f, Palette.PaxBlue, 6f, radius = 4f)
            inkRect(240f, 38f, 28f, 48f, Palette.KompyLime, 6f, radius = 4f)
            inkRect(274f, 52f, 28f, 34f, Palette.GlitchPink, 6f, radius = 4f)
        }

        SchedMood.Swamped -> {
            rotate(-8f, Offset(120f, 0f)) {
                inkRect(60f, -70f, 40f, 32f, Palette.PaxBlue, 6f, radius = 4f)
                inkRect(96f, -104f, 40f, 32f, Palette.KompyLime, 6f, radius = 4f)
                inkRect(132f, -62f, 40f, 32f, Palette.GlitchPink, 6f, radius = 4f)
                inkRect(84f, -36f, 40f, 32f, Palette.BitsyYellow, 6f, radius = 4f)
                drawSchedTray(Offset(120f, -2f), 160f)
            }
        }

        SchedMood.OnIt, SchedMood.Starving -> {
            Unit
        }
    }
    drawSchedBody()
    when (mood) {
        SchedMood.Happy -> {
            drawSchedEyes(blink, 13f, 17f)
            inkLine(cheeks, 5f, Palette.SchedCheek)
            inkLine(smile, 7f)
        }

        SchedMood.OnIt -> {
            drawSchedEyes(blink, 13f, 17f)
            inkLine(wideSmile, 7f)
            inkLine(speedLines, 6f)
        }

        SchedMood.Swamped -> {
            inkPath(sweat, Palette.GlitchCyan, 4f)
            inkCircle(92f, 98f, 15f, Palette.White, 6f)
            inkCircle(148f, 98f, 15f, Palette.White, 6f)
            drawCircle(Palette.Ink, 5f, Offset(96f, 100f))
            drawCircle(Palette.Ink, 5f, Offset(144f, 100f))
            inkLine(wobble, 6f)
        }

        SchedMood.Starving -> {
            inkLine(angryBrows, 7f)
            inkCircle(92f, 100f, 14f, Palette.White, 6f)
            inkCircle(148f, 100f, 14f, Palette.White, 6f)
            drawCircle(Palette.Ink, 4f, Offset(92f, 100f))
            drawCircle(Palette.Ink, 4f, Offset(148f, 100f))
            inkOval(120f, 138f, 12f, 14f, Palette.Ink)
            rotate(12f, Offset(219f, 32f)) {
                inkRect(196f, 4f, 46f, 56f, Palette.GlitchPink, 6f, radius = 5f)
                inkLine(ticketLines, 5f)
            }
        }
    }
}

private fun DrawScope.drawSchedEyes(
    blink: Boolean,
    radiusX: Float,
    radiusY: Float,
) {
    if (blink) {
        inkLine(cheeks, 6f)
        return
    }
    inkOval(92f, 98f, radiusX, radiusY, Palette.Ink)
    inkOval(148f, 98f, radiusX, radiusY, Palette.Ink)
    drawCircle(Palette.White, 4.5f, Offset(96f, 91f))
    drawCircle(Palette.White, 4.5f, Offset(152f, 91f))
}

private val iconMouth = svgPath("M37 44 L44 41 L51 44 L44 47 Z")

fun DrawScope.drawSchedIcon(center: Offset) {
    translate(center.x - 44f, center.y - 35f) {
        inkCircle(44f, 35f, 27f, Palette.SchedOrange, 5f, strokeColor = Palette.Cream)
        inkOval(37f, 31f, 4f, 6f, Palette.Ink)
        inkOval(51f, 31f, 4f, 6f, Palette.Ink)
        inkPath(iconMouth, Palette.Ink, Ink.HAIRLINE)
    }
}
