package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.microgames.memory.Heap
import id.harissabil.kompyouter.core.microgames.memory.Sweep
import id.harissabil.kompyouter.core.microgames.memory.SweepRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.microgames.BoxLook
import id.harissabil.kompyouter.microgames.crashShake
import id.harissabil.kompyouter.microgames.drawChalkboard
import id.harissabil.kompyouter.microgames.sweptLook
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import kotlin.math.abs

private const val TOUCH_MARGIN = 12f

private fun seat(landscape: ScenePoint): ScenePoint = portraitSeat(landscape, Sweep.root, Sweep.columnX, Sweep.rowY)

private fun Heap.portrait(): Heap = copy(boxes = boxes.map { it.copy(center = seat(it.center)) })

fun DrawScope.drawDailySweep(
    round: SweepRound,
    screen: Rect,
    idleMillis: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawChalkboard(screen)
    drawSticker(
        measurer,
        Labels.Memory.START,
        Sticker(type.terminal, 24f, Palette.BitsyYellow, outline = 0f, shadow = 0f),
        Offset(PortraitStage.width / 2f, 152f),
    )
    val revealed = Sweep.outcome(round) != null
    val garbage = round.heap.garbage()
    drawPortraitHeap(round.heap.portrait(), measurer, type) { box ->
        when {
            box == round.crashed -> {
                BoxLook(
                    stroke = Palette.Ink,
                    fill = Palette.GlitchPink,
                    shake = crashShake(idleMillis),
                )
            }

            box in round.swept -> {
                sweptLook
            }

            revealed && box in garbage -> {
                BoxLook(stroke = Palette.GlitchPink)
            }

            else -> {
                BoxLook()
            }
        }
    }
}

fun dailySweepTap(
    round: SweepRound,
    at: Offset,
): Gesture? =
    round.heap.boxes.indices
        .firstOrNull { index ->
            val center = seat(round.heap.boxes[index].center)
            index != Heap.ROOT &&
                abs(center.x - at.x) < HEAP_BOX_HALF_WIDTH + TOUCH_MARGIN &&
                abs(center.y - at.y) < HEAP_BOX_HALF_HEIGHT + TOUCH_MARGIN
        }?.let { Gesture.Tap(round.heap.boxes[it].center) }
