package id.harissabil.kompyouter.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize

data class Sticker(
    val fontFamily: FontFamily,
    val fontSize: Float,
    val fill: Color,
    val outline: Float,
    val shadow: Float,
    val weight: FontWeight = FontWeight.Normal,
)

fun DrawScope.drawSticker(
    measurer: TextMeasurer,
    text: String,
    sticker: Sticker,
    center: Offset,
    rotationDegrees: Float = 0f,
    scale: Float = 1f,
    alpha: Float = 1f,
) {
    val layout = measurer.measure(text, stickerStyle(sticker))
    val topLeft = Offset(center.x - layout.size.width / 2f, center.y - layout.size.height / 2f)
    val outline = Stroke(width = sticker.outline, join = StrokeJoin.Round)
    rotate(rotationDegrees, center) {
        scale(scale, center) {
            drawText(layout, Palette.Ink, topLeft + Offset(0f, sticker.shadow), alpha, drawStyle = outline)
            drawText(layout, Palette.Ink, topLeft + Offset(0f, sticker.shadow), alpha, drawStyle = Fill)
            drawText(layout, Palette.Ink, topLeft, alpha, drawStyle = outline)
            drawText(layout, sticker.fill, topLeft, alpha, drawStyle = Fill)
        }
    }
}

fun DrawScope.measureSticker(
    measurer: TextMeasurer,
    text: String,
    sticker: Sticker,
): Size = measurer.measure(text, stickerStyle(sticker)).size.toSize()

private fun DrawScope.stickerStyle(sticker: Sticker) =
    TextStyle(
        fontFamily = sticker.fontFamily,
        fontWeight = sticker.weight,
        fontSize = (sticker.fontSize / density / fontScale).sp,
        lineHeight = (sticker.fontSize / density / fontScale).sp,
    )
