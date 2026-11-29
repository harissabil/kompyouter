package id.harissabil.kompyouter.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import kotlin.random.Random

interface AudioOut {
    fun play(
        samples: FloatArray,
        volume: Float,
    )
}

class SoundPlayer(
    private val out: AudioOut,
    private val volumes: () -> Volumes,
) {
    private val cache = SoundId.entries.associateWith { render(design(it), pitch = 1f) }

    fun play(id: SoundId) {
        cache.getValue(id).let { out.play(it, volumes().effects) }
    }

    fun playVaried(id: SoundId) {
        out.play(render(design(id), pitch = Random.nextFloat() * 0.1f + 0.95f), volumes().effects)
    }

    fun playJingle(tempoSpeed: Float) {
        out.play(render(jingle(tempoSpeed), pitch = 1f), volumes().music)
    }
}

data class Volumes(
    val effects: Float,
    val music: Float,
)

val LocalSoundPlayer = staticCompositionLocalOf<SoundPlayer> { error("SoundPlayer is provided by App") }

@Composable
expect fun rememberAudioOut(): AudioOut
