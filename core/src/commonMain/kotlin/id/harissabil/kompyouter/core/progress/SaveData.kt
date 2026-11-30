package id.harissabil.kompyouter.core.progress

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.MicrogameId
import kotlinx.serialization.Serializable

private const val BEST_RUNS_KEPT = 3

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

    fun recordDistrictRun(
        district: District,
        cleared: Int,
    ): SaveData {
        if (cleared == 0) return this
        val progress = districts[district] ?: DistrictProgress()
        val bestRuns = (progress.bestRuns + cleared).sortedDescending().take(BEST_RUNS_KEPT)
        return copy(districts = districts + (district to progress.copy(bestRuns = bestRuns)))
    }

    fun cleared(district: District): Boolean = districts[district]?.cleared == true
}

@Serializable
data class DistrictProgress(
    val cleared: Boolean = false,
    val bestRuns: List<Int> = emptyList(),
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
