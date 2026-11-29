package id.harissabil.kompyouter

import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import org.jetbrains.skia.Image

fun main() {
    val icon = ClassLoader.getSystemResourceAsStream("icon.png").use { it.readBytes() }
    application {
        val windowState = rememberWindowState(width = 1280.dp, height = 720.dp)
        Window(
            onCloseRequest = ::exitApplication,
            title = "Kompyouter",
            icon = BitmapPainter(Image.makeFromEncoded(icon).toComposeImageBitmap()),
            state = windowState,
            onKeyEvent = { event ->
                val fullscreen = windowState.placement == WindowPlacement.Fullscreen
                when {
                    event.type != KeyEventType.KeyDown -> {
                        false
                    }

                    event.key == Key.F11 -> {
                        windowState.placement = if (fullscreen) WindowPlacement.Floating else WindowPlacement.Fullscreen
                        true
                    }

                    event.key == Key.Escape && fullscreen -> {
                        windowState.placement = WindowPlacement.Floating
                        true
                    }

                    else -> {
                        false
                    }
                }
            },
        ) {
            App(rotateInPortrait = false)
        }
    }
}
