package id.harissabil.kompyouter.core.story

data class CutsceneState(
    val panel: Int,
    val line: Int,
    val lineStartedAtMillis: Long,
    val lineFinished: Boolean,
    val panelStartedAtMillis: Long,
)

sealed interface CutsceneStep {
    data class Showing(
        val state: CutsceneState,
    ) : CutsceneStep

    data object Done : CutsceneStep
}

object CutscenePlayer {
    const val CHARACTERS_PER_SECOND = 40

    fun start(nowMillis: Long): CutsceneState =
        CutsceneState(0, 0, nowMillis, lineFinished = false, panelStartedAtMillis = nowMillis)

    fun typed(
        panels: List<Panel>,
        state: CutsceneState,
        nowMillis: Long,
    ): Int {
        val text = panels[state.panel].lines.getOrNull(state.line)?.text ?: return 0
        if (state.lineFinished) return text.length
        val elapsed = (nowMillis - state.lineStartedAtMillis).coerceAtLeast(0)
        return minOf(text.length, (elapsed * CHARACTERS_PER_SECOND / 1000).toInt())
    }

    fun tap(
        panels: List<Panel>,
        state: CutsceneState,
        nowMillis: Long,
    ): CutsceneStep {
        val lines = panels[state.panel].lines
        val current = lines.getOrNull(state.line)
        return when {
            current != null && typed(panels, state, nowMillis) < current.text.length -> {
                CutsceneStep.Showing(state.copy(lineFinished = true))
            }

            state.line < lines.lastIndex -> {
                CutsceneStep.Showing(
                    state.copy(line = state.line + 1, lineStartedAtMillis = nowMillis, lineFinished = false),
                )
            }

            state.panel < panels.lastIndex -> {
                CutsceneStep.Showing(
                    CutsceneState(
                        state.panel + 1,
                        0,
                        nowMillis,
                        lineFinished = false,
                        panelStartedAtMillis = nowMillis,
                    ),
                )
            }

            else -> {
                CutsceneStep.Done
            }
        }
    }
}
