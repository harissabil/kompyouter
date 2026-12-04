package id.harissabil.kompyouter.art

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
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

private val frontSide = svgPath("M248 50 L274 64 V222 L248 238 Z")
private val frontVents = svgPath("M126 214 H170 M126 224 H170")
private val smirkBrow = svgPath("M150 88 L178 80")
private val smirkLeftEye = svgPath("M98 112 H128 A15 15 0 0 1 98 112 Z")
private val smirkRightEye = svgPath("M152 112 H182 A15 15 0 0 1 152 112 Z")
private val smirkMouth = svgPath("M116 156 Q150 166 170 146")
private val sleepEyes = svgPath("M98 116 Q114 128 130 116 M150 116 Q166 128 182 116")
private val sleepMouth = svgPath("M126 156 Q140 150 154 156")
private val tinyCursor = svgPath("M0 0 L0 88 L22 68 L38 102 L56 94 L40 62 L70 62 Z")
private val tinyCursorEyes = svgPath("M12 40 q6 4 12 0 M28 46 q6 4 12 0")
private val leftDrop = svgPath("M14 40 Q22 22 30 40 A9 9 0 0 1 14 40 Z")
private val rightDrop = svgPath("M270 20 Q278 2 286 20 A9 9 0 0 1 270 20 Z")
private val wobblyMouth = svgPath("M104 160 q9 -12 18 0 t18 0 t18 0 t18 0")
private val crossEyes = svgPath("M100 98 L126 124 M126 98 L100 124 M154 98 L180 124 M180 98 L154 124")
private val flatMouth = svgPath("M118 160 H162")
private val pixelFrown = svgPath("M112 150 H128 V142 H152 V150 H168")
private val happySmile = svgPath("M110 148 Q140 172 170 148")
private val unsureMouth = svgPath("M128 140 H152")
private val cheerArms = svgPath("M34 140 Q-6 120 -16 50 M246 140 Q290 118 298 50")
private val cheerBrows = svgPath("M96 92 L120 82 M184 92 L160 82")
private val cheerMouth = svgPath("M106 144 Q140 194 174 144 Z")
private val cheerTongue = svgPath("M124 166 Q140 176 156 166 Q150 158 140 158 Q130 158 124 166 Z")

private const val PUPIL_TRAVEL = 9f
private const val EYE_TRAVEL = 5f

enum class KompyFace { Smirk, Asleep, Shocked, Crashed, SafeMode, Happy, Cheer, Unsure }

