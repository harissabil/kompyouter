package id.harissabil.kompyouter.audio

enum class SoundId {
    UiDown,
    UiUp,
    UiLocked,
    UiWhoosh,
    GameCommand,
    GameTick,
    GameWrong,
    GameWin,
    GameFail,
    GameFuse,
    BeatCount,
    BeatLifeLost,
    ComboBroken,
    BeatSpeedUp,
    BeatBoss,
    GlitchLaugh,
    StoryBlip,
    CrashSting,
}

private const val C5 = 523.25f

private fun notes(
    wave: Wave,
    stepMillis: Int,
    volume: Float,
    vararg steps: Int,
): List<Tone> =
    steps.mapIndexed { index, step ->
        Tone(
            wave,
            index * stepMillis,
            stepMillis + 10,
            semitone(C5, step),
            volume = volume,
            releaseMillis =
                stepMillis / 2,
        )
    }

fun design(id: SoundId): SoundDesign =
    SoundDesign(
        when (id) {
            SoundId.UiDown -> {
                listOf(Tone(Wave.Square, 0, 45, 700f, 520f, volume = 0.18f))
            }

            SoundId.UiUp -> {
                listOf(Tone(Wave.Square, 0, 70, 560f, 940f, volume = 0.18f))
            }

            SoundId.UiLocked -> {
                listOf(
                    Tone(Wave.Square, 0, 60, 170f, volume = 0.22f, releaseMillis = 10),
                    Tone(Wave.Square, 90, 60, 150f, volume = 0.22f, releaseMillis = 10),
                )
            }

            SoundId.UiWhoosh -> {
                listOf(Tone(Wave.Noise, 0, 240, 1800f, 600f, volume = 0.14f, attackMillis = 90, releaseMillis = 140))
            }

            SoundId.GameCommand -> {
                notes(Wave.Square, 55, 0.2f, 0, 4, 7) + Tone(Wave.Triangle, 165, 140, semitone(C5, 12), volume = 0.3f)
            }

            SoundId.GameTick -> {
                listOf(Tone(Wave.Square, 0, 45, 1320f, 1560f, volume = 0.16f))
            }

            SoundId.GameWrong -> {
                listOf(Tone(Wave.Square, 0, 160, 240f, 140f, volume = 0.24f))
            }

            SoundId.GameWin -> {
                notes(Wave.Square, 70, 0.18f, 0, 4, 7, 12) +
                    Tone(Wave.Triangle, 280, 260, semitone(C5, 12), volume = 0.3f)
            }

            SoundId.GameFail -> {
                notes(Wave.Square, 95, 0.2f, 7, 4, 0, -5) +
                    Tone(Wave.Noise, 380, 120, 400f, volume = 0.1f)
            }

            SoundId.GameFuse -> {
                listOf(
                    Tone(Wave.Noise, 0, 25, 3000f, volume = 0.12f, releaseMillis = 20),
                    Tone(Wave.Square, 0, 20, 1500f, volume = 0.08f),
                )
            }

            SoundId.BeatCount -> {
                listOf(Tone(Wave.Square, 0, 35, 990f, volume = 0.14f, releaseMillis = 15))
            }

            SoundId.BeatLifeLost -> {
                listOf(
                    Tone(Wave.Noise, 0, 70, 2400f, volume = 0.16f, releaseMillis = 50),
                    Tone(Wave.Triangle, 30, 280, 320f, 110f, volume = 0.32f),
                )
            }

            SoundId.ComboBroken -> {
                listOf(
                    Tone(Wave.Square, 0, 55, 440f, 260f, volume = 0.2f),
                    Tone(Wave.Square, 60, 90, 240f, 110f, volume = 0.22f),
                )
            }

            SoundId.BeatSpeedUp -> {
                listOf(Tone(Wave.Triangle, 0, 380, 300f, 1200f, volume = 0.28f)) +
                    notes(Wave.Square, 60, 0.16f, 0, 7, 12, 19).map { it.copy(startMillis = it.startMillis + 300) }
            }

            SoundId.BeatBoss -> {
                (0 until 3).map { index -> Tone(Wave.Square, index * 160, 120, 110f, 98f, volume = 0.26f) }
            }

            SoundId.GlitchLaugh -> {
                listOf(1400f, 900f, 1600f, 800f, 1500f, 700f).mapIndexed { index, hz ->
                    Tone(Wave.Square, index * 45, 40, hz, hz * 0.8f, volume = 0.15f, releaseMillis = 10)
                }
            }

            SoundId.StoryBlip -> {
                listOf(Tone(Wave.Square, 0, 28, 720f, volume = 0.1f, releaseMillis = 12))
            }

            SoundId.CrashSting -> {
                listOf(
                    Tone(Wave.Noise, 0, 260, 3_000f, 400f, volume = 0.2f, attackMillis = 2, releaseMillis = 220),
                    Tone(Wave.Square, 0, 700, 880f, 110f, volume = 0.16f, releaseMillis = 300),
                    Tone(Wave.Square, 40, 660, 660f, 82f, volume = 0.1f, releaseMillis = 300),
                    Tone(Wave.Triangle, 120, 760, 110f, 41f, volume = 0.4f, releaseMillis = 500),
                )
            }
        },
    )

private val melody = listOf(0, 4, 7, 9, 7, 4, 2, 4)
private val bass = listOf(-12, -12, -17, -17)

fun jingle(tempoSpeed: Float): SoundDesign {
    val stepMillis = (180 / tempoSpeed).toInt()
    val lead =
        melody.mapIndexed {
            index,
            step,
            ->
            Tone(Wave.Square, index * stepMillis, stepMillis, semitone(C5, step), volume = 0.12f)
        }
    val low =
        bass.mapIndexed {
            index,
            step,
            ->
            Tone(Wave.Triangle, index * stepMillis * 2, stepMillis * 2, semitone(C5, step), volume = 0.26f)
        }
    return SoundDesign(lead + low)
}
