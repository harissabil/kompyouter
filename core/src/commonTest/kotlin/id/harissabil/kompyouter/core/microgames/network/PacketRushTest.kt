package id.harissabil.kompyouter.core.microgames.network

import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Swipe
import id.harissabil.kompyouter.core.game.Tempo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class PacketRushTest {
    private val slowest = Tempo.forCleared(0)

    private fun swipeToward(house: House) =
        Swipe(house.center.x - PacketRush.JUNCTION.x, house.center.y - PacketRush.JUNCTION.y)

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
        val finished = play(round) { current, packet -> current.houses.first { it.mark == packet.mark } }
        assertEquals(Outcome.Won, PacketRush.outcome(finished))
        assertEquals(4, finished.packets.filterIsInstance<Packet.Delivered>().size)
    }

    @Test
    fun routingAPacketToTheWrongHouseLoses() {
        val round = PacketRush.start(seed = 7, tempo = slowest, level = Level.One)
        val finished = play(round) { current, packet -> current.houses.first { it.mark != packet.mark } }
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
        while (!round.overflowed && now < slowest.microgameMillis) {
            now += 16
            round = PacketRush.tick(round, now)
        }
        assertEquals(Outcome.Lost, PacketRush.outcome(round))
        val riding = round.packets.filterIsInstance<Packet.Riding>().map { it.x }
        assertEquals(PacketRush.STOP_X, riding.first())
        riding.zipWithNext { ahead, behind -> assertEquals(PacketRush.SPACING, ahead - behind) }
    }

    @Test
    fun swipesBackwardsOrBeforeAnyPacketArrivesAreIgnored() {
        val round = PacketRush.tick(PacketRush.start(seed = 7, tempo = slowest, level = Level.One), 10)
        assertEquals(round, PacketRush.handle(round, Swipe(dx = -50f, dy = 0f)))
        val empty = PacketRush.start(seed = 7, tempo = slowest, level = Level.One)
        assertEquals(empty, PacketRush.handle(empty, Swipe(dx = 50f, dy = 0f)))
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
                Swipe(50f, 0f),
            )
        val flying = routed.packets.first() as Packet.Flying
        val delivered = PacketRush.tick(routed, flying.launchedAtMillis + PacketRush.FLIGHT_MILLIS + 40).packets.first()
        assertIs<Packet.Delivered>(delivered)
        assertEquals(flying.launchedAtMillis + PacketRush.FLIGHT_MILLIS, delivered.deliveredAtMillis)
    }

    @Test
    fun higherLevelsAddPacketsAndHouses() {
        val sizes =
            Level.entries.map { level ->
                val round = PacketRush.start(seed = 7, tempo = slowest, level = level)
                round.houses.size to round.packets.size
            }
        assertEquals(listOf(3 to 4, 3 to 5, 4 to 6), sizes)
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        val tempo = Tempo.forCleared(8)
        assertEquals(PacketRush.start(99, tempo, Level.Two), PacketRush.start(99, tempo, Level.Two))
        assertNotEquals(PacketRush.start(99, tempo, Level.Two), PacketRush.start(100, tempo, Level.Two))
    }
}
