package id.harissabil.kompyouter.audio

import id.harissabil.kompyouter.core.game.District
import kotlin.math.roundToInt

enum class Track {
    Title,
    Map,
    Silicon,
    SiliconBoss,
    Diner,
    DinerBoss,
    Docks,
    DocksBoss,
    Memory,
    MemoryBoss,
    Library,
    LibraryBoss,
    Kernel,
    Dungeon,
    Ending,
    Credits,
    Party,
}

enum class Voice { Lead, Lead2, Arp, Bass, Chord, Glitch, Kick, Snare, Hat, Crash, Swell }

data class Hit(
    val step: Int,
    val length: Int,
    val voice: Voice,
    val semitone: Int = 0,
    val slide: Int? = null,
)

data class Sound(
    val wave: Wave,
    val volume: Float,
    val octave: Int,
    val vibrato: Float = 0f,
)

data class Score(
    val stepMillis: Float,
    val steps: Int,
    val root: Float,
    val sounds: Map<Voice, Sound>,
    val hits: List<Hit>,
    val introSteps: Int = 0,
)

private const val C4 = 261.63f
private const val A3 = 220f
private const val VIBRATO_STEPS = 4
private const val BOSS_VIBRATO = 0.012f

private val kompyMotif = listOf(0 to 2, 4 to 2, 7 to 4, 5 to 4)
private val kompyMotifMinor = listOf(0 to 2, 3 to 2, 7 to 4, 5 to 4)

fun followsTempo(track: Track): Boolean =
    when (track) {
        Track.Silicon, Track.Diner, Track.Docks, Track.Memory, Track.Library -> true

        Track.Title, Track.Map, Track.SiliconBoss, Track.DinerBoss, Track.DocksBoss, Track.MemoryBoss,
        Track.LibraryBoss, Track.Dungeon, Track.Kernel, Track.Ending, Track.Credits, Track.Party,
        -> false
    }

fun renderTrack(
    track: Track,
    speed: Float,
): MusicLoop = trackRender(track, speed).finish()

fun trackRender(
    track: Track,
    speed: Float,
): LoopRender {
    val score = score(track)
    val stepMillis = score.stepMillis / speed
    val tones = score.hits.map { tone(it, score, stepMillis) }
    return LoopRender(tones, score.steps * stepMillis, score.introSteps * stepMillis)
}

fun stepFrame(
    track: Track,
    step: Int,
): Int = (step * score(track).stepMillis * SAMPLE_RATE / 1000).toInt()

private fun tone(
    hit: Hit,
    score: Score,
    stepMillis: Float,
): Tone {
    val start = (hit.step * stepMillis).roundToInt()
    val length = (hit.length * stepMillis).roundToInt()
    return when (hit.voice) {
        Voice.Kick -> {
            Tone(Wave.Triangle, start, 120, 150f, 45f, volume = 0.5f, attackMillis = 2, releaseMillis = 90)
        }

        Voice.Snare -> {
            Tone(Wave.Noise, start, 100, 2_400f, 1_600f, volume = 0.16f, attackMillis = 2, releaseMillis = 80)
        }

        Voice.Hat -> {
            Tone(Wave.Noise, start, 28, 9_000f, volume = 0.05f, attackMillis = 1, releaseMillis = 22)
        }

        Voice.Crash -> {
            Tone(Wave.Noise, start, 900, 7_000f, 5_000f, volume = 0.09f, attackMillis = 2, releaseMillis = 850)
        }

        Voice.Swell -> {
            Tone(
                Wave.Noise,
                start,
                length,
                500f,
                1_800f,
                volume = 0.05f,
                attackMillis = length / 2,
                releaseMillis =
                    length / 2,
            )
        }

        Voice.Lead, Voice.Lead2, Voice.Arp, Voice.Bass, Voice.Chord, Voice.Glitch -> {
            val sound = score.sounds.getValue(hit.voice)
            val hz = semitone(score.root, hit.semitone + sound.octave * 12)
            Tone(
                sound.wave,
                start,
                (length * 0.92f).roundToInt(),
                hz,
                hit.slide?.let { semitone(score.root, it + sound.octave * 12) } ?: hz,
                volume = sound.volume,
                attackMillis = 6,
                releaseMillis = length / 3,
                vibrato = if (hit.length >= VIBRATO_STEPS) sound.vibrato else 0f,
            )
        }
    }
}

