package id.harissabil.kompyouter.daily

import androidx.lifecycle.ViewModel
import id.harissabil.kompyouter.core.daily.DailyBoot
import id.harissabil.kompyouter.core.daily.DailyPlan
import id.harissabil.kompyouter.core.daily.DailyResult
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.lang.Bug
import id.harissabil.kompyouter.core.microgames.FindTheBugPlay
import id.harissabil.kompyouter.core.microgames.MicrogamePlay
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.core.microgames.library.FindTheBug
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val RESULT_HOLD_MILLIS = 1_000L
private const val BETWEEN_MILLIS = 1_500L
private const val HINT_MILLIS = 2_500L
private const val HINT_FADE_MILLIS = 300L

sealed interface DailyPhase {
    data object Playing : DailyPhase

    data class Result(
        val result: DailyResult,
        val millis: Long,
    ) : DailyPhase

    data class Between(
        val millis: Long,
    ) : DailyPhase

    data object Finished : DailyPhase
}

data class DailyState(
    val plan: DailyPlan,
    val play: MicrogamePlay<*>,
    val playMillis: Long,
    val results: List<DailyResult>,
    val phase: DailyPhase,
    val firstTouchMillis: Long? = null,
) {
    val hintAlpha: Float
        get() {
            val fadeFrom = minOf(firstTouchMillis ?: HINT_MILLIS, HINT_MILLIS)
            return 1f - ((playMillis - fadeFrom).toFloat() / HINT_FADE_MILLIS).coerceIn(0f, 1f)
        }

    val outcome: Outcome?
        get() = Microgames.outcome(play)

    private val shown: List<DailyResult>
        get() = results + listOfNotNull((phase as? DailyPhase.Result)?.result)

    val score: Int
        get() = plan.games.zip(shown).sumOf { (game, result) -> DailyBoot.score(result, game, plan.difficulty) }

    val pause: DailyBreak?
        get() =
            (phase as? DailyPhase.Between)?.let { between ->
                DailyBreak(
                    done = results.size,
                    last = results.last().outcome,
                    lastDistrict = plan.games[results.size - 1].district,
                    next = plan.games[results.size].district,
                    faster = plan.games[results.size].tempo != plan.games[results.size - 1].tempo,
                    beatMillis = between.millis,
                )
            }

    val hud: DailyHud
        get() =
            DailyHud(
                pips =
                    List(plan.games.size) { index ->
                        when {
                            index < shown.size -> if (shown[index].outcome == Outcome.Won) Pip.Won else Pip.Lost
                            index == results.size && phase != DailyPhase.Finished -> Pip.Current
                            else -> Pip.Waiting
                        }
                    },
                districts = plan.games.map { it.district },
                score = score,
            )
}

class DailyHolder(
    private val plan: DailyPlan,
    private val bug: Bug?,
    private val onFinished: (List<DailyResult>) -> Unit,
) : ViewModel() {
    private var lastFrameMillis: Long? = null
    private val mutableState = MutableStateFlow(fresh(emptyList()))
    val state: StateFlow<DailyState> = mutableState.asStateFlow()

    private fun fresh(results: List<DailyResult>): DailyState {
        val planned = plan.games[results.size]
        return DailyState(
            plan = plan,
            play =
                bug?.let { FindTheBugPlay(FindTheBug.round(it, planned.tempo)) }
                    ?: portraitStart(Microgames.start(planned.id, planned.seed, planned.tempo, planned.level)),
            playMillis = 0,
            results = results,
            phase = DailyPhase.Playing,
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
            when (val phase = state.phase) {
                DailyPhase.Finished -> {
                    state
                }

                DailyPhase.Playing -> {
                    val outcome = state.outcome
                    if (outcome == null) {
                        val playMillis = state.playMillis + elapsed
                        state.copy(play = Microgames.tick(state.play, playMillis), playMillis = playMillis)
                    } else {
                        val result = DailyResult(outcome, state.play.durationMillis - state.play.elapsedMillis)
                        state.copy(phase = DailyPhase.Result(result, 0))
                    }
                }

                is DailyPhase.Result -> {
                    val results = state.results + phase.result
                    when {
                        phase.millis + elapsed < RESULT_HOLD_MILLIS -> {
                            state.copy(phase = phase.copy(millis = phase.millis + elapsed))
                        }

                        results.size == plan.games.size -> {
                            finished = results
                            state.copy(results = results, phase = DailyPhase.Finished)
                        }

                        else -> {
                            state.copy(results = results, phase = DailyPhase.Between(0))
                        }
                    }
                }

                is DailyPhase.Between -> {
                    if (phase.millis + elapsed < BETWEEN_MILLIS) {
                        state.copy(phase = DailyPhase.Between(phase.millis + elapsed))
                    } else {
                        fresh(state.results)
                    }
                }
            }
        }
        finished?.let(onFinished)
    }

    fun onGesture(gesture: Gesture) {
        mutableState.update { state ->
            val play = state.play
            if (state.phase != DailyPhase.Playing) return@update state
            val twist = plan.games[state.results.size].twist
            val touched = state.copy(firstTouchMillis = state.firstTouchMillis ?: state.playMillis)
            val mapped = dailyInput(play, untwisted(twist, gesture)) ?: return@update touched
            touched.copy(play = Microgames.handle(play, mapped))
        }
    }

    fun onPractice() {
        mutableState.update { fresh(emptyList()) }
    }
}
