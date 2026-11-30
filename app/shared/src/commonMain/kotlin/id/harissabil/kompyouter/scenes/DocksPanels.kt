package id.harissabil.kompyouter.scenes

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.art.PaxArms
import id.harissabil.kompyouter.art.PaxFace
import id.harissabil.kompyouter.art.drawFakeMustache
import id.harissabil.kompyouter.art.drawGlitchPostmanFace
import id.harissabil.kompyouter.art.drawGlitchStanding
import id.harissabil.kompyouter.art.drawPaxBody
import id.harissabil.kompyouter.art.drawPaxFace
import id.harissabil.kompyouter.art.drawPaxStanding
import id.harissabil.kompyouter.art.drawYouStanding
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.PanelArt
import id.harissabil.kompyouter.microgames.drawEnvelope
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.drawStickerFrom
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

sealed interface TailSpot {
    data class Down(
        val x: Float,
    ) : TailSpot

    data class Right(
        val y: Float,
    ) : TailSpot

    data class Left(
        val y: Float,
    ) : TailSpot

    data object None : TailSpot
}

data class BubbleSpot(
    val topLeft: Offset,
    val width: Float,
    val fontSize: Float,
    val tail: TailSpot,
)

val captionSpot = Offset(48f, 40f)
val insetSpot = Rect(40f, 470f, 210f, 640f)

fun bubbleSpots(art: PanelArt): List<BubbleSpot> =
    when (art) {
        PanelArt.DocksNight -> {
            listOf(BubbleSpot(Offset(700f, 170f), 470f, 34f, TailSpot.Down(40f)))
        }

        PanelArt.ScribbledLabel -> {
            listOf(BubbleSpot(Offset(330f, 520f), 520f, 32f, TailSpot.Right(40f)))
        }

        PanelArt.GlitchPostman -> {
            listOf(BubbleSpot(Offset(780f, 250f), 440f, 46f, TailSpot.None))
        }

        PanelArt.PaxOffersBoard -> {
            listOf(
                BubbleSpot(Offset(60f, 110f), 560f, 32f, TailSpot.Down(220f)),
                BubbleSpot(Offset(470f, 290f), 540f, 30f, TailSpot.Down(40f)),
            )
        }

        PanelArt.MailInLines -> {
            listOf(
                BubbleSpot(Offset(560f, 110f), 430f, 34f, TailSpot.Down(40f)),
                BubbleSpot(Offset(240f, 520f), 360f, 30f, TailSpot.Left(40f)),
            )
        }

        PanelArt.FragmentToss -> {
            listOf(BubbleSpot(Offset(60f, 90f), 500f, 34f, TailSpot.Down(200f)))
        }

        PanelArt.PinkFootprints -> {
            listOf(BubbleSpot(Offset(60f, 100f), 540f, 34f, TailSpot.Down(220f)))
        }
    }

private val houseRoof = svgPath("M-62 0 L0 -54 L62 0 Z")
private val triangleStamp = svgPath("M0 0 L10 18 L-10 18 Z")
private val houseTriangle = svgPath("M0 30 L12 52 L-12 52 Z")
private val nightStars =
    listOf(
        Offset(80f, 90f),
        Offset(300f, 200f),
        Offset(520f, 60f),
        Offset(980f, 230f),
        Offset(1240f, 300f),
        Offset(1180f, 70f),
        Offset(760f, 140f),
    )
private val arrivalSpeedLines =
    svgPath(
        "M330 186 H360 M310 202 H350 M470 286 H500 M450 302 H490 M670 206 H700 M650 222 H690 M240 306 H270 M220 322 H260 M760 336 H790 M740 352 H780",
    )
