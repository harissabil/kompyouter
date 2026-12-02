package id.harissabil.kompyouter.kompydex

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.kompydex.Diagram
import id.harissabil.kompyouter.core.lang.Icon
import id.harissabil.kompyouter.core.microgames.memory.Heap
import id.harissabil.kompyouter.core.microgames.network.Mark
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.microgames.drawCodeIcon
import id.harissabil.kompyouter.microgames.drawLetter
import id.harissabil.kompyouter.microgames.drawSpikyPacket
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkOval
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.inkStroke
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
private val gateAnd = svgPath("M0 36 H20 A20 20 0 0 1 20 76 H0 Z")
private val gateOr = svgPath("M0 36 Q30 36 46 56 Q30 76 0 76 Q10 56 0 36 Z")
private val gateNot = svgPath("M4 38 L40 56 L4 74 Z")
private val squareWave = svgPath("M10 80 H40 V30 H80 V80 H120 V30 H160 V80 H200 V30 H230")
private val boxShackle = svgPath("M106 50 V36 a14 14 0 0 1 28 0 V50")
private val racingArrows = svgPath("M14 74 H78 M70 66 L80 74 L70 82 M226 74 H162 M170 66 L160 74 L170 82")
private val keyRows = svgPath("M24 62 H84 M24 74 H84")
private val interruptBolt = svgPath("M120 30 L104 62 H122 L110 92 L144 52 H124 L136 30 Z")
private val waitArcs = svgPath("M92 40 Q120 18 148 40 M148 70 Q120 92 92 70")
private val waitHeads = svgPath("M138 34 L148 40 L140 50 M102 76 L92 70 L100 60")
private val serveArrow = svgPath("M200 54 V38 M192 46 L200 38 L208 46")
private val risingEdges = listOf(40f, 120f, 200f)
private val pointerArrows = svgPath("M72 50 L136 30 M72 60 L136 80 M164 42 V66")
private val pointerHeads = svgPath("M126 28 L136 30 L128 38 M126 76 L136 80 L128 86 M158 58 L164 66 L170 58")
private val chainArrows = svgPath("M72 55 H98")
private val chainHeads = svgPath("M90 49 L98 55 L90 61")
private val crossOut = svgPath("M180 43 L212 67 M212 43 L180 67")
private val compactArrow = svgPath("M120 40 V66 M112 58 L120 66 L128 58")
private val spill = svgPath("M64 46 Q120 30 176 46")
private val gapRow = listOf(true, false, true, true, false, true)
private val lineArrow = svgPath("M20 55 H42 M34 47 L42 55 L34 63")
private val tagArrows = svgPath("M52 22 L104 30 M52 42 L104 34 M52 72 L104 72 M52 96 L104 96")
private val magnifierHandle = svgPath("M170 78 L196 100")
private val loopCurl = svgPath("M110 86 Q30 86 30 50 Q30 18 70 18 H110")
private val loopHead = svgPath("M100 10 L110 18 L100 26")
private val endlessRing = svgPath("M120 22 A34 34 0 1 1 86 56")
private val endlessHead = svgPath("M80 44 L86 56 L98 48")
private val readArrow = svgPath("M92 55 H124 M116 47 L124 55 L116 63")
private val crashEyes = svgPath("M98 38 L108 48 M108 38 L98 48 M132 38 L142 48 M142 38 L132 48")
private val crashMouth = svgPath("M104 74 Q120 62 136 74")

