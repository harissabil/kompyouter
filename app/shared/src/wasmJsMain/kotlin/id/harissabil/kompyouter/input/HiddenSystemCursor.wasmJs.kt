package id.harissabil.kompyouter.input

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import kotlinx.browser.document

@Composable
actual fun Modifier.hiddenSystemCursor(): Modifier {
    DisposableEffect(Unit) {
        document.body?.style?.cursor = "none"
        onDispose { document.body?.style?.cursor = "" }
    }
    return this
}
