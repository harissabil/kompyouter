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

enum class PaxFace { Speedy, Lost, Delivered, Cheer }

const val PAX_WIDTH = 320f
const val PAX_HEIGHT = 364f

private val leftLeg = svgPath("M122 246 L108 296")
private val rightLeg = svgPath("M198 246 L214 296")
private val flap = svgPath("M48 72 L160 156 L272 72")
private val cap = svgPath("M92 68 Q98 18 160 14 Q222 18 228 68 Z")
private val capBrim = svgPath("M80 66 Q54 66 42 82 Q66 88 104 72 Z")
private val board = svgPath("M50 330 Q58 314 82 314 H246 Q270 314 278 330")
private val speedLines = svgPath("M-10 162 H30 M-30 188 H10 M-6 214 H34")
private val speedyBrows = svgPath("M104 166 l20 6 M216 166 l-20 6")
private val speedyMouth = svgPath("M130 214 Q160 240 190 214 Z")
private val lostMouth = svgPath("M136 222 q8 -8 16 0 t16 0 t16 0")
private val lostMapLines = svgPath("M276 134 L300 160 L320 136 M290 168 H330")
private val wink = svgPath("M108 188 Q122 178 136 188")
private val closedEyes = svgPath("M108 188 H136 M184 188 H212")
private val rightClosedEye = svgPath("M184 188 H212")
private val smile = svgPath("M134 218 Q160 236 186 218")
private val cheerMouth = svgPath("M134 216 Q160 238 186 216 Z")
private val waveArm = svgPath("M44 148 Q4 128 -2 84")
private val carryArm = svgPath("M276 158 Q314 174 324 210")
private val carriedFlap = svgPath("M302 204 L327 222 L352 206")

private val iconFlap = svgPath("M30 28 L44 39 L58 28")
private val iconCap = svgPath("M32 24 Q34 14 44 13 Q54 14 56 24 Z")

fun DrawScope.drawPaxOnSkateboard(
    face: PaxFace,
    topLeft: Offset,
    size: Float,
    squash: Float,
    blink: Boolean,
    wobbleDegrees: Float,
) {
    translate(topLeft.x, topLeft.y) {
        scale(size / PAX_WIDTH, Offset.Zero) {
            inkPath(board, Palette.SchedOrange, 9f)
            inkCircle(96f, 344f, 16f, Palette.Copper, Ink.BOLD)
            inkCircle(232f, 344f, 16f, Palette.Copper, Ink.BOLD)
            rotate(wobbleDegrees, Offset(160f, 314f)) {
                scale(1f / squash, squash, Offset(160f, 314f)) {
                    translate(0f, 12f) {
                        drawPaxBody()
                        drawPaxFace(face, blink)
                    }
                }
            }
        }
    }
}

fun DrawScope.drawPaxBody() {
    inkLine(leftLeg, 14f)
    inkLine(rightLeg, 14f)
    inkOval(100f, 302f, 24f, 11f, Palette.SchedOrange, 7f)
    inkOval(222f, 302f, 24f, 11f, Palette.SchedOrange, 7f)
    inkRect(40f, 62f, 240f, 190f, Palette.PaxBlue, Ink.HEAVY, radius = 26f)
    inkPath(flap, Palette.PaxBlueLight, Ink.HEAVY)
    inkPath(cap, Palette.GlitchPink, 9f)
    inkPath(capBrim, Palette.GlitchPink, Ink.BOLD)
    inkCircle(160f, 14f, 8f, Palette.Cream, 5f)
}

fun DrawScope.drawPaxFace(
    face: PaxFace,
    blink: Boolean,
) {
    when (face) {
        PaxFace.Speedy -> {
            inkLine(speedLines, Ink.BOLD)
            inkLine(speedyBrows, 7f)
            drawEyes(blink) {
                inkOval(122f, 186f, 12f, 15f, Palette.Ink)
                inkOval(198f, 186f, 12f, 15f, Palette.Ink)
            }
            inkPath(speedyMouth, Palette.Ink, Ink.REGULAR)
        }

        PaxFace.Lost -> {
            drawEyes(blink) {
                inkOval(122f, 190f, 10f, 13f, Palette.Ink)
                inkOval(198f, 186f, 14f, 17f, Palette.Ink)
            }
            inkLine(lostMouth, Ink.REGULAR)
            rotate(180f, Offset(300f, 150f)) {
                inkRect(262f, 118f, 80f, 62f, Palette.Cream, Ink.REGULAR, radius = 6f)
                inkLine(lostMapLines, 5f)
            }
        }

        PaxFace.Cheer -> {
            drawEyes(blink) {
                inkOval(122f, 186f, 14f, 18f, Palette.Ink)
                inkOval(198f, 186f, 14f, 18f, Palette.Ink)
                drawCircle(Palette.White, 5f, Offset(127f, 178f))
                drawCircle(Palette.White, 5f, Offset(203f, 178f))
            }
            inkPath(cheerMouth, Palette.Ink, Ink.REGULAR)
        }

        PaxFace.Delivered -> {
            inkLine(wink, 7f)
            if (blink) inkLine(rightClosedEye, 7f) else inkOval(198f, 186f, 13f, 16f, Palette.Ink)
            inkLine(smile, 7f)
        }
    }
}

private fun DrawScope.drawEyes(
    blink: Boolean,
    open: DrawScope.() -> Unit,
) {
    if (blink) inkLine(closedEyes, 7f) else open()
}

fun DrawScope.drawPaxIcon(center: Offset) {
    translate(center.x - 44f, center.y - 35f) {
        inkCircle(44f, 35f, 27f, Palette.PaxBlue, 5f, strokeColor = Palette.Cream)
        inkRect(28f, 26f, 32f, 24f, Palette.PaxBlueLight, Ink.THIN, radius = 5f)
        inkLine(iconFlap, Ink.THIN)
        inkPath(iconCap, Palette.GlitchPink, Ink.HAIRLINE)
    }
}

