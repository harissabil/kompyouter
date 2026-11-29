package id.harissabil.kompyouter

import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import org.jetbrains.skia.Image

fun main() {
    val icon = ClassLoader.getSystemResourceAsStream("icon.png").use { it.readBytes() }
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Kompyouter",
            icon = BitmapPainter(Image.makeFromEncoded(icon).toComposeImageBitmap()),
            state = rememberWindowState(width = 1280.dp, height = 720.dp),
        ) {
            App()
        }
    }
}
