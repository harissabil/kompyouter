package id.harissabil.kompyouter.core.microgames.network

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.ActionBudget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class TrafficJamTest {
    private val slowest = Tempo.forCleared(0)

    private fun swipeToward(house: House) = Gesture.Swipe(Belt.JUNCTION, house.center)

    private fun play(route: (TrafficJamRound, Packet.Riding) -> Gesture): TrafficJamRound {
        var round = TrafficJam.start(seed = 2, tempo = slowest, level = Level.One)
        var now = 0L
        while (TrafficJam.outcome(round) == null) {
            now += 16
            round = TrafficJam.tick(round, now)
            val front = round.packets.filterIsInstance<Packet.Riding>().firstOrNull()
            if (front != null && front.x >= Belt.STOP_X - 1f) round = TrafficJam.handle(round, route(round, front))
        }
        return round
    }

    private fun correct(
        round: TrafficJamRound,
        front: Packet.Riding,
    ): Gesture =
        when (val cargo = front.cargo) {
            is Cargo.Letter -> swipeToward(round.houses.first { it.mark == cargo.mark })
            Cargo.Spiky -> Gesture.Tap(ScenePoint(front.x, Belt.PACKET_Y))
        }

    @Test
    fun routingLettersAndTappingSpikyPacketsSurvivesTheJam() {
        val finished = play(::correct)
        assertEquals(Outcome.Won, TrafficJam.outcome(finished))
        assertEquals(0, finished.wrong)
        assertTrue(finished.packets.any { it is Packet.Blocked })
        val actions = finished.packets.count { it is Packet.Delivered || it is Packet.Blocked }
        ActionBudget.checkBoss(actions, finished.durationMillis, "Traffic Jam")
    }

    @Test
    fun theSlowestJamSendsAboutSixteenPackets() {
        assertEquals(16, TrafficJam.start(2, slowest, Level.One).packets.size)
    }

    @Test
    fun routingEverythingToOneHouseLosesAfterThreeWrongs() {
        val finished = play { round, _ -> swipeToward(round.houses.first()) }
        assertEquals(Outcome.Lost, TrafficJam.outcome(finished))
        assertEquals(TrafficJam.WRONG_LIMIT, finished.wrong)
    }

    @Test
    fun aFasterTempoMakesTheBossShorter() {
        assertEquals(25_000L, TrafficJam.start(2, slowest, Level.One).durationMillis)
        assertEquals(15_000L, TrafficJam.start(2, Tempo.forCleared(16), Level.One).durationMillis)
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(TrafficJam.start(9, slowest, Level.One), TrafficJam.start(9, slowest, Level.One))
        assertNotEquals(TrafficJam.start(9, slowest, Level.One), TrafficJam.start(10, slowest, Level.One))
    }
}