internal fun score(track: Track): Score =
    when (track) {
        Track.Title -> title()
        Track.Map -> map()
        Track.Silicon -> silicon()
        Track.SiliconBoss -> bossTheme(Sound(Wave.Square, 0.09f, 1, BOSS_VIBRATO))
        Track.Diner -> diner()
        Track.DinerBoss -> bossTheme(Sound(Wave.Triangle, 0.22f, 1, BOSS_VIBRATO))
        Track.Docks -> docks()
        Track.DocksBoss -> bossTheme(Sound(Wave.Pulse, 0.11f, 1, BOSS_VIBRATO))
        Track.Memory -> memory()
        Track.MemoryBoss -> bossTheme(Sound(Wave.Square, 0.1f, 0, BOSS_VIBRATO))
        Track.Library -> library()
        Track.LibraryBoss -> bossTheme(Sound(Wave.Triangle, 0.2f, 2, BOSS_VIBRATO))
        Track.Kernel -> kernelTheme()
        Track.Dungeon -> dungeonTheme()
        Track.Ending -> endingTheme()
        Track.Credits -> creditsTheme()
        Track.Party -> partyTheme()
    }

private fun motif(
    at: Int,
    transpose: Int,
    voice: Voice = Voice.Lead,
    notes: List<Pair<Int, Int>> = kompyMotif,
    stretch: Int = 1,
): List<Hit> {
    var step = at
    return notes.map { (pitch, length) ->
        Hit(step, length * stretch, voice, pitch + transpose).also { step += length * stretch }
    }
}

private fun line(
    at: Int,
    voice: Voice,
    vararg notes: Pair<Int, Int>,
): List<Hit> {
    var step = at
    return notes.map { (pitch, length) -> Hit(step, length, voice, pitch).also { step += length } }
}

private fun everyBar(
    bars: Int,
    stepsPerBar: Int,
    pattern: (bar: Int, start: Int) -> List<Hit>,
): List<Hit> = (0 until bars).flatMap { bar -> pattern(bar, bar * stepsPerBar) }

private fun title(): Score {
    val chords = listOf(0, -3, 5, 7, 0, -3, 5, 7)
    val thirds = listOf(4, 3, 4, 4, 4, 3, 4, 4)
    val lead =
        motif(0, 0) + line(12, Voice.Lead, 4 to 4) +
            line(16, Voice.Lead, 4 to 2, 2 to 2, 0 to 4, -3 to 8) +
            motif(32, 5) + line(44, Voice.Lead, 9 to 4) +
            line(48, Voice.Lead, 7 to 2, 5 to 2, 4 to 4, 2 to 4, -1 to 4) +
            motif(64, 0) + line(76, Voice.Lead, 4 to 4) +
            line(80, Voice.Lead, 4 to 2, 7 to 2, 9 to 4, 7 to 4, 4 to 4) +
            line(96, Voice.Lead, 5 to 2, 4 to 2, 2 to 4, 5 to 4, 9 to 4) +
            line(112, Voice.Lead, 7 to 4, 11 to 4, 12 to 8)
    val band =
        everyBar(8, 16) { bar, start ->
            val root = chords[bar]
            (0 until 8).map { Hit(start + it * 2, 2, Voice.Bass, root + if (it % 2 == 0) 0 else 12) } +
                listOf(2, 6, 10, 14).map { Hit(start + it, 1, Voice.Chord, root + thirds[bar]) } +
                listOf(0, 8, 10).map { Hit(start + it, 1, Voice.Kick) } +
                listOf(4, 12).map { Hit(start + it, 1, Voice.Snare) } +
                (0 until 8).map { Hit(start + it * 2, 1, Voice.Hat) }
        }
    return Score(
        stepMillis = 60_000f / 132 / 4,
        steps = 128,
        root = C4,
        sounds =
            mapOf(
                Voice.Lead to Sound(Wave.Square, 0.1f, 1),
                Voice.Bass to Sound(Wave.Triangle, 0.3f, -1),
                Voice.Chord to Sound(Wave.Square, 0.04f, 1),
            ),
        hits = lead + band,
    )
}

