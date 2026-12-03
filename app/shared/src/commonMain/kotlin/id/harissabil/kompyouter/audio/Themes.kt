package id.harissabil.kompyouter.audio

private const val BAR = 16
private const val ENDING_INTRO_BARS = 2
private const val ENDING_A_BARS = 8
const val ENDING_CLIMAX_STEP = (ENDING_INTRO_BARS + ENDING_A_BARS) * BAR

private data class Note(
    val step: Int,
    val length: Int,
    val semitone: Int,
    val slide: Int? = null,
)

private fun n(
    step: Int,
    length: Int,
    semitone: Int,
    slide: Int? = null,
) = Note(step, length, semitone, slide)

private class Song(
    bpm: Int,
    private val root: Float,
    private val sounds: Map<Voice, Sound>,
    introBars: Int,
) {
    private val stepMillis = 60_000f / bpm / 4
    private val introSteps = introBars * BAR
    val hits = mutableListOf<Hit>()

    fun notes(
        bar: Int,
        voice: Voice,
        notes: List<Note>,
        shift: Int = 0,
    ) {
        notes.forEach { hits += Hit(bar * BAR + it.step, it.length, voice, it.semitone + shift, it.slide?.plus(shift)) }
    }

    fun run(
        bar: Int,
        voice: Voice,
        start: Int,
        semitones: List<Int>,
    ) = notes(bar, voice, semitones.mapIndexed { index, semitone -> n(start + index, 1, semitone) })

    fun drum(
        bar: Int,
        voice: Voice,
        steps: Iterable<Int>,
    ) {
        steps.forEach { hits += Hit(bar * BAR + it, 1, voice) }
    }

    fun swell(
        step: Int,
        length: Int,
    ) {
        hits += Hit(step, length, Voice.Swell)
    }

    fun score(bars: Int): Score = Score(stepMillis, bars * BAR, root, sounds, hits.toList(), introSteps)
}

private val harmonicMinor = listOf(0, 2, 3, 5, 7, 8, 11)
private val naturalMinor = listOf(0, 2, 3, 5, 7, 8, 10)
private val major = listOf(0, 2, 4, 5, 7, 9, 11)

private fun downThird(
    semitone: Int,
    scale: List<Int>,
): Int {
    val octave = semitone.floorDiv(12)
    val degree = semitone.mod(12)
    if (degree !in scale) return semitone - 3
    val index = scale.indexOf(degree) - 2
    return octave * 12 + scale[index.mod(7)] - if (index < 0) 12 else 0
}

private fun arpeggio(triad: List<Int>): List<Int> = if (triad.size == 3) triad + (triad[0] + 12) else triad

private val bossChords =
    mapOf(
        "Am" to listOf(0, 3, 7),
        "F" to listOf(-4, 0, 3),
        "G" to listOf(-2, 2, 5),
        "E" to listOf(-5, -1, 2),
        "E7" to listOf(-5, -1, 2, 5),
        "Dm" to listOf(-7, -4, 0),
        "Em" to listOf(-5, -2, 2),
        "C" to listOf(3, 7, 10),
    )