fun DrawScope.drawKompyFront(
    face: KompyFace,
    gaze: Offset = Offset.Zero,
) {
    if (face == KompyFace.Cheer) {
        inkLine(cheerArms, 11f)
        inkCircle(-18f, 38f, 21f, Palette.White, Ink.BOLD)
        inkCircle(300f, 38f, 21f, Palette.White, Ink.BOLD)
    }
    if (face == KompyFace.Shocked) {
        inkPath(leftDrop, Palette.GlitchCyan, 5f)
        inkPath(rightDrop, Palette.GlitchCyan, 5f)
    }
    inkRect(118f, 236f, 64f, 30f, Palette.Case, Ink.BOLD)
    inkRect(86f, 258f, 128f, 24f, Palette.Case, Ink.BOLD, radius = 12f)
    inkPath(frontSide, Palette.CaseShade, Ink.BOLD)
    inkRect(30f, 30f, 220f, 210f, Palette.Case, 9f, radius = 34f)
    inkRect(52f, 50f, 176f, 146f, screenColor(face), Ink.BOLD, radius = 24f)
    inkCircle(70f, 218f, 8f, Palette.CaseShade, 5f)
    inkCircle(96f, 218f, 8f, Palette.CaseShade, 5f)
    inkLine(frontVents, 5f)
    inkRect(204f, 212f, 24f, 12f, Palette.KompyLime, 5f, radius = 4f)
    when (face) {
        KompyFace.Smirk -> {
            inkLine(smirkBrow, Ink.BOLD)
            inkPath(smirkLeftEye, Palette.Ink, Ink.REGULAR)
            inkPath(smirkRightEye, Palette.Ink, Ink.REGULAR)
            inkLine(smirkMouth, Ink.BOLD)
        }

        KompyFace.Asleep -> {
            inkLine(sleepEyes, 7f)
            inkLine(sleepMouth, Ink.REGULAR)
            translate(176f, 66f) {
                rotate(-20f, Offset.Zero) {
                    scale(0.32f, Offset.Zero) {
                        inkPath(tinyCursor, Palette.White, Ink.HEAVY)
                        inkLine(tinyCursorEyes, Ink.REGULAR)
                    }
                }
            }
        }

        KompyFace.Shocked -> {
            inkCircle(112f, 112f, 18f, Palette.White, 7f)
            inkCircle(168f, 112f, 18f, Palette.White, 7f)
            drawCircle(Palette.Ink, 5f, Offset(112f, 112f) + gaze * PUPIL_TRAVEL)
            drawCircle(Palette.Ink, 5f, Offset(168f, 112f) + gaze * PUPIL_TRAVEL)
            inkLine(wobblyMouth, 7f)
        }

        KompyFace.Crashed -> {
            inkLine(crossEyes, Ink.BOLD, Palette.White)
            inkLine(flatMouth, Ink.BOLD, Palette.White)
        }

        KompyFace.SafeMode -> {
            drawRect(Palette.KompyLime, Offset(96f, 92f), Size(24f, 24f))
            drawRect(Palette.KompyLime, Offset(160f, 92f), Size(24f, 24f))
            drawPath(pixelFrown, Palette.KompyLime, style = Stroke(Ink.BOLD))
        }

        KompyFace.Happy -> {
            val look = gaze * EYE_TRAVEL
            inkOval(114f + look.x, 112f + look.y, 13f, 17f, Palette.Ink)
            inkOval(166f + look.x, 112f + look.y, 13f, 17f, Palette.Ink)
            drawCircle(Palette.White, 4.5f, Offset(118f, 105f) + look)
            drawCircle(Palette.White, 4.5f, Offset(170f, 105f) + look)
            inkLine(happySmile, Ink.BOLD)
        }

        KompyFace.Unsure -> {
            inkOval(118f, 106f, 12f, 15f, Palette.Ink)
            inkOval(166f, 106f, 12f, 15f, Palette.Ink)
            drawCircle(Palette.White, 4.5f, Offset(123f, 99f))
            drawCircle(Palette.White, 4.5f, Offset(171f, 99f))
            inkLine(unsureMouth, 7f)
            drawRoundRect(Palette.Ink, Offset(88f, 164f), Size(104f, 16f), CornerRadius(6f), style = Stroke(6f))
            drawRoundRect(Palette.Ink, Offset(94f, 169f), Size(56f, 6f), CornerRadius(3f))
        }

        KompyFace.Cheer -> {
            inkLine(cheerBrows, Ink.BOLD)
            inkOval(116f, 114f, 15f, 20f, Palette.Ink)
            inkOval(164f, 114f, 15f, 20f, Palette.Ink)
            drawCircle(Palette.White, 5f, Offset(121f, 106f))
            drawCircle(Palette.White, 5f, Offset(169f, 106f))
            inkPath(cheerMouth, Palette.Ink, 7f)
            drawPath(cheerTongue, Palette.KompyTongue)
        }
    }
}

private fun screenColor(face: KompyFace): Color =
    when (face) {
        KompyFace.Asleep -> Palette.ScreenAsleep
        KompyFace.Crashed -> Palette.CrashBlue
        KompyFace.SafeMode -> Palette.ScreenSafe
        KompyFace.Smirk, KompyFace.Shocked, KompyFace.Happy, KompyFace.Cheer, KompyFace.Unsure -> Palette.KompyLime
    }
