package id.harissabil.kompyouter.audio

import kotlin.test.Test
import kotlin.test.assertTrue

class MixerMusicTest {
    private fun ramp(size: Int) = FloatArray(size) { it / size.toFloat() }

    @Test
    fun aLoopFadesInAndWrapsAround() {
        val mixer = Mixer()
        mixer.loop(FloatArray(100) { 0.5f }, keepPhase = false, fadeMillis = 0)
        val out = FloatArray(250)
        mixer.mix(out)
        assertTrue(out.drop(5).all { it == 0.5f })
        assertTrue(!mixer.idle)
    }

    @Test
    fun keepingPhaseStartsTheNewLoopAtTheSamePlaceInTheBar() {
        val mixer = Mixer()
        mixer.loop(ramp(1000), keepPhase = false, fadeMillis = 0)
        mixer.mix(FloatArray(500))
        mixer.loop(ramp(500), keepPhase = true, fadeMillis = 0)
        val next = FloatArray(1)
        mixer.mix(next)
        assertTrue(next[0] in 0.45f..0.55f, "started at ${next[0]}")
    }

    @Test
    fun pausedMusicIsSilentAndEffectsDuckIt() {
        val mixer = Mixer()
        mixer.loop(FloatArray(SAMPLE_RATE) { 0.5f }, keepPhase = false, fadeMillis = 0)
        mixer.musicPaused = true
        val paused = FloatArray(64)
        mixer.mix(paused)
        assertTrue(paused.all { it == 0f })
        mixer.musicPaused = false
        mixer.add(FloatArray(SAMPLE_RATE), volume = 1f)
        val ducked = FloatArray(SAMPLE_RATE / 10)
        repeat(4) { mixer.mix(ducked) }
        assertTrue(ducked.last() < 0.3f, "ducked to ${ducked.last()}")
    }
}