fun bossTheme(lead: Sound): Score {
    val song =
        Song(
            168,
            220f,
            mapOf(
                Voice.Lead to lead,
                Voice.Lead2 to Sound(Wave.Pulse, 0.055f, 1),
                Voice.Arp to Sound(Wave.ThinPulse, 0.035f, 1),
                Voice.Bass to Sound(Wave.Triangle, 0.34f, -1),
            ),
            introBars = 2,
        )
    val stabs = listOf(n(0, 3, 12), n(3, 3, 12), n(6, 2, 12), n(8, 2, 11), n(10, 2, 10), n(12, 2, 9), n(14, 2, 8))
    listOf(Voice.Lead, Voice.Lead2).forEach { voice ->
        val shift = if (voice == Voice.Lead) 0 else -12
        song.notes(0, voice, stabs, shift)
        song.notes(1, voice, listOf(n(0, 8, 7), n(8, 8, 7)), shift)
    }
    song.notes(0, Voice.Bass, stabs, -12)
    song.run(1, Voice.Bass, 0, List(16) { 7 })
    song.drum(0, Voice.Crash, listOf(0))
    song.drum(0, Voice.Kick, listOf(0, 3, 6, 8, 10, 12, 14))
    song.drum(0, Voice.Snare, listOf(0, 3, 6))
    song.drum(1, Voice.Snare, (0 until 16 step 2) + (9 until 16 step 2))
    song.drum(1, Voice.Kick, listOf(0, 4, 8, 12))
    song.swell(16, 16)
    val a =
        listOf(
            "Am" to listOf(n(0, 2, 0), n(2, 2, 3), n(4, 4, 7), n(8, 4, 5), n(12, 2, 7), n(14, 2, 8)),
            "F" to listOf(n(0, 6, 7), n(6, 2, 3), n(8, 4, 0), n(12, 4, 3)),
            "G" to listOf(n(0, 2, 5), n(2, 2, 7), n(4, 2, 8), n(6, 2, 10), n(8, 4, 8), n(12, 4, 5)),
            "E" to listOf(n(0, 8, 7), n(8, 4, 11), n(12, 4, 14)),
            "Am" to listOf(n(0, 2, 12), n(2, 2, 15), n(4, 4, 19), n(8, 4, 17), n(12, 2, 15), n(14, 2, 14)),
            "F" to listOf(n(0, 6, 15), n(6, 2, 12), n(8, 4, 8), n(12, 4, 12)),
            "Dm" to listOf(n(0, 4, 17), n(4, 4, 15), n(8, 4, 12), n(12, 4, 8)),
            "E7" to listOf(n(0, 4, 11), n(4, 4, 14), n(8, 4, 17), n(12, 4, 19)),
        )
    val b =
        listOf(
            "F" to listOf(n(0, 2, 3), n(2, 2, 7), n(4, 4, 10), n(8, 4, 8), n(12, 2, 7), n(14, 2, 5)),
            "G" to listOf(n(0, 6, 7), n(6, 2, 5), n(8, 4, 2), n(12, 4, 5)),
            "Em" to listOf(n(0, 2, 7), n(2, 2, 10), n(4, 4, 14), n(8, 4, 12), n(12, 4, 10)),
            "Am" to listOf(n(0, 8, 12), n(8, 4, 15), n(12, 4, 19)),
            "F" to listOf(n(0, 2, 15), n(2, 2, 19), n(4, 4, 22), n(8, 4, 20), n(12, 2, 19), n(14, 2, 17)),
            "G" to listOf(n(0, 4, 19), n(4, 4, 17), n(8, 4, 15), n(12, 4, 14)),
            "E" to
                listOf(19, 17, 16, 14, 12, 11, 9, 8).mapIndexed { index, semitone -> n(index, 1, semitone) } +
                n(8, 8, 7),
            "E7" to listOf(n(0, 4, 11), n(4, 4, 14), n(8, 2, 16), n(10, 2, 17), n(12, 2, 19), n(14, 2, 20)),
        )
    var bar = 2
    listOf(a to harmonicMinor, b to naturalMinor).forEach { (section, scale) ->
        section.forEachIndexed { index, (chord, melody) ->
            song.notes(bar, Voice.Lead, melody)
            if (section === a) {
                song.notes(
                    bar,
                    Voice.Lead2,
                    melody.filter { it.step + 3 < 16 }.map {
                        n(
                            it.step + 3,
                            maxOf(
                                1,
                                it.length - 1,
                            ),
                            it.semitone,
                        )
                    },
                    -12,
                )
            } else {
                song.notes(bar, Voice.Lead2, melody.map { n(it.step, it.length, downThird(it.semitone, scale)) })
            }
            val triad = bossChords.getValue(chord)
            song.notes(bar, Voice.Bass, List(8) { n(it * 2, 2, triad[0] + if (it % 2 == 1) 12 else 0) })
            val sequence = arpeggio(triad)
            song.notes(bar, Voice.Arp, List(16) { n(it, 1, sequence[it % sequence.size] + 12) })
            song.drum(bar, Voice.Hat, 0 until 16 step 2)
            if (section === b) {
                song.drum(bar, Voice.Kick, listOf(0, 3, 6, 8, 11, 14))
            } else {
                song.drum(bar, Voice.Kick, listOf(0, 6, 8, 10))
            }
            song.drum(bar, Voice.Snare, listOf(4, 12))
            if (index == 7) song.drum(bar, Voice.Snare, listOf(13, 14, 15))
            if (index == 0) song.drum(bar, Voice.Crash, listOf(0))
            bar += 1
        }
    }
    return song.score(bar)
}

