package id.harissabil.kompyouter.scenes

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import id.harissabil.kompyouter.art.PaxFace
import id.harissabil.kompyouter.art.YOU_CURSOR_HEIGHT
import id.harissabil.kompyouter.art.drawGlitchPeeking
import id.harissabil.kompyouter.art.drawPaxOnSkateboard
import id.harissabil.kompyouter.art.drawYouArrow
import id.harissabil.kompyouter.core.microgames.network.Mark
import id.harissabil.kompyouter.core.story.PanelArt
import id.harissabil.kompyouter.microgames.drawEnvelope
import id.harissabil.kompyouter.microgames.drawLetter
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath

private val houseRoof = svgPath("M0 50 L60 0 L120 50 Z")
private val scribble = svgPath("M40 120 L90 90 L130 140 L180 92 L220 150 L270 96 L320 146 L370 100 L410 140")
private val scribbleTwo = svgPath("M60 190 L120 160 L160 214 L210 170 L260 220 L310 176 L360 214")
private val mustache = svgPath("M64 138 Q84 124 102 138 Q120 124 140 138 Q120 152 102 144 Q84 152 64 138 Z")
private val spareBoard = svgPath("M0 20 Q8 0 30 0 H150 Q172 0 180 20")
private val shard = svgPath("M0 20 L18 0 L44 8 L40 34 L14 40 Z")
private val arc = svgPath("M150 150 Q300 20 440 140")
private val footprint = svgPath("M0 0 Q8 -14 16 0 Q8 10 0 0 Z")
private val flyingLetters = listOf(Offset(90f, 120f), Offset(200f, 210f), Offset(330f, 90f), Offset(120f, 260f))

fun panelBackground(art: PanelArt): Color =
    when (art) {
        PanelArt.DocksNight, PanelArt.MailInLines, PanelArt.PinkFootprints -> Palette.DocksNight
        PanelArt.ScribbledLabel -> Palette.DocksSky
        PanelArt.GlitchPostman -> Palette.BossNight
        PanelArt.PaxOffersBoard -> Palette.PaxBlue
        PanelArt.FragmentToss -> Palette.BitsyYellow
    }

fun DrawScope.drawPanelArt(
    art: PanelArt,
    size: Size,
    idle: Long,
) {
    val bounce = bob(idle, 4f, 1600)
    drawRect(panelBackground(art), Offset.Zero, size)
    when (art) {
        PanelArt.DocksNight -> drawDocksArrival(size, bounce)
        PanelArt.ScribbledLabel -> drawScribbledLabel(size)
        PanelArt.GlitchPostman -> drawGlitchPostman(size, bounce)
        PanelArt.PaxOffersBoard -> drawPaxOffersBoard(size, bounce)
        PanelArt.MailInLines -> drawMailInLines(size, idle, bounce)
        PanelArt.FragmentToss -> drawFragmentToss(size, bounce)
        PanelArt.PinkFootprints -> drawPinkFootprints(size)
    }
}

private fun DrawScope.drawDocksArrival(
    size: Size,
    bounce: Float,
) {
    inkCircle(size.width - 110f, 90f, 60f, Palette.Cream, Ink.REGULAR)
    drawRect(Palette.DocksDeep, Offset(0f, size.height - 70f), Size(size.width, 70f))
    val house = Offset(size.width * 0.55f, size.height - 170f)
    drawHouse(house, Palette.GlitchPink, Palette.Cream)
    repeat(5) { index ->
        val pile = Offset(house.x + 20f + index * 24f, size.height - 74f - (index % 2) * 18f)
        drawEnvelope(Palette.PaxBlue, pile, (index - 2) * 12f, 0.5f) {}
    }
    flyingLetters.forEachIndexed { index, at ->
        val lift = if (index % 2 == 0) bounce else -bounce
        drawEnvelope(Palette.PaxBlue, at + Offset(0f, lift), index * 22f - 30f, 0.7f) {}
    }
}

private fun DrawScope.drawScribbledLabel(size: Size) {
    translate(size.width / 2 - 230f, size.height / 2 - 140f) {
        inkRect(0f, 0f, 460f, 280f, Palette.Cream, Ink.BOLD, radius = 18f)
        repeat(4) { row -> drawRect(Palette.InkSoft, Offset(40f, 60f + row * 50f), Size(300f - row * 40f, 10f)) }
        inkLine(scribble, 12f, Palette.GlitchPink)
        inkLine(scribbleTwo, 12f, Palette.GlitchPink)
    }
}

