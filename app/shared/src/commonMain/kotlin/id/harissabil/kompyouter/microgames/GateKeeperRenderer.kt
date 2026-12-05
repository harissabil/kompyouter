package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.microgames.silicon.Circuit
import id.harissabil.kompyouter.core.microgames.silicon.GateKeeperRound
import id.harissabil.kompyouter.core.microgames.silicon.Logic
import id.harissabil.kompyouter.core.microgames.silicon.value
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath

private val panel = Rect(120f, 210f, 1160f, 630f)
private val bulbWave = svgPath("M-16 6 q8 -18 16 0 q8 18 16 0")
private val bulbThreads = svgPath("M-26 62 H26 M-26 73 H26")
val notTriangle = svgPath("M-40 -34 L22 0 L-40 34 Z")

private data class GateSpot(
    val bounds: Rect,
    val inputYs: List<Float>,
) {
    val output: Offset
        get() = Offset(bounds.right, bounds.center.y)
}

private data class Wire(
    val points: List<Offset>,
    val live: Boolean,
)

private data class Layout(
    val gates: List<Pair<Logic, GateSpot>>,
    val not: Offset?,
    val wires: List<Wire>,
    val lamp: Offset,
)

fun DrawScope.drawGateKeeper(
    round: GateKeeperRound,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawSiliconBackdrop(screen)
    drawLedPanel(panel)
    val layout = layout(round)
    layout.wires.forEach { drawWire(it) }
    round.inputs.forEachIndexed { index, on ->
        val center = round.inputCenter(index)
        drawInputSwitch(Offset(center.x, center.y), index, on, measurer, type)
    }
    layout.gates.forEach { (logic, spot) -> drawGate(logic, spot.bounds, measurer, type) }
    layout.not?.let { drawNot(it, measurer, type) }
    drawLamp(layout.lamp, round.lit)
}

private fun layout(round: GateKeeperRound): Layout {
    val inputs = round.inputs
    val circuit = round.circuit as Circuit.Gate

    fun live(part: Circuit) = part.value(inputs)

    fun route(
        from: Offset,
        to: Offset,
        bendX: Float,
    ) = listOf(from, Offset(bendX, from.y), Offset(bendX, to.y), to)
    if (inputs.size == 2) {
        val gate = GateSpot(Rect(520f, 330f, 700f, 510f), listOf(370f, 470f))
        return Layout(
            gates = listOf(circuit.logic to gate),
            not = null,
            wires =
                listOf(
                    Wire(route(Offset(300f, 300f), Offset(520f, 370f), 430f), inputs[0]),
                    Wire(route(Offset(300f, 540f), Offset(520f, 470f), 430f), inputs[1]),
                    Wire(listOf(gate.output, Offset(900f, 420f)), live(circuit)),
                ),
            lamp = Offset(960f, 400f),
        )
    }
    val inner = circuit.left as Circuit.Gate
    val first = GateSpot(Rect(460f, 270f, 620f, 430f), listOf(310f, 390f))
    val second = GateSpot(Rect(760f, 360f, 920f, 520f), listOf(400f, 480f))
    val negated = circuit.right is Circuit.Not
    val notAt = Offset(560f, 560f)
    val lowerStart = if (negated) Offset(notAt.x + 44f, 560f) else Offset(300f, 560f)
    return Layout(
        gates = listOf(inner.logic to first, circuit.logic to second),
        not = notAt.takeIf { negated },
        wires =
            listOfNotNull(
                Wire(route(Offset(300f, 280f), Offset(460f, 310f), 400f), inputs[0]),
                Wire(route(Offset(300f, 420f), Offset(460f, 390f), 400f), inputs[1]),
                Wire(route(first.output, Offset(760f, 400f), 690f), live(inner)),
                Wire(listOf(Offset(300f, 560f), Offset(notAt.x - 40f, 560f)), inputs[2]).takeIf { negated },
                Wire(route(lowerStart, Offset(760f, 480f), 700f), live(circuit.right)),
                Wire(listOf(second.output, Offset(1006f, 440f)), live(circuit)),
            ),
        lamp = Offset(1060f, 440f),
    )
}

