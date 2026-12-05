package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.BitFlipPlay
import id.harissabil.kompyouter.core.microgames.MicrogamePlay
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.core.party.Party
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

const val DAILY_GAMES = 5
private const val RESULT_HOLD_MILLIS = 1_500L

data class DailyState(
    val game: Int,
    val play: MicrogamePlay<*>,
    val playMillis: Long,
    val results: List<Outcome>,
    val score: Int,
    val resultMillis: Long,
) {
    val outcome: Outcome?
        get() = Microgames.outcome(play)

    val hud: DailyHud
        get() =
            DailyHud(
                pips =
                    List(DAILY_GAMES) { index ->
                        when {
                            index < results.size -> if (results[index] == Outcome.Won) Pip.Won else Pip.Lost
                            index == game -> Pip.Current
                            else -> Pip.Waiting
                        }
                    },
                score = score,
            )
}

class DailyHolder(
    private val seed: Long,
) : ViewModel() {
    private var lastFrameMillis: Long? = null
    private val mutableState = MutableStateFlow(fresh(game = 0, results = emptyList(), score = 0))
    val state: StateFlow<DailyState> = mutableState.asStateFlow()

    private fun fresh(
        game: Int,
        results: List<Outcome>,
        score: Int,
    ) = DailyState(
        game = game,
        play = Microgames.start(MicrogameId.BitFlip, seed * DAILY_GAMES + game, Tempo.Slowest, Level.One),
        playMillis = 0,
        results = results,
        score = score,
        resultMillis = 0,
    )

    fun onFramesStart() {
        lastFrameMillis = null
    }

    fun onFrame(frameMillis: Long) {
        val elapsed = frameMillis - (lastFrameMillis ?: frameMillis)
        lastFrameMillis = frameMillis
        mutableState.update { state ->
            val outcome = state.outcome
            when {
                outcome == null -> {
                    val playMillis = state.playMillis + elapsed
                    val play = Microgames.tick(state.play, playMillis)
                    val ended = Microgames.outcome(play)
                    val points =
                        ended?.let { Party.score(it, play.durationMillis - play.elapsedMillis, play.durationMillis) }
                            ?: 0
                    state.copy(play = play, playMillis = playMillis, score = state.score + points)
                }

                state.resultMillis + elapsed < RESULT_HOLD_MILLIS -> {
                    state.copy(resultMillis = state.resultMillis + elapsed)
                }

                else -> {
                    val results = state.results + outcome
                    if (results.size == DAILY_GAMES) {
                        fresh(game = 0, results = emptyList(), score = 0)
                    } else {
                        fresh(game = state.game + 1, results = results, score = state.score)
                    }
                }
            }
        }
    }

    fun onTap(at: Offset) {
        mutableState.update { state ->
            val play = state.play
            if (state.outcome != null || play !is BitFlipPlay) return@update state
            val gesture: Gesture = dailyBitFlipTap(play.round, at) ?: return@update state
            val handled = Microgames.handle(play, gesture)
            val points =
                Microgames.outcome(handled)?.let {
                    Party.score(it, handled.durationMillis - handled.elapsedMillis, handled.durationMillis)
                } ?: 0
            state.copy(play = handled, score = state.score + points)
        }
    }
}
