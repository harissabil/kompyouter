package id.harissabil.kompyouter.core.microgames.network

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.game.Tempo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class FirewallTest {
    private val slowest = Tempo.forCleared(0)

    private fun play(
        level: Level,
        tapWhen: (Incoming) -> Boolean,
    ): FirewallRound {
        var round = Firewall.start(seed = 3, tempo = slowest, level = level)
        var now = 0L
        while (Firewall.outcome(round) == null) {
            now += 16
            round = Firewall.tick(round, now)
            round.incoming
                .filter { it.flight == Flight.Flying && tapWhen(it) && round.xOf(it) > 200f }
                .forEach { round = Firewall.handle(round, Gesture.Tap(ScenePoint(round.xOf(it), it.laneY))) }
        }
        return round
    }

    private fun Incoming.disguise(): Disguise? =
        when (val visitor = visitor) {
            is Visitor.Spiky -> visitor.disguise
            is Visitor.Friend -> null
        }

    @Test
    fun blockingOnlyTheSpikyPacketsWins() {
        Level.entries.forEach { level ->
            assertEquals(Outcome.Won, Firewall.outcome(play(level) { it.visitor is Visitor.Spiky }), "level $level")
        }
    }

    @Test
    fun lettingASpikyPacketThroughLoses() {
        assertEquals(Outcome.Lost, Firewall.outcome(play(Level.One) { false }))
    }

    @Test
    fun blockingAFriendlyPacketLoses() {
        assertEquals(Outcome.Lost, Firewall.outcome(play(Level.One) { it.visitor is Visitor.Friend }))
    }

    @Test
    fun laterLevelsDisguiseSpikyPackets() {
        assertTrue(Firewall.start(3, slowest, Level.Three).incoming.any { it.disguise() == Disguise.Envelope })
        assertTrue(Firewall.start(3, slowest, Level.One).incoming.none { it.disguise() == Disguise.Envelope })
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(Firewall.start(9, slowest, Level.Two), Firewall.start(9, slowest, Level.Two))
        assertNotEquals(Firewall.start(9, slowest, Level.Two), Firewall.start(10, slowest, Level.Two))
    }
}
