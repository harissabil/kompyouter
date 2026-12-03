package id.harissabil.kompyouter.core.progress

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

object SaveCodec {
    const val VERSION = 1

    private val json =
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

    fun encode(save: SaveData): String = json.encodeToString(SaveData.serializer(), save)

    fun decode(text: String?): SaveData {
        if (text.isNullOrBlank()) return SaveData()
        val decoded =
            try {
                json.decodeFromString(SaveData.serializer(), text)
            } catch (broken: SerializationException) {
                return SaveData()
            } catch (broken: IllegalArgumentException) {
                return SaveData()
            }
        return if (decoded.version == VERSION) decoded.caughtUp() else SaveData()
    }
}
