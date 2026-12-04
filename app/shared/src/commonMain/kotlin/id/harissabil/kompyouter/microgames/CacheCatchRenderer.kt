package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.core.microgames.memory.CacheCatch
import id.harissabil.kompyouter.core.microgames.memory.CacheCatchRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.inkStroke

private val cpuCenter = Offset(150f, 380f)
private const val STRIP_CENTER_X = 170f
private const val STRIP_WIDTH = 300f
private const val STRIP_STEP = 46f
private const val STRIP_GAP = 6f
private const val STRIP_TOP = 254f
private const val STRIP_HEIGHT = 44f
private const val MEMORY_TOP = 270f
private const val MEMORY_HEIGHT = 230f

fun DrawScope.drawCacheCatch(
    round: CacheCatchRound,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawChalkboard(screen)
    val label = Sticker(type.body, 26f, Palette.White, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    drawCpu(round, measurer, type)
    drawRequests(round, measurer, type, label)
    val slotsCenter = (round.slotCenter(0).x + round.slotCenter(round.slots - 1).x) / 2f
    drawSticker(measurer, Labels.Memory.cacheSlots(round.slots), label, Offset(slotsCenter, 244f))
    (0 until round.slots).forEach { slot ->
        val center = round.slotCenter(slot).let { Offset(it.x, it.y) }
        val half = CacheCatch.SLOT_HALF
        val item = round.cached.getOrNull(slot)
        if (item == null) {
            drawRoundRect(
                Palette.White,
                Offset(center.x - half, center.y - half),
                Size(half * 2, half * 2),
                CornerRadius(12f),
                style = inkStroke(5f, floatArrayOf(12f, 8f)),
            )
        } else {
            drawRoundRect(
                Palette.CacheHit,
                Offset(center.x - half, center.y - half),
                Size(half * 2, half * 2),
                CornerRadius(12f),
            )
            drawRoundRect(
                Palette.KompyLime,
                Offset(center.x - half, center.y - half),
                Size(half * 2, half * 2),
                CornerRadius(12f),
                style = inkStroke(8f),
            )
            drawSticker(
                measurer,
                round.items[item],
                Sticker(type.display, 52f, Palette.Ink, 0f, 0f),
                center + Offset(0f, 4f),
            )
        }
    }
    val memoryWidth = round.memoryWidth
    val memoryLeft = round.memoryCenterX - memoryWidth / 2f
    drawSticker(measurer, Labels.Memory.TAP_TO_KEEP, label, Offset(round.memoryCenterX, 244f))
    drawRoundRect(
        Palette.White,
        Offset(memoryLeft, MEMORY_TOP),
        Size(memoryWidth, MEMORY_HEIGHT),
        CornerRadius(14f),
        style = inkStroke(5f),
    )
    round.items.forEachIndexed { index, letter ->
        val center = round.itemCenter(index)
        val half = CacheCatch.ITEM_HALF
        val kept = index in round.cached
        val alpha = if (kept) 0.4f else 1f
        drawRoundRect(
            if (kept) Palette.DotIdle else Palette.RailGrey,
            Offset(center.x - half, center.y - half),
            Size(half * 2, half * 2),
            CornerRadius(8f),
            alpha = alpha,
        )
        drawRoundRect(
            Palette.Ink,
            Offset(center.x - half, center.y - half),
            Size(half * 2, half * 2),
            CornerRadius(8f),
            alpha = alpha,
            style = inkStroke(5f),
        )
        drawSticker(
            measurer,
            letter,
            Sticker(type.display, 36f, Palette.Ink, 0f, 0f),
            Offset(center.x, center.y + 2f),
            alpha = alpha,
        )
    }
}

private fun DrawScope.drawCpu(
    round: CacheCatchRound,
    measurer: TextMeasurer,
    type: GameType,
) {
    inkRect(cpuCenter.x - 90f, cpuCenter.y - 90f, 180f, 180f, Palette.Case, 8f, radius = 20f)
    inkRect(cpuCenter.x - 56f, cpuCenter.y - 56f, 112f, 112f, Palette.LampOff, 6f, radius = 10f)
    drawSticker(
        measurer,
        Labels.Memory.CPU,
        Sticker(type.display, 44f, Palette.KompyLime, 0f, 0f),
        cpuCenter + Offset(0f, 4f),
    )
    val hitsSoFar = round.requests.take(round.answered(round.elapsedMillis)).count { it in round.cached }
    val shown =
        if (round.playbackFrom ==
            null
        ) {
            Labels.Memory.hitsNeeded(round.target, round.requests.size)
        } else {
            Labels.Memory.hitCount(hitsSoFar, round.target)
        }
    drawSticker(
        measurer,
        shown,
        Sticker(type.body, 26f, Palette.BitsyYellow, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        Offset(cpuCenter.x, cpuCenter.y + 124f),
    )
}

private fun DrawScope.drawRequests(
    round: CacheCatchRound,
    measurer: TextMeasurer,
    type: GameType,
    label: Sticker,
) {
    drawSticker(measurer, Labels.Memory.WILL_ASK_FOR, label.copy(fontSize = 24f), Offset(cpuCenter.x, 226f))
    val step = minOf(STRIP_STEP, STRIP_WIDTH / round.requests.size)
    val width = step - STRIP_GAP
    val left = STRIP_CENTER_X - (step * round.requests.size - STRIP_GAP) / 2f
    val answered = round.answered(round.elapsedMillis)
    round.requests.forEachIndexed { index, item ->
        val fill: Color =
            when {
                index >= answered -> Palette.LampOff
                item in round.cached -> Palette.CacheHit
                else -> Palette.GlitchPink
            }
        val x = left + index * step
        drawRoundRect(fill, Offset(x, STRIP_TOP), Size(width, STRIP_HEIGHT), CornerRadius(8f))
        drawRoundRect(
            Palette.White,
            Offset(x, STRIP_TOP),
            Size(width, STRIP_HEIGHT),
            CornerRadius(8f),
            style = inkStroke(3f),
        )
        drawSticker(
            measurer,
            round.items[item],
            Sticker(type.display, 28f, if (index >= answered) Palette.White else Palette.Ink, 0f, 0f),
            Offset(x + width / 2f, STRIP_TOP + STRIP_HEIGHT / 2f + 2f),
        )
    }
}
