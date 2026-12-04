package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.microgames.memory.Sweep
import id.harissabil.kompyouter.core.microgames.memory.SweepRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.svgPath

private val startArc = svgPath("M120 300 Q190 260 260 300")

fun DrawScope.drawSweep(
    round: SweepRound,
    screen: Rect,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawChalkboard(screen)
    inkLine(startArc, 4f, Palette.BitsyYellow, floatArrayOf(2f, 10f))
    drawSticker(
        measurer,
        Labels.Memory.START,
        Sticker(type.terminal, 26f, Palette.BitsyYellow, outline = 0f, shadow = 0f),
        Offset(Sweep.root.x, 282f),
    )
    val revealed = Sweep.outcome(round) != null
    val garbage = round.heap.garbage()
    drawHeap(round.heap, measurer, type) { box ->
        when {
            box == round.crashed -> BoxLook(stroke = Palette.Ink, fill = Palette.GlitchPink, shake = crashShake(idle))
            box in round.swept -> sweptLook
            revealed && box in garbage -> BoxLook(stroke = Palette.GlitchPink)
            else -> BoxLook()
        }
    }
}
