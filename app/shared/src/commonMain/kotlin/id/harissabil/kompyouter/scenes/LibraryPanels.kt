package id.harissabil.kompyouter.scenes

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.art.InterMood
import id.harissabil.kompyouter.art.drawGlitchPostmanFace
import id.harissabil.kompyouter.art.drawGlitchStanding
import id.harissabil.kompyouter.art.drawInter
import id.harissabil.kompyouter.art.drawYouStanding
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.sin

private val bookColors =
    listOf(
        Palette.InterTeal,
        Palette.SchedOrange,
        Palette.GaryPurple,
        Palette.BitsyYellow,
        Palette.PaxBlue,
        Palette.GlitchPink,
        Palette.KompyLime,
        Palette.Case,
    )
private val shelfBottoms = listOf(170f, 360f, 550f)
private val wingLeft = svgPath("M0 0 L-60 -20 L-60 20 L0 36 Z")
private val wingRight = svgPath("M0 0 L60 -20 L60 20 L0 36 Z")
private val wingLines = svgPath("M-50 -10 L-8 2 M50 -10 L8 2")
private val windowBars = svgPath("M1030 60 V360 M900 210 H1160")
private val pageLeft = svgPath("M0 -120 Q-120 -150 -230 -120 V120 Q-120 90 0 120 Z")
private val pageRight = svgPath("M0 -120 Q120 -150 230 -120 V120 Q120 90 0 120 Z")
private val bookSpine = svgPath("M0 -120 V120")
private val scribble = svgPath("M620 470 C660 440 700 500 760 460")
private val crayonTip = svgPath("M-12 40 L0 70 L12 40 Z")
private val shard = svgPath("M-34 -44 L30 -52 L48 6 L14 50 L-40 30 Z")
private val shardLines = svgPath("M-18 -28 L22 -34 M-20 -6 H30 M-24 16 L10 26")
private val shardSparkles = svgPath("M-60 -60 l14 14 M62 -60 l-14 14 M70 40 l-16 -6")
private val interAnchor = Offset(120f, 316f)
private val youAnchor = Offset(56.5f, 292f)

private data class Flap(
    val at: Offset,
    val rotation: Float,
    val color: Color,
)

private val flaps =
    listOf(
        Flap(Offset(260f, 120f), -14f, Palette.GlitchPink),
        Flap(Offset(520f, 80f), 10f, Palette.PaxBlue),
        Flap(Offset(700f, 160f), -6f, Palette.BitsyYellow),
        Flap(Offset(380f, 250f), 18f, Palette.KompyLime),
    )

private fun DrawScope.drawShelves(screen: Rect) {
    drawRect(Palette.LibraryDoor, screen.topLeft, screen.size)
    shelfBottoms.forEachIndexed { row, bottom ->
        var x = -380f
        var index = row
        while (x < screen.right) {
            val width = 34f + (index * 7) % 18
            val height = 130f + (index * 23) % 40
            if (x + width >
                screen.left
            ) {
                inkRect(x, bottom - height, width, height, bookColors[index % bookColors.size], 4f, radius = 4f)
            }
            x += width + 4f
            index += 1
        }
        inkRect(screen.left - 10f, bottom, screen.width + 20f, 16f, Palette.LibraryShelf, 5f)
    }
    inkRect(screen.left - 10f, 566f, screen.width + 20f, screen.bottom - 560f, Palette.LibraryFloor, 7f)
}

private fun DrawScope.drawLibraryWindow(lit: Boolean) {
    inkRect(900f, 60f, 260f, 300f, Palette.CityNight, 8f, radius = 20f)
    inkLine(windowBars, 6f)
    inkCircle(1090f, 140f, 18f, Palette.BitsyYellow, 5f)
    inkCircle(970f, 280f, 18f, if (lit) Palette.BitsyYellow else Palette.LampOff, 5f)
}

private fun DrawScope.drawOpenBook(
    at: Offset,
    rotation: Float,
    size: Float,
    lines: List<String>,
    color: (Int) -> Color,
    measurer: TextMeasurer,
    type: GameType,
) {
    translate(at.x, at.y) {
        rotate(rotation, Offset.Zero) {
            scale(size, Offset.Zero) {
                inkPath(pageLeft, Palette.Paper, 8f)
                inkPath(pageRight, Palette.Paper, 8f)
                inkLine(bookSpine, 6f)
                lines.forEachIndexed { index, line ->
                    val style = Sticker(type.terminal, 34f, color(index), 0f, 0f)
                    val width = measureSticker(measurer, line, style).width
                    drawSticker(measurer, line, style, Offset(-200f + width / 2f, -70f + index * 46f))
                }
            }
        }
    }
}

