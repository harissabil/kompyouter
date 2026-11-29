package id.harissabil.kompyouter.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.browser.window

@Composable
actual fun rememberPlatformReduceMotion(): Boolean =
    remember {
        window.matchMedia("(prefers-reduced-motion: reduce)").matches
    }
