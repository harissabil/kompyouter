package id.harissabil.kompyouter.scenes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import id.harissabil.kompyouter.art.GLITCH_PEEK_HEIGHT
import id.harissabil.kompyouter.art.drawGlitchPeeking
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.Script
import id.harissabil.kompyouter.input.BackPress
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.StickerButton
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.rememberSceneMillis
import kotlin.math.PI
import kotlin.math.sin

private const val LINE_HEIGHT = 44f
private const val SCROLL_PER_MILLI = 0.05f
private const val LEFT = 180f
private const val TITLE_LINE = 2
private const val CORRUPT_EVERY_MILLIS = 1_400L
private const val CORRUPT_FOR_MILLIS = 220L
private const val PULSE_MILLIS = 1_200f
private val skipBounds = Rect(1142f, 28f, 1250f, 76f)
private val tapHint = Offset(170f, 680f)

@Composable
fun CreditsScene(
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val time by rememberSceneMillis()
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    var skipped by remember { mutableStateOf(false) }
    StageBox(modifier) { viewport ->
        val scrollEnd = ((Script.credits.size * LINE_HEIGHT + viewport.screen.height) / SCROLL_PER_MILLI).toLong()
        val endCard = skipped || time >= scrollEnd
        BackPress { if (endCard) onDone() else skipped = true }
        Box(Modifier.fillMaxSize()) {
            Canvas(
                if (endCard) {
                    Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDone,
                        )
                } else {
                    Modifier.fillMaxSize()
                },
            ) {
                onStage(viewport) {
                    if (endCard) {
                        drawEndCard(viewport, if (reduceMotion) 0L else time, measurer, type)
                    } else {
                        drawScroll(viewport, time, measurer, type)
                    }
                }
            }
            if (!endCard) {
                StickerButton(
                    label = Labels.Story.SKIP,
                    labelSticker = Sticker(type.display, 28f, Palette.Ink, outline = 0f, shadow = 0f),
                    fill = Palette.Cream,
                    bounds = skipBounds,
                    viewport = viewport,
                    onClick = { skipped = true },
                )
            }
        }
    }
}

private fun DrawScope.drawScroll(
    viewport: Viewport,
    time: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(Palette.TerminalShadow, viewport.screen.topLeft, viewport.screen.size)
    val lines = Script.credits
    val scroll = time * SCROLL_PER_MILLI
    val style = Sticker(type.terminal, 34f, Palette.KompyLime, outline = 0f, shadow = 0f)
    val corrupting = (time / CORRUPT_EVERY_MILLIS).toInt()
    val corruptNow = time % CORRUPT_EVERY_MILLIS < CORRUPT_FOR_MILLIS
    lines.forEachIndexed { index, line ->
        val y = viewport.screen.bottom + index * LINE_HEIGHT - scroll
        val visible = y in (viewport.screen.top - LINE_HEIGHT)..(viewport.screen.bottom + LINE_HEIGHT)
        if (!visible || line.isEmpty()) return@forEachIndexed
        val shown =
            if (corruptNow && index == corrupting % lines.size && line.isNotBlank()) {
                val at = line.indexOfFirst { it != ' ' } + corrupting % line.trim().length
                line.replaceRange(at, at + 1, Labels.Art.CORRUPT)
            } else {
                line
            }
        val fill = if (index == TITLE_LINE) Palette.Cream else Palette.KompyLime
        val width = measureSticker(measurer, shown, style).width
        drawSticker(measurer, shown, style.copy(fill = fill), Offset(LEFT + width / 2f, y))
    }
    drawGlitchPeeking(
        Offset(viewport.screen.right - 240f, viewport.screen.bottom - GLITCH_PEEK_HEIGHT + 20f),
        Offset.Zero,
    )
}

private fun DrawScope.drawEndCard(
    viewport: Viewport,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawKompyHome(viewport.screen, bounce = 0f)
    drawClock(measurer, type)
    drawSticker(
        measurer,
        Labels.Credits.THANKS,
        Sticker(type.display, 84f, Palette.Cream, outline = 18f, shadow = 10f),
        Offset(640f, 112f),
    )
    val pulse = if (idle == 0L) 1f else 0.6f + 0.4f * (sin(idle / PULSE_MILLIS * 2f * PI.toFloat()) + 1f) / 2f
    drawSticker(
        measurer,
        Labels.Credits.TAP_TO_CONTINUE,
        Sticker(type.body, 30f, Palette.Cream.copy(alpha = pulse), outline = 8f, shadow = 0f),
        tapHint,
    )
    drawGlitchPixel(idle)
}
