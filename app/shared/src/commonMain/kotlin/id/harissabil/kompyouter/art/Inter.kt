package id.harissabil.kompyouter.art

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath

const val INTER_WIDTH = 240f
const val INTER_FOOT_Y = 316f

enum class InterMood { Reading, Confused, Eureka, Smug }

private val pages = svgPath("M206 60 V256 M196 60 V256")
private val bookmark = svgPath("M150 36 V6 L160 16 L170 6 V36")
private val spine = svgPath("M62 34 V266")
private val bridge = svgPath("M124 110 H130")
private val raisedArm = svgPath("M196 160 Q238 140 240 80")
private val raisedFinger = svgPath("M240 62 V34")
private val lowArm = svgPath("M34 170 Q4 186 0 226")
private val readingSmile = svgPath("M108 152 Q128 166 148 152")
private val wobbly = svgPath("M112 158 q6 -6 12 0 t12 0 t12 0")
private val eurekaMouth = svgPath("M108 148 Q128 176 148 148 Z")
private val smugEyes = svgPath("M92 112 Q102 104 112 112 M142 112 Q152 104 162 112")
private val smugSmile = svgPath("M106 158 Q130 170 150 152")
private val iconBridge = svgPath("M-1 -2 H1")

fun DrawScope.drawInterBody(
    measurer: TextMeasurer,
    type: GameType,
) {
    inkRect(84f, 266f, 22f, 36f, Palette.InterTeal, 8f, radius = 8f)
    inkRect(136f, 266f, 22f, 36f, Palette.InterTeal, 8f, radius = 8f)
    drawOval(Palette.Ink, Offset(70f, 296f), Size(44f, 20f))
    drawOval(Palette.Ink, Offset(128f, 296f), Size(44f, 20f))
    inkRect(56f, 40f, 160f, 236f, Palette.Cream, 9f, radius = 14f)
    inkLine(pages, 4f, Palette.CaseShade)
    inkPath(bookmark, Palette.GlitchPink, 6f)
    inkRect(30f, 30f, 170f, 240f, Palette.InterTeal, 10f, radius = 16f)
    inkLine(spine, 16f, Palette.InterTealDeep)
    inkLine(spine, 6f)
    inkRect(82f, 196f, 94f, 34f, Palette.Cream, 6f, radius = 8f)
    drawSticker(measurer, Labels.Code.BRACES, Sticker(type.terminal, 30f, Palette.Ink, 0f, 0f), Offset(129f, 213f))
}

fun DrawScope.drawInterArms() {
    inkLine(raisedArm, 10f)
    inkCircle(240f, 74f, 12f, Palette.White, 6f)
    inkLine(raisedFinger, 9f)
    inkLine(lowArm, 10f)
    inkCircle(0f, 232f, 12f, Palette.White, 6f)
}

private fun DrawScope.drawGlasses(radius: Float) {
    inkCircle(102f, 112f, radius, Palette.White, 7f)
    inkCircle(152f, 112f, radius, Palette.White, 7f)
    inkLine(bridge, 7f)
}

fun DrawScope.drawInterFace(
    mood: InterMood,
    blink: Boolean,
) {
    when (mood) {
        InterMood.Reading -> {
            drawGlasses(22f)
            if (blink) {
                inkLine(smugEyes, 6f)
            } else {
                drawOval(Palette.Ink, Offset(98f, 106f), Size(12f, 16f))
                drawOval(Palette.Ink, Offset(148f, 106f), Size(12f, 16f))
            }
            inkLine(readingSmile, 7f)
        }

        InterMood.Confused -> {
            rotate(-10f, Offset(127f, 112f)) {
                drawGlasses(22f)
                drawOval(Palette.Ink, Offset(93f, 103f), Size(10f, 14f))
                drawOval(Palette.Ink, Offset(153f, 109f), Size(10f, 14f))
            }
            inkLine(wobbly, 6f)
        }

        InterMood.Eureka -> {
            drawGlasses(24f)
            drawOval(Palette.Ink, Offset(94f, 99f), Size(16f, 22f))
            drawOval(Palette.Ink, Offset(144f, 99f), Size(16f, 22f))
            inkPath(eurekaMouth, Palette.Ink, 6f)
        }

        InterMood.Smug -> {
            drawGlasses(22f)
            inkLine(smugEyes, 6f)
            inkLine(smugSmile, 7f)
        }
    }
}

fun DrawScope.drawInter(
    mood: InterMood,
    blink: Boolean,
    arms: Boolean,
    measurer: TextMeasurer,
    type: GameType,
) {
    if (arms) drawInterArms()
    drawInterBody(measurer, type)
    drawInterFace(mood, blink)
}

fun DrawScope.drawInterAt(
    feet: Offset,
    size: Float,
    mood: InterMood,
    blink: Boolean,
    arms: Boolean,
    measurer: TextMeasurer,
    type: GameType,
) {
    translate(feet.x, feet.y) {
        scale(size, Offset.Zero) {
            translate(-INTER_WIDTH / 2, -INTER_FOOT_Y) { drawInter(mood, blink, arms, measurer, type) }
        }
    }
}

fun DrawScope.drawInterIcon(center: Offset) {
    inkCircle(center.x, center.y, 27f, Palette.InterTeal, 5f, Palette.Cream)
    inkCircle(center.x - 8f, center.y - 2f, 7f, Palette.White, 3f)
    inkCircle(center.x + 8f, center.y - 2f, 7f, Palette.White, 3f)
    translate(center.x, center.y - 2f) { inkLine(iconBridge, 3f) }
}
