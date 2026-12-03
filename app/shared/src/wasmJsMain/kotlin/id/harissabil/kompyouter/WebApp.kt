package id.harissabil.kompyouter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import id.harissabil.kompyouter.core.game.StartPoint
import id.harissabil.kompyouter.input.FullscreenSwitch
import id.harissabil.kompyouter.input.LocalFullscreen
import kompyouter.app.shared.generated.resources.Res
import kompyouter.app.shared.generated.resources.baloo_2
import kompyouter.app.shared.generated.resources.lilita_one
import kompyouter.app.shared.generated.resources.vt323
import kotlinx.browser.document
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.preloadFont
import org.w3c.dom.events.Event

@OptIn(ExperimentalResourceApi::class)
@Composable
fun WebApp(start: StartPoint?) {
    val fonts = listOf(preloadFont(Res.font.lilita_one), preloadFont(Res.font.baloo_2), preloadFont(Res.font.vt323))
    val fullscreenOn = remember { mutableStateOf(document.fullscreenElement != null) }
    DisposableEffect(Unit) {
        val listener: (Event) -> Unit = { fullscreenOn.value = document.fullscreenElement != null }
        document.addEventListener("fullscreenchange", listener)
        onDispose { document.removeEventListener("fullscreenchange", listener) }
    }
    val fullscreen =
        remember { FullscreenSwitch(fullscreenOn) { on -> if (on) enterFullscreen() else leaveFullscreen() } }
    if (fonts.all { it.value != null }) {
        CompositionLocalProvider(LocalFullscreen provides fullscreen) {
            App(rotateInPortrait = true, onStart = ::enterFullscreen, start = start)
        }
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun leaveFullscreen() {
    if (document.fullscreenElement != null) document.exitFullscreen()
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun enterFullscreen() {
    document.documentElement?.requestFullscreen()?.catch { null }
}
