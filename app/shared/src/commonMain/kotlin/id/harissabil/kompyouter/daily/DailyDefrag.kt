package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.microgames.memory.Defrag
import id.harissabil.kompyouter.core.microgames.memory.DefragRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.microgames.drawChalkboard
import id.harissabil.kompyouter.microgames.drawGaryBin
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.inkStroke
import kotlin.math.abs
import kotlin.math.sin

private const val COLUMN_X = 150f
private const val FIRST_SLOT_Y = 215f
private const val SLOT_STEP = 70f
private const val BLOCK_WIDTH = 120f
private const val BLOCK_HEIGHT = 62f
private const val NEW_X = 320f
private const val NEW_STEP = 56f
private const val SWIPE = 24f
private val fileColors = listOf(Palette.BitsyYellow, Palette.PaxBlue, Palette.GlitchPink, Palette.KompyLime)

private fun slotY(slot: Int): Float = FIRST_SLOT_Y + slot * SLOT_STEP

private fun slotAt(at: Offset): Int? =
    (0 until Defrag.SLOTS).firstOrNull {
        abs(at.y - slotY(it)) < SLOT_STEP / 2 &&
            abs(at.x - COLUMN_X) < BLOCK_WIDTH / 2 + 20f
    }

private fun DefragRound.wiggle(label: String): Float {
    val wiggle = wiggle?.takeIf { it.label == label } ?: return 0f
    val age = elapsedMillis - wiggle.atMillis
    if (age >= Motion.FILE_WIGGLE_MILLIS) return 0f
    return sin(age / Motion.FILE_WIGGLE_PERIOD) * Motion.FILE_WIGGLE_UNITS *
        (1f - age.toFloat() / Motion.FILE_WIGGLE_MILLIS)
}

fun DrawScope.drawDailyDefrag(
    round: DefragRound,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawChalkboard(screen)
    drawSticker(
        measurer,
        Labels.Memory.newFileNeeds(round.need),
        Sticker(type.body, 24f, Palette.White, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        Offset(PortraitStage.width / 2f, 165f),
    )
    val stored = Defrag.outcome(round) == Outcome.Won
    if (!stored) {
        repeat(
            round.need,
        ) { block -> inkRect(NEW_X - 40f, 230f + block * NEW_STEP, 80f, 44f, Palette.InterTeal, 6f, radius = 8f) }
    }
    drawGaryBin(Offset(345f, 690f), 0.6f)
    val frame = Offset(COLUMN_X - BLOCK_WIDTH / 2f - 14f, slotY(0) - SLOT_STEP / 2f - 6f)
    drawRoundRect(
        Palette.White,
        frame,
        Size(BLOCK_WIDTH + 28f, SLOT_STEP * Defrag.SLOTS + 12f),
        CornerRadius(14f),
        style = inkStroke(5f),
    )
    (0 until Defrag.SLOTS).forEach { slot ->
        val top = slotY(slot) - BLOCK_HEIGHT / 2f
        val file = round.files.firstOrNull { slot in it.start until it.end }
        val newFile = stored && slot >= Defrag.SLOTS - round.need
        when {
            file != null -> {
                val shake = round.wiggle(file.label)
                inkRect(
                    COLUMN_X - BLOCK_WIDTH / 2f,
                    top + shake,
                    BLOCK_WIDTH,
                    BLOCK_HEIGHT,
                    fileColors[round.files.indexOf(file)],
                    6f,
                    radius = 10f,
                )
                drawSticker(
                    measurer,
                    file.label,
                    Sticker(type.display, 36f, Palette.Ink, 0f, 0f),
                    Offset(
                        COLUMN_X,
                        slotY(slot) + shake + 2f,
                    ),
                )
            }

            newFile -> {
                inkRect(
                    COLUMN_X - BLOCK_WIDTH / 2f,
                    top,
                    BLOCK_WIDTH,
                    BLOCK_HEIGHT,
                    Palette.InterTeal,
                    6f,
                    radius = 10f,
                )
            }

            else -> {
                drawRoundRect(
                    Palette.ChalkDash,
                    Offset(COLUMN_X - BLOCK_WIDTH / 2f, top),
                    Size(BLOCK_WIDTH, BLOCK_HEIGHT),
                    CornerRadius(10f),
                    style = inkStroke(5f, floatArrayOf(10f, 8f)),
                )
            }
        }
    }
}

private fun landscape(slot: Int): ScenePoint = ScenePoint(Defrag.slotX(slot), Defrag.ROW_Y)

fun dailyDefragTap(at: Offset): Gesture? = slotAt(at)?.let { Gesture.Tap(landscape(it)) }

fun dailyDefragSwipe(
    from: Offset,
    to: Offset,
): Gesture? {
    val slot = slotAt(from) ?: return null
    val dy = to.y - from.y
    if (abs(dy) <= abs(to.x - from.x) || abs(dy) < SWIPE) return null
    val start = landscape(slot)
    return Gesture.Swipe(start, ScenePoint(start.x + if (dy < 0) -SLOT_STEP else SLOT_STEP, start.y))
}