fun diagramFor(microgame: MicrogameId): Diagram =
    when (microgame) {
        MicrogameId.BitFlip -> Diagram.BinarySwitches
        MicrogameId.GateKeeper -> Diagram.GateSymbols
        MicrogameId.ClockTick -> Diagram.ClockWave
        MicrogameId.PixelMix -> Diagram.LightCircles
        MicrogameId.FullAdder -> Diagram.CarrySum
        MicrogameId.CoreJuggle -> Diagram.StovesAndCustomers
        MicrogameId.LockIt -> Diagram.PadlockedBox
        MicrogameId.Interrupt -> Diagram.KeyboardBolt
        MicrogameId.Untangle -> Diagram.WaitingLoop
        MicrogameId.DinnerRush -> Diagram.SystemLayers
        MicrogameId.PacketRush -> Diagram.Junction
        MicrogameId.Firewall -> Diagram.BrickWall
        MicrogameId.LostPacket -> Diagram.NumberedGap
        MicrogameId.NameLookup -> Diagram.NameToAddress
        MicrogameId.TrafficJam -> Diagram.CrowdedRoad
        MicrogameId.Sweep -> Diagram.CrossedOutBoxes
        MicrogameId.CacheCatch -> Diagram.TwoShelves
        MicrogameId.Defrag -> Diagram.CompactedRow
        MicrogameId.StackTower -> Diagram.FrameStack
        MicrogameId.MemoryLeak -> Diagram.OverflowingBox
        MicrogameId.SameList -> Diagram.SharedList
        MicrogameId.FindTheBug -> Diagram.MagnifiedLine
        MicrogameId.LoopCount -> Diagram.LoopBack
        MicrogameId.MissingPiece -> Diagram.MissingBracket
        MicrogameId.InfiniteLoop -> Diagram.EndlessLoop
    }

fun DrawScope.drawDiagram(
    diagram: Diagram,
    bounds: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    inkRect(bounds.left, bounds.top, bounds.width, bounds.height, backing(diagram), Ink.REGULAR, radius = 14f)
    val fit = minOf(bounds.width / DIAGRAM_WIDTH, bounds.height / DIAGRAM_HEIGHT)
    clipRect(bounds.left, bounds.top, bounds.right, bounds.bottom) {
        translate(bounds.center.x - DIAGRAM_WIDTH * fit / 2, bounds.center.y - DIAGRAM_HEIGHT * fit / 2) {
            scale(fit, Offset.Zero) { drawDiagramContent(diagram, measurer, type) }
        }
    }
}

private fun backing(diagram: Diagram): Color =
    when (diagram) {
        Diagram.BinarySwitches, Diagram.GateSymbols, Diagram.ClockWave, Diagram.LightCircles, Diagram.CarrySum -> {
            Palette.LedPanel
        }

        Diagram.StovesAndCustomers, Diagram.StarvingCustomer, Diagram.PadlockedBox, Diagram.KeyboardBolt,
        Diagram.WaitingLoop, Diagram.SystemLayers,
        -> {
            Palette.DinerMint
        }

        Diagram.PhotoInEnvelopes, Diagram.Junction, Diagram.BrickWall, Diagram.NumberedGap, Diagram.NameToAddress,
        Diagram.CrowdedRoad,
        -> {
            Palette.PaxBlue
        }

        Diagram.MainPointers, Diagram.CrossedOutBoxes, Diagram.TwoShelves, Diagram.CompactedRow, Diagram.FrameStack,
        Diagram.OverflowingBox,
        -> {
            Palette.Chalkboard
        }

        Diagram.ProgramPointer, Diagram.SharedList, Diagram.MagnifiedLine, Diagram.LoopBack, Diagram.MissingBracket,
        Diagram.EndlessLoop, Diagram.BookToOutput,
        -> {
            Palette.Paper
        }

        Diagram.KernelRings, Diagram.CrashScreen -> {
            Palette.KernelDark
        }
    }