private fun map(): Score {
    val chords = listOf(0, 0, -3, -3, 5, 5, 7, 7)
    val thirds = listOf(4, 4, 3, 3, 4, 4, 4, 4)
    val lead =
        motif(0, 0, stretch = 2) + line(24, Voice.Lead, 4 to 8) +
            line(32, Voice.Lead, 4 to 4, 2 to 4, 0 to 8, -3 to 16) +
            motif(64, 5, stretch = 2) + line(88, Voice.Lead, 9 to 8) +
            line(96, Voice.Lead, 7 to 4, 5 to 4, 4 to 8, 2 to 8, -1 to 8)
    val band =
        everyBar(8, 16) { bar, start ->
            val root = chords[bar]
            listOf(Hit(start, 8, Voice.Bass, root), Hit(start + 8, 8, Voice.Bass, root + 7)) +
                listOf(0, thirds[bar], 7, 12, 7, thirds[bar], 0, thirds[bar]).mapIndexed { index, note ->
                    Hit(start + index * 2, 2, Voice.Chord, root + note)
                } +
                listOf(4, 12).map { Hit(start + it, 1, Voice.Hat) }
        }
    return Score(
        stepMillis = 60_000f / 96 / 4,
        steps = 128,
        root = C4,
        sounds =
            mapOf(
                Voice.Lead to Sound(Wave.Triangle, 0.22f, 1),
                Voice.Bass to Sound(Wave.Triangle, 0.22f, -1),
                Voice.Chord to Sound(Wave.Square, 0.03f, 1),
            ),
        hits = lead + band,
    )
}

private fun silicon(): Score {
    val chords = listOf(0, 0, -3, -3, 5, 5, 7, 7)
    val thirds = listOf(4, 4, 3, 3, 4, 4, 4, 4)
    val arpeggio = listOf(0, 1, 2, 3, 2, 1, 2, 1)
    val lead =
        motif(0, 0) + line(12, Voice.Lead, 7 to 2, 9 to 2) +
            motif(32, -3, notes = kompyMotifMinor) + line(44, Voice.Lead, 4 to 2, 2 to 2) +
            motif(64, 5) + line(76, Voice.Lead, 9 to 2, 7 to 2) +
            line(96, Voice.Lead, 7 to 2, 11 to 2, 14 to 4, 12 to 2, 11 to 2, 7 to 4, 2 to 4, 7 to 4, 11 to 4)
    val band =
        everyBar(8, 16) { bar, start ->
            val root = chords[bar]
            val tones = listOf(root, root + thirds[bar], root + 7, root + 12)
            (0 until 16).map { Hit(start + it, 1, Voice.Chord, tones[arpeggio[it % arpeggio.size]]) } +
                (0 until 8).map { Hit(start + it * 2, 2, Voice.Bass, root + if (it % 2 == 1) 12 else 0) } +
                listOf(0, 8).map { Hit(start + it, 1, Voice.Kick) } +
                listOf(4, 12).map { Hit(start + it, 1, Voice.Snare) } +
                listOf(2, 6, 10, 14).map { Hit(start + it, 1, Voice.Hat) }
        }
    return Score(
        stepMillis = 60_000f / 140 / 4,
        steps = 128,
        root = C4,
        sounds =
            mapOf(
                Voice.Lead to Sound(Wave.Pulse, 0.09f, 1),
                Voice.Bass to Sound(Wave.Triangle, 0.3f, -1),
                Voice.Chord to Sound(Wave.Square, 0.03f, 1),
            ),
        hits = lead + band,
    )
}