private val kernelChords =
    mapOf(
        "Dm" to listOf(0, 3, 7),
        "Bb" to listOf(-4, 0, 3),
        "Gm" to listOf(-7, -4, 0),
        "A" to listOf(-5, -1, 2),
        "A7" to listOf(-5, -1, 2, 5),
        "Eb" to listOf(1, 5, 8),
        "C" to listOf(-2, 2, 5),
        "F" to listOf(3, 7, 10),
        "Amaj" to listOf(7, 11, 14),
    )

fun kernelTheme(): Score {
    val song =
        Song(
            180,
            146.83f,
            mapOf(
                Voice.Lead to Sound(Wave.Square, 0.10f, 1, vibrato = 0.014f),
                Voice.Lead2 to Sound(Wave.Pulse, 0.06f, 1),
                Voice.Arp to Sound(Wave.ThinPulse, 0.035f, 1),
                Voice.Bass to Sound(Wave.Triangle, 0.36f, -1),
                Voice.Glitch to Sound(Wave.ThinPulse, 0.07f, 2),
            ),
            introBars = 4,
        )
    song.notes(0, Voice.Lead2, listOf(n(0, 4, 0), n(4, 4, 1), n(8, 8, 6)))
    song.notes(1, Voice.Lead2, listOf(n(0, 16, 5)))
    song.notes(2, Voice.Lead, listOf(n(0, 4, 12), n(4, 4, 13), n(8, 8, 18)))
    song.notes(3, Voice.Lead, listOf(n(0, 8, 17), n(8, 8, 24, -12)))
    repeat(4) { bar ->
        song.notes(bar, Voice.Bass, if (bar < 2) listOf(n(0, 16, 0)) else List(8) { n(it * 2, 2, 0) })
    }
    song.swell(0, 32)
    song.swell(32, 32)
    song.drum(0, Voice.Kick, listOf(0))
    song.drum(1, Voice.Kick, listOf(0))
    song.drum(2, Voice.Kick, listOf(0, 8))
    song.drum(2, Voice.Snare, listOf(12))
    song.drum(3, Voice.Kick, listOf(0, 4, 8, 12))
    song.drum(3, Voice.Snare, (0 until 16 step 2) + listOf(9, 11, 13, 14, 15))
    val a =
        listOf(
            "Dm" to listOf(n(0, 2, 0), n(2, 2, 1), n(4, 4, 6), n(8, 2, 5), n(10, 2, 3), n(12, 2, 2), n(14, 2, 0)),
            "Bb" to listOf(n(0, 6, 5), n(6, 2, 3), n(8, 4, 2), n(12, 4, -2)),
            "Gm" to listOf(n(0, 2, 0), n(2, 2, 1), n(4, 4, 6), n(8, 2, 5), n(10, 2, 7), n(12, 4, 8)),
            "A" to listOf(n(0, 8, 7), n(8, 4, 11), n(12, 4, 14)),
            "Dm" to
                listOf(
                    n(0, 2, 12),
                    n(2, 2, 13),
                    n(4, 4, 18),
                    n(8, 2, 17),
                    n(10, 2, 15),
                    n(12, 2, 14),
                    n(14, 2, 12),
                ),
            "Bb" to listOf(n(0, 6, 17), n(6, 2, 15), n(8, 4, 14), n(12, 4, 10)),
            "Eb" to listOf(n(0, 4, 13), n(4, 4, 8), n(8, 4, 5), n(12, 4, 1)),
            "A7" to listOf(n(0, 2, 7), n(2, 2, 11), n(4, 2, 14), n(6, 2, 17), n(8, 8, 19)),
        )
    val b =
        listOf(
            "Bb" to listOf(n(0, 2, 3), n(2, 2, 7), n(4, 4, 10), n(8, 4, 8), n(12, 2, 7), n(14, 2, 5)),
            "C" to listOf(n(0, 6, 7), n(6, 2, 5), n(8, 4, 3), n(12, 4, 7)),
            "F" to listOf(n(0, 2, 3), n(2, 2, 7), n(4, 4, 10), n(8, 8, 15)),
            "Dm" to listOf(n(0, 4, 14), n(4, 4, 12), n(8, 4, 10), n(12, 4, 7)),
            "Bb" to listOf(n(0, 2, 15), n(2, 2, 19), n(4, 4, 22), n(8, 4, 20), n(12, 2, 19), n(14, 2, 17)),
            "C" to listOf(n(0, 4, 19), n(4, 4, 22), n(8, 8, 24)),
            "Amaj" to listOf(n(0, 4, 19), n(4, 4, 23), n(8, 8, 26)),
            "Amaj" to
                listOf(26, 25, 24, 23, 22, 21, 20, 19).mapIndexed { index, semitone -> n(index, 1, semitone) } +
                n(8, 8, 7),
        )
    var bar = 4
    listOf(a, b).forEach { section ->
        section.forEachIndexed { index, (chord, melody) ->
            song.notes(bar, Voice.Lead, melody)
            if (section === a) {
                song.notes(bar, Voice.Lead2, melody, -12)
            } else {
                song.notes(bar, Voice.Lead2, melody.map { n(it.step, it.length, downThird(it.semitone, naturalMinor)) })
            }
            val triad = kernelChords.getValue(chord)
            val root = triad[0]
            if (section === a) {
                song.notes(bar, Voice.Bass, List(16) { n(it, 1, root + if (it % 4 == 2) 12 else 0) })
            } else {
                song.notes(bar, Voice.Bass, List(8) { n(it * 2, 2, root + if (it % 2 == 1) 12 else 0) })
            }
            val sequence = arpeggio(triad)
            song.notes(bar, Voice.Arp, List(16) { n(it, 1, sequence[it % sequence.size] + 12) })
            song.drum(bar, Voice.Hat, if (section === b) 0 until 16 else 0 until 16 step 2)
            song.drum(bar, Voice.Kick, if (section === a) listOf(0, 4, 8, 12) else listOf(0, 3, 6, 8, 11, 14))
            song.drum(bar, Voice.Snare, listOf(4, 12))
            if (index == 7) song.drum(bar, Voice.Snare, listOf(13, 14, 15))
            if (index == 0) song.drum(bar, Voice.Crash, listOf(0))
            bar += 1
        }
    }
    listOf(0, 1, 6, 5).forEachIndexed { index, lift ->
        song.notes(bar, Voice.Glitch, List(8) { n(it, 1, lift) } + n(8, 8, lift + 12, lift - 12))
        song.notes(bar, Voice.Bass, List(16) { n(it, 1, lift + if (it % 4 == 2) 12 else 0) })
        song.drum(bar, Voice.Kick, 0 until 16 step 2)
        song.drum(bar, Voice.Snare, listOf(4, 12))
        if (index == 3) {
            song.drum(bar, Voice.Snare, 8 until 16)
            song.notes(bar, Voice.Lead, listOf(n(8, 8, 0, 12)))
        }
        bar += 1
    }
    return song.score(bar)
}

