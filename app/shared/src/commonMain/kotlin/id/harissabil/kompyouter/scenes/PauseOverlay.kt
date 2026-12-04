package id.harissabil.kompyouter.scenes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import id.harissabil.kompyouter.core.game.QuitTarget
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.input.arrowKeyFocus
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.STAGE_HEIGHT
import id.harissabil.kompyouter.theme.STAGE_WIDTH
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.StickerButton
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.withStage

enum class MenuChoice { Resume, Restart, Settings, Quit, ConfirmQuit, KeepPlaying }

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
private const val DIM_ALPHA = 0.78f

fun pauseChipBounds(safe: Rect): Rect =
    Rect(
        safe.right - CHIP_MARGIN - CHIP_WIDTH,
        safe.top + CHIP_MARGIN,
        safe.right - CHIP_MARGIN,
        safe.top + CHIP_MARGIN + CHIP_HEIGHT,
    )

fun menuButtons(
    overlay: Overlay,
    quitTo: QuitTarget,
): List<MenuButton> {
    val entries =
        when (overlay) {
            Overlay.None, Overlay.Settings -> {
                emptyList()
            }

            Overlay.Paused -> {
                listOf(
                    Triple(MenuChoice.Resume, Labels.Pause.RESUME, Palette.KompyLime),
                    Triple(MenuChoice.Restart, Labels.Pause.RESTART, Palette.Cream),
                    Triple(MenuChoice.Settings, Labels.Pause.SETTINGS, Palette.Cream),
                    Triple(MenuChoice.Quit, Labels.Pause.quit(quitTo), Palette.Cream),
                )
            }

            Overlay.ConfirmQuit -> {
                listOf(
                    Triple(MenuChoice.KeepPlaying, Labels.Pause.KEEP_PLAYING, Palette.KompyLime),
                    Triple(MenuChoice.ConfirmQuit, Labels.Pause.quit(quitTo), Palette.GlitchPink),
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
        Overlay.None, Overlay.Paused, Overlay.Settings -> 130f
        Overlay.ConfirmQuit -> 96f
    }

@Composable
fun PauseChip(
    viewport: Viewport,
    onPause: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val type = LocalGameType.current
    StickerButton(
        label = Labels.Pause.PAUSE,
        labelSticker = Sticker(type.body, 22f, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        fill = Palette.Ink,
        bounds = pauseChipBounds(viewport.safe),
        viewport = viewport,
        onClick = onPause,
        modifier = modifier,
    )
}

@Composable
fun PauseOverlay(
    overlay: Overlay,
    quitTo: QuitTarget,
    viewport: Viewport,
    dropProgress: Float,
    firstFocus: FocusRequester,
    onChoice: (MenuChoice) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title =
        when (overlay) {
            Overlay.None, Overlay.Settings -> return
            Overlay.Paused -> Labels.Pause.PAUSED
            Overlay.ConfirmQuit -> Labels.Pause.quitQuestion(quitTo)
        }
    val type = LocalGameType.current
    val measurer = rememberTextMeasurer()
    val buttons = menuButtons(overlay, quitTo)
    val titleCenterY = buttons.first().bounds.top - TITLE_GAP - titleSize(overlay) / 2
    Box(
        modifier.fillMaxSize().arrowKeyFocus(),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            withStage(viewport) {
                drawRect(
                    Palette.Ink,
                    viewport.screen.topLeft,
                    viewport.screen.size,
                    alpha =
                        DIM_ALPHA * dropProgress.coerceIn(0f, 1f),
                )
            }
        }
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                translationY = -(1f - dropProgress) * viewport.screen.height * viewport.scale
            },
        ) {
            Canvas(Modifier.fillMaxSize()) {
                withStage(viewport) {
                    drawSticker(
                        measurer = measurer,
                        text = title,
                        sticker = Sticker(type.display, titleSize(overlay), Palette.White, outline = 20f, shadow = 0f),
                        center = Offset(STAGE_WIDTH / 2, titleCenterY),
                    )
                }
            }
            buttons.forEachIndexed { index, button ->
                key(overlay, button.choice) {
                    StickerButton(
                        label = button.label,
                        labelSticker = Sticker(type.display, 44f, Palette.Ink, outline = 0f, shadow = 0f),
                        fill = button.fill,
                        bounds = button.bounds,
                        viewport = viewport,
                        onClick = { onChoice(button.choice) },
                        primary = button.choice == MenuChoice.Resume,
                        focusRequester = if (index == 0) firstFocus else remember { FocusRequester() },
                    )
                }
            }
        }
    }
}

val PAUSE_BLUR = 10.dp
