package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import id.harissabil.kompyouter.core.daily.DailyBoot
import id.harissabil.kompyouter.core.daily.DailyPlan
import id.harissabil.kompyouter.core.daily.DailyResult
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.microgames.BitFlipPlay
import id.harissabil.kompyouter.core.microgames.MicrogamePlay
import id.harissabil.kompyouter.core.microgames.Microgames
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val RESULT_HOLD_MILLIS = 1_500L

data class DailyState(
    val plan: DailyPlan,
    val game: Int,
    val play: MicrogamePlay<*>,
    val playMillis: Long,
    val results: List<DailyResult>,
    val resultMillis: Long,
    val finished: Boolean,
) {
    val outcome: Outcome?
        get() = Microgames.outcome(play)

    val score: Int
        get() {
            val done = plan.games.zip(results).sumOf { (game, result) -> DailyBoot.score(result, game) }
            val current =
                outcome?.takeIf { !finished }?.let {
                    DailyBoot.score(DailyResult(it, play.durationMillis - play.elapsedMillis), plan.games[game])
                }
            return done + (current ?: 0)
        }

    val hud: DailyHud
        get() =
            DailyHud(
                pips =
                    List(DailyBoot.GAMES) { index ->
                        when {
                            index < results.size -> if (results[index].outcome == Outcome.Won) Pip.Won else Pip.Lost
                            index == game && !finished -> Pip.Current
                            else -> Pip.Waiting
                        }
                    },
                score = score,
            )
}

class DailyHolder(
    private val plan: DailyPlan,
    private val onFinished: (List<DailyResult>) -> Unit,
) : ViewModel() {
    private var lastFrameMillis: Long? = null
    private val mutableState = MutableStateFlow(fresh(game = 0, results = emptyList()))
    val state: StateFlow<DailyState> = mutableState.asStateFlow()

    private fun fresh(
        game: Int,
        results: List<DailyResult>,
    ): DailyState {
        val planned = plan.games[game]
        return DailyState(
            plan = plan,
            game = game,
            play = Microgames.start(planned.id, planned.seed, planned.tempo, planned.level),
            playMillis = 0,
            results = results,
            resultMillis = 0,
            finished = false,
        )
    }

    fun onFramesStart() {
        lastFrameMillis = null
    }

    fun onFrame(frameMillis: Long) {
        val elapsed = frameMillis - (lastFrameMillis ?: frameMillis)
        lastFrameMillis = frameMillis
        var finished: List<DailyResult>? = null
        mutableState.update { state ->
            val outcome = state.outcome
            when {
                state.finished -> {
                    state
                }

                outcome == null -> {
                    val playMillis = state.playMillis + elapsed
                    state.copy(play = Microgames.tick(state.play, playMillis), playMillis = playMillis)
                }

                state.resultMillis + elapsed < RESULT_HOLD_MILLIS -> {
                    state.copy(resultMillis = state.resultMillis + elapsed)
                }

                else -> {
                    val results =
                        state.results + DailyResult(outcome, state.play.durationMillis - state.play.elapsedMillis)
                    if (results.size == DailyBoot.GAMES) {
                        finished = results
                        state.copy(results = results, finished = true)
                    } else {
                        fresh(game = state.game + 1, results = results)
                    }
                }
            }
        }
        finished?.let(onFinished)
    }

    fun onTap(at: Offset) {
        mutableState.update { state ->
            val play = state.play
            if (state.finished || state.outcome != null || play !is BitFlipPlay) return@update state
            val gesture = dailyBitFlipTap(play.round, at) ?: return@update state
            state.copy(play = Microgames.handle(play, gesture))
        }
    }

    fun onPractice() {
        mutableState.update { fresh(game = 0, results = emptyList()) }
    }
}
