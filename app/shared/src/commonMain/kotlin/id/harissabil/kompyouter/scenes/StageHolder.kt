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

data class StageState(
    val run: Run<PacketRushRound>,
    val nowMillis: Long,
)

class StageHolder(
    private val seeds: Random,
) : ViewModel() {
    private val stage = Stage(PacketRush)
    private var clockOrigin: Long? = null
    private val mutableState = MutableStateFlow(StageState(stage.start(seeds.nextLong(), nowMillis = 0), 0))
    val state: StateFlow<StageState> = mutableState.asStateFlow()

    fun onFrame(frameMillis: Long) {
        val origin = clockOrigin ?: frameMillis.also { clockOrigin = it }
        val now = frameMillis - origin
        mutableState.update { StageState(stage.tick(it.run, now), now) }
    }

    fun onSwipe(swipe: Swipe) {
        mutableState.update { it.copy(run = stage.handle(it.run, swipe)) }
    }

    fun onTap() {
        mutableState.update {
            when (it.run.beat) {
                is Beat.GameOver -> it.copy(run = stage.start(seeds.nextLong(), it.nowMillis))
                is Beat.Between, is Beat.Play, is Beat.Result -> it
            }
        }
    }
}
