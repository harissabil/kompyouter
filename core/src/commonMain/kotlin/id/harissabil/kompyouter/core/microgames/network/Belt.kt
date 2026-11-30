package id.harissabil.kompyouter.core.microgames.network

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.ScenePoint
import kotlin.math.abs
import kotlin.math.atan2

enum class Mark { Triangle, Circle, Square, Diamond }

data class House(
    val mark: Mark,
    val center: ScenePoint,
)

sealed interface Cargo {
    data class Letter(
        val mark: Mark,
    ) : Cargo

    data object Spiky : Cargo
}

sealed interface Packet {
    val cargo: Cargo

    data class Waiting(
        override val cargo: Cargo,
        val spawnAtMillis: Long,
    ) : Packet

    data class Riding(
        override val cargo: Cargo,
        val x: Float,
    ) : Packet

    data class Flying(
        override val cargo: Cargo,
        val fromX: Float,
        val house: House,
        val launchedAtMillis: Long,
    ) : Packet

    data class Delivered(
        override val cargo: Cargo,
        val house: House,
        val deliveredAtMillis: Long,
    ) : Packet {
        val correct: Boolean
            get() =
                when (cargo) {
                    is Cargo.Letter -> cargo.mark == house.mark
                    Cargo.Spiky -> false
                }
    }

    data class Dropped(
        override val cargo: Cargo,
        val atMillis: Long,
    ) : Packet

    data class Blocked(
        override val cargo: Cargo,
        val x: Float,
        val atMillis: Long,
    ) : Packet
}

object Belt {
    val JUNCTION = ScenePoint(630f, 380f)
    const val SPAWN_X = -60f
    const val STOP_X = 540f
    const val SPACING = 150f
    const val PACKET_Y = 335f
    const val FLIGHT_MILLIS = 300L
    const val TAP_RADIUS = 70f

    fun advance(
        packets: List<Packet>,
        speed: Float,
        fromMillis: Long,
        toMillis: Long,
    ): List<Packet> {
        val step = speed * (toMillis - fromMillis)
        var aheadX: Float? = null
        return packets.map { packet ->
            when (packet) {
                is Packet.Waiting -> {
                    val limit = aheadX?.let { it - SPACING } ?: STOP_X
                    when {
                        packet.spawnAtMillis > toMillis -> {
                            packet
                        }

                        limit < SPAWN_X -> {
                            Packet.Dropped(packet.cargo, toMillis)
                        }

                        else -> {
                            val x = minOf(SPAWN_X + speed * (toMillis - packet.spawnAtMillis), limit)
                            Packet.Riding(packet.cargo, x).also { aheadX = x }
                        }
                    }
                }

                is Packet.Riding -> {
                    val limit = aheadX?.let { it - SPACING } ?: STOP_X
                    val x = maxOf(packet.x, minOf(packet.x + step, limit))
                    Packet.Riding(packet.cargo, x).also { aheadX = x }
                }

                is Packet.Flying -> {
                    if (toMillis - packet.launchedAtMillis >= FLIGHT_MILLIS) {
                        Packet.Delivered(packet.cargo, packet.house, packet.launchedAtMillis + FLIGHT_MILLIS)
                    } else {
                        packet
                    }
                }

                is Packet.Delivered, is Packet.Dropped, is Packet.Blocked -> {
                    packet
                }
            }
        }
    }

    fun route(
        packets: List<Packet>,
        houses: List<House>,
        swipe: Gesture.Swipe,
        nowMillis: Long,
    ): List<Packet> {
        val front = packets.indexOfFirst { it is Packet.Riding }
        val packet = packets.getOrNull(front)
        if (swipe.dx <= 0f || packet !is Packet.Riding) return packets
        val flying = Packet.Flying(packet.cargo, packet.x, houseToward(houses, swipe), nowMillis)
        return packets.mapIndexed { index, it -> if (index == front) flying else it }
    }

    fun ridingAt(
        packets: List<Packet>,
        at: ScenePoint,
    ): Int =
        packets.indexOfFirst { packet ->
            packet is Packet.Riding && abs(packet.x - at.x) < TAP_RADIUS && abs(PACKET_Y - at.y) < TAP_RADIUS
        }

    private fun houseToward(
        houses: List<House>,
        swipe: Gesture.Swipe,
    ): House {
        val swipeAngle = atan2(swipe.dy, swipe.dx)
        return houses.minBy { house ->
            abs(swipeAngle - atan2(house.center.y - JUNCTION.y, house.center.x - JUNCTION.x))
        }
    }
}
