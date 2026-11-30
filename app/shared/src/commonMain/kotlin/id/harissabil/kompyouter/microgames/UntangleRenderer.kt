package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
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
import kotlin.math.hypot
import kotlin.math.sin

private val sad = svgPath("M-12 22 Q0 12 12 22")
private val flat = svgPath("M-12 18 H12")
private val happy = svgPath("M-12 14 Q0 26 12 14")
private val fork = svgPath("M0 -26 V22 M-10 -26 V-8 Q0 2 10 -8 V-26")
private val spoonHandle = svgPath("M0 0 V24")
private val knife = svgPath("M-4 24 V-26 Q12 -16 8 6 H-4")
private const val ARROW_BEND = 0.35f
private val tableCenter = Offset(560f, 410f)

fun DrawScope.drawUntangle(
    round: UntangleRound,
    screen: Rect,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawDinerBackdrop(screen)
    drawRect(Palette.Counter, Offset(screen.left, 560f), Size(screen.width, 90f))
    drawSticker(
        measurer,
        Labels.Art.WAITS_FOR_TOOL,
        Sticker(type.body, 26f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        Offset(560f, 605f),
    )
    inkOval(tableCenter.x, tableCenter.y, 330f, 150f, Palette.Case, 8f)
    val broken = Untangle.outcome(round) == Outcome.Won
    val loop = round.loop
    if (!broken) {
        loop.forEachIndexed { index, diner -> drawWaitArrow(diner, loop[(index + 1) % loop.size], loop.size) }
    }
    round.diners.forEach { diner ->
        val released = round.released == diner
        val shake = if (released && !diner.inLoop && idle > 0) ((idle / 40) % 3 - 1) * 4f else 0f
        drawDiner(diner, broken, released, shake, measurer, type)
    }
}

private fun DrawScope.drawWaitArrow(
    from: Diner,
    to: Diner,
    loopSize: Int,
) {
    val start = Offset(from.center.x, from.center.y)
    val end = Offset(to.center.x, to.center.y)
    val middle = (start + end) / 2f
    val across = end - start
    val outward =
        if (loopSize == 2) {
            Offset(across.y, -across.x) * ARROW_BEND
        } else {
            (middle - tableCenter).let { away -> away / hypot(away.x, away.y) * hypot(across.x, across.y) * ARROW_BEND }
        }
    val control = middle + outward
    val trim = Untangle.DINER_RADIUS + 14f
    val tail = start + (control - start) / hypot((control - start).x, (control - start).y) * trim
    val head = end + (control - end) / hypot((control - end).x, (control - end).y) * trim
    val path =
        Path().apply {
            moveTo(tail.x, tail.y)
            quadraticTo(control.x, control.y, head.x, head.y)
        }
    drawPath(path, Palette.GlitchPink, style = Stroke(8f, cap = StrokeCap.Round))
    val angle = atan2(head.y - control.y, head.x - control.x)
    val wing = 20f
    val tip =
        Path().apply {
            moveTo(head.x + cos(angle) * 6f, head.y + sin(angle) * 6f)
            lineTo(head.x - cos(angle - 0.5f) * wing, head.y - sin(angle - 0.5f) * wing)
            lineTo(head.x - cos(angle + 0.5f) * wing, head.y - sin(angle + 0.5f) * wing)
            close()
        }
    inkPath(tip, Palette.GlitchPink, 3f)
}

private fun DrawScope.drawDiner(
    diner: Diner,
    broken: Boolean,
    released: Boolean,
    shake: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    translate(diner.center.x + shake, diner.center.y) {
        inkCircle(0f, 0f, Untangle.DINER_RADIUS - 4f, if (diner.inLoop) Palette.SchedOrange else Palette.DecoyPeach, 8f)
        inkOval(-16f, -8f, 6f, 9f, Palette.Ink)
        inkOval(16f, -8f, 6f, 9f, Palette.Ink)
        inkLine(
            when {
                !diner.inLoop -> flat
                broken -> happy
                else -> sad
            },
            5f,
        )
        drawSticker(
            measurer,
            Labels.Art.process(diner.label),
            Sticker(type.display, 30f, Palette.Ink, outline = 0f, shadow = 0f),
            Offset(0f, -76f),
        )
        if (diner.inLoop && !(released && broken)) translate(56f, 30f) { drawTool(diner.tool) }
        if (!diner.inLoop) {
            drawSticker(
                measurer,
                Labels.Art.JUST_EATING,
                Sticker(type.body, 22f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
                Offset(0f, 88f),
            )
        }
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