private val scribble = svgPath("M-290 -20 C-200 60 -120 -60 -20 30 S140 -40 260 40 M-280 60 Q-60 120 250 70")
private val windLines = svgPath("M150 600 Q120 560 60 560 M170 610 Q110 610 40 640")
private val skidLines = svgPath("M-30 188 H40 M-50 214 H20 M-26 240 H44")
private val bigBoard = svgPath("M50 330 Q58 314 82 314 H246 Q270 314 278 330")
private val spareBoard = svgPath("M-90 0 Q-80 -18 -56 -18 H56 Q80 -18 90 0")
private val kickflipBoard = svgPath("M-100 0 Q-88 -20 -62 -20 H62 Q88 -20 100 0")
private val mailArcs = svgPath("M680 360 Q720 330 750 330 M780 330 Q820 300 850 300 M880 310 Q920 280 950 280")
private val motionArcs = svgPath("M430 520 q-30 -40 0 -80 M700 520 q30 -40 0 -80")
private val tossArc = svgPath("M500 330 Q640 230 780 330")
private val shard = svgPath("M-34 -44 L30 -52 L48 6 L14 50 L-40 30 Z")
private val shardLines = svgPath("M-18 -28 L22 -34 M-20 -6 H30 M-24 16 L10 26")
private val sparkles = svgPath("M-60 -60 l14 14 M62 -60 l-14 14 M70 40 l-16 -6")
private val pointingArm = svgPath("M450 420 L560 470")
private val footprints =
    listOf(
        Offset(520f, 500f) to Offset(520f, 500f),
        Offset(630f, 496f) to Offset(630f, 478f),
        Offset(740f, 456f) to Offset(740f, 456f),
        Offset(850f, 452f) to Offset(850f, 434f),
        Offset(960f, 412f) to Offset(960f, 412f),
        Offset(1070f, 408f) to Offset(1070f, 390f),
        Offset(1180f, 368f) to Offset(1180f, 368f),
    )

private enum class Stamp { Circle, Triangle, Square, None }

fun DrawScope.drawDocksPanel(
    art: PanelArt,
    screen: Rect,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    val bounce = bob(idle, 5f, 1600)
    when (art) {
        PanelArt.DocksNight -> drawArrival(screen, bounce, measurer, type)
        PanelArt.ScribbledLabel -> drawScribbledLabel(screen, bounce, measurer, type)
        PanelArt.GlitchPostman -> drawGlitchPostman(screen, idle, bounce, measurer, type)
        PanelArt.PaxOffersBoard -> drawOffer(screen, bounce)
        PanelArt.MailInLines -> drawMailInLines(screen, bounce, measurer, type)
        PanelArt.FragmentToss -> drawFragmentToss(screen, bounce)
        PanelArt.PinkFootprints -> drawFootprints(screen, bounce, measurer, type)
    }
}

private fun DrawScope.posed(
    at: Offset,
    rotation: Float,
    scaleX: Float,
    scaleY: Float,
    anchor: Offset,
    draw: DrawScope.() -> Unit,
) {
    translate(at.x, at.y) {
        rotate(rotation, Offset.Zero) {
            scale(scaleX, scaleY, Offset.Zero) { translate(-anchor.x, -anchor.y) { draw() } }
        }
    }
}

private fun DrawScope.drawNightDocks(screen: Rect) {
    drawRect(Palette.DocksNight, screen.topLeft, screen.size)
    nightStars.forEach { drawCircle(Palette.Cream, 3f, it) }
    inkCircle(1080f, 150f, 56f, Palette.Cream, 7f)
    drawRect(Palette.DocksDeep, Offset(screen.left, 560f), Size(screen.width, screen.bottom - 560f))
    val start = floor(screen.left / 80f) * 80f
    val wave =
        Path().apply {
            moveTo(start, 572f)
            var x = start
            while (x < screen.right) {
                quadraticTo(x + 40f, 560f, x + 80f, 572f)
                x += 80f
            }
        }
    drawPath(wave, Palette.CrashBlue, style = Stroke(5f))
    inkRect(screen.left - 10f, 520f, screen.width + 20f, 44f, Palette.Pier, 7f)
    var leg = -360f + floor((screen.left + 360f) / 110f) * 110f
    while (leg < screen.right) {
        inkRect(leg, 560f, 18f, 120f, Palette.PierLeg, 5f)
        leg += 110f
    }
}

private fun DrawScope.drawBurst(
    screen: Rect,
    center: Offset,
    base: Color,
    ray: Color,
) {
    drawRect(base, screen.topLeft, screen.size)
    val reach = 2_400f
    repeat(24) { index ->
        val from = index * 15f * PI.toFloat() / 180f
        val to = from + 7.5f * PI.toFloat() / 180f
        val wedge =
            Path().apply {
                moveTo(center.x, center.y)
                lineTo(center.x + cos(from) * reach, center.y + sin(from) * reach)
                lineTo(center.x + cos(to) * reach, center.y + sin(to) * reach)
                close()
            }
        drawPath(wedge, ray)
    }
}

