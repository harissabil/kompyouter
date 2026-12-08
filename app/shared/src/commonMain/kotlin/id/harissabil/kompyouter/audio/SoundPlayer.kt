package id.harissabil.kompyouter.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameMillis
import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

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

private const val TOP_TEMPO_SPEED = 1.75f
private const val TEMPO_SPEED_STEP = 0.25f
private val WANTED_BUDGET = 10.milliseconds
private val AHEAD_BUDGET = 3.milliseconds

private val bossTracks =
    mapOf(
        Track.Silicon to Track.SiliconBoss,
        Track.Diner to Track.DinerBoss,
        Track.Docks to Track.DocksBoss,
        Track.Memory to Track.MemoryBoss,
        Track.Library to Track.LibraryBoss,
    )

private fun upcoming(playing: Playing?): List<Playing> {
    val track = playing?.track ?: return listOf(Playing(Track.Title, 1f))
    val faster = (playing.speed + TEMPO_SPEED_STEP).takeIf { followsTempo(track) && it <= TOP_TEMPO_SPEED }
    return when (track) {
        Track.Title -> {
            listOf(Playing(Track.Map, 1f))
        }

        Track.Map -> {
            bossTracks.keys.map { Playing(it, 1f) } + Playing(Track.Dungeon, 1f)
        }

        Track.Silicon, Track.Diner, Track.Docks, Track.Memory, Track.Library -> {
            listOfNotNull(faster?.let { Playing(track, it) }, Playing(bossTracks.getValue(track), 1f))
        }

        Track.Dungeon -> {
            listOf(Playing(Track.Kernel, 1f))
        }

        Track.Kernel -> {
            listOf(Playing(Track.Ending, 1f), Playing(Track.Credits, 1f))
        }

        Track.Ending -> {
            listOf(Playing(Track.Credits, 1f))
        }

        Track.Credits -> {
            listOf(Playing(Track.Title, 1f))
        }

        Track.SiliconBoss, Track.DinerBoss, Track.DocksBoss, Track.MemoryBoss, Track.LibraryBoss, Track.Party -> {
            emptyList()
        }
    }
}

class SoundPlayer(
    private val out: AudioOut,
    private val volumes: () -> Volumes,
) {
    private val cache = SoundId.entries.associateWith { render(design(it), pitch = 1f) }
    private val jingles = mutableMapOf<Float, FloatArray>()
    private val loops = mutableMapOf<Playing, MusicLoop>()
    private val renders = mutableMapOf<Playing, LoopRender>()
    private var sounding: Playing? = null
    private var wanted: Playing? = null
    private var prepared: List<Playing> = emptyList()
    private var ahead: List<Playing> = upcoming(null)
    private var scenePaused = false
    private var appHidden = false

    fun play(id: SoundId) {
        cache.getValue(id).let { out.play(it, volumes().effects) }
    }

    fun playVaried(id: SoundId) {
        out.play(render(design(id), pitch = Random.nextFloat() * 0.1f + 0.95f), volumes().effects)
    }

    fun playJingle(tempoSpeed: Float) {
        out.play(jingles.getOrPut(tempoSpeed) { render(jingle(tempoSpeed), pitch = 1f) }, volumes().music)
    }

    fun music(
        track: Track?,
        speed: Float = 1f,
        fromStart: Boolean = false,
    ) {
        val next = track?.let { Playing(it, if (followsTempo(it)) speed else 1f) }
        if (fromStart && next != null && next == sounding) {
            wanted = next
            ahead = prepared + upcoming(next)
            loops[next]?.let { out.loop(it, keepPhase = false) }
            return
        }
        if (next == wanted) return
        wanted = next
        ahead = prepared + upcoming(next)
        if (next == sounding) return
        if (next == null) {
            switch(null, null)
        } else {
            loops[next]?.let { switch(next, it) }
        }
    }

    fun prepare(tracks: List<Pair<Track, Float>>) {
        prepared = tracks.map { (track, speed) -> Playing(track, if (followsTempo(track)) speed else 1f) }.distinct()
        ahead = (prepared + ahead).distinct()
    }

    fun applyMusicVolume() = out.musicVolume(volumes().music)

    fun renderAhead() {
        val target = wanted
        if (target != null && target != sounding) {
            renderFor(target, WANTED_BUDGET)?.let { switch(target, it) }
            return
        }
        ahead.firstOrNull { it !in loops }?.let { renderFor(it, AHEAD_BUDGET) }
    }

    private fun renderFor(
        key: Playing,
        budget: Duration,
    ): MusicLoop? {
        loops[key]?.let { return it }
        val render = renders.getOrPut(key) { trackRender(key.track, key.speed) }
        val started = TimeSource.Monotonic.markNow()
        while (started.elapsedNow() < budget) {
            render.step()?.let { loop ->
                renders.remove(key)
                loops[key] = loop
                return loop
            }
        }
        return null
    }

    private fun switch(
        next: Playing?,
        loop: MusicLoop?,
    ) {
        val keepPhase = next != null && next.track == sounding?.track
        sounding = next
        applyMusicVolume()
        out.loop(loop, keepPhase)
        val keep = setOfNotNull(next) + ahead + Playing(Track.Map, 1f) + Playing(Track.Party, 1f)
        loops.keys.retainAll(keep)
        renders.keys.retainAll(keep)
    }

    fun skipMusicTo(step: Int) {
        sounding?.let { out.skipMusic(stepFrame(it.track, step)) }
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
    fromStart: Boolean = false,
) {
    val player = LocalSoundPlayer.current
    LaunchedEffect(player, track, speed, fromStart) { player.music(track, speed, fromStart) }
}

@Composable
fun RenderMusicAhead(player: SoundPlayer) {
    LaunchedEffect(player) { while (true) withFrameMillis { player.renderAhead() } }
}
