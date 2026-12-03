package id.harissabil.kompyouter.input

import androidx.compose.runtime.State
import androidx.compose.runtime.staticCompositionLocalOf

class FullscreenSwitch(
    private val state: State<Boolean>,
    private val change: (Boolean) -> Unit,
) {
    val on: Boolean
        get() = state.value

    fun set(on: Boolean) = change(on)
}

val LocalFullscreen = staticCompositionLocalOf<FullscreenSwitch?> { null }
