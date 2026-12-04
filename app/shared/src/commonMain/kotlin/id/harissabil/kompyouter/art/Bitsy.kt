package id.harissabil.kompyouter.art

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawStickerFrom
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkOval
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath

const val BITSY_WIDTH = 240f
const val BITSY_FOOT_Y = 251f
val bitsyAnchor = Offset(120f, BITSY_FOOT_Y)

enum class BitsyMood { On, Grin, Asleep, Overflow, Cheer }

private val iconSmile = svgPath("M38 44 Q44 50 50 44")
private val antennaStem = svgPath("M120 36 V12")
private val leftPins = listOf(Offset(8f, 98f) to 20f, Offset(4f, 122f) to 22f, Offset(8f, 146f) to 20f)
private val rightPins = listOf(Offset(212f, 98f) to 20f, Offset(214f, 122f) to 22f, Offset(212f, 146f) to 20f)
private val leftArm = svgPath("M18 126 Q-18 96 -22 52")
private val rightArm = svgPath("M222 126 Q258 96 262 52")
private val happyRays = svgPath("M94 -18 L86 -30 M146 -18 L154 -30 M120 -24 V-38")
private val alarmRays = svgPath("M120 -24 V-38 M96 -16 L88 -28 M144 -16 L152 -28")
private val smile = svgPath("M98 138 Q120 154 142 138")
private val grin = svgPath("M96 134 Q120 160 144 134 Z")
private val sleepyEyes = svgPath("M78 108 Q94 120 110 108 M130 108 Q146 120 162 108")
private val sleepyMouth = svgPath("M110 142 H130")
private val leftSpiral = svgPath("M80 104 a14 14 0 1 1 14 14 a8 8 0 1 1 -8 -8")
private val rightSpiral = svgPath("M132 104 a14 14 0 1 1 14 14 a8 8 0 1 1 -8 -8")
private val wavyMouth = svgPath("M100 142 q5 -8 10 0 t10 0 t10 0 t10 0")
private val one = svgPath("M112 168 L122 162 V190")
private val elevenPath = svgPath("M104 168 L112 162 V190 M128 168 L136 162 V190")
private val panicOnes =
    listOf(Offset(-10f, 60f), Offset(210f, 70f), Offset(10f, 210f), Offset(214f, 200f), Offset(190f, 20f))
private val snores = listOf(Offset(176f, 40f) to 34f, Offset(200f, 14f) to 26f)

fun DrawScope.drawBitsy(
    mood: BitsyMood,
    blink: Boolean,
    measurer: TextMeasurer,
    type: GameType,
) {
    if (mood == BitsyMood.Overflow) {
        val ones = Sticker(type.display, 30f, Palette.GlitchPink, outline = 4f, shadow = 0f)
        panicOnes.forEach { drawStickerFrom(measurer, Labels.Art.BIT_ONE, ones, it - Offset(0f, 27f)) }
    }
    if (mood == BitsyMood.Cheer) {
        inkLine(leftArm, 9f)
        inkCircle(-22f, 44f, 13f, Palette.White, 6f)
        inkLine(rightArm, 9f)
        inkCircle(262f, 44f, 13f, Palette.White, 6f)
    }
    drawBitsyBody()
    val antenna =
        when (mood) {
            BitsyMood.On, BitsyMood.Grin, BitsyMood.Cheer -> Palette.KompyLime
            BitsyMood.Asleep -> Palette.InkSoft
            BitsyMood.Overflow -> Palette.GlitchPink
        }
    inkCircle(120f, 2f, 15f, antenna, 7f)
    when (mood) {
        BitsyMood.Cheer -> inkLine(happyRays, 6f)
        BitsyMood.Overflow -> inkLine(alarmRays, 6f)
        BitsyMood.On, BitsyMood.Grin, BitsyMood.Asleep -> Unit
    }
    when (mood) {
        BitsyMood.On, BitsyMood.Cheer -> {
            drawOpenEyes(blink, 17f, 24f, 6f, 94f)
            inkLine(smile, 7f)
            drawPath(one, Palette.KompyLime, style = bellyStroke(7f))
        }

        BitsyMood.Grin -> {
            drawOpenEyes(blink, 16f, 22f, 5f, 95f)
            inkPath(grin, Palette.Ink, 6f)
            drawPath(one, Palette.KompyLime, style = bellyStroke(7f))
        }

        BitsyMood.Asleep -> {
            inkLine(sleepyEyes, 7f)
            inkLine(sleepyMouth, 6f)
            drawRoundRect(Palette.KompyLime, Offset(110f, 164f), Size(20f, 28f), CornerRadius(9f), style = Stroke(6f))
            snores.forEach { (at, size) ->
                drawStickerFrom(
                    measurer,
                    Labels.Art.SLEEP,
                    Sticker(type.display, size, Palette.Ink, outline = 0f, shadow = 0f),
                    at - Offset(0f, size * 0.9f),
                )
            }
        }

        BitsyMood.Overflow -> {
            drawPath(leftSpiral, Palette.Ink, style = bellyStroke(6f))
            drawPath(rightSpiral, Palette.Ink, style = bellyStroke(6f))
            drawPath(wavyMouth, Palette.Ink, style = bellyStroke(6f))
            drawPath(elevenPath, Palette.GlitchPink, style = bellyStroke(6f))
        }
    }
}

fun DrawScope.drawBitsyBody() {
    inkRect(80f, 196f, 22f, 40f, Palette.BitsyYellow, 8f, radius = 9f)
    inkRect(138f, 196f, 22f, 40f, Palette.BitsyYellow, 8f, radius = 9f)
    inkOval(88f, 240f, 22f, 11f, Palette.Ink)
    inkOval(152f, 240f, 22f, 11f, Palette.Ink)
    inkLine(antennaStem, 8f)
    (leftPins + rightPins).forEach { (at, width) -> inkRect(at.x, at.y, width, 12f, Palette.Copper, 5f, radius = 3f) }
    inkCircle(120f, 126f, 96f, Palette.BitsyYellow, 10f)
    drawRoundRect(Palette.Ink, Offset(90f, 158f), Size(60f, 40f), CornerRadius(9f))
}

private fun DrawScope.drawOpenEyes(
    blink: Boolean,
    radiusX: Float,
    radiusY: Float,
    shine: Float,
    shineY: Float,
) {
    if (blink) {
        inkLine(sleepyEyes, 7f)
        return
    }
    inkOval(94f, 104f, radiusX, radiusY, Palette.Ink)
    inkOval(146f, 104f, radiusX, radiusY, Palette.Ink)
    drawCircle(Palette.White, shine, Offset(100f, shineY))
    drawCircle(Palette.White, shine, Offset(152f, shineY))
}

private fun bellyStroke(width: Float) = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)

fun DrawScope.drawBitsyIcon(center: Offset) {
    translate(center.x - 44f, center.y - 35f) {
        inkCircle(44f, 35f, 27f, Palette.BitsyYellow, 5f, strokeColor = Palette.Cream)
        inkOval(37f, 33f, 4f, 6f, Palette.Ink)
        inkOval(51f, 33f, 4f, 6f, Palette.Ink)
        drawPath(iconSmile, Palette.Ink, style = bellyStroke(3f))
    }
}
