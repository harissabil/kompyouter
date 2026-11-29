package id.harissabil.kompyouter.core.microgames.network

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Microgame
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.game.Swipe
import id.harissabil.kompyouter.core.game.Tempo
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.random.Random

enum class Mark { Triangle, Circle, Square, Diamond }

data class House(
    val mark: Mark,
    val center: ScenePoint,
)

sealed interface Packet {
    val mark: Mark

    data class Waiting(
        override val mark: Mark,
        val spawnAtMillis: Long,
    ) : Packet

    data class Riding(
        override val mark: Mark,
        val x: Float,
    ) : Packet

    data class Flying(
        override val mark: Mark,
        val fromX: Float,
        val house: House,
        val launchedAtMillis: Long,
    ) : Packet

    data class Delivered(
        override val mark: Mark,
        val house: House,
        val deliveredAtMillis: Long,
    ) : Packet
}

data class PacketRushRound(
    val houses: List<House>,
    val packets: List<Packet>,
    val speed: Float,
    val durationMillis: Long,
    val elapsedMillis: Long,
    val overflowed: Boolean,
)

object PacketRush : Microgame<PacketRushRound, Swipe> {
    val JUNCTION = ScenePoint(630f, 380f)
    const val SPAWN_X = -60f
    const val STOP_X = 540f
    const val SPACING = 150f
    const val FLIGHT_MILLIS = 300L
    private const val BASE_SPEED = 0.25f
    private const val SPAWN_INTERVAL_MILLIS = 1_100f

    private val threeHouses =
        listOf(ScenePoint(930f, 228f), ScenePoint(1130f, 368f), ScenePoint(930f, 498f))
    private val fourHouses =
        listOf(ScenePoint(900f, 150f), ScenePoint(1130f, 250f), ScenePoint(1130f, 420f), ScenePoint(900f, 500f))

    override val id = MicrogameId.PacketRush
    override val district = District.NetworkDocks

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): PacketRushRound {
        val random = Random(seed)
        val centers =
            when (level) {
                Level.One, Level.Two -> threeHouses
                Level.Three -> fourHouses
            }
        val packetCount =
            when (level) {
                Level.One -> 4
                Level.Two -> 5
                Level.Three -> 6
            }
        val marks = Mark.entries.shuffled(random).take(centers.size)
        return PacketRushRound(
            houses = marks.zip(centers, ::House),
            packets =
                List(packetCount) { index ->
                    Packet.Waiting(marks.random(random), (index * SPAWN_INTERVAL_MILLIS / tempo.speed).toLong())
                },
            speed = BASE_SPEED * tempo.speed,
            durationMillis = tempo.microgameMillis,
            elapsedMillis = 0,
            overflowed = false,
        )
    }

    override fun tick(
        round: PacketRushRound,
        elapsedMillis: Long,
    ): PacketRushRound {
        val step = round.speed * (elapsedMillis - round.elapsedMillis)
        var aheadX: Float? = null
        var overflowed = round.overflowed
        val packets =
            round.packets.map { packet ->
                when (packet) {
                    is Packet.Waiting -> {
                        val limit = aheadX?.let { it - SPACING } ?: STOP_X
                        when {
                            packet.spawnAtMillis > elapsedMillis -> {
                                packet
                            }

                            limit < SPAWN_X -> {
                                overflowed = true
                                packet
                            }

                            else -> {
                                val travelled = round.speed * (elapsedMillis - packet.spawnAtMillis)
                                val x = minOf(SPAWN_X + travelled, limit)
                                Packet.Riding(packet.mark, x).also { aheadX = x }
                            }
                        }
                    }

                    is Packet.Riding -> {
                        val limit = aheadX?.let { it - SPACING } ?: STOP_X
                        val x = maxOf(packet.x, minOf(packet.x + step, limit))
                        Packet.Riding(packet.mark, x).also { aheadX = x }
                    }

                    is Packet.Flying -> {
                        if (elapsedMillis - packet.launchedAtMillis >= FLIGHT_MILLIS) {
                            Packet.Delivered(packet.mark, packet.house, packet.launchedAtMillis + FLIGHT_MILLIS)
                        } else {
                            packet
                        }
                    }

                    is Packet.Delivered -> {
                        packet
                    }
                }
            }
        return round.copy(packets = packets, elapsedMillis = elapsedMillis, overflowed = overflowed)
    }

    override fun handle(
        round: PacketRushRound,
        input: Swipe,
    ): PacketRushRound {
        val front = round.packets.indexOfFirst { it is Packet.Riding }
        val packet = round.packets.getOrNull(front)
        if (input.dx <= 0f || packet !is Packet.Riding || outcome(round) != null) return round
        val flying = Packet.Flying(packet.mark, packet.x, houseToward(round.houses, input), round.elapsedMillis)
        return round.copy(packets = round.packets.mapIndexed { index, it -> if (index == front) flying else it })
    }

    override fun outcome(round: PacketRushRound): Outcome? {
        val delivered = round.packets.filterIsInstance<Packet.Delivered>()
        return when {
            round.overflowed || delivered.any { it.house.mark != it.mark } -> Outcome.Lost
            delivered.size == round.packets.size -> Outcome.Won
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
    }

    private fun houseToward(
        houses: List<House>,
        swipe: Swipe,
    ): House {
        val swipeAngle = atan2(swipe.dy, swipe.dx)
        return houses.minBy { house ->
            abs(swipeAngle - atan2(house.center.y - JUNCTION.y, house.center.x - JUNCTION.x))
        }
    }
}