private val endingChords =
    mapOf(
        "F" to listOf(5, 9, 12),
        "G" to listOf(7, 11, 14),
        "Em" to listOf(4, 7, 11),
        "Am" to listOf(9, 12, 16),
        "C" to listOf(0, 4, 7),
        "Fm" to listOf(5, 8, 12),
        "Dm" to listOf(2, 5, 9),
        "G7" to listOf(7, 11, 14, 17),
    )

private fun Song.accompany(
    bar: Int,
    chord: String,
    bassLength: Int = 16,
) {
    val triad = endingChords.getValue(chord)
    val root = triad[0]
    notes(
        bar,
        Voice.Bass,
        if (bassLength ==
            16
        ) {
            listOf(n(0, 16, root))
        } else {
            List(16 / bassLength) {
                n(
                    it * bassLength,
                    bassLength,
                    root + if (it % 2 == 1) 7 else 0,
                )
            }
        },
    )
    val pattern =
        listOf(
            triad[0],
            triad[2],
            triad[0] + 12,
            if (triad.size == 3) triad[1] + 12 else triad[3],
            triad[2] + 12,
            triad[1] + 12,
            triad[0] + 12,
            triad[2],
        )
    notes(bar, Voice.Arp, pattern.mapIndexed { index, semitone -> n(index * 2, 2, semitone) })
}

