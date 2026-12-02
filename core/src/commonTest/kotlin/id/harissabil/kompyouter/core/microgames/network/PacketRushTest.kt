package id.harissabil.kompyouter.core.microgames.network

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.ActionBudget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class PacketRushTest {
    private val slowest = Tempo.forCleared(0)

    private fun swipe(
        dx: Float,
        dy: Float,
    ) = Gesture.Swipe(ScenePoint(500f, 300f), ScenePoint(500f + dx, 300f + dy))

    private fun swipeToward(house: House) = swipe(house.center.x - Belt.JUNCTION.x, house.center.y - Belt.JUNCTION.y)

    private fun PacketRushRound.front(): Packet.Riding = packets.first { it is Packet.Riding } as Packet.Riding

    private fun play(
        round: PacketRushRound,
        chooseHouse: (PacketRushRound, Packet.Riding) -> House,
    ): PacketRushRound {
        var current = round
        var now = 0L
        while (PacketRush.outcome(current) == null) {
            now += 16
            current = PacketRush.tick(current, now)
            if (current.packets.any { it is Packet.Riding }) {
                current = PacketRush.handle(current, swipeToward(chooseHouse(current, current.front())))
            }
        }
        return current
    }

    @Test
    fun routingEveryPacketToItsMatchingHouseWins() {
        val round = PacketRush.start(seed = 7, tempo = slowest, level = Level.One)
        val finished =
            play(round) { current, packet ->
                current.houses.first {
                    it.mark ==
                        (packet.cargo as Cargo.Letter).mark
                }
            }
        assertEquals(Outcome.Won, PacketRush.outcome(finished))
        assertEquals(3, finished.packets.filterIsInstance<Packet.Delivered>().size)
    }

    @Test
    fun routingAPacketToTheWrongHouseLoses() {
        val round = PacketRush.start(seed = 7, tempo = slowest, level = Level.One)
        val finished =
            play(round) { current, packet ->
                current.houses.first {
                    it.mark !=
                        (packet.cargo as Cargo.Letter).mark
                }
            }
        assertEquals(Outcome.Lost, PacketRush.outcome(finished))
    }

    @Test
    fun runningOutOfTimeLoses() {
        val round = PacketRush.start(seed = 7, tempo = slowest, level = Level.One)
        assertNull(PacketRush.outcome(PacketRush.tick(round, slowest.microgameMillis - 1)))
        assertEquals(Outcome.Lost, PacketRush.outcome(PacketRush.tick(round, slowest.microgameMillis)))
    }

    @Test
    fun packetsQueueAtTheJunctionAndOverflowTheBeltWhenNobodyRoutes() {
        var round = PacketRush.start(seed = 7, tempo = slowest, level = Level.Three)
        var now = 0L
        while (round.packets.none { it is Packet.Dropped } && now < slowest.microgameMillis) {
            now += 16
            round = PacketRush.tick(round, now)
        }
        assertEquals(Outcome.Lost, PacketRush.outcome(round))
        val riding = round.packets.filterIsInstance<Packet.Riding>().map { it.x }
        assertEquals(Belt.STOP_X, riding.first())
        riding.zipWithNext { ahead, behind -> assertEquals(Belt.SPACING, ahead - behind) }
    }

    @Test
    fun swipesBackwardsOrBeforeAnyPacketArrivesAreIgnored() {
        val round = PacketRush.tick(PacketRush.start(seed = 7, tempo = slowest, level = Level.One), 10)
        assertEquals(round, PacketRush.handle(round, swipe(dx = -50f, dy = 0f)))
        val empty = PacketRush.start(seed = 7, tempo = slowest, level = Level.One)
        assertEquals(empty, PacketRush.handle(empty, swipe(dx = 50f, dy = 0f)))
    }

    @Test
    fun aSwipeSendsTheFrontPacketToTheHouseItPointsAt() {
        val round = PacketRush.tick(PacketRush.start(seed = 7, tempo = slowest, level = Level.Three), 10)
        round.houses.forEach { house ->
            val flying = PacketRush.handle(round, swipeToward(house)).packets.first()
            assertIs<Packet.Flying>(flying)
            assertEquals(house, flying.house)
        }
    }

    @Test
    fun aDeliveredPacketRecordsWhenItArrived() {
        val routed =
            PacketRush.handle(
                PacketRush.tick(PacketRush.start(seed = 7, tempo = slowest, level = Level.One), 10),
                swipe(50f, 0f),
            )
        val flying = routed.packets.first() as Packet.Flying
        val delivered = PacketRush.tick(routed, flying.launchedAtMillis + Belt.FLIGHT_MILLIS + 40).packets.first()
        assertIs<Packet.Delivered>(delivered)
        assertEquals(flying.launchedAtMillis + Belt.FLIGHT_MILLIS, delivered.deliveredAtMillis)
    }

    @Test
    fun higherLevelsAddPacketsAndHouses() {
        val sizes =
            Level.entries.map { level ->
                val round = PacketRush.start(seed = 7, tempo = slowest, level = level)
                ActionBudget.checkMicrogame(round.packets.size, level, "Packet Rush")
                round.houses.size to round.packets.size
            }
        assertEquals(listOf(3 to 3, 3 to 4, 4 to 6), sizes)
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        val tempo = Tempo.forCleared(8)
        assertEquals(PacketRush.start(99, tempo, Level.Two), PacketRush.start(99, tempo, Level.Two))
        assertNotEquals(PacketRush.start(99, tempo, Level.Two), PacketRush.start(100, tempo, Level.Two))
    }
}
