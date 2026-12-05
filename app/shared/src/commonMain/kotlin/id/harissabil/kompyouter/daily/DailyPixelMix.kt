package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.microgames.silicon.Channel
import id.harissabil.kompyouter.core.microgames.silicon.PixelMix
import id.harissabil.kompyouter.core.microgames.silicon.PixelMixRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.microgames.drawChannelButton
import id.harissabil.kompyouter.microgames.drawLedText
import id.harissabil.kompyouter.microgames.drawLight
import id.harissabil.kompyouter.microgames.drawPixelFrame
import id.harissabil.kompyouter.microgames.drawSiliconBackdrop
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import kotlin.math.abs

private const val FRAME_SCALE = 0.55f
private const val FRAME_SIZE = 300f * FRAME_SCALE
private const val TARGET_TOP = 180f
private const val YOURS_TOP = 398f
private const val PANEL_TOP = 632f
private const val LIGHT_Y = 662f
private const val BUTTON_Y = 728f
private const val BUTTON_STEP = 110f
private const val TOUCH_HALF_WIDTH = 52f
private const val TOUCH_HALF_HEIGHT = 64f

private fun buttonX(channel: Channel): Float = PortraitStage.width / 2f + (channel.ordinal - 1) * BUTTON_STEP

fun DrawScope.drawDailyPixelMix(
    round: PixelMixRound,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawSiliconBackdrop(screen)
    val left = PortraitStage.width / 2f - FRAME_SIZE / 2f
    listOf(TARGET_TOP to round.target, YOURS_TOP to round.pixel).forEach { (top, pixel) ->
        scale(FRAME_SCALE, Offset(left, top)) { drawPixelFrame(Offset(left, top), pixel) }
    }
    drawLedText(
        measurer,
        Labels.Art.TARGET,
        28f,
        Palette.WallCap,
        Offset(
            PortraitStage.width / 2f,
            TARGET_TOP + FRAME_SIZE + 20f,
        ),
        type,
    )
    drawLedText(
        measurer,
        Labels.Art.YOUR_PIXEL,
        28f,
        Palette.WallCap,
        Offset(
            PortraitStage.width / 2f,
            YOURS_TOP + FRAME_SIZE + 20f,
        ),
        type,
    )
    val panel = Rect(40f, PANEL_TOP, PortraitStage.width - 40f, BUTTON_Y + 74f)
    drawRoundRect(Palette.LedPanel, panel.topLeft, panel.size, CornerRadius(24f))
    drawRoundRect(Palette.ClockFace, panel.topLeft, panel.size, CornerRadius(24f), style = Stroke(8f))
    Channel.entries.forEach { channel ->
        val x = buttonX(channel)
        drawLight(Offset(x, LIGHT_Y), channel, round.pixel[channel])
        translate(x - PixelMix.buttonX.getValue(channel), BUTTON_Y - PixelMix.BUTTON_Y) {
            drawChannelButton(channel, round.pixel[channel], measurer, type)
        }
    }
}

fun dailyPixelMixTap(at: Offset): Gesture? =
    Channel.entries
        .firstOrNull { abs(buttonX(it) - at.x) < TOUCH_HALF_WIDTH && abs(BUTTON_Y - at.y) < TOUCH_HALF_HEIGHT }
        ?.let { Gesture.Tap(ScenePoint(PixelMix.buttonX.getValue(it), PixelMix.BUTTON_Y)) }
