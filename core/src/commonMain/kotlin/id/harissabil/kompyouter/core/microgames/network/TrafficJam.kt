package id.harissabil.kompyouter.core.microgames.network

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Microgame
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.game.Timed
import kotlin.math.roundToLong
import kotlin.random.Random

data class TrafficJamRound(
    val houses: List<House>,
    val packets: List<Packet>,
    val speed: Float,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed {
    val badIn: Int
        get() = packets.count { it is Packet.Delivered && it.cargo == Cargo.Spiky }

    val wrong: Int
        get() =
            packets.count { packet ->
                when (packet) {
                    is Packet.Delivered -> !packet.correct
                    is Packet.Dropped, is Packet.Blocked -> packet.cargo is Cargo.Letter
                    is Packet.Waiting, is Packet.Riding, is Packet.Flying -> false
                }
            }
}

object TrafficJam : Microgame<TrafficJamRound> {
    const val WRONG_LIMIT = 3
    private const val BASE_DURATION_MILLIS = 25_000f
    private const val DURATION_DROP_PER_SPEED = 10_000f
    private const val SPAWN_INTERVAL_MILLIS = 1_000f
    private const val SPIKY_CHANCE = 0.3f

    override val id = MicrogameId.TrafficJam
    override val district = District.NetworkDocks

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): TrafficJamRound {
        val random = Random(seed)
        val marks = Mark.entries.shuffled(random).take(PacketRush.threeHouses.size)
        val duration = (BASE_DURATION_MILLIS - (tempo.speed - 1f) * DURATION_DROP_PER_SPEED).roundToLong()
        val interval = SPAWN_INTERVAL_MILLIS / tempo.speed
        val count = (duration / interval).toInt()
        return TrafficJamRound(
            houses = marks.zip(PacketRush.threeHouses, ::House),
            packets =
                List(count) { index ->
                    val cargo =
                        if (random.nextFloat() <
                            SPIKY_CHANCE
                        ) {
                            Cargo.Spiky
                        } else {
                            Cargo.Letter(marks.random(random))
                        }
                    Packet.Waiting(cargo, (index * interval).toLong())
                },
            speed = PacketRush.BASE_SPEED * tempo.speed,
            durationMillis = duration,
            elapsedMillis = 0,
        )
    }

    override fun tick(
        round: TrafficJamRound,
        elapsedMillis: Long,
    ): TrafficJamRound =
        round.copy(
            packets = Belt.advance(round.packets, round.speed, round.elapsedMillis, elapsedMillis),
            elapsedMillis = elapsedMillis,
        )

    override fun handle(
        round: TrafficJamRound,
        gesture: Gesture,
    ): TrafficJamRound {
        if (outcome(round) != null) return round
        return when (gesture) {
            is Gesture.Swipe -> {
                round.copy(packets = Belt.route(round.packets, round.houses, gesture, round.elapsedMillis))
            }

            is Gesture.Tap -> {
                val index = Belt.ridingAt(round.packets, gesture.at)
                val packet = round.packets.getOrNull(index)
                if (packet !is Packet.Riding) {
                    round
                } else {
                    val blocked = Packet.Blocked(packet.cargo, packet.x, round.elapsedMillis)
                    round.copy(packets = round.packets.mapIndexed { at, it -> if (at == index) blocked else it })
                }
            }
        }
    }

    override fun outcome(round: TrafficJamRound): Outcome? =
        when {
            round.wrong >= WRONG_LIMIT -> Outcome.Lost
            round.elapsedMillis >= round.durationMillis -> Outcome.Won
            else -> null
        }
}
