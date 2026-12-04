package id.harissabil.kompyouter.audio

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SynthTest {
    @Test
    fun everySoundIsAudibleNeverClipsAndEndsQuietly() {
        SoundId.entries.forEach { id ->
            val samples = render(design(id), pitch = 1f)
            val peak = samples.maxOf { abs(it) }
            assertTrue(samples.isNotEmpty(), "$id is empty")
            assertTrue(peak in 0.05f..1f, "$id peak $peak")
            assertTrue(abs(samples.last()) < 0.05f, "$id ends with a click")
        }
    }

    @Test
    fun pitchVariationKeepsTheLengthAndChangesTheSound() {
        val normal = render(design(SoundId.UiUp), pitch = 1f)
        val higher = render(design(SoundId.UiUp), pitch = 1.05f)
        assertEquals(normal.size, higher.size)
        assertTrue(normal.indices.any { normal[it] != higher[it] })
    }

    @Test
    fun theJingleGetsShorterWhenTheTempoRises() {
        val slow = render(jingle(1f), pitch = 1f).size
        val fast = render(jingle(2f), pitch = 1f).size
        assertTrue(fast < slow * 0.6f, "slow $slow fast $fast")
    }
}