private fun DrawScope.drawGlitchPostman(
    size: Size,
    bounce: Float,
) {
    translate(size.width / 2 - 140f, size.height - 210f + bounce) {
        scale(1.2f, Offset(100f, 170f)) {
            drawGlitchPeeking(Offset.Zero, Offset(-2f, 2f))
            inkPath(mustache, Palette.Ink, 3f)
        }
    }
    repeat(3) { index ->
        drawEnvelope(
            Palette.Cream,
            Offset(size.width / 2 + 130f, size.height - 60f - index * 34f),
            (index - 1) * 6f,
            0.8f,
        ) {
            drawLine(Palette.GlitchPink, Offset(-20f, 14f), Offset(20f, 6f), strokeWidth = 6f)
        }
    }
}

private fun DrawScope.drawPaxOffersBoard(
    size: Size,
    bounce: Float,
) {
    drawRect(Palette.Deck, Offset(0f, size.height - 40f), Size(size.width, 40f))
    drawPaxOnSkateboard(PaxFace.Speedy, Offset(size.width * 0.1f, size.height - 300f), 260f, 1f, false, -8f)
    translate(size.width * 0.5f, size.height - 150f + bounce) {
        rotate(-14f, Offset(90f, 10f)) {
            inkPath(spareBoard, Palette.SchedOrange, Ink.BOLD)
            inkCircle(30f, 30f, 14f, Palette.Copper, Ink.REGULAR)
            inkCircle(150f, 30f, 14f, Palette.Copper, Ink.REGULAR)
        }
    }
    drawYouArrow(Offset(size.width * 0.78f, size.height - 230f + bounce), YOU_CURSOR_HEIGHT * 2.2f, tiltDegrees = -20f)
}

private fun DrawScope.drawMailInLines(
    size: Size,
    idle: Long,
    bounce: Float,
) {
    drawRect(Palette.DocksDeep, Offset(0f, size.height - 60f), Size(size.width, 60f))
    listOf(Palette.BitsyYellow, Palette.GlitchPink, Palette.GlitchCyan).forEachIndexed { index, door ->
        val house = Offset(size.width - 380f + index * 120f, size.height - 160f)
        drawHouse(house, Palette.Cream, door)
    }
    repeat(5) { index ->
        drawLetter(
            Mark.entries[index % 3],
            Offset(330f + index * 70f + (idle % 700) / 10f, size.height - 120f),
            0f,
            0.45f,
        )
    }
    rotate(-20f + bounce * 3f, Offset(150f, size.height / 2)) {
        drawPaxOnSkateboard(PaxFace.Delivered, Offset(40f, size.height - 300f), 230f, 1f, false, 0f)
    }
}

private fun DrawScope.drawFragmentToss(
    size: Size,
    bounce: Float,
) {
    drawPaxOnSkateboard(PaxFace.Delivered, Offset(30f, size.height - 250f), 220f, 1f, false, 6f)
    drawPath(arc, Palette.Ink, style = Stroke(4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 12f))))
    translate(size.width / 2 + 20f, 40f + bounce) { inkPath(shard, Palette.KompyLime, Ink.REGULAR) }
    drawYouArrow(Offset(size.width - 150f, size.height - 190f), YOU_CURSOR_HEIGHT * 1.5f, tiltDegrees = 10f)
}

private fun DrawScope.drawPinkFootprints(size: Size) {
    drawPaxOnSkateboard(PaxFace.Lost, Offset(30f, size.height - 250f), 220f, 1f, false, 0f)
    repeat(7) { index ->
        val step = Offset(290f + index * 60f, size.height - 60f - (index % 2) * 24f - index * 14f)
        translate(step.x, step.y) { scale(1.6f, Offset.Zero) { drawPath(footprint, Palette.GlitchPink) } }
    }
}

private fun DrawScope.drawHouse(
    topLeft: Offset,
    wall: Color,
    door: Color,
) {
    translate(topLeft.x, topLeft.y) {
        inkPath(houseRoof, Palette.Copper, Ink.REGULAR)
        inkRect(10f, 50f, 100f, 80f, wall, Ink.REGULAR)
        inkRect(42f, 78f, 36f, 52f, door, Ink.REGULAR, radius = 5f)
    }
}
