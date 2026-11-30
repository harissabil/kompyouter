package id.harissabil.kompyouter.input

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type

@Composable
fun Modifier.backKey(onBack: () -> Unit): Modifier {
    BackPress(onBack)
    return onKeyEvent { event ->
        val escape = event.key == Key.Escape
        if (escape && event.type == KeyEventType.KeyDown) onBack()
        escape
    }
}