private val badgeFlap = svgPath("M178 541 L200 557 L222 541")
private val badgeCap = svgPath("M182 534 Q186 520 200 519 Q214 520 218 534 Z")
private val portraitFlap = svgPath("M25 42 L52 62 L79 42")
private val portraitClosedEyes = svgPath("M38 70 H46 M58 70 H66")
private val portraitCap = svgPath("M32 38 Q36 20 52 19 Q68 20 72 38 Z")

const val PAX_PORTRAIT_SIZE = 104f

fun DrawScope.drawPaxMapBadge(center: Offset) {
    translate(center.x - 200f, center.y - 560f) {
        inkCircle(200f, 560f, 40f, Palette.Cream, 7f)
        inkRect(176f, 538f, 48f, 36f, Palette.PaxBlue, 5f, radius = 7f)
        inkLine(badgeFlap, 5f)
        inkPath(badgeCap, Palette.GlitchPink, Ink.THIN)
    }
}

fun DrawScope.drawPaxPortrait(
    topLeft: Offset,
    blink: Boolean,
) {
    translate(topLeft.x, topLeft.y) {
        inkCircle(52f, 52f, 46f, Palette.BitsyYellow, 7f)
        inkRect(22f, 38f, 60f, 46f, Palette.PaxBlue, Ink.REGULAR, radius = 9f)
        inkLine(portraitFlap, Ink.REGULAR)
        if (blink) {
            inkLine(portraitClosedEyes, Ink.THIN)
        } else {
            inkOval(42f, 70f, 4f, 6f, Palette.Ink)
            inkOval(62f, 70f, 4f, 6f, Palette.Ink)
        }
        inkPath(portraitCap, Palette.GlitchPink, 5f)
    }
}

const val PAX_HERO_WIDTH = 520f
const val PAX_HERO_HEIGHT = 560f

private val heroLeftLeg = svgPath("M190 400 L160 470")
private val heroRightLeg = svgPath("M300 400 L340 466")
private val heroBoard = svgPath("M60 490 Q70 470 100 470 H420 Q450 470 460 490")
private val heroWaveArm = svgPath("M118 240 Q60 210 52 150")
private val heroCarryArm = svgPath("M392 250 Q450 280 470 330")
private val heroLetterFlap = svgPath("M442 324 L471 346 L500 326")
private val heroFlap = svgPath("M108 162 L255 272 L402 162")
private val heroSmile = svgPath("M226 356 Q254 380 286 352")
private val heroCap = svgPath("M170 154 Q176 96 254 92 Q334 92 342 154 Z")
private val heroBrim = svgPath("M150 150 Q120 150 104 168 Q130 176 176 160 Z")
private val heroClosedEyes = svgPath("M190 318 H226 M282 318 H318")

fun DrawScope.drawPaxHero(
    topLeft: Offset,
    tiltDegrees: Float,
    waveDegrees: Float,
    blink: Boolean,
) {
    translate(topLeft.x, topLeft.y) {
        rotate(tiltDegrees, Offset(PAX_HERO_WIDTH / 2, PAX_HERO_HEIGHT / 2)) {
            inkLine(heroLeftLeg, 16f)
            inkLine(heroRightLeg, 16f)
            inkPath(heroBoard, Palette.SchedOrange, Ink.HEAVY)
            inkCircle(140f, 508f, 22f, Palette.Copper, 9f)
            inkCircle(380f, 508f, 22f, Palette.Copper, 9f)
            rotate(waveDegrees, Offset(118f, 240f)) {
                inkLine(heroWaveArm, 14f)
                inkCircle(50f, 140f, 24f, Palette.White, 9f)
            }
            inkLine(heroCarryArm, 14f)
            rotate(18f, Offset(471f, 343f)) {
                inkRect(436f, 318f, 70f, 50f, Palette.Cream, Ink.BOLD, radius = 8f)
                inkLine(heroLetterFlap, Ink.REGULAR)
            }
            inkRect(100f, 150f, 310f, 250f, Palette.PaxBlue, 11f, radius = 28f)
            inkPath(heroFlap, Palette.PaxBlueLight, 11f)
            if (blink) {
                inkLine(heroClosedEyes, 9f)
            } else {
                inkOval(208f, 318f, 17f, 22f, Palette.Ink)
                inkOval(300f, 318f, 17f, 22f, Palette.Ink)
                drawCircle(Palette.White, 6f, Offset(214f, 310f))
                drawCircle(Palette.White, 6f, Offset(306f, 310f))
            }
            inkLine(heroSmile, 9f)
            inkPath(heroCap, Palette.GlitchPink, Ink.HEAVY)
            inkPath(heroBrim, Palette.GlitchPink, 9f)
            inkCircle(256f, 92f, 9f, Palette.Cream, Ink.REGULAR)
        }
    }
}

enum class PaxArms { None, WaveAndCarry }

fun DrawScope.drawPaxStanding(
    face: PaxFace,
    arms: PaxArms,
    blink: Boolean,
) {
    when (arms) {
        PaxArms.None -> {
            Unit
        }

        PaxArms.WaveAndCarry -> {
            inkLine(waveArm, 11f)
            inkCircle(-4f, 74f, 15f, Palette.White, 7f)
            inkLine(carryArm, 11f)
            rotate(14f, Offset(327f, 220f)) {
                inkRect(296f, 198f, 62f, 44f, Palette.Cream, 7f, radius = 7f)
                inkLine(carriedFlap, 5f)
            }
        }
    }
    drawPaxBody()
    drawPaxFace(face, blink)
}