private fun DrawScope.drawBoardHouse(
    at: Offset,
    size: Float,
    door: Color,
    stamp: Stamp,
) {
    translate(at.x, at.y) {
        scale(size, Offset.Zero) {
            inkPath(houseRoof, Palette.Copper, 7f)
            inkRect(-52f, 0f, 104f, 84f, Palette.Cream, 7f)
            inkRect(-22f, 20f, 44f, 64f, door, Ink.REGULAR, radius = 4f)
            when (stamp) {
                Stamp.Circle -> drawCircle(Palette.Ink, 10f, Offset(0f, 42f))
                Stamp.Triangle -> drawPath(houseTriangle, Palette.Ink)
                Stamp.Square -> drawRect(Palette.Ink, Offset(-10f, 32f), Size(20f, 20f))
                Stamp.None -> Unit
            }
        }
    }
}

private fun DrawScope.drawMail(
    at: Offset,
    tilt: Float,
    size: Float,
    fill: Color,
    stamp: Stamp,
) {
    drawEnvelope(fill, at, tilt, size) {
        when (stamp) {
            Stamp.Circle -> drawCircle(Palette.Ink, 9f, Offset(0f, 10f))
            Stamp.Triangle -> drawPath(triangleStamp, Palette.Ink)
            Stamp.Square -> drawRect(Palette.Ink, Offset(-9f, 2f), Size(18f, 18f))
            Stamp.None -> Unit
        }
    }
}

private fun DrawScope.drawQuestionMark(
    measurer: TextMeasurer,
    type: GameType,
) {
    drawStickerFrom(
        measurer,
        Labels.Stage.MISSING_MARK,
        Sticker(type.display, 64f, Palette.BitsyYellow, outline = 6f, shadow = 0f),
        Offset(270f, -12f),
    )
}

private fun DrawScope.drawLostPax(
    measurer: TextMeasurer,
    type: GameType,
) {
    drawPaxBody()
    drawPaxFace(PaxFace.Lost, blink = false)
    drawQuestionMark(measurer, type)
}

private fun DrawScope.drawArrival(
    screen: Rect,
    bounce: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawNightDocks(screen)
    drawBoardHouse(Offset(260f, 430f), 0.9f, Palette.PaxBlue, Stamp.Circle)
    drawBoardHouse(Offset(1010f, 430f), 0.9f, Palette.GlitchPink, Stamp.Square)
    listOf(
        Offset(930f, 470f) to -14f,
        Offset(1010f, 445f) to 8f,
        Offset(1090f, 480f) to -4f,
        Offset(960f, 500f) to 18f,
        Offset(1060f, 505f) to -20f,
    ).forEach { (at, tilt) -> drawMail(at, tilt, 0.7f, Palette.PaxBlueLight, Stamp.Circle) }
    drawPath(arrivalSpeedLines, Palette.Cream, alpha = 0.5f, style = Stroke(6f, cap = StrokeCap.Round))
    listOf(
        Triple(Offset(420f, 180f), -20f, Palette.BitsyYellow to Stamp.Triangle),
        Triple(Offset(560f, 280f), 14f, Palette.GlitchPink to Stamp.Square),
        Triple(Offset(760f, 200f), -8f, Palette.PaxBlueLight to Stamp.Circle),
        Triple(Offset(330f, 300f), 26f, Palette.BitsyYellow to Stamp.Triangle),
        Triple(Offset(850f, 330f), -30f, Palette.GlitchPink to Stamp.Square),
    ).forEachIndexed { index, (at, tilt, look) ->
        val lift = if (index % 2 == 0) bounce else -bounce
        drawMail(at + Offset(0f, lift), tilt, 0.75f, look.first, look.second)
    }
    posed(Offset(640f, 600f), 0f, 0.753f, 0.753f, Offset(189f, 313f)) { drawLostPax(measurer, type) }
}

