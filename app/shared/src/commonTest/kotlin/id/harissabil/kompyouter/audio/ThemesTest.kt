package id.harissabil.kompyouter.audio

import kotlin.test.Test
import kotlin.test.assertEquals

class ThemesTest {
    private data class Sketch(
        val notes: Int,
        val introSteps: Int,
        val loopSteps: Int,
        val checksum: Long,
    )

    private val voiceOrder =
        mapOf(
            Voice.Lead to 0,
            Voice.Lead2 to 1,
            Voice.Arp to 2,
            Voice.Bass to 3,
            Voice.Glitch to 4,
            Voice.Kick to 5,
            Voice.Snare to 6,
            Voice.Hat to 7,
            Voice.Crash to 8,
            Voice.Swell to 9,
        )

    private fun Score.sketch(): Sketch {
        val checksum =
            hits.fold(0L) { sum, hit ->
                (
                    sum * 31 + hit.step * 1009L + hit.length * 101L + voiceOrder.getValue(hit.voice) * 7L +
                        hit.semitone * 13L +
                        (hit.slide ?: -99) * 17L
                ).mod(1_000_000_007L)
            }
        return Sketch(hits.size, introSteps, steps - introSteps, checksum)
    }

    @Test
    fun portedTracksMatchThePythonSketches() {
        assertEquals(Sketch(859, 32, 256, 892_108_210), score(Track.SiliconBoss).sketch())
        assertEquals(Sketch(1118, 64, 320, 652_374_445), score(Track.Kernel).sketch())
        assertEquals(Sketch(276, 32, 256, 949_291_634), score(Track.Ending).sketch())
        assertEquals(Sketch(451, 32, 256, 968_427_272), score(Track.Dungeon).sketch())
        assertEquals(Sketch(613, 32, 256, 263_135_977), score(Track.Credits).sketch())
        assertEquals(Sketch(664, 32, 256, 571_579_171), score(Track.Party).sketch())
    }

    @Test
    fun everyDistrictBossPlaysTheSharedTheme() {
        val theme = score(Track.SiliconBoss).hits
        listOf(Track.DinerBoss, Track.DocksBoss, Track.MemoryBoss, Track.LibraryBoss).forEach {
            assertEquals(theme, score(it).hits, "$it")
        }
    }

    @Test
    fun theIntroPlaysOnceAndTheLoopStartsAfterIt() {
        val introTracks =
            listOf(
                Track.SiliconBoss,
                Track.Dungeon,
                Track.Kernel,
                Track.Ending,
                Track.Credits,
                Track.Party,
            )
        introTracks.forEach { track ->
            val score = score(track)
            val music = renderTrack(track, 1f)
            assertEquals(stepFrame(track, score.introSteps), music.loopStart, "$track")
        }
        assertEquals(0, renderTrack(Track.Docks, 1f).loopStart)
        assertEquals((2 + 8) * 16, ENDING_CLIMAX_STEP)
    }
}
