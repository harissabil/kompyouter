package id.harissabil.kompyouter.audio

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class SoundPlayerTest {
    private class RecordingOut : AudioOut {
        val loops = mutableListOf<Pair<MusicLoop?, Boolean>>()
        val played = mutableListOf<FloatArray>()

        override fun play(
            samples: FloatArray,
            volume: Float,
        ) {
            played += samples
        }

        override fun loop(
            music: MusicLoop?,
            keepPhase: Boolean,
        ) {
            loops += music to keepPhase
        }

        override fun skipMusic(toFrame: Int) = Unit

        override fun musicVolume(volume: Float) = Unit

        override fun pauseMusic(paused: Boolean) = Unit
    }

    private val out = RecordingOut()
    private val player = SoundPlayer(out) { Volumes(1f, 1f) }

    private fun framesUntil(done: () -> Boolean) {
        repeat(5_000) {
            if (done()) return
            player.renderAhead()
        }
        error("music never finished rendering")
    }

    @Test
    fun aPreparedTrackIsRenderedAheadAndStartsTheMomentItIsWanted() {
        player.music(Track.Silicon)
        framesUntil { out.loops.isNotEmpty() }
        player.prepare(listOf(Track.Memory to 1.5f))
        repeat(5_000) { player.renderAhead() }
        val before = out.loops.size
        player.music(Track.Memory, 1.5f)
        assertEquals(before + 1, out.loops.size)
        assertTrue(
            renderTrack(Track.Memory, 1.5f).samples.contentEquals(
                out.loops
                    .last()
                    .first
                    ?.samples,
            ),
        )
    }

    @Test
    fun aTrackThatIsNotReadyRendersOverFramesAndThenStartsOnceWithTheSameSamples() {
        player.music(Track.Docks)
        assertTrue(out.loops.isEmpty())
        framesUntil { out.loops.isNotEmpty() }
        assertEquals(1, out.loops.size)
        assertTrue(
            renderTrack(Track.Docks, 1f).samples.contentEquals(
                out.loops
                    .single()
                    .first
                    ?.samples,
            ),
        )
    }

    @Test
    fun theNextTempoAndTheBossAreRenderedAheadSoTheyStartAtOnce() {
        player.music(Track.Docks)
        framesUntil { out.loops.isNotEmpty() }
        repeat(3_000) { player.renderAhead() }
        player.music(Track.Docks, 1.25f)
        assertEquals(2, out.loops.size)
        assertTrue(out.loops.last().second)
        repeat(3_000) { player.renderAhead() }
        player.music(Track.DocksBoss, 1.25f)
        assertEquals(3, out.loops.size)
        assertEquals(false, out.loops.last().second)
    }

    @Test
    fun theOldMusicKeepsPlayingUntilTheNewTrackIsReadyAndGoingBackDoesNotRestartIt() {
        player.music(Track.Docks)
        framesUntil { out.loops.isNotEmpty() }
        player.music(Track.Kernel)
        player.music(Track.Docks)
        repeat(50) { player.renderAhead() }
        assertEquals(1, out.loops.size)
    }

    @Test
    fun stoppingMusicIsImmediate() {
        player.music(Track.Docks)
        framesUntil { out.loops.isNotEmpty() }
        player.music(null)
        assertEquals(null, out.loops.last().first)
    }

    @Test
    fun theJingleIsRenderedOncePerTempo() {
        player.playJingle(1.25f)
        player.playJingle(1.25f)
        assertSame(out.played[0], out.played[1])
    }

    @Test
    fun askingForThePlayingTrackFromTheStartRestartsItAndOtherwiseLeavesItAlone() {
        player.music(Track.Party)
        framesUntil { out.loops.isNotEmpty() }
        player.music(Track.Party)
        assertEquals(1, out.loops.size)
        player.music(Track.Party, fromStart = true)
        assertEquals(2, out.loops.size)
        assertEquals(false, out.loops.last().second)
        assertSame(out.loops.first().first, out.loops.last().first)
    }
}