fun endingTheme(): Score {
    val song =
        Song(
            84,
            130.81f,
            mapOf(
                Voice.Lead to Sound(Wave.Square, 0.075f, 1, vibrato = 0.012f),
                Voice.Lead2 to Sound(Wave.Pulse, 0.045f, 1, vibrato = 0.01f),
                Voice.Arp to Sound(Wave.ThinPulse, 0.04f, 1),
                Voice.Bass to Sound(Wave.Triangle, 0.3f, -1),
            ),
            introBars = ENDING_INTRO_BARS,
        )
    song.accompany(0, "F")
    song.accompany(1, "G")
    song.swell(0, 32)
    val a =
        listOf(
            "F" to listOf(n(0, 4, 12), n(4, 4, 16), n(8, 6, 19), n(14, 2, 17)),
            "G" to listOf(n(0, 6, 17), n(6, 2, 16), n(8, 8, 14)),
            "Em" to listOf(n(0, 4, 11), n(4, 4, 12), n(8, 6, 16), n(14, 2, 14)),
            "Am" to listOf(n(0, 8, 12), n(8, 4, 9), n(12, 4, 11)),
            "F" to listOf(n(0, 4, 12), n(4, 4, 16), n(8, 6, 19), n(14, 2, 17)),
            "G" to listOf(n(0, 4, 19), n(4, 4, 21), n(8, 8, 23)),
            "Fm" to listOf(n(0, 8, 24), n(8, 4, 20), n(12, 4, 19)),
            "C" to listOf(n(0, 16, 19)),
        )
    val b =
        listOf(
            "F" to listOf(n(0, 4, 17), n(4, 4, 21), n(8, 6, 24), n(14, 2, 22)),
            "G" to listOf(n(0, 4, 19), n(4, 4, 23), n(8, 6, 26), n(14, 2, 24)),
            "Em" to listOf(n(0, 6, 23), n(6, 2, 21), n(8, 8, 19)),
            "Am" to listOf(n(0, 4, 21), n(4, 4, 19), n(8, 8, 16)),
            "F" to listOf(n(0, 4, 17), n(4, 4, 21), n(8, 8, 24)),
            "G" to listOf(n(0, 4, 26), n(4, 4, 24), n(8, 8, 23)),
            "Fm" to listOf(n(0, 8, 24), n(8, 8, 20)),
            "C" to listOf(n(0, 16, 24)),
        )
    var bar = ENDING_INTRO_BARS
    listOf(a, b).forEach { section ->
        section.forEachIndexed { index, (chord, melody) ->
            song.notes(bar, Voice.Lead, melody)
            song.accompany(bar, chord, bassLength = if (section === a) 16 else 8)
            if (section === b) {
                song.notes(bar, Voice.Lead2, melody.map { n(it.step, it.length, downThird(it.semitone, major)) })
                song.drum(bar, Voice.Kick, listOf(0, 8))
                song.drum(bar, Voice.Hat, listOf(4, 12))
                if (index == 0) {
                    song.drum(bar, Voice.Crash, listOf(0))
                    song.swell(bar * BAR - BAR, BAR)
                }
            }
            bar += 1
        }
    }
    return song.score(bar)
}

private val dungeonChords =
    mapOf(
        "Dm" to listOf(0, 3, 7),
        "C" to listOf(-2, 2, 5),
        "Bb" to listOf(-4, 0, 3),
        "A" to listOf(-5, -1, 2),
        "A7" to listOf(-5, -1, 2, 5),
        "Gm" to listOf(-7, -4, 0),
        "Eb" to listOf(-11, -7, -4),
    )

private val dungeonArpOrder = listOf(0, 1, 2, 3, 2, 1)

private fun Song.underDungeon(
    bar: Int,
    chord: String,
    busy: Boolean,
) {
    val triad = dungeonChords.getValue(chord)
    val root = triad[0]
    notes(
        bar,
        Voice.Bass,
        if (busy) {
            List(4) { n(it * 4, 4, root) }
        } else {
            listOf(
                n(0, 8, root),
                n(
                    8,
                    8,
                    if (root >
                        -5
                    ) {
                        root - 12
                    } else {
                        root
                    },
                ),
            )
        },
    )
    val sequence = arpeggio(triad)
    notes(bar, Voice.Arp, List(16) { n(it, 1, sequence[dungeonArpOrder[it % 6] % sequence.size] + 12) })
    drum(bar, Voice.Kick, listOf(0, 3) + if (busy) listOf(8, 11) else emptyList())
}

