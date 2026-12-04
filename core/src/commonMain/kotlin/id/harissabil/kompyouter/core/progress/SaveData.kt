package id.harissabil.kompyouter.core.progress

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.RunMode
import id.harissabil.kompyouter.core.kompydex.Unlocks
import kotlinx.serialization.Serializable

private const val BEST_RUNS_KEPT = 3

@Serializable
data class SaveData(
    val version: Int = SaveCodec.VERSION,
    val districts: Map<District, DistrictProgress> = emptyMap(),
    val kompydex: Set<Int> = emptySet(),
    val highScores: Map<MicrogameId, Int> = emptyMap(),
    val metGames: Set<MicrogameId> = emptySet(),
    val clears: Map<MicrogameId, Int> = emptyMap(),
    val hostsMet: Set<District> = emptySet(),
    val storyStarted: Boolean = false,
    val prologueDone: Boolean = false,
    val tutorialDone: Boolean = false,
    val openedCards: Set<Int> = emptySet(),
    val partyPlayerId: String = "",
    val partyName: String = "",
    val kernelReached: Boolean = false,
    val kernelCleared: Boolean = false,
    val remixBest: Int = 0,
    val remixBestScore: Int = 0,
    val remixIntroSeen: Boolean = false,
    val settings: Settings = Settings(),
) {
    fun recordRunEnd(
        district: District,
        mode: RunMode,
        cleared: Int,
        wins: List<MicrogameId>,
        played: List<MicrogameId>,
        stageCleared: Boolean,
        score: Int = 0,
    ): SaveData {
        val counted = wins.fold(clears) { counts, id -> counts + (id to (counts[id] ?: 0) + 1) }
        val scored =
            when (mode) {
                RunMode.Story -> {
                    this
                }

                RunMode.Endless -> {
                    recordDistrictRun(district, cleared)
                }

                is RunMode.Arcade -> {
                    copy(
                        highScores =
                            highScores + (mode.game to maxOf(cleared, highScores[mode.game] ?: 0)),
                    )
                }

                RunMode.Remix -> {
                    copy(
                        remixBest = maxOf(cleared, remixBest),
                        remixBestScore = maxOf(score, remixBestScore),
                    )
                }
            }
        val recorded = scored.copy(clears = counted, metGames = metGames + played)
        val progress = recorded.districts[district] ?: DistrictProgress()
        val marked =
            if (stageCleared) {
                recorded.copy(
                    districts = recorded.districts + (district to progress.copy(cleared = true)),
                )
            } else {
                recorded
            }
        return marked.withUnlocks()
    }

    fun startStory(): SaveData = copy(storyStarted = true)

    fun erased(): SaveData = SaveData(settings = settings, partyPlayerId = partyPlayerId, partyName = partyName)

    fun seeRemixIntro(): SaveData = copy(remixIntroSeen = true)

    fun finishPrologue(): SaveData = copy(prologueDone = true).withUnlocks()

    fun finishTutorial(): SaveData = copy(prologueDone = true, tutorialDone = true).withUnlocks()

    internal fun caughtUp(): SaveData = if (hostsMet.isNotEmpty() && !tutorialDone) finishTutorial() else this

    fun partyIdentity(
        playerId: String,
        name: String,
    ): SaveData = copy(partyPlayerId = playerId, partyName = name)

    fun openCard(number: Int): SaveData = copy(openedCards = openedCards + number)

    val newCards: Set<Int>
        get() = kompydex - openedCards

    fun reachKernel(): SaveData = copy(kernelReached = true).withUnlocks()

    fun clearKernel(): SaveData = copy(kernelReached = true, kernelCleared = true).withUnlocks()

    fun meetHost(district: District): SaveData = copy(hostsMet = hostsMet + district).withUnlocks()

    private fun withUnlocks(): SaveData = copy(kompydex = kompydex + Unlocks.earned(this))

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
)
