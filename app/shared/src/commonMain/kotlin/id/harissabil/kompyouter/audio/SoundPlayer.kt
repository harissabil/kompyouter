package id.harissabil.kompyouter.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf
import kotlin.random.Random

interface AudioOut {
    fun play(
        samples: FloatArray,
        volume: Float,
    )

    fun loop(
        music: MusicLoop?,
        keepPhase: Boolean,
    )

    fun skipMusic(toFrame: Int)

    fun musicVolume(volume: Float)

    fun pauseMusic(paused: Boolean)
}

private data class Playing(
    val track: Track,
    val speed: Float,
)

class SoundPlayer(
    private val out: AudioOut,
    private val volumes: () -> Volumes,
) {
    private val cache = SoundId.entries.associateWith { render(design(it), pitch = 1f) }
    private val loops = mutableMapOf<Playing, MusicLoop>()
    private var playing: Playing? = null
    private var scenePaused = false
    private var appHidden = false

    fun play(id: SoundId) {
        cache.getValue(id).let { out.play(it, volumes().effects) }
    }

    fun playVaried(id: SoundId) {
        out.play(render(design(id), pitch = Random.nextFloat() * 0.1f + 0.95f), volumes().effects)
    }

    fun playJingle(tempoSpeed: Float) {
        out.play(render(jingle(tempoSpeed), pitch = 1f), volumes().music)
    }

    fun music(
        track: Track?,
        speed: Float = 1f,
    ) {
        val next = track?.let { Playing(it, if (followsTempo(it)) speed else 1f) }
        if (next == playing) return
        val keepPhase = next != null && next.track == playing?.track
        playing = next
        out.musicVolume(volumes().music)
        out.loop(next?.let { loops.getOrPut(it) { renderTrack(it.track, it.speed) } }, keepPhase)
    }

    fun skipMusicTo(step: Int) {
        playing?.let { out.skipMusic(stepFrame(it.track, step)) }
    }

    fun pauseScene(paused: Boolean) {
        scenePaused = paused
        out.pauseMusic(scenePaused || appHidden)
    }

    fun hideApp(hidden: Boolean) {
        appHidden = hidden
        out.pauseMusic(scenePaused || appHidden)
    }
}

data class Volumes(
    val effects: Float,
    val music: Float,
)

val LocalSoundPlayer = staticCompositionLocalOf<SoundPlayer> { error("SoundPlayer is provided by App") }

@Composable
expect fun rememberAudioOut(): AudioOut

@Composable
fun PlayMusic(
    track: Track?,
    speed: Float = 1f,
) {
    val player = LocalSoundPlayer.current
    LaunchedEffect(player, track, speed) { player.music(track, speed) }
}
