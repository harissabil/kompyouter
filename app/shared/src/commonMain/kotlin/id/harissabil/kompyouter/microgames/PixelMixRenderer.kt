package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.microgames.silicon.Channel
import id.harissabil.kompyouter.core.microgames.silicon.Pixel
import id.harissabil.kompyouter.core.microgames.silicon.PixelMix
import id.harissabil.kompyouter.core.microgames.silicon.PixelMixRound
import id.harissabil.kompyouter.core.microgames.silicon.Strength
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkRect

private val buttonTilts = mapOf(Channel.Red to -3f, Channel.Green to 2f, Channel.Blue to -2f)
private val buttonDrops = mapOf(Channel.Red to -5f, Channel.Green to 7f, Channel.Blue to 7f)

fun DrawScope.drawPixelMix(
    round: PixelMixRound,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawSiliconBackdrop(screen)
    drawPixelFrame(Offset(110f, 230f), round.target)
    drawPixelFrame(Offset(470f, 230f), round.pixel)
    drawLedText(measurer, Labels.Art.TARGET, 34f, Palette.WallCap, Offset(260f, 550f), type)
    drawLedText(measurer, Labels.Art.YOUR_PIXEL, 34f, Palette.WallCap, Offset(620f, 550f), type)
    drawLine(
        Palette.Cream,
        Offset(424f, 380f),
        Offset(456f, 380f),
        strokeWidth = 8f,
        cap = StrokeCap.Round,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 14f)),
    )
    drawRoundRect(Palette.LedPanel, Offset(850f, 230f), Size(360f, 300f), CornerRadius(24f))
    drawRoundRect(Palette.ClockFace, Offset(850f, 230f), Size(360f, 300f), CornerRadius(24f), style = Stroke(8f))
    Channel.entries.forEach { channel ->
        val x = PixelMix.buttonX.getValue(channel)
        drawLight(Offset(x, 300f), channel, round.pixel[channel])
        drawChannelButton(channel, round.pixel[channel], measurer, type)
    }
}

private fun channelColor(channel: Channel): Color =
    when (channel) {
        Channel.Red -> Palette.PixelRed
        Channel.Green -> Palette.PixelGreen
        Channel.Blue -> Palette.PixelBlue
    }

private fun level(strength: Strength): Float =
    when (strength) {
        Strength.Off -> 0f
        Strength.Half -> 0.5f
        Strength.Full -> 1f
    }

private fun pixelColor(pixel: Pixel): Color = Color(level(pixel.red), level(pixel.green), level(pixel.blue))

private fun DrawScope.drawPixelFrame(
    topLeft: Offset,
    pixel: Pixel,
) {
    inkRect(topLeft.x, topLeft.y, 300f, 300f, Palette.ClockFace, 8f, radius = 20f)
    inkRect(topLeft.x + 40f, topLeft.y + 40f, 220f, 220f, pixelColor(pixel), 6f)
}

private fun DrawScope.drawLight(
    center: Offset,
    channel: Channel,
    strength: Strength,
) {
    inkCircle(center.x, center.y, 20f, Palette.SiliconBack, 5f, strokeColor = Palette.ClockFace)
    when (strength) {
        Strength.Off -> Unit
        Strength.Half -> drawArc(channelColor(channel), 0f, 180f, true, center - Offset(17f, 17f), Size(34f, 34f))
        Strength.Full -> drawCircle(channelColor(channel), 17f, center)
    }
}

private fun DrawScope.drawChannelButton(
    channel: Channel,
    strength: Strength,
    measurer: TextMeasurer,
    type: GameType,
) {
    val center = Offset(PixelMix.buttonX.getValue(channel), PixelMix.BUTTON_Y + buttonDrops.getValue(channel))
    val on = strength != Strength.Off
    rotate(buttonTilts.getValue(channel), center) {
        drawRoundRect(Palette.Ink, Offset(center.x - 48f, center.y - 47f), Size(96f, 110f), CornerRadius(18f))
        val face = Offset(center.x - 48f, center.y - 55f)
        drawRoundRect(
            if (strength ==
                Strength.Full
            ) {
                channelColor(channel)
            } else {
                Palette.Screw
            },
            face,
            Size(96f, 110f),
            CornerRadius(18f),
        )
        if (strength == Strength.Half) {
            drawRoundRect(channelColor(channel), Offset(center.x - 46f, center.y), Size(92f, 53f), CornerRadius(16f))
        }
        drawRoundRect(Palette.Ink, face, Size(96f, 110f), CornerRadius(18f), style = Stroke(7f))
        drawSticker(
            measurer,
            Labels.Art.channelName(channel),
            Sticker(type.display, 60f, if (on) Palette.Ink else Palette.Cream, outline = 0f, shadow = 0f),
            Offset(center.x, center.y),
        )
    }
}
