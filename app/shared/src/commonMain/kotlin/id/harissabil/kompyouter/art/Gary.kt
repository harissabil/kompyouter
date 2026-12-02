package id.harissabil.kompyouter.art

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath

const val GARY_WIDTH = 240f
const val GARY_FOOT_Y = 316f

enum class GaryMood { Grumpy, Smile, StillInUse }

private val body = svgPath("M44 118 H196 L180 284 Q178 296 166 296 H74 Q62 296 60 284 Z")
private val ribs = svgPath("M92 226 V276 M120 226 V280 M148 226 V276")
private val lid = svgPath("M28 120 Q30 92 120 88 Q210 92 212 120 Z")
private val broomStick = svgPath("M-24 60 L34 300")
private val broomHead = svgPath("M8 278 L62 268 L74 320 L24 324 Z")
private val broomBristles = svgPath("M34 286 L42 320 M50 282 L58 318")
private val leftArm = svgPath("M58 196 Q30 196 12 160")
private val rightArm = svgPath("M184 196 Q214 210 220 244")
private val grumpyBrows = svgPath("M74 140 L110 152 M166 140 L130 152")
private val moustache = svgPath("M80 198 Q100 182 120 196 Q140 182 160 198 Q150 212 120 204 Q90 212 80 198 Z")
private val smileBrows = svgPath("M80 136 L108 132 M160 136 L132 132")
private val smileEyes = svgPath("M86 166 Q98 154 110 166 M130 166 Q142 154 154 166")
private val smileMoustache = svgPath("M78 192 Q100 172 120 186 Q140 172 162 192 Q150 206 120 198 Q90 206 78 192 Z")
private val smileMouth = svgPath("M108 210 Q120 220 132 210")
private val shockedBrows = svgPath("M76 130 L106 138 M164 130 L134 138")
private val shockedMoustache = svgPath("M76 206 Q98 192 120 202 Q142 192 164 206 Q150 196 120 194 Q90 196 76 206 Z")
private val closedEyes = svgPath("M90 166 H106 M134 166 H150")
private val iconBin = svgPath("M-14 -5 H14 L10 17 Q9 21 5 21 H-5 Q-9 21 -10 17 Z")
private val iconLid = svgPath("M-18 -4 Q-16 -13 0 -14 Q16 -13 18 -4 Z")

fun DrawScope.drawGaryBody() {
    inkCircle(82f, 300f, 16f, Palette.CaseShade, 8f)
    inkCircle(158f, 300f, 16f, Palette.CaseShade, 8f)
    inkPath(body, Palette.GaryPurple, 10f)
    inkLine(ribs, 7f, Palette.GaryStripe)
    inkRect(100f, 70f, 40f, 20f, Palette.GaryLid, 8f, radius = 9f)
    inkPath(lid, Palette.GaryLid, 10f)
}

fun DrawScope.drawGaryBroom() {
    inkLine(broomStick, 16f)
    inkLine(broomStick, 7f, Palette.Copper)
    inkPath(broomHead, Palette.BitsyYellow, 8f)
    inkLine(broomBristles, 5f)
}

fun DrawScope.drawGaryArms() {
    inkLine(leftArm, 10f)
    inkCircle(10f, 156f, 13f, Palette.White, 6f)
    inkLine(rightArm, 10f)
    inkCircle(220f, 250f, 13f, Palette.White, 6f)
}

fun DrawScope.drawGaryFace(
    mood: GaryMood,
    blink: Boolean,
) {
    when (mood) {
        GaryMood.Grumpy -> {
            inkLine(grumpyBrows, 9f)
            if (blink) {
                inkLine(closedEyes, 7f)
            } else {
                drawOval(Palette.Ink, Offset(89f, 155f), Size(18f, 22f))
                drawOval(Palette.Ink, Offset(133f, 155f), Size(18f, 22f))
            }
            drawPath(moustache, Palette.Ink)
        }

        GaryMood.Smile -> {
            inkLine(smileBrows, 8f)
            inkLine(smileEyes, 7f)
            drawPath(smileMoustache, Palette.Ink)
            inkLine(smileMouth, 6f)
        }

        GaryMood.StillInUse -> {
            inkLine(shockedBrows, 8f)
            inkCircle(98f, 166f, 15f, Palette.White, 6f)
            inkCircle(142f, 166f, 15f, Palette.White, 6f)
            drawCircle(Palette.Ink, 4f, Offset(98f, 166f))
            drawCircle(Palette.Ink, 4f, Offset(142f, 166f))
            drawPath(shockedMoustache, Palette.Ink)
            drawOval(Palette.Ink, Offset(108f, 214f), Size(24f, 20f))
        }
    }
}

fun DrawScope.drawGaryJunk() {
    rotate(-20f, Offset(2f, 60f)) { inkRect(-18f, 40f, 40f, 40f, Palette.BitsyYellow, 6f, radius = 6f) }
    rotate(16f, Offset(228f, 38f)) { inkRect(210f, 20f, 36f, 36f, Palette.GlitchCyan, 6f, radius = 6f) }
    rotate(-10f, Offset(245f, 125f)) { inkRect(230f, 110f, 30f, 30f, Palette.GlitchPink, 6f, radius = 6f) }
}

fun DrawScope.drawGary(
    mood: GaryMood,
    blink: Boolean,
    broom: Boolean,
) {
    if (broom) drawGaryBroom()
    if (mood == GaryMood.StillInUse) drawGaryJunk()
    drawGaryBody()
    if (broom) drawGaryArms()
    drawGaryFace(mood, blink)
}

fun DrawScope.drawGaryAt(
    feet: Offset,
    size: Float,
    mood: GaryMood,
    blink: Boolean,
    broom: Boolean,
) {
    translate(feet.x, feet.y) {
        scale(size, Offset.Zero) { translate(-GARY_WIDTH / 2, -GARY_FOOT_Y) { drawGary(mood, blink, broom) } }
    }
}

fun DrawScope.drawGaryIcon(center: Offset) {
    inkCircle(center.x, center.y, 27f, Palette.GaryPurple, 5f, Palette.Cream)
    translate(center.x, center.y) {
        inkPath(iconBin, Palette.GaryPurple, 4f)
        inkPath(iconLid, Palette.GaryLid, 4f)
    }
}