private fun DrawScope.drawScribbledLabel(
    screen: Rect,
    bounce: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawBurst(screen, Offset(560f, 300f), Palette.DocksBurst, Palette.DocksBurstRay)
    translate(560f, 300f) {
        rotate(-6f, Offset.Zero) {
            drawRoundRect(Palette.Ink, Offset(-330f, -156f), Size(660f, 340f), CornerRadius(30f))
            inkRect(-330f, -170f, 660f, 340f, Palette.Cream, Ink.HEAVY, radius = 30f)
            drawStickerFrom(
                measurer,
                Labels.Stage.DELIVER_TO,
                Sticker(type.body, 40f, Palette.Pier, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
                Offset(-270f, -128f),
            )
            drawStickerFrom(
                measurer,
                Labels.Stage.SAMPLE_NAME,
                Sticker(type.terminal, 110f, Palette.Ink, outline = 0f, shadow = 0f),
                Offset(-270f, -78f),
            )
            drawPath(scribble, Palette.GlitchPink, style = Stroke(16f, cap = StrokeCap.Round))
            rotate(-8f, Offset(40f, 128f)) {
                drawStickerFrom(
                    measurer,
                    Labels.Art.SCRAMBLED,
                    Sticker(type.display, 56f, Palette.GlitchPink, outline = 0f, shadow = 0f),
                    Offset(40f, 82f),
                )
            }
        }
    }
    posed(Offset(1080f, 700f + bounce), -8f, 0.813f, 0.813f, Offset(189f, 313f)) { drawLostPax(measurer, type) }
}

private fun DrawScope.drawGlitchPostman(
    screen: Rect,
    idle: Long,
    bounce: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawBurst(screen, Offset(470f, 400f), Palette.GlitchPink, Palette.GlitchBurstRay)
    val jitter =
        if (idle ==
            0L
        ) {
            Offset.Zero
        } else {
            Offset(((idle / 180) % 3 - 1).toFloat(), ((idle / 240) % 3 - 1).toFloat())
        }
    posed(Offset(470f, 690f), 0f, 1.884f, 1.884f, Offset(124f, 304f)) {
        drawGlitchStanding(jitter)
        drawGlitchPostmanFace()
    }
    drawFakeMustache(Offset(480f, 440f), 1.6f)
    listOf(Offset(210f, 270f) to -12f, Offset(240f, 370f) to 6f, Offset(220f, 470f) to -4f).forEachIndexed {
        index,
        (at, tilt),
        ->
        val lift = if (index % 2 == 0) bounce else -bounce
        val center = at + Offset(0f, lift)
        drawMail(center, tilt, 0.9f, Palette.PaxBlueLight, Stamp.None)
        rotate(tilt, center) {
            drawSticker(
                measurer,
                Labels.Art.GLITCH_STAMP,
                Sticker(type.display, 30f, Palette.GlitchPink, outline = 0f, shadow = 0f),
                center + Offset(0f, 2f),
            )
        }
    }
}

private fun DrawScope.drawOffer(
    screen: Rect,
    bounce: Float,
) {
    drawNightDocks(screen)
    drawPath(windLines, Palette.Cream, alpha = 0.6f, style = Stroke(8f, cap = StrokeCap.Round))
    posed(Offset(360f, 610f), 0f, 0.965f, 0.965f, Offset(156.2f, 360f)) {
        inkLine(skidLines, Ink.BOLD)
        inkPath(bigBoard, Palette.SchedOrange, 9f)
        inkCircle(96f, 344f, 16f, Palette.Copper, Ink.BOLD)
        inkCircle(232f, 344f, 16f, Palette.Copper, Ink.BOLD)
        translate(0f, 12f) { drawPaxStanding(PaxFace.Cheer, PaxArms.WaveAndCarry, blink = false) }
    }
    translate(660f, 560f + bounce) {
        rotate(-12f, Offset.Zero) {
            inkPath(spareBoard, Palette.SchedOrange, Ink.BOLD)
            inkCircle(-50f, 12f, 13f, Palette.Copper, Ink.REGULAR)
            inkCircle(50f, 12f, 13f, Palette.Copper, Ink.REGULAR)
        }
    }
    posed(Offset(900f, 610f), 0f, 0.89f, 0.89f, Offset(56.5f, 292f)) { drawYouStanding(blink = false) }
}

private fun DrawScope.drawMailInLines(
    screen: Rect,
    bounce: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawNightDocks(screen)
    drawBoardHouse(Offset(820f, 430f), 0.8f, Palette.PaxBlue, Stamp.Circle)
    drawBoardHouse(Offset(980f, 430f), 0.8f, Palette.BitsyYellow, Stamp.Triangle)
    drawBoardHouse(Offset(1140f, 430f), 0.8f, Palette.GlitchPink, Stamp.Square)
    drawPath(
        mailArcs,
        Palette.Cream,
        style = Stroke(5f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 14f))),
    )
    drawMail(Offset(760f, 330f), -6f, 0.62f, Palette.PaxBlueLight, Stamp.Circle)
    drawMail(Offset(860f, 300f), -6f, 0.62f, Palette.BitsyYellow, Stamp.Triangle)
    drawMail(Offset(960f, 280f), -6f, 0.62f, Palette.GlitchPink, Stamp.Square)
    posed(Offset(560f, 470f + bounce), -18f, 0.847f, 0.847f, Offset(160f, 313f)) {
        drawPaxBody()
        drawPaxFace(PaxFace.Delivered, blink = false)
        rotate(-12f, Offset(230f, 120f)) {
            drawRoundRect(Palette.KompyLime, Offset(196f, 98f), Size(70f, 44f), CornerRadius(8f), style = Stroke(7f))
            drawSticker(
                measurer,
                Labels.Art.OK_STAMP,
                Sticker(type.display, 30f, Palette.KompyLime, outline = 0f, shadow = 0f),
                Offset(231f, 121f),
            )
        }
    }
    translate(560f, 560f + bounce) {
        rotate(14f, Offset.Zero) {
            inkPath(kickflipBoard, Palette.SchedOrange, Ink.BOLD)
            inkCircle(-56f, 14f, 14f, Palette.Copper, Ink.REGULAR)
            inkCircle(56f, 14f, 14f, Palette.Copper, Ink.REGULAR)
        }
    }
    drawPath(motionArcs, Palette.Cream, style = Stroke(6f, cap = StrokeCap.Round))
}

