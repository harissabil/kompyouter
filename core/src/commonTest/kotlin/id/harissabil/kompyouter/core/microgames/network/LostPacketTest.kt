package id.harissabil.kompyouter.core.microgames.network

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LostPacketTest {
    private val slowest = Tempo.forCleared(0)

    private fun LostPacketRound.tap(number: Int) =
        LostPacket.handle(
            this,
            Gesture.Tap(
                buttons
                    .first {
                        it.number ==
                            number
                    }.center,
            ),
        )

    @Test
    fun tappingTheMissingNumberWins() {
        val round = LostPacket.start(4, slowest, Level.One)
        assertEquals(1, round.missing.size)
        assertEquals(Outcome.Won, LostPacket.outcome(round.tap(round.missing.single())))
    }

    @Test
    fun levelThreeNeedsBothMissingNumbers() {
        val round = LostPacket.start(4, slowest, Level.Three)
        assertEquals(2, round.missing.size)
        val half = round.tap(round.missing.first())
        assertNull(LostPacket.outcome(half))
        assertEquals(half, half.tap(round.missing.first()))
        assertEquals(Outcome.Won, LostPacket.outcome(half.tap(round.missing.last())))
    }

    @Test
    fun aWrongNumberOrRunningOutOfTimeLoses() {
        val round = LostPacket.start(4, slowest, Level.Two)
        val decoy = round.buttons.first { it.number !in round.missing }.number
        assertEquals(Outcome.Lost, LostPacket.outcome(round.tap(decoy)))
        assertEquals(Outcome.Lost, LostPacket.outcome(LostPacket.tick(round, slowest.microgameMillis)))
    }

    @Test
    fun everyMissingNumberHasAButtonAndButtonsAreUnique() {
        Level.entries.forEach { level ->
            val round = LostPacket.start(11, slowest, level)
            assertTrue(round.missing.all { missing -> round.buttons.any { it.number == missing } })
            assertEquals(
                round.buttons.size,
                round.buttons
                    .map { it.number }
                    .toSet()
                    .size,
            )
        }
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(LostPacket.start(9, slowest, Level.Three), LostPacket.start(9, slowest, Level.Three))
        assertNotEquals(LostPacket.start(9, slowest, Level.Three), LostPacket.start(12, slowest, Level.Three))
    }
}
