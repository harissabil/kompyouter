package id.harissabil.kompyouter.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis

@Composable
fun rememberSceneMillis(): State<Long> {
    val millis = remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        val origin = withFrameMillis { it }
        while (true) withFrameMillis { millis.longValue = it - origin }
    }
    return millis
}