fun dungeonTheme(): Score {
    val song =
        Song(
            96,
            146.83f,
            mapOf(
                Voice.Lead to Sound(Wave.Square, 0.07f, 1, vibrato = 0.014f),
                Voice.Arp to Sound(Wave.ThinPulse, 0.035f, 1),
                Voice.Bass to Sound(Wave.Triangle, 0.34f, -1),
                Voice.Glitch to Sound(Wave.ThinPulse, 0.05f, 2),
            ),
            introBars = 2,
        )
    song.underDungeon(0, "Dm", busy = false)
    song.underDungeon(1, "Dm", busy = false)
    song.swell(0, 32)
    val a =
        listOf(
            "Dm" to listOf(n(0, 4, 0), n(4, 4, 3), n(8, 8, 7)),
            "C" to listOf(n(0, 8, 5), n(8, 8, 2)),
            "Bb" to listOf(n(0, 6, 3), n(6, 2, 2), n(8, 8, 0)),
            "A" to listOf(n(0, 8, -1), n(8, 8, 4)),
            "Dm" to listOf(n(0, 4, 12), n(4, 4, 15), n(8, 8, 19)),
            "C" to listOf(n(0, 8, 17), n(8, 4, 14), n(12, 4, 12)),
            "Bb" to listOf(n(0, 8, 15), n(8, 8, 14)),
            "A7" to listOf(n(0, 8, 11), n(8, 8, 7)),
        )
    val b =
        listOf(
            "Gm" to listOf(n(0, 8, 8), n(8, 8, 12)),
            "A" to listOf(n(0, 8, 11), n(8, 8, 14)),
            "Dm" to listOf(n(0, 4, 15), n(4, 4, 14), n(8, 8, 12)),
            "Bb" to listOf(n(0, 8, 10), n(8, 8, 8)),
            "Gm" to listOf(n(0, 8, 17), n(8, 8, 15)),
            "Eb" to listOf(n(0, 8, 13), n(8, 8, 10)),
            "A" to listOf(n(0, 16, 11)),
            "A" to emptyList(),
        )
    val stutter = listOf(n(8, 2, 0), n(10, 2, 1), n(12, 2, 6), n(14, 2, 5))
    var bar = 2
    listOf(a, b).forEach { section ->
        section.forEachIndexed { index, (chord, melody) ->
            song.notes(bar, Voice.Lead, melody)
            song.underDungeon(bar, chord, busy = section === b)
            if (section === a && index in listOf(3, 7)) song.notes(bar, Voice.Glitch, stutter)
            if (section === b && index == 7) {
                song.notes(
                    bar,
                    Voice.Glitch,
                    listOf(0, 1, 6, 5, 0, 1, 6, 5).mapIndexed {
                        step,
                        semitone,
                        ->
                        n(step * 2, 2, semitone)
                    },
                )
                song.drum(bar, Voice.Snare, listOf(12, 13, 14, 15))
            }
            if (index % 4 == 0) song.swell(bar * BAR, 32)
            bar += 1
        }
    }
    return song.score(bar)
}

private val creditChords =
    mapOf(
        "C" to listOf(0, 4, 7),
        "Am" to listOf(-3, 0, 4),
        "F" to listOf(-7, -3, 0),
        "G" to listOf(-5, -1, 2),
        "Dm" to listOf(-10, -7, -3),
        "G7" to listOf(-5, -1, 2, 5),
    )

