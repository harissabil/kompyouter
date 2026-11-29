package id.harissabil.kompyouter.scenes

import androidx.lifecycle.ViewModel
import id.harissabil.kompyouter.core.game.Beat
import id.harissabil.kompyouter.core.game.Run
import id.harissabil.kompyouter.core.game.Stage
import id.harissabil.kompyouter.core.game.Swipe
import id.harissabil.kompyouter.core.microgames.network.PacketRush
import id.harissabil.kompyouter.core.microgames.network.PacketRushRound
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

enum class Overlay { None, Paused, ConfirmQuit }

data class StageState(
    val run: Run<PacketRushRound>,
    val nowMillis: Long,
    val overlay: Overlay,
    val previousBeat: Beat<PacketRushRound>?,
)

class StageHolder(
    private val seeds: Random,
) : ViewModel() {
    private val stage = Stage(PacketRush)
    private var lastFrameMillis: Long? = null
    private val mutableState =
        MutableStateFlow(StageState(stage.start(seeds.nextLong(), nowMillis = 0), 0, Overlay.None, previousBeat = null))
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

    fun onSwipe(swipe: Swipe) {
        mutableState.update {
            when (it.overlay) {
                Overlay.None -> it.copy(run = stage.handle(it.run, swipe))
                Overlay.Paused, Overlay.ConfirmQuit -> it
            }
        }
    }

    fun onTap() {
        mutableState.update {
            val gameOver = it.run.beat is Beat.GameOver
            if (gameOver && it.overlay == Overlay.None) restarted(it) else it
        }
    }

    fun onPause() {
        mutableState.update { if (it.overlay == Overlay.None) it.copy(overlay = Overlay.Paused) else it }
    }

    fun onBack() {
        mutableState.update {
            val overlay =
                when (it.overlay) {
                    Overlay.None -> Overlay.Paused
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
        mutableState.update(::restarted)
    }

    fun onAskQuit() {
        mutableState.update { it.copy(overlay = Overlay.ConfirmQuit) }
    }

    fun onQuit() {
        mutableState.update(::restarted)
    }

    private fun restarted(state: StageState) =
        state.copy(run = stage.start(seeds.nextLong(), state.nowMillis), overlay = Overlay.None, previousBeat = null)
}
