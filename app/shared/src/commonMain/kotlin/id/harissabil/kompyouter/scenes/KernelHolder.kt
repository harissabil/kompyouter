package id.harissabil.kompyouter.scenes

import androidx.lifecycle.ViewModel
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.KernelBeat
import id.harissabil.kompyouter.core.game.KernelPanic
import id.harissabil.kompyouter.core.game.KernelRun
import id.harissabil.kompyouter.core.microgames.MicrogamePlay
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.microgames.EffectTap
import id.harissabil.kompyouter.microgames.effectTap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

typealias KernelPlayRun = KernelRun<MicrogamePlay<*>>

data class KernelState(
    val run: KernelPlayRun,
    val nowMillis: Long,
    val overlay: Overlay,
    val laughs: Int,
)

class KernelHolder(
    replay: Boolean,
    startPhase: Int?,
    seeds: Random,
) : ViewModel() {
    private val kernel = KernelPanic(Microgames, Microgames.plans)
    private var lastFrameMillis: Long? = null
    private val mutableState =
        MutableStateFlow(
            KernelState(
                startPhase?.let {
                    kernel.startAt(
                        seeds.nextLong(),
                        it,
                        0,
                    )
                } ?: kernel.start(seeds.nextLong(), replay, 0),
                0,
                Overlay.None,
                laughs = 0,
            ),
        )
    val state: StateFlow<KernelState> = mutableState.asStateFlow()

    fun onFramesStart() {
        lastFrameMillis = null
    }

    fun onFrame(frameMillis: Long) {
        val elapsed = frameMillis - (lastFrameMillis ?: frameMillis)
        lastFrameMillis = frameMillis
        mutableState.update {
            when (it.overlay) {
                Overlay.None -> {
                    it.copy(
                        run = kernel.tick(it.run, it.nowMillis + elapsed),
                        nowMillis =
                            it.nowMillis + elapsed,
                    )
                }

                Overlay.Paused, Overlay.ConfirmQuit, Overlay.Settings -> {
                    it
                }
            }
        }
    }

    fun onGesture(gesture: Gesture) {
        mutableState.update {
            val beat = it.run.beat
            if (it.overlay != Overlay.None || beat !is KernelBeat.Play) return@update it
            when (val tap = effectTap(it.run.effect, beat.id, gesture)) {
                is EffectTap.Pass -> it.copy(run = kernel.handle(it.run, tap.gesture))
                EffectTap.Laugh -> it.copy(laughs = it.laughs + 1)
            }
        }
    }

    fun onRetry() {
        mutableState.update { it.copy(run = kernel.retry(it.run, it.nowMillis), overlay = Overlay.None) }
    }

    fun onPatch() {
        mutableState.update { it.copy(run = kernel.retry(it.run, it.nowMillis, patch = true), overlay = Overlay.None) }
    }

    fun onPause() {
        mutableState.update {
            if (it.overlay == Overlay.None &&
                it.run.playing
            ) {
                it.copy(overlay = Overlay.Paused)
            } else {
                it
            }
        }
    }

    fun onBack() {
        mutableState.update {
            val overlay =
                when (it.overlay) {
                    Overlay.None -> if (it.run.playing) Overlay.Paused else Overlay.None
                    Overlay.Paused -> Overlay.None
                    Overlay.ConfirmQuit, Overlay.Settings -> Overlay.Paused
                }
            it.copy(overlay = overlay)
        }
    }

    fun onResume() {
        mutableState.update { it.copy(overlay = Overlay.None) }
    }

    fun onAskQuit() {
        mutableState.update { it.copy(overlay = Overlay.ConfirmQuit) }
    }

    fun onSettings() {
        mutableState.update { it.copy(overlay = Overlay.Settings) }
    }
}

val KernelPlayRun.playing: Boolean
    get() = beat !is KernelBeat.Defeated && beat !is KernelBeat.GameOver
