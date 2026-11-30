package id.harissabil.kompyouter.audio

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MusicTest {
    private fun hasMotif(score: Score): Boolean {
        val lead = score.hits.filter { it.voice == Voice.Lead }.sortedBy { it.step }
        return lead.windowed(4).any { notes ->
            val steps = notes.zipWithNext { a, b -> b.semitone - a.semitone }
            val shape = steps == listOf(4, 3, -2) || steps == listOf(3, 4, -2)
            val unit = notes[0].length
            shape && notes.map { it.length } == listOf(unit, unit, unit * 2, unit * 2)
        }
    }

    @Test
    fun everyTrackCarriesTheKompyMotif() {
        Track.entries.forEach { assertTrue(hasMotif(score(it)), "$it has no motif") }
    }

    @Test
    fun loopsAreWholeBarsAndNeverClip() {
        Track.entries.forEach { track ->
            val score = score(track)
            val loop = renderTrack(track, 1f)
            val expected = (score.steps * score.stepMillis * SAMPLE_RATE / 1000).roundToInt()
            assertTrue(abs(loop.size - expected) <= 1, "$track length ${loop.size} vs $expected")
            assertTrue(loop.maxOf { abs(it) } <= 0.951f, "$track clips")
            assertTrue(loop.maxOf { abs(it) } > 0.1f, "$track is silent")
        }
    }

    @Test
    fun theDistrictLoopSpeedsUpWithTheRun() {
        val slow = renderTrack(Track.Docks, 1f).size
        val fast = renderTrack(Track.Docks, 2f).size
        assertTrue(abs(fast * 2 - slow) <= 2, "slow $slow fast $fast")
        assertTrue(followsTempo(Track.Docks))
        assertTrue(!followsTempo(Track.Title))
    }
}
