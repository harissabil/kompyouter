package id.harissabil.kompyouter.core.microgames.network

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Microgame
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.game.Timed
import kotlin.random.Random

data class PacketRushRound(
    val houses: List<House>,
    val packets: List<Packet>,
    val speed: Float,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed

object PacketRush : Microgame<PacketRushRound> {
    const val BASE_SPEED = 0.25f
    private const val SPAWN_INTERVAL_MILLIS = 1_100f

    val threeHouses = listOf(ScenePoint(930f, 228f), ScenePoint(1130f, 368f), ScenePoint(930f, 498f))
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
                Level.One -> 3
                Level.Two -> 4
                Level.Three -> 6
            }
        val marks = Mark.entries.shuffled(random).take(centers.size)
        return PacketRushRound(
            houses = marks.zip(centers, ::House),
            packets =
                List(packetCount) { index ->
                    Packet.Waiting(
                        Cargo.Letter(marks.random(random)),
                        (index * SPAWN_INTERVAL_MILLIS / tempo.speed).toLong(),
                    )
                },
            speed = BASE_SPEED * tempo.speed,
            durationMillis = tempo.microgameMillis,
            elapsedMillis = 0,
        )
    }

    override fun tick(
        round: PacketRushRound,
        elapsedMillis: Long,
    ): PacketRushRound =
        round.copy(
            packets = Belt.advance(round.packets, round.speed, round.elapsedMillis, elapsedMillis),
            elapsedMillis = elapsedMillis,
        )

    override fun handle(
        round: PacketRushRound,
        gesture: Gesture,
    ): PacketRushRound =
        when {
            outcome(round) != null -> {
                round
            }

            gesture is Gesture.Swipe -> {
                round.copy(
                    packets = Belt.route(round.packets, round.houses, gesture, round.elapsedMillis),
                )
            }

            else -> {
                round
            }
        }

    override fun outcome(round: PacketRushRound): Outcome? {
        val delivered = round.packets.filterIsInstance<Packet.Delivered>()
        return when {
            round.packets.any { it is Packet.Dropped } || delivered.any { !it.correct } -> Outcome.Lost
            delivered.size == round.packets.size -> Outcome.Won
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
    }
}
