package id.harissabil.kompyouter.core.microgames.silicon

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.ActionBudget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PixelMixTest {
    private val slowest = Tempo.forCleared(0)

    private fun PixelMixRound.press(channel: Channel) =
        PixelMix.handle(this, Gesture.Tap(ScenePoint(PixelMix.buttonX.getValue(channel), PixelMix.BUTTON_Y)))

    private fun PixelMixRound.solve(): PixelMixRound =
        Channel.entries.fold(this) { round, channel ->
            generateSequence(round) { it.press(channel) }.first { it.pixel[channel] == target[channel] }
        }

    private fun PixelMixRound.pressesToSolve(): Int =
        Channel.entries.sumOf { channel ->
            generateSequence(this) { it.press(channel) }.indexOfFirst { it.pixel[channel] == target[channel] }
        }

    @Test
    fun everyRoundFitsTheActionBudget() {
        Level.entries.forEach { level ->
            (0L until 50L).forEach { seed ->
                ActionBudget.checkMicrogame(PixelMix.start(seed, slowest, level).pressesToSolve(), level, "Pixel Mix")
            }
        }
    }

    @Test
    fun matchingEveryChannelWins() {
        Level.entries.forEach { level ->
            (0L until 20L).forEach { seed ->
                val round = PixelMix.start(seed, slowest, level)
                assertNull(PixelMix.outcome(round))
                assertEquals(Outcome.Won, PixelMix.outcome(round.solve()))
            }
        }
    }

    @Test
    fun buttonsCycleThroughTheLevelsStrengths() {
        val one = PixelMix.start(1, slowest, Level.One)
        assertEquals(Pixel.Black, one.pixel)
        assertEquals(Strength.Full, one.press(Channel.Red).pixel.red)
        assertEquals(
            Strength.Off,
            one
                .press(Channel.Red)
                .press(Channel.Red)
                .pixel.red,
        )
        val three = PixelMix.start(1, slowest, Level.Three)
        val off = generateSequence(three) { it.press(Channel.Green) }.first { it.pixel.green == Strength.Off }
        assertEquals(Strength.Half, off.press(Channel.Green).pixel.green)
        assertTrue(Channel.entries.any { three.target[it] == Strength.Half })
    }

    @Test
    fun runningOutOfTimeLoses() {
        val round = PixelMix.start(5, slowest, Level.Two)
        assertEquals(Outcome.Lost, PixelMix.outcome(PixelMix.tick(round, slowest.microgameMillis)))
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(PixelMix.start(9, slowest, Level.Three), PixelMix.start(9, slowest, Level.Three))
        assertTrue((0L until 10L).map { PixelMix.start(it, slowest, Level.Two) }.toSet().size > 1)
    }
}