fun creditsTheme(): Score {
    val song =
        Song(
            132,
            196f,
            mapOf(
                Voice.Lead to Sound(Wave.Square, 0.09f, 1, vibrato = 0.01f),
                Voice.Lead2 to Sound(Wave.Pulse, 0.05f, 1),
                Voice.Arp to Sound(Wave.ThinPulse, 0.035f, 1),
                Voice.Bass to Sound(Wave.Triangle, 0.34f, -1),
                Voice.Glitch to Sound(Wave.ThinPulse, 0.07f, 2),
            ),
            introBars = 2,
        )
    val fanfare = listOf(n(0, 2, 7), n(2, 2, 12), n(4, 4, 16), n(8, 2, 14), n(10, 2, 16), n(12, 4, 19))
    song.notes(0, Voice.Lead, fanfare)
    song.notes(0, Voice.Lead2, fanfare.map { n(it.step, it.length, downThird(it.semitone, major)) })
    song.notes(1, Voice.Lead, listOf(n(0, 12, 24)))
    song.notes(1, Voice.Lead2, listOf(n(0, 12, 19)))
    song.notes(0, Voice.Bass, listOf(n(0, 4, 0), n(4, 4, 7), n(8, 4, 5), n(12, 4, 7)))
    song.notes(1, Voice.Bass, listOf(n(0, 12, 0)))
    song.drum(0, Voice.Crash, listOf(0))
    song.drum(0, Voice.Kick, listOf(0, 4, 8, 12))
    song.drum(1, Voice.Crash, listOf(0))
    song.drum(1, Voice.Snare, listOf(8, 10, 12, 13, 14, 15))
    val verse =
        listOf(
            "C" to listOf(n(0, 2, 12), n(2, 2, 16), n(4, 3, 19), n(7, 1, 17), n(8, 4, 16), n(12, 4, 12)),
            "Am" to listOf(n(0, 2, 9), n(2, 2, 12), n(4, 3, 16), n(7, 1, 14), n(8, 8, 12)),
            "F" to listOf(n(0, 2, 17), n(2, 2, 16), n(4, 2, 14), n(6, 2, 12), n(8, 4, 14), n(12, 4, 9)),
            "G" to listOf(n(0, 6, 11), n(6, 2, 12), n(8, 8, 14)),
            "C" to listOf(n(0, 2, 12), n(2, 2, 16), n(4, 3, 19), n(7, 1, 17), n(8, 4, 16), n(12, 4, 12)),
            "Am" to listOf(n(0, 2, 21), n(2, 2, 19), n(4, 3, 16), n(7, 1, 14), n(8, 8, 12)),
            "Dm" to listOf(n(0, 2, 14), n(2, 2, 17), n(4, 2, 21), n(6, 2, 19), n(8, 4, 17), n(12, 4, 14)),
            "G7" to listOf(n(0, 4, 11), n(4, 4, 14), n(8, 4, 17), n(12, 2, 19), n(14, 2, 23)),
        )
    var bar = 2
    repeat(2) { round ->
        verse.forEachIndexed { index, (chord, melody) ->
            if (round == 1 && index == 7) {
                song.notes(bar, Voice.Glitch, List(6) { n(it, 1, 12) } + n(6, 2, 13) + n(8, 8, 24, 0))
            } else {
                song.notes(bar, Voice.Lead, melody)
                if (round ==
                    1
                ) {
                    song.notes(
                        bar,
                        Voice.Lead2,
                        melody.map { n(it.step, it.length, downThird(it.semitone, major)) },
                    )
                }
            }
            val triad = creditChords.getValue(chord)
            song.notes(bar, Voice.Bass, List(8) { n(it * 2, 2, triad[0] + if (it % 2 == 1) 7 else 0) })
            val sequence = arpeggio(triad)
            song.notes(bar, Voice.Arp, List(8) { n(it * 2 + 1, 1, sequence[it % sequence.size] + 12) })
            song.drum(bar, Voice.Kick, listOf(0, 8) + if (round == 1) listOf(10) else emptyList())
            song.drum(bar, Voice.Snare, listOf(4, 12))
            song.drum(bar, Voice.Hat, 0 until 16 step 2)
            if (index == 0) song.drum(bar, Voice.Crash, listOf(0))
            bar += 1
        }
    }
    return song.score(bar)
}

private val partyChords =
    mapOf(
        "D" to listOf(0, 4, 7),
        "Bm" to listOf(-3, 0, 4),
        "G" to listOf(-7, -3, 0),
        "A" to listOf(-5, -1, 2),
        "Em" to listOf(-10, -5, -1),
        "F#m" to listOf(-8, -5, -1),
        "A7" to listOf(-5, -1, 2, 5),
    )

