package id.harissabil.kompyouter

import androidx.compose.runtime.Composable
import kompyouter.app.shared.generated.resources.Res
import kompyouter.app.shared.generated.resources.baloo_2
import kompyouter.app.shared.generated.resources.lilita_one
import kompyouter.app.shared.generated.resources.vt323
import kotlinx.browser.document
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.preloadFont

@OptIn(ExperimentalResourceApi::class)
@Composable
fun WebApp() {
    val fonts = listOf(preloadFont(Res.font.lilita_one), preloadFont(Res.font.baloo_2), preloadFont(Res.font.vt323))
    if (fonts.all { it.value != null }) {
        App(rotateInPortrait = true, onStart = ::enterFullscreen)
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun enterFullscreen() {
    document.documentElement?.requestFullscreen()?.catch { null }
}