private fun DrawScope.drawDiagramContent(
    diagram: Diagram,
    measurer: TextMeasurer,
    type: GameType,
) {
    when (diagram) {
        Diagram.BinarySwitches -> {
            val label = Sticker(type.display, 22f, Palette.Cream, outline = 0f, shadow = 0f)
            listOf(8 to true, 4 to false, 2 to true, 1 to true).forEachIndexed { index, (weight, on) ->
                val x = 28f + index * 46f
                inkCircle(x, 44f, 16f, if (on) Palette.KompyLime else Palette.Screw, Ink.THIN)
                drawSticker(measurer, weight.toString(), label, Offset(x, 84f))
            }
            drawSticker(measurer, Labels.Art.SAMPLE_TOTAL, label.copy(fill = Palette.LedAmber), Offset(214f, 62f))
        }

        Diagram.GateSymbols -> {
            listOf(gateAnd, gateOr, gateNot).forEachIndexed { index, gate ->
                translate(14f + index * 78f, 0f) {
                    inkPath(gate, Palette.Case, Ink.THIN)
                    inkCircle(58f, 56f, 9f, Palette.BitsyYellow, Ink.HAIRLINE)
                }
            }
        }

        Diagram.ClockWave -> {
            inkLine(squareWave, Ink.REGULAR, Palette.CrashBlue)
            risingEdges.forEach { x -> drawLine(Palette.BitsyYellow, Offset(x, 14f), Offset(x, 28f), strokeWidth = 4f) }
        }

        Diagram.LightCircles -> {
            listOf(
                Offset(98f, 44f) to Palette.PixelRed,
                Offset(142f, 44f) to Palette.PixelGreen,
                Offset(120f, 80f) to Palette.PixelBlue,
            ).forEach { (center, color) -> drawCircle(color, 30f, center, blendMode = BlendMode.Plus) }
        }

        Diagram.CarrySum -> {
            val digits = Sticker(type.terminal, 30f, Palette.KompyLime, outline = 0f, shadow = 0f)
            drawSticker(
                measurer,
                Labels.Art.BIT_ONE,
                digits.copy(fontSize = 18f, fill = Palette.BitsyYellow),
                Offset(110f, 10f),
            )
            drawSticker(
                measurer,
                Labels.Art.BIT_ONE,
                digits.copy(fontSize = 18f, fill = Palette.BitsyYellow),
                Offset(124f, 10f),
            )
            drawSticker(measurer, Labels.Art.SAMPLE_ADDEND, digits, Offset(126f, 28f))
            drawSticker(measurer, Labels.Art.SAMPLE_AUGEND, digits, Offset(118f, 54f))
            drawLine(Palette.WallCap, Offset(84f, 72f), Offset(160f, 72f), strokeWidth = 3f)
            drawSticker(measurer, Labels.Art.SAMPLE_SUM, digits.copy(fill = Palette.Cream), Offset(126f, 92f))
        }

        Diagram.StovesAndCustomers -> {
            listOf(40f, 120f, 200f).forEach { x -> inkOval(x, 24f, 28f, 8f, Palette.Pot, Ink.THIN) }
            inkOval(40f, 19f, 18f, 5f, Palette.RailGrey, Ink.THIN)
            listOf(0.2f, 0.5f, 0.85f).forEachIndexed { index, hunger ->
                drawDiagramCustomer(Offset(40f + index * 80f, 80f), hunger)
            }
            inkLine(serveArrow, 4f)
        }

        Diagram.StarvingCustomer -> {
            listOf(0.1f, 0.2f, 0.3f, 0.4f, 0.9f).forEachIndexed { index, hunger ->
                drawDiagramCustomer(Offset(26f + index * 47f, 56f), hunger)
            }
        }

        Diagram.PadlockedBox -> {
            inkRect(90f, 50f, 60f, 48f, Palette.Case, Ink.THIN, radius = 6f)
            inkLine(boxShackle, 5f)
            inkLine(
                racingArrows,
                5f,
                Palette.SchedOrange,
            )
        }

        Diagram.KeyboardBolt -> {
            inkRect(12f, 50f, 84f, 40f, Palette.Case, Ink.THIN, radius = 6f)
            inkLine(keyRows, 3f, dashes = floatArrayOf(6f, 5f))
            inkPath(interruptBolt, Palette.BitsyYellow, Ink.THIN)
            inkRect(160f, 40f, 64f, 52f, Palette.Pot, Ink.THIN, radius = 6f)
            inkRect(176f, 54f, 32f, 24f, Palette.RailGrey, 3f, radius = 3f)
        }

        Diagram.MainPointers -> {
            drawMainBox(measurer, type)
            drawChalkSquare(150f, 30f)
            drawChalkSquare(150f, 80f)
            inkLine(pointerArrows, 4f, Palette.White)
            inkLine(pointerHeads, 4f, Palette.White)
        }

        Diagram.CrossedOutBoxes -> {
            drawMainBox(measurer, type)
            drawChalkSquare(120f, 55f)
            inkLine(chainArrows, 4f, Palette.White)
            inkLine(chainHeads, 4f, Palette.White)
            drawRoundRect(
                Palette.ChalkDash,
                Offset(180f, 43f),
                Size(32f, 24f),
                CornerRadius(4f),
                style = inkStroke(3f, floatArrayOf(5f, 4f)),
            )
            inkLine(crossOut, 4f, Palette.GlitchPink)
        }

        Diagram.TwoShelves -> {
            inkRect(10f, 36f, 40f, 40f, Palette.LampOff, Ink.THIN, radius = 6f)
            inkRect(60f, 36f, 44f, 40f, Palette.CacheHit, Ink.THIN, radius = 6f)
            inkRect(128f, 12f, 102f, 86f, Palette.Chalkboard, Ink.THIN, radius = 6f)
            listOf(40f, 68f).forEach { y ->
                drawLine(Palette.White, Offset(134f, y), Offset(224f, y), strokeWidth = 3f)
            }
            listOf(138f, 164f, 190f).forEach { x ->
                inkRect(x, 18f, 20f, 20f, Palette.RailGrey, 3f, radius = 3f)
                inkRect(x, 46f, 20f, 20f, Palette.RailGrey, 3f, radius = 3f)
            }
            inkRect(70f, 46f, 24f, 20f, Palette.RailGrey, 3f, radius = 3f)
        }

        Diagram.CompactedRow -> {
            gapRow.forEachIndexed { index, filled ->
                if (filled) inkRect(48f + index * 24f, 12f, 22f, 22f, Palette.PaxBlue, 3f, radius = 4f)
            }
            repeat(
                gapRow.count { it },
            ) { index -> inkRect(48f + index * 24f, 74f, 22f, 22f, Palette.PaxBlue, 3f, radius = 4f) }
            inkLine(compactArrow, 4f, Palette.White)
        }

        Diagram.FrameStack -> {
            repeat(4) { level ->
                val top = 84f - level * 22f
                inkRect(70f, top, 100f, 18f, if (level == 3) Palette.KompyLime else Palette.Case, 3f, radius = 4f)
            }
        }

        Diagram.OverflowingBox -> {
            inkRect(70f, 52f, 100f, 50f, Palette.Case, Ink.THIN, radius = 6f)
            listOf(
                Triple(84f, 30f, Palette.BitsyYellow),
                Triple(112f, 22f, Palette.GlitchCyan),
                Triple(140f, 32f, Palette.GlitchPink),
                Triple(176f, 70f, Palette.BitsyYellow),
            ).forEach { (x, y, color) -> inkRect(x, y, 22f, 22f, color, 3f, radius = 4f) }
            inkLine(spill, 3f, Palette.White, floatArrayOf(4f, 6f))
        }

        Diagram.ProgramPointer -> {
            listOf(30f, 55f, 80f).forEachIndexed { index, y ->
                drawRoundRect(
                    if (index ==
                        1
                    ) {
                        Palette.InterTeal
                    } else {
                        Palette.PaperRule
                    },
                    Offset(56f, y - 7f),
                    Size(150f - index * 24f, 14f),
                    CornerRadius(4f),
                )
            }
            inkLine(lineArrow, 4f)
        }

        Diagram.SharedList -> {
            val (first, second) = Labels.Art.sampleNames
            listOf(first to 22f, second to 42f, first to 72f, second to 96f).forEach { (tag, y) ->
                inkRect(18f, y - 9f, 34f, 18f, Palette.InterTeal, 3f, radius = 4f)
                drawSticker(measurer, tag, Sticker(type.terminal, 18f, Palette.Ink, 0f, 0f), Offset(35f, y))
            }
            inkLine(tagArrows, 3f)
            inkRect(106f, 20f, 70f, 24f, Palette.Cream, 3f, radius = 4f)
            inkRect(106f, 62f, 70f, 20f, Palette.Cream, 3f, radius = 4f)
            inkRect(106f, 86f, 70f, 20f, Palette.Cream, 3f, radius = 4f)
        }

        Diagram.MagnifiedLine -> {
            listOf(30f, 55f, 80f).forEach { y ->
                drawRoundRect(Palette.PaperRule, Offset(30f, y - 7f), Size(150f, 14f), CornerRadius(4f))
            }
            drawCircle(Palette.GlitchPink, 9f, Offset(150f, 55f))
            inkLine(magnifierHandle, 8f)
            drawCircle(Palette.Ink, 30f, Offset(150f, 55f), style = Stroke(6f))
        }

        Diagram.LoopBack -> {
            drawRoundRect(Palette.PaperRule, Offset(60f, 40f), Size(90f, 30f), CornerRadius(6f))
            inkLine(loopCurl, 4f)
            inkLine(loopHead, 4f)
            listOf(160f, 186f, 212f).forEach { x -> drawCodeIcon(Icon.Star, Offset(x, 55f), 22f) }
        }

        Diagram.MissingBracket -> {
            drawSticker(
                measurer,
                Labels.Art.SAMPLE_CALL,
                Sticker(type.terminal, 32f, Palette.Ink, 0f, 0f),
                Offset(104f, 55f),
            )
            drawRoundRect(
                Palette.Ink,
                Offset(176f, 38f),
                Size(30f, 34f),
                CornerRadius(5f),
                style = Stroke(3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f))),
            )
        }

        Diagram.EndlessLoop -> {
            inkLine(endlessRing, 6f, Palette.GlitchPink)
            inkLine(endlessHead, 6f, Palette.GlitchPink)
        }

        Diagram.BookToOutput -> {
            inkRect(24f, 30f, 60f, 52f, Palette.InterTeal, 4f, radius = 6f)
            inkLine(readArrow, 4f)
            drawRoundRect(Palette.Ink, Offset(132f, 40f), Size(96f, 30f), CornerRadius(6f))
            listOf(150f, 172f, 194f).forEach { x -> drawCodeIcon(Icon.Star, Offset(x, 55f), 18f) }
        }

        Diagram.KernelRings -> {
            listOf(48f, 34f).forEach { radius ->
                drawCircle(Palette.GlitchPink, radius, Offset(120f, 55f), style = Stroke(5f))
            }
            inkCircle(120f, 55f, 18f, Palette.KompyLime, Ink.THIN)
        }

        Diagram.CrashScreen -> {
            inkRect(70f, 14f, 100f, 76f, Palette.CrashBlue, Ink.THIN, radius = 8f)
            inkLine(crashEyes, 4f, Palette.White)
            inkLine(crashMouth, 4f, Palette.White)
        }

        Diagram.WaitingLoop -> {
            inkCircle(70f, 55f, 22f, Palette.SchedOrange, Ink.THIN)
            inkCircle(170f, 55f, 22f, Palette.SchedOrange, Ink.THIN)
            inkLine(waitArcs, 5f, Palette.GlitchPink)
            inkLine(waitHeads, 5f, Palette.GlitchPink)
        }

        Diagram.SystemLayers -> {
            listOf(30f, 90f, 150f).forEach { x -> inkRect(x, 8f, 50f, 26f, Palette.PaxBlue, Ink.THIN, radius = 5f) }
            inkRect(30f, 42f, 170f, 26f, Palette.SchedOrange, Ink.THIN, radius = 5f)
            inkRect(30f, 76f, 170f, 26f, Palette.Pot, Ink.THIN, radius = 5f)
        }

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

