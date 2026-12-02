package id.harissabil.kompyouter.scenes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.rememberTextMeasurer
import id.harissabil.kompyouter.art.GLITCH_PEEK_HEIGHT
import id.harissabil.kompyouter.art.drawGlitchPeeking
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.Script
import id.harissabil.kompyouter.input.BackPress
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.rememberSceneMillis

private const val LINE_HEIGHT = 44f
private const val SCROLL_PER_MILLI = 0.05f
private const val LEFT = 180f
private const val CORRUPT_EVERY_MILLIS = 1_400L
private const val CORRUPT_FOR_MILLIS = 220L

@Composable
fun CreditsScene(
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val time by rememberSceneMillis()
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    BackPress(onDone)
    StageBox(modifier) { viewport ->
        Canvas(
            Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDone,
                ),
        ) {
            onStage(viewport) {
                drawRect(Palette.TerminalShadow, viewport.screen.topLeft, viewport.screen.size)
                val lines = Script.credits
                val length = lines.size * LINE_HEIGHT + viewport.screen.height
                val scroll = (time * SCROLL_PER_MILLI) % length
                val style = Sticker(type.terminal, 34f, Palette.KompyLime, outline = 0f, shadow = 0f)
                val corrupting = (time / CORRUPT_EVERY_MILLIS).toInt()
                val corruptNow = time % CORRUPT_EVERY_MILLIS < CORRUPT_FOR_MILLIS
                lines.forEachIndexed { index, line ->
                    val y = viewport.screen.bottom + index * LINE_HEIGHT - scroll
                    if (y < viewport.screen.top - LINE_HEIGHT || y > viewport.screen.bottom + LINE_HEIGHT ||
                        line.isEmpty()
                    ) {
                        return@forEachIndexed
                    }
                    val shown =
                        if (corruptNow && index == corrupting % lines.size) {
                            val at = corrupting % line.length
                            line.replaceRange(at, at + 1, Labels.Art.CORRUPT)
                        } else {
                            line
                        }
                    val width = measureSticker(measurer, shown, style).width
                    drawSticker(
                        measurer,
                        shown,
                        style.copy(
                            fill =
                                if (index ==
                                    2
                                ) {
                                    Palette.Cream
                                } else {
                                    Palette.KompyLime
                                },
                        ),
                        Offset(LEFT + width / 2f, y),
                    )
                }
                drawGlitchPeeking(
                    Offset(viewport.screen.right - 240f, viewport.screen.bottom - GLITCH_PEEK_HEIGHT + 20f),
                    Offset.Zero,
                )
            }
        }
    }
}