fun partyTheme(): Score {
    val song =
        Song(
            138,
            146.83f,
            mapOf(
                Voice.Lead to Sound(Wave.Square, 0.09f, 1, vibrato = 0.01f),
                Voice.Lead2 to Sound(Wave.Pulse, 0.055f, 1),
                Voice.Arp to Sound(Wave.ThinPulse, 0.032f, 1),
                Voice.Bass to Sound(Wave.Triangle, 0.36f, -1),
            ),
            introBars = 2,
        )
    song.drum(0, Voice.Snare, 0 until 16)
    song.drum(0, Voice.Kick, listOf(0, 4, 8, 12))
    song.notes(0, Voice.Bass, List(8) { n(it * 2, 2, -5 + it) })
    song.notes(1, Voice.Lead, listOf(n(0, 2, 12), n(2, 2, 12), n(4, 2, 16), n(6, 10, 19)))
    song.notes(1, Voice.Lead2, listOf(n(0, 2, 7), n(2, 2, 7), n(4, 2, 12), n(6, 10, 16)))
    song.notes(1, Voice.Bass, listOf(n(0, 2, 0), n(6, 10, 0)))
    song.drum(1, Voice.Crash, listOf(0, 6))
    song.drum(1, Voice.Kick, listOf(0, 6))
    val a =
        listOf(
            "D" to listOf(n(0, 2, 12), n(2, 2, 16), n(4, 3, 19), n(7, 1, 17), n(8, 2, 16), n(10, 2, 14), n(12, 4, 12)),
            "Bm" to listOf(n(0, 2, 11), n(2, 2, 14), n(4, 4, 18), n(8, 6, 16), n(14, 2, 14)),
            "G" to listOf(n(0, 2, 12), n(2, 2, 14), n(4, 2, 16), n(6, 2, 19), n(8, 4, 21), n(12, 4, 19)),
            "A" to listOf(n(0, 6, 16), n(6, 2, 14), n(8, 8, 13)),
            "D" to listOf(n(0, 2, 12), n(2, 2, 16), n(4, 3, 19), n(7, 1, 17), n(8, 2, 16), n(10, 2, 19), n(12, 4, 24)),
            "Bm" to listOf(n(0, 4, 23), n(4, 4, 21), n(8, 4, 19), n(12, 4, 18)),
            "Em" to listOf(n(0, 2, 16), n(2, 2, 19), n(4, 2, 23), n(6, 2, 21), n(8, 4, 19), n(12, 4, 16)),
            "A7" to listOf(n(0, 4, 13), n(4, 4, 16), n(8, 2, 19), n(10, 2, 21), n(12, 2, 22), n(14, 2, 23)),
        )
    val b =
        listOf(
            "G" to listOf(n(0, 4, 24), n(8, 4, 23), n(12, 4, 21)),
            "A" to listOf(n(0, 4, 21), n(8, 8, 19)),
            "F#m" to listOf(n(0, 4, 21), n(8, 4, 19), n(12, 4, 18)),
            "Bm" to listOf(n(0, 4, 18), n(8, 8, 16)),
            "G" to listOf(n(0, 4, 19), n(8, 4, 21), n(12, 4, 23)),
            "A" to listOf(n(0, 4, 24), n(8, 8, 25)),
            "D" to listOf(n(0, 8, 24), n(8, 8, 19)),
            "A7" to listOf(n(0, 2, 13), n(2, 2, 16), n(4, 2, 19), n(6, 2, 22), n(8, 8, 25)),
        )
    var bar = 2
    listOf(a, b).forEach { section ->
        section.forEachIndexed { index, (chord, melody) ->
            song.notes(bar, Voice.Lead, melody)
            val harmony =
                if (section === b) {
                    melody.filter { it.length >= 4 && it.step + 4 < BAR }.map { n(it.step + 4, 2, it.semitone - 3) }
                } else {
                    melody.filter { index >= 4 }.map { n(it.step, it.length, downThird(it.semitone, major)) }
                }
            song.notes(bar, Voice.Lead2, harmony)
            val triad = partyChords.getValue(chord)
            val root = triad[0]
            song.notes(
                bar,
                Voice.Bass,
                listOf(
                    n(0, 2, root),
                    n(2, 1, root + 12),
                    n(3, 1, root),
                    n(4, 2, root + 7),
                    n(6, 2, root + 12),
                    n(8, 2, root),
                    n(10, 1, root + 12),
                    n(11, 1, root),
                    n(12, 2, root + 7),
                    n(14, 2, root + 5),
                ),
            )
            val sequence = arpeggio(triad)
            song.notes(bar, Voice.Arp, List(8) { n(it * 2 + 1, 1, sequence[it % sequence.size] + 12) })
            song.drum(bar, Voice.Kick, listOf(0, 6, 8) + if (section === b) listOf(14) else emptyList())
            song.drum(bar, Voice.Snare, listOf(4, 12) + if (index % 2 == 1) listOf(13) else emptyList())
            song.drum(bar, Voice.Hat, 0 until 16 step 2)
            if (index == 0) song.drum(bar, Voice.Crash, listOf(0))
            if (index == 7) song.drum(bar, Voice.Snare, listOf(14, 15))
            bar += 1
        }
    }
    return song.score(bar)
}
