package id.harissabil.kompyouter.input

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.browser.document
import org.w3c.dom.events.Event

@Composable
actual fun OnFullscreenExit(onExit: () -> Unit) {
    val latestOnExit by rememberUpdatedState(onExit)
    DisposableEffect(Unit) {
        val listener: (Event) -> Unit = { if (document.fullscreenElement == null) latestOnExit() }
        document.addEventListener("fullscreenchange", listener)
        onDispose { document.removeEventListener("fullscreenchange", listener) }
    }
}
