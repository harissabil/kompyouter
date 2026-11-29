package id.harissabil.kompyouter.scenes

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.core.story.PauseCopy
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.STAGE_HEIGHT
import id.harissabil.kompyouter.theme.STAGE_WIDTH
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkRect

enum class MenuChoice { Resume, Restart, Quit, ConfirmQuit, KeepPlaying }

data class MenuButton(
    val choice: MenuChoice,
    val label: String,
    val fill: Color,
    val bounds: Rect,
)

private const val BUTTON_WIDTH = 400f
private const val BUTTON_HEIGHT = 80f
private const val BUTTON_GAP = 100f
private const val TITLE_GAP = 30f
private const val CHIP_WIDTH = 104f
private const val CHIP_HEIGHT = 44f
private const val CHIP_MARGIN = 20f
private const val DIM_ALPHA = 0.6f

fun pauseChipBounds(safe: Rect): Rect =
    Rect(
        safe.right - CHIP_MARGIN - CHIP_WIDTH,
        safe.top + CHIP_MARGIN,
        safe.right - CHIP_MARGIN,
        safe.top + CHIP_MARGIN + CHIP_HEIGHT,
    )

fun menuButtons(
    overlay: Overlay,
    canQuit: Boolean,
): List<MenuButton> {
    val entries =
        when (overlay) {
            Overlay.None -> {
                emptyList()
            }

            Overlay.Paused -> {
                listOfNotNull(
                    Triple(MenuChoice.Resume, PauseCopy.RESUME, Palette.KompyLime),
                    Triple(MenuChoice.Restart, PauseCopy.RESTART, Palette.Cream),
                    Triple(MenuChoice.Quit, PauseCopy.QUIT, Palette.Cream).takeIf { canQuit },
                )
            }

            Overlay.ConfirmQuit -> {
                listOf(
                    Triple(MenuChoice.KeepPlaying, PauseCopy.KEEP_PLAYING, Palette.KompyLime),
                    Triple(MenuChoice.ConfirmQuit, PauseCopy.QUIT, Palette.GlitchPink),
                )
            }
        }
    val left = (STAGE_WIDTH - BUTTON_WIDTH) / 2
    val blockHeight = titleSize(overlay) + TITLE_GAP + entries.size * BUTTON_GAP - (BUTTON_GAP - BUTTON_HEIGHT)
    val firstButtonTop = (STAGE_HEIGHT - blockHeight) / 2 + titleSize(overlay) + TITLE_GAP
    return entries.mapIndexed { index, (choice, label, fill) ->
        val top = firstButtonTop + index * BUTTON_GAP
        MenuButton(choice, label, fill, Rect(left, top, left + BUTTON_WIDTH, top + BUTTON_HEIGHT))
    }
}

private fun titleSize(overlay: Overlay): Float =
    when (overlay) {
        Overlay.None, Overlay.Paused -> 130f
        Overlay.ConfirmQuit -> 96f
    }

fun DrawScope.drawPauseChip(
    safe: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    val chip = pauseChipBounds(safe)
    inkRect(chip.left, chip.top, chip.width, chip.height, Palette.Ink, Ink.THIN, radius = chip.height / 2)
    drawSticker(
        measurer = measurer,
        text = PauseCopy.PAUSE,
        sticker = Sticker(type.body, 22f, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        center = chip.center,
    )
}

fun DrawScope.drawPauseOverlay(
    overlay: Overlay,
    canQuit: Boolean,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    val title =
        when (overlay) {
            Overlay.None -> return
            Overlay.Paused -> PauseCopy.PAUSED
            Overlay.ConfirmQuit -> PauseCopy.QUIT_QUESTION
        }
    val buttons = menuButtons(overlay, canQuit)
    val titleCenterY = buttons.first().bounds.top - TITLE_GAP - titleSize(overlay) / 2
    drawRect(Palette.Ink, screen.topLeft, screen.size, alpha = DIM_ALPHA)
    drawSticker(
        measurer = measurer,
        text = title,
        sticker = Sticker(type.display, titleSize(overlay), Palette.White, outline = 20f, shadow = 0f),
        center = Offset(STAGE_WIDTH / 2, titleCenterY),
    )
    buttons.forEach { button ->
        val bounds = button.bounds
        inkRect(bounds.left, bounds.top, bounds.width, bounds.height, button.fill, 9f, radius = bounds.height / 2)
        drawSticker(
            measurer = measurer,
            text = button.label,
            sticker = Sticker(type.display, 44f, Palette.Ink, outline = 0f, shadow = 0f),
            center = bounds.center,
        )
    }
}
