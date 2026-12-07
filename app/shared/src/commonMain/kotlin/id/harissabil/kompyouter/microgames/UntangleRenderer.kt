package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.microgames.os.Diner
import id.harissabil.kompyouter.core.microgames.os.Tool
import id.harissabil.kompyouter.core.microgames.os.Untangle
import id.harissabil.kompyouter.core.microgames.os.UntangleRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkOval
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val sad = svgPath("M-12 22 Q0 12 12 22")
private val happy = svgPath("M-12 14 Q0 26 12 14")
private val fork = svgPath("M0 -26 V22 M-10 -26 V-8 Q0 2 10 -8 V-26")
private val spoonHandle = svgPath("M0 0 V24")
private val knife = svgPath("M-4 24 V-26 Q12 -16 8 6 H-4")
private const val ARROW_BEND = 0.22f
private const val MAX_ARROW_BEND = 64f
private const val ARROW_TRIM = 70f
private const val HEAD_WING = 22f

fun DrawScope.drawUntangle(
    round: UntangleRound,
    screen: Rect,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawDinerBackdrop(screen)
    drawRect(Palette.Counter, Offset(screen.left, 560f), Size(screen.width, 90f))
    inkOval(620f, 420f, 520f, 170f, Palette.Case, 8f)
    val outcome = Untangle.outcome(round)
    round.diners.forEach { diner ->
        val wrongTap = round.released == diner && !diner.inLoop
        val shake = if (wrongTap && idle > 0) ((idle / 40) % 3 - 1) * 4f else 0f
        val cheering = outcome == Outcome.Won && diner.inLoop
        drawDiner(diner, cheering, released = round.released == diner && outcome == Outcome.Won, shake, measurer, type)
    }
    round.diners.forEach { diner ->
        val showLoop = outcome != null && diner.inLoop && round.diners[diner.waitsFor].inLoop
        drawWaitArrow(diner, round.diners[diner.waitsFor], if (showLoop) Palette.GlitchPink else Palette.Ink)
    }
}

fun DrawScope.drawWaitArrow(
    from: Diner,
    to: Diner,
    color: Color,
) {
    val start = Offset(from.center.x, from.center.y)
    val end = Offset(to.center.x, to.center.y)
    val across = end - start
    val length = across.getDistance()
    val control = (start + end) / 2f + Offset(across.y, -across.x) / length * min(length * ARROW_BEND, MAX_ARROW_BEND)
    val tail = start + (control - start).let { it / it.getDistance() } * ARROW_TRIM
    val head = end + (control - end).let { it / it.getDistance() } * ARROW_TRIM
    val path =
        Path().apply {
            moveTo(tail.x, tail.y)
            quadraticTo(control.x, control.y, head.x, head.y)
        }
    drawPath(path, color, style = Stroke(9f, cap = StrokeCap.Round))
    val angle = atan2(head.y - control.y, head.x - control.x)
    val tip =
        Path().apply {
            moveTo(head.x + cos(angle) * 8f, head.y + sin(angle) * 8f)
            lineTo(head.x - cos(angle - 0.5f) * HEAD_WING, head.y - sin(angle - 0.5f) * HEAD_WING)
            lineTo(head.x - cos(angle + 0.5f) * HEAD_WING, head.y - sin(angle + 0.5f) * HEAD_WING)
            close()
        }
    inkPath(tip, color, 3f)
}

fun DrawScope.drawDiner(
    diner: Diner,
    cheering: Boolean,
    released: Boolean,
    shake: Float,
    measurer: TextMeasurer,
    type: GameType,
    labelAt: Offset = Offset(0f, -76f),
) {
    translate(diner.center.x + shake, diner.center.y) {
        inkCircle(0f, 0f, Untangle.DINER_RADIUS - 4f, Palette.SchedOrange, 8f)
        inkOval(-16f, -8f, 6f, 9f, Palette.Ink)
        inkOval(16f, -8f, 6f, 9f, Palette.Ink)
        inkLine(if (cheering) happy else sad, 5f)
        drawSticker(
            measurer,
            Labels.Art.process(diner.label),
            Sticker(type.display, 30f, Palette.Ink, outline = 0f, shadow = 0f),
            labelAt,
        )
        if (!released) translate(56f, 30f) { drawTool(diner.tool) }
    }
}

private fun DrawScope.drawTool(tool: Tool) {
    inkCircle(0f, 0f, 30f, Palette.White, 5f)
    when (tool) {
        Tool.Fork -> {
            inkLine(fork, 6f)
        }

        Tool.Spoon -> {
            inkOval(0f, -14f, 10f, 14f, Palette.RailGrey, 5f)
            inkLine(spoonHandle, 6f)
        }

        Tool.Knife -> {
            inkPath(knife, Palette.RailGrey, 5f)
        }
    }
}
