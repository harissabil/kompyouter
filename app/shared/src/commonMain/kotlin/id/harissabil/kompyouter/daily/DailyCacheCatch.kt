package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.microgames.memory.CacheCatchRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.microgames.drawChalkboard
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.inkStroke
import kotlin.math.abs

private const val STRIP_TOP = 190f
private const val STRIP_HEIGHT = 44f
private const val STRIP_STEP = 48f
private val cpuCenter = Offset(90f, 380f)
private const val SLOT_Y = 380f
private const val SLOT_HALF = 40f
private const val SLOT_STEP = 92f
private const val FIRST_SLOT_X = 215f
private const val ITEM_HALF = 34f
private val itemColumns = listOf(110f, 220f, 330f)
private val itemRows = listOf(580f, 670f)

private fun slot(index: Int): Offset = Offset(FIRST_SLOT_X + index * SLOT_STEP, SLOT_Y)

private fun item(index: Int): Offset = Offset(itemColumns[index % 3], itemRows[index / 3])

fun DrawScope.drawDailyCacheCatch(
    round: CacheCatchRound,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawChalkboard(screen)
    val label = Sticker(type.body, 22f, Palette.White, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    drawSticker(measurer, Labels.Memory.WILL_ASK_FOR, label, Offset(PortraitStage.width / 2f, 165f))
    val answered = round.answered(round.elapsedMillis)
    val left = PortraitStage.width / 2f - (round.requests.size * STRIP_STEP - 6f) / 2f
    round.requests.forEachIndexed { index, request ->
        val fill: Color =
            when {
                index >= answered -> Palette.LampOff
                request in round.cached -> Palette.CacheHit
                else -> Palette.GlitchPink
            }
        val x = left + index * STRIP_STEP
        drawRoundRect(fill, Offset(x, STRIP_TOP), Size(STRIP_STEP - 6f, STRIP_HEIGHT), CornerRadius(8f))
        drawRoundRect(
            Palette.White,
            Offset(x, STRIP_TOP),
            Size(STRIP_STEP - 6f, STRIP_HEIGHT),
            CornerRadius(8f),
            style = inkStroke(3f),
        )
        drawSticker(
            measurer,
            round.items[request],
            Sticker(type.display, 26f, if (index >= answered) Palette.White else Palette.Ink, 0f, 0f),
            Offset(x + (STRIP_STEP - 6f) / 2f, STRIP_TOP + STRIP_HEIGHT / 2f + 2f),
        )
    }
    inkRect(cpuCenter.x - 60f, cpuCenter.y - 60f, 120f, 120f, Palette.Case, 7f, radius = 16f)
    inkRect(cpuCenter.x - 38f, cpuCenter.y - 38f, 76f, 76f, Palette.LampOff, 5f, radius = 8f)
    drawSticker(
        measurer,
        Labels.Memory.CPU,
        Sticker(type.display, 30f, Palette.KompyLime, 0f, 0f),
        cpuCenter + Offset(0f, 3f),
    )
    val hitsSoFar = round.requests.take(answered).count { it in round.cached }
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
        Sticker(type.body, 22f, Palette.BitsyYellow, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        Offset(PortraitStage.width / 2f, 470f),
    )
    drawSticker(
        measurer,
        Labels.Memory.cacheSlots(round.slots),
        label,
        Offset(FIRST_SLOT_X + SLOT_STEP * (round.slots - 1) / 2f, 312f),
    )
    (0 until round.slots).forEach { index ->
        val center = slot(index)
        val topLeft = Offset(center.x - SLOT_HALF, center.y - SLOT_HALF)
        val size = Size(SLOT_HALF * 2, SLOT_HALF * 2)
        val cached = round.cached.getOrNull(index)
        if (cached == null) {
            drawRoundRect(Palette.White, topLeft, size, CornerRadius(12f), style = inkStroke(5f, floatArrayOf(12f, 8f)))
        } else {
            drawRoundRect(Palette.CacheHit, topLeft, size, CornerRadius(12f))
            drawRoundRect(Palette.KompyLime, topLeft, size, CornerRadius(12f), style = inkStroke(7f))
            drawSticker(
                measurer,
                round.items[cached],
                Sticker(type.display, 44f, Palette.Ink, 0f, 0f),
                center + Offset(0f, 3f),
            )
        }
    }
    drawSticker(measurer, Labels.Memory.TAP_TO_KEEP, label, Offset(PortraitStage.width / 2f, 525f))
    drawRoundRect(Palette.White, Offset(50f, 540f), Size(340f, 176f), CornerRadius(14f), style = inkStroke(5f))
    round.items.forEachIndexed { index, letter ->
        val center = item(index)
        val kept = index in round.cached
        val alpha = if (kept) 0.4f else 1f
        val topLeft = Offset(center.x - ITEM_HALF, center.y - ITEM_HALF)
        val size = Size(ITEM_HALF * 2, ITEM_HALF * 2)
        drawRoundRect(if (kept) Palette.DotIdle else Palette.RailGrey, topLeft, size, CornerRadius(8f), alpha = alpha)
        drawRoundRect(Palette.Ink, topLeft, size, CornerRadius(8f), alpha = alpha, style = inkStroke(5f))
        drawSticker(
            measurer,
            letter,
            Sticker(type.display, 34f, Palette.Ink, 0f, 0f),
            Offset(center.x, center.y + 2f),
            alpha = alpha,
        )
    }
}

fun dailyCacheCatchTap(
    round: CacheCatchRound,
    at: Offset,
): Gesture? {
    val slotIndex =
        round.cached.indices.firstOrNull {
            abs(slot(it).x - at.x) < SLOT_HALF + 8f &&
                abs(slot(it).y - at.y) < SLOT_HALF + 8f
        }
    if (slotIndex != null) return Gesture.Tap(round.slotCenter(slotIndex))
    val itemIndex =
        round.items.indices.firstOrNull {
            it !in round.cached && abs(item(it).x - at.x) < ITEM_HALF + 10f &&
                abs(item(it).y - at.y) < ITEM_HALF + 10f
        }
    return itemIndex?.let { Gesture.Tap(round.itemCenter(it)) }
}
