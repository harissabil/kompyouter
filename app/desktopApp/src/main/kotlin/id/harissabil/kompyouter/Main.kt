package id.harissabil.kompyouter

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import org.jetbrains.skia.Image
import java.awt.Point
import java.awt.Toolkit
import java.awt.image.BufferedImage

private val blankCursor =
    Toolkit.getDefaultToolkit().createCustomCursor(
        BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB),
        Point(0, 0),
        "blank",
    )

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
            Box(Modifier.pointerHoverIcon(PointerIcon(blankCursor), overrideDescendants = true)) {
                App(rotateInPortrait = false, onStart = {})
            }
        }
    }
}
