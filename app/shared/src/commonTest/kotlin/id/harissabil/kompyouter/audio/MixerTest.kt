package id.harissabil.kompyouter.audio

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertTrue

class MixerTest {
    @Test
    fun voicesAreSummedScaledAndClamped() {
        val mixer = Mixer()
        mixer.add(floatArrayOf(0.5f, 0.5f, 0.5f), volume = 1f)
        mixer.add(floatArrayOf(0.8f, 0.2f), volume = 0.5f)
        mixer.add(floatArrayOf(1f), volume = 1f)
        val out = FloatArray(4)
        mixer.mix(out)
        assertContentEquals(floatArrayOf(1f, 0.6f, 0.5f, 0f), out)
    }

    @Test
    fun finishedVoicesLeaveAndLongOnesContinue() {
        val mixer = Mixer()
        mixer.add(FloatArray(6) { 0.1f }, volume = 1f)
        val out = FloatArray(4)
        mixer.mix(out)
        assertTrue(!mixer.idle)
        mixer.mix(out)
        assertContentEquals(floatArrayOf(0.1f, 0.1f, 0f, 0f), out)
        assertTrue(mixer.idle)
    }
}
