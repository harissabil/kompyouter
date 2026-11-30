package id.harissabil.kompyouter.kompydex

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.kompydex.Diagram
import id.harissabil.kompyouter.core.microgames.network.Mark
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.microgames.drawLetter
import id.harissabil.kompyouter.microgames.drawSpikyPacket
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath

private const val DIAGRAM_WIDTH = 240f
private const val DIAGRAM_HEIGHT = 110f
private val junctionLines = svgPath("M30 55 H120 L150 25 H215 M150 25 L120 55 L150 85 H215 M120 55 H215")
private val requestArrow = svgPath("M120 92 Q120 104 108 104 H70 M80 96 L70 104 L80 112")
private val nameArrow = svgPath("M112 55 H140 M130 47 L140 55 L130 63")
private val photoHills = svgPath("M16 78 L40 56 L56 70 L66 60 L80 78")
private val wallPath = svgPath("M120 30 H226")
private val road = svgPath("M0 77 H240")
private const val MISSING = 3

fun diagramFor(microgame: MicrogameId): Diagram =
    when (microgame) {
        MicrogameId.PacketRush -> Diagram.Junction
        MicrogameId.Firewall -> Diagram.BrickWall
        MicrogameId.LostPacket -> Diagram.NumberedGap
        MicrogameId.NameLookup -> Diagram.NameToAddress
        MicrogameId.TrafficJam -> Diagram.CrowdedRoad
    }

fun DrawScope.drawDiagram(
    diagram: Diagram,
    bounds: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    inkRect(bounds.left, bounds.top, bounds.width, bounds.height, Palette.PaxBlue, Ink.REGULAR, radius = 14f)
    val fit = minOf(bounds.width / DIAGRAM_WIDTH, bounds.height / DIAGRAM_HEIGHT)
    clipRect(bounds.left, bounds.top, bounds.right, bounds.bottom) {
        translate(bounds.center.x - DIAGRAM_WIDTH * fit / 2, bounds.center.y - DIAGRAM_HEIGHT * fit / 2) {
            scale(fit, Offset.Zero) { drawDiagramContent(diagram, measurer, type) }
        }
    }
}

private fun DrawScope.drawDiagramContent(
    diagram: Diagram,
    measurer: TextMeasurer,
    type: GameType,
) {
    when (diagram) {
        Diagram.Junction -> {
            inkRect(8f, 42f, 30f, 26f, Palette.Cream, Ink.THIN, radius = 4f)
            inkLine(junctionLines, Ink.REGULAR)
        }

        Diagram.PhotoInEnvelopes -> {
            inkRect(12f, 22f, 70f, 60f, Palette.BitsyYellow, Ink.THIN, radius = 6f)
            drawCircle(Palette.Ink, 8f, Offset(34f, 42f))
            inkLine(photoHills, Ink.THIN)
            listOf(Offset(130f, 34f), Offset(186f, 34f), Offset(130f, 80f), Offset(186f, 80f)).forEach {
                drawLetter(Mark.Square, it, 0f, 0.5f)
            }
        }

        Diagram.BrickWall -> {
            repeat(
                4,
            ) { row ->
                repeat(
                    2,
                ) { column -> inkRect(140f + column * 34f, 10f + row * 24f, 32f, 22f, Palette.Brick, 3f) }
            }
            drawLetter(Mark.Circle, Offset(90f, 30f), 0f, 0.5f)
            drawSpikyPacket(Offset(100f, 80f), 0f, 0.45f)
            inkLine(wallPath, 4f, Palette.Cream, dashes = floatArrayOf(4f, 10f))
        }

        Diagram.NumberedGap -> {
            val digit = Sticker(type.display, 22f, Palette.Ink, outline = 0f, shadow = 0f)
            (1..5).forEach { number ->
                val left = 10f + (number - 1) * 46f
                if (number == MISSING) {
                    inkRect(left, 30f, 38f, 34f, Palette.PaxBlue, Ink.THIN, radius = 6f, dashes = floatArrayOf(6f, 6f))
                } else {
                    inkRect(left, 30f, 38f, 34f, Palette.Cream, Ink.THIN, radius = 6f)
                    drawSticker(measurer, number.toString(), digit, Offset(left + 19f, 48f))
                }
            }
            inkLine(requestArrow, Ink.THIN, Palette.Cream)
            drawSticker(measurer, MISSING.toString(), digit.copy(fill = Palette.BitsyYellow), Offset(130f, 98f))
        }

        Diagram.NameToAddress -> {
            val terminal = Sticker(type.terminal, 24f, Palette.Ink, outline = 0f, shadow = 0f)
            inkRect(6f, 38f, 104f, 34f, Palette.Cream, Ink.THIN, radius = 6f)
            drawSticker(measurer, Labels.Stage.SAMPLE_NAME, terminal, Offset(58f, 55f))
            inkLine(nameArrow, Ink.REGULAR, Palette.Cream)
            inkRect(146f, 38f, 90f, 34f, Palette.Cream, Ink.THIN, radius = 6f)
            drawSticker(measurer, Labels.Stage.SAMPLE_ADDRESS, terminal, Offset(191f, 55f))
        }

        Diagram.CrowdedRoad -> {
            drawRect(Palette.DocksBelt, Offset(0f, 62f), Size(DIAGRAM_WIDTH, 30f))
            inkLine(road, 3f, Palette.Copper, dashes = floatArrayOf(10f, 10f))
            listOf(Mark.Triangle, Mark.Circle, Mark.Square, Mark.Diamond, Mark.Circle).forEachIndexed { index, mark ->
                drawLetter(mark, Offset(26f + index * 46f, 46f + (index % 2) * 10f), (index % 3 - 1) * 8f, 0.42f)
            }
        }
    }
}
