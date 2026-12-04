package id.harissabil.kompyouter.input

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable

@Composable
actual fun BackPress(onBack: () -> Unit) = BackHandler(onBack = onBack)
