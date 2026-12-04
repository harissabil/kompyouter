package id.harissabil.kompyouter.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import id.harissabil.kompyouter.progress.LocalGameSave

@Composable
expect fun rememberPlatformReduceMotion(): Boolean

@Composable
fun rememberReduceMotion(): Boolean {
    val settings by LocalGameSave.current.data.collectAsState()
    return rememberPlatformReduceMotion() || settings.settings.reduceMotion
}
