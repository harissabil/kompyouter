package id.harissabil.kompyouter.scenes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkRect

@Composable
fun RotateDeviceScene(modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    StageBox(modifier) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Palette.Ink)
            val unit = size.width / 10f
            val phone = Offset(size.width / 2, size.height * 0.42f)
            rotate(-90f, phone) {
                inkRect(
                    phone.x - unit * 1.6f,
                    phone.y - unit * 2.8f,
                    unit * 3.2f,
                    unit * 5.6f,
                    Palette.PaxBlue,
                    Ink.HEAVY,
                    unit * 0.5f,
                )
                inkRect(
                    phone.x - unit * 1.2f,
                    phone.y - unit * 2.2f,
                    unit * 2.4f,
                    unit * 4.2f,
                    Palette.DocksSky,
                    Ink.BOLD,
                    unit * 0.2f,
                )
                inkCircle(phone.x, phone.y + unit * 2.5f, unit * 0.15f, Palette.Cream, Ink.THIN)
            }
            drawSticker(
                measurer = measurer,
                text = Labels.System.ROTATE_DEVICE,
                sticker =
                    Sticker(
                        type.body,
                        unit * 0.62f,
                        Palette.Cream,
                        outline = unit * 0.16f,
                        shadow = unit * 0.06f,
                        weight = FontWeight.ExtraBold,
                    ),
                center = Offset(size.width / 2, size.height * 0.72f),
            )
        }
    }
}
