package id.harissabil.kompyouter.core.progress

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.MicrogameId
import kotlinx.serialization.Serializable

@Serializable
data class SaveData(
    val version: Int = SaveCodec.VERSION,
    val districts: Map<District, DistrictProgress> = emptyMap(),
    val kompydex: Set<Int> = emptySet(),
    val highScores: Map<MicrogameId, Int> = emptyMap(),
    val settings: Settings = Settings(),
) {
    fun recordRun(
        microgame: MicrogameId,
        cleared: Int,
    ): SaveData = copy(highScores = highScores + (microgame to maxOf(cleared, highScores[microgame] ?: 0)))
}

@Serializable
data class DistrictProgress(
    val cleared: Boolean = false,
    val bestRun: Int = 0,
)

@Serializable
data class Settings(
    val musicVolume: Float = 0.8f,
    val effectsVolume: Float = 1f,
    val vibration: Boolean = true,
    val reduceMotion: Boolean = false,
    val textSize: TextSize = TextSize.Normal,
)

enum class TextSize { Normal, Large }
