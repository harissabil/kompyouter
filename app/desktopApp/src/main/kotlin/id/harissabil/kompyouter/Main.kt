package id.harissabil.kompyouter

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import id.harissabil.kompyouter.core.game.StartPoints
import id.harissabil.kompyouter.input.FullscreenSwitch
import id.harissabil.kompyouter.input.LocalFullscreen
import org.jetbrains.skia.Image

fun main() {
    val start = if (DEV_OPTIONS) System.getProperty("kompyouter.start")?.let(StartPoints::parse) else null
    val icon = ClassLoader.getSystemResourceAsStream("icon.png").use { it.readBytes() }
    application {
        val windowState = rememberWindowState(width = 1280.dp, height = 720.dp)
        Window(
            onCloseRequest = ::exitApplication,
            title = "Kompyouter",
            icon = BitmapPainter(Image.makeFromEncoded(icon).toComposeImageBitmap()),
            state = windowState,
            onKeyEvent = { event ->
                val toggleFullscreen = event.key == Key.F11 || (event.key == Key.Enter && event.isAltPressed)
                if (toggleFullscreen && event.type == KeyEventType.KeyDown) {
                    windowState.placement =
                        if (windowState.placement == WindowPlacement.Fullscreen) {
                            WindowPlacement.Floating
                        } else {
                            WindowPlacement.Fullscreen
                        }
                }
                toggleFullscreen
            },
        ) {
            val fullscreen =
                remember(windowState) {
                    FullscreenSwitch(derivedStateOf { windowState.placement == WindowPlacement.Fullscreen }) { on ->
                        windowState.placement = if (on) WindowPlacement.Fullscreen else WindowPlacement.Floating
                    }
                }
            CompositionLocalProvider(LocalFullscreen provides fullscreen) {
                App(rotateInPortrait = false, onStart = {}, start = start)
            }
        }
    }
}