private fun DrawScope.drawWire(wire: Wire) {
    val path =
        Path().apply {
            moveTo(wire.points.first().x, wire.points.first().y)
            wire.points.drop(1).forEach { lineTo(it.x, it.y) }
        }
    drawPath(
        path,
        if (wire.live) Palette.KompyLime else Palette.Screw,
        style = Stroke(10f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}

private fun DrawScope.drawInputSwitch(
    center: Offset,
    index: Int,
    on: Boolean,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRoundRect(Palette.ClockFace, Offset(center.x - 62f, center.y - 38f), Size(104f, 76f), CornerRadius(16f))
    val knobX = if (on) center.x else center.x - 20f
    val lightX = if (on) center.x - 44f else center.x + 26f
    drawCircle(if (on) Palette.KompyLime else Palette.SiliconBack, 8f, Offset(lightX, center.y))
    inkCircle(knobX, center.y, 26f, if (on) Palette.Case else Palette.WallCap, 6f)
    drawSticker(
        measurer,
        Labels.Art.inputName(index),
        Sticker(type.display, 40f, Palette.Cream, outline = 0f, shadow = 0f),
        Offset(center.x - 92f, center.y),
    )
    drawLedText(
        measurer,
        if (on) Labels.Art.BIT_ONE else Labels.Art.BIT_ZERO,
        32f,
        if (on) Palette.KompyLime else Palette.WallCap,
        Offset(center.x + 90f, center.y - 26f),
        type,
    )
}

private fun DrawScope.drawGate(
    logic: Logic,
    bounds: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    val radius = bounds.height / 2
    inkPath(gateShape(logic, bounds), Palette.Case, 9f)
    val label = if (logic == Logic.And) Labels.Art.GATE_AND else Labels.Art.GATE_OR
    val size = 46f * (bounds.height / 180f).coerceAtLeast(0.8f)
    drawSticker(
        measurer,
        label,
        Sticker(type.display, size, Palette.Ink, outline = 0f, shadow = 0f),
        Offset(bounds.center.x - radius * 0.1f, bounds.center.y),
    )
}

fun gateShape(
    logic: Logic,
    bounds: Rect,
): Path {
    val radius = bounds.height / 2
    return when (logic) {
        Logic.And -> {
            svgPath(
                "M${bounds.left} ${bounds.top} H${bounds.right - radius} " +
                    "A$radius $radius 0 0 1 ${bounds.right - radius} ${bounds.bottom} H${bounds.left} Z",
            )
        }

        Logic.Or -> {
            val left = bounds.left
            val middle = bounds.center.y
            svgPath(
                "M$left ${bounds.top} Q${bounds.right - radius * 0.6f} ${bounds.top} ${bounds.right} $middle " +
                    "Q${bounds.right - radius * 0.6f} ${bounds.bottom} $left ${bounds.bottom} " +
                    "Q${left + radius * 0.45f} $middle $left ${bounds.top} Z",
            )
        }
    }
}

private fun DrawScope.drawNot(
    center: Offset,
    measurer: TextMeasurer,
    type: GameType,
) {
    translate(center.x, center.y) {
        inkPath(notTriangle, Palette.Case, 7f)
        inkCircle(32f, 0f, 10f, Palette.Case, 6f)
    }
    drawSticker(
        measurer,
        Labels.Art.GATE_NOT,
        Sticker(type.display, 26f, Palette.Cream, outline = 0f, shadow = 0f),
        Offset(center.x - 14f, center.y - 54f),
    )
}

fun DrawScope.drawLamp(
    center: Offset,
    lit: Boolean,
) {
    translate(center.x, center.y) {
        if (lit) drawCircle(Palette.BitsyYellow, 86f, Offset.Zero, alpha = 0.25f)
        inkCircle(0f, 0f, 54f, if (lit) Palette.BitsyYellow else Palette.LampOff, 8f)
        drawPath(bulbWave, if (lit) Palette.Ink else Palette.Screw, style = Stroke(5f, cap = StrokeCap.Round))
        inkRect(-26f, 50f, 52f, 34f, Palette.WallCap, 7f, radius = 6f)
        drawPath(bulbThreads, Palette.Ink, style = Stroke(4f))
    }
}
