package id.harissabil.kompyouter.scenes

import androidx.lifecycle.ViewModel
import id.harissabil.kompyouter.core.game.Beat
import id.harissabil.kompyouter.core.game.Checkpoint
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Lineup
import id.harissabil.kompyouter.core.game.Run
import id.harissabil.kompyouter.core.game.RunMode
import id.harissabil.kompyouter.core.game.Stage
import id.harissabil.kompyouter.core.microgames.MicrogamePlay
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.microgames.EffectTap
import id.harissabil.kompyouter.microgames.effectTap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

enum class Overlay { None, Paused, ConfirmQuit }

typealias DistrictRun = Run<MicrogamePlay<*>>

data class StageState(
    val run: DistrictRun,
    val nowMillis: Long,
    val overlay: Overlay,
    val previousBeat: Beat<MicrogamePlay<*>>?,
)

class StageHolder(
    lineup: Lineup,
    private val mode: RunMode,
    private val checkpoint: Checkpoint?,
    private val seeds: Random,
) : ViewModel() {
    private val stage = Stage(lineup, Microgames)
    private var lastFrameMillis: Long? = null
    private val mutableState =
        MutableStateFlow(
            StageState(fresh(nowMillis = 0), 0, Overlay.None, previousBeat = null),
        )
    val state: StateFlow<StageState> = mutableState.asStateFlow()

    fun onFramesStart() {
        lastFrameMillis = null
    }

    fun onFrame(frameMillis: Long) {
        val elapsed = frameMillis - (lastFrameMillis ?: frameMillis)
        lastFrameMillis = frameMillis
        mutableState.update {
            when (it.overlay) {
                Overlay.None -> {
                    val now = it.nowMillis + elapsed
                    val run = stage.tick(it.run, now)
                    val previous = if (run.beat::class == it.run.beat::class) it.previousBeat else it.run.beat
                    it.copy(run = run, nowMillis = now, previousBeat = previous)
                }

                Overlay.Paused, Overlay.ConfirmQuit -> {
                    it
                }
            }
        }
    }

    fun onGesture(gesture: Gesture) {
        mutableState.update {
            when (it.overlay) {
                Overlay.None -> {
                    val playing = it.run.beat as? Beat.Play
                    when (val tap = playing?.let { beat -> effectTap(beat.effect, beat.id, gesture) }) {
                        null -> it.copy(run = stage.handle(it.run, gesture))
                        is EffectTap.Pass -> it.copy(run = stage.handle(it.run, tap.gesture))
                        EffectTap.Laugh -> it
                    }
                }

                Overlay.Paused, Overlay.ConfirmQuit -> {
                    it
                }
            }
        }
    }

    fun onPause() {
        mutableState.update {
            val playing = it.overlay == Overlay.None && !it.run.ended
            if (playing) it.copy(overlay = Overlay.Paused) else it
        }
    }

    fun onBack() {
        mutableState.update {
            val overlay =
                when (it.overlay) {
                    Overlay.None -> if (it.run.ended) Overlay.None else Overlay.Paused
                    Overlay.Paused -> Overlay.None
                    Overlay.ConfirmQuit -> Overlay.Paused
                }
            it.copy(overlay = overlay)
        }
    }

    fun onResume() {
        mutableState.update { it.copy(overlay = Overlay.None) }
    }

    fun onRestart() {
        mutableState.update {
            it.copy(
                run = fresh(it.nowMillis),
                overlay = Overlay.None,
                previousBeat = null,
            )
        }
    }

    private fun fresh(nowMillis: Long): DistrictRun =
        checkpoint?.let { stage.startAt(seeds.nextLong(), it, nowMillis) }
            ?: stage.start(seeds.nextLong(), mode, nowMillis)

    fun onAskQuit() {
        mutableState.update { it.copy(overlay = Overlay.ConfirmQuit) }
    }
}