private fun DrawScope.drawFragmentToss(
    screen: Rect,
    bounce: Float,
) {
    drawNightDocks(screen)
    posed(Offset(360f, 610f), 0f, 1.042f, 1.042f, Offset(130f, 313f)) {
        drawPaxBody()
        drawPaxFace(PaxFace.Speedy, blink = false)
    }
    drawPath(
        tossArc,
        Palette.Cream,
        style = Stroke(6f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 16f))),
    )
    translate(820f, 360f + bounce) {
        scale(1.15f, Offset.Zero) {
            drawCircle(Palette.PaxBlue, 74f, Offset.Zero, alpha = 0.22f)
            inkPath(shard, Palette.PaxBlue, Ink.BOLD)
            inkLine(shardLines, 5f)
            drawPath(sparkles, Palette.Cream, style = Stroke(6f, cap = StrokeCap.Round))
        }
    }
    posed(Offset(900f, 610f), 8f, 0.719f, 0.719f, Offset(56.5f, 292f)) { drawYouStanding(blink = false) }
}

private fun DrawScope.drawFootprints(
    screen: Rect,
    bounce: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawNightDocks(screen)
    footprints.forEach { (center, pivot) ->
        rotate(-12f, pivot) {
            val oval = Rect(center.x - 22f, center.y - 14f, center.x + 22f, center.y + 14f)
            drawOval(Palette.GlitchPink, oval.topLeft, oval.size)
            drawOval(Palette.Ink, oval.topLeft, oval.size, style = Stroke(5f))
        }
    }
    translate(1210f, 360f) {
        inkRect(-60f, -70f, 120f, 70f, Palette.WallCap, 7f, radius = 10f)
        drawSticker(
            measurer,
            Labels.Art.MEMORY_SIGN,
            Sticker(type.display, 26f, Palette.Ink, outline = 0f, shadow = 0f),
            Offset(0f, -33f),
        )
        drawLine(Palette.Ink, Offset.Zero, Offset(0f, 240f), strokeWidth = Ink.HEAVY)
    }
    posed(Offset(330f, 610f + bounce), 0f, -0.873f, 0.873f, Offset(189f, 313f)) { drawLostPax(measurer, type) }
    translate(0f, bounce) {
        inkLine(pointingArm, 14f)
        inkCircle(566f, 473f, 16f, Palette.White, 7f)
    }
}
