package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.microgames.silicon.Circuit
import id.harissabil.kompyouter.core.microgames.silicon.GateKeeperRound
import id.harissabil.kompyouter.core.microgames.silicon.Logic
import id.harissabil.kompyouter.core.microgames.silicon.value
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.microgames.drawLamp
import id.harissabil.kompyouter.microgames.drawLedPanel
import id.harissabil.kompyouter.microgames.drawLedText
import id.harissabil.kompyouter.microgames.drawSiliconBackdrop
import id.harissabil.kompyouter.microgames.gateShape
import id.harissabil.kompyouter.microgames.notTriangle
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkPath
import kotlin.math.abs

private const val SWITCH_Y = 690f
private const val SWITCH_TOP = 640f
private const val TOUCH_HALF_WIDTH = 56f
private const val TOUCH_HALF_HEIGHT = 80f
private val twoSwitchX = listOf(140f, 300f)
private val threeSwitchX = listOf(100f, 220f, 340f)

private class PortraitWire(
    val points: List<Offset>,
    val live: Boolean,
)

private class PortraitGate(
    val logic: Logic,
    val center: Offset,
    val size: Float,
)

private class PortraitCircuit(
    val gates: List<PortraitGate>,
    val not: Offset?,
    val wires: List<PortraitWire>,
    val lamp: Offset,
)

private fun switchX(
    round: GateKeeperRound,
    index: Int,
): Float = if (round.inputs.size == 2) twoSwitchX[index] else threeSwitchX[index]

private fun up(vararg points: Pair<Float, Float>): List<Offset> = points.map { (x, y) -> Offset(x, y) }

private fun portrait(round: GateKeeperRound): PortraitCircuit {
    val inputs = round.inputs
    val circuit = round.circuit as Circuit.Gate
    if (inputs.size == 2) {
        return PortraitCircuit(
            gates = listOf(PortraitGate(circuit.logic, Offset(220f, 470f), 150f)),
            not = null,
            wires =
                listOf(
                    PortraitWire(up(140f to SWITCH_TOP, 140f to 590f, 180f to 590f, 180f to 545f), inputs[0]),
                    PortraitWire(up(300f to SWITCH_TOP, 300f to 590f, 260f to 590f, 260f to 545f), inputs[1]),
                    PortraitWire(up(220f to 395f, 220f to 300f), circuit.value(inputs)),
                ),
            lamp = Offset(220f, 220f),
        )
    }
    val inner = circuit.left as Circuit.Gate
    val negated = circuit.right is Circuit.Not
    val lower =
        if (negated) {
            up(340f to 520f, 340f to 470f, 270f to 470f, 270f to 440f)
        } else {
            up(
                340f to SWITCH_TOP,
                340f to 470f,
                270f to 470f,
                270f to 440f,
            )
        }
    return PortraitCircuit(
        gates =
            listOf(
                PortraitGate(inner.logic, Offset(160f, 520f), 120f),
                PortraitGate(circuit.logic, Offset(240f, 380f), 120f),
            ),
        not = Offset(340f, 565f).takeIf { negated },
        wires =
            listOfNotNull(
                PortraitWire(up(100f to SWITCH_TOP, 100f to 600f, 130f to 600f, 130f to 580f), inputs[0]),
                PortraitWire(up(220f to SWITCH_TOP, 220f to 600f, 190f to 600f, 190f to 580f), inputs[1]),
                PortraitWire(up(160f to 460f, 160f to 452f, 210f to 452f, 210f to 440f), inner.value(inputs)),
                PortraitWire(up(340f to SWITCH_TOP, 340f to 605f), inputs[2]).takeIf { negated },
                PortraitWire(lower, circuit.right.value(inputs)),
                PortraitWire(up(240f to 320f, 240f to 304f), circuit.value(inputs)),
            ),
        lamp = Offset(240f, 220f),
    )
}

fun DrawScope.drawDailyGateKeeper(
    round: GateKeeperRound,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawSiliconBackdrop(screen)
    drawLedPanel(Rect(30f, 170f, PortraitStage.width - 30f, 790f))
    val layout = portrait(round)
    layout.wires.forEach { wire ->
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
    layout.gates.forEach { gate ->
        val half = gate.size / 2f
        rotate(-90f, gate.center) {
            inkPath(
                gateShape(
                    gate.logic,
                    Rect(
                        gate.center.x - half,
                        gate.center.y - half,
                        gate.center.x + half,
                        gate.center.y + half,
                    ),
                ),
                Palette.Case,
                9f,
            )
        }
        val label = if (gate.logic == Logic.And) Labels.Art.GATE_AND else Labels.Art.GATE_OR
        drawSticker(
            measurer,
            label,
            Sticker(type.display, 40f * gate.size / 150f, Palette.Ink, outline = 0f, shadow = 0f),
            gate.center + Offset(0f, 8f),
        )
    }
    layout.not?.let { center ->
        translate(center.x, center.y) {
            rotate(-90f, Offset.Zero) {
                inkPath(notTriangle, Palette.Case, 7f)
                inkCircle(32f, 0f, 10f, Palette.Case, 6f)
            }
        }
        drawSticker(
            measurer,
            Labels.Art.GATE_NOT,
            Sticker(type.display, 24f, Palette.Cream, outline = 0f, shadow = 0f),
            center + Offset(54f, 0f),
        )
    }
    drawLamp(layout.lamp, round.lit)
    round.inputs.forEachIndexed {
        index,
        on,
        ->
        drawSwitch(Offset(switchX(round, index), SWITCH_Y), index, on, measurer, type)
    }
}

private fun DrawScope.drawSwitch(
    center: Offset,
    index: Int,
    on: Boolean,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRoundRect(Palette.ClockFace, Offset(center.x - 32f, center.y - 44f), Size(64f, 88f), CornerRadius(32f))
    inkCircle(center.x, if (on) center.y - 20f else center.y + 20f, 25f, if (on) Palette.Case else Palette.WallCap, 6f)
    drawSticker(
        measurer,
        Labels.Art.inputName(index),
        Sticker(type.display, 30f, Palette.Cream, outline = 0f, shadow = 0f),
        Offset(center.x - 50f, center.y),
    )
    drawLedText(
        measurer,
        if (on) Labels.Art.BIT_ONE else Labels.Art.BIT_ZERO,
        30f,
        if (on) Palette.KompyLime else Palette.WallCap,
        Offset(center.x, center.y + 70f),
        type,
    )
}

fun dailyGateKeeperTap(
    round: GateKeeperRound,
    at: Offset,
): Gesture? =
    round.inputs.indices
        .firstOrNull { abs(switchX(round, it) - at.x) < TOUCH_HALF_WIDTH && abs(SWITCH_Y - at.y) < TOUCH_HALF_HEIGHT }
        ?.let { Gesture.Tap(round.inputCenter(it)) }