private fun diner(): Score {
    val chords = listOf(0, 0, -3, -3, 2, 2, -5, -5)
    val thirds = listOf(4, 4, 3, 3, 3, 3, 4, 4)
    val walk = listOf(0, 4, 7, 9)
    val lead =
        motif(0, 0, stretch = 1) + line(10, Voice.Lead, 7 to 2) +
            line(24, Voice.Lead, 9 to 2, 7 to 1, 4 to 3, 2 to 2, 0 to 4) +
            motif(48, 2, notes = kompyMotifMinor) + line(58, Voice.Lead, 9 to 2) +
            line(72, Voice.Lead, 7 to 2, 11 to 1, 14 to 3, 12 to 2, 11 to 2, 7 to 2, 2 to 2, 7 to 6)
    val band =
        everyBar(8, 12) { bar, start ->
            val root = chords[bar]
            walk.mapIndexed { beat, step -> Hit(start + beat * 3, 2, Voice.Bass, root + step) } +
                listOf(2, 8).flatMap {
                    listOf(
                        Hit(start + it, 1, Voice.Chord, root + thirds[bar]),
                        Hit(start + it, 1, Voice.Chord, root + 7),
                    )
                } +
                listOf(Hit(start, 1, Voice.Kick), Hit(start + 6, 1, Voice.Kick)) +
                listOf(Hit(start + 3, 1, Voice.Snare), Hit(start + 9, 1, Voice.Snare)) +
                listOf(0, 2, 3, 5, 6, 8, 9, 11).map { Hit(start + it, 1, Voice.Hat) }
        }
    return Score(
        stepMillis = 60_000f / 120 / 3,
        steps = 96,
        root = C4,
        sounds =
            mapOf(
                Voice.Lead to Sound(Wave.Square, 0.09f, 1),
                Voice.Bass to Sound(Wave.Triangle, 0.32f, -1),
                Voice.Chord to Sound(Wave.Pulse, 0.035f, 1),
            ),
        hits = lead + band,
    )
}

private fun docks(): Score {
    val chords = listOf(0, 0, -2, -2, 0, 0, -5, 0)
    val thirds = listOf(3, 3, 4, 4, 3, 3, 4, 3)
    val lead =
        motif(0, 0, notes = kompyMotifMinor) +
            line(12, Voice.Lead, 3 to 2, 2 to 2, 0 to 2, -2 to 2, 0 to 4) +
            motif(24, -2, notes = kompyMotifMinor) +
            line(36, Voice.Lead, 1 to 2, 0 to 2, -2 to 2, -4 to 2, -2 to 4) +
            motif(48, 0, notes = kompyMotifMinor) +
            line(60, Voice.Lead, 7 to 2, 8 to 2, 7 to 2, 5 to 2, 3 to 4) +
            line(72, Voice.Lead, 2 to 2, -1 to 2, 2 to 2, 5 to 2, 4 to 4) +
            line(84, Voice.Lead, 3 to 2, 2 to 2, 0 to 8)
    val band =
        everyBar(8, 12) { bar, start ->
            val root = chords[bar]
            listOf(Hit(start, 3, Voice.Bass, root), Hit(start + 6, 3, Voice.Bass, root + 7)) +
                listOf(3, 9).flatMap {
                    listOf(
                        Hit(start + it, 2, Voice.Chord, root + thirds[bar]),
                        Hit(
                            start + it,
                            2,
                            Voice.Chord,
                            root + 7,
                        ),
                    )
                } +
                listOf(Hit(start, 1, Voice.Kick), Hit(start + 6, 1, Voice.Kick)) +
                listOf(3, 9).map { Hit(start + it, 1, Voice.Hat) } +
                if (bar % 2 == 0) listOf(Hit(start + 6, 12, Voice.Swell)) else emptyList()
        }
    return Score(
        stepMillis = 60_000f / 108 / 6,
        steps = 96,
        root = A3,
        sounds =
            mapOf(
                Voice.Lead to Sound(Wave.Square, 0.1f, 1),
                Voice.Bass to Sound(Wave.Triangle, 0.32f, -1),
                Voice.Chord to Sound(Wave.Square, 0.035f, 1),
            ),
        hits = lead + band,
    )
}

