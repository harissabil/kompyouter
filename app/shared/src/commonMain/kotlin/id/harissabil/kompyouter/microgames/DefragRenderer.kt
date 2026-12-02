package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.microgames.memory.Defrag
import id.harissabil.kompyouter.core.microgames.memory.DefragRound
import id.harissabil.kompyouter.core.microgames.memory.MemoryFile
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.inkStroke
import kotlin.math.sin

private val fileColors = listOf(Palette.BitsyYellow, Palette.PaxBlue, Palette.GlitchPink, Palette.KompyLime)
private const val BLOCK_WIDTH = 112f
private const val BLOCK_HEIGHT = 100f
private const val NEW_BLOCK_WIDTH = 84f
private const val NEW_BLOCK_STEP = 88f
private const val NEW_FILE_Y = 310f

private fun DefragRound.wiggleShift(file: MemoryFile): Float {
    val wiggle = wiggle?.takeIf { it.label == file.label } ?: return 0f
    val age = elapsedMillis - wiggle.atMillis
    if (age >= Motion.FILE_WIGGLE_MILLIS) return 0f
    val fade = 1f - age.toFloat() / Motion.FILE_WIGGLE_MILLIS
    return sin(age / Motion.FILE_WIGGLE_PERIOD) * Motion.FILE_WIGGLE_UNITS * fade
}

fun DrawScope.drawDefrag(
    round: DefragRound,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawChalkboard(screen)
    drawSticker(
        measurer,
        Labels.Memory.newFileNeeds(round.need),
        Sticker(type.body, 28f, Palette.White, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        Offset(640f, 244f),
    )
    val stored = Defrag.outcome(round) == Outcome.Won
    if (!stored) {
        val left = 640f - (round.need * NEW_BLOCK_STEP - (NEW_BLOCK_STEP - NEW_BLOCK_WIDTH)) / 2f
        repeat(round.need) { block ->
            inkRect(
                left + block * NEW_BLOCK_STEP,
                NEW_FILE_Y - 30f,
                NEW_BLOCK_WIDTH,
                60f,
                Palette.InterTeal,
                6f,
                radius = 8f,
            )
        }
    }
    drawGaryBin(Offset(1080f, 230f), 0.9f)
    drawRoundRect(Palette.White, Offset(146f, 396f), Size(988f, 128f), CornerRadius(14f), style = inkStroke(5f))
    val top = Defrag.ROW_Y - BLOCK_HEIGHT / 2f
    (0 until Defrag.SLOTS).forEach { slot ->
        val left = Defrag.slotX(slot) - BLOCK_WIDTH / 2f
        val file = round.files.firstOrNull { slot in it.start until it.end }
        val newFile = stored && slot >= Defrag.SLOTS - round.need
        when {
            file != null -> {
                val shake = round.wiggleShift(file)
                inkRect(
                    left + shake,
                    top,
                    BLOCK_WIDTH,
                    BLOCK_HEIGHT,
                    fileColors[round.files.indexOf(file)],
                    6f,
                    radius = 10f,
                )
                drawSticker(
                    measurer,
                    file.label,
                    Sticker(type.display, 44f, Palette.Ink, 0f, 0f),
                    Offset(Defrag.slotX(slot) + shake, Defrag.ROW_Y + 2f),
                )
            }

            newFile -> {
                inkRect(left, top, BLOCK_WIDTH, BLOCK_HEIGHT, Palette.InterTeal, 6f, radius = 10f)
            }

            else -> {
                drawRoundRect(
                    Palette.ChalkDash,
                    Offset(left, top),
                    Size(BLOCK_WIDTH, BLOCK_HEIGHT),
                    CornerRadius(10f),
                    style = inkStroke(5f, floatArrayOf(10f, 8f)),
                )
            }
        }
    }
}