private fun DrawScope.drawDiagramCustomer(
    center: Offset,
    hunger: Float,
) {
    val angry = hunger >= 0.75f
    drawCircle(Palette.White, 22f, center, style = Stroke(4f))
    drawArc(
        if (angry) Palette.GlitchPink else Palette.SchedOrange,
        -90f,
        360f * (1f - hunger),
        false,
        center - Offset(22f, 22f),
        Size(44f, 44f),
        style = Stroke(4f),
    )
    val face =
        when {
            angry -> Palette.CustomerAngry
            hunger >= 0.4f -> Palette.CustomerImpatient
            else -> Palette.CustomerMint
        }
    inkCircle(center.x, center.y, 16f, face, Ink.THIN)
    drawCircle(Palette.Ink, 2.5f, center + Offset(-5f, -2f))
    drawCircle(Palette.Ink, 2.5f, center + Offset(5f, -2f))
}

private fun DrawScope.drawMainBox(
    measurer: TextMeasurer,
    type: GameType,
) {
    inkRect(12f, 40f, 58f, 30f, Palette.Case, Ink.HAIRLINE, radius = 6f)
    drawSticker(
        measurer,
        Heap.ROOT_NAME,
        Sticker(type.body, 18f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        Offset(41f, 56f),
    )
}

private fun DrawScope.drawChalkSquare(
    centerX: Float,
    centerY: Float,
) {
    drawRoundRect(
        Palette.White,
        Offset(centerX - 16f, centerY - 12f),
        Size(32f, 24f),
        CornerRadius(4f),
        style = inkStroke(3f),
    )
}