private fun memory(): Score {
    val chords = listOf(0, 0, 5, 5, -3, -3, -5, 0)
    val thirds = listOf(4, 4, 4, 4, 3, 3, 4, 4)
    val lead =
        motif(0, 0) + line(12, Voice.Lead, 4 to 2, 2 to 2) +
            line(16, Voice.Lead, 0 to 4, -1 to 2, 0 to 2, 2 to 8) +
            motif(32, 5) + line(44, Voice.Lead, 9 to 2, 7 to 2) +
            line(48, Voice.Lead, 5 to 4, 4 to 2, 2 to 2, 0 to 8) +
            motif(64, -3, notes = kompyMotifMinor) + line(76, Voice.Lead, 3 to 2, 2 to 2) +
            line(80, Voice.Lead, 0 to 4, 2 to 4, 4 to 8) +
            line(96, Voice.Lead, 7 to 2, 5 to 2, 4 to 2, 2 to 2, -1 to 4, 2 to 4) +
            line(112, Voice.Lead, 0 to 4, -5 to 4, 0 to 8)
    val band =
        everyBar(8, 16) { bar, start ->
            val root = chords[bar]
            listOf(0, 4, 8, 12).map { Hit(start + it, 2, Voice.Bass, root + if (it % 8 == 0) 0 else 7) } +
                listOf(2, 6, 10, 14).flatMap {
                    listOf(
                        Hit(start + it, 1, Voice.Chord, root + thirds[bar]),
                        Hit(start + it, 1, Voice.Chord, root + 7),
                    )
                } +
                listOf(0, 8).map { Hit(start + it, 1, Voice.Kick) } +
                listOf(4, 12).map { Hit(start + it, 1, Voice.Snare) } +
                listOf(2, 6, 10, 14).map { Hit(start + it, 1, Voice.Hat) }
        }
    return Score(
        stepMillis = 60_000f / 112 / 4,
        steps = 128,
        root = C4,
        sounds =
            mapOf(
                Voice.Lead to Sound(Wave.Square, 0.08f, 0),
                Voice.Bass to Sound(Wave.Triangle, 0.32f, -1),
                Voice.Chord to Sound(Wave.Pulse, 0.03f, 1),
            ),
        hits = lead + band,
    )
}

private fun library(): Score {
    val chords = listOf(0, -3, 5, 7, 0, -3, 2, 7)
    val thirds = listOf(4, 3, 4, 4, 4, 3, 3, 4)
    val lead =
        motif(0, 0) + line(12, Voice.Lead, 4 to 2, 7 to 2) +
            line(16, Voice.Lead, 9 to 2, 7 to 2, 4 to 4, 0 to 8) +
            motif(32, 5) + line(44, Voice.Lead, 9 to 2, 12 to 2) +
            line(48, Voice.Lead, 11 to 4, 9 to 2, 7 to 2, 4 to 8) +
            motif(64, 0) + line(76, Voice.Lead, 7 to 2, 9 to 2) +
            line(80, Voice.Lead, 12 to 4, 11 to 4, 9 to 8) +
            line(96, Voice.Lead, 7 to 2, 9 to 2, 11 to 4, 14 to 4, 12 to 4) +
            line(112, Voice.Lead, 11 to 4, 7 to 4, 12 to 8)
    val arpeggio = listOf(0, 1, 2, 1)
    val band =
        everyBar(8, 16) { bar, start ->
            val root = chords[bar]
            val tones = listOf(root, root + thirds[bar], root + 7)
            (0 until 8).map { Hit(start + it * 2, 1, Voice.Chord, tones[arpeggio[it % arpeggio.size]] + 12) } +
                listOf(Hit(start, 8, Voice.Bass, root), Hit(start + 8, 8, Voice.Bass, root + 7)) +
                listOf(0, 10).map { Hit(start + it, 1, Voice.Kick) } +
                listOf(4, 12).map { Hit(start + it, 1, Voice.Hat) }
        }
    return Score(
        stepMillis = 60_000f / 104 / 4,
        steps = 128,
        root = C4,
        sounds =
            mapOf(
                Voice.Lead to Sound(Wave.Triangle, 0.22f, 1),
                Voice.Bass to Sound(Wave.Triangle, 0.3f, -1),
                Voice.Chord to Sound(Wave.Pulse, 0.03f, 1),
            ),
        hits = lead + band,
    )
}

fun districtTracks(district: District): Pair<Track, Track> =
    when (district) {
        District.SiliconStreet -> Track.Silicon to Track.SiliconBoss
        District.OsDiner -> Track.Diner to Track.DinerBoss
        District.NetworkDocks -> Track.Docks to Track.DocksBoss
        District.MemoryLane -> Track.Memory to Track.MemoryBoss
        District.CodeLibrary -> Track.Library to Track.LibraryBoss
    }
