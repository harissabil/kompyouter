package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.microgames.memory.MemoryLeak
import id.harissabil.kompyouter.core.microgames.memory.MemoryLeakRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.easeOut
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.inkStroke
import id.harissabil.kompyouter.theme.progress
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.sin

private const val METER_LEFT = 60f
private const val METER_TOP = 230f
private const val METER_WIDTH = 70f
private const val METER_HEIGHT = 380f
private const val METER_FULL_Y = 290f
private const val METER_INSET = 12f
private const val PIPE_TOP = 160f
private const val DROP_HEIGHT = 90f
private val fullLine = svgPath("M44 290 H146")

fun DrawScope.drawMemoryLeak(
    round: MemoryLeakRound,
    viewport: Viewport,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
    hud: Boolean,
) {
    drawChalkboard(viewport.screen)
    drawMeter(round, measurer, type)
    val erasure = round.lastErasure?.takeIf { round.elapsedMillis - it.at < Motion.ERASER_MILLIS }
    if (erasure != null) {
        drawChalkArrow(erasure.from, 75f, erasure.to, 75f, paired = false, alpha = 0.5f, dashes = floatArrayOf(3f, 14f))
    }
    val drop = round.lastDrop
    val crashed = round.heap.boxes.indexOfFirst { it.center == round.crashed }
    drawHeap(round.heap, measurer, type) { box ->
        val center = round.heap.boxes[box].center
        val falling = drop != null && center == drop.center
        val fall = if (falling) 1f - easeOut(progress(round.elapsedMillis - drop.at, Motion.DRIP_MILLIS)) else 0f
        when (box) {
            crashed -> BoxLook(stroke = Palette.Ink, fill = Palette.GlitchPink, shake = crashShake(idle))
            else -> BoxLook(drop = -fall * DROP_HEIGHT)
        }
    }
    if (drop != null) {
        val bottom = drop.center.y - 35f - DROP_HEIGHT * 0.6f
        drawLine(
            Palette.RailGrey,
            Offset(drop.center.x, PIPE_TOP),
            Offset(drop.center.x, minOf(bottom, PIPE_TOP + 40f)),
            strokeWidth = 22f,
            cap = StrokeCap.Round,
        )
        inkCircle(drop.center.x, minOf(bottom, PIPE_TOP + 40f) + 18f, 10f, Palette.GlitchCyan, 4f)
    }
    if (erasure != null) {
        val middle = Offset((erasure.from.x + erasure.to.x) / 2f, (erasure.from.y + erasure.to.y) / 2f)
        val rub = sin((round.elapsedMillis - erasure.at) / Motion.ERASER_RUB_MILLIS) * 14f
        drawEraser(middle + Offset(rub, 0f), -20f)
    }
    drawGaryBin(Offset(1222f, 390f), 0.6f)
    if (hud) drawBossTag(viewport, measurer, type, Labels.microgame(MicrogameId.MemoryLeak))
}

private fun DrawScope.drawMeter(
    round: MemoryLeakRound,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRoundRect(
        Palette.White,
        Offset(METER_LEFT, METER_TOP),
        Size(METER_WIDTH, METER_HEIGHT),
        CornerRadius(14f),
        style = inkStroke(6f),
    )
    val bottom = METER_TOP + METER_HEIGHT - METER_INSET
    val share = if (round.overflowed) 1f else round.used.toFloat() / MemoryLeak.capacity
    val height = (bottom - METER_FULL_Y) * share
    if (height >
        0f
    ) {
        inkRect(
            METER_LEFT + METER_INSET,
            bottom - height,
            METER_WIDTH - METER_INSET * 2,
            height,
            Palette.GlitchPink,
            5f,
            radius = 8f,
        )
    }
    inkLine(fullLine, 6f, Palette.GlitchPink, floatArrayOf(12f, 8f))
    drawSticker(
        measurer,
        Labels.Memory.FULL,
        Sticker(type.terminal, 28f, Palette.GlitchPink, outline = 0f, shadow = 0f),
        Offset(METER_LEFT + METER_WIDTH / 2f, 268f),
    )
}
