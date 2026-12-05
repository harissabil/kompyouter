package id.harissabil.kompyouter

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import id.harissabil.kompyouter.core.game.StartPoints

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val start = if (DEV_OPTIONS) startFromUrl()?.let(StartPoints::parse) else null
    if (dailyMode()) {
        ComposeViewport("compose") { WebDailyApp() }
    } else {
        ComposeViewport { WebApp(start) }
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun dailyMode(): Boolean = js("window.kompyouterDaily === true")

@OptIn(ExperimentalWasmJsInterop::class)
private fun startFromUrl(): String? = js("new URLSearchParams(window.location.search).get('start')")
