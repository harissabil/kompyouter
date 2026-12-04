package id.harissabil.kompyouter.progress

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.browser.localStorage

private const val KEY = "kompyouter.save"

@Composable
actual fun rememberSaveStore(): SaveStore =
    remember {
        object : SaveStore {
            override fun read(): String? = localStorage.getItem(KEY)

            override fun write(text: String) {
                localStorage.setItem(KEY, text)
            }
        }
    }