private fun DrawScope.drawShard(
    center: Offset,
    size: Float,
    color: Color,
) {
    translate(center.x, center.y) {
        scale(size, Offset.Zero) {
            drawCircle(color, 74f, Offset.Zero, alpha = 0.22f)
            inkPath(shard, color, 8f)
            inkLine(shardLines, 5f)
            drawPath(shardSparkles, Palette.Cream, style = Stroke(6f, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.drawMark(
    mark: String,
    center: Offset,
    size: Float,
    color: Color,
    measurer: TextMeasurer,
    type: GameType,
) = drawSticker(measurer, mark, Sticker(type.display, size, color, outline = 6f, shadow = 0f), center)

internal fun DrawScope.drawFlappingBooks(
    screen: Rect,
    idle: Long,
    bounce: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawShelves(screen)
    drawLibraryWindow(lit = false)
    flaps.forEachIndexed { index, flap ->
        val beat = if (idle == 0L) 1f else 0.75f + 0.25f * sin(idle / 120.0 + index).toFloat()
        translate(flap.at.x, flap.at.y + if (index % 2 == 0) bounce else -bounce) {
            rotate(flap.rotation, Offset.Zero) {
                scale(0.9f, 0.9f * beat, Offset.Zero) {
                    inkPath(wingLeft, flap.color, 6f)
                    inkPath(wingRight, flap.color, 6f)
                    inkLine(wingLines, 4f, Palette.Paper)
                }
            }
        }
    }
    posed(Offset(520f, 650f), 0f, 0.915f, 0.915f, Offset(111.4f, 316f)) {
        drawMark(Labels.Art.QUESTION, Offset(216f, 22f), 56f, Palette.BitsyYellow, measurer, type)
        drawMark(Labels.Art.QUESTION, Offset(2f, 56f), 40f, Palette.BitsyYellow, measurer, type)
        drawInter(InterMood.Confused, blink = false, arms = false, measurer = measurer, type = type)
    }
}

internal fun DrawScope.drawPinkScribbles(
    screen: Rect,
    bounce: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(Palette.LibraryDim, screen.topLeft, screen.size)
    posed(Offset(330f, 760f + bounce), 0f, 1.677f, 1.677f, Offset(123f, 316f)) {
        drawInter(InterMood.Reading, blink = false, arms = false, measurer = measurer, type = type)
    }
    drawOpenBook(Offset(700f, 520f), -6f, 0.9f, Labels.Art.scribbledCode, {
        if (it ==
            2
        ) {
            Palette.GlitchPink
        } else {
            Palette.Ink
        }
    }, measurer, type)
    drawPath(scribble, Palette.GlitchPink, style = Stroke(8f, cap = StrokeCap.Round))
}

internal fun DrawScope.drawGlitchCrayon(
    screen: Rect,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(Palette.GlitchPink, screen.topLeft, screen.size)
    drawOpenBook(Offset(560f, 560f), 4f, 1.1f, Labels.Art.glitchCode, { Palette.GlitchPink }, measurer, type)
    val jitter =
        if (idle ==
            0L
        ) {
            Offset.Zero
        } else {
            Offset(((idle / 180) % 3 - 1).toFloat(), ((idle / 240) % 3 - 1).toFloat())
        }
    posed(Offset(300f, 470f), -8f, 1.304f, 1.304f, Offset(124f, 304f)) {
        drawGlitchStanding(jitter)
        drawGlitchPostmanFace()
    }
    val scrawl = if (idle == 0L) 0f else sin(idle / 90.0).toFloat() * 4f
    translate(450f + scrawl, 420f) {
        rotate(40f, Offset.Zero) {
            inkRect(-12f, -80f, 24f, 120f, Palette.GlitchPink, 6f, radius = 6f)
            inkPath(crayonTip, Palette.GlitchPink, 5f)
        }
    }
}

internal fun DrawScope.drawInterPeers(
    screen: Rect,
    bounce: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawShelves(screen)
    posed(Offset(430f, 650f), 0f, 1.484f, 1.484f, interAnchor) {
        drawInter(InterMood.Smug, blink = false, arms = true, measurer = measurer, type = type)
    }
    posed(Offset(900f, 650f + bounce), 0f, 0.651f, 0.651f, youAnchor) { drawYouStanding(blink = false) }
}

internal fun DrawScope.drawBooksShelved(
    screen: Rect,
    bounce: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawShelves(screen)
    drawLibraryWindow(lit = true)
    posed(Offset(480f, 650f + bounce), 0f, 1.065f, 1.065f, interAnchor) {
        drawInter(InterMood.Smug, blink = false, arms = true, measurer = measurer, type = type)
    }
}

internal fun DrawScope.drawBookmarkFragment(
    screen: Rect,
    bounce: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawShelves(screen)
    posed(Offset(400f, 650f), 0f, 1.148f, 1.148f, Offset(123f, 316f)) {
        drawMark(Labels.Art.EXCLAIM, Offset(212f, 22f), 64f, Palette.KompyLime, measurer, type)
        drawInter(InterMood.Eureka, blink = false, arms = false, measurer = measurer, type = type)
    }
    drawShard(Offset(640f, 380f + bounce), 1f, Palette.InterTeal)
    inkRect(616f, 300f + bounce, 20f, 90f, Palette.GlitchPink, 5f)
    posed(Offset(900f, 650f), 0f, 0.685f, 0.685f, youAnchor) { drawYouStanding(blink = false) }
}

internal fun DrawScope.drawKernelKey(
    screen: Rect,
    bounce: Float,
) {
    drawBurst(screen, Offset(860f, 360f), Palette.Cream, Palette.KeyGlow)
    listOf(
        Offset(725f, 276f) to Palette.BitsyYellow,
        Offset(797f, 195f) to Palette.SchedOrange,
        Offset(896f, 195f) to Palette.PaxBlue,
        Offset(977f, 276f) to Palette.GaryPurple,
        Offset(860f, 366f) to Palette.InterTeal,
    ).forEach { (center, color) -> drawShard(center + Offset(0f, bounce), 0.9f, color) }
    translate(860f, 560f - bounce) {
        drawCircle(Palette.BitsyYellow, 58f, Offset(0f, -40f), style = Stroke(22f))
        drawCircle(Palette.Ink, 58f, Offset(0f, -40f), style = Stroke(6f))
        inkRect(-14f, 10f, 28f, 110f, Palette.BitsyYellow, 6f, radius = 6f)
        inkRect(14f, 70f, 34f, 18f, Palette.BitsyYellow, 5f)
        inkRect(14f, 98f, 24f, 16f, Palette.BitsyYellow, 5f)
    }
}
