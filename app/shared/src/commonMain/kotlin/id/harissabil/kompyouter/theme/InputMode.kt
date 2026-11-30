package id.harissabil.kompyouter.theme

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput

@Stable
class InputMode {
    var keyboard by mutableStateOf(false)
        private set

    fun usedKeyboard() {
        keyboard = true
    }

    fun usedPointer() {
        keyboard = false
    }
}

val LocalInputMode = staticCompositionLocalOf { InputMode() }

fun Modifier.tracksInputMode(mode: InputMode): Modifier =
    onPreviewKeyEvent { event ->
        if (event.key != Key.Back) mode.usedKeyboard()
        false
    }.pointerInput(mode) {
        awaitPointerEventScope {
            while (true) {
                awaitPointerEvent(PointerEventPass.Initial)
                mode.usedPointer()
            }
        }
    }
