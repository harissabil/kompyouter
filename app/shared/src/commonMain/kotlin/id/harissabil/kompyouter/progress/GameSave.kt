package id.harissabil.kompyouter.progress

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import id.harissabil.kompyouter.core.progress.SaveCodec
import id.harissabil.kompyouter.core.progress.SaveData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface SaveStore {
    fun read(): String?

    fun write(text: String)
}

@Composable
expect fun rememberSaveStore(): SaveStore

class MemorySaveStore : SaveStore {
    private var text: String? = null

    override fun read(): String? = text

    override fun write(text: String) {
        this.text = text
    }
}

class GameSave(
    private val store: SaveStore,
) {
    private val mutableData = MutableStateFlow(SaveCodec.decode(store.read()))
    val data: StateFlow<SaveData> = mutableData.asStateFlow()

    fun update(change: (SaveData) -> SaveData) {
        mutableData.update(change)
        store.write(SaveCodec.encode(mutableData.value))
    }
}

val LocalGameSave = staticCompositionLocalOf<GameSave> { error("GameSave is provided by App") }
