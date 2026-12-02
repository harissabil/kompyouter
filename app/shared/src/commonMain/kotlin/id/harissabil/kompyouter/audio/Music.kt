package id.harissabil.kompyouter.audio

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
}

enum class Voice { Lead, Bass, Chord, Kick, Snare, Hat, Swell }

data class Hit(
    val step: Int,
    val length: Int,
    val voice: Voice,
    val semitone: Int = 0,
)

data class Sound(
    val wave: Wave,
    val volume: Float,
    val octave: Int,
)

data class Score(
    val stepMillis: Float,
    val steps: Int,
    val root: Float,
    val sounds: Map<Voice, Sound>,
    val hits: List<Hit>,
)

private const val C4 = 261.63f
private const val A3 = 220f

private val kompyMotif = listOf(0 to 2, 4 to 2, 7 to 4, 5 to 4)
private val kompyMotifMinor = listOf(0 to 2, 3 to 2, 7 to 4, 5 to 4)

fun followsTempo(track: Track): Boolean =
    when (track) {
        Track.Silicon, Track.Diner, Track.Docks, Track.Memory, Track.Library -> true

        Track.Title, Track.Map, Track.SiliconBoss, Track.DinerBoss, Track.DocksBoss, Track.MemoryBoss,
        Track.LibraryBoss,
        -> false
    }

fun renderTrack(
    track: Track,
    speed: Float,
): FloatArray {
    val score = score(track)
    val stepMillis = score.stepMillis / speed
    val tones = score.hits.map { tone(it, score, stepMillis) }
    return renderLoop(tones, score.steps * stepMillis)
}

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

        Voice.Lead, Voice.Bass, Voice.Chord -> {
            val sound = score.sounds.getValue(hit.voice)
            val hz = semitone(score.root, hit.semitone + sound.octave * 12)
            Tone(
                sound.wave,
                start,
                (length * 0.92f).roundToInt(),
                hz,
                volume = sound.volume,
                attackMillis = 6,
                releaseMillis =
                    length / 3,
            )
        }
    }
}

internal fun score(track: Track): Score =
    when (track) {
        Track.Title -> title()
        Track.Map -> map()
        Track.Silicon -> silicon()
        Track.SiliconBoss -> boss(Sound(Wave.Square, 0.09f, 1))
        Track.Diner -> diner()
        Track.DinerBoss -> boss(Sound(Wave.Triangle, 0.22f, 1))
        Track.Docks -> docks()
        Track.DocksBoss -> boss(Sound(Wave.Pulse, 0.11f, 1))
        Track.Memory -> memory()
        Track.MemoryBoss -> boss(Sound(Wave.Square, 0.1f, 0))
        Track.Library -> library()
        Track.LibraryBoss -> boss(Sound(Wave.Triangle, 0.2f, 2))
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

private fun boss(lead: Sound): Score {
    val chords = listOf(0, 0, -4, -4, -2, -2, -5, -5)
    val thirds = listOf(3, 3, 4, 4, 4, 4, 4, 4)
    val melody =
        motif(0, 0, notes = kompyMotifMinor) + line(12, Voice.Lead, 7 to 2, 8 to 2) +
            motif(16, 0, notes = kompyMotifMinor) + line(28, Voice.Lead, 3 to 2, 2 to 2) +
            motif(32, -4, notes = kompyMotifMinor) + line(44, Voice.Lead, 3 to 4) +
            line(48, Voice.Lead, 0 to 2, 3 to 2, 7 to 2, 12 to 2, 10 to 4, 8 to 4) +
            motif(64, -2, notes = kompyMotifMinor) + line(76, Voice.Lead, 5 to 2, 7 to 2) +
            motif(80, -2, notes = kompyMotifMinor) + line(92, Voice.Lead, 2 to 4) +
            line(96, Voice.Lead, -1 to 2, 2 to 2, 5 to 2, 8 to 2, 7 to 4, 11 to 4) +
            line(112, Voice.Lead, 12 to 4, 11 to 4, 8 to 4, 7 to 4)
    val band =
        everyBar(8, 16) { bar, start ->
            val root = chords[bar]
            (0 until 8).map { Hit(start + it * 2, 2, Voice.Bass, root + if (it == 3 || it == 7) 12 else 0) } +
                listOf(0, 4, 8, 12).map { Hit(start + it, 1, Voice.Kick) } +
                listOf(4, 12).map { Hit(start + it, 1, Voice.Snare) } +
                (0 until 16).map { Hit(start + it, 1, Voice.Hat) } +
                listOf(Hit(start + 6, 2, Voice.Chord, root + thirds[bar]), Hit(start + 14, 2, Voice.Chord, root + 7))
        }
    return Score(
        stepMillis = 60_000f / 150 / 4,
        steps = 128,
        root = A3,
        sounds =
            mapOf(
                Voice.Lead to lead,
                Voice.Bass to Sound(Wave.Triangle, 0.34f, -1),
                Voice.Chord to Sound(Wave.Square, 0.04f, 1),
            ),
        hits = melody + band,
    )
}
