package id.harissabil.kompyouter.progress

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

private const val PREFERENCES = "kompyouter"
private const val KEY = "save"

@Composable
actual fun rememberSaveStore(): SaveStore {
    val context = LocalContext.current.applicationContext
    return remember(context) {
        val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        object : SaveStore {
            override fun read(): String? = preferences.getString(KEY, null)

            override fun write(text: String) {
                preferences.edit().putString(KEY, text).apply()
            }
        }
    }
}
